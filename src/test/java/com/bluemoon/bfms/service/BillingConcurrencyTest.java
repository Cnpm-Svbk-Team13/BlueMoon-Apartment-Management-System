package com.bluemoon.bfms.service;

import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.FeeCategory;
import com.bluemoon.bfms.model.FeeType;
import com.bluemoon.bfms.model.Invoice;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.model.UserRole;
import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.FeeTypeRepository;
import com.bluemoon.bfms.repository.InvoiceRepository;
import com.bluemoon.bfms.repository.PersonRepository;
import com.bluemoon.bfms.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Hồi quy P21: dùng lại mã căn và lập bảng kê đồng thời. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:billing_concurrency;MODE=PostgreSQL;LOCK_TIMEOUT=10000",
        "spring.jpa.show-sql=false"
})
@ActiveProfiles("test")
class BillingConcurrencyTest {
    @Autowired private BillingService billing;
    @Autowired private ApartmentRepository apartments;
    @Autowired private FeeTypeRepository fees;
    @Autowired private InvoiceRepository invoices;
    @Autowired private PersonRepository persons;
    @Autowired private UserRepository users;
    @Autowired private TransactionTemplate transactions;

    @Test
    void reusesLegacyRoomNumberAndSkipsInvoicesAfterConcurrentBatchCommits() throws Exception {
        BigDecimal area = new BigDecimal("80.00");
        LocalDate dueDate = LocalDate.of(2026, 12, 31);
        Person person = persons.save(new Person("Kế toán mẫu", null, null, "billing@example.test"));
        Long actorId = users.save(new User("billing_test", "test-hash", person, UserRole.ROLE_ACCOUNTANT)).getId();
        fees.save(new FeeType("SERVICE", "Phí dịch vụ", FeeCategory.SERVICE_MANDATORY,
                new BigDecimal("5000.00"), null));

        Apartment original = apartments.save(new Apartment("P.601", 6, area, ApartmentType.RESIDENTIAL));
        String legacyCode = "INV-202612-P.601";
        invoices.save(new Invoice(legacyCode, original, 12, 2026, area, new BigDecimal("400000.00"), dueDate));
        original.updateDetails("P.603", 6, area, ApartmentType.RESIDENTIAL, original.getStatus(), null);
        apartments.save(original);
        Apartment replacement = apartments.save(new Apartment("P.601", 6, area, ApartmentType.RESIDENTIAL));

        try (var executor = Executors.newSingleThreadExecutor()) {
            var competingBatch = transactions.execute(transaction -> {
                var first = billing.generateMonthlyInvoices(12, 2026, dueDate, actorId, null);
                assertEquals(1, first.createdCount());
                assertEquals(1, first.skippedExistingCount());

                CountDownLatch started = new CountDownLatch(1);
                var second = executor.submit(() -> {
                    started.countDown();
                    return billing.generateMonthlyInvoices(12, 2026, actorId, null);
                });
                assertTrue(assertDoesNotThrow(() -> started.await(5, TimeUnit.SECONDS)));
                assertThrows(TimeoutException.class, () -> second.get(500, TimeUnit.MILLISECONDS));
                return second;
            });

            var second = competingBatch.get(10, TimeUnit.SECONDS);
            assertEquals(0, second.createdCount());
            assertEquals(2, second.skippedExistingCount());
        }

        assertEquals(2, invoices.count());
        assertEquals(original.getId(), invoices.findByInvoiceCode(legacyCode).orElseThrow().getApartment().getId());
        assertEquals(replacement.getId(), invoices.findByInvoiceCode("BILL-202612-" + replacement.getId())
                .orElseThrow().getApartment().getId());
    }
}
