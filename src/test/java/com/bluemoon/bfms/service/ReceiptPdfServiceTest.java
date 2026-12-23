package com.bluemoon.bfms.service;

import com.bluemoon.bfms.BaseUnitTest;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.CampaignFund;
import com.bluemoon.bfms.model.FeeCategory;
import com.bluemoon.bfms.model.FeeType;
import com.bluemoon.bfms.model.FundContribution;
import com.bluemoon.bfms.model.Household;
import com.bluemoon.bfms.model.HouseholdStatus;
import com.bluemoon.bfms.model.Invoice;
import com.bluemoon.bfms.model.InvoiceItem;
import com.bluemoon.bfms.model.PaymentMethod;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.model.Receipt;
import com.bluemoon.bfms.model.ReceiptType;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.model.UserRole;
import com.bluemoon.bfms.repository.HouseholdRepository;
import com.bluemoon.bfms.repository.InvoiceItemRepository;
import com.bluemoon.bfms.repository.ReceiptRepository;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Kiểm thử đơn vị bổ trợ cho {@link ReceiptPdfService} (#P28 / QA-S3-02,
 * US-007).
 */
class ReceiptPdfServiceTest extends BaseUnitTest {
    @Mock
    private PaymentService payments;
    @Mock
    private ReceiptRepository receipts;
    @Mock
    private InvoiceItemRepository items;
    @Mock
    private HouseholdRepository households;

    @ParameterizedTest
    @EnumSource(PaymentMethod.class)
    void exportMandatoryReceiptProducesReadablePdfWithActiveHouseholdHead(PaymentMethod method) throws Exception {
        User cashier = cashier();
        Apartment apartment = apartment(7L, "P.1204");
        Invoice invoice = paidInvoice(42L, apartment, cashier);
        Receipt receipt = Receipt.forMandatoryInvoice(
                "REC-INV-42", invoice, "Nguyễn Văn A", new BigDecimal("960000.00"), method, cashier);
        Person head = new Person("Trần Lan Mẫu", "000000000002", "0900000002", "lan@example.test");
        Household household = new Household(apartment, head, "HK-BM-01204", LocalDate.of(2026, 10, 1));
        List<InvoiceItem> feeItems = List.of(
                feeItem(invoice, "PHI_DV", "Phí dịch vụ", "5000.00", "400000.00"),
                feeItem(invoice, "PHI_QL", "Phí quản lý", "7000.00", "560000.00"));

        when(payments.requireCashier(10L)).thenReturn(cashier);
        when(receipts.findByReceiptCode("REC-INV-42")).thenReturn(Optional.of(receipt));
        when(households.findByApartmentIdAndStatus(7L, HouseholdStatus.ACTIVE))
                .thenReturn(Optional.of(household));
        when(items.findAllByInvoice_IdOrderByIdAsc(42L)).thenReturn(feeItems);

        byte[] pdf = service().exportMandatoryReceipt("REC-INV-42", 10L);

        String text = extractValidPdfText(pdf);
        assertTrue(text.contains("PHIẾU THU PHÍ BẮT BUỘC"));
        assertTrue(text.contains("Mã phiếu: REC-INV-42"));
        assertTrue(text.contains("Mã căn: P.1204"));
        assertTrue(text.contains("Chủ hộ hiện tại: Trần Lan Mẫu"));
        assertTrue(text.contains("Kỳ thu: 12/2026"));
        assertTrue(text.contains("Người nộp: Nguyễn Văn A"));
        assertTrue(text.contains("Người thu: thuquy"));
        assertTrue(text.contains(method == PaymentMethod.CASH ? "Hình thức: Tiền mặt" : "Hình thức: Chuyển khoản"));
        assertTrue(text.contains("Phí dịch vụ"));
        assertTrue(text.contains("400.000"));
        assertTrue(text.contains("Phí quản lý"));
        assertTrue(text.contains("560.000"));
        assertTrue(text.contains("Tổng tiền: 960.000 VNĐ"));
        assertTrue(text.contains("NGƯỜI NỘP TIỀN"));
        assertTrue(text.contains("THỦ QUỸ"));
    }

