package com.bluemoon.bfms.service;

import com.bluemoon.bfms.BaseUnitTest;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.AuditLog;
import com.bluemoon.bfms.model.FeeCategory;
import com.bluemoon.bfms.model.FeeType;
import com.bluemoon.bfms.model.Invoice;
import com.bluemoon.bfms.model.InvoiceItem;
import com.bluemoon.bfms.model.PaymentStatus;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.FeeTypeRepository;
import com.bluemoon.bfms.repository.InvoiceItemRepository;
import com.bluemoon.bfms.repository.InvoiceRepository;
import com.bluemoon.bfms.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Kiểm thử tối thiểu phép tính, chống trùng và cảnh báo của #P21 / US-006. */
class BillingServiceTest extends BaseUnitTest {
    @Mock
    private ApartmentRepository apartmentRepository;
    @Mock
    private FeeTypeRepository feeTypeRepository;
    @Mock
    private InvoiceRepository invoiceRepository;
    @Mock
    private InvoiceItemRepository invoiceItemRepository;
    @Mock
    private AuditLogRepository auditLogRepository;
    @Mock
    private UserRepository userRepository;

    @Test
    void generatesUnpaidInvoiceWithExactBigDecimalItems() {
        BillingService service = service();
        Apartment apartment = new Apartment(
                "P.1204", 12, new BigDecimal("80.00"), ApartmentType.RESIDENTIAL);
        ReflectionTestUtils.setField(apartment, "id", 42L);
        FeeType serviceFee = fee("PHI_DV", FeeCategory.SERVICE_MANDATORY, "5000.00");
        FeeType managementFee = fee("PHI_QL", FeeCategory.MANAGEMENT_MANDATORY, "7000.00");
        when(feeTypeRepository.findAllByActiveTrueOrderByFeeCodeAsc())
                .thenReturn(List.of(serviceFee, managementFee));
        when(apartmentRepository.findAllForBilling()).thenReturn(List.of(apartment));
        when(invoiceRepository.saveAndFlush(any(Invoice.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(userRepository.getReferenceById(31L)).thenReturn(org.mockito.Mockito.mock(User.class));

        BillingService.BillingResult result = service.generateMonthlyInvoices(
                12, 2026, LocalDate.of(2026, 12, 31), 31L, "127.0.0.1");

        assertEquals(1, result.createdCount());
        assertEquals(0, result.skippedExistingCount());
        assertTrue(result.warnings().isEmpty());
        ArgumentCaptor<Invoice> invoiceCaptor = ArgumentCaptor.forClass(Invoice.class);
        verify(invoiceRepository).saveAndFlush(invoiceCaptor.capture());
        Invoice invoice = invoiceCaptor.getValue();
        assertEquals("BILL-202612-42", invoice.getInvoiceCode());
        assertEquals(PaymentStatus.UNPAID, invoice.getPaymentStatus());
        assertEquals(0, new BigDecimal("960000.00").compareTo(invoice.getTotalAmount()));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Iterable<InvoiceItem>> itemCaptor = ArgumentCaptor.forClass(Iterable.class);
        verify(invoiceItemRepository).saveAll(itemCaptor.capture());
        List<InvoiceItem> items = new java.util.ArrayList<>();
        itemCaptor.getValue().forEach(items::add);
        assertEquals(2, items.size());
        assertEquals(0, new BigDecimal("400000.00").compareTo(items.get(0).getAmount()));
        assertEquals(0, new BigDecimal("560000.00").compareTo(items.get(1).getAmount()));
        verify(auditLogRepository).saveAndFlush(any(AuditLog.class));
    }

    @Test
    void skipsExistingPeriodAndWarnsAboutInvalidArea() {
        BillingService service = service();
        Apartment existing = new Apartment(
                "P.601", 6, new BigDecimal("75.00"), ApartmentType.RESIDENTIAL);
        ReflectionTestUtils.setField(existing, "id", 42L);
        Apartment invalid = new Apartment(
                "P.602", 6, BigDecimal.ZERO, ApartmentType.RESIDENTIAL);
        when(feeTypeRepository.findAllByActiveTrueOrderByFeeCodeAsc())
                .thenReturn(List.of(fee("PHI_DV", FeeCategory.SERVICE_MANDATORY, "5000.00")));
        when(apartmentRepository.findAllForBilling()).thenReturn(List.of(existing, invalid));
        when(invoiceRepository.existsByApartment_IdAndPeriodMonthAndPeriodYear(42L, 12, 2026))
                .thenReturn(true);
        when(userRepository.getReferenceById(31L)).thenReturn(org.mockito.Mockito.mock(User.class));

        BillingService.BillingResult result = service.generateMonthlyInvoices(12, 2026, 31L, null);

        assertEquals(0, result.createdCount());
        assertEquals(1, result.skippedExistingCount());
        assertEquals(1, result.warnings().size());
        assertTrue(result.warnings().get(0).contains("P.602"));
        verify(invoiceRepository, never()).saveAndFlush(any());
        verify(invoiceItemRepository, never()).saveAll(any());
    }

    @Test
    void warnsAndSkipsOverflowingTotalWhileBillingOtherApartments() {
        Apartment tooExpensive = new Apartment("P.601", 6, new BigDecimal("1.00"), ApartmentType.RESIDENTIAL);
        Apartment valid = new Apartment("P.602", 6, new BigDecimal("0.50"), ApartmentType.RESIDENTIAL);
        ReflectionTestUtils.setField(tooExpensive, "id", 41L);
        ReflectionTestUtils.setField(valid, "id", 42L);
        when(apartmentRepository.findAllForBilling()).thenReturn(List.of(tooExpensive, valid));
        when(feeTypeRepository.findAllByActiveTrueOrderByFeeCodeAsc()).thenReturn(List.of(
                fee("PHI_QL_1", FeeCategory.MANAGEMENT_MANDATORY, "6000000000.00"),
                fee("PHI_QL_2", FeeCategory.MANAGEMENT_MANDATORY, "6000000000.00")));
        when(invoiceRepository.saveAndFlush(any(Invoice.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BillingService.BillingResult result = service().generateMonthlyInvoices(12, 2026, 31L, null);

        assertEquals(1, result.createdCount());
        assertEquals(1, result.warnings().size());
        assertTrue(result.warnings().getFirst().contains("P.601"));
        ArgumentCaptor<Invoice> invoice = ArgumentCaptor.forClass(Invoice.class);
        verify(invoiceRepository).saveAndFlush(invoice.capture());
        assertEquals(valid, invoice.getValue().getApartment());
        assertEquals(new BigDecimal("6000000000.00"), invoice.getValue().getTotalAmount());
    }

    private BillingService service() {
        return new BillingService(
                apartmentRepository,
                feeTypeRepository,
                invoiceRepository,
                invoiceItemRepository,
                auditLogRepository,
                userRepository);
    }

    private FeeType fee(String code, FeeCategory category, String price) {
        return new FeeType(code, code, category, new BigDecimal(price), null);
    }
}
