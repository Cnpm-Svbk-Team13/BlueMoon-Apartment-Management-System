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
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
