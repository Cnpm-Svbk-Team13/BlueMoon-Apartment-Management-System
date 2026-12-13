package com.bluemoon.bfms.model;

import com.bluemoon.bfms.dto.BillingRunForm;
import com.bluemoon.bfms.dto.FeeTypeForm;
import com.bluemoon.bfms.dto.PaymentForm;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Kiểm tra ràng buộc Bean Validation và bất biến domain trên các Entity/DTO thu phí bắt buộc (#P19).
 */
class MandatoryFeeModelValidationTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validatesFeeTypeAndRejectsNonPositivePriceOrBlankCode() {
        FeeType valid = new FeeType(
                "PHI_QL_01",
                "Phí quản lý chung cư",
                FeeCategory.MANAGEMENT_MANDATORY,
                new BigDecimal("7000.00"),
                "Định mức chuẩn");
        assertTrue(validator.validate(valid).isEmpty());
        assertEquals(FeeType.DEFAULT_CALCULATION_UNIT, valid.getCalculationUnit());
        assertTrue(valid.isActive());

        FeeType zeroPrice = new FeeType(
                " ",
                "Phí quản lý",
                FeeCategory.MANAGEMENT_MANDATORY,
                BigDecimal.ZERO,
                null);
        assertFalse(validator.validate(zeroPrice).isEmpty());
    }

    @Test
    void validatesInvoiceAndEnforcesMarkPaidTransition() {
        Apartment apartment = new Apartment(
                "P.601", 6, new BigDecimal("75.50"), ApartmentType.RESIDENTIAL);
        Invoice invoice = new Invoice(
                "INV-202612-P601",
                apartment,
                12,
                2026,
                new BigDecimal("75.50"),
                new BigDecimal("906000.00"),
                LocalDate.of(2026, 12, 15));
        assertTrue(validator.validate(invoice).isEmpty());
        assertEquals(PaymentStatus.UNPAID, invoice.getPaymentStatus());
        assertEquals(0L, invoice.getVersion());

        Person staffPerson = new Person("Thủ quỹ mẫu", "000000000099", "0900000099", "cashier@example.test");
        User cashier = new User("thuquy", "$2a$10$hash", staffPerson, UserRole.ROLE_CASHIER);
        OffsetDateTime paidAt = OffsetDateTime.of(2026, 12, 13, 9, 0, 0, 0, ZoneOffset.UTC);

        assertThrows(IllegalArgumentException.class, () -> invoice.markPaid(null, paidAt));
        assertThrows(IllegalArgumentException.class, () -> invoice.markPaid(cashier, null));

        invoice.markPaid(cashier, paidAt);
        assertEquals(PaymentStatus.PAID, invoice.getPaymentStatus());
        assertEquals(cashier, invoice.getPaidBy());
        assertEquals(paidAt, invoice.getPaidAt());

        assertThrows(IllegalStateException.class, () -> invoice.markPaid(cashier, paidAt));

        Invoice invalidPeriod = new Invoice(
                "INV-BAD",
                apartment,
                13,
                2026,
                new BigDecimal("75.50"),
                new BigDecimal("100.00"),
                LocalDate.of(2026, 12, 15));
        assertFalse(validator.validate(invalidPeriod).isEmpty());
    }

    @Test
    void enforcesXorInvariantForMandatoryInvoiceReceipt() {
        Apartment apartment = new Apartment(
                "P.602", 6, new BigDecimal("85.00"), ApartmentType.COMMERCIAL);
        Invoice invoice = new Invoice(
                "INV-202612-P602",
                apartment,
                12,
                2026,
                new BigDecimal("85.00"),
                new BigDecimal("1020000.00"),
                LocalDate.of(2026, 12, 15));
        Person staffPerson = new Person("Thủ quỹ mẫu", "000000000098", "0900000098", "cashier2@example.test");
        User cashier = new User("thuquy2", "$2a$10$hash", staffPerson, UserRole.ROLE_CASHIER);

        assertThrows(IllegalArgumentException.class, () -> Receipt.forMandatoryInvoice(
                "REC-001", null, "Nguyễn An", new BigDecimal("1000.00"), PaymentMethod.CASH, cashier));

        Receipt receipt = Receipt.forMandatoryInvoice(
                "REC-001",
                invoice,
                "Nguyễn An",
                new BigDecimal("1020000.00"),
                PaymentMethod.BANK_TRANSFER,
                cashier);
        assertTrue(validator.validate(receipt).isEmpty());
        assertEquals(ReceiptType.MANDATORY_FEE, receipt.getReceiptType());
        assertEquals(invoice, receipt.getInvoice());
        assertNull(receipt.getFundContributionId());
    }

    @Test
    void validatesMandatoryFeeDtosAndInvoiceItem() {
        FeeTypeForm feeForm = new FeeTypeForm();
        feeForm.setFeeCode("PHI_DV_01");
        feeForm.setFeeName("Phí dịch vụ chung cư");
        feeForm.setCategory(FeeCategory.SERVICE_MANDATORY);
        feeForm.setUnitPrice(new BigDecimal("5000.00"));
        assertTrue(validator.validate(feeForm).isEmpty());
        feeForm.setUnitPrice(BigDecimal.ZERO);
        assertFalse(validator.validate(feeForm).isEmpty());

        BillingRunForm billingForm = new BillingRunForm();
        billingForm.setPeriodMonth(12);
        billingForm.setPeriodYear(2026);
        billingForm.setDueDate(LocalDate.of(2026, 12, 20));
        assertTrue(validator.validate(billingForm).isEmpty());
        billingForm.setPeriodMonth(0);
        assertFalse(validator.validate(billingForm).isEmpty());

        PaymentForm paymentForm = new PaymentForm();
        paymentForm.setExpectedVersion(0L);
        paymentForm.setPaymentMethod(PaymentMethod.CASH);
        paymentForm.setPayerName("Nguyễn An");
        assertTrue(validator.validate(paymentForm).isEmpty());
        paymentForm.setExpectedVersion(-1L);
        assertFalse(validator.validate(paymentForm).isEmpty());

        Apartment apartment = new Apartment(
                "K.101", 1, new BigDecimal("120.00"), ApartmentType.KIOT);
        Invoice invoice = new Invoice(
                "INV-202612-K101",
                apartment,
                12,
                2026,
                new BigDecimal("120.00"),
                new BigDecimal("600000.00"),
                LocalDate.of(2026, 12, 20));
        FeeType feeType = new FeeType(
                "PHI_DV_01",
                "Phí dịch vụ",
                FeeCategory.SERVICE_MANDATORY,
                new BigDecimal("5000.00"),
                null);
        InvoiceItem item = new InvoiceItem(
                invoice,
                feeType,
                "Phí dịch vụ",
                new BigDecimal("120.00"),
                new BigDecimal("5000.00"),
                new BigDecimal("600000.00"));
        assertTrue(validator.validate(item).isEmpty());
    }
}
