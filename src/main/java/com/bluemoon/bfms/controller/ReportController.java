package com.bluemoon.bfms.controller;

import com.bluemoon.bfms.dto.DebtReportView;
import com.bluemoon.bfms.dto.FundReportFilterForm;
import com.bluemoon.bfms.dto.FundReportView;
import com.bluemoon.bfms.security.AuthenticatedPrincipal;
import com.bluemoon.bfms.service.ApartmentAccessService;
import com.bluemoon.bfms.service.FinancialReportService;
import org.springframework.format.annotation.DateTimeFormat;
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
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * Điều phối màn hình và kết xuất báo cáo công nợ phí bắt buộc (#P34 / US-011)
 * và báo cáo quỹ tự nguyện kèm chế độ công khai sảnh (#P33 / US-010).
 */
@Controller
@RequestMapping("/admin/reports")
public class ReportController {
    private static final MediaType XLSX_MEDIA_TYPE = MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    private static final ZoneId VIETNAM_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter FILE_DATE = DateTimeFormatter.BASIC_ISO_DATE;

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

    /**
     * Hiển thị báo cáo tổng kết quỹ tự nguyện và chế độ công khai sảnh (Public Mode)
     * theo US-010 (#P33, Nghị định 13/2023/NĐ-CP).
     *
     * @param fundId ID đợt vận động tùy chọn
     * @param fromDate ngày bắt đầu lọc tùy chọn
     * @param toDate ngày kết thúc lọc tùy chọn
     * @param minFloor tầng bắt đầu (1..30) tùy chọn
     * @param maxFloor tầng kết thúc (1..30) tùy chọn
     * @param publicMode bật chế độ công khai sảnh ẩn CCCD/SĐT
     * @param principal danh tính tài khoản hiện tại
     * @param model dữ liệu truyền cho view {@code admin/fund-report}
     * @return tên view báo cáo quỹ tự nguyện
     */
    @GetMapping("/funds")
    public String fundReport(
            @RequestParam(required = false) Long fundId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) Integer minFloor,
            @RequestParam(required = false) Integer maxFloor,
            @RequestParam(defaultValue = "false") boolean publicMode,
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            Model model) {
        requireEditor(principal);
        FundReportFilterForm filter = new FundReportFilterForm(
                fundId, fromDate, toDate, minFloor, maxFloor, publicMode);
        model.addAttribute("filter", filter);
        model.addAttribute("funds", financialReports.listCampaignFunds());
        try {
            FundReportView view = financialReports.getFundReport(filter);
            model.addAttribute("fundReport", view);
            model.addAttribute("fundSummary", view.summary());
            model.addAttribute("contributions", view.contributions());
        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
            model.addAttribute("fundReport", null);
            model.addAttribute("fundSummary", null);
            model.addAttribute("contributions", List.of());
        }
        return "admin/fund-report";
    }

    /**
     * Xuất báo cáo quỹ tự nguyện ra tệp Excel ({@code .xlsx}), tôn trọng chế độ công khai sảnh.
     *
     * @param fundId ID đợt vận động tùy chọn
     * @param fromDate ngày bắt đầu lọc tùy chọn
     * @param toDate ngày kết thúc lọc tùy chọn
     * @param minFloor tầng bắt đầu (1..30) tùy chọn
     * @param maxFloor tầng kết thúc (1..30) tùy chọn
     * @param publicMode bật chế độ công khai sảnh ẩn CCCD/SĐT
     * @param principal danh tính tài khoản hiện tại
     * @return phản hồi tải tệp Excel
     */
    @GetMapping("/funds/export/excel")
    public ResponseEntity<byte[]> exportFundExcel(
            @RequestParam(required = false) Long fundId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) Integer minFloor,
            @RequestParam(required = false) Integer maxFloor,
            @RequestParam(defaultValue = "false") boolean publicMode,
            @AuthenticationPrincipal AuthenticatedPrincipal principal) {
        return exportFundAttachment(
                new FundReportFilterForm(fundId, fromDate, toDate, minFloor, maxFloor, publicMode),
                principal,
                XLSX_MEDIA_TYPE,
                ".xlsx",
                financialReports::exportFundReportExcel);
    }

    /**
     * Xuất báo cáo quỹ tự nguyện ra tệp PDF A4 tiếng Việt kèm chữ ký BQT & Tổ dân phố.
     *
     * @param fundId ID đợt vận động tùy chọn
     * @param fromDate ngày bắt đầu lọc tùy chọn
     * @param toDate ngày kết thúc lọc tùy chọn
     * @param minFloor tầng bắt đầu (1..30) tùy chọn
     * @param maxFloor tầng kết thúc (1..30) tùy chọn
     * @param publicMode bật chế độ công khai sảnh ẩn CCCD/SĐT
     * @param principal danh tính tài khoản hiện tại
     * @return phản hồi tải tệp PDF
     */
    @GetMapping("/funds/export/pdf")
    public ResponseEntity<byte[]> exportFundPdf(
            @RequestParam(required = false) Long fundId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) Integer minFloor,
            @RequestParam(required = false) Integer maxFloor,
            @RequestParam(defaultValue = "false") boolean publicMode,
            @AuthenticationPrincipal AuthenticatedPrincipal principal) {
        return exportFundAttachment(
                new FundReportFilterForm(fundId, fromDate, toDate, minFloor, maxFloor, publicMode),
                principal,
                MediaType.APPLICATION_PDF,
                ".pdf",
                financialReports::exportFundReportPdf);
    }

    private ResponseEntity<byte[]> exportFundAttachment(
            FundReportFilterForm filter,
            AuthenticatedPrincipal principal,
            MediaType mediaType,
            String extension,
            Function<FundReportFilterForm, byte[]> exporter) {
        requireEditor(principal);
        try {
            byte[] content = exporter.apply(filter);
            String prefix = filter.publicMode()
                    ? "bao-cao-quy-tu-nguyen-cong-khai-" : "bao-cao-quy-tu-nguyen-";
            String filename = prefix + LocalDate.now(VIETNAM_ZONE).format(FILE_DATE) + extension;
            return attachmentResponse(content, mediaType, filename);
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
