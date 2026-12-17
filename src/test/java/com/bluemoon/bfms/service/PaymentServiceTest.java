package com.bluemoon.bfms.service;

import com.bluemoon.bfms.BaseUnitTest;
import com.bluemoon.bfms.dto.PaymentForm;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.AuditLog;
import com.bluemoon.bfms.model.FeeCategory;
import com.bluemoon.bfms.model.FeeType;
import com.bluemoon.bfms.model.Invoice;
import com.bluemoon.bfms.model.InvoiceItem;
import com.bluemoon.bfms.model.PaymentMethod;
import com.bluemoon.bfms.model.PaymentStatus;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.model.Receipt;
import com.bluemoon.bfms.model.ReceiptType;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.model.UserRole;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.InvoiceItemRepository;
import com.bluemoon.bfms.repository.InvoiceRepository;
import com.bluemoon.bfms.repository.ReceiptRepository;
import com.bluemoon.bfms.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Kiểm thử đơn vị cho {@link PaymentService} (#P28 / QA-S3-02, US-007, NFR-02).
 */
class PaymentServiceTest extends BaseUnitTest {
    @Mock
    private InvoiceRepository invoices;
    @Mock
    private InvoiceItemRepository items;
    @Mock
    private ReceiptRepository receipts;
    @Mock
    private AuditLogRepository audits;
    @Mock
    private UserRepository users;

    @Test
    void payInvoiceMarksPaidFlushesBeforeReceiptAndWritesAudit() {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        Invoice invoice = unpaidInvoice(42L, 7L, "P.1204", 12, 2026, new BigDecimal("960000.00"), 0L);
        when(users.findById(10L)).thenReturn(Optional.of(cashier));
        when(invoices.findById(42L)).thenReturn(Optional.of(invoice));
        when(receipts.save(any(Receipt.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(audits.save(any(AuditLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String receiptCode = service().payInvoice(
                42L, paymentForm(0L, PaymentMethod.CASH, "  Nguyễn Văn A  "), 10L, "127.0.0.1");

        assertEquals("REC-INV-42", receiptCode);
        assertEquals(PaymentStatus.PAID, invoice.getPaymentStatus());
        assertEquals(cashier, invoice.getPaidBy());
        assertNotNull(invoice.getPaidAt());

        InOrder order = inOrder(invoices, receipts, audits);
        order.verify(invoices).flush();
        ArgumentCaptor<Receipt> receiptCaptor = ArgumentCaptor.forClass(Receipt.class);
        order.verify(receipts).save(receiptCaptor.capture());
        ArgumentCaptor<AuditLog> auditCaptor = ArgumentCaptor.forClass(AuditLog.class);
        order.verify(audits).save(auditCaptor.capture());

        Receipt savedReceipt = receiptCaptor.getValue();
        assertEquals("REC-INV-42", savedReceipt.getReceiptCode());
        assertEquals(ReceiptType.MANDATORY_FEE, savedReceipt.getReceiptType());
        assertEquals(invoice, savedReceipt.getInvoice());
        assertNull(savedReceipt.getFundContributionId());
        assertEquals("Nguyễn Văn A", savedReceipt.getPayerName());
        assertEquals(0, new BigDecimal("960000.00").compareTo(savedReceipt.getTotalAmount()));
        assertEquals(PaymentMethod.CASH, savedReceipt.getPaymentMethod());
        assertEquals(cashier, savedReceipt.getIssuedBy());

        AuditLog savedAudit = auditCaptor.getValue();
        assertEquals(cashier, savedAudit.getUser());
        assertEquals("PAY_INVOICE", savedAudit.getAction());
        assertEquals("Invoice", savedAudit.getEntityName());
        assertEquals(42L, savedAudit.getEntityId());
        assertEquals("Receipt REC-INV-42", savedAudit.getDetails());
        assertEquals("127.0.0.1", savedAudit.getIpAddress());
    }

    @ParameterizedTest
    @EnumSource(value = UserRole.class, names = {"ROLE_ADMIN", "ROLE_ACCOUNTANT"})
    void payInvoiceAllowsAdminAndAccountantWithBankTransferAndNullIp(UserRole role) {
        User actor = activeUser(11L, role.name().toLowerCase(), role);
        Invoice invoice = unpaidInvoice(55L, 8L, "P.602", 12, 2026, new BigDecimal("500000.00"), 0L);
        when(users.findById(11L)).thenReturn(Optional.of(actor));
        when(invoices.findById(55L)).thenReturn(Optional.of(invoice));
        when(receipts.save(any(Receipt.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(audits.save(any(AuditLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String receiptCode = service().payInvoice(
                55L, paymentForm(0L, PaymentMethod.BANK_TRANSFER, "Trần Văn B"), 11L, null);

        assertEquals("REC-INV-55", receiptCode);
        ArgumentCaptor<Receipt> receiptCaptor = ArgumentCaptor.forClass(Receipt.class);
        verify(receipts).save(receiptCaptor.capture());
        assertEquals(PaymentMethod.BANK_TRANSFER, receiptCaptor.getValue().getPaymentMethod());
        assertEquals(actor, receiptCaptor.getValue().getIssuedBy());
        ArgumentCaptor<AuditLog> auditCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(audits).save(auditCaptor.capture());
        assertNull(auditCaptor.getValue().getIpAddress());
    }

    @Test
    void payInvoiceRejectsAlreadyPaidInvoiceEvenWithMatchingVersion() {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        Invoice paidInvoice = unpaidInvoice(42L, 7L, "P.1204", 12, 2026, new BigDecimal("960000.00"), 1L);
        paidInvoice.markPaid(cashier, OffsetDateTime.now(ZoneOffset.UTC));
        when(users.findById(10L)).thenReturn(Optional.of(cashier));
        when(invoices.findById(42L)).thenReturn(Optional.of(paidInvoice));

        assertThrows(ObjectOptimisticLockingFailureException.class, () -> service().payInvoice(
                42L, paymentForm(1L, PaymentMethod.CASH, "Nguyễn Văn A"), 10L, "127.0.0.1"));

        verify(invoices, never()).flush();
        verifyNoInteractions(receipts, audits);
    }

    @Test
    void payInvoiceRejectsStaleExpectedVersionOnUnpaidInvoice() {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        Invoice invoice = unpaidInvoice(42L, 7L, "P.1204", 12, 2026, new BigDecimal("960000.00"), 1L);
        when(users.findById(10L)).thenReturn(Optional.of(cashier));
        when(invoices.findById(42L)).thenReturn(Optional.of(invoice));

        assertThrows(ObjectOptimisticLockingFailureException.class, () -> service().payInvoice(
                42L, paymentForm(0L, PaymentMethod.CASH, "Nguyễn Văn A"), 10L, "127.0.0.1"));

        assertEquals(PaymentStatus.UNPAID, invoice.getPaymentStatus());
        verify(invoices, never()).flush();
        verifyNoInteractions(receipts, audits);
    }

    @Test
    void payInvoicePropagatesOptimisticLockFailureOnFlushWithoutWritingReceipt() {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        Invoice invoice = unpaidInvoice(42L, 7L, "P.1204", 12, 2026, new BigDecimal("960000.00"), 0L);
        when(users.findById(10L)).thenReturn(Optional.of(cashier));
        when(invoices.findById(42L)).thenReturn(Optional.of(invoice));
        doThrow(new ObjectOptimisticLockingFailureException(Invoice.class, 42L)).when(invoices).flush();

        assertThrows(ObjectOptimisticLockingFailureException.class, () -> service().payInvoice(
                42L, paymentForm(0L, PaymentMethod.CASH, "Nguyễn Văn A"), 10L, "127.0.0.1"));

        verifyNoInteractions(receipts, audits);
    }

    @Test
    void payInvoiceThrowsWhenInvoiceNotFound() {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        when(users.findById(10L)).thenReturn(Optional.of(cashier));
        when(invoices.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> service().payInvoice(
                999L, paymentForm(0L, PaymentMethod.CASH, "Nguyễn Văn A"), 10L, "127.0.0.1"));

        verify(invoices, never()).flush();
        verifyNoInteractions(receipts, audits);
    }

    @ParameterizedTest
    @MethodSource("invalidPayInputs")
    void payInvoiceRejectsInvalidArguments(Long invoiceId, PaymentForm form, String ip) {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        when(users.findById(10L)).thenReturn(Optional.of(cashier));

        assertThrows(IllegalArgumentException.class, () -> service().payInvoice(invoiceId, form, 10L, ip));

        verifyNoInteractions(invoices, receipts, audits);
    }

    @Test
    void payInvoiceAcceptsBoundaryLengthsAfterStrip() {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        Invoice invoice = unpaidInvoice(42L, 7L, "P.1204", 12, 2026, new BigDecimal("960000.00"), 0L);
        String exact100Chars = "A".repeat(100);
        String exact50Ip = "1".repeat(50);
        when(users.findById(10L)).thenReturn(Optional.of(cashier));
        when(invoices.findById(42L)).thenReturn(Optional.of(invoice));
        when(receipts.save(any(Receipt.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(audits.save(any(AuditLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String receiptCode = service().payInvoice(
                42L, paymentForm(0L, PaymentMethod.CASH, "  " + exact100Chars + "  "), 10L, exact50Ip);

        assertEquals("REC-INV-42", receiptCode);
        ArgumentCaptor<Receipt> receiptCaptor = ArgumentCaptor.forClass(Receipt.class);
        verify(receipts).save(receiptCaptor.capture());
        assertEquals(exact100Chars, receiptCaptor.getValue().getPayerName());
        ArgumentCaptor<AuditLog> auditCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(audits).save(auditCaptor.capture());
        assertEquals(exact50Ip, auditCaptor.getValue().getIpAddress());
    }

    @ParameterizedTest
    @MethodSource("unauthorizedActors")
    void requireCashierRejectsMissingInactiveAndResidentActors(Long actorId, User foundUser) {
        if (actorId != null) {
            when(users.findById(actorId)).thenReturn(Optional.ofNullable(foundUser));
        }

        assertThrows(AccessDeniedException.class, () -> service().payInvoice(
                42L, paymentForm(0L, PaymentMethod.CASH, "Nguyễn Văn A"), actorId, "127.0.0.1"));
        assertThrows(AccessDeniedException.class, () -> service().searchInvoices("P.12", actorId));

        verifyNoInteractions(invoices, items, receipts, audits);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void searchInvoicesReturnsEmptyWhenQueryIsBlank(String query) {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        when(users.findById(10L)).thenReturn(Optional.of(cashier));

        PaymentService.CashierSearchResult result = service().searchInvoices(query, 10L);

        assertTrue(result.unpaidInvoices().isEmpty());
        assertTrue(result.paidInvoices().isEmpty());
        assertTrue(result.totalsByApartment().isEmpty());
        verifyNoInteractions(invoices, items, receipts);
    }

    @Test
    void searchInvoicesStripsQueryAndSkipsDetailLookupsWhenNoMatches() {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        when(users.findById(10L)).thenReturn(Optional.of(cashier));
        when(invoices.findAllByApartment_RoomNumberContainingIgnoreCaseOrderByPeriodYearDescPeriodMonthDescIdAsc(
                "p.12")).thenReturn(List.of());

        PaymentService.CashierSearchResult result = service().searchInvoices("  p.12  ", 10L);

        assertTrue(result.unpaidInvoices().isEmpty());
        assertTrue(result.paidInvoices().isEmpty());
        assertTrue(result.totalsByApartment().isEmpty());
        verify(invoices).findAllByApartment_RoomNumberContainingIgnoreCaseOrderByPeriodYearDescPeriodMonthDescIdAsc(
                "p.12");
        verifyNoInteractions(items, receipts);
    }

    @Test
    void searchInvoicesAggregatesUnpaidTotalsPerApartmentWithSingleBatchItemQuery() {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        Invoice inv1 = unpaidInvoice(101L, 1L, "P.1204", 11, 2026, new BigDecimal("400000.00"), 0L);
        Invoice inv2 = unpaidInvoice(102L, 1L, "P.1204", 12, 2026, new BigDecimal("560000.50"), 0L);
        Invoice inv3 = unpaidInvoice(103L, 2L, "P.1205", 12, 2026, new BigDecimal("350000.25"), 0L);
        InvoiceItem item1 = item(1L, inv1, "PHI_DV", "Phí dịch vụ", new BigDecimal("400000.00"));
        InvoiceItem item2 = item(2L, inv2, "PHI_QL", "Phí quản lý", new BigDecimal("560000.50"));

        when(users.findById(10L)).thenReturn(Optional.of(cashier));
        when(invoices.findAllByApartment_RoomNumberContainingIgnoreCaseOrderByPeriodYearDescPeriodMonthDescIdAsc(
                "P.12")).thenReturn(List.of(inv2, inv3, inv1));
        when(items.findAllByInvoice_IdInOrderByInvoice_IdAscIdAsc(List.of(102L, 103L, 101L)))
                .thenReturn(List.of(item1, item2));

        PaymentService.CashierSearchResult result = service().searchInvoices("P.12", 10L);

        assertEquals(3, result.unpaidInvoices().size());
        assertTrue(result.paidInvoices().isEmpty());
        assertEquals(0, new BigDecimal("960000.50").compareTo(result.totalsByApartment().get(1L)));
        assertEquals(0, new BigDecimal("350000.25").compareTo(result.totalsByApartment().get(2L)));
        assertEquals(1, result.unpaidInvoices().get(0).items().size());
        verify(items).findAllByInvoice_IdInOrderByInvoice_IdAscIdAsc(List.of(102L, 103L, 101L));
        verifyNoInteractions(receipts);
    }

    @Test
    void searchInvoicesSeparatesPaidAndUnpaidAndAttachesReceiptCodes() {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        Invoice unpaid = unpaidInvoice(201L, 7L, "P.601", 12, 2026, new BigDecimal("500000.00"), 0L);
        Invoice paid = unpaidInvoice(202L, 7L, "P.601", 11, 2026, new BigDecimal("700000.00"), 1L);
        paid.markPaid(cashier, OffsetDateTime.now(ZoneOffset.UTC));

        ReceiptRepository.InvoiceReceiptCode receiptProjection = new ReceiptRepository.InvoiceReceiptCode() {
            @Override
            public Long getInvoiceId() {
                return 202L;
            }

            @Override
            public String getReceiptCode() {
                return "REC-INV-202";
            }
        };

        when(users.findById(10L)).thenReturn(Optional.of(cashier));
        when(invoices.findAllByApartment_RoomNumberContainingIgnoreCaseOrderByPeriodYearDescPeriodMonthDescIdAsc(
                "P.601")).thenReturn(List.of(unpaid, paid));
        when(items.findAllByInvoice_IdInOrderByInvoice_IdAscIdAsc(List.of(201L, 202L))).thenReturn(List.of());
        when(receipts.findCodesByInvoiceIds(List.of(202L), ReceiptType.MANDATORY_FEE))
                .thenReturn(List.of(receiptProjection));

        PaymentService.CashierSearchResult result = service().searchInvoices("P.601", 10L);

        assertEquals(1, result.unpaidInvoices().size());
        assertNull(result.unpaidInvoices().getFirst().receiptCode());
        assertEquals(1, result.paidInvoices().size());
        assertEquals("REC-INV-202", result.paidInvoices().getFirst().receiptCode());
        assertEquals("thuquy", result.paidInvoices().getFirst().paidByUsername());
        assertEquals(0, new BigDecimal("500000.00").compareTo(result.totalsByApartment().get(7L)));
    }

    private PaymentService service() {
        return new PaymentService(invoices, items, receipts, audits, users);
    }

    private static User activeUser(Long id, String username, UserRole role) {
        Person person = new Person("Nhân sự " + username, "000000000001", "0900000001", username + "@example.test");
        User user = new User(username, "hash", person, role);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    private static User inactiveUser(Long id, String username, UserRole role) {
        User user = activeUser(id, username, role);
        user.updateAccount(username, role, false);
        return user;
    }

    private static Invoice unpaidInvoice(Long id, Long aptId, String room, int month, int year,
            BigDecimal amount, Long version) {
        Apartment apartment = new Apartment(room, 6, new BigDecimal("80.00"), ApartmentType.RESIDENTIAL);
        ReflectionTestUtils.setField(apartment, "id", aptId);
        Invoice invoice = new Invoice("BILL-" + year + month + "-" + aptId, apartment, month, year,
                new BigDecimal("80.00"), amount, LocalDate.of(year, month, 28));
        ReflectionTestUtils.setField(invoice, "id", id);
        ReflectionTestUtils.setField(invoice, "version", version);
        return invoice;
    }

    private static InvoiceItem item(Long id, Invoice invoice, String code, String name, BigDecimal amount) {
        FeeType fee = new FeeType(code, name, FeeCategory.SERVICE_MANDATORY, new BigDecimal("5000.00"), null);
        ReflectionTestUtils.setField(fee, "id", id);
        InvoiceItem item = new InvoiceItem(invoice, fee, name, new BigDecimal("80.00"),
                new BigDecimal("5000.00"), amount);
        ReflectionTestUtils.setField(item, "id", id);
        return item;
    }

    private static PaymentForm paymentForm(Long expectedVersion, PaymentMethod method, String payerName) {
        PaymentForm form = new PaymentForm();
        form.setExpectedVersion(expectedVersion);
        form.setPaymentMethod(method);
        form.setPayerName(payerName);
        return form;
    }

    private static Stream<Arguments> invalidPayInputs() {
        PaymentForm valid = paymentForm(0L, PaymentMethod.CASH, "Nguyễn Văn A");
        return Stream.of(
                Arguments.of(null, valid, "127.0.0.1"),
                Arguments.of(0L, valid, "127.0.0.1"),
                Arguments.of(-1L, valid, "127.0.0.1"),
                Arguments.of(42L, null, "127.0.0.1"),
                Arguments.of(42L, paymentForm(null, PaymentMethod.CASH, "Nguyễn Văn A"), "127.0.0.1"),
                Arguments.of(42L, paymentForm(-1L, PaymentMethod.CASH, "Nguyễn Văn A"), "127.0.0.1"),
                Arguments.of(42L, paymentForm(0L, null, "Nguyễn Văn A"), "127.0.0.1"),
                Arguments.of(42L, paymentForm(0L, PaymentMethod.CASH, null), "127.0.0.1"),
                Arguments.of(42L, paymentForm(0L, PaymentMethod.CASH, ""), "127.0.0.1"),
                Arguments.of(42L, paymentForm(0L, PaymentMethod.CASH, "   "), "127.0.0.1"),
                Arguments.of(42L, paymentForm(0L, PaymentMethod.CASH, "A".repeat(101)), "127.0.0.1"),
                Arguments.of(42L, valid, "1".repeat(51)));
    }

    private static Stream<Arguments> unauthorizedActors() {
        return Stream.of(
                Arguments.of(null, null),
                Arguments.of(999L, null),
                Arguments.of(12L, inactiveUser(12L, "locked_cashier", UserRole.ROLE_CASHIER)),
                Arguments.of(13L, inactiveUser(13L, "locked_admin", UserRole.ROLE_ADMIN)),
                Arguments.of(14L, activeUser(14L, "resident_1", UserRole.ROLE_RESIDENT)));
    }
}
