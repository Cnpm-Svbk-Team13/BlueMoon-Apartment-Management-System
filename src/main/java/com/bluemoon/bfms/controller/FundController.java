package com.bluemoon.bfms.controller;

import com.bluemoon.bfms.dto.CampaignFundForm;
import com.bluemoon.bfms.dto.FundContributionForm;
import com.bluemoon.bfms.model.CampaignFundStatus;
import com.bluemoon.bfms.model.PaymentMethod;
import com.bluemoon.bfms.security.AuthenticatedPrincipal;
import com.bluemoon.bfms.service.ApartmentAccessService;
import com.bluemoon.bfms.service.CampaignFundService;
import com.bluemoon.bfms.service.FundContributionService;
import com.bluemoon.bfms.service.ReceiptPdfService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.NoSuchElementException;

/** Điều phối giao diện quản lý và quầy thu quỹ (P32, US-008/009). */
@Controller
public class FundController {
    private static final String FUND_FORM = "admin/fund-form";
    private static final String CASHIER_FORM = "cashier/fund-contribution";
    private static final String FUND_LIST = "redirect:/admin/funds";
    private final CampaignFundService campaigns;
    private final FundContributionService contributions;
    private final ReceiptPdfService pdf;
    private final ApartmentAccessService access;

    public FundController(CampaignFundService campaigns, FundContributionService contributions,
            ReceiptPdfService pdf, ApartmentAccessService access) {
        this.campaigns = campaigns;
        this.contributions = contributions;
        this.pdf = pdf;
        this.access = access;
    }

    @GetMapping("/admin/funds")
    public String list(@AuthenticationPrincipal AuthenticatedPrincipal principal, Model model) {
        model.addAttribute("campaigns", campaigns.list(actorId(principal)));
        return "admin/funds";
    }

    @GetMapping("/admin/funds/new")
    public String newFund(@AuthenticationPrincipal AuthenticatedPrincipal principal, Model model) {
        access.requireEditorId(actorId(principal));
        model.addAttribute("campaignFundForm", new CampaignFundForm(null, null, null, null, null, null));
        return FUND_FORM;
    }

    @GetMapping("/admin/funds/{id}/edit")
    public String edit(@PathVariable Long id, @AuthenticationPrincipal AuthenticatedPrincipal principal, Model model) {
        var fund = campaigns.find(id, actorId(principal));
        model.addAttribute("fundId", id);
        model.addAttribute("fundCode", fund.getFundCode());
        model.addAttribute("campaignFundForm", new CampaignFundForm(fund.getFundName(), fund.getStartDate(),
                fund.getEndDate(), fund.getPurpose(), fund.getRecipientOrganization(), fund.getTargetAmount()));
        return FUND_FORM;
    }

    @PostMapping("/admin/funds")
    public String create(@Valid @ModelAttribute CampaignFundForm campaignFundForm, BindingResult errors,
            @AuthenticationPrincipal AuthenticatedPrincipal principal, HttpServletRequest request,
            RedirectAttributes redirect) {
        access.requireEditorId(actorId(principal));
        if (errors.hasErrors()) {
            return FUND_FORM;
        }
        try {
            campaigns.create(campaignFundForm, actorId(principal), request.getRemoteAddr());
            redirect.addFlashAttribute("successMessage", "Đã tạo đợt vận động.");
            return FUND_LIST;
        } catch (IllegalArgumentException exception) {
            errors.reject("invalidFund", exception.getMessage());
            return FUND_FORM;
        }
    }

    @PostMapping("/admin/funds/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute CampaignFundForm campaignFundForm,
            BindingResult errors, @AuthenticationPrincipal AuthenticatedPrincipal principal, HttpServletRequest request,
            RedirectAttributes redirect, Model model) {
        var fund = campaigns.find(id, actorId(principal));
        model.addAttribute("fundId", id);
        model.addAttribute("fundCode", fund.getFundCode());
        if (errors.hasErrors()) {
            return FUND_FORM;
        }
        try {
            campaigns.update(id, campaignFundForm, actorId(principal), request.getRemoteAddr());
            redirect.addFlashAttribute("successMessage", "Đã cập nhật đợt vận động.");
            return FUND_LIST;
        } catch (IllegalArgumentException exception) {
            errors.reject("invalidFund", exception.getMessage());
            return FUND_FORM;
        }
    }

    @PostMapping("/admin/funds/{id}/status")
    public String status(@PathVariable Long id, @RequestParam CampaignFundStatus status,
            @AuthenticationPrincipal AuthenticatedPrincipal principal, HttpServletRequest request,
            RedirectAttributes redirect) {
        campaigns.changeStatus(id, status, actorId(principal), request.getRemoteAddr());
        redirect.addFlashAttribute("successMessage", "Đã cập nhật trạng thái quỹ.");
        return FUND_LIST;
    }

    @GetMapping("/cashier/funds")
    public String cashier(@RequestParam(defaultValue = "") String q,
            @AuthenticationPrincipal AuthenticatedPrincipal principal, Model model) {
        addCashierOptions(q, actorId(principal), model);
        model.addAttribute("fundContributionForm", new FundContributionForm(null, null, null, null, null, null));
        return CASHIER_FORM;
    }

    @PostMapping("/cashier/funds/contributions")
    public String record(@Valid @ModelAttribute FundContributionForm fundContributionForm, BindingResult errors,
            @RequestParam(defaultValue = "") String q, @AuthenticationPrincipal AuthenticatedPrincipal principal,
            HttpServletRequest request, RedirectAttributes redirect, Model model) {
        if (!errors.hasErrors()) {
            try {
                String code = contributions.record(fundContributionForm, actorId(principal), request.getRemoteAddr());
                redirect.addFlashAttribute("receiptCode", code);
                redirect.addFlashAttribute("successMessage", "Đã ghi nhận đóng góp tự nguyện.");
                if (!q.isBlank()) {
                    redirect.addAttribute("q", q);
                }
                return "redirect:/cashier/funds";
            } catch (IllegalArgumentException | IllegalStateException exception) {
                errors.reject("invalidContribution", exception.getMessage());
            }
        }
        addCashierOptions(q, actorId(principal), model);
        return CASHIER_FORM;
    }

    @GetMapping("/cashier/funds/receipts/{receiptCode}/pdf")
    public ResponseEntity<byte[]> download(@PathVariable String receiptCode,
            @AuthenticationPrincipal AuthenticatedPrincipal principal) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(receiptCode + ".pdf", StandardCharsets.UTF_8).build().toString())
                .body(pdf.exportVoluntaryReceipt(receiptCode, actorId(principal)));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> notFound(NoSuchElementException exception) {
        return ResponseEntity.status(404).body(Map.of("error", exception.getMessage()));
    }

    private void addCashierOptions(String q, Long actorId, Model model) {
        var options = contributions.options(q, actorId);
        model.addAttribute("q", q);
        model.addAttribute("activeFunds", options.activeFunds());
        model.addAttribute("apartments", options.apartments());
        model.addAttribute("paymentMethods", PaymentMethod.values());
    }

    private Long actorId(AuthenticatedPrincipal principal) {
        return principal == null ? null : principal.userId();
    }
}