    @Test
    void exportMandatoryReceiptUsesDashWhenApartmentHasNoActiveHousehold() throws Exception {
        User cashier = cashier();
        Apartment apartment = apartment(7L, "P.701");
        Invoice invoice = paidInvoice(43L, apartment, cashier);
        Receipt receipt = Receipt.forMandatoryInvoice(
                "REC-INV-43", invoice, "Chủ căn P.701", new BigDecimal("400000.00"), PaymentMethod.CASH, cashier);

        when(payments.requireCashier(10L)).thenReturn(cashier);
        when(receipts.findByReceiptCode("REC-INV-43")).thenReturn(Optional.of(receipt));
        when(households.findByApartmentIdAndStatus(7L, HouseholdStatus.ACTIVE)).thenReturn(Optional.empty());
        when(items.findAllByInvoice_IdOrderByIdAsc(43L)).thenReturn(List.of());

        byte[] pdf = service().exportMandatoryReceipt("REC-INV-43", 10L);

        String text = extractValidPdfText(pdf);
        assertTrue(text.contains("Mã phiếu: REC-INV-43"));
        assertTrue(text.contains("Mã căn: P.701"));
        assertTrue(text.contains("Chủ hộ hiện tại: —"));
        assertTrue(text.contains("Hình thức: Tiền mặt"));
        assertTrue(text.contains("Tổng tiền: 400.000 VNĐ"));
        assertTrue(text.contains("NGƯỜI NỘP TIỀN"));
        assertTrue(text.contains("THỦ QUỸ"));
    }

    @Test
    void exportMandatoryReceiptRejectsMissingVoluntaryOrOrphanReceipts() {
        User cashier = cashier();
        when(payments.requireCashier(10L)).thenReturn(cashier);

        when(receipts.findByReceiptCode("REC-MISSING")).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class,
                () -> service().exportMandatoryReceipt("REC-MISSING", 10L));

        Receipt voluntary = mock(Receipt.class);
        when(voluntary.getReceiptType()).thenReturn(ReceiptType.VOLUNTARY_FUND);
        when(receipts.findByReceiptCode("RCP-FND-01")).thenReturn(Optional.of(voluntary));
        assertThrows(NoSuchElementException.class,
                () -> service().exportMandatoryReceipt("RCP-FND-01", 10L));

