package com.bluemoon.bfms.service;

import com.bluemoon.bfms.BaseUnitTest;
import com.bluemoon.bfms.dto.InvoiceItemView;
import com.bluemoon.bfms.dto.InvoiceSummaryView;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/** Kiểm thử đơn vị phép tính BigDecimal, chống trùng kỳ và bảng kê cho {@link BillingService} (#P21, #P27/QA-S3-01, US-006). */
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

    @ParameterizedTest
    @MethodSource("halfUpRoundingCases")
    void calculatesItemAmountWithHalfUpRoundingToTwoDecimalPlaces(
            String area, String unitPrice, String expectedAmount) {
        Apartment apartment = apartment(42L, "P.701", new BigDecimal(area));
        FeeType serviceFee = new FeeType(
                "PHI_DV", "Phí dịch vụ chung cư", FeeCategory.SERVICE_MANDATORY, new BigDecimal(unitPrice), null);
        when(feeTypeRepository.findAllByActiveTrueOrderByFeeCodeAsc()).thenReturn(List.of(serviceFee));
        when(apartmentRepository.findAllForBilling()).thenReturn(List.of(apartment));
        when(invoiceRepository.saveAndFlush(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.getReferenceById(31L)).thenReturn(mock(User.class));

        BillingService.BillingResult result = service().generateMonthlyInvoices(
                12, 2026, LocalDate.of(2026, 12, 31), 31L, "127.0.0.1");

        assertEquals(1, result.createdCount());
        ArgumentCaptor<Invoice> invoiceCaptor = ArgumentCaptor.forClass(Invoice.class);
        verify(invoiceRepository).saveAndFlush(invoiceCaptor.capture());
        Invoice invoice = invoiceCaptor.getValue();
        assertEquals(new BigDecimal(expectedAmount), invoice.getTotalAmount());
        assertEquals(2, invoice.getTotalAmount().scale());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Iterable<InvoiceItem>> itemsCaptor = ArgumentCaptor.forClass(Iterable.class);
        verify(invoiceItemRepository).saveAll(itemsCaptor.capture());
        InvoiceItem item = itemsCaptor.getValue().iterator().next();
        assertEquals("Phí dịch vụ chung cư", item.getItemName());
        assertEquals(new BigDecimal(area), item.getQuantity());
        assertEquals(new BigDecimal(unitPrice), item.getUnitPrice());
        assertEquals(new BigDecimal(expectedAmount), item.getAmount());
        assertEquals(2, item.getAmount().scale());
    }

    @Test
    void sumsMultipleRoundedItemsExactlyToTwoDecimalPlaces() {
        Apartment apartment = apartment(42L, "P.702", new BigDecimal("75.33"));
        FeeType serviceFee = fee("PHI_DV", FeeCategory.SERVICE_MANDATORY, "2500.50");
        FeeType managementFee = fee("PHI_QL", FeeCategory.MANAGEMENT_MANDATORY, "7000.13");
        when(feeTypeRepository.findAllByActiveTrueOrderByFeeCodeAsc())
                .thenReturn(List.of(serviceFee, managementFee));
        when(apartmentRepository.findAllForBilling()).thenReturn(List.of(apartment));
        when(invoiceRepository.saveAndFlush(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.getReferenceById(31L)).thenReturn(mock(User.class));

        service().generateMonthlyInvoices(12, 2026, LocalDate.of(2026, 12, 31), 31L, null);

        ArgumentCaptor<Invoice> invoiceCaptor = ArgumentCaptor.forClass(Invoice.class);
        verify(invoiceRepository).saveAndFlush(invoiceCaptor.capture());
        Invoice invoice = invoiceCaptor.getValue();
        assertEquals(new BigDecimal("715682.46"), invoice.getTotalAmount());
        assertEquals(2, invoice.getTotalAmount().scale());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Iterable<InvoiceItem>> itemsCaptor = ArgumentCaptor.forClass(Iterable.class);
        verify(invoiceItemRepository).saveAll(itemsCaptor.capture());
        List<InvoiceItem> items = new java.util.ArrayList<>();
        itemsCaptor.getValue().forEach(items::add);
        assertEquals(new BigDecimal("188362.67"), items.get(0).getAmount());
        assertEquals(new BigDecimal("527319.79"), items.get(1).getAmount());
    }

    @Test
    void calculatesAccuratelyAtSmallestValidAreaBoundary() {
        Apartment apartment = apartment(42L, "K.101", new BigDecimal("0.01"));
        FeeType serviceFee = fee("PHI_DV", FeeCategory.SERVICE_MANDATORY, "2500.00");
        FeeType managementFee = fee("PHI_QL", FeeCategory.MANAGEMENT_MANDATORY, "7000.01");
        when(feeTypeRepository.findAllByActiveTrueOrderByFeeCodeAsc())
                .thenReturn(List.of(serviceFee, managementFee));
        when(apartmentRepository.findAllForBilling()).thenReturn(List.of(apartment));
        when(invoiceRepository.saveAndFlush(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.getReferenceById(31L)).thenReturn(mock(User.class));

        service().generateMonthlyInvoices(12, 2026, LocalDate.of(2026, 12, 31), 31L, null);

        ArgumentCaptor<Invoice> invoiceCaptor = ArgumentCaptor.forClass(Invoice.class);
        verify(invoiceRepository).saveAndFlush(invoiceCaptor.capture());
        assertEquals(new BigDecimal("95.00"), invoiceCaptor.getValue().getTotalAmount());
        assertEquals(2, invoiceCaptor.getValue().getTotalAmount().scale());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Iterable<InvoiceItem>> itemsCaptor = ArgumentCaptor.forClass(Iterable.class);
        verify(invoiceItemRepository).saveAll(itemsCaptor.capture());
        List<InvoiceItem> items = new java.util.ArrayList<>();
        itemsCaptor.getValue().forEach(items::add);
        assertEquals(new BigDecimal("25.00"), items.get(0).getAmount());
        assertEquals(new BigDecimal("70.00"), items.get(1).getAmount());
    }

    @Test
    void usesOnlyActiveFeesFromRepositoryWhenGeneratingInvoices() {
        Apartment apartment = apartment(42L, "P.801", new BigDecimal("60.00"));
        FeeType activeFee = fee("PHI_DV", FeeCategory.SERVICE_MANDATORY, "5000.00");
        when(feeTypeRepository.findAllByActiveTrueOrderByFeeCodeAsc()).thenReturn(List.of(activeFee));
        when(apartmentRepository.findAllForBilling()).thenReturn(List.of(apartment));
        when(invoiceRepository.saveAndFlush(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.getReferenceById(31L)).thenReturn(mock(User.class));

        BillingService.BillingResult result = service().generateMonthlyInvoices(
                12, 2026, LocalDate.of(2026, 12, 31), 31L, null);

        assertEquals(1, result.createdCount());
        verify(feeTypeRepository).findAllByActiveTrueOrderByFeeCodeAsc();
        verifyNoMoreInteractions(feeTypeRepository);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Iterable<InvoiceItem>> itemsCaptor = ArgumentCaptor.forClass(Iterable.class);
        verify(invoiceItemRepository).saveAll(itemsCaptor.capture());
        List<InvoiceItem> items = new java.util.ArrayList<>();
        itemsCaptor.getValue().forEach(items::add);
        assertEquals(1, items.size());
        assertEquals(activeFee, items.get(0).getFeeType());
    }

    @Test
    void generatesOnlyMissingApartmentsAndIsIdempotentOnSecondRun() {
        BillingService service = service();
        Apartment alreadyBilled = apartment(41L, "P.601", new BigDecimal("70.00"));
        Apartment pending = apartment(42L, "P.602", new BigDecimal("80.00"));
        when(feeTypeRepository.findAllByActiveTrueOrderByFeeCodeAsc())
                .thenReturn(List.of(fee("PHI_DV", FeeCategory.SERVICE_MANDATORY, "5000.00")));
        when(apartmentRepository.findAllForBilling()).thenReturn(List.of(alreadyBilled, pending));
        when(invoiceRepository.existsByApartment_IdAndPeriodMonthAndPeriodYear(41L, 12, 2026))
                .thenReturn(true);
        when(invoiceRepository.existsByApartment_IdAndPeriodMonthAndPeriodYear(42L, 12, 2026))
                .thenReturn(false);
        when(invoiceRepository.saveAndFlush(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.getReferenceById(31L)).thenReturn(mock(User.class));

        BillingService.BillingResult firstRun = service.generateMonthlyInvoices(
                12, 2026, LocalDate.of(2026, 12, 31), 31L, null);
        assertEquals(1, firstRun.createdCount());
        assertEquals(1, firstRun.skippedExistingCount());

        when(invoiceRepository.existsByApartment_IdAndPeriodMonthAndPeriodYear(42L, 12, 2026))
                .thenReturn(true);
        BillingService.BillingResult secondRun = service.generateMonthlyInvoices(
                12, 2026, LocalDate.of(2026, 12, 31), 31L, null);
        assertEquals(0, secondRun.createdCount());
        assertEquals(2, secondRun.skippedExistingCount());
        verify(invoiceRepository, times(1)).saveAndFlush(any(Invoice.class));
    }

    @Test
    void allowsGeneratingInvoiceForSameApartmentInDifferentMonthOrYear() {
        Apartment apartment = apartment(42L, "P.901", new BigDecimal("80.00"));
        when(feeTypeRepository.findAllByActiveTrueOrderByFeeCodeAsc())
                .thenReturn(List.of(fee("PHI_DV", FeeCategory.SERVICE_MANDATORY, "5000.00")));
        when(apartmentRepository.findAllForBilling()).thenReturn(List.of(apartment));
        when(invoiceRepository.existsByApartment_IdAndPeriodMonthAndPeriodYear(42L, 1, 2027))
                .thenReturn(false);
        when(invoiceRepository.saveAndFlush(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.getReferenceById(31L)).thenReturn(mock(User.class));

        BillingService.BillingResult result = service().generateMonthlyInvoices(
                1, 2027, LocalDate.of(2027, 1, 31), 31L, null);

        assertEquals(1, result.createdCount());
        ArgumentCaptor<Invoice> invoiceCaptor = ArgumentCaptor.forClass(Invoice.class);
        verify(invoiceRepository).saveAndFlush(invoiceCaptor.capture());
        Invoice invoice = invoiceCaptor.getValue();
        assertEquals("BILL-202701-42", invoice.getInvoiceCode());
        assertEquals(1, invoice.getPeriodMonth());
        assertEquals(2027, invoice.getPeriodYear());
    }

    @ParameterizedTest
    @MethodSource("endOfMonthPeriods")
    void defaultsDueDateToLastDayOfBillingMonth(int month, int year, LocalDate expectedDueDate) {
        Apartment apartment = apartment(42L, "P.902", new BigDecimal("50.00"));
        when(feeTypeRepository.findAllByActiveTrueOrderByFeeCodeAsc())
                .thenReturn(List.of(fee("PHI_DV", FeeCategory.SERVICE_MANDATORY, "5000.00")));
        when(apartmentRepository.findAllForBilling()).thenReturn(List.of(apartment));
        when(invoiceRepository.saveAndFlush(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.getReferenceById(31L)).thenReturn(mock(User.class));

        service().generateMonthlyInvoices(month, year, 31L, null);

        ArgumentCaptor<Invoice> invoiceCaptor = ArgumentCaptor.forClass(Invoice.class);
        verify(invoiceRepository).saveAndFlush(invoiceCaptor.capture());
        assertEquals(expectedDueDate, invoiceCaptor.getValue().getDueDate());
    }

    @Test
    void warnsAndSkipsNullZeroAndNegativeAreasWhileBillingValidApartments() {
        Apartment nullArea = apartment(41L, "P.601", null);
        Apartment zeroArea = apartment(42L, "P.602", BigDecimal.ZERO);
        Apartment negativeArea = apartment(43L, "P.603", new BigDecimal("-10.00"));
        Apartment validArea = apartment(44L, "P.604", new BigDecimal("50.00"));
        when(feeTypeRepository.findAllByActiveTrueOrderByFeeCodeAsc())
                .thenReturn(List.of(fee("PHI_DV", FeeCategory.SERVICE_MANDATORY, "5000.00")));
        when(apartmentRepository.findAllForBilling())
                .thenReturn(List.of(nullArea, zeroArea, negativeArea, validArea));
        when(invoiceRepository.saveAndFlush(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.getReferenceById(31L)).thenReturn(mock(User.class));

        BillingService.BillingResult result = service().generateMonthlyInvoices(
                12, 2026, LocalDate.of(2026, 12, 31), 31L, null);

        assertEquals(1, result.createdCount());
        assertEquals(0, result.skippedExistingCount());
        assertEquals(3, result.warnings().size());
        assertTrue(result.warnings().get(0).contains("P.601"));
        assertTrue(result.warnings().get(1).contains("P.602"));
        assertTrue(result.warnings().get(2).contains("P.603"));

        ArgumentCaptor<Invoice> invoiceCaptor = ArgumentCaptor.forClass(Invoice.class);
        verify(invoiceRepository).saveAndFlush(invoiceCaptor.capture());
        assertEquals(validArea, invoiceCaptor.getValue().getApartment());
    }

    @Test
    void throwsIllegalStateWhenNoActiveFeeTypesExist() {
        when(feeTypeRepository.findAllByActiveTrueOrderByFeeCodeAsc()).thenReturn(List.of());

        assertThrows(IllegalStateException.class, () ->
                service().generateMonthlyInvoices(12, 2026, LocalDate.of(2026, 12, 31), 31L, null));

        verifyNoInteractions(
                apartmentRepository, invoiceRepository, invoiceItemRepository, auditLogRepository, userRepository);
    }

    @ParameterizedTest
    @MethodSource("invalidBillingParameters")
    void rejectsInvalidBillingParameters(Integer month, Integer year, LocalDate dueDate, Long actorId) {
        assertThrows(IllegalArgumentException.class, () ->
                service().generateMonthlyInvoices(month, year, dueDate, actorId, null));

        verifyNoInteractions(
                feeTypeRepository, apartmentRepository, invoiceRepository,
                invoiceItemRepository, auditLogRepository, userRepository);
    }

    @Test
    void listInvoicesReturnsEmptyWithoutQueryingItemsWhenPeriodHasNoInvoices() {
        when(invoiceRepository.findAllByPeriodYearAndPeriodMonthOrderByApartment_RoomNumberAsc(2026, 11))
                .thenReturn(List.of());

        List<InvoiceSummaryView> views = service().listInvoices(11, 2026);

        assertTrue(views.isEmpty());
        verifyNoInteractions(invoiceItemRepository);
    }

    @Test
    void listInvoicesMapsUnpaidAndPaidInvoicesWithBatchedItems() {
        Apartment apt1 = apartment(41L, "P.601", new BigDecimal("70.00"));
        Apartment apt2 = apartment(42L, "P.602", new BigDecimal("85.00"));
        Invoice unpaid = new Invoice(
                "BILL-202612-41", apt1, 12, 2026, new BigDecimal("70.00"),
                new BigDecimal("350000.00"), LocalDate.of(2026, 12, 31));
        ReflectionTestUtils.setField(unpaid, "id", 101L);

        User cashier = mock(User.class);
        when(cashier.getUsername()).thenReturn("thuquy01");
        OffsetDateTime paidAt = OffsetDateTime.of(2026, 12, 15, 10, 30, 0, 0, ZoneOffset.UTC);
        Invoice paid = new Invoice(
                "BILL-202612-42", apt2, 12, 2026, new BigDecimal("85.00"),
                new BigDecimal("425000.00"), LocalDate.of(2026, 12, 31));
        ReflectionTestUtils.setField(paid, "id", 102L);
        paid.markPaid(cashier, paidAt);

        FeeType serviceFee = fee("PHI_DV", FeeCategory.SERVICE_MANDATORY, "5000.00");
        ReflectionTestUtils.setField(serviceFee, "id", 5L);
        InvoiceItem item1 = new InvoiceItem(
                unpaid, serviceFee, "Phí dịch vụ", new BigDecimal("70.00"),
                new BigDecimal("5000.00"), new BigDecimal("350000.00"));
        ReflectionTestUtils.setField(item1, "id", 1001L);
        InvoiceItem item2 = new InvoiceItem(
                paid, serviceFee, "Phí dịch vụ", new BigDecimal("85.00"),
                new BigDecimal("5000.00"), new BigDecimal("425000.00"));
        ReflectionTestUtils.setField(item2, "id", 1002L);

        when(invoiceRepository.findAllByPeriodYearAndPeriodMonthOrderByApartment_RoomNumberAsc(2026, 12))
                .thenReturn(List.of(unpaid, paid));
        when(invoiceItemRepository.findAllByInvoice_IdInOrderByInvoice_IdAscIdAsc(List.of(101L, 102L)))
                .thenReturn(List.of(item1, item2));

        List<InvoiceSummaryView> views = service().listInvoices(12, 2026);

        assertEquals(2, views.size());
        verify(invoiceItemRepository, times(1))
                .findAllByInvoice_IdInOrderByInvoice_IdAscIdAsc(List.of(101L, 102L));

        InvoiceSummaryView unpaidView = views.get(0);
        assertEquals(101L, unpaidView.invoiceId());
        assertEquals("P.601", unpaidView.roomNumber());
        assertEquals(PaymentStatus.UNPAID, unpaidView.paymentStatus());
        assertNull(unpaidView.paidAt());
        assertNull(unpaidView.paidByUsername());
        assertEquals(1, unpaidView.items().size());
        InvoiceItemView unpaidItemView = unpaidView.items().get(0);
        assertEquals(1001L, unpaidItemView.itemId());
        assertEquals(5L, unpaidItemView.feeTypeId());
        assertEquals("PHI_DV", unpaidItemView.feeCode());
        assertEquals(new BigDecimal("350000.00"), unpaidItemView.amount());

        InvoiceSummaryView paidView = views.get(1);
        assertEquals(102L, paidView.invoiceId());
        assertEquals("P.602", paidView.roomNumber());
        assertEquals(PaymentStatus.PAID, paidView.paymentStatus());
        assertEquals(paidAt, paidView.paidAt());
        assertEquals("thuquy01", paidView.paidByUsername());
        assertEquals(1, paidView.items().size());
        assertEquals(1002L, paidView.items().get(0).itemId());
    }

    @Test
    void listInvoicesRejectsInvalidPeriod() {
        assertThrows(IllegalArgumentException.class, () -> service().listInvoices(0, 2026));
        assertThrows(IllegalArgumentException.class, () -> service().listInvoices(12, 2019));
        verifyNoInteractions(invoiceRepository, invoiceItemRepository);
    }

    @Test
    void recordsGenerateMonthlyAuditLogWithSummaryCountsAndActorMetadata() {
        Apartment existing = apartment(41L, "P.601", new BigDecimal("70.00"));
        Apartment valid = apartment(42L, "P.602", new BigDecimal("80.00"));
        Apartment invalid = apartment(43L, "P.603", BigDecimal.ZERO);
        when(feeTypeRepository.findAllByActiveTrueOrderByFeeCodeAsc())
                .thenReturn(List.of(fee("PHI_DV", FeeCategory.SERVICE_MANDATORY, "5000.00")));
        when(apartmentRepository.findAllForBilling()).thenReturn(List.of(existing, valid, invalid));
        when(invoiceRepository.existsByApartment_IdAndPeriodMonthAndPeriodYear(41L, 5, 2026))
                .thenReturn(true);
        when(invoiceRepository.existsByApartment_IdAndPeriodMonthAndPeriodYear(42L, 5, 2026))
                .thenReturn(false);
        when(invoiceRepository.saveAndFlush(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));
        User actor = mock(User.class);
        when(userRepository.getReferenceById(31L)).thenReturn(actor);

        service().generateMonthlyInvoices(5, 2026, LocalDate.of(2026, 5, 31), 31L, "192.168.1.10");

        ArgumentCaptor<AuditLog> auditCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).saveAndFlush(auditCaptor.capture());
        AuditLog audit = auditCaptor.getValue();
        assertEquals("GENERATE_MONTHLY", audit.getAction());
        assertEquals("Invoice", audit.getEntityName());
        assertNull(audit.getEntityId());
        assertEquals(actor, audit.getUser());
        assertEquals("192.168.1.10", audit.getIpAddress());
        assertEquals("Generated 1 invoices for 2026-05; skipped 1; warnings 1", audit.getDetails());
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

    private Apartment apartment(Long id, String roomNumber, BigDecimal areaSqm) {
        Apartment apartment = new Apartment(roomNumber, 6, areaSqm, ApartmentType.RESIDENTIAL);
        ReflectionTestUtils.setField(apartment, "id", id);
        return apartment;
    }

    private FeeType fee(String code, FeeCategory category, String price) {
        return new FeeType(code, code, category, new BigDecimal(price), null);
    }

    private static Stream<Arguments> halfUpRoundingCases() {
        return Stream.of(
                Arguments.of("75.33", "2500.50", "188362.67"),
                Arguments.of("68.17", "7000.13", "477198.86"));
    }

    private static Stream<Arguments> endOfMonthPeriods() {
        return Stream.of(
                Arguments.of(2, 2026, LocalDate.of(2026, 2, 28)),
                Arguments.of(2, 2028, LocalDate.of(2028, 2, 29)),
                Arguments.of(4, 2026, LocalDate.of(2026, 4, 30)),
                Arguments.of(12, 2026, LocalDate.of(2026, 12, 31)));
    }

    private static Stream<Arguments> invalidBillingParameters() {
        LocalDate validDue = LocalDate.of(2026, 12, 31);
        return Stream.of(
                Arguments.of(null, 2026, validDue, 31L),
                Arguments.of(0, 2026, validDue, 31L),
                Arguments.of(13, 2026, validDue, 31L),
                Arguments.of(-1, 2026, validDue, 31L),
                Arguments.of(12, null, validDue, 31L),
                Arguments.of(12, 2019, validDue, 31L),
                Arguments.of(12, 2101, validDue, 31L),
                Arguments.of(12, 2026, null, 31L),
                Arguments.of(12, 2026, validDue, null),
                Arguments.of(12, 2026, validDue, 0L),
                Arguments.of(12, 2026, validDue, -5L));
    }
}
