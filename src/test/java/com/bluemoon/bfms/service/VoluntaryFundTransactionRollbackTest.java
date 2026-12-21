package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.FundContributionForm;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.AuditLog;
import com.bluemoon.bfms.model.CampaignFund;
import com.bluemoon.bfms.model.PaymentMethod;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.model.Receipt;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.model.UserRole;
import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.CampaignFundRepository;
import com.bluemoon.bfms.repository.FundContributionRepository;
import com.bluemoon.bfms.repository.PersonRepository;
import com.bluemoon.bfms.repository.ReceiptRepository;
import com.bluemoon.bfms.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.math.BigDecimal;
import java.time.LocalDate;

import static com.bluemoon.bfms.fixture.TestConstants.uniqueEmail;
import static com.bluemoon.bfms.fixture.TestConstants.uniquePhone;
import static com.bluemoon.bfms.fixture.TestConstants.uniqueRoom;
import static com.bluemoon.bfms.fixture.TestConstants.uniqueUsername;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;

/**
 * Kiểm thử rollback ACID của {@link FundContributionService#record} trên H2
 * (#P37 / TC-CONC-01, NFR-03, RSK-04).
 *
 * <p>Không gắn {@code @Transactional} lên lớp/test để Spring mở và rollback
 * transaction thật của Service khi lưu biên lai hoặc audit lỗi giữa chừng.</p>
 */
@SpringBootTest
@ActiveProfiles("test")
class VoluntaryFundTransactionRollbackTest {
    @Autowired private FundContributionService fundContributionService;
    @Autowired private PersonRepository persons;
    @Autowired private UserRepository users;
    @Autowired private ApartmentRepository apartments;
    @Autowired private CampaignFundRepository campaignFunds;
    @Autowired private FundContributionRepository fundContributions;

    @MockitoSpyBean private ReceiptRepository receiptRepository;
    @MockitoSpyBean private AuditLogRepository auditLogRepository;

    private Long cashierId;
    private Long fundId;
    private Long apartmentId;

    @BeforeEach
    void seedCommittedFixtures() {
        Person person = persons.saveAndFlush(
                new Person("Thu Quỹ Rollback", null, uniquePhone(), uniqueEmail()));
        User cashier = users.saveAndFlush(
                new User(uniqueUsername(), "hash", person, UserRole.ROLE_CASHIER));
        CampaignFund fund = campaignFunds.saveAndFlush(new CampaignFund(
                "FUND-RB-" + System.nanoTime() % 1_000_000_000L,
                "Quỹ Kiểm Thử Rollback",
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31),
                null, null, null, cashier));
        Apartment apartment = apartments.saveAndFlush(
                new Apartment(uniqueRoom(), 6, new BigDecimal("75.50"), ApartmentType.RESIDENTIAL));

        cashierId = cashier.getId();
        fundId = fund.getId();
        apartmentId = apartment.getId();
    }

    @AfterEach
    void resetSpies() {
        reset(receiptRepository, auditLogRepository);
    }

    /** TC-CONC-01a — US-009, NFR-03, RSK-04: Rollback đóng góp khi lưu biên lai thất bại. */
    @Test
    @DisplayName("TC-CONC-01a: Roll Back FundContribution When Receipt Save Fails")
    void tcConc01a_rollsBackContributionWhenReceiptSaveFails() {
        long beforeContributions = fundContributions.count();
        long beforeReceipts = receiptRepository.count();

        doThrow(new IllegalStateException("Simulated receipt failure"))
                .when(receiptRepository).save(any(Receipt.class));

        FundContributionForm form = new FundContributionForm(
                fundId, apartmentId, "Người Đóng Mẫu",
                new BigDecimal("200000.00"), PaymentMethod.CASH, null);

        assertThrows(IllegalStateException.class,
                () -> fundContributionService.record(form, cashierId, "127.0.0.1"));

        assertEquals(beforeContributions, fundContributions.count());
        assertEquals(beforeReceipts, receiptRepository.count());
    }

    /** TC-CONC-01b — US-009, NFR-03, RSK-04: Rollback cả đóng góp và biên lai khi lưu audit thất bại. */
    @Test
    @DisplayName("TC-CONC-01b: Roll Back FundContribution and Receipt When Audit Save Fails")
    void tcConc01b_rollsBackContributionAndReceiptWhenAuditSaveFails() {
        long beforeContributions = fundContributions.count();
        long beforeReceipts = receiptRepository.count();

        doThrow(new IllegalStateException("Simulated audit failure"))
                .when(auditLogRepository).save(any(AuditLog.class));

        FundContributionForm form = new FundContributionForm(
                fundId, apartmentId, "Người Đóng Mẫu",
                new BigDecimal("0.00"), PaymentMethod.BANK_TRANSFER, null);

        assertThrows(IllegalStateException.class,
                () -> fundContributionService.record(form, cashierId, "127.0.0.1"));

        assertEquals(beforeContributions, fundContributions.count());
        assertEquals(beforeReceipts, receiptRepository.count());
    }
}
