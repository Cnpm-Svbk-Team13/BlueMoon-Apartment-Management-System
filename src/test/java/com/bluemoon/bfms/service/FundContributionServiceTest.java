package com.bluemoon.bfms.service;

import com.bluemoon.bfms.BaseUnitTest;
import com.bluemoon.bfms.dto.FundContributionForm;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.AuditLog;
import com.bluemoon.bfms.model.CampaignFund;
import com.bluemoon.bfms.model.CampaignFundStatus;
import com.bluemoon.bfms.model.FundContribution;
import com.bluemoon.bfms.model.PaymentMethod;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.model.Receipt;
import com.bluemoon.bfms.model.ReceiptType;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.model.UserRole;
import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.CampaignFundRepository;
import com.bluemoon.bfms.repository.FundContributionRepository;
import com.bluemoon.bfms.repository.InvoiceItemRepository;
import com.bluemoon.bfms.repository.InvoiceRepository;
import com.bluemoon.bfms.repository.ReceiptRepository;
import com.bluemoon.bfms.repository.UserRepository;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Kiểm thử đơn vị cho {@link FundContributionService} theo bộ kịch bản #P37 (QA-S4-01).
 *
 * <p>Tuân thủ Anti-Pass-Padding: các ca săn lỗi đã ghi nhận (TC-SEC-07, TC-NEG-04b,
 * TC-EDGE-02b) giữ nguyên kết quả mong đợi theo đặc tả để lộ bug thật nếu code chưa đạt.</p>
 */
class FundContributionServiceTest extends BaseUnitTest {
    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @Mock
    private PaymentService cashierAccess;
    @Mock
    private CampaignFundService campaigns;
    @Mock
    private CampaignFundRepository funds;
    @Mock
    private ApartmentRepository apartments;
    @Mock
    private FundContributionRepository contributions;
    @Mock
    private ReceiptRepository receipts;
    @Mock
    private AuditLogRepository audits;

