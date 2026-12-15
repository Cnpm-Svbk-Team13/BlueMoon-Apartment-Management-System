package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.ResidenceStatusChangeForm;
import com.bluemoon.bfms.dto.ResidentFilterForm;
import com.bluemoon.bfms.dto.ResidentForm;
import com.bluemoon.bfms.dto.ResidentSummaryView;
import com.bluemoon.bfms.exception.DuplicateNationalIdException;
import com.bluemoon.bfms.exception.ResidentNotFoundException;
import com.bluemoon.bfms.model.AgeGroup;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.AuditLog;
import com.bluemoon.bfms.model.Gender;
import com.bluemoon.bfms.model.Household;
import com.bluemoon.bfms.model.HouseholdStatus;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.model.RelationshipWithHead;
import com.bluemoon.bfms.model.ResidenceStatus;
import com.bluemoon.bfms.model.Resident;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.HouseholdRepository;
import com.bluemoon.bfms.repository.HouseholdWriteLock;
import com.bluemoon.bfms.repository.PersonRepository;
import com.bluemoon.bfms.repository.ResidentDocumentRepository;
import com.bluemoon.bfms.repository.ResidentRepository;
import com.bluemoon.bfms.repository.UserRepository;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Kiểm thử đơn vị cho {@link ResidentService} (US-002, US-003, US-004, NFR-02,
 * BE-S2-02, BE-S2-03, #P17/QA-S2-01).
 */
@ExtendWith(MockitoExtension.class)
class ResidentServiceTest {
    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-09T03:00:00Z"), ZoneOffset.UTC);

    @Mock private ResidentRepository residentRepository;
    @Mock private ResidentDocumentRepository documentRepository;
    @Mock private PersonRepository personRepository;
    @Mock private HouseholdRepository householdRepository;
    @Mock private UserRepository userRepository;
    @Mock private AuditLogRepository auditLogRepository;
    @Mock private HouseholdWriteLock writeLock;

    private ResidentService service;
    private Apartment apartment601;
    private Person head601;
    private Household household601;
    private User actor;

    @BeforeEach
    void setUp() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        service = new ResidentService(
                residentRepository,
                documentRepository,
                personRepository,
                householdRepository,
                userRepository,
                auditLogRepository,
                writeLock,
                validator,
                FIXED_CLOCK);

        apartment601 = mock(Apartment.class);
        lenient().when(apartment601.getId()).thenReturn(10L);
        lenient().when(apartment601.getRoomNumber()).thenReturn("P.601");
        lenient().when(apartment601.getFloorNumber()).thenReturn(6);
        lenient().when(apartment601.getAreaSqm()).thenReturn(new BigDecimal("75.50"));
        lenient().when(apartment601.getApartmentType()).thenReturn(ApartmentType.RESIDENTIAL);

        head601 = mock(Person.class);
        lenient().when(head601.getId()).thenReturn(100L);
        lenient().when(head601.getFullName()).thenReturn("Trần Lan Mẫu");
        lenient().when(head601.getNationalId()).thenReturn("000000000002");
        lenient().when(head601.getPhone()).thenReturn("0900000002");

        household601 = mock(Household.class);
        lenient().when(household601.getId()).thenReturn(20L);
        lenient().when(household601.getApartment()).thenReturn(apartment601);
        lenient().when(household601.getHeadPerson()).thenReturn(head601);

        actor = mock(User.class);
        lenient().when(actor.getId()).thenReturn(1L);
        lenient().when(userRepository.getReferenceById(1L)).thenReturn(actor);
    }

    @Test
    void createResidentSucceedsComputesAgeGroupClearsPermanentDatesAndWritesAudit() {
        ResidentForm form = validResidentForm();
        form.setStartDate(LocalDate.of(2026, 1, 1));
        form.setEndDate(LocalDate.of(2026, 12, 31));

        when(householdRepository.findByApartmentIdAndStatus(10L, HouseholdStatus.ACTIVE))
                .thenReturn(Optional.of(household601));
        when(residentRepository.findByPersonNationalId("001200012345")).thenReturn(Optional.empty());
        when(personRepository.findByNationalId("001200012345")).thenReturn(Optional.empty());
        when(personRepository.save(any(Person.class))).thenAnswer(inv -> inv.getArgument(0));
        when(residentRepository.save(any(Resident.class))).thenAnswer(inv -> {
            Resident saved = spy((Resident) inv.getArgument(0));
            when(saved.getId()).thenReturn(55L);
            return saved;
        });

        ResidentSummaryView view = service.createResident(form, 1L, "127.0.0.1");

        assertEquals(55L, view.residentId());
        assertEquals("P.601", view.roomNumber());
        assertEquals("Nguyễn Minh Anh", view.fullName());
        assertEquals(26, view.age());
        assertEquals(AgeGroup.WORKING_AGE, view.ageGroup());
        assertEquals(ResidenceStatus.THUONG_TRU, view.residenceStatus());
        assertNull(view.startDate());
        assertNull(view.endDate());
        assertEquals("Cục CSQLHC", view.nationalIdIssuePlace());
        verify(writeLock).acquire();

        ArgumentCaptor<AuditLog> auditCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(auditCaptor.capture());
        assertEquals("CREATE_RESIDENT", auditCaptor.getValue().getAction());
        assertEquals(55L, auditCaptor.getValue().getEntityId());
    }

    @Test
    void createResidentRejectsDuplicateNationalIdInAnotherApartment() {
        ResidentForm form = validResidentForm();
        Apartment otherApt = mock(Apartment.class);
        when(otherApt.getRoomNumber()).thenReturn("P.1204");
        Household otherHousehold = mock(Household.class);
        when(otherHousehold.getId()).thenReturn(99L);
        when(otherHousehold.getApartment()).thenReturn(otherApt);
        Resident existingOther = mock(Resident.class);
        when(existingOther.getHousehold()).thenReturn(otherHousehold);

        when(householdRepository.findByApartmentIdAndStatus(10L, HouseholdStatus.ACTIVE))
                .thenReturn(Optional.of(household601));
        when(residentRepository.findByPersonNationalId("001200012345"))
                .thenReturn(Optional.of(existingOther));

        DuplicateNationalIdException thrown = assertThrows(
                DuplicateNationalIdException.class,
                () -> service.createResident(form, 1L, "127.0.0.1"));

        assertEquals("P.1204", thrown.getConflictingRoomNumber());
        assertTrue(thrown.getMessage().contains("P.1204"));
        verify(residentRepository, never()).save(any());
    }

    @Test
    void createResidentRejectsDuplicateNationalIdInSameHousehold() {
        ResidentForm form = validResidentForm();
        Resident existingSame = mock(Resident.class);
        when(existingSame.getHousehold()).thenReturn(household601);

        when(householdRepository.findByApartmentIdAndStatus(10L, HouseholdStatus.ACTIVE))
                .thenReturn(Optional.of(household601));
        when(residentRepository.findByPersonNationalId("001200012345"))
                .thenReturn(Optional.of(existingSame));

        DuplicateNationalIdException thrown = assertThrows(
                DuplicateNationalIdException.class,
                () -> service.createResident(form, 1L, "127.0.0.1"));

        assertTrue(thrown.getMessage().contains("đã tồn tại trong hộ"));
        verify(residentRepository, never()).save(any());
    }

    @Test
    void createResidentAllowsChildWithoutNationalIdAndComputesChildrenAgeGroup() {
        ResidentForm form = validResidentForm();
        form.setNationalId(null);
        form.setNationalIdIssueDate(null);
        form.setNationalIdIssuePlace(null);
        form.setPhone(null);
        form.setEmail(null);
        form.setDateOfBirth(LocalDate.of(2018, 5, 1));
        form.setRelationshipWithHead(RelationshipWithHead.CHILD);

        when(householdRepository.findByApartmentIdAndStatus(10L, HouseholdStatus.ACTIVE))
                .thenReturn(Optional.of(household601));
        when(personRepository.save(any(Person.class))).thenAnswer(inv -> inv.getArgument(0));
        when(residentRepository.save(any(Resident.class))).thenAnswer(inv -> inv.getArgument(0));

        ResidentSummaryView view = service.createResident(form, 1L, "127.0.0.1");

        assertNull(view.nationalId());
        assertEquals(8, view.age());
        assertEquals(AgeGroup.CHILDREN, view.ageGroup());
    }

    @Test
    void createResidentReusesExistingUnattachedPersonAndPreservesAccountContact() {
        ResidentForm form = validResidentForm();
        form.setPhone(null);
        form.setEmail(null);
        form.setDateOfBirth(LocalDate.of(1955, 1, 10));

        Person staffPerson = spy(new Person("Nguyễn Văn B", "001200012345", "0911111111", "b@example.test"));
        when(staffPerson.getId()).thenReturn(200L);

        when(householdRepository.findByApartmentIdAndStatus(10L, HouseholdStatus.ACTIVE))
                .thenReturn(Optional.of(household601));
        when(residentRepository.findByPersonNationalId("001200012345")).thenReturn(Optional.empty());
        when(personRepository.findByNationalId("001200012345")).thenReturn(Optional.of(staffPerson));
        when(householdsFor(200L)).thenReturn(List.of());
        when(userRepository.existsByPerson_Id(200L)).thenReturn(true);
        when(residentRepository.save(any(Resident.class))).thenAnswer(inv -> inv.getArgument(0));

        ResidentSummaryView view = service.createResident(form, 1L, "127.0.0.1");

        assertEquals("0911111111", view.phone());
        assertEquals("b@example.test", view.email());
        assertEquals(AgeGroup.ELDERLY, view.ageGroup());
        verify(personRepository, never()).save(any());
    }

    @Test
    void createResidentRejectsApartmentWithoutActiveHouseholdOrHeadRoleForNewPerson() {
        ResidentForm form = validResidentForm();
        when(householdRepository.findByApartmentIdAndStatus(10L, HouseholdStatus.ACTIVE))
                .thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.createResident(form, 1L, "127.0.0.1"));

        form.setRelationshipWithHead(RelationshipWithHead.HEAD);
        when(householdRepository.findByApartmentIdAndStatus(10L, HouseholdStatus.ACTIVE))
                .thenReturn(Optional.of(household601));
        when(residentRepository.findByPersonNationalId("001200012345")).thenReturn(Optional.empty());
        when(personRepository.findByNationalId("001200012345")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.createResident(form, 1L, "127.0.0.1"));
    }

    @Test
    void updateResidentProtectsHeadAndRejectsCrossPersonDuplicateNationalId() {
        Person existingPerson = spy(new Person("Trần Văn C", "001199000001", "0900000099", "c@example.test"));
        when(existingPerson.getId()).thenReturn(300L);
        Resident existingResident = spy(new Resident(
                existingPerson, household601, RelationshipWithHead.SPOUSE,
                ResidenceStatus.THUONG_TRU, null, null, null));
        when(existingResident.getId()).thenReturn(77L);

        when(residentRepository.findByIdWithDetails(77L)).thenReturn(Optional.of(existingResident));

        ResidentForm invalidHeadPromotion = validResidentForm();
        invalidHeadPromotion.setRelationshipWithHead(RelationshipWithHead.HEAD);
        assertThrows(IllegalArgumentException.class,
                () -> service.updateResident(77L, invalidHeadPromotion, 1L, "127.0.0.1"));

        ResidentForm dupCccdForm = validResidentForm();
        Person otherPerson = mock(Person.class);
        when(otherPerson.getId()).thenReturn(999L);
        when(householdsFor(300L)).thenReturn(List.of());
        when(userRepository.existsByPerson_Id(300L)).thenReturn(false);
        when(personRepository.findByNationalId("001200012345")).thenReturn(Optional.of(otherPerson));
        when(residentRepository.findByPersonId(999L)).thenReturn(Optional.empty());

        assertThrows(DuplicateNationalIdException.class,
                () -> service.updateResident(77L, dupCccdForm, 1L, "127.0.0.1"));

        when(personRepository.findByNationalId("001200012345")).thenReturn(Optional.empty());
        when(documentRepository.countByResidentId(77L)).thenReturn(2L);

        ResidentSummaryView updated = service.updateResident(77L, dupCccdForm, 1L, "127.0.0.1");
        assertEquals("Nguyễn Minh Anh", updated.fullName());
        assertEquals(2L, updated.documentCount());
        verify(auditLogRepository).save(any(AuditLog.class));
    }

    @Test
    void changeResidenceStatusEnforcesLawDatesAndRecordsAudit() {
        Person person = spy(new Person("Lê Văn D", "001199000002", "0900000088", null));
        when(person.getId()).thenReturn(301L);
        Resident resident = spy(new Resident(
                person, household601, RelationshipWithHead.CHILD,
                ResidenceStatus.THUONG_TRU, null, null, "Ghi chú cũ"));
        when(resident.getId()).thenReturn(88L);
        when(residentRepository.findByIdWithDetails(88L)).thenReturn(Optional.of(resident));
        when(documentRepository.countByResidentId(88L)).thenReturn(1L);

        ResidenceStatusChangeForm missingDates = new ResidenceStatusChangeForm();
        missingDates.setResidenceStatus(ResidenceStatus.TAM_TRU);
        assertThrows(IllegalArgumentException.class,
                () -> service.changeResidenceStatus(88L, missingDates, 1L, "127.0.0.1"));

        ResidenceStatusChangeForm reversedDates = new ResidenceStatusChangeForm();
        reversedDates.setResidenceStatus(ResidenceStatus.TAM_VANG);
        reversedDates.setStartDate(LocalDate.of(2026, 12, 20));
        reversedDates.setEndDate(LocalDate.of(2026, 12, 10));
        assertThrows(IllegalArgumentException.class,
                () -> service.changeResidenceStatus(88L, reversedDates, 1L, "127.0.0.1"));

        ResidenceStatusChangeForm validTemp = new ResidenceStatusChangeForm();
        validTemp.setResidenceStatus(ResidenceStatus.TAM_TRU);
        validTemp.setStartDate(LocalDate.of(2026, 12, 10));
        validTemp.setEndDate(LocalDate.of(2027, 6, 10));
        validTemp.setNotes("Tạm trú công tác");

        ResidentSummaryView tempView = service.changeResidenceStatus(88L, validTemp, 1L, "127.0.0.1");
        assertEquals(ResidenceStatus.TAM_TRU, tempView.residenceStatus());
        assertEquals(LocalDate.of(2026, 12, 10), tempView.startDate());
        assertEquals(LocalDate.of(2027, 6, 10), tempView.endDate());
        assertEquals("Tạm trú công tác", tempView.notes());

        ResidenceStatusChangeForm backToPermanent = new ResidenceStatusChangeForm();
        backToPermanent.setResidenceStatus(ResidenceStatus.THUONG_TRU);
        ResidentSummaryView permView = service.changeResidenceStatus(88L, backToPermanent, 1L, "127.0.0.1");
        assertEquals(ResidenceStatus.THUONG_TRU, permView.residenceStatus());
        assertNull(permView.startDate());
        assertNull(permView.endDate());
        verify(auditLogRepository, times(2)).save(any(AuditLog.class));
    }

    @Test
    void searchAndReadMethodsNormalizeFiltersAndValidateFloorBounds() {
        ResidentFilterForm invalidRange = new ResidentFilterForm();
        invalidRange.setMinFloor(10);
        invalidRange.setMaxFloor(5);
        assertThrows(IllegalArgumentException.class, () -> service.getResidents(invalidRange));

        ResidentFilterForm filter = new ResidentFilterForm();
        filter.setMinFloor(6);
        filter.setMaxFloor(12);
        filter.setRoomNumber(" p.601 ");
        filter.setResidenceStatus(ResidenceStatus.THUONG_TRU);
        filter.setKeyword("  Lan ");

        Resident resident = spy(new Resident(
                head601, household601, RelationshipWithHead.HEAD,
                ResidenceStatus.THUONG_TRU, null, null, null));
        when(resident.getId()).thenReturn(91L);

        when(residentRepository.searchResidents(6, 12, "P.601", ResidenceStatus.THUONG_TRU, "%lan%"))
                .thenReturn(List.of(resident));
        when(documentRepository.countByResidentIdIn(List.of(91L)))
                .thenReturn(List.<Object[]>of(new Object[]{91L, 3L}));

        List<ResidentSummaryView> result = service.getResidents(filter);
        assertEquals(1, result.size());
        assertEquals(3L, result.getFirst().documentCount());
        assertEquals(AgeGroup.UNKNOWN, result.getFirst().ageGroup());

        when(householdRepository.findByApartmentIdAndStatus(10L, HouseholdStatus.ACTIVE))
                .thenReturn(Optional.empty());
        assertTrue(service.getResidentsByApartment(10L).isEmpty());

        when(residentRepository.findByIdWithDetails(999L)).thenReturn(Optional.empty());
        assertThrows(ResidentNotFoundException.class, () -> service.getResidentById(999L));
    }

    @Test
    void getResidentFormForEditAndGetResidentsByApartmentCoverActiveAndInvalidIds() {
        Person memberPerson = spy(new Person("Phạm Thu Hà", "001201098765", "0912345000", "ha@example.test"));
        memberPerson.updatePersonalDetails(
                "Phạm Thu Hà", "001201098765", "0912345000", "ha@example.test",
                LocalDate.of(2001, 2, 14), Gender.FEMALE,
                LocalDate.of(2021, 3, 1), "Cục CSQLHC");
        when(memberPerson.getId()).thenReturn(310L);
        Resident member = spy(new Resident(
                memberPerson, household601, RelationshipWithHead.SPOUSE,
                ResidenceStatus.TAM_TRU, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), "Ghi chú mẫu"));
        when(member.getId()).thenReturn(110L);

        when(residentRepository.findByIdWithDetails(110L)).thenReturn(Optional.of(member));
        when(documentRepository.countByResidentId(110L)).thenReturn(1L);

        ResidentForm editForm = service.getResidentFormForEdit(110L);
        assertEquals(10L, editForm.getApartmentId());
        assertEquals("Phạm Thu Hà", editForm.getFullName());
        assertEquals("001201098765", editForm.getNationalId());
        assertEquals("Cục CSQLHC", editForm.getNationalIdIssuePlace());
        assertEquals(RelationshipWithHead.SPOUSE, editForm.getRelationshipWithHead());
        assertEquals(ResidenceStatus.TAM_TRU, editForm.getResidenceStatus());
        assertEquals(LocalDate.of(2026, 1, 1), editForm.getStartDate());
        assertEquals(LocalDate.of(2026, 12, 31), editForm.getEndDate());
        assertEquals("Ghi chú mẫu", editForm.getNotes());

        when(householdRepository.findByApartmentIdAndStatus(10L, HouseholdStatus.ACTIVE))
                .thenReturn(Optional.of(household601));
        when(residentRepository.findAllByHouseholdIdOrderByIdAsc(20L)).thenReturn(List.of(member));
        when(documentRepository.countByResidentIdIn(List.of(110L)))
                .thenReturn(List.<Object[]>of(new Object[]{110L, 2L}));

        List<ResidentSummaryView> byApartment = service.getResidentsByApartment(10L);
        assertEquals(1, byApartment.size());
        assertEquals(110L, byApartment.getFirst().residentId());
        assertEquals(2L, byApartment.getFirst().documentCount());

        assertThrows(IllegalArgumentException.class, () -> service.getResidentsByApartment(0L));
        assertThrows(IllegalArgumentException.class, () -> service.getResidentsByApartment(-5L));
        assertThrows(IllegalArgumentException.class, () -> service.getResidentsByApartment(null));
    }

    @Test
    void updateResidentRejectsApartmentChangeHeadDemotionMissingHeadContactAndOtherApartmentDuplicateCccd() {
        Resident headResident = new Resident(
                head601, household601, RelationshipWithHead.HEAD,
                ResidenceStatus.THUONG_TRU, null, null, null);
        when(residentRepository.findByIdWithDetails(120L)).thenReturn(Optional.of(headResident));

        ResidentForm changeApartmentForm = validResidentForm();
        changeApartmentForm.setApartmentId(99L);
        changeApartmentForm.setRelationshipWithHead(RelationshipWithHead.HEAD);
        assertThrows(IllegalArgumentException.class,
                () -> service.updateResident(120L, changeApartmentForm, 1L, "127.0.0.1"));

        ResidentForm demoteHeadForm = validResidentForm();
        demoteHeadForm.setRelationshipWithHead(RelationshipWithHead.SPOUSE);
        assertThrows(IllegalArgumentException.class,
                () -> service.updateResident(120L, demoteHeadForm, 1L, "127.0.0.1"));

        ResidentForm missingHeadCccd = validResidentForm();
        missingHeadCccd.setRelationshipWithHead(RelationshipWithHead.HEAD);
        missingHeadCccd.setNationalId(null);
        when(householdsFor(100L)).thenReturn(List.of(household601));
        assertThrows(IllegalArgumentException.class,
                () -> service.updateResident(120L, missingHeadCccd, 1L, "127.0.0.1"));

        ResidentForm missingHeadPhone = validResidentForm();
        missingHeadPhone.setRelationshipWithHead(RelationshipWithHead.HEAD);
        missingHeadPhone.setPhone(null);
        assertThrows(IllegalArgumentException.class,
                () -> service.updateResident(120L, missingHeadPhone, 1L, "127.0.0.1"));

        ResidentForm dupOtherApartmentForm = validResidentForm();
        dupOtherApartmentForm.setRelationshipWithHead(RelationshipWithHead.HEAD);
        Person otherResidentPerson = mock(Person.class);
        when(otherResidentPerson.getId()).thenReturn(888L);
        Apartment otherApt = mock(Apartment.class);
        when(otherApt.getRoomNumber()).thenReturn("P.1502");
        Household otherHousehold = mock(Household.class);
        when(otherHousehold.getApartment()).thenReturn(otherApt);
        Resident otherResident = mock(Resident.class);
        when(otherResident.getHousehold()).thenReturn(otherHousehold);

        when(userRepository.existsByPerson_Id(100L)).thenReturn(false);
        when(personRepository.findByNationalId("001200012345")).thenReturn(Optional.of(otherResidentPerson));
        when(residentRepository.findByPersonId(888L)).thenReturn(Optional.of(otherResident));

        DuplicateNationalIdException dupEx = assertThrows(
                DuplicateNationalIdException.class,
                () -> service.updateResident(120L, dupOtherApartmentForm, 1L, "127.0.0.1"));
        assertEquals("P.1502", dupEx.getConflictingRoomNumber());
        assertTrue(dupEx.getMessage().contains("P.1502"));
    }

    @Test
    void changeResidenceStatusAllowsSameDayTamVangAndClearsProvidedDatesWhenReturningToThuongTru() {
        Person person = spy(new Person("Vũ Văn E", "001199000010", "0900000010", null));
        when(person.getId()).thenReturn(320L);
        Resident resident = spy(new Resident(
                person, household601, RelationshipWithHead.CHILD,
                ResidenceStatus.THUONG_TRU, null, null, null));
        when(resident.getId()).thenReturn(130L);
        when(residentRepository.findByIdWithDetails(130L)).thenReturn(Optional.of(resident));
        when(documentRepository.countByResidentId(130L)).thenReturn(0L);

        LocalDate singleDay = LocalDate.of(2026, 12, 15);
        ResidenceStatusChangeForm sameDayAbsent = new ResidenceStatusChangeForm();
        sameDayAbsent.setResidenceStatus(ResidenceStatus.TAM_VANG);
        sameDayAbsent.setStartDate(singleDay);
        sameDayAbsent.setEndDate(singleDay);

        ResidentSummaryView absentView = service.changeResidenceStatus(130L, sameDayAbsent, 1L, "127.0.0.1");
        assertEquals(ResidenceStatus.TAM_VANG, absentView.residenceStatus());
        assertEquals(singleDay, absentView.startDate());
        assertEquals(singleDay, absentView.endDate());

        ResidenceStatusChangeForm permanentWithStaleDates = new ResidenceStatusChangeForm();
        permanentWithStaleDates.setResidenceStatus(ResidenceStatus.THUONG_TRU);
        permanentWithStaleDates.setStartDate(singleDay);
        permanentWithStaleDates.setEndDate(singleDay.plusDays(30));

        ResidentSummaryView permView = service.changeResidenceStatus(
                130L, permanentWithStaleDates, 1L, "127.0.0.1");
        assertEquals(ResidenceStatus.THUONG_TRU, permView.residenceStatus());
        assertNull(permView.startDate());
        assertNull(permView.endDate());
        verify(auditLogRepository, times(2)).save(any(AuditLog.class));
    }

    @Test
    void createResidentRejectsTemporaryStatusesWhenEndDateIsBeforeStartDate() {
        ResidentForm invalidTamTru = validResidentForm();
        invalidTamTru.setResidenceStatus(ResidenceStatus.TAM_TRU);
        invalidTamTru.setStartDate(LocalDate.of(2026, 12, 20));
        invalidTamTru.setEndDate(LocalDate.of(2026, 12, 10));
        assertThrows(IllegalArgumentException.class,
                () -> service.createResident(invalidTamTru, 1L, "127.0.0.1"));

        ResidentForm invalidTamVang = validResidentForm();
        invalidTamVang.setResidenceStatus(ResidenceStatus.TAM_VANG);
        invalidTamVang.setStartDate(LocalDate.of(2026, 12, 20));
        invalidTamVang.setEndDate(LocalDate.of(2026, 12, 19));
        assertThrows(IllegalArgumentException.class,
                () -> service.createResident(invalidTamVang, 1L, "127.0.0.1"));

        verify(residentRepository, never()).save(any());
    }

    private List<Household> householdsFor(Long personId) {
        return householdRepository.findAllByHeadPersonIdOrderById(personId);
    }

    private ResidentForm validResidentForm() {
        ResidentForm form = new ResidentForm();
        form.setApartmentId(10L);
        form.setFullName("  Nguyễn Minh Anh  ");
        form.setNationalId("001200012345");
        form.setNationalIdIssueDate(LocalDate.of(2022, 1, 15));
        form.setNationalIdIssuePlace("  Cục CSQLHC  ");
        form.setPhone("0912345678");
        form.setEmail("MinhAnh@Example.Test");
        form.setDateOfBirth(LocalDate.of(2000, 6, 1));
        form.setGender(Gender.FEMALE);
        form.setRelationshipWithHead(RelationshipWithHead.SPOUSE);
        form.setResidenceStatus(ResidenceStatus.THUONG_TRU);
        return form;
    }
}
