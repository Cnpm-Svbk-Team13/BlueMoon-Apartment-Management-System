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
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Kiểm thử tối thiểu các biên giá bắt buộc của #P20 / US-005. */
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

        assertThrows(IllegalArgumentException.class, () ->
                service.createFeeType(form(category, price), 31L, null));

        verify(feeTypeRepository, never()).saveAndFlush(any());
        verifyNoInteractions(auditLogRepository, userRepository);
    }

    private FeeTypeService service() {
        return new FeeTypeService(feeTypeRepository, auditLogRepository, userRepository);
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
                Arguments.of(FeeCategory.MANAGEMENT_MANDATORY, "7000.00"));
    }

    private static Stream<Arguments> invalidPrices() {
        return Stream.of(
                Arguments.of(FeeCategory.SERVICE_MANDATORY, "2499.99"),
                Arguments.of(FeeCategory.SERVICE_MANDATORY, "16500.01"),
                Arguments.of(FeeCategory.MANAGEMENT_MANDATORY, "6999.99"));
    }
}
