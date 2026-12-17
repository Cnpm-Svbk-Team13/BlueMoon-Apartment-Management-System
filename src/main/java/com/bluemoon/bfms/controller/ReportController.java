package com.bluemoon.bfms.controller;

import com.bluemoon.bfms.dto.DebtReportView;
import com.bluemoon.bfms.security.AuthenticatedPrincipal;
import com.bluemoon.bfms.service.ApartmentAccessService;
import com.bluemoon.bfms.service.FinancialReportService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;

/**
 * Điều phối màn hình và kết xuất báo cáo công nợ phí bắt buộc, lịch sử thu
 * theo US-011 (#P34).
 */
@Controller
@RequestMapping("/admin/reports")
public class ReportController {
    private static final MediaType XLSX_MEDIA_TYPE = MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final FinancialReportService financialReports;
    private final ApartmentAccessService accessService;

    /** Spring tiêm service báo cáo tài chính và kiểm tra quyền quản trị/kế toán. */
    public ReportController(
            FinancialReportService financialReports,
            ApartmentAccessService accessService) {
        this.financialReports = financialReports;
        this.accessService = accessService;
    }

    /**
     * Điều hướng mặc định khi mở menu Báo cáo sang trang báo cáo nợ phí.
     *
     * @param principal danh tính tài khoản hiện tại
     * @return đường dẫn redirect tới báo cáo nợ phí
     */
    @GetMapping
    public String index(@AuthenticationPrincipal AuthenticatedPrincipal principal) {
        requireEditor(principal);
        return "redirect:/admin/reports/debt";
    }

    /**
     * Hiển thị báo cáo nợ phí bắt buộc theo kỳ thu và tra cứu lịch sử thanh toán theo mã căn.
     *
     * @param periodMonth tháng cần xem (1..12), mặc định tháng hiện tại nếu bỏ trống
     * @param periodYear năm cần xem (2020..2100), mặc định năm hiện tại nếu bỏ trống
     * @param roomNumber mã căn hộ tra cứu lịch sử tùy chọn
     * @param principal danh tính tài khoản hiện tại
     * @param model dữ liệu truyền cho view {@code admin/debt-report}
     * @return tên view báo cáo nợ phí
     */
    @GetMapping("/debt")
    public String debtReport(
            @RequestParam(required = false) Integer periodMonth,
            @RequestParam(required = false) Integer periodYear,
            @RequestParam(required = false) String roomNumber,
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            Model model) {
        requireEditor(principal);
        try {
            DebtReportView view = financialReports.getDebtReport(periodMonth, periodYear, roomNumber);
            model.addAttribute("periodMonth", view.summary().periodMonth());
            model.addAttribute("periodYear", view.summary().periodYear());
            model.addAttribute("roomNumber", view.roomNumber());
            model.addAttribute("debtSummary", view.summary());
            model.addAttribute("unpaidInvoices", view.unpaidInvoices());
            model.addAttribute("paymentHistory", view.paymentHistory());
        } catch (IllegalArgumentException exception) {
            String normalizedRoom = roomNumber == null || roomNumber.isBlank() ? null : roomNumber.strip();
            model.addAttribute("errorMessage", exception.getMessage());
            model.addAttribute("periodMonth", periodMonth);
            model.addAttribute("periodYear", periodYear);
            model.addAttribute("roomNumber", normalizedRoom);
            model.addAttribute("debtSummary", null);
            model.addAttribute("unpaidInvoices", List.of());
            model.addAttribute("paymentHistory", List.of());
        }
        return "admin/debt-report";
    }

    /**
     * Xuất báo cáo nợ phí và tổng hợp thu chi ra tệp Excel ({@code .xlsx}).
     *
     * @param periodMonth tháng kỳ thu (1..12), mặc định tháng hiện tại
     * @param periodYear năm kỳ thu (2020..2100), mặc định năm hiện tại
     * @param roomNumber mã căn tra cứu lịch sử tùy chọn
     * @param principal danh tính tài khoản hiện tại
     * @return phản hồi tải tệp Excel
     */
    @GetMapping("/debt/export/excel")
    public ResponseEntity<byte[]> exportDebtExcel(
            @RequestParam(required = false) Integer periodMonth,
            @RequestParam(required = false) Integer periodYear,
            @RequestParam(required = false) String roomNumber,
            @AuthenticationPrincipal AuthenticatedPrincipal principal) {
        requireEditor(principal);
        try {
            YearMonth period = financialReports.resolvePeriod(periodMonth, periodYear);
            byte[] content = financialReports.exportDebtReportExcel(periodMonth, periodYear, roomNumber);
            return attachmentResponse(content, XLSX_MEDIA_TYPE,
                    String.format(Locale.ROOT, "bao-cao-no-phi-%d-%02d.xlsx",
                            period.getYear(), period.getMonthValue()));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }
    }

    /**
     * Xuất báo cáo nợ phí bắt buộc ra tệp PDF tiếng Việt.
     *
     * @param periodMonth tháng kỳ thu (1..12), mặc định tháng hiện tại
     * @param periodYear năm kỳ thu (2020..2100), mặc định năm hiện tại
     * @param roomNumber mã căn tra cứu lịch sử tùy chọn
     * @param principal danh tính tài khoản hiện tại
     * @return phản hồi tải tệp PDF
     */
    @GetMapping("/debt/export/pdf")
    public ResponseEntity<byte[]> exportDebtPdf(
            @RequestParam(required = false) Integer periodMonth,
            @RequestParam(required = false) Integer periodYear,
            @RequestParam(required = false) String roomNumber,
            @AuthenticationPrincipal AuthenticatedPrincipal principal) {
        requireEditor(principal);
        try {
            YearMonth period = financialReports.resolvePeriod(periodMonth, periodYear);
            byte[] content = financialReports.exportDebtReportPdf(periodMonth, periodYear, roomNumber);
            return attachmentResponse(content, MediaType.APPLICATION_PDF,
                    String.format(Locale.ROOT, "bao-cao-no-phi-%d-%02d.pdf",
                            period.getYear(), period.getMonthValue()));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }
    }

    private void requireEditor(AuthenticatedPrincipal principal) {
        accessService.requireEditorId(principal == null ? null : principal.userId());
    }

    private static ResponseEntity<byte[]> attachmentResponse(
            byte[] content, MediaType mediaType, String filename) {
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(filename, StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(content);
    }
}
