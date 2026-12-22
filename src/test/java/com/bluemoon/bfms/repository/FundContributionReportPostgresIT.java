package com.bluemoon.bfms.repository;

import com.bluemoon.bfms.dto.FundReportFilterForm;
import com.bluemoon.bfms.dto.FundReportView;
import com.bluemoon.bfms.fixture.JdbcFixtures;
import com.bluemoon.bfms.fixture.PgContainers;
import com.bluemoon.bfms.model.FundContribution;
import com.bluemoon.bfms.service.FinancialReportService;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static com.bluemoon.bfms.fixture.TestConstants.APT_VACANT;
import static com.bluemoon.bfms.fixture.TestConstants.AREA_TYPICAL;
import static com.bluemoon.bfms.fixture.TestConstants.ROLE_CASHIER;
import static com.bluemoon.bfms.fixture.TestConstants.TYPE_RESIDENTIAL;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Kiểm chứng sửa lỗi #172: {@link FundContributionRepository#searchForReport}
 * xử lý an toàn toàn bộ tổ hợp tham số {@code null} trên PostgreSQL thật với role ứng dụng,
 * đồng thời giữ eager fetch qua {@code @EntityGraph} và thứ tự sắp xếp ổn định.
 */
@SpringBootTest(properties = {
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.datasource.hikari.connection-init-sql=SET statement_timeout = '15s'"
})
class FundContributionReportPostgresIT {
    @Autowired private FundContributionRepository fundContributionRepository;
    @Autowired private FinancialReportService financialReportService;

    @DynamicPropertySource
    static void postgres(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", PgContainers.PLAIN::getJdbcUrl);
        registry.add("spring.datasource.username", () -> "bluemoon_app");
        registry.add("spring.datasource.password", () -> "bluemoon_test_pw");
    }

