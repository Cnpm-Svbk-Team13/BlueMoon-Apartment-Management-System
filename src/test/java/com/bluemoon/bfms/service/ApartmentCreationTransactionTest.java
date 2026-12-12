package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.ApartmentForm;
import com.bluemoon.bfms.dto.HouseholdHeadForm;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.AuditLog;
import com.bluemoon.bfms.model.Household;
import com.bluemoon.bfms.model.HouseholdStatus;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.model.RelationshipWithHead;
import com.bluemoon.bfms.model.ResidenceStatus;
import com.bluemoon.bfms.model.Resident;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.model.UserRole;
import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.HouseholdHeadHistoryRepository;
import com.bluemoon.bfms.repository.HouseholdRepository;
import com.bluemoon.bfms.repository.HouseholdWriteLock;
import com.bluemoon.bfms.repository.PersonRepository;
import com.bluemoon.bfms.repository.ResidentRepository;
import com.bluemoon.bfms.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Verifies Spring transaction rollback on H2 for BE-02/BE-03, US-001, RAW-001/002.
 * PostgreSQL constraints and concurrent requests require separate verification.
 */
@SpringBootTest
@ActiveProfiles("test")
class ApartmentCreationTransactionTest {

    @Autowired
    private ApartmentService service;

    @Autowired
    private ApartmentRepository apartmentRepository;

    @MockitoBean
    private AuditLogRepository auditLogRepository;

    @MockitoBean
    private HouseholdWriteLock writeLock;

    @Autowired private HouseholdHeadService headService;
    @Autowired private AuthService authService;
    @Autowired private HouseholdRepository households;
    @Autowired private HouseholdHeadHistoryRepository history;
    @Autowired private PersonRepository persons;
    @Autowired private ResidentRepository residents;
    @Autowired private UserRepository users;
    private Long actorId;

    @BeforeEach
    void seedActor() {
        String username = "actor-" + System.nanoTime();
        Person person = persons.save(new Person(
                "Synthetic Actor", null, "0900000007", username + "@example.test"));
        User actor = users.save(new User(username, "test-hash", person, UserRole.ROLE_ADMIN));
        actorId = actor.getId();
    }

    @Test
    void rollsBackFlushedApartmentWhenAuditWriteFails() {
        ApartmentForm form = new ApartmentForm();
        form.setRoomNumber("ROLLBACK-TEST");
        form.setFloorNumber(6);
        form.setAreaSqm(new BigDecimal("75.50"));
        form.setApartmentType(ApartmentType.RESIDENTIAL);
        when(auditLogRepository.saveAndFlush(any(AuditLog.class)))
                .thenThrow(new IllegalStateException("Simulated audit write failure."));

        assertThrows(IllegalStateException.class,
                () -> service.createApartment(form, actorId, "127.0.0.1"));

        assertFalse(apartmentRepository.existsByRoomNumber("ROLLBACK-TEST"));
    }

    @Test
    void rollsBackHeadHouseholdAndHistoryWhenAuditWriteFails() {
        Long id = apartmentRepository.save(new Apartment("HEAD-ROLLBACK", 6,
                new BigDecimal("75.50"), ApartmentType.RESIDENTIAL)).getId();
        HouseholdHeadForm form = new HouseholdHeadForm();
        form.setMovedInDate(LocalDate.of(2026, 11, 1));
        form.getHeadPerson().setFullName("Rollback Fixture");
        form.getHeadPerson().setNationalId("000000000099");
        form.getHeadPerson().setPhone("0123456789");
        when(auditLogRepository.save(any(AuditLog.class)))
                .thenThrow(new IllegalStateException("Simulated household audit write failure."));

        assertThrows(IllegalStateException.class, () -> headService.assignOrReplace(id, form, actorId, null));

        assertTrue(persons.findByNationalId("000000000099").isEmpty());
        assertTrue(households.findByApartmentIdAndStatus(id, HouseholdStatus.ACTIVE).isEmpty());
        assertTrue(history.findByHouseholdApartmentIdOrderByChangedAtDescIdDesc(id).isEmpty());
    }

