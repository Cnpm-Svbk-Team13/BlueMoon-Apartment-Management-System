package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.ApartmentForm;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentStatus;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.AuditLog;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.bluemoon.bfms.exception.DuplicateRoomNumberException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.sql.SQLException;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Verifies creation and rejection paths for BE-02, US-001 AC 1-2, RAW-001/002.
 */
@ExtendWith(MockitoExtension.class)
class ApartmentServiceTest {

        @Mock
        private ApartmentRepository apartmentRepository;

        @Mock
        private AuditLogRepository auditLogRepository;

        @Mock
        private UserRepository userRepository;

        private ApartmentService service;
        private ApartmentForm form;

        @BeforeEach
        void setUp() {
                service = new ApartmentService(apartmentRepository, auditLogRepository, userRepository);
                form = new ApartmentForm();
                form.setRoomNumber(" a0601 ");
                form.setFloorNumber(6);
                form.setAreaSqm(new BigDecimal("75.50"));
                form.setApartmentType(ApartmentType.RESIDENTIAL);
        }

        @Test
        void createsNormalizedApartmentAndRecordsActorAndEntityId() {
                Apartment persisted = mock(Apartment.class);
                User actor = mock(User.class);
                when(actor.getId()).thenReturn(7L);
                when(userRepository.getReferenceById(7L)).thenReturn(actor);
                when(persisted.getId()).thenReturn(42L);
                when(persisted.getRoomNumber()).thenReturn("A0601");
                when(apartmentRepository.saveAndFlush(any(Apartment.class))).thenReturn(persisted);

                assertSame(persisted, service.createApartment(form, 7L, "127.0.0.1"));

                ArgumentCaptor<Apartment> apartment = ArgumentCaptor.forClass(Apartment.class);
                verify(apartmentRepository).saveAndFlush(apartment.capture());
                assertEquals("A0601", apartment.getValue().getRoomNumber());
                assertEquals(new BigDecimal("75.50"), apartment.getValue().getAreaSqm());
                verify(apartmentRepository).existsByRoomNumber("A0601");
                ArgumentCaptor<AuditLog> audit = ArgumentCaptor.forClass(AuditLog.class);
                verify(auditLogRepository).saveAndFlush(audit.capture());
                assertEquals(7L, audit.getValue().getUserId());
                assertEquals(42L, audit.getValue().getEntityId());
                assertEquals("CREATE", audit.getValue().getAction());
                assertEquals("Apartment", audit.getValue().getEntityName());
                assertEquals("Created apartment A0601", audit.getValue().getDetails());
                assertEquals("127.0.0.1", audit.getValue().getIpAddress());
        }

        @Test
        void rejectsDuplicateBeforeWriting() {
                when(apartmentRepository.existsByRoomNumber("A0601")).thenReturn(true);

                assertThrows(IllegalArgumentException.class,
                                () -> service.createApartment(form, 7L, null));

                verify(apartmentRepository, never()).saveAndFlush(any());
                verifyNoInteractions(auditLogRepository);
        }

        @Test
        void rejectsZeroAreaBeforeDatabaseAccess() {
                form.setAreaSqm(BigDecimal.ZERO);

                assertThrows(IllegalArgumentException.class,
                                () -> service.createApartment(form, 7L, null));

                verifyNoInteractions(apartmentRepository, auditLogRepository);
        }

        @Test
        void rejectsMissingActorBeforeDatabaseAccess() {
                assertThrows(IllegalArgumentException.class,
                                () -> service.createApartment(form, null, null));

                verifyNoInteractions(apartmentRepository, auditLogRepository);
        }

        @ParameterizedTest
        @ValueSource(strings = { "-0.01", "0.001", "10000000000.00" })
        void rejectsAreaOutsideStorageContract(String area) {
                form.setAreaSqm(new BigDecimal(area));
                assertThrows(IllegalArgumentException.class,
                                () -> service.createApartment(form, 7L, null));
                verifyNoInteractions(apartmentRepository, auditLogRepository);
        }

        @Test
        void rejectsMissingFormAndExcessiveIpAddress() {
                assertThrows(IllegalArgumentException.class,
                                () -> service.createApartment(null, 7L, null));
                assertThrows(IllegalArgumentException.class,
                                () -> service.createApartment(form, 7L, "x".repeat(51)));
                verifyNoInteractions(apartmentRepository, auditLogRepository);
        }

        @Test
        void reportsConcurrentUniqueViolationAsDuplicateWithoutWritingAudit() {
                var constraint = new ConstraintViolationException("Duplicate room number",
                                new SQLException("Duplicate room number", "23505"), "apartments_room_number_key");
                when(apartmentRepository.saveAndFlush(any(Apartment.class)))
                                .thenThrow(new DataIntegrityViolationException("Insert failed", constraint));

                assertThrows(DuplicateRoomNumberException.class,
                                () -> service.createApartment(form, 7L, null));
                verifyNoInteractions(auditLogRepository);
        }

