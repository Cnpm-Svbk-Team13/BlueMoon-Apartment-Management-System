package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.DebtReportView;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.Household;
import com.bluemoon.bfms.model.HouseholdStatus;
import com.bluemoon.bfms.model.Invoice;
import com.bluemoon.bfms.model.PaymentStatus;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.model.ReceiptType;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.repository.HouseholdRepository;
import com.bluemoon.bfms.repository.InvoiceRepository;
import com.bluemoon.bfms.repository.ReceiptRepository;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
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

    private FinancialReportService service;

    @BeforeEach
    void setUp() {
        service = new FinancialReportService(
                invoiceRepository, receiptRepository, householdRepository, FIXED_CLOCK);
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
}
