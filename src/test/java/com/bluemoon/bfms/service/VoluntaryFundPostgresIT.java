package com.bluemoon.bfms.service;

import com.bluemoon.bfms.fixture.JdbcFixtures;
import com.bluemoon.bfms.fixture.PgContainers;
import com.bluemoon.bfms.fixture.TestConstants.SqlState;
import com.bluemoon.bfms.repository.FundContributionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Kiểm thử tích hợp PostgreSQL thật (profile {@code -Ppostgres-it}) cho #P37 (TC-DB-02).
 *
 * <p>Kiểm chứng rủi ro <b>R-02</b>: lỗi JPQL typed-null trong
 * {@link FundContributionRepository#searchForReport} mà H2 thường che khuất,
 * đồng thời kiểm tra {@code CHECK (amount >= 0)}, {@code CHECK} XOR của {@code receipts},
 * trigger {@code trg_receipts_append_only} và quyền tối thiểu của role {@code bluemoon_app}.</p>
 */
@SpringBootTest(properties = {
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.jpa.show-sql=false"
})
class VoluntaryFundPostgresIT {
    private static final PostgreSQLContainer<?> PG = PgContainers.seeded();

    @DynamicPropertySource
    static void registerPostgres(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", PG::getJdbcUrl);
        registry.add("spring.datasource.username", () -> "bluemoon_app");
        registry.add("spring.datasource.password", () -> "bluemoon_test_pw");
    }

    @Autowired
    private FundContributionRepository fundContributionRepository;

    /**
     * TC-DB-02a [NGHI VẤN BUG R-02] — US-009, US-010, NFR-03.
     * Trên PostgreSQL + Hibernate 6, biểu thức {@code (:param is null or ...)} với tham số {@code null}
     * (nhất là {@code OffsetDateTime}) có thể gây lỗi {@code could not determine data type of parameter}.
     */
    @Test
    @DisplayName("TC-DB-02a [BUG R-02]: Handle Null Filter Parameters in searchForReport on Real PostgreSQL")
    void tcDb02a_searchForReportHandlesNullParametersOnRealPostgres() {
        OffsetDateTime from = OffsetDateTime.of(2026, 11, 1, 0, 0, 0, 0, ZoneOffset.ofHours(7));
        OffsetDateTime to = OffsetDateTime.of(2027, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(7));

        assertNotNull(assertDoesNotThrow(() ->
                fundContributionRepository.searchForReport(null, null, null, null, null)));
        assertNotNull(assertDoesNotThrow(() ->
                fundContributionRepository.searchForReport(1L, null, null, null, null)));
        assertNotNull(assertDoesNotThrow(() ->
                fundContributionRepository.searchForReport(null, from, null, null, null)));
        assertNotNull(assertDoesNotThrow(() ->
                fundContributionRepository.searchForReport(null, null, to, null, null)));
        assertNotNull(assertDoesNotThrow(() ->
                fundContributionRepository.searchForReport(null, null, null, 6, null)));
        assertNotNull(assertDoesNotThrow(() ->
                fundContributionRepository.searchForReport(null, null, null, null, 12)));
    }

    /** TC-DB-02b — US-009, NFR-03: Kiểm chứng CHECK >= 0, XOR receipts, append-only và quyền bluemoon_app trên PG. */
    @Test
    @DisplayName("TC-DB-02b: Enforce CHECK >= 0, Receipt XOR, Append-Only Trigger, and bluemoon_app Privileges on PostgreSQL")
    void tcDb02b_voluntaryChecksXorAppendOnlyAndAppPrivilegesHoldOnRealPostgres() {
        JdbcTemplate owner = PgContainers.ownerJdbc(PG);
        JdbcTemplate app = PgContainers.appJdbc(PG);

        Long fundId = owner.queryForObject(
                "SELECT id FROM campaign_funds WHERE fund_code = 'FUND-NGHEO-2026'", Long.class);
        Long aptId = owner.queryForObject(
                "SELECT id FROM apartments WHERE room_number = 'P.602'", Long.class);
        Long invoiceId = owner.queryForObject(
                "SELECT id FROM invoices WHERE invoice_code = 'INV-202611-P602'", Long.class);
        Long cashierId = owner.queryForObject(
                "SELECT id FROM users WHERE username = 'thuquy'", Long.class);
        Long existingContributionId = owner.queryForObject(
                "SELECT id FROM fund_contributions LIMIT 1", Long.class);

        DataAccessException negativeAmount = assertThrows(DataAccessException.class, () ->
                app.update("""
                        INSERT INTO fund_contributions
                            (fund_id, apartment_id, contributor_name, amount, payment_method, recorded_by_user_id)
                        VALUES (?, ?, 'Người nộp âm', -0.01, 'CASH', ?)
                        """, fundId, aptId, cashierId));
        assertEquals(SqlState.CHECK_VIOLATION, JdbcFixtures.sqlStateOf(negativeAmount));

        int insertedZero = app.update("""
                INSERT INTO fund_contributions
                    (fund_id, apartment_id, contributor_name, amount, payment_method, recorded_by_user_id)
                VALUES (?, ?, 'IT Không Tham Gia', 0.00, 'CASH', ?)
                """, fundId, aptId, cashierId);
        assertEquals(1, insertedZero);

        DataAccessException bothNull = assertThrows(DataAccessException.class, () ->
                owner.update("""
                        INSERT INTO receipts
                            (receipt_code, receipt_type, invoice_id, fund_contribution_id,
                             payer_name, total_amount, payment_method, issued_by_user_id)
                        VALUES ('RCP-IT-NONE', 'VOLUNTARY_FUND', NULL, NULL, 'Test', 0.00, 'CASH', ?)
                        """, cashierId));
        assertEquals(SqlState.CHECK_VIOLATION, JdbcFixtures.sqlStateOf(bothNull));

        DataAccessException bothSet = assertThrows(DataAccessException.class, () ->
                owner.update("""
                        INSERT INTO receipts
                            (receipt_code, receipt_type, invoice_id, fund_contribution_id,
                             payer_name, total_amount, payment_method, issued_by_user_id)
                        VALUES ('RCP-IT-BOTH', 'VOLUNTARY_FUND', ?, ?, 'Test', 0.00, 'CASH', ?)
                        """, invoiceId, existingContributionId, cashierId));
        assertEquals(SqlState.CHECK_VIOLATION, JdbcFixtures.sqlStateOf(bothSet));

        DataAccessException wrongTypeLink = assertThrows(DataAccessException.class, () ->
                owner.update("""
                        INSERT INTO receipts
                            (receipt_code, receipt_type, invoice_id, fund_contribution_id,
                             payer_name, total_amount, payment_method, issued_by_user_id)
                        VALUES ('RCP-IT-MISMATCH', 'VOLUNTARY_FUND', ?, NULL, 'Test', 0.00, 'CASH', ?)
                        """, invoiceId, cashierId));
        assertEquals(SqlState.CHECK_VIOLATION, JdbcFixtures.sqlStateOf(wrongTypeLink));

        DataAccessException appUpdateReceipt = assertThrows(DataAccessException.class, () ->
                app.update("UPDATE receipts SET payer_name = 'tampered' WHERE receipt_type = 'VOLUNTARY_FUND'"));
        assertEquals(SqlState.INSUFFICIENT_PRIVILEGE, JdbcFixtures.sqlStateOf(appUpdateReceipt));

        DataAccessException appDeleteReceipt = assertThrows(DataAccessException.class, () ->
                app.update("DELETE FROM receipts WHERE receipt_type = 'VOLUNTARY_FUND'"));
        assertEquals(SqlState.INSUFFICIENT_PRIVILEGE, JdbcFixtures.sqlStateOf(appDeleteReceipt));

        DataAccessException appUpdateContribution = assertThrows(DataAccessException.class, () ->
                app.update("UPDATE fund_contributions SET amount = 1.00 WHERE id = ?", existingContributionId));
        assertEquals(SqlState.INSUFFICIENT_PRIVILEGE, JdbcFixtures.sqlStateOf(appUpdateContribution));

        DataAccessException appDeleteContribution = assertThrows(DataAccessException.class, () ->
                app.update("DELETE FROM fund_contributions WHERE id = ?", existingContributionId));
        assertEquals(SqlState.INSUFFICIENT_PRIVILEGE, JdbcFixtures.sqlStateOf(appDeleteContribution));

        DataAccessException ownerUpdateReceipt = assertThrows(DataAccessException.class, () ->
                owner.update("UPDATE receipts SET payer_name = 'tampered' WHERE receipt_type = 'VOLUNTARY_FUND'"));
        assertEquals(SqlState.CHECK_VIOLATION, JdbcFixtures.sqlStateOf(ownerUpdateReceipt));

        DataAccessException ownerDeleteReceipt = assertThrows(DataAccessException.class, () ->
                owner.update("DELETE FROM receipts WHERE receipt_type = 'VOLUNTARY_FUND'"));
        assertEquals(SqlState.CHECK_VIOLATION, JdbcFixtures.sqlStateOf(ownerDeleteReceipt));
    }
}
