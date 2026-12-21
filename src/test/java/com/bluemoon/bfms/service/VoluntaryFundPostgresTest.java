package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.FundContributionForm;
import com.bluemoon.bfms.fixture.JdbcFixtures;
import com.bluemoon.bfms.fixture.TestConstants.SqlState;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.PaymentMethod;
import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.FundContributionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Kiểm thử tích hợp PostgreSQL thật theo chuẩn nhóm ({@code BLUEMOON_PG_TEST_URL} / {@code bluemoon_app}),
 * tương tự {@link Sprint1PostgresTest} và {@link PaymentConcurrencyPostgresTest} (không cần Testcontainers).
 *
 * <p>Không gắn {@code @Transactional} lên lớp/phương thức test để mỗi thao tác xác nhận
 * hành vi thật của giao dịch, ràng buộc CHECK/XOR và quyền tối thiểu của role {@code bluemoon_app}.</p>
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
class VoluntaryFundPostgresTest {
    @Autowired
    private FundContributionRepository fundContributionRepository;
    @Autowired
    private FundContributionService fundContributionService;
    @Autowired
    private FinancialReportService financialReportService;
    @Autowired
    private ApartmentRepository apartmentRepository;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private TransactionTemplate transactionTemplate;

    /**
     * TC-DB-02a [NGHI VẤN BUG R-02] — US-009, US-010, NFR-03.
     * Trên PostgreSQL + Hibernate 6, biểu thức {@code (:param is null or ...)} với tham số {@code null}
     * (nhất là {@code OffsetDateTime}) có thể gây lỗi {@code could not determine data type of parameter}.
     */
    @Test
    @DisplayName("TC-DB-02a [BUG R-02]: Handle Null Filter Parameters in searchForReport on Real PostgreSQL")
    void tcDb02a_searchForReportHandlesNullParametersOnRealPostgres() {
        Long fundId = jdbc.queryForObject(
                "SELECT id FROM campaign_funds WHERE fund_code = 'FUND-NGHEO-2026'", Long.class);
        OffsetDateTime from = OffsetDateTime.of(2026, 11, 1, 0, 0, 0, 0, ZoneOffset.ofHours(7));
        OffsetDateTime to = OffsetDateTime.of(2027, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(7));

        assertNotNull(assertDoesNotThrow(() ->
                fundContributionRepository.searchForReport(null, null, null, null, null)));
        assertNotNull(assertDoesNotThrow(() ->
                fundContributionRepository.searchForReport(fundId, null, null, null, null)));
        assertNotNull(assertDoesNotThrow(() ->
                fundContributionRepository.searchForReport(null, from, null, null, null)));
        assertNotNull(assertDoesNotThrow(() ->
                fundContributionRepository.searchForReport(null, null, to, null, null)));
        assertNotNull(assertDoesNotThrow(() ->
                fundContributionRepository.searchForReport(null, null, null, 6, null)));
        assertNotNull(assertDoesNotThrow(() ->
                fundContributionRepository.searchForReport(null, null, null, null, 12)));
    }

