package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.DebtReportView;
import com.bluemoon.bfms.dto.FundContributionRowView;
import com.bluemoon.bfms.dto.FundReportFilterForm;
import com.bluemoon.bfms.dto.FundReportView;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.CampaignFund;
import com.bluemoon.bfms.model.FundContribution;
import com.bluemoon.bfms.model.Household;
import com.bluemoon.bfms.model.HouseholdStatus;
import com.bluemoon.bfms.model.Invoice;
import com.bluemoon.bfms.model.PaymentMethod;
import com.bluemoon.bfms.model.PaymentStatus;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.model.ReceiptType;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.CampaignFundRepository;
import com.bluemoon.bfms.repository.FundContributionRepository;
import com.bluemoon.bfms.repository.HouseholdRepository;
import com.bluemoon.bfms.repository.InvoiceRepository;
import com.bluemoon.bfms.repository.ReceiptRepository;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Kiểm thử đơn vị cho {@link FinancialReportService} (#P34 / US-011).
 */
@ExtendWith(MockitoExtension.class)
class FinancialReportServiceTest {
    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-16T03:00:00Z"), ZoneOffset.UTC);

    @Mock private InvoiceRepository invoiceRepository;
    @Mock private ReceiptRepository receiptRepository;
    @Mock private HouseholdRepository householdRepository;
    @Mock private FundContributionRepository fundContributionRepository;
    @Mock private CampaignFundRepository campaignFundRepository;
    @Mock private ApartmentRepository apartmentRepository;

    private FinancialReportService service;

    @BeforeEach
    void setUp() {
        service = new FinancialReportService(
                invoiceRepository,
                receiptRepository,
                householdRepository,
                fundContributionRepository,
                campaignFundRepository,
                apartmentRepository,
                FIXED_CLOCK);
    }

    @Test
    void resolvePeriodDefaultsMissingPartsFromClockAndRejectsOutOfBounds() {
        assertEquals(YearMonth.of(2026, 12), service.resolvePeriod(null, null));
        assertEquals(YearMonth.of(2026, 11), service.resolvePeriod(11, null));
        assertEquals(YearMonth.of(2025, 12), service.resolvePeriod(null, 2025));

        assertThrows(IllegalArgumentException.class, () -> service.resolvePeriod(0, 2026));
        assertThrows(IllegalArgumentException.class, () -> service.resolvePeriod(13, 2026));
        assertThrows(IllegalArgumentException.class, () -> service.resolvePeriod(1, 2019));
        assertThrows(IllegalArgumentException.class, () -> service.resolvePeriod(1, 2101));
    }

    @Test
    void getDebtReportComputesSummaryOverdueHeadsAndSkipsBlankRoomHistoryQuery() {
        Apartment apt601 = apartment(1L, "P.601", 6, "75.50");
        Apartment apt602 = apartment(2L, "P.602", 6, "85.00");
        Apartment apt701 = apartment(3L, "P.701", 7, "75.50");

        User cashier = mock(User.class);

        Invoice paid601 = invoice(10L, "INV-202612-P601", apt601, 12, 2026, "1170250.00",
                PaymentStatus.PAID, LocalDate.of(2026, 12, 10),
                OffsetDateTime.parse("2026-12-05T09:30:00+07:00"), cashier);
        Invoice unpaid602Overdue = invoice(11L, "INV-202612-P602", apt602, 12, 2026, "1317500.00",
                PaymentStatus.UNPAID, LocalDate.of(2026, 12, 15), null, null);
        Invoice unpaid701DueToday = invoice(12L, "INV-202612-P701", apt701, 12, 2026, "1170250.00",
                PaymentStatus.UNPAID, LocalDate.of(2026, 12, 16), null, null);

        when(invoiceRepository.findAllByPeriodYearAndPeriodMonthOrderByApartment_RoomNumberAsc(2026, 12))
                .thenReturn(List.of(paid601, unpaid602Overdue, unpaid701DueToday));

        Person head602 = new Person("Lê Bình Mẫu", "000000000003", "0900000003", null);
        Household household602 = new Household(apt602, head602, "HK-BM-00602", LocalDate.of(2026, 10, 1));
        when(householdRepository.findAllByApartment_IdInAndStatus(
                List.of(2L, 3L), HouseholdStatus.ACTIVE))
                .thenReturn(List.of(household602));

        DebtReportView view = service.getDebtReport(null, null, "   ");

        assertNull(view.roomNumber());
        assertTrue(view.paymentHistory().isEmpty());
        verify(invoiceRepository, never())
                .findAllByApartment_RoomNumberContainingIgnoreCaseOrderByPeriodYearDescPeriodMonthDescIdAsc(any());

        assertEquals(12, view.summary().periodMonth());
        assertEquals(2026, view.summary().periodYear());
        assertEquals(3L, view.summary().totalInvoices());
        assertEquals(1L, view.summary().paidCount());
        assertEquals(2L, view.summary().unpaidCount());
        assertEquals(new BigDecimal("3658000.00"), view.summary().totalBilledAmount());
        assertEquals(new BigDecimal("1170250.00"), view.summary().totalCollectedAmount());
        assertEquals(new BigDecimal("2487750.00"), view.summary().totalUnpaidAmount());
        assertEquals(new BigDecimal("31.99"), view.summary().collectionRatePercent());

        assertEquals(2, view.unpaidInvoices().size());
        assertEquals("Lê Bình Mẫu", view.unpaidInvoices().get(0).headFullName());
        assertTrue(view.unpaidInvoices().get(0).overdue());
        assertEquals("—", view.unpaidInvoices().get(1).headFullName());
        assertFalse(view.unpaidInvoices().get(1).overdue());
    }

    @Test
    void getDebtReportTrimsRoomNumberAndLoadsMandatoryReceiptCodesOnly() {
        Apartment apt601 = apartment(1L, "P.601", 6, "75.50");
        User cashier = mock(User.class);
        when(cashier.getUsername()).thenReturn("thuquy");

        Invoice invDec = invoice(10L, "INV-202612-P601", apt601, 12, 2026, "1170250.00",
                PaymentStatus.UNPAID, LocalDate.of(2026, 12, 20), null, null);
        Invoice invNov = invoice(9L, "INV-202611-P601", apt601, 11, 2026, "1170250.00",
                PaymentStatus.PAID, LocalDate.of(2026, 11, 15),
                OffsetDateTime.parse("2026-11-05T09:30:00+07:00"), cashier);

        when(invoiceRepository.findAllByPeriodYearAndPeriodMonthOrderByApartment_RoomNumberAsc(2026, 12))
                .thenReturn(List.of());
        when(invoiceRepository.findAllByApartment_RoomNumberContainingIgnoreCaseOrderByPeriodYearDescPeriodMonthDescIdAsc(
                "P.601"))
                .thenReturn(List.of(invDec, invNov));

        ReceiptRepository.InvoiceReceiptCode codeRow = mock(ReceiptRepository.InvoiceReceiptCode.class);
        when(codeRow.getInvoiceId()).thenReturn(9L);
        when(codeRow.getReceiptCode()).thenReturn("REC-INV-9");
        when(receiptRepository.findCodesByInvoiceIds(List.of(9L), ReceiptType.MANDATORY_FEE))
                .thenReturn(List.of(codeRow));

        DebtReportView view = service.getDebtReport(12, 2026, "  P.601 ");

        assertEquals(new BigDecimal("0.00"), view.summary().collectionRatePercent());
        assertEquals("P.601", view.roomNumber());
        assertEquals(2, view.paymentHistory().size());
        assertEquals(PaymentStatus.UNPAID, view.paymentHistory().get(0).paymentStatus());
        assertNull(view.paymentHistory().get(0).receiptCode());
        assertEquals("REC-INV-9", view.paymentHistory().get(1).receiptCode());
        assertEquals("thuquy", view.paymentHistory().get(1).paidByUsername());
    }

    @Test
    void exportExcelAndPdfContainVietnameseDebtAndHistoryData() throws Exception {
        Apartment apt602 = apartment(2L, "P.602", 6, "85.00");
        User cashier = mock(User.class);
        when(cashier.getUsername()).thenReturn("thuquy");

        Invoice unpaid602 = invoice(11L, "INV-202612-P602", apt602, 12, 2026, "1317500.00",
                PaymentStatus.UNPAID, LocalDate.of(2026, 12, 15), null, null);
        Invoice paid602Nov = invoice(8L, "INV-202611-P602", apt602, 11, 2026, "1317500.00",
                PaymentStatus.PAID, LocalDate.of(2026, 11, 15),
                OffsetDateTime.parse("2026-11-04T10:00:00+07:00"), cashier);

        when(invoiceRepository.findAllByPeriodYearAndPeriodMonthOrderByApartment_RoomNumberAsc(2026, 12))
                .thenReturn(List.of(unpaid602));
        when(householdRepository.findAllByApartment_IdInAndStatus(List.of(2L), HouseholdStatus.ACTIVE))
                .thenReturn(List.of());
        when(invoiceRepository.findAllByApartment_RoomNumberContainingIgnoreCaseOrderByPeriodYearDescPeriodMonthDescIdAsc(
                "P.602"))
                .thenReturn(List.of(unpaid602, paid602Nov));
        ReceiptRepository.InvoiceReceiptCode codeRow = mock(ReceiptRepository.InvoiceReceiptCode.class);
        when(codeRow.getInvoiceId()).thenReturn(8L);
        when(codeRow.getReceiptCode()).thenReturn("REC-INV-8");
        when(receiptRepository.findCodesByInvoiceIds(List.of(8L), ReceiptType.MANDATORY_FEE))
                .thenReturn(List.of(codeRow));

        byte[] xlsx = service.exportDebtReportExcel(12, 2026, "P.602");
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(xlsx))) {
            assertEquals("Danh sách nợ phí", wb.getSheetAt(0).getSheetName());
            assertEquals("Lịch sử thanh toán", wb.getSheetAt(1).getSheetName());
            assertEquals("INV-202612-P602", wb.getSheetAt(0).getRow(9).getCell(0).getStringCellValue());
            assertEquals("REC-INV-8", wb.getSheetAt(1).getRow(2).getCell(8).getStringCellValue());
        }

        byte[] pdf = service.exportDebtReportPdf(12, 2026, "P.602");
        assertTrue(pdf.length > 0);
        assertEquals('%', (char) pdf[0]);
        assertEquals('P', (char) pdf[1]);
        assertEquals('D', (char) pdf[2]);
        assertEquals('F', (char) pdf[3]);

        try (PdfReader reader = new PdfReader(pdf)) {
            String text = new PdfTextExtractor(reader).getTextFromPage(1);
            assertTrue(text.contains("BÁO CÁO NỢ PHÍ BẮT BUỘC"));
            assertTrue(text.contains("INV-202612-P602"));
            assertTrue(text.contains("REC-INV-8"));
        }
    }

    @Test
    void exportExcelWithoutRoomNumberReconcilesPeriodAndPdfHandlesEmptyUnpaidList() throws Exception {
        when(invoiceRepository.findAllByPeriodYearAndPeriodMonthOrderByApartment_RoomNumberAsc(2026, 12))
                .thenReturn(List.of());

        byte[] xlsx = service.exportDebtReportExcel(12, 2026, null);
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(xlsx))) {
            assertEquals(2, wb.getNumberOfSheets());
            assertEquals(0, wb.getSheetAt(1).getLastRowNum());
        }

        byte[] pdf = service.exportDebtReportPdf(12, 2026, null);
        try (PdfReader reader = new PdfReader(pdf)) {
            String text = new PdfTextExtractor(reader).getTextFromPage(1);
            assertTrue(text.contains("Không có căn hộ nào còn nợ phí trong kỳ báo cáo."));
        }
    }

    @Test
    void getFundReportFiltersCalculatesRateAndExcludesZeroFromParticipationCount() {
        User creator = mock(User.class);
        CampaignFund fund = spy(new CampaignFund(
                "FUND-2026-01", "Quỹ Vì Người Nghèo",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                "Ủng hộ hộ nghèo", "MTTQ Phường", new BigDecimal("10000000.00"), creator));
        lenient().when(fund.getId()).thenReturn(5L);

        Apartment apt601 = apartment(1L, "P.601", 6, "75.50");
        Apartment apt602 = apartment(2L, "P.602", 6, "85.00");
        Apartment apt701 = apartment(3L, "P.701", 7, "75.50");

        FundContribution c1 = contribution(101L, fund, apt601, "Trần Lan", "200000.00",
                PaymentMethod.CASH, OffsetDateTime.parse("2026-12-05T10:00:00+07:00"), creator);
        FundContribution c2 = contribution(102L, fund, apt601, "Trần Lan", "300000.00",
                PaymentMethod.BANK_TRANSFER, OffsetDateTime.parse("2026-12-06T11:00:00+07:00"), creator);
        FundContribution cZero = contribution(103L, fund, apt602, "Lê Bình", "0.00",
                PaymentMethod.CASH, OffsetDateTime.parse("2026-12-07T09:00:00+07:00"), creator);
        FundContribution c3 = contribution(104L, fund, apt701, "Vũ Minh", "500000.00",
                PaymentMethod.BANK_TRANSFER, OffsetDateTime.parse("2026-12-08T15:00:00+07:00"), creator);

        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 12, 15);
        when(campaignFundRepository.findById(5L)).thenReturn(Optional.of(fund));
        when(fundContributionRepository.searchForReport(
                5L,
                OffsetDateTime.parse("2026-12-01T00:00:00+07:00"),
                OffsetDateTime.parse("2026-12-16T00:00:00+07:00"),
                6, 10))
                .thenReturn(List.of(c1, c2, cZero, c3));
        when(apartmentRepository.count()).thenReturn(20L);

        Person head601 = new Person("Trần Lan Mẫu", "001090001111", "0911111111", null);
        when(householdRepository.findAllByApartment_IdInAndStatus(
                List.of(1L, 2L, 3L), HouseholdStatus.ACTIVE))
                .thenReturn(List.of(new Household(apt601, head601, "HK-601", LocalDate.of(2026, 10, 1))));

        ReceiptRepository.FundReceiptCode rec101 = mock(ReceiptRepository.FundReceiptCode.class);
        when(rec101.getFundContributionId()).thenReturn(101L);
        when(rec101.getReceiptCode()).thenReturn("REC-FUND-101");
        when(receiptRepository.findCodesByFundContributionIds(
                List.of(101L, 102L, 103L, 104L), ReceiptType.VOLUNTARY_FUND))
                .thenReturn(List.of(rec101));

        FundReportView report = service.getFundReport(
                new FundReportFilterForm(5L, from, to, 6, 10, false));

        assertEquals(new BigDecimal("1000000.00"), report.summary().totalCollectedAmount());
        assertEquals(4L, report.summary().contributionCount());
        assertEquals(2L, report.summary().participatingApartmentCount());
        assertEquals(20L, report.summary().totalBuildingApartments());
        assertEquals(new BigDecimal("10.00"), report.summary().participationRatePercent());
        assertFalse(report.summary().publicMode());

        FundContributionRowView firstRow = report.contributions().get(0);
        assertEquals("Trần Lan Mẫu", firstRow.displayName());
        assertEquals("001090001111", firstRow.headNationalId());
        assertEquals("0911111111", firstRow.headPhone());
        assertEquals("REC-FUND-101", firstRow.receiptCode());

        // Fallback tên người nộp khi căn hộ chưa có hộ gia đình hoạt động.
        assertEquals("Lê Bình", report.contributions().get(2).displayName());
        verifyNoInteractions(invoiceRepository);
    }

    @Test
    void getFundReportRejectsInvalidFiltersAndMissingCampaign() {
        assertThrows(IllegalArgumentException.class, () -> service.getFundReport(
                new FundReportFilterForm(0L, null, null, null, null, false)));
        when(campaignFundRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.getFundReport(
                new FundReportFilterForm(999L, null, null, null, null, false)));
        assertThrows(IllegalArgumentException.class, () -> service.getFundReport(
                new FundReportFilterForm(null, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 1), null, null, false)));
        assertThrows(IllegalArgumentException.class, () -> service.getFundReport(
                new FundReportFilterForm(null, null, null, 0, 10, false)));
        assertThrows(IllegalArgumentException.class, () -> service.getFundReport(
                new FundReportFilterForm(null, null, null, 1, 31, false)));
        assertThrows(IllegalArgumentException.class, () -> service.getFundReport(
                new FundReportFilterForm(null, null, null, 15, 6, false)));
    }

    @Test
    void publicModeMasksNationalIdAndPhoneInDtoExcelAndPdfWhileIncludingSignatures() throws Exception {
        User creator = mock(User.class);
        CampaignFund fund = spy(new CampaignFund(
                "FUND-2026-PUBLIC", "Quỹ Biển Đảo",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                null, null, null, creator));
        lenient().when(fund.getId()).thenReturn(7L);

        Apartment apt601 = apartment(1L, "P.601", 6, "75.50");
        FundContribution item = contribution(201L, fund, apt601, "Trần Lan", "500000.00",
                PaymentMethod.CASH, OffsetDateTime.parse("2026-12-10T09:00:00+07:00"), creator);

        when(fundContributionRepository.searchForReport(null, null, null, null, null))
                .thenReturn(List.of(item));
        when(apartmentRepository.count()).thenReturn(0L);
        Person head = new Person("Trần Lan Mẫu", "001090009999", "0912345678", null);
        when(householdRepository.findAllByApartment_IdInAndStatus(List.of(1L), HouseholdStatus.ACTIVE))
                .thenReturn(List.of(new Household(apt601, head, "HK-PUB-601", LocalDate.of(2026, 10, 1))));

        FundReportFilterForm publicFilter = new FundReportFilterForm(null, null, null, null, null, true);
        FundReportView report = service.getFundReport(publicFilter);

        assertEquals(new BigDecimal("0.00"), report.summary().participationRatePercent());
        assertEquals(1, report.contributions().size());
        FundContributionRowView row = report.contributions().getFirst();
        assertNull(row.headNationalId());
        assertNull(row.headPhone());
        assertNull(row.paymentMethod());
        assertNull(row.receiptCode());
        assertEquals("Trần Lan Mẫu", row.displayName());
        verify(receiptRepository, never()).findCodesByFundContributionIds(any(), any());

        byte[] xlsx = service.exportFundReportExcel(publicFilter);
        StringBuilder excelText = new StringBuilder();
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(xlsx))) {
            assertEquals("Tổng hợp Quỹ", wb.getSheetAt(0).getSheetName());
            Sheet listSheet = wb.getSheetAt(1);
            assertEquals("Danh sách đóng góp", listSheet.getSheetName());
            assertEquals(5, listSheet.getRow(0).getLastCellNum());
            for (int s = 0; s < wb.getNumberOfSheets(); s++) {
                for (Row r : wb.getSheetAt(s)) {
                    for (Cell c : r) {
                        excelText.append(c.toString()).append(' ');
                    }
                }
            }
        }
        String allExcel = excelText.toString();
        assertFalse(allExcel.contains("001090009999"));
        assertFalse(allExcel.contains("0912345678"));
        assertTrue(allExcel.contains("P.601"));
        assertTrue(allExcel.contains("Trần Lan Mẫu"));

        byte[] pdf = service.exportFundReportPdf(publicFilter);
        try (PdfReader reader = new PdfReader(pdf)) {
            String pdfText = new PdfTextExtractor(reader).getTextFromPage(1);
            assertFalse(pdfText.contains("001090009999"));
            assertFalse(pdfText.contains("0912345678"));
            assertTrue(pdfText.contains("DANH SÁCH CÔNG KHAI ĐÓNG GÓP QUỸ TỰ NGUYỆN"));
            assertTrue(pdfText.contains("P.601"));
            assertTrue(pdfText.contains("Trần Lan Mẫu"));
            assertTrue(pdfText.contains("500.000"));
            assertTrue(pdfText.contains("TỔ DÂN PHỐ"));
            assertTrue(pdfText.contains("BAN QUẢN TRỊ"));
        }
    }

    @Test
    void internalModeExportsFullDetailsIncludingNationalIdPhoneAndSignatures() throws Exception {
        User creator = mock(User.class);
        CampaignFund fund = spy(new CampaignFund(
                "FUND-2026-INT", "Quỹ Khuyến Học",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                null, null, null, creator));
        lenient().when(fund.getId()).thenReturn(8L);
        Apartment apt601 = apartment(1L, "P.601", 6, "75.50");
        FundContribution item = contribution(301L, fund, apt601, "Trần Lan", "250000.00",
                PaymentMethod.BANK_TRANSFER, OffsetDateTime.parse("2026-12-10T09:00:00+07:00"), creator);

        when(fundContributionRepository.searchForReport(null, null, null, null, null))
                .thenReturn(List.of(item));
        when(apartmentRepository.count()).thenReturn(10L);
        Person head = new Person("Trần Lan Mẫu", "001090009999", "0912345678", null);
        when(householdRepository.findAllByApartment_IdInAndStatus(List.of(1L), HouseholdStatus.ACTIVE))
                .thenReturn(List.of(new Household(apt601, head, "HK-INT-601", LocalDate.of(2026, 10, 1))));
        ReceiptRepository.FundReceiptCode rec301 = mock(ReceiptRepository.FundReceiptCode.class);
        when(rec301.getFundContributionId()).thenReturn(301L);
        when(rec301.getReceiptCode()).thenReturn("REC-FUND-301");
        when(receiptRepository.findCodesByFundContributionIds(List.of(301L), ReceiptType.VOLUNTARY_FUND))
                .thenReturn(List.of(rec301));

        FundReportFilterForm internalFilter = new FundReportFilterForm(null, null, null, null, null, false);
        byte[] xlsx = service.exportFundReportExcel(internalFilter);
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(xlsx))) {
            Sheet listSheet = wb.getSheetAt(1);
            assertEquals(11, listSheet.getRow(0).getLastCellNum());
            assertEquals("001090009999", listSheet.getRow(1).getCell(5).getStringCellValue());
            assertEquals("0912345678", listSheet.getRow(1).getCell(6).getStringCellValue());
            assertEquals("REC-FUND-301", listSheet.getRow(1).getCell(9).getStringCellValue());
        }

        byte[] pdf = service.exportFundReportPdf(internalFilter);
        try (PdfReader reader = new PdfReader(pdf)) {
            String pdfText = new PdfTextExtractor(reader).getTextFromPage(1);
            assertTrue(pdfText.contains("001090009999"));
            assertTrue(pdfText.contains("0912345678"));
            assertTrue(pdfText.contains("REC-FUND-301"));
            assertTrue(pdfText.contains("TỔ DÂN PHỐ"));
            assertTrue(pdfText.contains("BAN QUẢN TRỊ"));
        }
    }

    /**
     * TC-INV-05 [NGHI VẤN BUG R-01] — US-010 DoD #2, NFR-03.
     * {@code FundContributionForm} và DB {@code DECIMAL(12,2)} cho phép 2 chữ số thập phân;
     * tổng các dòng hiển thị trên PDF/Excel phải khớp chính xác 100% với {@code 200000.80}.
     */
    @Test
    @DisplayName("TC-INV-05 [BUG R-01]: Preserve Fractional VND Reconciliation Across DTO, Excel, and PDF")
    void tcInv05_fractionalVndReconciliationMustMatchBetweenDtoExcelAndPdf() throws Exception {
        User creator = mock(User.class);
        CampaignFund fund = spy(new CampaignFund(
                "FUND-FRAC", "Quỹ Thập Phân",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                null, null, null, creator));
        lenient().when(fund.getId()).thenReturn(11L);

        Apartment apt601 = apartment(1L, "P.601", 6, "75.50");
        Apartment apt602 = apartment(2L, "P.602", 6, "85.00");
        FundContribution c1 = contribution(401L, fund, apt601, "Trần Lan", "100000.40",
                PaymentMethod.CASH, OffsetDateTime.parse("2026-12-10T09:00:00+07:00"), creator);
        FundContribution c2 = contribution(402L, fund, apt602, "Lê Bình", "100000.40",
                PaymentMethod.CASH, OffsetDateTime.parse("2026-12-10T09:30:00+07:00"), creator);

        when(fundContributionRepository.searchForReport(null, null, null, null, null))
                .thenReturn(List.of(c1, c2));
        when(apartmentRepository.count()).thenReturn(10L);
        when(householdRepository.findAllByApartment_IdInAndStatus(List.of(1L, 2L), HouseholdStatus.ACTIVE))
                .thenReturn(List.of());

        FundReportFilterForm filter = new FundReportFilterForm(null, null, null, null, null, true);
        FundReportView report = service.getFundReport(filter);
        assertEquals(new BigDecimal("200000.80"), report.summary().totalCollectedAmount());

        String pdfText = extractAllPdfText(service.exportFundReportPdf(filter));
        assertFalse(pdfText.contains("200.001"),
                "PDF làm tròn tổng 200000.80 thành 200.001 gây lệch đối soát với 2 dòng 100.000.");
        assertTrue(pdfText.contains("100.000,40") || pdfText.contains("100.000.40") || pdfText.contains("100000.40"),
                "PDF phải bảo toàn phần thập phân của từng dòng đóng góp.");
        assertTrue(pdfText.contains("200.000,80") || pdfText.contains("200.000.80") || pdfText.contains("200000.80"),
                "PDF phải bảo toàn phần thập phân của tổng thu.");
    }

    /** TC-INV-06a — US-010 AC 2: Chế độ nội bộ tính đủ lượt đóng nhưng loại 0 VNĐ khỏi số căn tham gia. */
    @Test
    @DisplayName("TC-INV-06a: Internal Mode Counts 0 VND in Contributions but Excludes from Participation")
    void tcInv06a_internalModeCountsZeroVndInContributionsButExcludesFromParticipation() {
        User creator = mock(User.class);
        CampaignFund fund = spy(new CampaignFund(
                "FUND-ZERO-INT", "Quỹ Vì Người Nghèo",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                null, null, null, creator));
        lenient().when(fund.getId()).thenReturn(12L);

        Apartment apt601 = apartment(1L, "P.601", 6, "75.50");
        Apartment apt602 = apartment(2L, "P.602", 6, "85.00");
        FundContribution positive = contribution(501L, fund, apt601, "Trần Lan", "200000.00",
                PaymentMethod.CASH, OffsetDateTime.parse("2026-12-10T09:00:00+07:00"), creator);
        FundContribution zero = contribution(502L, fund, apt602, "Lê Bình", "0.00",
                PaymentMethod.CASH, OffsetDateTime.parse("2026-12-10T10:00:00+07:00"), creator);

        when(fundContributionRepository.searchForReport(null, null, null, null, null))
                .thenReturn(List.of(positive, zero));
        when(apartmentRepository.count()).thenReturn(10L);
        when(householdRepository.findAllByApartment_IdInAndStatus(List.of(1L, 2L), HouseholdStatus.ACTIVE))
                .thenReturn(List.of());
        when(receiptRepository.findCodesByFundContributionIds(List.of(501L, 502L), ReceiptType.VOLUNTARY_FUND))
                .thenReturn(List.of());

        FundReportView report = service.getFundReport(
                new FundReportFilterForm(null, null, null, null, null, false));

        assertEquals(2L, report.summary().contributionCount());
        assertEquals(1L, report.summary().participatingApartmentCount());
        assertEquals(new BigDecimal("200000.00"), report.summary().totalCollectedAmount());
        assertEquals(new BigDecimal("10.00"), report.summary().participationRatePercent());
    }

    /**
     * TC-INV-06b [NGHI VẤN BUG R-04 / CẦN CHỐT SPEC] — US-009, US-010, RAW-025, NĐ 93/2021.
     * Niêm yết dòng 0 VNĐ trên bảng công khai sảnh có nguy cơ trái tinh thần tự nguyện.
     */
    @Test
    @DisplayName("TC-INV-06b [SPEC R-04]: Public Mode Should Exclude 0 VND Rows per Decree 93/2021")
    void tcInv06b_publicModeShouldExcludeZeroVndRowsPerDecree93Spirit() throws Exception {
        User creator = mock(User.class);
        CampaignFund fund = spy(new CampaignFund(
                "FUND-ZERO-PUB", "Quỹ Vì Người Nghèo",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                null, null, null, creator));
        lenient().when(fund.getId()).thenReturn(13L);

        Apartment apt601 = apartment(1L, "P.601", 6, "75.50");
        Apartment apt602 = apartment(2L, "P.602", 6, "85.00");
        FundContribution positive = contribution(511L, fund, apt601, "Trần Lan", "200000.00",
                PaymentMethod.CASH, OffsetDateTime.parse("2026-12-10T09:00:00+07:00"), creator);
        FundContribution zero = contribution(512L, fund, apt602, "Lê Bình", "0.00",
                PaymentMethod.CASH, OffsetDateTime.parse("2026-12-10T10:00:00+07:00"), creator);

        when(fundContributionRepository.searchForReport(null, null, null, null, null))
                .thenReturn(List.of(positive, zero));
        when(apartmentRepository.count()).thenReturn(10L);
        when(householdRepository.findAllByApartment_IdInAndStatus(List.of(1L, 2L), HouseholdStatus.ACTIVE))
                .thenReturn(List.of());

        FundReportFilterForm publicFilter = new FundReportFilterForm(null, null, null, null, null, true);
        FundReportView report = service.getFundReport(publicFilter);
        String excelText = extractAllExcelText(service.exportFundReportExcel(publicFilter));
        String pdfText = extractAllPdfText(service.exportFundReportPdf(publicFilter));

        assertTrue(report.contributions().stream().noneMatch(r -> "P.602".equals(r.roomNumber())),
                "Chế độ công khai sảnh không nên niêm yết hộ đóng 0 VNĐ.");
        assertFalse(excelText.contains("P.602"));
        assertFalse(pdfText.contains("P.602"));
    }

    /** TC-INV-07 — US-010 AC 2: Một căn đóng nhiều lần chỉ tính 1 lần trong tỷ lệ tham gia (distinct). */
    @Test
    @DisplayName("TC-INV-07: Count Same Apartment Once Across Multiple Contributions in Participation Rate")
    void tcInv07_multipleContributionsBySameApartmentCountOnceInParticipationRate() {
        User creator = mock(User.class);
        CampaignFund fund = spy(new CampaignFund(
                "FUND-MULTI", "Quỹ Đền Ơn",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                null, null, null, creator));
        lenient().when(fund.getId()).thenReturn(14L);

        Apartment apt601 = apartment(1L, "P.601", 6, "75.50");
        FundContribution cZero = contribution(601L, fund, apt601, "Trần Lan", "0.00",
                PaymentMethod.CASH, OffsetDateTime.parse("2026-12-01T09:00:00+07:00"), creator);
        FundContribution c1 = contribution(602L, fund, apt601, "Trần Lan", "200000.00",
                PaymentMethod.CASH, OffsetDateTime.parse("2026-12-02T09:00:00+07:00"), creator);
        FundContribution c2 = contribution(603L, fund, apt601, "Trần Lan", "300000.00",
                PaymentMethod.BANK_TRANSFER, OffsetDateTime.parse("2026-12-03T09:00:00+07:00"), creator);

        when(fundContributionRepository.searchForReport(null, null, null, null, null))
                .thenReturn(List.of(cZero, c1, c2));
        when(apartmentRepository.count()).thenReturn(10L);
        when(householdRepository.findAllByApartment_IdInAndStatus(List.of(1L), HouseholdStatus.ACTIVE))
                .thenReturn(List.of());

        FundReportView report = service.getFundReport(
                new FundReportFilterForm(null, null, null, null, null, true));

        assertEquals(new BigDecimal("500000.00"), report.summary().totalCollectedAmount());
        assertEquals(3L, report.summary().contributionCount());
        assertEquals(1L, report.summary().participatingApartmentCount());
        assertEquals(new BigDecimal("10.00"), report.summary().participationRatePercent());
    }

    /** TC-SEC-01 — US-010 AC 3, NĐ 13/2023, NFR-02: Public Mode đa trang không lộ CCCD/SĐT thô. */
    @Test
    @DisplayName("TC-SEC-01: Public Mode Multi-Page PDF and Full Excel Leak Zero Raw CCCD/Phone")
    void tcSec01_publicModeMultiPagePdfAndFullExcelLeakZeroRawPii() throws Exception {
        User creator = mock(User.class);
        CampaignFund fund = spy(new CampaignFund(
                "FUND-MULTIPAGE", "Quỹ Vì Người Nghèo 2026",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                null, null, null, creator));
        lenient().when(fund.getId()).thenReturn(15L);

        List<FundContribution> allContributions = new ArrayList<>();
        List<Household> activeHouseholds = new ArrayList<>();
        List<String> allRawNationalIds = new ArrayList<>();
        List<String> allRawPhones = new ArrayList<>();
        List<Long> aptIds = new ArrayList<>();

        for (int i = 1; i <= 50; i++) {
            int floor = ((i - 1) / 2) + 1;
            Apartment apt = apartment((long) i, String.format("P.%02d%02d", floor, (i % 2) + 1), floor, "75.50");
            aptIds.add(apt.getId());
            allContributions.add(contribution(1000L + i, fund, apt,
                    "Người Đóng " + i, String.valueOf(i * 10000) + ".00",
                    i % 2 == 0 ? PaymentMethod.BANK_TRANSFER : PaymentMethod.CASH,
                    OffsetDateTime.parse("2026-12-10T09:00:00+07:00"), creator));

            if (i <= 35) {
                String cccd = String.format("001090001%03d", i);
                String phone = String.format("0911001%03d", i);
                allRawNationalIds.add(cccd);
                allRawPhones.add(phone);
                Person head = new Person("Chủ Hộ " + i, cccd, phone, null);
                activeHouseholds.add(new Household(apt, head, "HK-MP-" + i, LocalDate.of(2026, 10, 1)));
            } else if (i <= 45) {
                Person headNoPii = new Person("Chủ Hộ Không CCCD " + i, null, null, null);
                activeHouseholds.add(new Household(apt, headNoPii, "HK-MP-" + i, LocalDate.of(2026, 10, 1)));
            }
            // i = 46..50: căn VACANT không có hộ ACTIVE (fallback contributorName).
        }

        when(fundContributionRepository.searchForReport(null, null, null, null, null))
                .thenReturn(allContributions);
        when(apartmentRepository.count()).thenReturn(100L);
        when(householdRepository.findAllByApartment_IdInAndStatus(aptIds, HouseholdStatus.ACTIVE))
                .thenReturn(activeHouseholds);

        FundReportFilterForm publicFilter = new FundReportFilterForm(null, null, null, null, null, true);
        FundReportView report = service.getFundReport(publicFilter);

        assertEquals(50, report.contributions().size());
        for (FundContributionRowView row : report.contributions()) {
            assertNull(row.headNationalId());
            assertNull(row.headPhone());
            assertNull(row.paymentMethod());
            assertNull(row.receiptCode());
        }
        verify(receiptRepository, never()).findCodesByFundContributionIds(any(), any());

        byte[] xlsx = service.exportFundReportExcel(publicFilter);
        StringBuilder listHeaderText = new StringBuilder();
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(xlsx))) {
            Row headerRow = wb.getSheetAt(1).getRow(0);
            assertEquals(5, headerRow.getLastCellNum());
            for (Cell cell : headerRow) {
                listHeaderText.append(cell.toString()).append(' ');
            }
        }
        String sheet1Headers = listHeaderText.toString();
        assertFalse(sheet1Headers.contains("CCCD"));
        assertFalse(sheet1Headers.contains("Số điện thoại"));
        assertFalse(sheet1Headers.contains("Mã biên lai"));
        String excelText = extractAllExcelText(xlsx);

        byte[] pdf = service.exportFundReportPdf(publicFilter);
        try (PdfReader reader = new PdfReader(pdf)) {
            assertTrue(reader.getNumberOfPages() >= 2,
                    "Bộ dữ liệu 50 dòng phải đủ để kiểm chứng PDF đa trang (>= 2 trang).");
        }
        String pdfText = extractAllPdfText(pdf);

        for (String cccd : allRawNationalIds) {
            assertFalse(excelText.contains(cccd), "Excel rò rỉ CCCD: " + cccd);
            assertFalse(pdfText.contains(cccd), "PDF rò rỉ CCCD: " + cccd);
        }
        for (String phone : allRawPhones) {
            assertFalse(excelText.contains(phone), "Excel rò rỉ SĐT: " + phone);
            assertFalse(pdfText.contains(phone), "PDF rò rỉ SĐT: " + phone);
        }
    }

    /** TC-SEC-02 — US-010 AC 3, NĐ 13/2023: Không rò rỉ PII gián tiếp qua ghi chú hoặc hộ MOVED_OUT. */
    @Test
    @DisplayName("TC-SEC-02: Never Leak PII from Contribution Notes or MOVED_OUT Historical Households")
    void tcSec02_publicModeAndInternalModeNeverLeakNotesPiiOrMovedOutHead() throws Exception {
        User creator = mock(User.class);
        CampaignFund fund = spy(new CampaignFund(
                "FUND-NOTES", "Quỹ Vì Người Nghèo",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                null, null, null, creator));
        lenient().when(fund.getId()).thenReturn(16L);

        Apartment apt601 = apartment(1L, "P.601", 6, "75.50");
        FundContribution item = contributionWithNotes(
                701L, fund, apt601, "Trần Lan", "150000.00",
                PaymentMethod.CASH, OffsetDateTime.parse("2026-12-10T09:00:00+07:00"),
                "Ghi chú CCCD 001090009999 SĐT 0912345678", creator);

        Person activeHead = new Person("Trần Lan Hiện Tại", "001090001111", "0911111111", null);
        when(fundContributionRepository.searchForReport(null, null, null, null, null))
                .thenReturn(List.of(item));
        when(apartmentRepository.count()).thenReturn(10L);
        when(householdRepository.findAllByApartment_IdInAndStatus(List.of(1L), HouseholdStatus.ACTIVE))
                .thenReturn(List.of(new Household(apt601, activeHead, "HK-ACT-601", LocalDate.of(2026, 10, 1))));

        FundReportFilterForm publicFilter = new FundReportFilterForm(null, null, null, null, null, true);
        String publicExcel = extractAllExcelText(service.exportFundReportExcel(publicFilter));
        String publicPdf = extractAllPdfText(service.exportFundReportPdf(publicFilter));

        for (String forbidden : List.of("001090009999", "0912345678", "001090001111", "0911111111")) {
            assertFalse(publicExcel.contains(forbidden));
            assertFalse(publicPdf.contains(forbidden));
        }

        FundReportFilterForm internalFilter = new FundReportFilterForm(null, null, null, null, null, false);
        when(receiptRepository.findCodesByFundContributionIds(List.of(701L), ReceiptType.VOLUNTARY_FUND))
                .thenReturn(List.of());
        String internalExcel = extractAllExcelText(service.exportFundReportExcel(internalFilter));
        String internalPdf = extractAllPdfText(service.exportFundReportPdf(internalFilter));

        assertFalse(internalExcel.contains("001090009999"));
        assertFalse(internalExcel.contains("0912345678"));
        assertFalse(internalPdf.contains("001090009999"));
        assertFalse(internalPdf.contains("0912345678"));
        verify(householdRepository, times(4))
                .findAllByApartment_IdInAndStatus(List.of(1L), HouseholdStatus.ACTIVE);
        verify(householdRepository, never())
                .findAllByApartment_IdInAndStatus(any(), eq(HouseholdStatus.MOVED_OUT));
    }

    /** TC-SEC-03 — US-010 AC 3/4, RAW-026/028: Đối chiếu bố cục cột & chữ ký Public vs Internal Mode. */
    @Test
    @DisplayName("TC-SEC-03: Compare Public Mode (5 Cols) vs Internal Mode (11/9 Cols) and Signatures")
    void tcSec03_publicModeVsInternalModeColumnLayoutAndSignatures() throws Exception {
        User creator = mock(User.class);
        CampaignFund fund = spy(new CampaignFund(
                "FUND-COMPARE", "Quỹ Đền Ơn",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                null, null, null, creator));
        lenient().when(fund.getId()).thenReturn(17L);

        Apartment apt601 = apartment(1L, "P.601", 6, "75.50");
        FundContribution item = contribution(801L, fund, apt601, "Trần Lan", "300000.00",
                PaymentMethod.CASH, OffsetDateTime.parse("2026-12-10T09:00:00+07:00"), creator);
        Person head = new Person("Trần Lan Mẫu", "001080123456", "0912345670", null);

        when(fundContributionRepository.searchForReport(null, null, null, null, null))
                .thenReturn(List.of(item));
        when(apartmentRepository.count()).thenReturn(10L);
        when(householdRepository.findAllByApartment_IdInAndStatus(List.of(1L), HouseholdStatus.ACTIVE))
                .thenReturn(List.of(new Household(apt601, head, "HK-CMP-601", LocalDate.of(2026, 10, 1))));
        when(receiptRepository.findCodesByFundContributionIds(List.of(801L), ReceiptType.VOLUNTARY_FUND))
                .thenReturn(List.of());

        byte[] internalXlsx = service.exportFundReportExcel(
                new FundReportFilterForm(null, null, null, null, null, false));
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(internalXlsx))) {
            assertEquals(11, wb.getSheetAt(1).getRow(0).getLastCellNum());
        }

        FundReportFilterForm publicFilter = new FundReportFilterForm(null, null, null, null, null, true);
        byte[] publicXlsx = service.exportFundReportExcel(publicFilter);
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(publicXlsx))) {
            assertEquals(5, wb.getSheetAt(1).getRow(0).getLastCellNum());
        }

        String publicPdf = extractAllPdfText(service.exportFundReportPdf(publicFilter));
        assertTrue(publicPdf.contains("DANH SÁCH CÔNG KHAI ĐÓNG GÓP QUỸ TỰ NGUYỆN"));
        assertTrue(publicPdf.contains("TỔ DÂN PHỐ"));
        assertTrue(publicPdf.contains("BAN QUẢN TRỊ"));
    }

    /**
     * TC-SEC-04 [CẦN CHỐT SPEC R-03] — NĐ 13/2023: Bất biến tối thiểu không lộ CCCD/SĐT thô.
     * Cần thống nhất tài liệu giữa ẩn hoàn toàn (US-010 AC 3) và che mặt nạ {@code ****}
     * (08_phu_luc_tuan_thu_phap_ly.md §2.5).
     */
    @Test
    @DisplayName("TC-SEC-04 [SPEC R-03]: Guarantee Minimum Non-Exposure of Raw CCCD/Phone per Decree 13/2023")
    void tcSec04_publicModeGuaranteesMinimumNonExposureInvariantForDecree13() throws Exception {
        User creator = mock(User.class);
        CampaignFund fund = spy(new CampaignFund(
                "FUND-ND13", "Quỹ Biển Đảo",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                null, null, null, creator));
        lenient().when(fund.getId()).thenReturn(18L);

        Apartment apt601 = apartment(1L, "P.601", 6, "75.50");
        FundContribution item = contribution(811L, fund, apt601, "Nguyễn An", "100000.00",
                PaymentMethod.CASH, OffsetDateTime.parse("2026-12-10T09:00:00+07:00"), creator);
        Person head = new Person("Nguyễn An", "001080123434", "0912345622", null);

        when(fundContributionRepository.searchForReport(null, null, null, null, null))
                .thenReturn(List.of(item));
        when(apartmentRepository.count()).thenReturn(10L);
        when(householdRepository.findAllByApartment_IdInAndStatus(List.of(1L), HouseholdStatus.ACTIVE))
                .thenReturn(List.of(new Household(apt601, head, "HK-ND13-601", LocalDate.of(2026, 10, 1))));

        FundReportFilterForm publicFilter = new FundReportFilterForm(null, null, null, null, null, true);
        FundReportView report = service.getFundReport(publicFilter);
        String excelText = extractAllExcelText(service.exportFundReportExcel(publicFilter));
        String pdfText = extractAllPdfText(service.exportFundReportPdf(publicFilter));

        assertNull(report.contributions().getFirst().headNationalId());
        assertNull(report.contributions().getFirst().headPhone());
        assertFalse(excelText.contains("001080123434"));
        assertFalse(excelText.contains("0912345622"));
        assertFalse(pdfText.contains("001080123434"));
        assertFalse(pdfText.contains("0912345622"));
    }

    /** TC-SEC-08 — NFR-02, US-010: Xuất an toàn tiếng Việt, XSS và tiền tố công thức Excel. */
    @Test
    @DisplayName("TC-SEC-08: Export Vietnamese Diacritics, XSS Strings, and Excel Formula Prefixes Safely")
    void tcSec08_specialCharsVietnameseXssAndExcelFormulaPrefixesExportSafely() throws Exception {
        User creator = mock(User.class);
        CampaignFund fund = spy(new CampaignFund(
                "FUND-SPEC", "Quỹ Ủng Hộ Đồng Bào Bão Lụt",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                null, null, null, creator));
        lenient().when(fund.getId()).thenReturn(19L);

        List<String> specialNames = List.of(
                "=SUM(1,1)",
                "+1+1",
                "-1+2",
                "@SUM(A1)",
                "<script>alert(1)</script>",
                "Nguyễn Thị Ánh Điệp");

        List<FundContribution> items = new ArrayList<>();
        List<Long> aptIds = new ArrayList<>();
        for (int i = 0; i < specialNames.size(); i++) {
            Apartment apt = apartment((long) (i + 1), "P.60" + (i + 1), 6, "75.50");
            aptIds.add(apt.getId());
            items.add(contribution(900L + i, fund, apt, specialNames.get(i), "50000.00",
                    PaymentMethod.CASH, OffsetDateTime.parse("2026-12-10T09:00:00+07:00"), creator));
        }

        when(fundContributionRepository.searchForReport(null, null, null, null, null))
                .thenReturn(items);
        when(apartmentRepository.count()).thenReturn(10L);
        when(householdRepository.findAllByApartment_IdInAndStatus(aptIds, HouseholdStatus.ACTIVE))
                .thenReturn(List.of());

        FundReportFilterForm filter = new FundReportFilterForm(null, null, null, null, null, true);
        byte[] xlsx = service.exportFundReportExcel(filter);
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(xlsx))) {
            Sheet listSheet = wb.getSheetAt(1);
            for (int r = 1; r <= specialNames.size(); r++) {
                Cell nameCell = listSheet.getRow(r).getCell(2);
                assertEquals(CellType.STRING, nameCell.getCellType());
                assertEquals(specialNames.get(r - 1), nameCell.getStringCellValue());
            }
        }

        String normalizedPdfText = extractAllPdfText(service.exportFundReportPdf(filter))
                .replaceAll("\\s+", " ");
        assertTrue(normalizedPdfText.contains("Nguyễn Thị Ánh Điệp"));
        assertTrue(normalizedPdfText.contains("Quỹ Ủng Hộ Đồng Bào Bão Lụt"));
    }

    /** TC-NEG-06 — US-010 AC 1: Chặn bộ lọc sai khi bypass thẳng vào hàm xuất Excel/PDF. */
    @Test
    @DisplayName("TC-NEG-06: Reject Invalid Fund Report Filters on Excel and PDF Exports")
    void tcNeg06_exportExcelAndPdfAlsoRejectInvalidFundFilters() {
        when(campaignFundRepository.findById(999L)).thenReturn(Optional.empty());
        List<FundReportFilterForm> invalidFilters = List.of(
                new FundReportFilterForm(0L, null, null, null, null, true),
                new FundReportFilterForm(-1L, null, null, null, null, true),
                new FundReportFilterForm(999L, null, null, null, null, true),
                new FundReportFilterForm(null, LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 10), null, null, true),
                new FundReportFilterForm(null, null, null, 0, 10, true),
                new FundReportFilterForm(null, null, null, 1, 31, true),
                new FundReportFilterForm(null, null, null, 15, 6, true));

        for (FundReportFilterForm badFilter : invalidFilters) {
            assertThrows(IllegalArgumentException.class, () -> service.exportFundReportExcel(badFilter));
            assertThrows(IllegalArgumentException.class, () -> service.exportFundReportPdf(badFilter));
        }
        verifyNoInteractions(fundContributionRepository);
    }

    /** TC-EDGE-03 — US-010 AC 1: Biên khoảng ngày theo múi giờ Việt Nam (+07:00), năm nhuận và cuối năm. */
    @Test
    @DisplayName("TC-EDGE-03: Enforce Vietnam Timezone (+07:00) Date Bounds on Leap Day and Year End")
    void tcEdge03_dateRangeRespectsVietnamTimezoneLeapDayAndYearEnd() {
        when(fundContributionRepository.searchForReport(any(), any(), any(), any(), any()))
                .thenReturn(List.of());
        when(apartmentRepository.count()).thenReturn(10L);

        service.getFundReport(new FundReportFilterForm(
                null, LocalDate.of(2028, 2, 29), LocalDate.of(2028, 2, 29), null, null, true));
        service.getFundReport(new FundReportFilterForm(
                null, LocalDate.of(2026, 12, 31), LocalDate.of(2026, 12, 31), null, null, true));

        ArgumentCaptor<OffsetDateTime> fromCaptor = ArgumentCaptor.forClass(OffsetDateTime.class);
        ArgumentCaptor<OffsetDateTime> toCaptor = ArgumentCaptor.forClass(OffsetDateTime.class);
        verify(fundContributionRepository, times(2))
                .searchForReport(eq(null), fromCaptor.capture(), toCaptor.capture(), eq(null), eq(null));

        assertEquals(OffsetDateTime.parse("2028-02-29T00:00:00+07:00"), fromCaptor.getAllValues().get(0));
        assertEquals(OffsetDateTime.parse("2028-03-01T00:00:00+07:00"), toCaptor.getAllValues().get(0));
        assertEquals(OffsetDateTime.parse("2026-12-31T00:00:00+07:00"), fromCaptor.getAllValues().get(1));
        assertEquals(OffsetDateTime.parse("2027-01-01T00:00:00+07:00"), toCaptor.getAllValues().get(1));
    }

    /** TC-EDGE-04 — US-010 AC 1: Biên tầng 1/30, bộ lọc một phía và rawFilter = null. */
    @Test
    @DisplayName("TC-EDGE-04: Handle Boundary Floors (1/30), One-Sided Filters, and Null Filter Safely")
    void tcEdge04_floorBoundariesOneSidedFiltersAndNullFilterWorkSafely() throws Exception {
        when(fundContributionRepository.searchForReport(any(), any(), any(), any(), any()))
                .thenReturn(List.of());
        when(apartmentRepository.count()).thenReturn(10L);

        assertEquals(new BigDecimal("0.00"), service.getFundReport(null).summary().totalCollectedAmount());
        assertDoesNotThrow(() -> service.getFundReport(new FundReportFilterForm(null, null, null, 1, 1, true)));
        assertDoesNotThrow(() -> service.getFundReport(new FundReportFilterForm(null, null, null, 30, 30, true)));

        String minOnlyPdf = extractAllPdfText(
                service.exportFundReportPdf(new FundReportFilterForm(null, null, null, 6, null, true)));
        assertTrue(minOnlyPdf.contains("Tầng 6 - 30"));

        String maxOnlyExcel = extractAllExcelText(
                service.exportFundReportExcel(new FundReportFilterForm(null, null, null, null, 5, true)));
        assertTrue(maxOnlyExcel.contains("Tầng 1 - 5"));

        String nullFilterPdf = extractAllPdfText(service.exportFundReportPdf(null));
        assertTrue(nullFilterPdf.contains("Tất cả tầng (1 - 30)"));
    }

    /** TC-EDGE-05 — US-010 AC 2: Trạng thái rỗng, 0 căn hộ toàn tòa nhà và làm tròn HALF_UP. */
    @Test
    @DisplayName("TC-EDGE-05: Handle Empty Contributions, Zero Building Apartments, and HALF_UP Rate Rounding")
    void tcEdge05_emptyContributionsZeroBuildingApartmentsAndHalfUpRateRounding() throws Exception {
        when(fundContributionRepository.searchForReport(null, null, null, null, null))
                .thenReturn(List.of());
        when(apartmentRepository.count()).thenReturn(0L);

        FundReportView emptyPublic = service.getFundReport(
                new FundReportFilterForm(null, null, null, null, null, true));
        assertEquals(new BigDecimal("0.00"), emptyPublic.summary().totalCollectedAmount());
        assertEquals(0L, emptyPublic.summary().contributionCount());
        assertEquals(0L, emptyPublic.summary().participatingApartmentCount());
        assertEquals(new BigDecimal("0.00"), emptyPublic.summary().participationRatePercent());
        verifyNoInteractions(householdRepository, receiptRepository);

        String emptyPdf = extractAllPdfText(service.exportFundReportPdf(
                new FundReportFilterForm(null, null, null, null, null, true)));
        assertTrue(emptyPdf.contains("Không có dữ liệu đóng góp quỹ phù hợp bộ lọc."));

        // Làm tròn tỷ lệ HALF_UP: 1/3 = 33.33%, 2/3 = 66.67%.
        User creator = mock(User.class);
        CampaignFund fund = spy(new CampaignFund(
                "FUND-RATE", "Quỹ Tỷ Lệ",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                null, null, null, creator));
        Apartment a1 = apartment(1L, "P.601", 6, "75.50");
        Apartment a2 = apartment(2L, "P.602", 6, "75.50");
        FundContribution c1 = contribution(1L, fund, a1, "A", "100000.00",
                PaymentMethod.CASH, OffsetDateTime.parse("2026-12-10T09:00:00+07:00"), creator);
        FundContribution c2 = contribution(2L, fund, a2, "B", "100000.00",
                PaymentMethod.CASH, OffsetDateTime.parse("2026-12-10T09:00:00+07:00"), creator);

        when(apartmentRepository.count()).thenReturn(3L);
        when(fundContributionRepository.searchForReport(null, null, null, null, null))
                .thenReturn(List.of(c1));
        when(householdRepository.findAllByApartment_IdInAndStatus(any(), eq(HouseholdStatus.ACTIVE)))
                .thenReturn(List.of());
        assertEquals(new BigDecimal("33.33"), service.getFundReport(
                new FundReportFilterForm(null, null, null, null, null, true)).summary().participationRatePercent());

        when(fundContributionRepository.searchForReport(null, null, null, null, null))
                .thenReturn(List.of(c1, c2));
        assertEquals(new BigDecimal("66.67"), service.getFundReport(
                new FundReportFilterForm(null, null, null, null, null, true)).summary().participationRatePercent());
    }

    private static FundContribution contributionWithNotes(
            Long id,
            CampaignFund fund,
            Apartment apartment,
            String contributorName,
            String amount,
            PaymentMethod method,
            OffsetDateTime contributedAt,
            String notes,
            User recordedBy) {
        FundContribution item = spy(new FundContribution(
                fund, apartment, contributorName, new BigDecimal(amount), method, notes, recordedBy));
        lenient().when(item.getId()).thenReturn(id);
        lenient().when(item.getContributedAt()).thenReturn(contributedAt);
        return item;
    }

    private static String extractAllExcelText(byte[] xlsx) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(xlsx))) {
            for (int s = 0; s < wb.getNumberOfSheets(); s++) {
                for (Row row : wb.getSheetAt(s)) {
                    for (Cell cell : row) {
                        sb.append(cell.toString()).append(' ');
                    }
                }
            }
        }
        return sb.toString();
    }

    private static String extractAllPdfText(byte[] pdf) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (PdfReader reader = new PdfReader(pdf)) {
            PdfTextExtractor extractor = new PdfTextExtractor(reader);
            for (int page = 1; page <= reader.getNumberOfPages(); page++) {
                sb.append(extractor.getTextFromPage(page)).append('\n');
            }
        }
        return sb.toString();
    }

    @Test
    void fractionalVndReconciliationPreservesDecimalsInDtoExcelAndPdf() throws Exception {
        User creator = mock(User.class);
        CampaignFund fund = spy(new CampaignFund(
                "FUND-2026-DEC", "Quỹ Khuyến Học",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                null, null, null, creator));
        lenient().when(fund.getId()).thenReturn(9L);

        Apartment apt601 = apartment(1L, "P.601", 6, "75.50");
        Apartment apt602 = apartment(2L, "P.602", 6, "85.00");
        FundContribution c1 = contribution(401L, fund, apt601, "Nguyễn An", "100000.40",
                PaymentMethod.CASH, OffsetDateTime.parse("2026-12-10T09:00:00+07:00"), creator);
        FundContribution c2 = contribution(402L, fund, apt602, "Trần Bình", "100000.40",
                PaymentMethod.CASH, OffsetDateTime.parse("2026-12-10T09:30:00+07:00"), creator);

        when(fundContributionRepository.searchForReport(null, null, null, null, null))
                .thenReturn(List.of(c1, c2));
        when(apartmentRepository.count()).thenReturn(10L);
        when(householdRepository.findAllByApartment_IdInAndStatus(List.of(1L, 2L), HouseholdStatus.ACTIVE))
                .thenReturn(List.of());

        FundReportFilterForm publicFilter = new FundReportFilterForm(null, null, null, null, null, true);
        FundReportView report = service.getFundReport(publicFilter);
        assertEquals(new BigDecimal("200000.80"), report.summary().totalCollectedAmount());

        byte[] xlsx = service.exportFundReportExcel(publicFilter);
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(xlsx))) {
            Cell totalCell = wb.getSheetAt(0).getRow(4).getCell(1);
            assertEquals(200000.80, totalCell.getNumericCellValue(), 0.0001);
            assertEquals("#,##0.00", totalCell.getCellStyle().getDataFormatString());

            Sheet listSheet = wb.getSheetAt(1);
            Cell row1Amount = listSheet.getRow(1).getCell(4);
            Cell row2Amount = listSheet.getRow(2).getCell(4);
            assertEquals(100000.40, row1Amount.getNumericCellValue(), 0.0001);
            assertEquals(100000.40, row2Amount.getNumericCellValue(), 0.0001);
            assertEquals("#,##0.00", row1Amount.getCellStyle().getDataFormatString());
            assertEquals("#,##0.00", row2Amount.getCellStyle().getDataFormatString());
        }

        byte[] pdf = service.exportFundReportPdf(publicFilter);
        try (PdfReader reader = new PdfReader(pdf)) {
            String pdfText = new PdfTextExtractor(reader).getTextFromPage(1);
            assertFalse(pdfText.contains("200.001"));
            assertTrue(pdfText.contains("100.000,40"));
            assertTrue(pdfText.contains("200.000,80"));
        }
    }

    @Test
    void debtReportPdfAndExcelPreserveFractionalAmountsAndKeepIntegerFormatClean() throws Exception {
        Apartment apt601 = apartment(1L, "P.601", 6, "75.50");
        Apartment apt602 = apartment(2L, "P.602", 6, "85.00");

        Invoice fractionalInvoice = invoice(21L, "INV-202612-P601", apt601, 12, 2026, "1170250.50",
                PaymentStatus.UNPAID, LocalDate.of(2026, 12, 20), null, null);
        Invoice integerInvoice = invoice(22L, "INV-202612-P602", apt602, 12, 2026, "500000.00",
                PaymentStatus.UNPAID, LocalDate.of(2026, 12, 20), null, null);

        when(invoiceRepository.findAllByPeriodYearAndPeriodMonthOrderByApartment_RoomNumberAsc(2026, 12))
                .thenReturn(List.of(fractionalInvoice, integerInvoice));
        when(householdRepository.findAllByApartment_IdInAndStatus(List.of(1L, 2L), HouseholdStatus.ACTIVE))
                .thenReturn(List.of());

        byte[] xlsx = service.exportDebtReportExcel(12, 2026, null);
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(xlsx))) {
            Sheet debtSheet = wb.getSheetAt(0);
            assertEquals("#,##0.00", debtSheet.getRow(3).getCell(1).getCellStyle().getDataFormatString());
            assertEquals(1670250.50, debtSheet.getRow(3).getCell(1).getNumericCellValue(), 0.0001);
            assertEquals("#,##0.00", debtSheet.getRow(9).getCell(5).getCellStyle().getDataFormatString());
            assertEquals("#,##0", debtSheet.getRow(10).getCell(5).getCellStyle().getDataFormatString());
        }

        byte[] pdf = service.exportDebtReportPdf(12, 2026, null);
        try (PdfReader reader = new PdfReader(pdf)) {
            String pdfText = new PdfTextExtractor(reader).getTextFromPage(1);
            assertTrue(pdfText.contains("1.170.250,50"));
            assertTrue(pdfText.contains("500.000"));
            assertTrue(pdfText.contains("1.670.250,50"));
        }
    }

    private static Apartment apartment(Long id, String roomNumber, int floor, String areaSqm) {
        Apartment apt = spy(new Apartment(roomNumber, floor, new BigDecimal(areaSqm), ApartmentType.RESIDENTIAL));
        lenient().when(apt.getId()).thenReturn(id);
        return apt;
    }

    private static Invoice invoice(
            Long id,
            String code,
            Apartment apartment,
            int month,
            int year,
            String total,
            PaymentStatus status,
            LocalDate dueDate,
            OffsetDateTime paidAt,
            User paidBy) {
        Invoice invoice = spy(new Invoice(code, apartment, month, year,
                apartment.getAreaSqm(), new BigDecimal(total), dueDate));
        lenient().when(invoice.getId()).thenReturn(id);
        if (status == PaymentStatus.PAID) {
            invoice.markPaid(paidBy, paidAt);
        }
        return invoice;
    }

    private static FundContribution contribution(
            Long id,
            CampaignFund fund,
            Apartment apartment,
            String contributorName,
            String amount,
            PaymentMethod method,
            OffsetDateTime contributedAt,
            User recordedBy) {
        FundContribution item = spy(new FundContribution(
                fund, apartment, contributorName, new BigDecimal(amount), method, null, recordedBy));
        lenient().when(item.getId()).thenReturn(id);
        lenient().when(item.getContributedAt()).thenReturn(contributedAt);
        return item;
    }
}