    @BeforeAll
    static void initValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        if (validatorFactory != null) {
            validatorFactory.close();
        }
    }

    /** TC-INV-01 — US-009 AC 2/3/5, RAW-022/024, NĐ 93/2021: Nhập 0 VNĐ thành công, không nhân m², sinh biên lai XOR. */
    @ParameterizedTest
    @DisplayName("TC-INV-01: Record 0 VND Without Area Multiplication and Create Strict XOR Receipt")
    @MethodSource("zeroAmountCases")
    void tcInv01_recordZeroVndSucceedsWithoutAreaMultiplicationAndCreatesXorReceipt(
            BigDecimal zeroAmount, PaymentMethod method) {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        CampaignFund activeFund = activeFund(1L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), cashier);
        Apartment penthouse = apartment(20L, "PH.3001", 30, new BigDecimal("220.00"), ApartmentType.PENTHOUSE);

        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);
        when(campaigns.lockFund(1L)).thenReturn(activeFund);
        when(apartments.findById(20L)).thenReturn(Optional.of(penthouse));
        when(contributions.save(any(FundContribution.class))).thenAnswer(invocation -> {
            FundContribution entity = invocation.getArgument(0);
            ReflectionTestUtils.setField(entity, "id", 501L);
            return entity;
        });
        when(receipts.save(any(Receipt.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(audits.save(any(AuditLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FundContributionForm form = new FundContributionForm(
                1L, 20L, "Nguyễn Văn A", zeroAmount, method, "Không tham gia");

        String receiptCode = service().record(form, 10L, "127.0.0.1");

        assertEquals("REC-FUND-501", receiptCode);

        ArgumentCaptor<FundContribution> contributionCaptor = ArgumentCaptor.forClass(FundContribution.class);
        verify(contributions).save(contributionCaptor.capture());
        FundContribution savedContribution = contributionCaptor.getValue();
        assertEquals(0, BigDecimal.ZERO.compareTo(savedContribution.getAmount()));
        assertEquals(penthouse, savedContribution.getApartment());
        assertEquals(activeFund, savedContribution.getFund());
        assertEquals(method, savedContribution.getPaymentMethod());

        ArgumentCaptor<Receipt> receiptCaptor = ArgumentCaptor.forClass(Receipt.class);
        verify(receipts).save(receiptCaptor.capture());
        Receipt savedReceipt = receiptCaptor.getValue();
        assertEquals("REC-FUND-501", savedReceipt.getReceiptCode());
        assertEquals(ReceiptType.VOLUNTARY_FUND, savedReceipt.getReceiptType());
        assertNull(savedReceipt.getInvoice());
        assertEquals(savedContribution, savedReceipt.getFundContribution());
        assertEquals(501L, savedReceipt.getFundContributionId());
        assertEquals(0, BigDecimal.ZERO.compareTo(savedReceipt.getTotalAmount()));
        assertEquals(method, savedReceipt.getPaymentMethod());
        assertEquals(cashier, savedReceipt.getIssuedBy());

        ArgumentCaptor<AuditLog> auditCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(audits).save(auditCaptor.capture());
        AuditLog savedAudit = auditCaptor.getValue();
        assertEquals("RECORD_FUND_CONTRIBUTION", savedAudit.getAction());
        assertEquals("FundContribution", savedAudit.getEntityName());
        assertEquals(501L, savedAudit.getEntityId());
        assertEquals("REC-FUND-501", savedAudit.getDetails());
        assertEquals("127.0.0.1", savedAudit.getIpAddress());
    }

    /** TC-INV-02 — US-009 AC 2, RAW-022: Số tiền đóng góp độc lập với diện tích căn hộ (m²). */
    @ParameterizedTest
    @DisplayName("TC-INV-02: Keep Recorded Amount Independent of Apartment Area (m2)")
    @MethodSource("areaIndependenceCases")
    void tcInv02_recordPositiveAmountIsIndependentOfApartmentArea(
            BigDecimal areaSqm, BigDecimal amount) {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        CampaignFund activeFund = activeFund(1L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), cashier);
        Apartment apt = apartment(21L, "P.801", 8, areaSqm, ApartmentType.RESIDENTIAL);

        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);
        when(campaigns.lockFund(1L)).thenReturn(activeFund);
        when(apartments.findById(21L)).thenReturn(Optional.of(apt));
        when(contributions.save(any(FundContribution.class))).thenAnswer(invocation -> {
            FundContribution entity = invocation.getArgument(0);
            ReflectionTestUtils.setField(entity, "id", 601L);
            return entity;
        });
        when(receipts.save(any(Receipt.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(audits.save(any(AuditLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FundContributionForm form = new FundContributionForm(
                1L, 21L, "Trần Văn B", amount, PaymentMethod.CASH, null);

        service().record(form, 10L, "127.0.0.1");

        ArgumentCaptor<FundContribution> contributionCaptor = ArgumentCaptor.forClass(FundContribution.class);
        verify(contributions).save(contributionCaptor.capture());
        assertEquals(0, amount.compareTo(contributionCaptor.getValue().getAmount()));

        ArgumentCaptor<Receipt> receiptCaptor = ArgumentCaptor.forClass(Receipt.class);
        verify(receipts).save(receiptCaptor.capture());
        assertEquals(0, amount.compareTo(receiptCaptor.getValue().getTotalAmount()));
    }

    /** TC-SEC-05a — US-SEC-01, US-009, NFR-02: Chặn actor null, không tồn tại, bị khóa hoặc là cư dân. */
    @ParameterizedTest
    @DisplayName("TC-SEC-05a: Reject Unauthorized, Missing, Inactive, and Resident Actors")
    @MethodSource("unauthorizedActors")
    void tcSec05_requireCashierRejectsUnauthorizedActors(Long actorId, User foundUser) {
        UserRepository userRepo = mock(UserRepository.class);
        if (actorId != null) {
            when(userRepo.findById(actorId)).thenReturn(Optional.ofNullable(foundUser));
        }
        FundContributionService realAuthService = new FundContributionService(
                new PaymentService(mock(InvoiceRepository.class), mock(InvoiceItemRepository.class),
                        receipts, audits, userRepo),
                campaigns, funds, apartments, contributions, receipts, audits, validator);

        FundContributionForm validForm = validForm(1L, 20L, BigDecimal.ZERO);

        assertThrows(AccessDeniedException.class, () -> realAuthService.options("P.6", actorId));
        assertThrows(AccessDeniedException.class,
                () -> realAuthService.record(validForm, actorId, "127.0.0.1"));

        verifyNoInteractions(campaigns, funds, apartments, contributions, receipts, audits);
    }

    /** TC-SEC-05b — US-SEC-01, US-009, NFR-02: Cho phép Admin, Kế toán và Thủ quỹ đang hoạt động. */
    @ParameterizedTest
    @DisplayName("TC-SEC-05b: Allow Active Admin, Accountant, and Cashier Actors")
    @EnumSource(value = UserRole.class, names = {"ROLE_ADMIN", "ROLE_ACCOUNTANT", "ROLE_CASHIER"})
    void tcSec05_requireCashierAllowsActiveStaffRoles(UserRole role) {
        UserRepository userRepo = mock(UserRepository.class);
        User staff = activeUser(15L, role.name().toLowerCase(), role);
        when(userRepo.findById(15L)).thenReturn(Optional.of(staff));

        CampaignFund activeFund = activeFund(1L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), staff);
        Apartment apt = apartment(20L, "P.601", 6, new BigDecimal("75.50"), ApartmentType.RESIDENTIAL);
        when(campaigns.lockFund(1L)).thenReturn(activeFund);
        when(apartments.findById(20L)).thenReturn(Optional.of(apt));
        when(contributions.save(any(FundContribution.class))).thenAnswer(invocation -> {
            FundContribution entity = invocation.getArgument(0);
            ReflectionTestUtils.setField(entity, "id", 701L);
            return entity;
        });
        when(receipts.save(any(Receipt.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(audits.save(any(AuditLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FundContributionService realAuthService = new FundContributionService(
                new PaymentService(mock(InvoiceRepository.class), mock(InvoiceItemRepository.class),
                        receipts, audits, userRepo),
                campaigns, funds, apartments, contributions, receipts, audits, validator);

        String code = realAuthService.record(validForm(1L, 20L, BigDecimal.ZERO), 15L, "127.0.0.1");
        assertEquals("REC-FUND-701", code);
    }

    /**
     * TC-SEC-07 [NGHI VẤN BUG R-05] — {@code audit_logs.ip_address VARCHAR(50)}.
     * Đồng nhất {@link PaymentService} và {@link AuthService}: từ chối IP > 50 ký tự bằng
     * {@link IllegalArgumentException} trước khi khóa quỹ hoặc ghi DB.
     */
    @Test
    @DisplayName("TC-SEC-07 [BUG R-05]: Reject IP Address Longer Than 50 Characters Before Saving")
    void tcSec07_recordRejectsIpLongerThan50CharsBeforeSaving() {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);

        String tooLongIp = "1".repeat(51);
        assertThrows(IllegalArgumentException.class,
                () -> service().record(validForm(1L, 20L, BigDecimal.ZERO), 10L, tooLongIp));

        verifyNoInteractions(campaigns, apartments, contributions, receipts, audits);
    }

    /** TC-NEG-01 — US-009 AC 2: Từ chối form null trước khi chạm repository. */
    @Test
    @DisplayName("TC-NEG-01: Reject Null FundContributionForm Before Accessing Repositories")
    void tcNeg01_recordRejectsNullForm() {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);

        assertThrows(IllegalArgumentException.class,
                () -> service().record(null, 10L, "127.0.0.1"));

        verifyNoInteractions(campaigns, apartments, contributions, receipts, audits);
    }

    /** TC-NEG-02 — US-009 AC 2, schema.sql DECIMAL(12,2) >= 0: Chặn số tiền sai miền khi bypass UI. */
    @ParameterizedTest
    @DisplayName("TC-NEG-02: Reject Null, Negative, Fractional-Scale > 2, and Overflow Amounts")
    @MethodSource("invalidAmounts")
    void tcNeg02_recordRejectsInvalidAmounts(BigDecimal invalidAmount) {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);

        FundContributionForm form = new FundContributionForm(
                1L, 20L, "Nguyễn Văn A", invalidAmount, PaymentMethod.CASH, null);

        assertThrows(IllegalArgumentException.class,
                () -> service().record(form, 10L, "127.0.0.1"));

        verifyNoInteractions(campaigns, apartments, contributions, receipts, audits);
    }

    /** TC-NEG-03a — US-009: Chặn fundId/apartmentId null hoặc <= 0. */
    @ParameterizedTest
    @DisplayName("TC-NEG-03a: Reject Null or Non-Positive Fund ID and Apartment ID")
    @MethodSource("invalidEntityIds")
    void tcNeg03_recordRejectsNonPositiveOrNullFundAndApartmentIds(Long fundId, Long apartmentId) {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);

        FundContributionForm form = new FundContributionForm(
                fundId, apartmentId, "Nguyễn Văn A", BigDecimal.ZERO, PaymentMethod.CASH, null);

        assertThrows(IllegalArgumentException.class,
                () -> service().record(form, 10L, "127.0.0.1"));

        verifyNoInteractions(campaigns, apartments, contributions, receipts, audits);
    }

    /** TC-NEG-03b — US-009: Ném NoSuchElementException khi quỹ hoặc căn hộ không tồn tại. */
    @Test
    @DisplayName("TC-NEG-03b: Throw NoSuchElementException When Fund or Apartment Not Found")
    void tcNeg03_recordThrowsNotFoundWhenFundOrApartmentDoesNotExist() {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);
        when(campaigns.lockFund(999999L)).thenThrow(new NoSuchElementException("Không tìm thấy đợt vận động."));

        assertThrows(NoSuchElementException.class,
                () -> service().record(validForm(999999L, 20L, BigDecimal.ZERO), 10L, "127.0.0.1"));

        CampaignFund activeFund = activeFund(1L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), cashier);
        when(campaigns.lockFund(1L)).thenReturn(activeFund);
        when(apartments.findById(999999L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> service().record(validForm(1L, 999999L, BigDecimal.ZERO), 10L, "127.0.0.1"));

        verifyNoInteractions(contributions, receipts, audits);
    }

    /** TC-NEG-04a — US-009: Chặn tên người nộp null, rỗng hoặc chỉ chứa khoảng trắng ASCII. */
    @ParameterizedTest
    @DisplayName("TC-NEG-04a: Reject Null, Empty, and ASCII-Whitespace Contributor Name")
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void tcNeg04a_recordRejectsBlankContributorName(String blankName) {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);

        FundContributionForm form = new FundContributionForm(
                1L, 20L, blankName, BigDecimal.ZERO, PaymentMethod.CASH, null);

        assertThrows(IllegalArgumentException.class,
                () -> service().record(form, 10L, "127.0.0.1"));

        verifyNoInteractions(campaigns, apartments, contributions, receipts, audits);
    }

    /** TC-NEG-04a — US-009: Chặn tên người nộp dài quá 100 ký tự. */
    @Test
    @DisplayName("TC-NEG-04a: Reject Contributor Name Longer Than 100 Characters")
    void tcNeg04a_recordRejectsContributorNameLongerThan100Chars() {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);

        FundContributionForm form = new FundContributionForm(
                1L, 20L, "A".repeat(101), BigDecimal.ZERO, PaymentMethod.CASH, null);

        assertThrows(IllegalArgumentException.class,
                () -> service().record(form, 10L, "127.0.0.1"));

        verifyNoInteractions(campaigns, apartments, contributions, receipts, audits);
    }

    /**
     * TC-NEG-04b [NGHI VẤN BUG R-05] — US-009.
     * Ký tự khoảng trắng Unicode (NBSP {@code \u00A0}) không mang nội dung tên người nộp thật;
     * theo spec phải bị từ chối với {@link IllegalArgumentException}.
     */
    @Test
    @DisplayName("TC-NEG-04b [BUG R-05]: Reject Unicode Non-Breaking Space in Contributor Name")
    void tcNeg04b_recordRejectsUnicodeNonBreakingSpaceContributorName() {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);

        FundContributionForm form = new FundContributionForm(
                1L, 20L, "\u00A0", BigDecimal.ZERO, PaymentMethod.CASH, null);

        assertThrows(IllegalArgumentException.class,
                () -> service().record(form, 10L, "127.0.0.1"));

        verifyNoInteractions(campaigns, apartments, contributions, receipts, audits);
    }

    /** TC-NEG-05 — US-009 AC 3: Chặn hình thức thanh toán null khi bypass UI. */
    @Test
    @DisplayName("TC-NEG-05: Reject Null PaymentMethod")
    void tcNeg05_recordRejectsNullPaymentMethod() {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);

        FundContributionForm form = new FundContributionForm(
                1L, 20L, "Nguyễn Văn A", BigDecimal.ZERO, null, null);

        assertThrows(IllegalArgumentException.class,
                () -> service().record(form, 10L, "127.0.0.1"));

        verifyNoInteractions(campaigns, apartments, contributions, receipts, audits);
    }

    /** TC-STATE-01 — US-008 AC 3/4, contract #P31: Chặn thu 0 VNĐ và tiền dương vào quỹ CLOSED. */
    @ParameterizedTest
    @DisplayName("TC-STATE-01: Reject 0 VND and Positive Contributions to CLOSED Campaign")
    @ValueSource(strings = {"0.00", "200000.00"})
    void tcState01_recordRejectsClosedCampaignForZeroAndPositiveAmounts(String amountText) {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        CampaignFund closedFund = activeFund(2L, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 1), cashier);
        closedFund.setStatus(CampaignFundStatus.CLOSED);

        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);
        when(campaigns.lockFund(2L)).thenReturn(closedFund);

        FundContributionForm form = validForm(2L, 20L, new BigDecimal(amountText));

        assertThrows(IllegalStateException.class,
                () -> service().record(form, 10L, "127.0.0.1"));

        verifyNoInteractions(apartments, contributions, receipts, audits);
    }

    /** TC-STATE-02 — US-008 AC 3/4, contract #P31: Quỹ quá hạn nhưng còn ACTIVE vẫn tiếp nhận đóng góp. */
    @Test
    @DisplayName("TC-STATE-02: Allow Recording Against Overdue Campaign While Still ACTIVE")
    void tcState02_recordAllowsOverdueButStillActiveCampaign() {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        CampaignFund overdueActiveFund = activeFund(
                3L, LocalDate.of(2020, 1, 1), LocalDate.of(2020, 1, 31), cashier);
        Apartment apt = apartment(20L, "P.601", 6, new BigDecimal("75.50"), ApartmentType.RESIDENTIAL);

        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);
        when(campaigns.lockFund(3L)).thenReturn(overdueActiveFund);
        when(apartments.findById(20L)).thenReturn(Optional.of(apt));
        when(contributions.save(any(FundContribution.class))).thenAnswer(invocation -> {
            FundContribution entity = invocation.getArgument(0);
            ReflectionTestUtils.setField(entity, "id", 801L);
            return entity;
        });
        when(receipts.save(any(Receipt.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(audits.save(any(AuditLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String receiptCode = service().record(validForm(3L, 20L, new BigDecimal("100000.00")), 10L, "127.0.0.1");

        assertEquals("REC-FUND-801", receiptCode);
        verify(receipts).save(any(Receipt.class));
        verify(audits).save(any(AuditLog.class));
    }

    /** TC-CONC-02 — US-008, US-009: Khóa dòng quỹ (SELECT FOR UPDATE) trước khi ghi đóng góp/biên lai/audit. */
    @Test
    @DisplayName("TC-CONC-02: Lock Campaign (PESSIMISTIC_WRITE) Before Saving Contribution, Receipt, and Audit")
    void tcConc02_recordLocksCampaignBeforeSavingContributionReceiptAndAudit() {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        CampaignFund activeFund = activeFund(1L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), cashier);
        Apartment apt = apartment(20L, "P.601", 6, new BigDecimal("75.50"), ApartmentType.RESIDENTIAL);

        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);
        when(campaigns.lockFund(1L)).thenReturn(activeFund);
        when(apartments.findById(20L)).thenReturn(Optional.of(apt));
        when(contributions.save(any(FundContribution.class))).thenAnswer(invocation -> {
            FundContribution entity = invocation.getArgument(0);
            ReflectionTestUtils.setField(entity, "id", 901L);
            return entity;
        });
        when(receipts.save(any(Receipt.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(audits.save(any(AuditLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service().record(validForm(1L, 20L, new BigDecimal("50000.00")), 10L, "127.0.0.1");

        InOrder order = inOrder(campaigns, apartments, contributions, receipts, audits);
        order.verify(campaigns).lockFund(1L);
        order.verify(apartments).findById(20L);
        order.verify(contributions).save(any(FundContribution.class));
        order.verify(receipts).save(any(Receipt.class));
        order.verify(audits).save(any(AuditLog.class));
    }

    /** TC-CONC-03 — US-009, US-010: Một căn hộ có thể đóng góp nhiều lần với mã phiếu khác nhau. */
    @Test
    @DisplayName("TC-CONC-03: Allow Multiple Contributions by Same Apartment With Distinct Receipts")
    void tcConc03_recordAllowsMultipleContributionsForSameApartmentWithDistinctReceipts() {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        CampaignFund activeFund = activeFund(1L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), cashier);
        Apartment apt = apartment(20L, "P.601", 6, new BigDecimal("75.50"), ApartmentType.RESIDENTIAL);
        AtomicLong seq = new AtomicLong(101L);

        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);
        when(campaigns.lockFund(1L)).thenReturn(activeFund);
        when(apartments.findById(20L)).thenReturn(Optional.of(apt));
        when(contributions.save(any(FundContribution.class))).thenAnswer(invocation -> {
            FundContribution entity = invocation.getArgument(0);
            ReflectionTestUtils.setField(entity, "id", seq.getAndIncrement());
            return entity;
        });
        when(receipts.save(any(Receipt.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(audits.save(any(AuditLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String first = service().record(
                new FundContributionForm(1L, 20L, "Trần Lan", new BigDecimal("0.00"), PaymentMethod.CASH, null),
                10L, "127.0.0.1");
        String second = service().record(
                new FundContributionForm(1L, 20L, "Trần Lan", new BigDecimal("200000.00"), PaymentMethod.BANK_TRANSFER, null),
                10L, "127.0.0.1");

        assertEquals("REC-FUND-101", first);
        assertEquals("REC-FUND-102", second);
        verify(receipts, times(2)).save(any(Receipt.class));
    }

    /** TC-EDGE-01 — NFR-03, schema.sql DECIMAL(12,2): Chấp nhận biên 0, 0.00, 0.01, 9999999999.99. */
    @ParameterizedTest
    @DisplayName("TC-EDGE-01: Accept DECIMAL(12,2) Amount Boundaries (0, 0.00, 0.01, 9999999999.99)")
    @ValueSource(strings = {"0", "0.00", "0.01", "9999999999.99"})
    void tcEdge01_recordAcceptsDecimal12_2Boundaries(String amountText) {
        BigDecimal expectedAmount = new BigDecimal(amountText);
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        CampaignFund activeFund = activeFund(1L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), cashier);
        Apartment apt = apartment(20L, "P.601", 6, new BigDecimal("75.50"), ApartmentType.RESIDENTIAL);

        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);
        when(campaigns.lockFund(1L)).thenReturn(activeFund);
        when(apartments.findById(20L)).thenReturn(Optional.of(apt));
        when(contributions.save(any(FundContribution.class))).thenAnswer(invocation -> {
            FundContribution entity = invocation.getArgument(0);
            ReflectionTestUtils.setField(entity, "id", 1001L);
            return entity;
        });
        when(receipts.save(any(Receipt.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(audits.save(any(AuditLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service().record(validForm(1L, 20L, expectedAmount), 10L, "127.0.0.1");

        ArgumentCaptor<FundContribution> contributionCaptor = ArgumentCaptor.forClass(FundContribution.class);
        verify(contributions).save(contributionCaptor.capture());
        assertEquals(0, expectedAmount.compareTo(contributionCaptor.getValue().getAmount()));

        ArgumentCaptor<Receipt> receiptCaptor = ArgumentCaptor.forClass(Receipt.class);
        verify(receipts).save(receiptCaptor.capture());
        assertEquals(0, expectedAmount.compareTo(receiptCaptor.getValue().getTotalAmount()));
    }

    /** TC-EDGE-02a — US-009: Cắt khoảng trắng tên người nộp và chuyển notes rỗng thành null. */
    @ParameterizedTest
    @DisplayName("TC-EDGE-02a: Trim Contributor Name and Normalize Blank Notes to Null")
    @MethodSource("boundaryNames")
    void tcEdge02a_recordTrimsContributorNameAndNormalizesBlankNotesToNull(
            String rawName, String expectedName) {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        CampaignFund activeFund = activeFund(1L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), cashier);
        Apartment apt = apartment(20L, "P.601", 6, new BigDecimal("75.50"), ApartmentType.RESIDENTIAL);

        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);
        when(campaigns.lockFund(1L)).thenReturn(activeFund);
        when(apartments.findById(20L)).thenReturn(Optional.of(apt));
        when(contributions.save(any(FundContribution.class))).thenAnswer(invocation -> {
            FundContribution entity = invocation.getArgument(0);
            ReflectionTestUtils.setField(entity, "id", 1101L);
            return entity;
        });
        when(receipts.save(any(Receipt.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(audits.save(any(AuditLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FundContributionForm form = new FundContributionForm(
                1L, 20L, rawName, BigDecimal.ZERO, PaymentMethod.CASH, "   ");

        service().record(form, 10L, "127.0.0.1");

        ArgumentCaptor<FundContribution> contributionCaptor = ArgumentCaptor.forClass(FundContribution.class);
        verify(contributions).save(contributionCaptor.capture());
        assertEquals(expectedName, contributionCaptor.getValue().getContributorName());
        assertNull(ReflectionTestUtils.getField(contributionCaptor.getValue(), "notes"));
    }

    /**
     * TC-EDGE-02b [NGHI VẤN BUG R-05] — {@code @Size(max = 100)} đang chạy trước {@code .strip()}
     * nên từ chối chuỗi 100 ký tự hợp lệ kèm khoảng trắng đầu/cuối (khác {@link PaymentService}).
     */
    @Test
    @DisplayName("TC-EDGE-02b [BUG R-05]: Accept 100-Char Contributor Name With Surrounding Spaces")
    void tcEdge02b_recordAccepts100CharContributorNameWithSurroundingSpaces() {
        String exact100 = "A".repeat(100);
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        CampaignFund activeFund = activeFund(1L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), cashier);
        Apartment apt = apartment(20L, "P.601", 6, new BigDecimal("75.50"), ApartmentType.RESIDENTIAL);

        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);
        when(campaigns.lockFund(1L)).thenReturn(activeFund);
        when(apartments.findById(20L)).thenReturn(Optional.of(apt));
        when(contributions.save(any(FundContribution.class))).thenAnswer(invocation -> {
            FundContribution entity = invocation.getArgument(0);
            ReflectionTestUtils.setField(entity, "id", 1102L);
            return entity;
        });
        when(receipts.save(any(Receipt.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(audits.save(any(AuditLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FundContributionForm form = new FundContributionForm(
                1L, 20L, "  " + exact100 + "  ", BigDecimal.ZERO, PaymentMethod.CASH, null);

        service().record(form, 10L, "127.0.0.1");

        ArgumentCaptor<FundContribution> contributionCaptor = ArgumentCaptor.forClass(FundContribution.class);
        verify(contributions).save(contributionCaptor.capture());
        assertEquals(exact100, contributionCaptor.getValue().getContributorName());
    }

    /** TC-EDGE-06a — US-009 AC 1: Bỏ qua truy vấn căn hộ khi từ khóa rỗng hoặc chỉ có khoảng trắng. */
    @ParameterizedTest
    @DisplayName("TC-EDGE-06a: Skip Apartment Search When Cashier Query Is Blank")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void tcEdge06_optionsReturnsEmptyApartmentsForBlankQuery(String query) {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        CampaignFund activeFund = activeFund(1L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), cashier);
        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);
        when(funds.findAllByStatusOrderByStartDateDescIdDesc(CampaignFundStatus.ACTIVE))
                .thenReturn(List.of(activeFund));

        FundContributionService.CashierOptions result = service().options(query, 10L);

        assertEquals(List.of(activeFund), result.activeFunds());
        assertTrue(result.apartments().isEmpty());
        verifyNoInteractions(apartments);
    }

    /** TC-EDGE-06b — US-008 AC 4, US-009 AC 1: Trim từ khóa phòng và chỉ trả các đợt vận động ACTIVE. */
    @Test
    @DisplayName("TC-EDGE-06b: Trim Cashier Room Query and Return Only ACTIVE Campaigns")
    void tcEdge06_optionsTrimsQueryAndReturnsOnlyActiveFunds() {
        User cashier = activeUser(10L, "thuquy", UserRole.ROLE_CASHIER);
        CampaignFund activeFund = activeFund(1L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), cashier);
        Apartment apt = apartment(20L, "P.601", 6, new BigDecimal("75.50"), ApartmentType.RESIDENTIAL);
        when(cashierAccess.requireCashier(10L)).thenReturn(cashier);
        when(funds.findAllByStatusOrderByStartDateDescIdDesc(CampaignFundStatus.ACTIVE))
                .thenReturn(List.of(activeFund));
        when(apartments.findTop20ByRoomNumberContainingIgnoreCaseOrderByRoomNumberAsc("p.6"))
                .thenReturn(List.of(apt));

        FundContributionService.CashierOptions result = service().options("  p.6  ", 10L);

        assertEquals(List.of(activeFund), result.activeFunds());
        assertEquals(1, result.apartments().size());
        assertEquals(20L, result.apartments().getFirst().id());
        assertEquals("P.601", result.apartments().getFirst().roomNumber());
    }

    private FundContributionService service() {
        return new FundContributionService(
                cashierAccess, campaigns, funds, apartments, contributions, receipts, audits, validator);
    }

    private static FundContributionForm validForm(Long fundId, Long apartmentId, BigDecimal amount) {
        return new FundContributionForm(fundId, apartmentId, "Nguyễn Văn A", amount, PaymentMethod.CASH, null);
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

    private static CampaignFund activeFund(Long id, LocalDate start, LocalDate end, User creator) {
        CampaignFund fund = new CampaignFund(
                "FUND-TEST-" + id, "Quỹ vì người nghèo", start, end,
                "Ủng hộ hộ nghèo", "MTTQ Phường", new BigDecimal("10000000.00"), creator);
        ReflectionTestUtils.setField(fund, "id", id);
        return fund;
    }

    private static Apartment apartment(Long id, String room, int floor, BigDecimal areaSqm, ApartmentType type) {
        Apartment apartment = new Apartment(room, floor, areaSqm, type);
        ReflectionTestUtils.setField(apartment, "id", id);
        return apartment;
    }

    private static Stream<Arguments> zeroAmountCases() {
        return Stream.of(
                Arguments.of(BigDecimal.ZERO, PaymentMethod.CASH),
                Arguments.of(new BigDecimal("0.00"), PaymentMethod.CASH),
                Arguments.of(BigDecimal.ZERO, PaymentMethod.BANK_TRANSFER),
                Arguments.of(new BigDecimal("0.00"), PaymentMethod.BANK_TRANSFER));
    }

    private static Stream<Arguments> areaIndependenceCases() {
        return Stream.of(
                Arguments.of(new BigDecimal("45.00"), new BigDecimal("1.00")),
                Arguments.of(new BigDecimal("45.00"), new BigDecimal("50000.00")),
                Arguments.of(new BigDecimal("220.00"), new BigDecimal("1.00")),
                Arguments.of(new BigDecimal("220.00"), new BigDecimal("200000.00")));
    }

    private static Stream<Arguments> unauthorizedActors() {
        return Stream.of(
                Arguments.of(null, null),
                Arguments.of(999L, null),
                Arguments.of(12L, inactiveUser(12L, "locked_cashier", UserRole.ROLE_CASHIER)),
                Arguments.of(13L, inactiveUser(13L, "locked_admin", UserRole.ROLE_ADMIN)),
                Arguments.of(14L, activeUser(14L, "resident_1", UserRole.ROLE_RESIDENT)));
    }

    private static Stream<BigDecimal> invalidAmounts() {
        return Stream.of(
                null,
                new BigDecimal("-0.01"),
                new BigDecimal("-500000.00"),
                new BigDecimal("0.001"),
                new BigDecimal("10000000000.00"));
    }

    private static Stream<Arguments> invalidEntityIds() {
        return Stream.of(
                Arguments.of(null, 20L),
                Arguments.of(0L, 20L),
                Arguments.of(-1L, 20L),
                Arguments.of(1L, null),
                Arguments.of(1L, 0L),
                Arguments.of(1L, -1L));
    }

    private static Stream<Arguments> boundaryNames() {
        return Stream.of(
                Arguments.of("A", "A"),
                Arguments.of("A".repeat(100), "A".repeat(100)),
                Arguments.of("  Nguyễn Văn A  ", "Nguyễn Văn A"));
    }
}