        @Test
        void preservesOtherStorageFailuresWithoutWritingAudit() {
                var failure = new DataIntegrityViolationException("Unexpected constraint failure",
                                new SQLException("Unexpected constraint failure"));
                when(apartmentRepository.saveAndFlush(any(Apartment.class))).thenThrow(failure);

                assertSame(failure, assertThrows(DataIntegrityViolationException.class,
                                () -> service.createApartment(form, 7L, null)));
                verifyNoInteractions(auditLogRepository);
        }

        @Test
        void normalizesRoomNumbersForReadAndExistenceChecks() {
                when(apartmentRepository.findByRoomNumber("A0601")).thenReturn(Optional.empty());
                when(apartmentRepository.existsByRoomNumber("A0601")).thenReturn(true);

                assertTrue(service.findByRoomNumber(" a0601 ").isEmpty());
                assertTrue(service.existsByRoomNumber(" a0601 "));

                verify(apartmentRepository).findByRoomNumber("A0601");
                verify(apartmentRepository).existsByRoomNumber("A0601");
        }

        @Test
        void rejectsInvalidRoomNumberBeforeReadQuery() {
                assertThrows(IllegalArgumentException.class, () -> service.findByRoomNumber(" "));
                assertThrows(IllegalArgumentException.class, () -> service.existsByRoomNumber("x".repeat(21)));

                verifyNoInteractions(apartmentRepository);
        }

        @Test
        void validatesFloorForDirectLookupAndReturnsStableRoomOrder() {
                when(apartmentRepository.findByFloorNumberOrderByRoomNumber(6)).thenReturn(List.of());

                assertTrue(service.findByFloorNumber(6).isEmpty());

                verify(apartmentRepository).findByFloorNumberOrderByRoomNumber(6);
                assertThrows(IllegalArgumentException.class, () -> service.findByFloorNumber(null));
                assertThrows(IllegalArgumentException.class, () -> service.findByFloorNumber(0));
                assertThrows(IllegalArgumentException.class, () -> service.findByFloorNumber(31));
                verifyNoMoreInteractions(apartmentRepository);
        }

        /**
         * Bảng quyết định tạo căn hộ: R1 trùng mã, R2 tầng ngoài [1, 30], R3 diện tích
         * không dương,
         * R4 loại hình null, R6 lưu khi mọi điều kiện đúng. Dấu "–" trên bảng là
         * don't-care;
         * mỗi dòng kích hoạt đúng một hành động bằng cách giữ các điều kiện phía trước
         * hợp lệ.
         * TC_APT_DT_07 khóa thứ tự thực thi: tầng được chặn trước khi tra cứu trùng mã.
         */
        @ParameterizedTest(name = "{0} | {1} | {2}")
        @MethodSource("apartmentDecisionTable")
        void decisionTable_createApartment(
                        String caseId,
                        String rule,
                        String dataSummary,
                        String roomNumber,
                        boolean roomAlreadyExists,
                        int floorNumber,
                        String areaSqm,
                        ApartmentType apartmentType,
                        DecisionOutcome outcome) {
                ApartmentForm decisionForm = decisionForm(roomNumber, floorNumber, areaSqm, apartmentType);
                if (roomAlreadyExists) {
                        lenient().when(apartmentRepository.existsByRoomNumber(roomNumber)).thenReturn(true);
                        clearInvocations(apartmentRepository);
                }

                switch (outcome) {
                        case DUPLICATE -> {
                                DuplicateRoomNumberException duplicate = assertThrows(
                                                DuplicateRoomNumberException.class,
                                                () -> service.createApartment(decisionForm, 7L, null),
                                                caseId + " " + rule + " " + dataSummary);
                                assertEquals("Room number already exists.", duplicate.getMessage());
                                verify(apartmentRepository).existsByRoomNumber(roomNumber);
                                verify(apartmentRepository, never()).saveAndFlush(any());
                                verifyNoInteractions(auditLogRepository);
                        }
                        case SAVE -> {
                                when(apartmentRepository.saveAndFlush(any(Apartment.class)))
                                                .thenAnswer(invocation -> invocation.getArgument(0));
                                when(userRepository.getReferenceById(7L)).thenReturn(mock(User.class));

                                Apartment saved = service.createApartment(decisionForm, 7L, null);

                                assertEquals(roomNumber, saved.getRoomNumber(), caseId);
                                assertEquals(floorNumber, saved.getFloorNumber());
                                assertEquals(0, new BigDecimal(areaSqm).compareTo(saved.getAreaSqm()));
                                assertEquals(apartmentType, saved.getApartmentType());
                                assertEquals(ApartmentStatus.VACANT, saved.getStatus());
                                verify(apartmentRepository).existsByRoomNumber(roomNumber);
                                verify(apartmentRepository).saveAndFlush(saved);
                                verify(auditLogRepository).saveAndFlush(any(AuditLog.class));
                        }
                        case FLOOR, AREA, TYPE -> {
                                IllegalArgumentException rejected = assertThrows(
                                                IllegalArgumentException.class,
                                                () -> service.createApartment(decisionForm, 7L, null),
                                                caseId + " " + rule + " " + dataSummary);
                                assertFalse(rejected instanceof DuplicateRoomNumberException, caseId);
                                assertEquals(outcome.message, rejected.getMessage(), caseId);
                                verify(apartmentRepository, never()).existsByRoomNumber(any());
                                verify(apartmentRepository, never()).saveAndFlush(any());
                                verifyNoInteractions(auditLogRepository);
                        }
                }
        }

