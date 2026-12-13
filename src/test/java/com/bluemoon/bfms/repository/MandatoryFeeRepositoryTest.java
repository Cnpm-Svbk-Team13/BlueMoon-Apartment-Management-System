package com.bluemoon.bfms.repository;

import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentType;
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
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Kiểm tra ánh xạ JPA, @Version và các query phương thức của phân hệ thu phí bắt buộc trên H2 (#P19).
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class MandatoryFeeRepositoryTest {
    @Autowired
    private FeeTypeRepository feeTypes;

    @Autowired
    private InvoiceRepository invoices;

    @Autowired
    private InvoiceItemRepository invoiceItems;

    @Autowired
    private ReceiptRepository receipts;

    @Autowired
    private ApartmentRepository apartments;

    @Autowired
    private PersonRepository persons;

    @Autowired
    private UserRepository users;

    @Autowired
    private EntityManager entityManager;

    @Test
    void persistsMandatoryFeeEntitiesIncrementsVersionAndQueriesCorrectly() {
        Person cashierPerson = persons.save(new Person(
                "Thủ quỹ Test", "000000000801", "0900000801", "cashier_p19@example.test"));
        User cashier = users.save(new User(
                "cashier_p19", "$2a$10$hashvalueplaceholder1234567890", cashierPerson, UserRole.ROLE_CASHIER));
        Apartment apartment = apartments.save(new Apartment(
                "P.1901", 19, new BigDecimal("80.00"), ApartmentType.RESIDENTIAL));

        FeeType serviceFee = feeTypes.save(new FeeType(
                "PHI_DV_STD",
                "Phí dịch vụ chuẩn",
                FeeCategory.SERVICE_MANDATORY,
                new BigDecimal("5000.00"),
                "Áp dụng căn hộ ở"));
        FeeType managementFee = feeTypes.save(new FeeType(
                "PHI_QL_STD",
                "Phí quản lý chuẩn",
                FeeCategory.MANAGEMENT_MANDATORY,
                new BigDecimal("7000.00"),
                null));

        assertTrue(feeTypes.existsByFeeCode("PHI_DV_STD"));
        assertEquals(2, feeTypes.findAllByActiveTrueOrderByFeeCodeAsc().size());
        assertEquals("PHI_QL_STD", feeTypes.findAllByOrderByCategoryAscFeeCodeAsc().get(0).getFeeCode());

        Invoice invoice = invoices.save(new Invoice(
                "INV-202612-P1901",
                apartment,
                12,
                2026,
                new BigDecimal("80.00"),
                new BigDecimal("960000.00"),
                LocalDate.of(2026, 12, 20)));

        invoiceItems.save(new InvoiceItem(
                invoice,
                serviceFee,
                serviceFee.getFeeName(),
                new BigDecimal("80.00"),
                serviceFee.getUnitPrice(),
                new BigDecimal("400000.00")));
        invoiceItems.save(new InvoiceItem(
                invoice,
                managementFee,
                managementFee.getFeeName(),
                new BigDecimal("80.00"),
                managementFee.getUnitPrice(),
                new BigDecimal("560000.00")));

        entityManager.flush();
        entityManager.clear();

        assertTrue(invoices.existsByApartment_IdAndPeriodMonthAndPeriodYear(apartment.getId(), 12, 2026));
        assertEquals(1, invoices.findAllByPeriodYearAndPeriodMonthAndPaymentStatusOrderByApartment_RoomNumberAsc(
                2026, 12, PaymentStatus.UNPAID).size());
        assertEquals(2, invoiceItems.findAllByInvoice_IdOrderByIdAsc(invoice.getId()).size());
        assertEquals(2, invoiceItems.findAllByInvoice_IdInOrderByInvoice_IdAscIdAsc(List.of(invoice.getId())).size());

        Invoice loaded = invoices.findByInvoiceCode("INV-202612-P1901").orElseThrow();
        assertEquals(0L, loaded.getVersion());

        User loadedCashier = users.findById(cashier.getId()).orElseThrow();
        loaded.markPaid(loadedCashier, OffsetDateTime.of(2026, 12, 13, 10, 0, 0, 0, ZoneOffset.UTC));
        entityManager.flush();
        entityManager.clear();

        Invoice paidInvoice = invoices.findById(loaded.getId()).orElseThrow();
        assertEquals(PaymentStatus.PAID, paidInvoice.getPaymentStatus());
        assertEquals(1L, paidInvoice.getVersion());

        Receipt receipt = receipts.save(Receipt.forMandatoryInvoice(
                "REC-202612-0001",
                paidInvoice,
                "Nguyễn An",
                paidInvoice.getTotalAmount(),
                PaymentMethod.CASH,
                users.findById(cashier.getId()).orElseThrow()));
        entityManager.flush();
        entityManager.clear();

        assertTrue(receipts.existsByReceiptCode("REC-202612-0001"));
        Receipt fetchedReceipt = receipts.findByInvoice_Id(paidInvoice.getId()).orElseThrow();
        assertEquals(receipt.getId(), fetchedReceipt.getId());
        assertEquals(ReceiptType.MANDATORY_FEE, fetchedReceipt.getReceiptType());
        assertNull(fetchedReceipt.getFundContributionId());
        assertEquals(1, receipts.findAllByReceiptTypeOrderByIssuedAtDescIdDesc(ReceiptType.MANDATORY_FEE).size());
        assertEquals(1, invoices.findAllByApartment_RoomNumberContainingIgnoreCaseAndPaymentStatusOrderByPeriodYearDescPeriodMonthDesc(
                "1901", PaymentStatus.PAID).size());
    }
}
