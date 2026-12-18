package com.bluemoon.bfms.web;

import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.Household;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.HouseholdHeadHistoryRepository;
import com.bluemoon.bfms.repository.HouseholdRepository;
import com.bluemoon.bfms.model.HouseholdStatus;
import com.bluemoon.bfms.repository.HouseholdWriteLock;
import com.bluemoon.bfms.repository.PersonRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Verifies BE-03, US-001 AC 3-4 and RAW-002 with MVC and H2 fixtures. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@WithAuthenticatedAccount(userId = 97, username = "head-editor", authorities = "ROLE_ADMIN")
class HouseholdHeadWebTest {
    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private ApartmentRepository apartments;
    @Autowired private PersonRepository persons;
    @Autowired private HouseholdHeadHistoryRepository history;
    @Autowired private HouseholdRepository households;
    @Autowired private EntityManager entityManager;
    @Autowired private EntityManagerFactory entityManagerFactory;

    @MockitoBean
    private HouseholdWriteLock writeLock;

    private Long apartmentId;
    private String url;

    @BeforeEach
    void seed() {
        // Tạo actor giả bằng các bảng đã được entity ánh xạ, không tự khai báo users rút gọn.
        jdbc.update("INSERT INTO persons (full_name, phone, email) VALUES (?, ?, ?)",
                "Head editor", "0900000097", "head-editor@example.test");
        Long editorPersonId = jdbc.queryForObject(
                "SELECT id FROM persons WHERE email = ?", Long.class, "head-editor@example.test");
        jdbc.update("""
                INSERT INTO users
                    (id, username, password_hash, person_id, role, failed_attempts, locked_until, is_active)
                VALUES (97, 'head-editor', 'test-hash', ?, 'ROLE_ADMIN', 0, NULL, TRUE)
                """, editorPersonId);
        apartmentId = apartments.save(new Apartment("HEAD-TEST", 6,
                new BigDecimal("75.50"), ApartmentType.RESIDENTIAL)).getId();
        url = "/admin/apartments/" + apartmentId + "/household";
    }