    /**
     * TC-DB-02b — US-009, US-011, NĐ 93/2021, NFR-03.
     * Kiểm chứng {@code CHECK (amount >= 0)}, cô lập 0 VNĐ khỏi báo cáo nợ {@code US-011},
     * {@code CHECK} XOR của {@code receipts} và quyền tối thiểu {@code bluemoon_app} trên PostgreSQL thật.
     */
    @Test
    @DisplayName("TC-DB-02b: Enforce CHECK >= 0, 0 VND Isolation, Receipt XOR, and bluemoon_app Privileges on Real PostgreSQL")
    void tcDb02b_voluntaryChecksXorZeroVndAndAppPrivilegesHoldOnRealPostgres() {
        String suffix = UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        Long fundId = jdbc.queryForObject(
                "SELECT id FROM campaign_funds WHERE fund_code = 'FUND-NGHEO-2026'", Long.class);
        Long cashierId = jdbc.queryForObject(
                "SELECT id FROM users WHERE username = 'thuquy'", Long.class);
        Long invoiceId = jdbc.queryForObject(
                "SELECT id FROM invoices WHERE invoice_code = 'INV-202611-P602'", Long.class);

        Apartment apt = transactionTemplate.execute(status -> apartmentRepository.saveAndFlush(
                new Apartment("S4-" + suffix, 6, new BigDecimal("85.00"), ApartmentType.RESIDENTIAL)));
        assertNotNull(apt);

        DataAccessException negativeAmount = assertThrows(DataAccessException.class, () ->
                jdbc.update("""
                        INSERT INTO fund_contributions
                            (fund_id, apartment_id, contributor_name, amount, payment_method, recorded_by_user_id)
                        VALUES (?, ?, 'Người nộp âm', -0.01, 'CASH', ?)
                        """, fundId, apt.getId(), cashierId));
        assertEquals(SqlState.CHECK_VIOLATION, JdbcFixtures.sqlStateOf(negativeAmount));

        String receiptCode = fundContributionService.record(
                new FundContributionForm(fundId, apt.getId(), "Cư dân PG 0đ",
                        new BigDecimal("0.00"), PaymentMethod.CASH, "Kiểm thử PostgreSQL thật"),
                cashierId, "127.0.0.1");

        Map<String, Object> receiptRow = jdbc.queryForMap("""
                SELECT r.receipt_type, r.invoice_id, r.fund_contribution_id, r.total_amount, fc.amount AS contrib_amount
                FROM receipts r
                JOIN fund_contributions fc ON fc.id = r.fund_contribution_id
                WHERE r.receipt_code = ?
                """, receiptCode);
        assertEquals("VOLUNTARY_FUND", receiptRow.get("receipt_type"));
        assertNull(receiptRow.get("invoice_id"));
        Long savedContributionId = ((Number) receiptRow.get("fund_contribution_id")).longValue();
        assertEquals(0, BigDecimal.ZERO.compareTo((BigDecimal) receiptRow.get("total_amount")));
        assertEquals(0, BigDecimal.ZERO.compareTo((BigDecimal) receiptRow.get("contrib_amount")));

        assertTrue(financialReportService.getDebtReport(12, 2026, apt.getRoomNumber()).unpaidInvoices().stream()
                .noneMatch(row -> apt.getRoomNumber().equals(row.roomNumber())));

        DataAccessException bothNull = assertThrows(DataAccessException.class, () ->
                jdbc.update("""
                        INSERT INTO receipts
                            (receipt_code, receipt_type, invoice_id, fund_contribution_id,
                             payer_name, total_amount, payment_method, issued_by_user_id)
                        VALUES (?, 'VOLUNTARY_FUND', NULL, NULL, 'Test', 0.00, 'CASH', ?)
                        """, "RCP-XOR-NONE-" + suffix, cashierId));
        assertEquals(SqlState.CHECK_VIOLATION, JdbcFixtures.sqlStateOf(bothNull));

        DataAccessException bothSet = assertThrows(DataAccessException.class, () ->
                jdbc.update("""
                        INSERT INTO receipts
                            (receipt_code, receipt_type, invoice_id, fund_contribution_id,
                             payer_name, total_amount, payment_method, issued_by_user_id)
                        VALUES (?, 'VOLUNTARY_FUND', ?, ?, 'Test', 0.00, 'CASH', ?)
                        """, "RCP-XOR-BOTH-" + suffix, invoiceId, savedContributionId, cashierId));
        assertEquals(SqlState.CHECK_VIOLATION, JdbcFixtures.sqlStateOf(bothSet));

        DataAccessException wrongTypeLink = assertThrows(DataAccessException.class, () ->
                jdbc.update("""
                        INSERT INTO receipts
                            (receipt_code, receipt_type, invoice_id, fund_contribution_id,
                             payer_name, total_amount, payment_method, issued_by_user_id)
                        VALUES (?, 'VOLUNTARY_FUND', ?, NULL, 'Test', 0.00, 'CASH', ?)
                        """, "RCP-XOR-MIS-" + suffix, invoiceId, cashierId));
        assertEquals(SqlState.CHECK_VIOLATION, JdbcFixtures.sqlStateOf(wrongTypeLink));

        DataAccessException appUpdateReceipt = assertThrows(DataAccessException.class, () ->
                jdbc.update("UPDATE receipts SET payer_name = 'tampered' WHERE receipt_code = ?", receiptCode));
        assertEquals(SqlState.INSUFFICIENT_PRIVILEGE, JdbcFixtures.sqlStateOf(appUpdateReceipt));

        DataAccessException appDeleteReceipt = assertThrows(DataAccessException.class, () ->
                jdbc.update("DELETE FROM receipts WHERE receipt_code = ?", receiptCode));
        assertEquals(SqlState.INSUFFICIENT_PRIVILEGE, JdbcFixtures.sqlStateOf(appDeleteReceipt));

        DataAccessException appUpdateContribution = assertThrows(DataAccessException.class, () ->
                jdbc.update("UPDATE fund_contributions SET amount = 1.00 WHERE id = ?", savedContributionId));
        assertEquals(SqlState.INSUFFICIENT_PRIVILEGE, JdbcFixtures.sqlStateOf(appUpdateContribution));

        DataAccessException appDeleteContribution = assertThrows(DataAccessException.class, () ->
                jdbc.update("DELETE FROM fund_contributions WHERE id = ?", savedContributionId));
        assertEquals(SqlState.INSUFFICIENT_PRIVILEGE, JdbcFixtures.sqlStateOf(appDeleteContribution));
    }
}
