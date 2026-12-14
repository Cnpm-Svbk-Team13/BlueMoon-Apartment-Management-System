package com.bluemoon.bfms.controller;

import com.bluemoon.bfms.dto.BillingRunForm;
import com.bluemoon.bfms.security.AuthenticatedPrincipal;
import com.bluemoon.bfms.service.ApartmentAccessService;
import com.bluemoon.bfms.service.BillingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.YearMonth;

/** Điều phối lập và tra cứu bảng kê tháng cho #P21 / US-006. */
@Controller
@RequestMapping("/admin/invoices")
public class BillingController {
    private final BillingService billingService;
    private final ApartmentAccessService accessService;

    public BillingController(BillingService billingService, ApartmentAccessService accessService) {
        this.billingService = billingService;
        this.accessService = accessService;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) Integer periodMonth,
            @RequestParam(required = false) Integer periodYear,
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            Model model) {
        requireEditor(principal);
        YearMonth selected = resolvePeriod(periodMonth, periodYear);
        model.addAttribute("invoices", billingService.listInvoices(selected.getMonthValue(), selected.getYear()));
        model.addAttribute("periodMonth", selected.getMonthValue());
        model.addAttribute("periodYear", selected.getYear());
        if (!model.containsAttribute("billingRunForm")) {
            model.addAttribute("billingRunForm", defaultForm(selected));
        }
        return "admin/invoices";
    }

    @PostMapping("/generate")
    public String generate(
            @Valid @ModelAttribute("billingRunForm") BillingRunForm form,
            BindingResult errors,
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {
        Long actorId = requireEditor(principal);
        if (errors.hasErrors()) {
            addCurrentInvoices(model, form);
            return "admin/invoices";
        }
        try {
            BillingService.BillingResult result = billingService.generateMonthlyInvoices(
                    form.getPeriodMonth(),
                    form.getPeriodYear(),
                    form.getDueDate(),
                    actorId,
                    request.getRemoteAddr());
            redirectAttributes.addFlashAttribute("billingResult", result);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã tạo " + result.createdCount() + " hóa đơn; bỏ qua "
                            + result.skippedExistingCount() + " hóa đơn đã có.");
            return "redirect:/admin/invoices?periodMonth=" + form.getPeriodMonth()
                    + "&periodYear=" + form.getPeriodYear();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            errors.reject("invalid", exception.getMessage());
        } catch (DataAccessException exception) {
            errors.reject("storage", "Không thể lập bảng kê. Toàn bộ giao dịch đã được hoàn tác.");
        }
        addCurrentInvoices(model, form);
        return "admin/invoices";
    }

    private void addCurrentInvoices(Model model, BillingRunForm form) {
        Integer month = form.getPeriodMonth();
        Integer year = form.getPeriodYear();
        if (month != null && month >= 1 && month <= 12 && year != null && year >= 2020 && year <= 2100) {
            model.addAttribute("invoices", billingService.listInvoices(month, year));
        } else {
            model.addAttribute("invoices", java.util.List.of());
        }
        model.addAttribute("periodMonth", month);
        model.addAttribute("periodYear", year);
    }

    private YearMonth resolvePeriod(Integer month, Integer year) {
        if (month == null && year == null) {
            return YearMonth.now();
        }
        if (month == null || year == null) {
            throw new IllegalArgumentException("Cần chọn đồng thời tháng và năm kỳ thu.");
        }
        try {
            return YearMonth.of(year, month);
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Kỳ thu không hợp lệ.", exception);
        }
    }

    private BillingRunForm defaultForm(YearMonth selected) {
        BillingRunForm form = new BillingRunForm();
        form.setPeriodMonth(selected.getMonthValue());
        form.setPeriodYear(selected.getYear());
        LocalDate dueDate = selected.atEndOfMonth();
        form.setDueDate(dueDate);
        return form;
    }

    private Long requireEditor(AuthenticatedPrincipal principal) {
        return accessService.requireEditorId(principal == null ? null : principal.userId());
    }
}
