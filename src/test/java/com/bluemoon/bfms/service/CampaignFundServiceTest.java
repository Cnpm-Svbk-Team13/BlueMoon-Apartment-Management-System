package com.bluemoon.bfms.service;

import com.bluemoon.bfms.BaseUnitTest;
import com.bluemoon.bfms.dto.CampaignFundForm;
import com.bluemoon.bfms.model.AuditLog;
import com.bluemoon.bfms.model.CampaignFund;
import com.bluemoon.bfms.model.CampaignFundStatus;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.model.UserRole;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.CampaignFundRepository;
import com.bluemoon.bfms.repository.UserRepository;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Kiểm thử đơn vị bổ trợ cho {@link CampaignFundService} theo bộ kịch bản #P37
 * (TC-SEC-06, TC-NEG-07, TC-STATE-02, TC-STATE-03; US-008).
 */
class CampaignFundServiceTest extends BaseUnitTest {
    private static final ZoneId VIETNAM_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @Mock
    private CampaignFundRepository funds;
    @Mock
    private ApartmentAccessService access;
    @Mock
    private UserRepository users;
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

    /** TC-SEC-06 — US-008, US-SEC-01, NFR-02: Chặn tài khoản không đủ quyền trên mọi thao tác quản lý quỹ. */
    @Test
    @DisplayName("TC-SEC-06: Reject Unauthorized Actors Across All Campaign Operations")
    void tcSec06_unauthorizedActorsRejectedAcrossAllCampaignOperations() {
        when(access.requireEditorId(99L)).thenThrow(new AccessDeniedException("Không có quyền quản lý quỹ."));
        CampaignFundForm validForm = new CampaignFundForm(
                "Quỹ Vì Người Nghèo",
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31),
                "Mục đích mẫu",
                "MTTQ Phường",
                new BigDecimal("1000000.00"));

        assertThrows(AccessDeniedException.class, () -> service().list(99L));
        assertThrows(AccessDeniedException.class, () -> service().find(1L, 99L));
        assertThrows(AccessDeniedException.class, () -> service().create(validForm, 99L, "127.0.0.1"));
        assertThrows(AccessDeniedException.class, () -> service().update(1L, validForm, 99L, "127.0.0.1"));
        assertThrows(AccessDeniedException.class,
                () -> service().changeStatus(1L, CampaignFundStatus.CLOSED, 99L, "127.0.0.1"));

