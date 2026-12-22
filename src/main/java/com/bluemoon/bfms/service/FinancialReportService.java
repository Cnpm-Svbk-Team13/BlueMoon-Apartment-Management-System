package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.ApartmentPaymentHistoryRowView;
import com.bluemoon.bfms.dto.DebtInvoiceRowView;
import com.bluemoon.bfms.dto.DebtReportSummaryView;
import com.bluemoon.bfms.dto.DebtReportView;
import com.bluemoon.bfms.dto.FundContributionRowView;
import com.bluemoon.bfms.dto.FundReportFilterForm;
import com.bluemoon.bfms.dto.FundReportSummaryView;
import com.bluemoon.bfms.dto.FundReportView;
import com.bluemoon.bfms.model.CampaignFund;
import com.bluemoon.bfms.model.FundContribution;
import com.bluemoon.bfms.model.Household;
import com.bluemoon.bfms.model.HouseholdStatus;
import com.bluemoon.bfms.model.Invoice;
import com.bluemoon.bfms.model.PaymentMethod;
import com.bluemoon.bfms.model.PaymentStatus;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.model.ReceiptType;
import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.CampaignFundRepository;
import com.bluemoon.bfms.repository.FundContributionRepository;
import com.bluemoon.bfms.repository.HouseholdRepository;
import com.bluemoon.bfms.repository.InvoiceRepository;
import com.bluemoon.bfms.repository.ReceiptRepository;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Tổng hợp báo cáo công nợ phí bắt buộc, lịch sử thanh toán và xuất Excel/PDF
 * theo US-011 (#P34).
 *
 * <p>Tuân thủ Bất biến 1 (Nghị định 93/2021/NĐ-CP): chỉ truy vấn bảng {@code invoices}
 * và chứng từ loại {@link ReceiptType#MANDATORY_FEE}; các khoản đóng góp tự nguyện
 * không bao giờ xuất hiện trong danh sách nợ phí.</p>
 */
@Service
public class FinancialReportService {
    private static final ZoneId VIETNAM_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final String FONT_RESOURCE = "fonts/NotoSans-Regular.ttf";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(VIETNAM_ZONE);
    private static final BigDecimal ZERO_MONEY = new BigDecimal("0.00");
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final int MIN_YEAR = 2020;
    private static final int MAX_YEAR = 2100;

    private final InvoiceRepository invoices;
    private final ReceiptRepository receipts;
    private final HouseholdRepository households;
    private final FundContributionRepository fundContributions;
    private final CampaignFundRepository campaignFunds;
    private final ApartmentRepository apartments;
    private final Clock clock;

    /**
     * Constructor Spring sử dụng múi giờ Việt Nam để xác định kỳ mặc định và hóa đơn quá hạn.
     */
    @Autowired
    public FinancialReportService(
            InvoiceRepository invoices,
            ReceiptRepository receipts,
            HouseholdRepository households,
            FundContributionRepository fundContributions,
            CampaignFundRepository campaignFunds,
            ApartmentRepository apartments) {
        this(invoices, receipts, households, fundContributions, campaignFunds, apartments,
                Clock.system(VIETNAM_ZONE));
    }

    /** Constructor package-private cho phép truyền {@link Clock} cố định trong unit test. */
    FinancialReportService(
            InvoiceRepository invoices,
            ReceiptRepository receipts,
            HouseholdRepository households,
            FundContributionRepository fundContributions,
            CampaignFundRepository campaignFunds,
            ApartmentRepository apartments,
            Clock clock) {
        this.invoices = invoices;
        this.receipts = receipts;
        this.households = households;
        this.fundContributions = fundContributions;
        this.campaignFunds = campaignFunds;
        this.apartments = apartments;
        this.clock = clock;
    }

    /**
     * Chuẩn hóa kỳ báo cáo (tháng, năm); điền phần còn thiếu theo ngày hiện tại từ {@link Clock}.
     *
     * @param periodMonth tháng cần xem (1..12), có thể {@code null}
     * @param periodYear năm cần xem (2020..2100), có thể {@code null}
     * @return kỳ {@link YearMonth} hợp lệ
     * @throws IllegalArgumentException nếu tháng hoặc năm nằm ngoài khoảng cho phép
     */
    public YearMonth resolvePeriod(Integer periodMonth, Integer periodYear) {
        LocalDate today = LocalDate.now(clock);
        int month = periodMonth != null ? periodMonth : today.getMonthValue();
        int year = periodYear != null ? periodYear : today.getYear();
        if (month < 1 || month > 12 || year < MIN_YEAR || year > MAX_YEAR) {
            throw new IllegalArgumentException(
                    "Kỳ báo cáo không hợp lệ (tháng phải từ 1 đến 12, năm từ 2020 đến 2100).");
        }
        return YearMonth.of(year, month);
    }

    /**
     * Tổng hợp báo cáo nợ phí bắt buộc của kỳ thu và lịch sử thanh toán theo mã căn (nếu có).
     *
     * @param periodMonth tháng kỳ thu (1..12), {@code null} để lấy tháng hiện tại
     * @param periodYear năm kỳ thu (2020..2100), {@code null} để lấy năm hiện tại
     * @param roomNumber mã căn hoặc một phần mã căn để tra lịch sử; nếu trống trả danh sách rỗng
     * @return gói báo cáo công nợ và lịch sử thanh toán
     * @throws IllegalArgumentException nếu tháng/năm ngoài biên cho phép
     */
    @Transactional(readOnly = true)
    public DebtReportView getDebtReport(Integer periodMonth, Integer periodYear, String roomNumber) {
        YearMonth period = resolvePeriod(periodMonth, periodYear);
        LocalDate today = LocalDate.now(clock);
        List<Invoice> periodInvoices =
                invoices.findAllByPeriodYearAndPeriodMonthOrderByApartment_RoomNumberAsc(
                        period.getYear(), period.getMonthValue());

        DebtReportSummaryView summary = summarizePeriod(period, periodInvoices);
        List<DebtInvoiceRowView> unpaidRows = buildUnpaidRows(periodInvoices, today);

        String normalizedRoom = roomNumber == null || roomNumber.isBlank() ? null : roomNumber.strip();
        List<ApartmentPaymentHistoryRowView> historyRows = normalizedRoom == null
                ? List.of()
                : buildHistoryRows(findRoomHistoryInvoices(normalizedRoom));

        return new DebtReportView(summary, unpaidRows, historyRows, normalizedRoom);
    }

    private List<Invoice> findRoomHistoryInvoices(String normalizedRoom) {
        List<Invoice> candidates = invoices
                .findAllByApartment_RoomNumberContainingIgnoreCaseOrderByPeriodYearDescPeriodMonthDescIdAsc(
                        normalizedRoom);
        if (candidates.isEmpty()) {
            return candidates;
        }
        List<Invoice> exactMatches = candidates.stream()
                .filter(invoice -> invoice.getApartment().getRoomNumber().equalsIgnoreCase(normalizedRoom))
                .toList();
        if (!exactMatches.isEmpty()) {
            return exactMatches;
        }
        return apartments.existsByRoomNumber(normalizedRoom) ? List.of() : candidates;
    }

    /**
     * Xuất báo cáo nợ phí và tổng hợp thu chi ra tệp Excel ({@code .xlsx}).
     *
     * @param periodMonth tháng kỳ thu (1..12), có thể {@code null}
     * @param periodYear năm kỳ thu (2020..2100), có thể {@code null}
     * @param roomNumber mã căn cần tra lịch sử ở sheet 2 (nếu trống sẽ xuất toàn bộ bảng kê kỳ)
     * @return mảng byte nội dung workbook OOXML
     * @throws IllegalArgumentException nếu kỳ báo cáo không hợp lệ
     * @throws IllegalStateException nếu không thể tạo workbook Excel
     */
    @Transactional(readOnly = true)
    public byte[] exportDebtReportExcel(Integer periodMonth, Integer periodYear, String roomNumber) {
        DebtReportView report = getDebtReport(periodMonth, periodYear, roomNumber);
        List<ApartmentPaymentHistoryRowView> ledgerRows = resolveLedgerRows(report);

        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle boldStyle = createBoldStyle(workbook);
            MoneyStyles moneyStyles = createMoneyStyles(workbook);

            writeDebtSheet(workbook.createSheet("Danh sách nợ phí"), report, headerStyle, boldStyle, moneyStyles);
            writeHistorySheet(workbook.createSheet("Lịch sử thanh toán"), ledgerRows, headerStyle, moneyStyles);

            workbook.write(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Không thể tạo báo cáo nợ phí Excel.", exception);
        }
    }

    /**
     * Xuất báo cáo nợ phí bắt buộc và lịch sử thanh toán ra tệp PDF tiếng Việt khổ A4 ngang.
     *
     * @param periodMonth tháng kỳ thu (1..12), có thể {@code null}
     * @param periodYear năm kỳ thu (2020..2100), có thể {@code null}
     * @param roomNumber mã căn tra cứu lịch sử tùy chọn
     * @return mảng byte nội dung tệp PDF
     * @throws IllegalArgumentException nếu kỳ báo cáo không hợp lệ
     * @throws IllegalStateException nếu không thể nạp font Unicode hoặc dựng PDF
     */
    @Transactional(readOnly = true)
    public byte[] exportDebtReportPdf(Integer periodMonth, Integer periodYear, String roomNumber) {
        DebtReportView report = getDebtReport(periodMonth, periodYear, roomNumber);

        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            BaseFont baseFont = loadVietnameseFont();
            Font normal = new Font(baseFont, 10);
            Font bold = new Font(baseFont, 10, Font.BOLD);
            Font heading = new Font(baseFont, 14, Font.BOLD);

            Document document = new Document(PageSize.A4.rotate(), 28, 28, 24, 24);
            PdfWriter.getInstance(document, output);
            document.open();
            try {
                addPdfHeader(document, report.summary(), normal, bold, heading);
                addPdfSummaryBlock(document, report.summary(), normal, bold);
                addPdfDebtTable(document, report.unpaidInvoices(), normal, bold);
                if (report.roomNumber() != null) {
                    addPdfHistoryTable(document, report.roomNumber(), report.paymentHistory(), normal, bold);
                }
                addPdfSignatures(document, normal, bold);
            } finally {
                document.close();
            }
            return output.toByteArray();
        } catch (IOException | DocumentException exception) {
            throw new IllegalStateException("Không thể tạo báo cáo nợ phí PDF.", exception);
        }
    }

    /**
     * Lấy danh sách đợt vận động quỹ tự nguyện để nạp bộ lọc báo cáo.
     *
     * @return danh sách đợt vận động sắp xếp mới trước
     */
    @Transactional(readOnly = true)
    public List<CampaignFund> listCampaignFunds() {
        return campaignFunds.findAllByOrderByStartDateDescIdDesc();
    }

    /**
     * Tổng hợp báo cáo đóng góp quỹ tự nguyện theo đợt vận động, khoảng thời gian,
     * khoảng tầng và chế độ công khai sảnh (#P33 / US-010).
     *
     * <p>Tuân thủ Nghị định 13/2023/NĐ-CP và Nghị định 93/2021/NĐ-CP (#175): khi
     * {@code publicMode = true}, toàn bộ số CCCD và số điện thoại chủ hộ đều bị xóa
     * ({@code null}) ngay trong DTO trả về, đồng thời các dòng đóng góp {@code 0 VNĐ}
     * được ẩn khỏi danh sách công khai ({@code contributions()}, Excel, PDF) để tránh
     * gây áp lực xã hội; chế độ nội bộ vẫn giữ đầy đủ dữ liệu để đối soát.</p>
     *
     * @param rawFilter bộ lọc báo cáo (nếu {@code null} sẽ dùng bộ lọc mặc định không công khai)
     * @return dữ liệu tổng hợp và danh sách đóng góp tương ứng
     * @throws IllegalArgumentException nếu bộ lọc không hợp lệ hoặc đợt vận động không tồn tại
     */
    @Transactional(readOnly = true)
    public FundReportView getFundReport(FundReportFilterForm rawFilter) {
        FundReportFilterForm filter = rawFilter == null
                ? new FundReportFilterForm(null, null, null, null, null, false)
                : rawFilter;
        CampaignFund selectedFund = validateFundFilter(filter);

        OffsetDateTime fromAt = filter.fromDate() == null
                ? null : filter.fromDate().atStartOfDay(VIETNAM_ZONE).toOffsetDateTime();
        OffsetDateTime toAtExclusive = filter.toDate() == null
                ? null : filter.toDate().plusDays(1).atStartOfDay(VIETNAM_ZONE).toOffsetDateTime();

        List<FundContribution> matched = fundContributions.searchForReport(
                filter.fundId(), fromAt, toAtExclusive, filter.minFloor(), filter.maxFloor());

        Map<Long, Person> headsByApartment = loadActiveHeads(matched);
        Map<Long, String> receiptCodes = filter.publicMode() || matched.isEmpty()
                ? Map.of()
                : loadFundReceiptCodes(matched);

        BigDecimal totalCollected = ZERO_MONEY;
        for (FundContribution contribution : matched) {
            totalCollected = totalCollected.add(contribution.getAmount());
        }
        long participatingApartments = matched.stream()
                .filter(c -> c.getAmount().compareTo(BigDecimal.ZERO) > 0)
                .map(c -> c.getApartment().getId())
                .distinct()
                .count();
        long totalApartments = apartments.count();
        BigDecimal participationRate = totalApartments <= 0
                ? ZERO_MONEY
                : BigDecimal.valueOf(participatingApartments)
                        .multiply(HUNDRED)
                        .divide(BigDecimal.valueOf(totalApartments), 2, RoundingMode.HALF_UP);

        FundReportSummaryView summary = new FundReportSummaryView(
                selectedFund == null ? null : selectedFund.getId(),
                selectedFund == null ? null : selectedFund.getFundCode(),
                selectedFund == null ? null : selectedFund.getFundName(),
                filter.fromDate(),
                filter.toDate(),
                filter.minFloor(),
                filter.maxFloor(),
                filter.publicMode(),
                totalCollected.setScale(2, RoundingMode.HALF_UP),
                matched.size(),
                participatingApartments,
                totalApartments,
                participationRate);

        List<FundContributionRowView> rows = matched.stream()
                .filter(contribution -> !filter.publicMode()
                        || contribution.getAmount().compareTo(BigDecimal.ZERO) > 0)
                .map(contribution -> toFundContributionRow(
                        contribution,
                        headsByApartment.get(contribution.getApartment().getId()),
                        receiptCodes.get(contribution.getId()),
                        filter.publicMode()))
                .toList();

        return new FundReportView(summary, rows);
    }

    /**
     * Xuất báo cáo quỹ tự nguyện ra tệp Excel ({@code .xlsx}).
     *
     * <p>Khi {@code publicMode = true}, sheet danh sách chỉ gồm 5 cột công khai
     * (STT, Mã căn, Họ và tên, Đợt vận động, Số tiền) và tuyệt đối không ghi CCCD/SĐT.</p>
     *
     * @param filter bộ lọc báo cáo quỹ và cờ {@code publicMode}
     * @return mảng byte nội dung workbook OOXML
     * @throws IllegalArgumentException nếu bộ lọc không hợp lệ
     * @throws IllegalStateException nếu không thể tạo workbook Excel
     */
    @Transactional(readOnly = true)
    public byte[] exportFundReportExcel(FundReportFilterForm filter) {
        FundReportView report = getFundReport(filter);

        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle boldStyle = createBoldStyle(workbook);
            MoneyStyles moneyStyles = createMoneyStyles(workbook);

            writeFundSummarySheet(
                    workbook.createSheet("Tổng hợp Quỹ"),
                    report.summary(),
                    boldStyle,
                    moneyStyles);
            writeFundContributionsSheet(
                    workbook.createSheet("Danh sách đóng góp"),
                    report.summary().publicMode(),
                    report.contributions(),
                    headerStyle,
                    moneyStyles);

            workbook.write(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Không thể tạo báo cáo quỹ tự nguyện Excel.", exception);
        }
    }

    /**
     * Xuất báo cáo quỹ tự nguyện ra tệp PDF tiếng Việt chuẩn A4 kèm khối chữ ký
     * giữa Đại diện Tổ dân phố và Ban Quản trị (#P33 / US-010).
     *
     * @param filter bộ lọc báo cáo quỹ và cờ {@code publicMode}
     * @return mảng byte nội dung tệp PDF
     * @throws IllegalArgumentException nếu bộ lọc không hợp lệ
     * @throws IllegalStateException nếu không thể nạp font Unicode hoặc dựng PDF
     */
    @Transactional(readOnly = true)
    public byte[] exportFundReportPdf(FundReportFilterForm filter) {
        FundReportView report = getFundReport(filter);
        boolean publicMode = report.summary().publicMode();

        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            BaseFont baseFont = loadVietnameseFont();
            Font normal = new Font(baseFont, 10);
            Font bold = new Font(baseFont, 10, Font.BOLD);
            Font heading = new Font(baseFont, 14, Font.BOLD);

            Document document = new Document(
                    publicMode ? PageSize.A4 : PageSize.A4.rotate(), 28, 28, 24, 24);
            PdfWriter.getInstance(document, output);
            document.open();
            try {
                addFundPdfHeader(document, report.summary(), normal, bold, heading);
                addFundPdfSummaryBlock(document, report.summary(), normal, bold);
                addFundPdfTable(document, publicMode, report.contributions(), normal, bold);
                addFundPdfSignatures(document, normal, bold);
            } finally {
                document.close();
            }
            return output.toByteArray();
        } catch (IOException | DocumentException exception) {
            throw new IllegalStateException("Không thể tạo báo cáo quỹ tự nguyện PDF.", exception);
        }
    }

    private DebtReportSummaryView summarizePeriod(YearMonth period, List<Invoice> periodInvoices) {
        long paidCount = 0L;
        long unpaidCount = 0L;
        BigDecimal totalBilled = ZERO_MONEY;
        BigDecimal totalCollected = ZERO_MONEY;
        BigDecimal totalUnpaid = ZERO_MONEY;

        for (Invoice invoice : periodInvoices) {
            BigDecimal amount = invoice.getTotalAmount();
            totalBilled = totalBilled.add(amount);
            if (invoice.getPaymentStatus() == PaymentStatus.PAID) {
                paidCount++;
                totalCollected = totalCollected.add(amount);
            } else {
                unpaidCount++;
                totalUnpaid = totalUnpaid.add(amount);
            }
        }

        BigDecimal collectionRate = totalBilled.compareTo(BigDecimal.ZERO) == 0
                ? ZERO_MONEY
                : totalCollected.multiply(HUNDRED).divide(totalBilled, 2, RoundingMode.HALF_UP);

        return new DebtReportSummaryView(
                period.getMonthValue(),
                period.getYear(),
                periodInvoices.size(),
                paidCount,
                unpaidCount,
                totalBilled.setScale(2, RoundingMode.HALF_UP),
                totalCollected.setScale(2, RoundingMode.HALF_UP),
                totalUnpaid.setScale(2, RoundingMode.HALF_UP),
                collectionRate);
    }

    private List<DebtInvoiceRowView> buildUnpaidRows(List<Invoice> periodInvoices, LocalDate today) {
        List<Invoice> unpaid = periodInvoices.stream()
                .filter(invoice -> invoice.getPaymentStatus() == PaymentStatus.UNPAID)
                .toList();
        if (unpaid.isEmpty()) {
            return List.of();
        }

        List<Long> apartmentIds = unpaid.stream()
                .map(invoice -> invoice.getApartment().getId())
                .distinct()
                .toList();
        Map<Long, String> headNamesByApartment = new HashMap<>();
        for (Household household : households.findAllByApartment_IdInAndStatus(
                apartmentIds, HouseholdStatus.ACTIVE)) {
            headNamesByApartment.put(
                    household.getApartment().getId(),
                    household.getHeadPerson().getFullName());
        }

        return unpaid.stream()
                .map(invoice -> new DebtInvoiceRowView(
                        invoice.getId(),
                        invoice.getInvoiceCode(),
                        invoice.getApartment().getId(),
                        invoice.getApartment().getRoomNumber(),
                        invoice.getApartment().getFloorNumber(),
                        headNamesByApartment.getOrDefault(invoice.getApartment().getId(), "—"),
                        invoice.getAreaSqmSnapshot(),
                        invoice.getTotalAmount(),
                        invoice.getDueDate(),
                        invoice.getDueDate() != null && invoice.getDueDate().isBefore(today)))
                .toList();
    }

    private List<ApartmentPaymentHistoryRowView> buildHistoryRows(List<Invoice> matchedInvoices) {
        if (matchedInvoices.isEmpty()) {
            return List.of();
        }
        List<Long> paidIds = matchedInvoices.stream()
                .filter(invoice -> invoice.getPaymentStatus() == PaymentStatus.PAID)
                .map(Invoice::getId)
                .toList();
        Map<Long, String> receiptCodes = paidIds.isEmpty()
                ? Map.of()
                : receipts.findCodesByInvoiceIds(paidIds, ReceiptType.MANDATORY_FEE).stream()
                        .collect(Collectors.toMap(
                                ReceiptRepository.InvoiceReceiptCode::getInvoiceId,
                                ReceiptRepository.InvoiceReceiptCode::getReceiptCode,
                                (first, ignored) -> first));

        return matchedInvoices.stream()
                .map(invoice -> new ApartmentPaymentHistoryRowView(
                        invoice.getId(),
                        invoice.getInvoiceCode(),
                        invoice.getApartment().getRoomNumber(),
                        invoice.getPeriodMonth(),
                        invoice.getPeriodYear(),
                        invoice.getTotalAmount(),
                        invoice.getPaymentStatus(),
                        invoice.getDueDate(),
                        invoice.getPaidAt(),
                        invoice.getPaidBy() == null ? null : invoice.getPaidBy().getUsername(),
                        receiptCodes.get(invoice.getId())))
                .toList();
    }

    private List<ApartmentPaymentHistoryRowView> resolveLedgerRows(DebtReportView report) {
        if (report.roomNumber() != null) {
            return report.paymentHistory();
        }
        DebtReportSummaryView summary = report.summary();
        return buildHistoryRows(
                invoices.findAllByPeriodYearAndPeriodMonthOrderByApartment_RoomNumberAsc(
                        summary.periodYear(), summary.periodMonth()));
    }

    private void writeDebtSheet(
            Sheet sheet,
            DebtReportView report,
            CellStyle headerStyle,
            CellStyle boldStyle,
            MoneyStyles moneyStyles) {
        DebtReportSummaryView summary = report.summary();

        writeSummaryPair(sheet, 0, "Kỳ báo cáo", formatPeriod(summary.periodMonth(), summary.periodYear()), boldStyle, null);
        writeSummaryPair(sheet, 1, "Tổng số hóa đơn", String.valueOf(summary.totalInvoices()), boldStyle, null);
        writeSummaryPair(sheet, 2, "Số căn đã nộp / còn nợ",
                summary.paidCount() + " / " + summary.unpaidCount(), boldStyle, null);
        writeSummaryMoneyPair(sheet, 3, "Tổng phải thu (VNĐ)", summary.totalBilledAmount(), boldStyle, moneyStyles);
        writeSummaryMoneyPair(sheet, 4, "Tổng đã thu (VNĐ)", summary.totalCollectedAmount(), boldStyle, moneyStyles);
        writeSummaryMoneyPair(sheet, 5, "Tổng còn nợ (VNĐ)", summary.totalUnpaidAmount(), boldStyle, moneyStyles);
        writeSummaryPair(sheet, 6, "Tỷ lệ thu (%)", summary.collectionRatePercent().toPlainString() + "%", boldStyle, null);

        String[] headers = {
                "Mã hóa đơn", "Mã căn", "Tầng", "Chủ hộ", "Diện tích (m²)",
                "Số tiền nợ (VNĐ)", "Hạn nộp", "Tình trạng"
        };
        Row headerRow = sheet.createRow(8);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        int rowIdx = 9;
        for (DebtInvoiceRowView rowData : report.unpaidInvoices()) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(rowData.invoiceCode());
            row.createCell(1).setCellValue(rowData.roomNumber());
            row.createCell(2).setCellValue(rowData.floorNumber());
            row.createCell(3).setCellValue(rowData.headFullName());
            row.createCell(4).setCellValue(rowData.areaSqm().doubleValue());
            writeMoneyCell(row.createCell(5), rowData.totalAmount(), moneyStyles);
            row.createCell(6).setCellValue(formatDate(rowData.dueDate()));
            row.createCell(7).setCellValue(rowData.overdue() ? "Quá hạn" : "Chưa nộp");
        }

        for (int col = 0; col < headers.length; col++) {
            sheet.autoSizeColumn(col);
            sheet.setColumnWidth(col, Math.min(sheet.getColumnWidth(col) + 512, 14_000));
        }
        sheet.createFreezePane(0, 9);
    }

    private void writeHistorySheet(
            Sheet sheet,
            List<ApartmentPaymentHistoryRowView> ledgerRows,
            CellStyle headerStyle,
            MoneyStyles moneyStyles) {
        String[] headers = {
                "Mã căn", "Kỳ thu", "Mã hóa đơn", "Số tiền (VNĐ)", "Trạng thái",
                "Hạn nộp", "Ngày nộp", "Người thu", "Mã biên lai"
        };
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        int rowIdx = 1;
        for (ApartmentPaymentHistoryRowView item : ledgerRows) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(item.roomNumber());
            row.createCell(1).setCellValue(formatPeriod(item.periodMonth(), item.periodYear()));
            row.createCell(2).setCellValue(item.invoiceCode());
            writeMoneyCell(row.createCell(3), item.totalAmount(), moneyStyles);
            row.createCell(4).setCellValue(item.paymentStatus() == PaymentStatus.PAID ? "Đã nộp" : "Chưa nộp");
            row.createCell(5).setCellValue(formatDate(item.dueDate()));
            row.createCell(6).setCellValue(formatDateTime(item.paidAt()));
            row.createCell(7).setCellValue(item.paidByUsername() != null ? item.paidByUsername() : "—");
            row.createCell(8).setCellValue(item.receiptCode() != null ? item.receiptCode() : "—");
        }

        for (int col = 0; col < headers.length; col++) {
            sheet.autoSizeColumn(col);
            sheet.setColumnWidth(col, Math.min(sheet.getColumnWidth(col) + 512, 14_000));
        }
        sheet.createFreezePane(0, 1);
    }

    private static void writeSummaryPair(
            Sheet sheet, int rowIndex, String label, String value, CellStyle labelStyle, CellStyle valueStyle) {
        Row row = sheet.createRow(rowIndex);
        Cell labelCell = row.createCell(0);
        labelCell.setCellValue(label);
        labelCell.setCellStyle(labelStyle);
        Cell valueCell = row.createCell(1);
        valueCell.setCellValue(value);
        if (valueStyle != null) {
            valueCell.setCellStyle(valueStyle);
        }
    }

    private static void writeSummaryMoneyPair(
            Sheet sheet, int rowIndex, String label, BigDecimal amount, CellStyle labelStyle, MoneyStyles moneyStyles) {
        Row row = sheet.createRow(rowIndex);
        Cell labelCell = row.createCell(0);
        labelCell.setCellValue(label);
        labelCell.setCellStyle(labelStyle);
        writeMoneyCell(row.createCell(1), amount, moneyStyles);
    }

    private static void writeMoneyCell(Cell cell, BigDecimal amount, MoneyStyles moneyStyles) {
        BigDecimal normalized = amount.setScale(2, RoundingMode.HALF_UP);
        boolean hasFraction = hasFraction(normalized);
        cell.setCellValue(normalized.doubleValue());
        cell.setCellStyle(hasFraction ? moneyStyles.decimalStyle() : moneyStyles.integerStyle());
    }

    private void addPdfHeader(
            Document document, DebtReportSummaryView summary, Font normal, Font bold, Font heading)
            throws DocumentException {
        Paragraph org = new Paragraph("BAN QUẢN TRỊ CHUNG CƯ BLUEMOON — VĂN PHÚ", bold);
        org.setAlignment(Element.ALIGN_CENTER);
        document.add(org);

        Paragraph motto = new Paragraph(
                "CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM\nĐộc lập - Tự do - Hạnh phúc", normal);
        motto.setAlignment(Element.ALIGN_CENTER);
        motto.setSpacingAfter(8);
        document.add(motto);

        Paragraph title = new Paragraph(
                "BÁO CÁO NỢ PHÍ BẮT BUỘC & TỔNG HỢP THU CHI KỲ "
                        + formatPeriod(summary.periodMonth(), summary.periodYear()),
                heading);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(10);
        document.add(title);
    }

    private void addPdfSummaryBlock(Document document, DebtReportSummaryView summary, Font normal, Font bold)
            throws DocumentException {
        PdfPTable table = new PdfPTable(new float[]{2.5f, 2f, 2.5f, 2f});
        table.setWidthPercentage(100);
        table.setSpacingAfter(10);
        addSummaryCell(table, "Tổng số hóa đơn:", bold);
        addSummaryCell(table, summary.totalInvoices() + " căn", normal);
        addSummaryCell(table, "Đã nộp / Còn nợ:", bold);
        addSummaryCell(table, summary.paidCount() + " / " + summary.unpaidCount(), normal);
        addSummaryCell(table, "Tổng phải thu:", bold);
        addSummaryCell(table, formatMoney(summary.totalBilledAmount()) + " VNĐ", normal);
        addSummaryCell(table, "Tổng đã thu:", bold);
        addSummaryCell(table, formatMoney(summary.totalCollectedAmount()) + " VNĐ", normal);
        addSummaryCell(table, "Tổng còn nợ:", bold);
        addSummaryCell(table, formatMoney(summary.totalUnpaidAmount()) + " VNĐ", bold);
        addSummaryCell(table, "Tỷ lệ thu:", bold);
        addSummaryCell(table, summary.collectionRatePercent().toPlainString() + " %", bold);
        document.add(table);
    }

    private void addPdfDebtTable(
            Document document, List<DebtInvoiceRowView> rows, Font normal, Font bold)
            throws DocumentException {
        Paragraph section = new Paragraph("I. DANH SÁCH CĂN HỘ CÒN NỢ PHÍ BẮT BUỘC", bold);
        section.setSpacingAfter(6);
        document.add(section);

        PdfPTable table = new PdfPTable(new float[]{0.6f, 2.3f, 1.3f, 0.8f, 2.5f, 1.2f, 1.9f, 1.5f, 1.4f});
        table.setWidthPercentage(100);
        table.setSpacingAfter(12);
        String[] headers = {
                "STT", "Mã hóa đơn", "Mã căn", "Tầng", "Chủ hộ",
                "DT (m²)", "Số tiền nợ (VNĐ)", "Hạn nộp", "Tình trạng"
        };
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, bold));
            cell.setBackgroundColor(new Color(230, 236, 245));
            cell.setPadding(5);
            table.addCell(cell);
        }
        table.setHeaderRows(1);

        if (rows.isEmpty()) {
            PdfPCell emptyCell = new PdfPCell(
                    new Phrase("Không có căn hộ nào còn nợ phí trong kỳ báo cáo.", normal));
            emptyCell.setColspan(headers.length);
            emptyCell.setPadding(6);
            table.addCell(emptyCell);
        } else {
            int stt = 1;
            for (DebtInvoiceRowView row : rows) {
                addDataCell(table, String.valueOf(stt++), normal, Element.ALIGN_CENTER);
                addDataCell(table, row.invoiceCode(), normal, Element.ALIGN_LEFT);
                addDataCell(table, row.roomNumber(), normal, Element.ALIGN_LEFT);
                addDataCell(table, String.valueOf(row.floorNumber()), normal, Element.ALIGN_CENTER);
                addDataCell(table, row.headFullName(), normal, Element.ALIGN_LEFT);
                addDataCell(table, row.areaSqm().toPlainString(), normal, Element.ALIGN_RIGHT);
                addDataCell(table, formatMoney(row.totalAmount()), normal, Element.ALIGN_RIGHT);
                addDataCell(table, formatDate(row.dueDate()), normal, Element.ALIGN_CENTER);
                addDataCell(table, row.overdue() ? "Quá hạn" : "Chưa nộp", normal, Element.ALIGN_CENTER);
            }
        }
        document.add(table);
    }

    private void addPdfHistoryTable(
            Document document,
            String roomNumber,
            List<ApartmentPaymentHistoryRowView> historyRows,
            Font normal,
            Font bold) throws DocumentException {
        Paragraph section = new Paragraph(
                "II. LỊCH SỬ THANH TOÁN THEO MÃ CĂN: " + roomNumber, bold);
        section.setSpacingAfter(6);
        document.add(section);

        PdfPTable table = new PdfPTable(new float[]{1.3f, 1.2f, 2.2f, 1.8f, 1.4f, 1.8f, 1.4f, 2.2f});
        table.setWidthPercentage(100);
        table.setSpacingAfter(12);
        String[] headers = {
                "Mã căn", "Kỳ thu", "Mã hóa đơn", "Số tiền (VNĐ)",
                "Trạng thái", "Ngày nộp", "Người thu", "Mã biên lai"
        };
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, bold));
            cell.setBackgroundColor(new Color(230, 236, 245));
            cell.setPadding(5);
            table.addCell(cell);
        }
        table.setHeaderRows(1);

        if (historyRows.isEmpty()) {
            PdfPCell emptyCell = new PdfPCell(
                    new Phrase("Không tìm thấy lịch sử hóa đơn cho căn hộ phù hợp.", normal));
            emptyCell.setColspan(headers.length);
            emptyCell.setPadding(6);
            table.addCell(emptyCell);
        } else {
            for (ApartmentPaymentHistoryRowView item : historyRows) {
                addDataCell(table, item.roomNumber(), normal, Element.ALIGN_LEFT);
                addDataCell(table, formatPeriod(item.periodMonth(), item.periodYear()), normal, Element.ALIGN_CENTER);
                addDataCell(table, item.invoiceCode(), normal, Element.ALIGN_LEFT);
                addDataCell(table, formatMoney(item.totalAmount()), normal, Element.ALIGN_RIGHT);
                addDataCell(table, item.paymentStatus() == PaymentStatus.PAID ? "Đã nộp" : "Chưa nộp",
                        normal, Element.ALIGN_CENTER);
                addDataCell(table, formatDateTime(item.paidAt()), normal, Element.ALIGN_CENTER);
                addDataCell(table, item.paidByUsername() != null ? item.paidByUsername() : "—",
                        normal, Element.ALIGN_LEFT);
                addDataCell(table, item.receiptCode() != null ? item.receiptCode() : "—",
                        normal, Element.ALIGN_LEFT);
            }
        }
        document.add(table);
    }

    private void addPdfSignatures(Document document, Font normal, Font bold) throws DocumentException {
        PdfPTable sigTable = new PdfPTable(new float[]{1f, 1f});
        sigTable.setWidthPercentage(100);
        sigTable.setSpacingBefore(12);

        PdfPCell left = new PdfPCell(new Phrase("NGƯỜI LẬP BIỂU / KẾ TOÁN\n(Ký, ghi rõ họ tên)", bold));
        left.setBorder(0);
        left.setHorizontalAlignment(Element.ALIGN_CENTER);
        sigTable.addCell(left);

        String dateLine = "Hà Nội, ngày " + LocalDate.now(clock).format(DATE_FORMAT);
        PdfPCell right = new PdfPCell(new Phrase(
                dateLine + "\nTM. BAN QUẢN TRỊ CHUNG CƯ\n(Ký, ghi rõ họ tên)", normal));
        right.setBorder(0);
        right.setHorizontalAlignment(Element.ALIGN_CENTER);
        sigTable.addCell(right);

        document.add(sigTable);
    }

    private static void addSummaryCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(4);
        table.addCell(cell);
    }

    private static void addDataCell(PdfPTable table, String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(4);
        cell.setHorizontalAlignment(alignment);
        table.addCell(cell);
    }

    private static CellStyle createHeaderStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private static CellStyle createBoldStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    private static MoneyStyles createMoneyStyles(XSSFWorkbook workbook) {
        DataFormat format = workbook.createDataFormat();
        CellStyle integerStyle = workbook.createCellStyle();
        integerStyle.setDataFormat(format.getFormat("#,##0"));
        CellStyle decimalStyle = workbook.createCellStyle();
        decimalStyle.setDataFormat(format.getFormat("#,##0.00"));
        return new MoneyStyles(integerStyle, decimalStyle);
    }

    private record MoneyStyles(CellStyle integerStyle, CellStyle decimalStyle) {
    }

    private static BaseFont loadVietnameseFont() throws IOException, DocumentException {
        try (InputStream input = new ClassPathResource(FONT_RESOURCE).getInputStream()) {
            return BaseFont.createFont(
                    "NotoSans-Regular.ttf",
                    BaseFont.IDENTITY_H,
                    BaseFont.EMBEDDED,
                    true,
                    input.readAllBytes(),
                    null);
        }
    }

    private static String formatPeriod(int month, int year) {
        return String.format(Locale.ROOT, "%02d/%d", month, year);
    }

    private static String formatDate(LocalDate date) {
        return date == null ? "—" : DATE_FORMAT.format(date);
    }

    private static String formatDateTime(OffsetDateTime dateTime) {
        return dateTime == null ? "—" : DATE_TIME_FORMAT.format(dateTime);
    }

    private static String formatMoney(BigDecimal amount) {
        BigDecimal normalized = amount.setScale(2, RoundingMode.HALF_UP);
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.ROOT);
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        boolean hasFraction = hasFraction(normalized);
        DecimalFormat formatter = new DecimalFormat(hasFraction ? "#,##0.00" : "#,##0", symbols);
        return formatter.format(hasFraction ? normalized : normalized.setScale(0, RoundingMode.UNNECESSARY));
    }

    private static boolean hasFraction(BigDecimal normalizedAmount) {
        return normalizedAmount.stripTrailingZeros().scale() > 0;
    }

    private CampaignFund validateFundFilter(FundReportFilterForm filter) {
        if (filter.fundId() != null && filter.fundId() <= 0) {
            throw new IllegalArgumentException("Mã đợt vận động không hợp lệ.");
        }
        if (filter.fromDate() != null && filter.toDate() != null
                && filter.fromDate().isAfter(filter.toDate())) {
            throw new IllegalArgumentException("Ngày bắt đầu không được sau ngày kết thúc.");
        }
        if ((filter.minFloor() != null && (filter.minFloor() < 1 || filter.minFloor() > 30))
                || (filter.maxFloor() != null && (filter.maxFloor() < 1 || filter.maxFloor() > 30))) {
            throw new IllegalArgumentException("Số tầng lọc phải nằm trong khoảng 1 đến 30.");
        }
        if (filter.minFloor() != null && filter.maxFloor() != null
                && filter.minFloor() > filter.maxFloor()) {
            throw new IllegalArgumentException("Tầng bắt đầu không được lớn hơn tầng kết thúc.");
        }
        if (filter.fundId() == null) {
            return null;
        }
        return campaignFunds.findById(filter.fundId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đợt vận động đã chọn."));
    }

    private Map<Long, Person> loadActiveHeads(List<FundContribution> matched) {
        if (matched.isEmpty()) {
            return Map.of();
        }
        List<Long> apartmentIds = matched.stream()
                .map(c -> c.getApartment().getId())
                .distinct()
                .toList();
        Map<Long, Person> result = new HashMap<>();
        for (Household household : households.findAllByApartment_IdInAndStatus(
                apartmentIds, HouseholdStatus.ACTIVE)) {
            result.put(household.getApartment().getId(), household.getHeadPerson());
        }
        return result;
    }

    private Map<Long, String> loadFundReceiptCodes(List<FundContribution> matched) {
        List<Long> contributionIds = matched.stream()
                .map(FundContribution::getId)
                .toList();
        return receipts.findCodesByFundContributionIds(contributionIds, ReceiptType.VOLUNTARY_FUND).stream()
                .collect(Collectors.toMap(
                        ReceiptRepository.FundReceiptCode::getFundContributionId,
                        ReceiptRepository.FundReceiptCode::getReceiptCode,
                        (first, ignored) -> first));
    }

    private static FundContributionRowView toFundContributionRow(
            FundContribution contribution, Person head, String receiptCode, boolean publicMode) {
        String displayName = head != null && head.getFullName() != null
                ? head.getFullName()
                : contribution.getContributorName();
        return new FundContributionRowView(
                contribution.getId(),
                contribution.getFund().getFundCode(),
                contribution.getFund().getFundName(),
                contribution.getApartment().getRoomNumber(),
                contribution.getApartment().getFloorNumber(),
                displayName,
                publicMode || head == null ? null : head.getNationalId(),
                publicMode || head == null ? null : head.getPhone(),
                contribution.getAmount(),
                publicMode ? null : contribution.getPaymentMethod(),
                publicMode ? null : receiptCode,
                contribution.getContributedAt());
    }

    private void writeFundSummarySheet(
            Sheet sheet,
            FundReportSummaryView summary,
            CellStyle boldStyle,
            MoneyStyles moneyStyles) {
        writeSummaryPair(sheet, 0, "Đợt vận động", formatFundScope(summary), boldStyle, null);
        writeSummaryPair(sheet, 1, "Khoảng thời gian", formatDateRange(summary.fromDate(), summary.toDate()),
                boldStyle, null);
        writeSummaryPair(sheet, 2, "Khoảng tầng", formatFloorRange(summary.minFloor(), summary.maxFloor()),
                boldStyle, null);
        writeSummaryPair(sheet, 3, "Chế độ xuất",
                summary.publicMode() ? "Công khai sảnh (Ẩn CCCD/SĐT - NĐ 13/2023)" : "Đối soát nội bộ",
                boldStyle, null);
        writeSummaryMoneyPair(sheet, 4, "Tổng số tiền đã thu (VNĐ)",
                summary.totalCollectedAmount(), boldStyle, moneyStyles);
        writeSummaryPair(sheet, 5, "Số lượt đóng góp", String.valueOf(summary.contributionCount()),
                boldStyle, null);
        writeSummaryPair(sheet, 6, "Số căn hộ tham gia",
                summary.participatingApartmentCount() + " / " + summary.totalBuildingApartments(),
                boldStyle, null);
        writeSummaryPair(sheet, 7, "Tỷ lệ tham gia toàn tòa nhà (%)",
                summary.participationRatePercent().toPlainString() + "%", boldStyle, null);

        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
        sheet.setColumnWidth(0, Math.min(sheet.getColumnWidth(0) + 512, 12_000));
        sheet.setColumnWidth(1, Math.min(sheet.getColumnWidth(1) + 512, 16_000));
    }

    private void writeFundContributionsSheet(
            Sheet sheet,
            boolean publicMode,
            List<FundContributionRowView> rows,
            CellStyle headerStyle,
            MoneyStyles moneyStyles) {
        String[] headers = publicMode
                ? new String[]{"STT", "Mã căn", "Họ và tên", "Đợt vận động", "Số tiền (VNĐ)"}
                : new String[]{"STT", "Mã căn", "Tầng", "Đợt vận động", "Họ và tên",
                        "CCCD", "Số điện thoại", "Số tiền (VNĐ)", "Hình thức",
                        "Mã biên lai", "Thời gian đóng góp"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        int rowIdx = 1;
        int stt = 1;
        for (FundContributionRowView item : rows) {
            Row row = sheet.createRow(rowIdx++);
            if (publicMode) {
                row.createCell(0).setCellValue(stt++);
                row.createCell(1).setCellValue(item.roomNumber());
                row.createCell(2).setCellValue(item.displayName());
                row.createCell(3).setCellValue(item.fundName());
                writeMoneyCell(row.createCell(4), item.amount(), moneyStyles);
            } else {
                row.createCell(0).setCellValue(stt++);
                row.createCell(1).setCellValue(item.roomNumber());
                row.createCell(2).setCellValue(item.floorNumber());
                row.createCell(3).setCellValue(item.fundName());
                row.createCell(4).setCellValue(item.displayName());
                row.createCell(5).setCellValue(item.headNationalId() != null ? item.headNationalId() : "—");
                row.createCell(6).setCellValue(item.headPhone() != null ? item.headPhone() : "—");
                writeMoneyCell(row.createCell(7), item.amount(), moneyStyles);
                row.createCell(8).setCellValue(formatPaymentMethod(item.paymentMethod()));
                row.createCell(9).setCellValue(item.receiptCode() != null ? item.receiptCode() : "—");
                row.createCell(10).setCellValue(formatDateTime(item.contributedAt()));
            }
        }

        for (int col = 0; col < headers.length; col++) {
            sheet.autoSizeColumn(col);
            sheet.setColumnWidth(col, Math.min(sheet.getColumnWidth(col) + 512, 14_000));
        }
        sheet.createFreezePane(0, 1);
    }

    private void addFundPdfHeader(
            Document document, FundReportSummaryView summary, Font normal, Font bold, Font heading)
            throws DocumentException {
        Paragraph org = new Paragraph("BAN QUẢN TRỊ CHUNG CƯ BLUEMOON — VĂN PHÚ", bold);
        org.setAlignment(Element.ALIGN_CENTER);
        document.add(org);

        Paragraph motto = new Paragraph(
                "CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM\nĐộc lập - Tự do - Hạnh phúc", normal);
        motto.setAlignment(Element.ALIGN_CENTER);
        motto.setSpacingAfter(8);
        document.add(motto);

        String titleText = summary.publicMode()
                ? "DANH SÁCH CÔNG KHAI ĐÓNG GÓP QUỸ TỰ NGUYỆN"
                : "BÁO CÁO TỔNG KẾT ĐỢT VẬN ĐỘNG QUỸ TỰ NGUYỆN";
        Paragraph title = new Paragraph(titleText, heading);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(summary.publicMode() ? 4 : 10);
        document.add(title);

        if (summary.publicMode()) {
            Paragraph notice = new Paragraph(
                    "Chế độ công khai sảnh — Đã ẩn CCCD và số điện thoại theo Nghị định 13/2023/NĐ-CP",
                    normal);
            notice.setAlignment(Element.ALIGN_CENTER);
            notice.setSpacingAfter(10);
            document.add(notice);
        }
    }

    private void addFundPdfSummaryBlock(
            Document document, FundReportSummaryView summary, Font normal, Font bold)
            throws DocumentException {
        PdfPTable table = new PdfPTable(new float[]{2.4f, 2.6f, 2.4f, 2.2f});
        table.setWidthPercentage(100);
        table.setSpacingAfter(10);
        addSummaryCell(table, "Đợt vận động:", bold);
        addSummaryCell(table, formatFundScope(summary), normal);
        addSummaryCell(table, "Khoảng thời gian:", bold);
        addSummaryCell(table, formatDateRange(summary.fromDate(), summary.toDate()), normal);
        addSummaryCell(table, "Khoảng tầng:", bold);
        addSummaryCell(table, formatFloorRange(summary.minFloor(), summary.maxFloor()), normal);
        addSummaryCell(table, "Tổng số tiền đã thu:", bold);
        addSummaryCell(table, formatMoney(summary.totalCollectedAmount()) + " VNĐ", bold);
        addSummaryCell(table, "Số căn tham gia:", bold);
        addSummaryCell(table, summary.participatingApartmentCount() + " / "
                + summary.totalBuildingApartments() + " căn", normal);
        addSummaryCell(table, "Tỷ lệ tham gia:", bold);
        addSummaryCell(table, summary.participationRatePercent().toPlainString() + " %", bold);
        document.add(table);
    }

    private void addFundPdfTable(
            Document document,
            boolean publicMode,
            List<FundContributionRowView> rows,
            Font normal,
            Font bold) throws DocumentException {
        float[] widths = publicMode
                ? new float[]{0.8f, 1.5f, 3.2f, 3.0f, 2.2f}
                : new float[]{0.6f, 1.2f, 2.3f, 2.2f, 1.7f, 1.4f, 1.8f, 1.9f, 1.7f};
        String[] headers = publicMode
                ? new String[]{"STT", "Mã căn", "Họ và tên", "Đợt vận động", "Số tiền (VNĐ)"}
                : new String[]{"STT", "Mã căn", "Đợt vận động", "Họ và tên",
                        "CCCD", "Số điện thoại", "Số tiền (VNĐ)", "Mã biên lai", "Ngày thu"};

        PdfPTable table = new PdfPTable(widths);
        table.setWidthPercentage(100);
        table.setSpacingAfter(12);
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, bold));
            cell.setBackgroundColor(new Color(230, 236, 245));
            cell.setPadding(5);
            table.addCell(cell);
        }
        table.setHeaderRows(1);

        if (rows.isEmpty()) {
            PdfPCell emptyCell = new PdfPCell(
                    new Phrase("Không có dữ liệu đóng góp quỹ phù hợp bộ lọc.", normal));
            emptyCell.setColspan(headers.length);
            emptyCell.setPadding(6);
            table.addCell(emptyCell);
        } else {
            int stt = 1;
            for (FundContributionRowView item : rows) {
                if (publicMode) {
                    addDataCell(table, String.valueOf(stt++), normal, Element.ALIGN_CENTER);
                    addDataCell(table, item.roomNumber(), normal, Element.ALIGN_LEFT);
                    addDataCell(table, item.displayName(), normal, Element.ALIGN_LEFT);
                    addDataCell(table, item.fundName(), normal, Element.ALIGN_LEFT);
                    addDataCell(table, formatMoney(item.amount()), normal, Element.ALIGN_RIGHT);
                } else {
                    addDataCell(table, String.valueOf(stt++), normal, Element.ALIGN_CENTER);
                    addDataCell(table, item.roomNumber(), normal, Element.ALIGN_LEFT);
                    addDataCell(table, item.fundName(), normal, Element.ALIGN_LEFT);
                    addDataCell(table, item.displayName(), normal, Element.ALIGN_LEFT);
                    addDataCell(table, item.headNationalId() != null ? item.headNationalId() : "—",
                            normal, Element.ALIGN_CENTER);
                    addDataCell(table, item.headPhone() != null ? item.headPhone() : "—",
                            normal, Element.ALIGN_CENTER);
                    addDataCell(table, formatMoney(item.amount()), normal, Element.ALIGN_RIGHT);
                    addDataCell(table, item.receiptCode() != null ? item.receiptCode() : "—",
                            normal, Element.ALIGN_LEFT);
                    addDataCell(table, formatDateTime(item.contributedAt()), normal, Element.ALIGN_CENTER);
                }
            }
        }
        document.add(table);
    }

    private void addFundPdfSignatures(Document document, Font normal, Font bold) throws DocumentException {
        PdfPTable sigTable = new PdfPTable(new float[]{1f, 1f});
        sigTable.setWidthPercentage(100);
        sigTable.setSpacingBefore(12);

        PdfPCell left = new PdfPCell(new Phrase("ĐẠI DIỆN TỔ DÂN PHỐ\n(Ký, ghi rõ họ tên)", bold));
        left.setBorder(0);
        left.setHorizontalAlignment(Element.ALIGN_CENTER);
        sigTable.addCell(left);

        String dateLine = "Hà Nội, ngày " + LocalDate.now(clock).format(DATE_FORMAT);
        PdfPCell right = new PdfPCell(new Phrase(
                dateLine + "\nTM. BAN QUẢN TRỊ CHUNG CƯ BLUEMOON\n(Ký, đóng dấu và ghi rõ họ tên)", bold));
        right.setBorder(0);
        right.setHorizontalAlignment(Element.ALIGN_CENTER);
        sigTable.addCell(right);

        document.add(sigTable);
    }

    private static String formatFundScope(FundReportSummaryView summary) {
        return summary.fundName() != null ? summary.fundName() : "Tất cả đợt vận động";
    }

    private static String formatDateRange(LocalDate fromDate, LocalDate toDate) {
        if (fromDate == null && toDate == null) {
            return "Toàn thời gian";
        }
        String fromText = fromDate != null ? DATE_FORMAT.format(fromDate) : "...";
        String toText = toDate != null ? DATE_FORMAT.format(toDate) : "...";
        return fromText + " - " + toText;
    }

    private static String formatFloorRange(Integer minFloor, Integer maxFloor) {
        if (minFloor == null && maxFloor == null) {
            return "Tất cả tầng (1 - 30)";
        }
        String minText = minFloor != null ? String.valueOf(minFloor) : "1";
        String maxText = maxFloor != null ? String.valueOf(maxFloor) : "30";
        return "Tầng " + minText + " - " + maxText;
    }

    private static String formatPaymentMethod(PaymentMethod method) {
        if (method == null) {
            return "—";
        }
        return method == PaymentMethod.CASH ? "Tiền mặt" : "Chuyển khoản";
    }
}