        Receipt orphanMandatory = mock(Receipt.class);
        when(orphanMandatory.getReceiptType()).thenReturn(ReceiptType.MANDATORY_FEE);
        when(orphanMandatory.getInvoice()).thenReturn(null);
        when(receipts.findByReceiptCode("REC-ORPHAN")).thenReturn(Optional.of(orphanMandatory));
        assertThrows(NoSuchElementException.class,
                () -> service().exportMandatoryReceipt("REC-ORPHAN", 10L));
    }

    @Test
    void exportMandatoryReceiptPropagatesAccessDeniedBeforeReadingReceipts() {
        when(payments.requireCashier(99L)).thenThrow(new AccessDeniedException("Cần tài khoản quầy thu."));

        assertThrows(AccessDeniedException.class,
                () -> service().exportMandatoryReceipt("REC-INV-42", 99L));

        verifyNoInteractions(receipts, items, households);
    }

    /** TC-INV-08 — US-009 AC 4, RAW-023/024: Xuất PDF Phiếu xác nhận ủng hộ tự nguyện độc lập cho 0 VNĐ. */
    @ParameterizedTest
    @DisplayName("TC-INV-08: Export Independent Voluntary Confirmation PDF for 0 VND")
    @EnumSource(PaymentMethod.class)
    void tcInv08_exportVoluntaryReceiptProducesValidIndependentPdfForZeroVnd(PaymentMethod method) throws Exception {
        User cashier = cashier();
        Apartment apartment = apartment(7L, "P.602");
        CampaignFund fund = new CampaignFund(
                "FUND-VOL-01", "Quỹ Vì Người Nghèo",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                "Ủng hộ hộ nghèo", "MTTQ Phường", new BigDecimal("10000000.00"), cashier);
        FundContribution contribution = new FundContribution(
                fund, apartment, "Lê Bình Mẫu", new BigDecimal("0.00"), method, null, cashier);
        ReflectionTestUtils.setField(contribution, "id", 1L);

        Receipt receipt = Receipt.forVoluntaryContribution("REC-FUND-1", contribution);
        ReflectionTestUtils.setField(receipt, "issuedAt",
                OffsetDateTime.of(2026, 12, 16, 8, 30, 0, 0, ZoneOffset.UTC));

        when(payments.requireCashier(10L)).thenReturn(cashier);
        when(receipts.findByReceiptCodeAndReceiptType("REC-FUND-1", ReceiptType.VOLUNTARY_FUND))
                .thenReturn(Optional.of(receipt));

        byte[] pdf = service().exportVoluntaryReceipt("REC-FUND-1", 10L);
        String text = extractValidPdfText(pdf);

        assertTrue(text.contains("PHIẾU XÁC NHẬN ỦNG HỘ TỰ NGUYỆN"));
        assertTrue(text.contains("Mã phiếu: REC-FUND-1"));
        assertTrue(text.contains("Đợt vận động: Quỹ Vì Người Nghèo"));
        assertTrue(text.contains("Mã căn: P.602"));
        assertTrue(text.contains("Người nộp: Lê Bình Mẫu"));
        assertTrue(text.contains("Số tiền: 0 VNĐ"));
        assertTrue(text.contains(method == PaymentMethod.CASH ? "Hình thức: Tiền mặt" : "Hình thức: Chuyển khoản"));
        assertTrue(text.contains("Xin cảm ơn sự ủng hộ tự nguyện của quý cư dân."));
        assertTrue(text.contains("NGƯỜI NỘP TIỀN"));
        assertTrue(text.contains("THỦ QUỸ"));
        assertFalse(text.contains("nợ phí"));
        assertFalse(text.contains("Diện tích (m²)"));
    }

    @Test
    void exportReceiptsPreserveFractionalVndDecimalsAndGroupingSeparators() throws Exception {
        User cashier = cashier();
        Apartment apartment = apartment(7L, "P.603");
        CampaignFund fund = new CampaignFund(
                "FUND-FRAC-01", "Quỹ Khuyến Học",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                "Khuyến học", "BQT", new BigDecimal("10000000.00"), cashier);
        FundContribution contribution = new FundContribution(
                fund, apartment, "Nguyễn An", new BigDecimal("100000.50"), PaymentMethod.CASH, null, cashier);
        ReflectionTestUtils.setField(contribution, "id", 2L);
        Receipt voluntary = Receipt.forVoluntaryContribution("REC-FUND-2", contribution);
        ReflectionTestUtils.setField(voluntary, "issuedAt",
                OffsetDateTime.of(2026, 12, 16, 8, 30, 0, 0, ZoneOffset.UTC));

        when(payments.requireCashier(10L)).thenReturn(cashier);
        when(receipts.findByReceiptCodeAndReceiptType("REC-FUND-2", ReceiptType.VOLUNTARY_FUND))
                .thenReturn(Optional.of(voluntary));

        String voluntaryText = extractValidPdfText(service().exportVoluntaryReceipt("REC-FUND-2", 10L));
        assertTrue(voluntaryText.contains("Số tiền: 100.000,50 VNĐ"));
        assertTrue(voluntaryText.contains("NGƯỜI NỘP TIỀN"));
        assertTrue(voluntaryText.contains("THỦ QUỸ"));

        Invoice invoice = paidInvoice(44L, apartment, cashier);
        Receipt mandatory = Receipt.forMandatoryInvoice(
                "REC-INV-44", invoice, "Nguyễn An", new BigDecimal("100000.50"), PaymentMethod.CASH, cashier);
        List<InvoiceItem> feeItems = List.of(
                feeItem(invoice, "PHI_DV", "Phí dịch vụ", "1250.00", "100000.50"));
        when(receipts.findByReceiptCode("REC-INV-44")).thenReturn(Optional.of(mandatory));
        when(households.findByApartmentIdAndStatus(7L, HouseholdStatus.ACTIVE)).thenReturn(Optional.empty());
        when(items.findAllByInvoice_IdOrderByIdAsc(44L)).thenReturn(feeItems);

        String mandatoryText = extractValidPdfText(service().exportMandatoryReceipt("REC-INV-44", 10L));
        assertTrue(mandatoryText.contains("1.250"));
        assertTrue(mandatoryText.contains("100.000,50"));
        assertTrue(mandatoryText.contains("Tổng tiền: 100.000,50 VNĐ"));
        assertTrue(mandatoryText.contains("NGƯỜI NỘP TIỀN"));
        assertTrue(mandatoryText.contains("THỦ QUỸ"));
    }

    /** TC-STATE-04a — US-009 AC 4, XOR: Chặn thiếu quyền, mã không tồn tại và truy xuất chéo loại biên lai. */
    @Test
    @DisplayName("TC-STATE-04a: Reject Missing, Cross-Type XOR Receipt, and Unauthorized Actor")
    void tcState04a_exportVoluntaryReceiptRejectsMissingOrMandatoryReceiptAndUnauthorizedActor() {
        when(payments.requireCashier(99L)).thenThrow(new AccessDeniedException("Cần tài khoản quầy thu."));
        assertThrows(AccessDeniedException.class,
                () -> service().exportVoluntaryReceipt("REC-FUND-1", 99L));
        verifyNoInteractions(receipts);

        User cashier = cashier();
        when(payments.requireCashier(10L)).thenReturn(cashier);
        when(receipts.findByReceiptCodeAndReceiptType("REC-INV-42", ReceiptType.VOLUNTARY_FUND))
                .thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class,
                () -> service().exportVoluntaryReceipt("REC-INV-42", 10L));

        when(receipts.findByReceiptCode("REC-FUND-1")).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class,
                () -> service().exportMandatoryReceipt("REC-FUND-1", 10L));
    }

    /**
     * TC-STATE-04b [NGHI VẤN BUG R-07] — US-009 AC 4, XOR.
     * Khác với {@code exportMandatoryReceipt()}, {@code exportVoluntaryReceipt()} không kiểm tra
     * {@code receipt.getFundContribution() != null}, dễ ném {@link NullPointerException} thay vì
     * {@link NoSuchElementException}.
     */
    @Test
    @DisplayName("TC-STATE-04b [BUG R-07]: Reject Orphan Voluntary Receipt Without FundContribution")
    void tcState04b_exportVoluntaryReceiptRejectsOrphanReceiptWithoutContribution() {
        User cashier = cashier();
        Receipt orphanVoluntary = mock(Receipt.class);
        when(orphanVoluntary.getFundContribution()).thenReturn(null);

        when(payments.requireCashier(10L)).thenReturn(cashier);
        when(receipts.findByReceiptCodeAndReceiptType("REC-FUND-ORPHAN", ReceiptType.VOLUNTARY_FUND))
                .thenReturn(Optional.of(orphanVoluntary));

        assertThrows(NoSuchElementException.class,
                () -> service().exportVoluntaryReceipt("REC-FUND-ORPHAN", 10L));
    }

    private ReceiptPdfService service() {
        return new ReceiptPdfService(payments, receipts, items, households);
    }

    private static String extractValidPdfText(byte[] pdf) throws Exception {
        assertTrue(pdf.length > 1_000);
        assertArrayEquals("%PDF-".getBytes(StandardCharsets.US_ASCII), Arrays.copyOf(pdf, 5));
        try (PdfReader reader = new PdfReader(pdf)) {
            assertFalse(reader.isEncrypted());
            assertTrue(reader.getNumberOfPages() >= 1);
            return new PdfTextExtractor(reader).getTextFromPage(1);
        }
    }

    private static User cashier() {
        Person person = new Person("Thủ quỹ mẫu", "000000000010", "0900000010", "thuquy@example.test");
        User user = new User("thuquy", "hash", person, UserRole.ROLE_CASHIER);
        ReflectionTestUtils.setField(user, "id", 10L);
        return user;
    }

    private static Apartment apartment(Long id, String roomNumber) {
        Apartment apartment = new Apartment(roomNumber, 12, new BigDecimal("80.00"), ApartmentType.RESIDENTIAL);
        ReflectionTestUtils.setField(apartment, "id", id);
        return apartment;
    }

    private static Invoice paidInvoice(Long id, Apartment apartment, User cashier) {
        Invoice invoice = new Invoice("BILL-202612-" + apartment.getId(), apartment, 12, 2026,
                new BigDecimal("80.00"), new BigDecimal("960000.00"), LocalDate.of(2026, 12, 31));
        ReflectionTestUtils.setField(invoice, "id", id);
        invoice.markPaid(cashier, OffsetDateTime.of(2026, 12, 16, 8, 30, 0, 0, ZoneOffset.UTC));
        return invoice;
    }

    private static InvoiceItem feeItem(Invoice invoice, String code, String name, String unitPrice, String amount) {
        FeeType fee = new FeeType(code, name, FeeCategory.SERVICE_MANDATORY, new BigDecimal(unitPrice), null);
        return new InvoiceItem(invoice, fee, name, new BigDecimal("80.00"),
                new BigDecimal(unitPrice), new BigDecimal(amount));
    }
}