    @Test
    void searchForReportHandlesAllNullCombinationsAndEagerFetchesOnRealPostgres() {
        var owner = PgContainers.ownerJdbc(PgContainers.PLAIN);
        var fixtures = new JdbcFixtures(owner);
        String suffix = UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        long cashierId = fixtures.account("fund-it-" + suffix.toLowerCase(Locale.ROOT), ROLE_CASHIER, true);

        String roomFloor6 = "IT6-" + suffix;
        String roomFloor12 = "IT12-" + suffix;
        long aptFloor6 = fixtures.apartment(roomFloor6, 6, AREA_TYPICAL, TYPE_RESIDENTIAL, APT_VACANT);
        long aptFloor12 = fixtures.apartment(roomFloor12, 12, AREA_TYPICAL, TYPE_RESIDENTIAL, APT_VACANT);

        String fundCodeA = "FUND-ITA-" + suffix;
        String fundCodeB = "FUND-ITB-" + suffix;
        long fundA = owner.queryForObject("""
                INSERT INTO campaign_funds (fund_code, fund_name, start_date, end_date, created_by_user_id)
                VALUES (?, ?, DATE '2026-11-01', DATE '2026-12-31', ?) RETURNING id
                """, Long.class, fundCodeA, "Quỹ IT A " + suffix, cashierId);
        long fundB = owner.queryForObject("""
                INSERT INTO campaign_funds (fund_code, fund_name, start_date, end_date, created_by_user_id)
                VALUES (?, ?, DATE '2026-11-01', DATE '2026-12-31', ?) RETURNING id
                """, Long.class, fundCodeB, "Quỹ IT B " + suffix, cashierId);

        OffsetDateTime novTime = OffsetDateTime.of(2026, 11, 15, 9, 0, 0, 0, ZoneOffset.ofHours(7));
        OffsetDateTime decTimeEarly = OffsetDateTime.of(2026, 12, 5, 10, 0, 0, 0, ZoneOffset.ofHours(7));
        OffsetDateTime decTimeLate = OffsetDateTime.of(2026, 12, 10, 14, 0, 0, 0, ZoneOffset.ofHours(7));

        long cNovFloor6 = insertContribution(owner, fundA, aptFloor6, "Người A1",
                new BigDecimal("100000.00"), cashierId, novTime);
        long cDecFloor6 = insertContribution(owner, fundA, aptFloor6, "Người A2",
                new BigDecimal("200000.00"), cashierId, decTimeLate);
        long cDecFloor12 = insertContribution(owner, fundB, aptFloor12, "Người B1",
                new BigDecimal("300000.00"), cashierId, decTimeEarly);

        OffsetDateTime fromDec = OffsetDateTime.of(2026, 12, 1, 0, 0, 0, 0, ZoneOffset.ofHours(7));
        OffsetDateTime toDecExclusive = OffsetDateTime.of(2026, 12, 11, 0, 0, 0, 0, ZoneOffset.ofHours(7));

        // 1. Toàn bộ 7 tổ hợp tham số null / non-null phải chạy sạch trên PostgreSQL thật.
        List<FundContribution> allRows = assertDoesNotThrow(() ->
                fundContributionRepository.searchForReport(null, null, null, null, null));
        assertTrue(allRows.stream().map(FundContribution::getId)
                .toList().containsAll(List.of(cNovFloor6, cDecFloor6, cDecFloor12)));

        List<FundContribution> byFundA = assertDoesNotThrow(() ->
                fundContributionRepository.searchForReport(fundA, null, null, null, null));
        assertEquals(List.of(cDecFloor6, cNovFloor6), byFundA.stream().map(FundContribution::getId).toList());

        List<FundContribution> fromDecRows = assertDoesNotThrow(() ->
                fundContributionRepository.searchForReport(null, fromDec, null, null, null));
        assertTrue(fromDecRows.stream().map(FundContribution::getId).toList()
                .containsAll(List.of(cDecFloor6, cDecFloor12)));
        assertTrue(fromDecRows.stream().noneMatch(c -> c.getId().equals(cNovFloor6)));

        List<FundContribution> beforeDecExclusive = assertDoesNotThrow(() ->
                fundContributionRepository.searchForReport(null, null, toDecExclusive, null, null));
        assertTrue(beforeDecExclusive.stream().map(FundContribution::getId).toList()
                .containsAll(List.of(cNovFloor6, cDecFloor6, cDecFloor12)));

        List<FundContribution> minFloor12 = assertDoesNotThrow(() ->
                fundContributionRepository.searchForReport(null, null, null, 12, null));
        assertTrue(minFloor12.stream().anyMatch(c -> c.getId().equals(cDecFloor12)));
        assertTrue(minFloor12.stream().noneMatch(c -> c.getId().equals(cNovFloor6) || c.getId().equals(cDecFloor6)));

        List<FundContribution> maxFloor6 = assertDoesNotThrow(() ->
                fundContributionRepository.searchForReport(null, null, null, null, 6));
        assertTrue(maxFloor6.stream().map(FundContribution::getId).toList()
                .containsAll(List.of(cDecFloor6, cNovFloor6)));
        assertTrue(maxFloor6.stream().noneMatch(c -> c.getId().equals(cDecFloor12)));

        List<FundContribution> combined = assertDoesNotThrow(() ->
                fundContributionRepository.searchForReport(fundA, fromDec, toDecExclusive, 6, 12));
        assertEquals(List.of(cDecFloor6), combined.stream().map(FundContribution::getId).toList());

        // 2. Xác minh @EntityGraph đã khởi tạo đủ quan hệ ngoài transaction (không LazyInitializationException).
        FundContribution fetched = combined.getFirst();
        assertTrue(Hibernate.isInitialized(fetched.getFund()));
        assertTrue(Hibernate.isInitialized(fetched.getApartment()));
        assertTrue(Hibernate.isInitialized(fetched.getRecordedBy()));
        assertEquals(fundCodeA, fetched.getFund().getFundCode());
        assertEquals(roomFloor6, fetched.getApartment().getRoomNumber());
        assertEquals("fund-it-" + suffix.toLowerCase(Locale.ROOT), fetched.getRecordedBy().getUsername());

        // 3. Xác minh đầu cuối FinancialReportService.getFundReport với bộ lọc rỗng và publicMode=true.
        FundReportView report = assertDoesNotThrow(() ->
                financialReportService.getFundReport(new FundReportFilterForm(null, null, null, null, null, true)));
        assertTrue(report.summary().contributionCount() >= 3L);
        assertTrue(report.summary().publicMode());
        assertTrue(report.contributions().stream()
                .allMatch(row -> row.headNationalId() == null && row.headPhone() == null));
    }

    private static long insertContribution(
            org.springframework.jdbc.core.JdbcTemplate owner,
            long fundId,
            long apartmentId,
            String contributorName,
            BigDecimal amount,
            long recordedByUserId,
            OffsetDateTime contributedAt) {
        return owner.queryForObject("""
                INSERT INTO fund_contributions (
                    fund_id, apartment_id, contributor_name, amount,
                    payment_method, recorded_by_user_id, contributed_at)
                VALUES (?, ?, ?, ?, 'CASH', ?, ?) RETURNING id
                """, Long.class, fundId, apartmentId, contributorName, amount, recordedByUserId, contributedAt);
    }
}
