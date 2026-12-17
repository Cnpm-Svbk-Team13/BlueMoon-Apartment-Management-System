package com.bluemoon.bfms.service;

import com.bluemoon.bfms.BaseUnitTest;
import com.bluemoon.bfms.dto.FeeTypeForm;
import com.bluemoon.bfms.model.AuditLog;
import com.bluemoon.bfms.model.FeeCategory;
import com.bluemoon.bfms.model.FeeType;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.FeeTypeRepository;
import com.bluemoon.bfms.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Kiểm thử đơn vị biên giá và nghiệp vụ CRUD cho {@link FeeTypeService} (#P20,
 * #P27/QA-S3-01, US-005).
 */
class FeeTypeServiceTest extends BaseUnitTest {
    @Mock
    private FeeTypeRepository feeTypeRepository;
    @Mock
    private AuditLogRepository auditLogRepository;
    @Mock
    private UserRepository userRepository;

    @Test
    void rejectsEditOpenedBeforeFeeWasDisabled() {
        FeeTypeService service = service();
        FeeType fee = new FeeType("PHI_TEST", "Phí kiểm thử", FeeCategory.SERVICE_MANDATORY,
                new BigDecimal("5000.00"), null);
        when(feeTypeRepository.findById(9L)).thenReturn(Optional.of(fee));
        when(feeTypeRepository.findByIdForUpdate(9L)).thenReturn(Optional.of(fee));

        FeeTypeForm form = service.getFeeTypeForm(9L);
        form.setUnitPrice(new BigDecimal("5100.00"));
        fee.setActive(false);

        assertThrows(IllegalArgumentException.class, () -> service.updateFeeType(9L, form, 31L, null));
        assertEquals(false, fee.isActive());
        assertEquals(new BigDecimal("5000.00"), fee.getUnitPrice());
        verify(feeTypeRepository, never()).saveAndFlush(any(FeeType.class));
        verifyNoInteractions(auditLogRepository);
    }

    @ParameterizedTest
    @MethodSource("validPrices")
    void createsFeeAtLegalBoundariesAndWritesAudit(FeeCategory category, String price) {
        FeeTypeService service = service();
        FeeTypeForm form = form(category, price);
        when(feeTypeRepository.existsByFeeCode("PHI_TEST")).thenReturn(false);
        when(feeTypeRepository.saveAndFlush(any(FeeType.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(userRepository.getReferenceById(31L)).thenReturn(org.mockito.Mockito.mock(User.class));

        FeeType saved = service.createFeeType(form, 31L, "127.0.0.1");

        assertEquals(0, new BigDecimal(price).compareTo(saved.getUnitPrice()));
        verify(feeTypeRepository).saveAndFlush(saved);
        verify(auditLogRepository).saveAndFlush(any(AuditLog.class));
    }

    @ParameterizedTest
    @MethodSource("invalidPrices")
    void rejectsPriceOutsideLegalBoundary(FeeCategory category, String price) {
        FeeTypeService service = service();

        assertThrows(IllegalArgumentException.class, () -> service.createFeeType(form(category, price), 31L, null));

        verifyNoInteractions(feeTypeRepository, auditLogRepository, userRepository);
    }

    @ParameterizedTest
    @MethodSource("nullNonPositiveAndOverPrecisionPrices")
    void rejectsNullNonPositiveOrOverPrecisionUnitPrice(FeeCategory category, BigDecimal unitPrice) {
        FeeTypeService service = service();
        FeeTypeForm form = form(category, "7000.00");
        form.setUnitPrice(unitPrice);

        assertThrows(IllegalArgumentException.class, () -> service.createFeeType(form, 31L, null));

        verifyNoInteractions(feeTypeRepository, auditLogRepository, userRepository);
    }

    @ParameterizedTest
    @MethodSource("invalidPrices")
    void updateFeeTypeRejectsPriceOutsideLegalBoundary(FeeCategory category, String price) {
        FeeTypeService service = service();

        assertThrows(IllegalArgumentException.class, () -> service.updateFeeType(9L, form(category, price), 31L, null));

        verifyNoInteractions(feeTypeRepository, auditLogRepository, userRepository);
    }

    @ParameterizedTest
    @MethodSource("categoryChangesLeavingPriceOutOfBounds")
    void updateFeeTypeRejectsCategoryChangeLeavingExistingPriceOutOfBounds(
            FeeCategory initialCategory, String existingPrice, FeeCategory targetCategory) {
        FeeTypeService service = service();
        FeeType existing = feeWithId(9L, "PHI_TEST", "Phí kiểm thử", initialCategory, existingPrice, true, null);
        when(feeTypeRepository.findById(9L)).thenReturn(Optional.of(existing));

        FeeTypeForm form = service.getFeeTypeForm(9L);
        form.setCategory(targetCategory);

        assertThrows(IllegalArgumentException.class, () -> service.updateFeeType(9L, form, 31L, null));

        verify(feeTypeRepository, never()).findByIdForUpdate(any());
        verify(feeTypeRepository, never()).saveAndFlush(any());
        verifyNoInteractions(auditLogRepository, userRepository);
    }

    @Test
    void createFeeTypeRejectsDuplicateCodeAfterTrimAndUppercase() {
        FeeTypeService service = service();
        FeeTypeForm form = form(FeeCategory.SERVICE_MANDATORY, "5000.00");
        form.setFeeCode(" phi_dv ");
        when(feeTypeRepository.existsByFeeCode("PHI_DV")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> service.createFeeType(form, 31L, null));

        verify(feeTypeRepository).existsByFeeCode("PHI_DV");
        verify(feeTypeRepository, never()).saveAndFlush(any());
        verifyNoInteractions(auditLogRepository, userRepository);
    }

    @Test
    void createFeeTypeValidatesInputsAndNormalizesBlankDescription() {
        FeeTypeService service = service();

        assertThrows(IllegalArgumentException.class, () -> service.createFeeType(null, 31L, null));

        for (String badCode : new String[] { null, "   ", "A".repeat(31) }) {
            FeeTypeForm badForm = form(FeeCategory.SERVICE_MANDATORY, "5000.00");
            badForm.setFeeCode(badCode);
            assertThrows(IllegalArgumentException.class, () -> service.createFeeType(badForm, 31L, null));
        }

        for (String badName : new String[] { null, "   ", "B".repeat(151) }) {
            FeeTypeForm badForm = form(FeeCategory.SERVICE_MANDATORY, "5000.00");
            badForm.setFeeName(badName);
            assertThrows(IllegalArgumentException.class, () -> service.createFeeType(badForm, 31L, null));
        }

        FeeTypeForm nullCategoryForm = form(FeeCategory.SERVICE_MANDATORY, "5000.00");
        nullCategoryForm.setCategory(null);
        assertThrows(IllegalArgumentException.class, () -> service.createFeeType(nullCategoryForm, 31L, null));

        FeeTypeForm longDescForm = form(FeeCategory.SERVICE_MANDATORY, "5000.00");
        longDescForm.setDescription("C".repeat(1001));
        assertThrows(IllegalArgumentException.class, () -> service.createFeeType(longDescForm, 31L, null));

        verifyNoInteractions(feeTypeRepository, auditLogRepository, userRepository);

        FeeTypeForm validForm = form(FeeCategory.SERVICE_MANDATORY, "5000.00");
        validForm.setFeeCode(" phi_dv ");
        validForm.setFeeName("  Phí dịch vụ  ");
        validForm.setDescription("   ");
        when(feeTypeRepository.existsByFeeCode("PHI_DV")).thenReturn(false);
        when(feeTypeRepository.saveAndFlush(any(FeeType.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.getReferenceById(31L)).thenReturn(mock(User.class));

        FeeType saved = service.createFeeType(validForm, 31L, "127.0.0.1");
        assertEquals("PHI_DV", saved.getFeeCode());
        assertEquals("Phí dịch vụ", saved.getFeeName());
        assertNull(saved.getDescription());
    }

    @Test
    void createFeeTypeAcceptsExactMaxLengthBoundaries() {
        FeeTypeService service = service();
        String expectedCode = "A".repeat(30);
        String expectedName = "B".repeat(150);
        String expectedDescription = "C".repeat(1000);

        FeeTypeForm maxBoundaryForm = form(FeeCategory.SERVICE_MANDATORY, "5000.00");
        maxBoundaryForm.setFeeCode("  " + "a".repeat(30) + "  ");
        maxBoundaryForm.setFeeName("  " + expectedName + "  ");
        maxBoundaryForm.setDescription("  " + expectedDescription + "  ");

        when(feeTypeRepository.existsByFeeCode(expectedCode)).thenReturn(false);
        when(feeTypeRepository.saveAndFlush(any(FeeType.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.getReferenceById(31L)).thenReturn(mock(User.class));

        FeeType saved = service.createFeeType(maxBoundaryForm, 31L, "127.0.0.1");

        assertEquals(expectedCode, saved.getFeeCode());
        assertEquals(expectedName, saved.getFeeName());
        assertEquals(expectedDescription, saved.getDescription());
        verify(feeTypeRepository).saveAndFlush(saved);
        verify(auditLogRepository).saveAndFlush(any(AuditLog.class));
    }

    @Test
    void updateFeeTypeSucceedsWithValidRevisionAndWritesUpdateAudit() {
        FeeTypeService service = service();
        FeeType existing = feeWithId(
                9L, "PHI_TEST", "Phí cũ", FeeCategory.SERVICE_MANDATORY, "5000.00", true, "Mô tả cũ");
        when(feeTypeRepository.findById(9L)).thenReturn(Optional.of(existing));
        when(feeTypeRepository.findByIdForUpdate(9L)).thenReturn(Optional.of(existing));
        when(feeTypeRepository.saveAndFlush(any(FeeType.class))).thenAnswer(inv -> inv.getArgument(0));
        User actor = mock(User.class);
        when(userRepository.getReferenceById(31L)).thenReturn(actor);

        FeeTypeForm form = service.getFeeTypeForm(9L);
        form.setFeeName("  Phí quản lý mới  ");
        form.setCategory(FeeCategory.MANAGEMENT_MANDATORY);
        form.setUnitPrice(new BigDecimal("8500.00"));
        form.setActive(false);
        form.setDescription("  Cập nhật biểu phí  ");

        FeeType updated = service.updateFeeType(9L, form, 31L, "10.0.0.5");

        assertEquals("Phí quản lý mới", updated.getFeeName());
        assertEquals(FeeCategory.MANAGEMENT_MANDATORY, updated.getCategory());
        assertEquals(new BigDecimal("8500.00"), updated.getUnitPrice());
        assertFalse(updated.isActive());
        assertEquals("Cập nhật biểu phí", updated.getDescription());

        ArgumentCaptor<AuditLog> auditCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).saveAndFlush(auditCaptor.capture());
        AuditLog audit = auditCaptor.getValue();
        assertEquals("UPDATE", audit.getAction());
        assertEquals("FeeType", audit.getEntityName());
        assertEquals(9L, audit.getEntityId());
        assertEquals("10.0.0.5", audit.getIpAddress());
        assertTrue(audit.getDetails().contains("UPDATE fee type PHI_TEST"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "   ", "wrong-revision" })
    void updateFeeTypeRejectsMissingOrWrongRevision(String badRevision) {
        FeeTypeService service = service();
        FeeType existing = feeWithId(
                9L, "PHI_TEST", "Phí kiểm thử", FeeCategory.SERVICE_MANDATORY, "5000.00", true, null);
        when(feeTypeRepository.findByIdForUpdate(9L)).thenReturn(Optional.of(existing));

        FeeTypeForm form = form(FeeCategory.SERVICE_MANDATORY, "5500.00");
        form.setRevision(badRevision);

        assertThrows(IllegalArgumentException.class, () -> service.updateFeeType(9L, form, 31L, null));

        verify(feeTypeRepository, never()).saveAndFlush(any());
        verifyNoInteractions(auditLogRepository);
    }

    @Test
    void updateFeeTypeRejectsChangingFeeCode() {
        FeeTypeService service = service();
        FeeType existing = feeWithId(
                9L, "PHI_TEST", "Phí kiểm thử", FeeCategory.SERVICE_MANDATORY, "5000.00", true, null);
        when(feeTypeRepository.findById(9L)).thenReturn(Optional.of(existing));
        when(feeTypeRepository.findByIdForUpdate(9L)).thenReturn(Optional.of(existing));

        FeeTypeForm form = service.getFeeTypeForm(9L);
        form.setFeeCode("PHI_KHAC");

        assertThrows(IllegalArgumentException.class, () -> service.updateFeeType(9L, form, 31L, null));

        verify(feeTypeRepository, never()).saveAndFlush(any());
        verifyNoInteractions(auditLogRepository);
    }

    @ParameterizedTest
    @MethodSource("setActiveTransitions")
    void setActiveUpdatesFlagAndWritesAudit(boolean targetActive, String expectedAction) {
        FeeTypeService service = service();
        FeeType existing = feeWithId(
                9L, "PHI_TEST", "Phí kiểm thử", FeeCategory.SERVICE_MANDATORY, "5000.00", !targetActive, null);
        when(feeTypeRepository.findByIdForUpdate(9L)).thenReturn(Optional.of(existing));
        when(feeTypeRepository.saveAndFlush(any(FeeType.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.getReferenceById(31L)).thenReturn(mock(User.class));

        FeeType saved = service.setActive(9L, targetActive, 31L, "127.0.0.1");

        assertEquals(targetActive, saved.isActive());
        ArgumentCaptor<AuditLog> auditCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).saveAndFlush(auditCaptor.capture());
        AuditLog audit = auditCaptor.getValue();
        assertEquals(expectedAction, audit.getAction());
        assertEquals("FeeType", audit.getEntityName());
        assertEquals(9L, audit.getEntityId());
        assertEquals("127.0.0.1", audit.getIpAddress());
    }

    @Test
    void listFeeTypesAndGetFeeTypeFormReturnOrderedListAndSha256Revision() {
        FeeTypeService service = service();
        FeeType fee = feeWithId(
                9L, "PHI_QL", "Phí quản lý", FeeCategory.MANAGEMENT_MANDATORY, "7500.00", true, "Mô tả");
        when(feeTypeRepository.findAllByOrderByCategoryAscFeeCodeAsc()).thenReturn(List.of(fee));
        when(feeTypeRepository.findById(9L)).thenReturn(Optional.of(fee));

        List<FeeType> list = service.listFeeTypes();
        assertEquals(List.of(fee), list);

        FeeTypeForm form = service.getFeeTypeForm(9L);
        assertEquals("PHI_QL", form.getFeeCode());
        assertEquals("Phí quản lý", form.getFeeName());
        assertEquals(FeeCategory.MANAGEMENT_MANDATORY, form.getCategory());
        assertEquals(new BigDecimal("7500.00"), form.getUnitPrice());
        assertTrue(form.getActive());
        assertEquals("Mô tả", form.getDescription());
        assertNotNull(form.getRevision());
        assertTrue(form.getRevision().matches("^[0-9a-f]{64}$"));
    }

    @Test
    void rejectsInvalidOrMissingFeeIdAndInvalidActorId() {
        FeeTypeService service = service();

        assertThrows(IllegalArgumentException.class, () -> service.getFeeTypeForm(null));
        assertThrows(IllegalArgumentException.class, () -> service.getFeeTypeForm(0L));
        assertThrows(IllegalArgumentException.class, () -> service.getFeeTypeForm(-1L));

        when(feeTypeRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.getFeeTypeForm(99L));

        when(feeTypeRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.setActive(99L, false, 31L, null));

        assertThrows(IllegalArgumentException.class,
                () -> service.createFeeType(form(FeeCategory.SERVICE_MANDATORY, "5000.00"), null, null));
        assertThrows(IllegalArgumentException.class,
                () -> service.createFeeType(form(FeeCategory.SERVICE_MANDATORY, "5000.00"), 0L, null));
        assertThrows(IllegalArgumentException.class,
                () -> service.createFeeType(form(FeeCategory.SERVICE_MANDATORY, "5000.00"), -1L, null));
        verify(feeTypeRepository, never()).existsByFeeCode(any());
        verify(feeTypeRepository, never()).saveAndFlush(any());
        verifyNoInteractions(auditLogRepository, userRepository);
    }

    @ParameterizedTest
    @MethodSource("invalidActorIds")
    void setActiveRejectsInvalidActorIdBeforeUpdatingRepository(Long invalidActorId) {
        FeeTypeService service = service();

        assertThrows(IllegalArgumentException.class, () -> service.setActive(9L, false, invalidActorId, null));

        verify(feeTypeRepository, never()).findByIdForUpdate(any());
        verify(feeTypeRepository, never()).saveAndFlush(any());
        verifyNoInteractions(auditLogRepository, userRepository);
    }

    @ParameterizedTest
    @MethodSource("invalidActorIds")
    void updateFeeTypeRejectsInvalidActorIdBeforeAccessingRepository(Long invalidActorId) {
        FeeTypeService service = service();
        FeeTypeForm updateForm = form(FeeCategory.SERVICE_MANDATORY, "5000.00");

        assertThrows(IllegalArgumentException.class, () -> service.updateFeeType(9L, updateForm, invalidActorId, null));

        verifyNoInteractions(feeTypeRepository, auditLogRepository, userRepository);
    }

    private FeeTypeService service() {
        return new FeeTypeService(feeTypeRepository, auditLogRepository, userRepository);
    }

    private FeeType feeWithId(
            Long id,
            String code,
            String name,
            FeeCategory category,
            String price,
            boolean active,
            String description) {
        FeeType fee = new FeeType(code, name, category, new BigDecimal(price), description);
        fee.setActive(active);
        ReflectionTestUtils.setField(fee, "id", id);
        return fee;
    }

    private FeeTypeForm form(FeeCategory category, String price) {
        FeeTypeForm form = new FeeTypeForm();
        form.setFeeCode(" phi_test ");
        form.setFeeName("Phí kiểm thử");
        form.setCategory(category);
        form.setUnitPrice(new BigDecimal(price));
        form.setActive(true);
        return form;
    }

    private static Stream<Arguments> validPrices() {
        return Stream.of(
                Arguments.of(FeeCategory.SERVICE_MANDATORY, "2500.00"),
                Arguments.of(FeeCategory.SERVICE_MANDATORY, "16500.00"),
                Arguments.of(FeeCategory.MANAGEMENT_MANDATORY, "7000.00"),
                Arguments.of(FeeCategory.MANAGEMENT_MANDATORY, "9999999999.99"));
    }

    private static Stream<Arguments> invalidPrices() {
        return Stream.of(
                Arguments.of(FeeCategory.SERVICE_MANDATORY, "2499.99"),
                Arguments.of(FeeCategory.SERVICE_MANDATORY, "16500.01"),
                Arguments.of(FeeCategory.MANAGEMENT_MANDATORY, "6999.99"),
                Arguments.of(FeeCategory.MANAGEMENT_MANDATORY, "10000000000.00"));
    }

    private static Stream<Arguments> nullNonPositiveAndOverPrecisionPrices() {
        return Stream.of(
                Arguments.of(FeeCategory.SERVICE_MANDATORY, null),
                Arguments.of(FeeCategory.MANAGEMENT_MANDATORY, null),
                Arguments.of(FeeCategory.SERVICE_MANDATORY, new BigDecimal("0.00")),
                Arguments.of(FeeCategory.MANAGEMENT_MANDATORY, new BigDecimal("-1000.00")),
                Arguments.of(FeeCategory.SERVICE_MANDATORY, new BigDecimal("5000.005")),
                Arguments.of(FeeCategory.MANAGEMENT_MANDATORY, new BigDecimal("7000.005")));
    }

    private static Stream<Arguments> categoryChangesLeavingPriceOutOfBounds() {
        return Stream.of(
                Arguments.of(FeeCategory.SERVICE_MANDATORY, "5000.00", FeeCategory.MANAGEMENT_MANDATORY),
                Arguments.of(FeeCategory.MANAGEMENT_MANDATORY, "20000.00", FeeCategory.SERVICE_MANDATORY));
    }

    private static Stream<Arguments> setActiveTransitions() {
        return Stream.of(
                Arguments.of(false, "DEACTIVATE"),
                Arguments.of(true, "ACTIVATE"));
    }

    private static Stream<Long> invalidActorIds() {
        return Stream.of(null, 0L, -1L);
    }
}