        private static Stream<Arguments> apartmentDecisionTable() {
                return Stream.of(
                                row("TC_APT_DT_01", "R1", "P.601 đã tồn tại, tầng 6, 85.50, RESIDENTIAL",
                                                "P.601", true, 6, "85.50", ApartmentType.RESIDENTIAL,
                                                DecisionOutcome.DUPLICATE),
                                row("TC_APT_DT_02a", "R2", "tầng 0",
                                                "P.001", false, 0, "85.50", ApartmentType.RESIDENTIAL,
                                                DecisionOutcome.FLOOR),
                                row("TC_APT_DT_02b", "R2", "tầng 31",
                                                "P.3101", false, 31, "85.50", ApartmentType.RESIDENTIAL,
                                                DecisionOutcome.FLOOR),
                                row("TC_APT_DT_02c", "R2", "tầng −1",
                                                "P.M01", false, -1, "85.50", ApartmentType.RESIDENTIAL,
                                                DecisionOutcome.FLOOR),
                                row("TC_APT_DT_03a", "R3", "diện tích 0.00",
                                                "P.300", false, 6, "0.00", ApartmentType.RESIDENTIAL,
                                                DecisionOutcome.AREA),
                                row("TC_APT_DT_03b", "R3", "diện tích −75.50",
                                                "P.301", false, 6, "-75.50", ApartmentType.RESIDENTIAL,
                                                DecisionOutcome.AREA),
                                row("TC_APT_DT_04", "R4", "loại hình null",
                                                "P.401", false, 6, "85.50", null, DecisionOutcome.TYPE),
                                row("TC_APT_DT_05a", "R6", "KIOT tầng 1",
                                                "K.101", false, 1, "85.50", ApartmentType.KIOT, DecisionOutcome.SAVE),
                                row("TC_APT_DT_05b", "R6", "PENTHOUSE tầng 1",
                                                "PH.101", false, 1, "85.50", ApartmentType.PENTHOUSE,
                                                DecisionOutcome.SAVE),
                                row("TC_APT_DT_05c", "R6", "KIOT tầng 30",
                                                "K.3001", false, 30, "85.50", ApartmentType.KIOT, DecisionOutcome.SAVE),
                                row("TC_APT_DT_06", "R6", "RESIDENTIAL tầng 7, 85.50",
                                                "P.702", false, 7, "85.50", ApartmentType.RESIDENTIAL,
                                                DecisionOutcome.SAVE),
                                row("TC_APT_DT_06b", "R6", "COMMERCIAL tầng 7, diện tích 0.01",
                                                "C.701", false, 7, "0.01", ApartmentType.COMMERCIAL,
                                                DecisionOutcome.SAVE),
                                row("TC_APT_DT_07", "Thứ tự", "trùng mã P.601 và tầng 0",
                                                "P.601", true, 0, "85.50", ApartmentType.RESIDENTIAL,
                                                DecisionOutcome.FLOOR));
        }

        private static Arguments row(
                        String caseId,
                        String rule,
                        String dataSummary,
                        String roomNumber,
                        boolean roomAlreadyExists,
                        int floorNumber,
                        String areaSqm,
                        ApartmentType apartmentType,
                        DecisionOutcome outcome) {
                return Arguments.of(caseId, rule, dataSummary, roomNumber, roomAlreadyExists,
                                floorNumber, areaSqm, apartmentType, outcome);
        }

        private static ApartmentForm decisionForm(
                        String roomNumber, int floorNumber, String areaSqm, ApartmentType apartmentType) {
                ApartmentForm decisionForm = new ApartmentForm();
                decisionForm.setRoomNumber(roomNumber);
                decisionForm.setFloorNumber(floorNumber);
                decisionForm.setAreaSqm(new BigDecimal(areaSqm));
                decisionForm.setApartmentType(apartmentType);
                return decisionForm;
        }

        /** Hành động duy nhất của một cột trên bảng quyết định. */
        private enum DecisionOutcome {
                DUPLICATE(null),
                FLOOR("Floor Number must be between 1 and 30."),
                AREA("Area Sqm must be larger than 0."),
                TYPE("Please select apartment type!"),
                SAVE(null);

                private final String message;

                DecisionOutcome(String message) {
                        this.message = message;
                }
        }
}
