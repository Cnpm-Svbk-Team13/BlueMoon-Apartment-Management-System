package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.PaymentForm;
import com.bluemoon.bfms.fixture.JdbcFixtures;
import com.bluemoon.bfms.fixture.TestConstants.SqlState;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.FeeCategory;
import com.bluemoon.bfms.model.FeeType;
import com.bluemoon.bfms.model.Invoice;
import com.bluemoon.bfms.model.InvoiceItem;
import com.bluemoon.bfms.model.PaymentMethod;
import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.FeeTypeRepository;
import com.bluemoon.bfms.repository.InvoiceItemRepository;
import com.bluemoon.bfms.repository.InvoiceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Kiểm thử cạnh tranh khóa lạc quan {@code @Version} trên PostgreSQL thật
 * (#P28 / QA-S3-02, US-007, AGENTS.md Mục 3).
 *
 * <p>Không gắn {@code @Transactional} lên lớp/phương thức test để dữ liệu
 * chuẩn bị được commit trước khi hai luồng chạy hai transaction độc lập.</p>
 */
@EnabledIfEnvironmentVariable(named = "BLUEMOON_PG_TEST_URL",
        matches = "jdbc:postgresql://(?:localhost|127\\.0\\.0\\.1):[0-9]+/bluemoon_(?:sprint[0-9]+_)?test(?:_[a-z0-9]+)?")
@SpringBootTest(properties = {
        "spring.datasource.url=${BLUEMOON_PG_TEST_URL}",
        "spring.datasource.username=bluemoon_app",
        "spring.datasource.password=${BLUEMOON_PG_TEST_PASSWORD}",
        "spring.datasource.hikari.connection-init-sql=SET statement_timeout = '15s'",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class PaymentConcurrencyPostgresTest {
    @Autowired
    private PaymentService paymentService;
    @Autowired
    private ApartmentRepository apartmentRepository;
    @Autowired
    private FeeTypeRepository feeTypeRepository;
    @Autowired
    private InvoiceRepository invoiceRepository;
    @Autowired
    private InvoiceItemRepository invoiceItemRepository;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private TransactionTemplate transactionTemplate;

    @Test
    void concurrentPayInvoiceOnSingleInvoiceAllowsOnlyOneSuccessAndOneReceipt() throws Exception {
        Long cashierId = userId("thuquy");
        Long invoiceId = createCommittedUnpaidInvoice(12, 2026);

        RaceOutcome outcome = race(
                () -> paymentService.payInvoice(
                        invoiceId, paymentForm(0L, PaymentMethod.CASH, "Nguyễn Văn A"), cashierId, "127.0.0.1"),
                () -> paymentService.payInvoice(
                        invoiceId, paymentForm(0L, PaymentMethod.CASH, "Nguyễn Văn B"), cashierId, "127.0.0.2"));

        assertEquals(1, outcome.successes().size());
        assertEquals("REC-INV-" + invoiceId, outcome.successes().getFirst());
        assertEquals(1, outcome.failures().size());
        assertInstanceOf(ObjectOptimisticLockingFailureException.class, outcome.failures().getFirst());

        Map<String, Object> invoiceRow = jdbc.queryForMap(
                "SELECT payment_status, version, paid_at, paid_by_user_id FROM invoices WHERE id = ?", invoiceId);
        assertEquals("PAID", invoiceRow.get("payment_status"));
        assertEquals(1L, ((Number) invoiceRow.get("version")).longValue());
        assertNotNull(invoiceRow.get("paid_at"));
        assertEquals(cashierId, ((Number) invoiceRow.get("paid_by_user_id")).longValue());

        assertEquals(1, jdbc.queryForObject(
                "SELECT count(*) FROM receipts WHERE invoice_id = ?", Integer.class, invoiceId));
        assertEquals(1, jdbc.queryForObject(
                "SELECT count(*) FROM audit_logs WHERE entity_name = 'Invoice' AND entity_id = ? AND action = 'PAY_INVOICE'",
                Integer.class, invoiceId));
    }

    @Test
    void repeatedConcurrentRacesAcrossCashierAndAccountantKeepSingleWinnerPerInvoice() throws Exception {
        Long cashierId = userId("thuquy");
        Long accountantId = userId("ketoan");

        for (int round = 1; round <= 5; round++) {
            Long invoiceId = createCommittedUnpaidInvoice(round, 2027);
            RaceOutcome outcome = race(
                    () -> paymentService.payInvoice(
                            invoiceId, paymentForm(0L, PaymentMethod.CASH, "Thu quỹ"), cashierId, "127.0.0.1"),
                    () -> paymentService.payInvoice(
                            invoiceId, paymentForm(0L, PaymentMethod.BANK_TRANSFER, "Kế toán"),
                            accountantId, "127.0.0.2"));

            assertEquals(1, outcome.successes().size());
            assertEquals("REC-INV-" + invoiceId, outcome.successes().getFirst());
            assertEquals(1, outcome.failures().size());
            assertInstanceOf(ObjectOptimisticLockingFailureException.class, outcome.failures().getFirst());
            assertEquals(1, jdbc.queryForObject(
                    "SELECT count(*) FROM receipts WHERE invoice_id = ?", Integer.class, invoiceId));
            assertEquals(1, jdbc.queryForObject(
                    "SELECT count(*) FROM audit_logs WHERE entity_name = 'Invoice' AND entity_id = ? AND action = 'PAY_INVOICE'",
                    Integer.class, invoiceId));
        }
    }

    @Test
    void sequentialReplayOnPaidInvoiceRejectsBothStaleAndCurrentVersions() {
        Long cashierId = userId("thuquy");
        Long invoiceId = createCommittedUnpaidInvoice(11, 2027);
        String receiptCode = paymentService.payInvoice(
                invoiceId, paymentForm(0L, PaymentMethod.CASH, "Nguyễn Văn A"), cashierId, "127.0.0.1");
        assertEquals("REC-INV-" + invoiceId, receiptCode);

        assertThrows(ObjectOptimisticLockingFailureException.class, () -> paymentService.payInvoice(
                invoiceId, paymentForm(0L, PaymentMethod.CASH, "Thử lại v0"), cashierId, "127.0.0.1"));
        assertThrows(ObjectOptimisticLockingFailureException.class, () -> paymentService.payInvoice(
                invoiceId, paymentForm(1L, PaymentMethod.CASH, "Thử lại v1"), cashierId, "127.0.0.1"));

        assertEquals(1L, jdbc.queryForObject("SELECT version FROM invoices WHERE id = ?", Long.class, invoiceId));
        assertEquals(1, jdbc.queryForObject(
                "SELECT count(*) FROM receipts WHERE invoice_id = ?", Integer.class, invoiceId));
        assertEquals(1, jdbc.queryForObject(
                "SELECT count(*) FROM audit_logs WHERE entity_name = 'Invoice' AND entity_id = ? AND action = 'PAY_INVOICE'",
                Integer.class, invoiceId));
    }

    @Test
    void receiptXorInvariantExactDecimalAndAppendOnlyPrivilegesHoldOnPostgres() {
        Long cashierId = userId("thuquy");
        Long invoiceId = createCommittedUnpaidInvoice(10, 2027);
        paymentService.payInvoice(
                invoiceId, paymentForm(0L, PaymentMethod.BANK_TRANSFER, "Trần Văn C"), cashierId, "127.0.0.1");

        Map<String, Object> receiptRow = jdbc.queryForMap("""
                SELECT r.receipt_type, r.invoice_id, r.fund_contribution_id, r.total_amount, i.total_amount AS inv_total
                FROM receipts r
                JOIN invoices i ON i.id = r.invoice_id
                WHERE r.invoice_id = ?
                """, invoiceId);
        assertEquals("MANDATORY_FEE", receiptRow.get("receipt_type"));
        assertEquals(invoiceId, ((Number) receiptRow.get("invoice_id")).longValue());
        assertNull(receiptRow.get("fund_contribution_id"));
        assertEquals(0, ((BigDecimal) receiptRow.get("inv_total"))
                .compareTo((BigDecimal) receiptRow.get("total_amount")));

        DataAccessException updateFailure = assertThrows(DataAccessException.class, () ->
                jdbc.update("UPDATE receipts SET payer_name = 'hack' WHERE invoice_id = ?", invoiceId));
        assertEquals(SqlState.INSUFFICIENT_PRIVILEGE, JdbcFixtures.sqlStateOf(updateFailure));

        DataAccessException deleteFailure = assertThrows(DataAccessException.class, () ->
                jdbc.update("DELETE FROM receipts WHERE invoice_id = ?", invoiceId));
        assertEquals(SqlState.INSUFFICIENT_PRIVILEGE, JdbcFixtures.sqlStateOf(deleteFailure));
    }

    private Long userId(String username) {
        return jdbc.queryForObject("SELECT id FROM users WHERE username = ?", Long.class, username);
    }

    private Long createCommittedUnpaidInvoice(int month, int year) {
        return transactionTemplate.execute(status -> {
            String suffix = UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
            BigDecimal area = new BigDecimal("80.00");
            BigDecimal unitPrice = new BigDecimal("5000.00");
            BigDecimal total = new BigDecimal("400000.00");

            Apartment apartment = apartmentRepository.saveAndFlush(
                    new Apartment("S3-" + suffix, 6, area, ApartmentType.RESIDENTIAL));
            FeeType fee = feeTypeRepository.saveAndFlush(new FeeType(
                    "PGFEE-" + suffix, "Phí dịch vụ PG", FeeCategory.SERVICE_MANDATORY, unitPrice, null));
            Invoice invoice = invoiceRepository.saveAndFlush(new Invoice(
                    "PG-" + year + String.format(Locale.ROOT, "%02d", month) + "-" + suffix,
                    apartment,
                    month,
                    year,
                    area,
                    total,
                    LocalDate.of(year, month, 28)));
            invoiceItemRepository.saveAndFlush(
                    new InvoiceItem(invoice, fee, fee.getFeeName(), area, unitPrice, total));
            return invoice.getId();
        });
    }

    private RaceOutcome race(Callable<String> first, Callable<String> second) throws Exception {
        var executor = Executors.newFixedThreadPool(2);
        var barrier = new CyclicBarrier(2);
        try {
            var left = executor.submit(() -> runAtBarrier(barrier, first));
            var right = executor.submit(() -> runAtBarrier(barrier, second));
            List<String> successes = new ArrayList<>();
            List<RuntimeException> failures = new ArrayList<>();
            for (AttemptResult result : List.of(left.get(40, TimeUnit.SECONDS), right.get(40, TimeUnit.SECONDS))) {
                if (result.failure() != null) {
                    failures.add(result.failure());
                } else {
                    successes.add(result.receiptCode());
                }
            }
            return new RaceOutcome(successes, failures);
        } finally {
            executor.shutdownNow();
        }
    }

    private AttemptResult runAtBarrier(CyclicBarrier barrier, Callable<String> operation) throws Exception {
        barrier.await(10, TimeUnit.SECONDS);
        try {
            return new AttemptResult(operation.call(), null);
        } catch (RuntimeException exception) {
            return new AttemptResult(null, exception);
        }
    }

    private static PaymentForm paymentForm(Long expectedVersion, PaymentMethod method, String payerName) {
        PaymentForm form = new PaymentForm();
        form.setExpectedVersion(expectedVersion);
        form.setPaymentMethod(method);
        form.setPayerName(payerName);
        return form;
    }

    private record AttemptResult(String receiptCode, RuntimeException failure) {
    }

    private record RaceOutcome(List<String> successes, List<RuntimeException> failures) {
    }
}
