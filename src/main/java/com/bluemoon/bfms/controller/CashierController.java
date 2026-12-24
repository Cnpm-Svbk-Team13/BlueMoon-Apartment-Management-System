package com.bluemoon.bfms.controller;

import com.bluemoon.bfms.dto.PaymentForm;
import com.bluemoon.bfms.model.PaymentMethod;
import com.bluemoon.bfms.security.AuthenticatedPrincipal;
import com.bluemoon.bfms.service.PaymentService;
import com.bluemoon.bfms.service.ReceiptPdfService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.NoSuchElementException;

/** Route quầy thu và phiếu PDF theo #108 / US-007. */
@Controller
@RequestMapping("/cashier/payments")
public class CashierController {
    private static final String CONFLICT_MESSAGE =
            "Hóa đơn đã thay đổi hoặc đã được thanh toán. Vui lòng tải lại.";

    private final PaymentService payments;
    private final ReceiptPdfService receiptPdf;

    public CashierController(PaymentService payments, ReceiptPdfService receiptPdf) {
        this.payments = payments;
        this.receiptPdf = receiptPdf;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q,
            @AuthenticationPrincipal AuthenticatedPrincipal principal, Model model) {
        var result = payments.searchInvoices(q, actorId(principal));
        model.addAttribute("q", q);
        model.addAttribute("invoices", result.unpaidInvoices());
        model.addAttribute("paidInvoices", result.paidInvoices());
        model.addAttribute("totalsByApartment", result.totalsByApartment());
        model.addAttribute("paymentForm", new PaymentForm());
        model.addAttribute("paymentMethods", PaymentMethod.values());
        return "cashier/payment";
    }

    @PostMapping("/{invoiceId}/pay")
    public String pay(@PathVariable Long invoiceId, @Valid @ModelAttribute PaymentForm paymentForm,
            BindingResult errors, @RequestParam(required = false) String q,
            @AuthenticationPrincipal AuthenticatedPrincipal principal, HttpServletRequest request,
            RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thông tin thanh toán không hợp lệ.");
        }
        try {
            String receiptCode = payments.payInvoice(invoiceId, paymentForm, actorId(principal),
                    request.getRemoteAddr());
            redirect.addFlashAttribute("receiptCode", receiptCode);
            redirect.addFlashAttribute("successMessage", "Đã ghi nhận thanh toán.");
            if (q != null && !q.isBlank()) {
                redirect.addAttribute("q", q);
            }
            return "redirect:/cashier/payments";
        } catch (NoSuchElementException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage(), exception);
        } catch (ObjectOptimisticLockingFailureException exception) {
            String accept = request.getHeader(HttpHeaders.ACCEPT);
            if (accept != null && accept.contains(MediaType.TEXT_HTML_VALUE)) {
                redirect.addFlashAttribute("errorMessage", CONFLICT_MESSAGE);
                if (q != null && !q.isBlank()) {
                    redirect.addAttribute("q", q);
                }
                return "redirect:/cashier/payments";
            }
            throw new ResponseStatusException(HttpStatus.CONFLICT, CONFLICT_MESSAGE, exception);
        }
    }

    @GetMapping("/receipts/{receiptCode}/pdf")
    public ResponseEntity<byte[]> download(@PathVariable String receiptCode,
            @AuthenticationPrincipal AuthenticatedPrincipal principal) {
        try {
            byte[] pdf = receiptPdf.exportMandatoryReceipt(receiptCode, actorId(principal));
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                            .filename(receiptCode + ".pdf", StandardCharsets.UTF_8).build().toString())
                    .body(pdf);
        } catch (NoSuchElementException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage(), exception);
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Không thể tạo PDF. Vui lòng thử tải lại phiếu thu.", exception);
        }
    }

    private Long actorId(AuthenticatedPrincipal principal) {
        return principal == null ? null : principal.userId();
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> showCashierError(ResponseStatusException exception) {
        return ResponseEntity.status(exception.getStatusCode()).body(Map.of("error", exception.getReason()));
    }
}