        verifyNoInteractions(funds, users, audits);
    }

    /** TC-NEG-07a — US-008 AC 2: Chặn CampaignFundForm không hợp lệ khi tạo và cập nhật. */
    @ParameterizedTest
    @DisplayName("TC-NEG-07a: Reject Invalid CampaignFundForm on Create and Update")
    @MethodSource("invalidCampaignForms")
    void tcNeg07_rejectsInvalidCampaignFormsOnCreateAndUpdate(CampaignFundForm invalidForm) {
        User admin = admin(1L);
        when(access.requireEditorId(1L)).thenReturn(1L);
        when(users.getReferenceById(1L)).thenReturn(admin);

        assertThrows(IllegalArgumentException.class,
                () -> service().create(invalidForm, 1L, "127.0.0.1"));
        assertThrows(IllegalArgumentException.class,
                () -> service().update(10L, invalidForm, 1L, "127.0.0.1"));

        verifyNoInteractions(funds, audits);
    }

    /** TC-NEG-07b — US-008 AC 3: Chặn trạng thái null khi đóng/mở quỹ. */
    @Test
    @DisplayName("TC-NEG-07b: Reject Null CampaignFundStatus on ChangeStatus")
    void tcNeg07_rejectsNullStatusOnChangeStatus() {
        User admin = admin(1L);
        when(access.requireEditorId(1L)).thenReturn(1L);
        when(users.getReferenceById(1L)).thenReturn(admin);

        assertThrows(IllegalArgumentException.class,
                () -> service().changeStatus(10L, null, 1L, "127.0.0.1"));

        verifyNoInteractions(funds, audits);
    }

    /** TC-STATE-02 — US-008 AC 3/4, contract #P31: Chỉ gắn cờ overdue cho quỹ ACTIVE quá ngày kết thúc. */
    @Test
    @DisplayName("TC-STATE-02: Mark Overdue Only When Campaign Is ACTIVE and Past End Date")
    void tcState02_listMarksOverdueOnlyWhenActiveAndEndDateBeforeToday() {
        User admin = admin(1L);
        LocalDate today = LocalDate.now(VIETNAM_ZONE);
        CampaignFund overdueActive = fund(1L, "FUND-1", today.minusDays(30), today.minusDays(2),
                CampaignFundStatus.ACTIVE, admin);
        CampaignFund currentActive = fund(2L, "FUND-2", today.minusDays(5), today.plusDays(5),
                CampaignFundStatus.ACTIVE, admin);
        CampaignFund closedOld = fund(3L, "FUND-3", today.minusDays(60), today.minusDays(10),
                CampaignFundStatus.CLOSED, admin);

        when(access.requireEditorId(1L)).thenReturn(1L);
        when(funds.findAllByOrderByStartDateDescIdDesc())
                .thenReturn(List.of(overdueActive, currentActive, closedOld));

        List<CampaignFundService.CampaignRow> rows = service().list(1L);

        assertEquals(3, rows.size());
        assertTrue(rows.get(0).overdue());
        assertFalse(rows.get(1).overdue());
        assertFalse(rows.get(2).overdue());
    }

    /** TC-STATE-03 — US-008 AC 3: Vòng đời ACTIVE/CLOSED và bỏ qua audit trùng khi giữ nguyên trạng thái. */
    @Test
    @DisplayName("TC-STATE-03: Enforce ACTIVE/CLOSED Lifecycle and Skip Duplicate Audit on Same Status")
    void tcState03_changeStatusLifecycleAndIdempotencyAvoidsDuplicateAudit() {
        User admin = admin(1L);
        CampaignFund campaign = fund(10L, "FUND-LIFE",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                CampaignFundStatus.ACTIVE, admin);

        when(access.requireEditorId(1L)).thenReturn(1L);
        when(users.getReferenceById(1L)).thenReturn(admin);
        when(funds.findByIdForUpdate(10L)).thenReturn(Optional.of(campaign));

        // ACTIVE -> ACTIVE: không sinh thêm audit.
        service().changeStatus(10L, CampaignFundStatus.ACTIVE, 1L, "127.0.0.1");
        verifyNoInteractions(audits);

        // ACTIVE -> CLOSED: ghi CLOSE_FUND.
        service().changeStatus(10L, CampaignFundStatus.CLOSED, 1L, "127.0.0.1");
        assertEquals(CampaignFundStatus.CLOSED, campaign.getStatus());

        // CLOSED -> CLOSED: không sinh thêm audit.
        service().changeStatus(10L, CampaignFundStatus.CLOSED, 1L, "127.0.0.1");

        // CLOSED -> ACTIVE: ghi REOPEN_FUND.
        service().changeStatus(10L, CampaignFundStatus.ACTIVE, 1L, "127.0.0.1");
        assertEquals(CampaignFundStatus.ACTIVE, campaign.getStatus());

        ArgumentCaptor<AuditLog> auditCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(audits, times(2)).save(auditCaptor.capture());
        List<AuditLog> saved = auditCaptor.getAllValues();
        assertEquals("CLOSE_FUND", saved.get(0).getAction());
        assertEquals("REOPEN_FUND", saved.get(1).getAction());
    }

    private CampaignFundService service() {
        return new CampaignFundService(funds, access, users, audits, validator);
    }

    private static User admin(Long id) {
        Person person = new Person("Quản trị mẫu", "000000000001", "0900000001", "admin@example.test");
        User user = new User("admin", "hash", person, UserRole.ROLE_ADMIN);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    private static CampaignFund fund(Long id, String code, LocalDate start, LocalDate end,
            CampaignFundStatus status, User creator) {
        CampaignFund fund = new CampaignFund(code, "Quỹ " + code, start, end, null, null, null, creator);
        fund.setStatus(status);
        ReflectionTestUtils.setField(fund, "id", id);
        return fund;
    }

    private static Stream<CampaignFundForm> invalidCampaignForms() {
        LocalDate start = LocalDate.of(2026, 12, 10);
        LocalDate end = LocalDate.of(2026, 12, 20);
        return Stream.of(
                new CampaignFundForm("", start, end, null, null, null),
                new CampaignFundForm("   ", start, end, null, null, null),
                new CampaignFundForm("A".repeat(151), start, end, null, null, null),
                new CampaignFundForm("Quỹ hợp lệ", null, end, null, null, null),
                new CampaignFundForm("Quỹ hợp lệ", start, null, null, null, null),
                new CampaignFundForm("Quỹ hợp lệ", start, LocalDate.of(2026, 12, 9), null, null, null),
                new CampaignFundForm("Quỹ hợp lệ", start, end, null, null, new BigDecimal("-0.01")),
                new CampaignFundForm("Quỹ hợp lệ", start, end, null, "B".repeat(201), null));
    }
}