    @Test
    void rollsBackHeadReplacementAndHistoryWhenAuditWriteFails() {
        Long id = apartmentRepository.save(new Apartment("HEAD-REPL-RB", 6,
                new BigDecimal("75.50"), ApartmentType.RESIDENTIAL)).getId();
        HouseholdHeadForm initialForm = new HouseholdHeadForm();
        initialForm.setMovedInDate(LocalDate.of(2026, 11, 1));
        initialForm.getHeadPerson().setFullName("Original Head");
        initialForm.getHeadPerson().setNationalId("000000000097");
        initialForm.getHeadPerson().setPhone("0123456789");
        headService.assignOrReplace(id, initialForm, actorId, null);

        Household activeHousehold = households.findByApartmentIdAndStatus(id, HouseholdStatus.ACTIVE)
                .orElseThrow();
        Person originalHead = activeHousehold.getHeadPerson();
        Long originalHeadId = originalHead.getId();
        residents.save(new Resident(originalHead, activeHousehold, RelationshipWithHead.HEAD,
                ResidenceStatus.THUONG_TRU, null, null, null));

        HouseholdHeadForm replaceForm = new HouseholdHeadForm();
        replaceForm.setExpectedHeadPersonId(originalHeadId);
        replaceForm.setPreviousHeadRelationship(RelationshipWithHead.PARENT);
        replaceForm.getHeadPerson().setFullName("Replacement Rollback");
        replaceForm.getHeadPerson().setNationalId("000000000098");
        replaceForm.getHeadPerson().setPhone("0987654321");
        when(auditLogRepository.save(any(AuditLog.class)))
                .thenThrow(new IllegalStateException("Simulated replace-head audit failure."));

        assertThrows(IllegalStateException.class, () -> headService.assignOrReplace(id, replaceForm, actorId, null));

        assertEquals(originalHeadId, households.findByApartmentIdAndStatus(id, HouseholdStatus.ACTIVE)
                .orElseThrow().getHeadPerson().getId());
        assertEquals(RelationshipWithHead.HEAD,
                residents.findByPersonId(originalHeadId).orElseThrow().getRelationshipWithHead());
        assertTrue(persons.findByNationalId("000000000098").isEmpty());
        assertEquals(1, history.findByHouseholdApartmentIdOrderByChangedAtDescIdDesc(id).size());
    }

    @Test
    void rollsBackProfileUpdateAndHistoryWhenAuditWriteFails() {
        Long id = apartmentRepository.save(new Apartment("HEAD-PROF-RB", 7,
                new BigDecimal("82.00"), ApartmentType.RESIDENTIAL)).getId();
        HouseholdHeadForm initialForm = new HouseholdHeadForm();
        initialForm.setMovedInDate(LocalDate.of(2026, 11, 2));
        initialForm.getHeadPerson().setFullName("Profile Original");
        initialForm.getHeadPerson().setNationalId("000000000096");
        initialForm.getHeadPerson().setPhone("0123456789");
        initialForm.getHeadPerson().setEmail("original@example.test");
        headService.assignOrReplace(id, initialForm, actorId, null);

        Long headId = persons.findByNationalId("000000000096").orElseThrow().getId();
        HouseholdHeadForm updateForm = new HouseholdHeadForm();
        updateForm.setExpectedHeadPersonId(headId);
        updateForm.getHeadPerson().setFullName("Profile Should Rollback");
        updateForm.getHeadPerson().setNationalId("000000000095");
        updateForm.getHeadPerson().setPhone("0987654321");
        updateForm.getHeadPerson().setEmail("rollback@example.test");
        when(auditLogRepository.save(any(AuditLog.class)))
                .thenThrow(new IllegalStateException("Simulated profile-update audit failure."));

        assertThrows(IllegalStateException.class, () -> headService.updateProfile(id, updateForm, actorId, null));

        Person persisted = persons.findById(headId).orElseThrow();
        assertEquals("Profile Original", persisted.getFullName());
        assertEquals("000000000096", persisted.getNationalId());
        assertEquals("0123456789", persisted.getPhone());
        assertEquals("original@example.test", persisted.getEmail());
        assertTrue(persons.findByNationalId("000000000095").isEmpty());
        assertEquals(1, history.findByHouseholdApartmentIdOrderByChangedAtDescIdDesc(id).size());
    }

    @Test
    void locksPersistedAccountAtFifthFailureUsingTheRepositoryLockQuery() {
        String username = "lock-" + System.nanoTime();
        Person person = persons.save(new Person("Lockout Fixture", null, "0900000088",
                username + "@example.test"));
        User account = new User(username, new BCryptPasswordEncoder(10).encode("correct-pass"),
                person, UserRole.ROLE_ADMIN);
        account.updateLoginFailureState(4, null);
        users.save(account);

        var result = authService.authenticate(username, "wrong-pass", null);

        assertEquals(AuthService.LoginStatus.LOCKED_NOW, result.status());
        User persisted = users.findByUsername(username).orElseThrow();
        assertEquals(5, persisted.getFailedAttempts());
        assertNotNull(persisted.getLockedUntil());
        OffsetDateTime now = OffsetDateTime.now();
        assertTrue(persisted.getLockedUntil().isAfter(now.plusMinutes(14)));
        assertTrue(persisted.getLockedUntil().isBefore(now.plusMinutes(16)));
        verify(auditLogRepository).save(any(AuditLog.class));
    }
}
