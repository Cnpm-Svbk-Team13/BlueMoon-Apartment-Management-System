package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.PaymentForm;
import com.bluemoon.bfms.fixture.JdbcFixtures;
import com.bluemoon.bfms.fixture.PgContainers;
import com.bluemoon.bfms.model.PaymentMethod;
import com.bluemoon.bfms.repository.InvoiceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Kiểm tra cạnh tranh thật của US-007 trên PostgreSQL cô lập với role ứng dụng. */
@SpringBootTest(properties = {
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.datasource.hikari.connection-init-sql=SET statement_timeout = '15s'"
})
class PaymentConcurrencyPostgresIT {
    @Autowired private PaymentService payments;
    @Autowired private InvoiceRepository invoices;
    @Autowired private TransactionTemplate transactions;

    @DynamicPropertySource
    static void postgres(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", PgContainers.PLAIN::getJdbcUrl);
        registry.add("spring.datasource.username", () -> "bluemoon_app");
        registry.add("spring.datasource.password", () -> "bluemoon_test_pw");
    }

    @Test
    void concurrentCashiersCreateExactlyOneReceiptAndAudit() throws Exception {
        var owner = PgContainers.ownerJdbc(PgContainers.PLAIN);
        var fixtures = new JdbcFixtures(owner);
        long apartmentId = fixtures.apartment();
        Long invoiceId = owner.queryForObject("""
                INSERT INTO invoices (invoice_code, apartment_id, period_month, period_year,
                                      area_sqm_snapshot, total_amount, due_date)
                VALUES (?, ?, 12, 2026, 80.00, 400000.00, DATE '2026-12-31') RETURNING id
                """, Long.class, "IT-" + UUID.randomUUID().toString().toUpperCase(java.util.Locale.ROOT), apartmentId);
        long first = fixtures.account("cashier-a-" + apartmentId, "ROLE_CASHIER", true);
        long second = fixtures.account("cashier-b-" + apartmentId, "ROLE_CASHIER", true);
        var ready = new CyclicBarrier(2);

        try (var executor = Executors.newFixedThreadPool(2)) {
            var left = executor.submit(() -> attempt(invoiceId, first, ready));
            var right = executor.submit(() -> attempt(invoiceId, second, ready));
            assertEquals(1, List.of(left.get(30, TimeUnit.SECONDS), right.get(30, TimeUnit.SECONDS))
                    .stream().filter(Boolean::booleanValue).count());
        }
        assertEquals("PAID", owner.queryForObject(
                "SELECT payment_status FROM invoices WHERE id = ?", String.class, invoiceId));
        assertEquals(1, owner.queryForObject(
                "SELECT count(*) FROM receipts WHERE invoice_id = ?", Integer.class, invoiceId));
        assertEquals(1, owner.queryForObject("""
                SELECT count(*) FROM audit_logs WHERE action = 'PAY_INVOICE' AND entity_id = ?
                """, Integer.class, invoiceId));
    }

    private boolean attempt(Long invoiceId, long cashierId, CyclicBarrier ready) {
        try {
            transactions.executeWithoutResult(status -> {
                var invoice = invoices.findById(invoiceId).orElseThrow();
                var form = new PaymentForm();
                form.setExpectedVersion(invoice.getVersion());
                form.setPaymentMethod(PaymentMethod.CASH);
                form.setPayerName("Người nộp mẫu");
                try {
                    ready.await(10, TimeUnit.SECONDS);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException(exception);
                } catch (java.util.concurrent.BrokenBarrierException | java.util.concurrent.TimeoutException exception) {
                    throw new IllegalStateException(exception);
                }
                payments.payInvoice(invoiceId, form, cashierId, null);
            });
            return true;
        } catch (ObjectOptimisticLockingFailureException exception) {
            return false;
        }
    }
}