    @Test
    void assignsReplacesAndUpdatesProfileWithoutOverwritingSnapshots() throws Exception {
        mvc.perform(get(url)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Gán chủ hộ lần đầu")));
        assignFirst();
        Long firstId = persons.findByNationalId("000000000001").orElseThrow().getId();

        mvc.perform(headPost(url, "000000000002", "Next Head")
                        .param("expectedHeadPersonId", firstId.toString()))
                .andExpect(redirectedUrl(url))
                .andExpect(flash().attribute("successMessage", "Lưu thông tin chủ hộ thành công."));
        Long nextId = persons.findByNationalId("000000000002").orElseThrow().getId();
        mvc.perform(get(url).param("editProfile", "true")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Next Head")));
        mvc.perform(headPost(url + "/profile", "000000000002", "Updated Head")
                        .param("expectedHeadPersonId", nextId.toString()))
                .andExpect(redirectedUrl(url));

        var entries = history.findByHouseholdApartmentIdOrderByChangedAtDescIdDesc(apartmentId);
        assertEquals(3, entries.size());
        assertEquals("Next Head", entries.get(0).getPreviousSnapshot().get("full_name").asText());
        assertEquals("First Head", entries.get(1).getPreviousSnapshot().get("full_name").asText());
        assertEquals(97L, entries.get(0).getChangedByUserId());
        Long householdId = households.findByApartmentIdAndStatus(apartmentId, HouseholdStatus.ACTIVE)
                .orElseThrow().getId();
        assertEquals(3, history.findByHousehold_IdOrderByChangedAtDescIdDesc(householdId).size());
        assertEquals("PROFILE_UPDATED",
                history.findFirstByHousehold_IdOrderByChangedAtDescIdDesc(householdId)
                        .orElseThrow().getEventType());
        assertEquals("First Head", persons.findById(firstId).orElseThrow().getFullName());
        mvc.perform(get(url)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Cập nhật hồ sơ")))
                .andExpect(content().string(containsString("Thay chủ hộ")))
                .andExpect(content().string(containsString("Gán chủ hộ lần đầu")))
                .andExpect(content().string(containsString("First Head")))
                .andExpect(content().string(containsString("Next Head")))
                .andExpect(content().string(containsString("Updated Head")))
                .andExpect(content().string(containsString("97")));
    }

    @Test
    void reusesConfirmedPersonWithoutOverwritingProfile() throws Exception {
        mvc.perform(post(url + "/lookup").with(csrf())
                        .param("headPerson.nationalId", "000000000099"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Không tìm thấy hồ sơ khớp CCCD. Vui lòng nhập hồ sơ mới.")));
        Person existing = persons.save(new Person("Existing Person", "000000000003", "0123456789", null));
        mvc.perform(post(url + "/lookup").with(csrf())
                        .param("headPerson.nationalId", "000000000003"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Xác nhận sử dụng hồ sơ đã tồn tại")));
        mvc.perform(headPost(url, "000000000003", "Different Submitted Name")
                        .param("movedInDate", "2026-11-01")
                        .param("confirmedPersonId", existing.getId().toString()))
                .andExpect(redirectedUrl(url));
        var entry = history.findByHouseholdApartmentIdOrderByChangedAtDescIdDesc(apartmentId).getFirst();
        assertEquals(existing.getId(), entry.getNewHeadPerson().getId());
        assertEquals("Existing Person", entry.getNewSnapshot().get("full_name").asText());
    }

    @Test
    void rejectsInvalidNationalIdAndPhone() throws Exception {
        mvc.perform(post(url).with(csrf()).param("headPerson.fullName", "Invalid Profile")
                        .param("headPerson.nationalId", "123").param("headPerson.phone", "1"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors(
                        "headForm", "headPerson.nationalId", "headPerson.phone"));
        assertTrue(history.findByHouseholdApartmentIdOrderByChangedAtDescIdDesc(apartmentId).isEmpty());
    }

    @Test
    void loadsActiveHouseholdHeadWithRepositoryEntityGraph() {
        Person head = persons.save(new Person("Graph Head", "000000000008", "0123456789", null));
        households.save(new Household(apartments.findById(apartmentId).orElseThrow(),
                head, "HK-GRAPH-TEST", LocalDate.of(2026, 11, 1)));
        entityManager.flush();
        entityManager.clear();

        Household loaded = households.findByApartmentIdAndStatus(apartmentId, HouseholdStatus.ACTIVE)
                .orElseThrow();

        assertTrue(entityManagerFactory.getPersistenceUnitUtil().isLoaded(loaded, "headPerson"));
        assertEquals("Graph Head", loaded.getHeadPerson().getFullName());
    }

    @Test
    void rejectsStaleAssignmentAfterFirstHeadWasSaved() throws Exception {
        assignFirst();
        mvc.perform(headPost(url, "000000000004", "Stale Head")
                        .param("movedInDate", "2026-11-01"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Thông tin chủ hộ đã thay đổi. Vui lòng tải lại trang và thử lại.")));
        assertTrue(persons.findByNationalId("000000000004").isEmpty());
    }

    @Test
    void updatesBothResidentRelationshipsWhenReplacingHead() throws Exception {
        assignFirst();
        Long oldId = persons.findByNationalId("000000000001").orElseThrow().getId();
        Long nextId = persons.save(new Person("Next Resident", "000000000005", "0123456789", null)).getId();
        Long householdId = households.findByApartmentIdAndStatus(apartmentId, HouseholdStatus.ACTIVE)
                .orElseThrow().getId();
        jdbc.update("""
                INSERT INTO residents (person_id, household_id, relationship_with_head, residence_status)
                VALUES (?, ?, 'HEAD', 'THUONG_TRU'), (?, ?, 'CHILD', 'THUONG_TRU')
                """, oldId, householdId, nextId, householdId);

        mvc.perform(headPost(url, "000000000005", "Next Resident")
                        .param("confirmedPersonId", nextId.toString())
                        .param("expectedHeadPersonId", oldId.toString())
                        .param("previousHeadRelationship", "PARENT"))
                .andExpect(redirectedUrl(url));

        entityManager.flush();
        assertEquals("PARENT", jdbc.queryForObject(
                "SELECT relationship_with_head FROM residents WHERE person_id = ?", String.class, oldId));
        assertEquals("HEAD", jdbc.queryForObject(
                "SELECT relationship_with_head FROM residents WHERE person_id = ?", String.class, nextId));
    }

    @Test
    void rejectsBlankFullName() throws Exception {
        mvc.perform(post(url).with(csrf())
                        .param("headPerson.fullName", "   ")
                        .param("headPerson.nationalId", "000000000021")
                        .param("headPerson.phone", "0123456789")
                        .param("movedInDate", "2026-11-01"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("headForm", "headPerson.fullName"));
        assertTrue(history.findByHouseholdApartmentIdOrderByChangedAtDescIdDesc(apartmentId).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = { "00000000001", "0000000000001", "00000000000A" })
    void rejectsNationalIdWithInvalidLengthOrLetters(String invalidNationalId) throws Exception {
        mvc.perform(post(url).with(csrf())
                        .param("headPerson.fullName", "Invalid National ID")
                        .param("headPerson.nationalId", invalidNationalId)
                        .param("headPerson.phone", "0123456789")
                        .param("movedInDate", "2026-11-01"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("headForm", "headPerson.nationalId"));
        assertTrue(history.findByHouseholdApartmentIdOrderByChangedAtDescIdDesc(apartmentId).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = { "012345678", "01234567890", "012345678A" })
    void rejectsPhoneWithInvalidLengthOrLetters(String invalidPhone) throws Exception {
        mvc.perform(post(url).with(csrf())
                        .param("headPerson.fullName", "Invalid Phone")
                        .param("headPerson.nationalId", "000000000021")
                        .param("headPerson.phone", invalidPhone)
                        .param("movedInDate", "2026-11-01"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("headForm", "headPerson.phone"));
        assertTrue(history.findByHouseholdApartmentIdOrderByChangedAtDescIdDesc(apartmentId).isEmpty());
    }

    @Test
    void rejectsInvalidEmailFormat() throws Exception {
        mvc.perform(post(url).with(csrf())
                        .param("headPerson.fullName", "Invalid Email")
                        .param("headPerson.nationalId", "000000000021")
                        .param("headPerson.phone", "0123456789")
                        .param("headPerson.email", "not-an-email")
                        .param("movedInDate", "2026-11-01"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("headForm", "headPerson.email"));
        assertTrue(history.findByHouseholdApartmentIdOrderByChangedAtDescIdDesc(apartmentId).isEmpty());
    }

    @Test
    void normalizesFullNameAndEmailOnCreate() throws Exception {
        mvc.perform(post(url).with(csrf())
                        .param("headPerson.fullName", "  Nguyễn Văn Mẫu  ")
                        .param("headPerson.nationalId", "000000000022")
                        .param("headPerson.phone", "0912345678")
                        .param("headPerson.email", "  Head.Sample@Example.TEST  ")
                        .param("movedInDate", "2026-11-01"))
                .andExpect(redirectedUrl(url));

        Person saved = persons.findByNationalId("000000000022").orElseThrow();
        assertEquals("Nguyễn Văn Mẫu", saved.getFullName());
        assertEquals("head.sample@example.test", saved.getEmail());

        mvc.perform(get(url)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Nguyễn Văn Mẫu")))
                .andExpect(content().string(containsString("head.sample@example.test")));
    }

    @Test
    void rejectsFirstAssignmentWithoutMovedInDate() throws Exception {
        mvc.perform(headPost(url, "000000000023", "No Move Date"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vui lòng nhập ngày chuyển vào.")));
        assertTrue(households.findByApartmentIdAndStatus(apartmentId, HouseholdStatus.ACTIVE).isEmpty());
    }

    @Test
    void rejectsDuplicateNationalIdWithoutConfirmationOnAssign() throws Exception {
        persons.save(new Person("Existing Unconfirmed", "000000000024", "0123456789", null));

        mvc.perform(headPost(url, "000000000024", "Different Name")
                        .param("movedInDate", "2026-11-01"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vui lòng tra cứu và xác nhận hồ sơ đã tồn tại trước khi lưu.")));
        assertTrue(households.findByApartmentIdAndStatus(apartmentId, HouseholdStatus.ACTIVE).isEmpty());
    }

    @Test
    void rejectsDuplicateNationalIdBelongingToAnotherPersonOnProfileUpdate() throws Exception {
        assignFirst();
        persons.save(new Person("Other Person", "000000000025", "0987654321", null));
        Long firstId = persons.findByNationalId("000000000001").orElseThrow().getId();

        mvc.perform(headPost(url + "/profile", "000000000025", "First Head")
                        .param("expectedHeadPersonId", firstId.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Số CCCD đã thuộc về một hồ sơ khác.")));
        assertEquals("000000000001", persons.findById(firstId).orElseThrow().getNationalId());
    }

    @Test
    void rejectsReassigningCurrentHead() throws Exception {
        assignFirst();
        Long firstId = persons.findByNationalId("000000000001").orElseThrow().getId();

        mvc.perform(headPost(url, "000000000001", "First Head")
                        .param("confirmedPersonId", firstId.toString())
                        .param("expectedHeadPersonId", firstId.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Người này hiện đã là chủ hộ của căn hộ.")));
        assertEquals(1, history.findByHouseholdApartmentIdOrderByChangedAtDescIdDesc(apartmentId).size());
    }

    @Test
    void rejectsReplacingHeadWhenPreviousResidentMissingNewRelationship() throws Exception {
        assignFirst();
        Long oldId = persons.findByNationalId("000000000001").orElseThrow().getId();
        Long householdId = households.findByApartmentIdAndStatus(apartmentId, HouseholdStatus.ACTIVE)
                .orElseThrow().getId();
        jdbc.update("""
                INSERT INTO residents (person_id, household_id, relationship_with_head, residence_status)
                VALUES (?, ?, 'HEAD', 'THUONG_TRU')
                """, oldId, householdId);

        mvc.perform(headPost(url, "000000000026", "New Head")
                        .param("expectedHeadPersonId", oldId.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vui lòng chọn mối quan hệ mới cho chủ hộ cũ.")));
        assertEquals(oldId, households.findByApartmentIdAndStatus(apartmentId, HouseholdStatus.ACTIVE)
                .orElseThrow().getHeadPerson().getId());
    }

    @Test
    void rejectsAssigningPersonWhoResidesInAnotherHousehold() throws Exception {
        Apartment otherApartment = apartments.save(new Apartment(
                "OTHER-APT", 7, new BigDecimal("80.00"), ApartmentType.RESIDENTIAL));
        Person otherResident = persons.save(new Person(
                "Other Resident", "000000000027", "0123456789", null));
        Household otherHousehold = households.save(new Household(
                otherApartment, otherResident, "HK-OTHER-APT", LocalDate.of(2026, 11, 1)));
        jdbc.update("""
                INSERT INTO residents (person_id, household_id, relationship_with_head, residence_status)
                VALUES (?, ?, 'HEAD', 'THUONG_TRU')
                """, otherResident.getId(), otherHousehold.getId());

        mvc.perform(headPost(url, "000000000027", "Other Resident")
                        .param("movedInDate", "2026-11-01")
                        .param("confirmedPersonId", otherResident.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Người được chọn đang cư trú tại một hộ gia đình khác.")));
        assertTrue(households.findByApartmentIdAndStatus(apartmentId, HouseholdStatus.ACTIVE).isEmpty());
    }

    @Test
    void rejectsProfileUpdateWhenApartmentHasNoActiveHousehold() throws Exception {
        mvc.perform(headPost(url + "/profile", "000000000028", "No Household Head"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Căn hộ chưa có hộ gia đình đang hoạt động.")));
    }

    @Test
    void skipsHistoryEntryWhenProfileUpdateMakesNoChanges() throws Exception {
        assignFirst();
        Long firstId = persons.findByNationalId("000000000001").orElseThrow().getId();

        mvc.perform(headPost(url + "/profile", "000000000001", "First Head")
                        .param("expectedHeadPersonId", firstId.toString()))
                .andExpect(redirectedUrl(url));
        assertEquals(1, history.findByHouseholdApartmentIdOrderByChangedAtDescIdDesc(apartmentId).size());
    }

    private void assignFirst() throws Exception {
        mvc.perform(headPost(url, "000000000001", "First Head")
                        .param("movedInDate", "2026-11-01"))
                .andExpect(redirectedUrl(url))
                .andExpect(flash().attribute("successMessage", "Lưu thông tin chủ hộ thành công."));
    }

    private MockHttpServletRequestBuilder headPost(String target, String nationalId, String name) {
        return post(target).with(csrf()).param("headPerson.nationalId", nationalId)
                .param("headPerson.fullName", name).param("headPerson.phone", "0123456789")
                .param("headPerson.email", "");
    }
}
