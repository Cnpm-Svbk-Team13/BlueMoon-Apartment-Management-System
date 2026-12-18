package com.bluemoon.bfms.web;

import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.AuditLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;

/** Exercises BE-02, US-001 AC 1-2 and NFR-02 through MVC, Thymeleaf and H2. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@WithAuthenticatedAccount(userId = 7, username = "son", authorities = "ROLE_ADMIN")
class ApartmentControllerTest {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private ApartmentRepository apartments;
    @Autowired
    private AuditLogRepository audits;

    @BeforeEach
    void seedActors() {
        // Tạo hồ sơ và tài khoản giả theo đúng cấu trúc entity/schema hiện hành.
        insertActor(7L, "son", "ROLE_ADMIN", true);
        insertActor(8L, "accountant", "ROLE_ACCOUNTANT", true);
        insertActor(9L, "cashier", "ROLE_CASHIER", true);
        insertActor(10L, "disabled", "ROLE_ADMIN", false);
    }

    private void insertActor(Long userId, String username, String role, boolean active) {
        String email = username + "@example.test";
        jdbc.update("INSERT INTO persons (full_name, phone, email) VALUES (?, ?, ?)",
                "Test " + username, "0900000000", email);
        Long personId = jdbc.queryForObject(
                "SELECT id FROM persons WHERE email = ?", Long.class, email);
        jdbc.update("""
                INSERT INTO users
                    (id, username, password_hash, person_id, role, failed_attempts, locked_until, is_active)
                VALUES (?, ?, 'test-hash', ?, ?, 0, NULL, ?)
                """, userId, username, personId, role, active);
    }

    private MockHttpServletRequestBuilder creation(String room, String area, String type) {
        return post("/admin/apartments").with(csrf())
                .param("roomNumber", room).param("floorNumber", "6")
                .param("areaSqm", area).param("apartmentType", type);
    }

    @Test
    void rendersSelectAndCsrfToken() throws Exception {
        mvc.perform(get("/admin/apartments/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<select")))
                .andExpect(content().string(containsString("RESIDENTIAL")))
                .andExpect(content().string(containsString("name=\"_csrf\"")));
    }

    @Test
    void createsApartmentAndAuditAndRedirectsAfterPost() throws Exception {
        mvc.perform(creation(" web0601 ", "75.50", "RESIDENTIAL")
                        .param("currentUserId", "999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/apartments"))
                .andExpect(flash().attribute("successMessage", "Tạo căn hộ thành công."));
        var apartment = apartments.findByRoomNumber("WEB0601").orElseThrow();
        var audit = audits.findAll().stream()
                .filter(record -> apartment.getId().equals(record.getEntityId())).findFirst().orElseThrow();
        assertEquals(7L, audit.getUserId());
        assertEquals("CREATE", audit.getAction());
        assertEquals("Apartment", audit.getEntityName());
        assertEquals(1, audits.findAllByUser_IdOrderByCreatedAtDescIdDesc(7L).size());
        assertEquals(audit.getId(), audits
                .findAllByEntityNameAndEntityIdOrderByCreatedAtDescIdDesc("Apartment", apartment.getId())
                .getFirst().getId());
    }

    @Test
    void reportsDuplicateOnRoomFieldAndKeepsInput() throws Exception {
        mvc.perform(creation("WEB0602", "75.50", "RESIDENTIAL"))
                .andExpect(status().is3xxRedirection());
        long auditCount = audits.count();
        mvc.perform(creation("web0602", "80.50", "COMMERCIAL"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("apartmentForm", "roomNumber"))
                .andExpect(content().string(containsString("Mã căn hộ đã tồn tại.")))
                .andExpect(content().string(containsString("80.50")));
        assertEquals(auditCount, audits.count());
    }

    @Test
    void rejectsZeroAreaAndInvalidEnum() throws Exception {
        mvc.perform(creation("WEB-BAD", "0", "INVALID"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("apartmentForm", "areaSqm", "apartmentType"));
        assertFalse(apartments.existsByRoomNumber("WEB-BAD"));
    }

    @Test
    void rejectsExcessivePrecisionAndOutOfRangeFloor() throws Exception {
        mvc.perform(post("/admin/apartments").with(csrf())
                        .param("roomNumber", "WEB-BAD").param("areaSqm", "99999999999.123")
                        .param("apartmentType", "RESIDENTIAL").param("floorNumber", "31"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("apartmentForm", "areaSqm", "floorNumber"));
        assertFalse(apartments.existsByRoomNumber("WEB-BAD"));
    }

    @Test
    @WithAuthenticatedAccount(userId = 8, username = "accountant", authorities = "ROLE_ACCOUNTANT")
    void permitsActiveAccountant() throws Exception {
        mvc.perform(creation("ACCOUNTANT-TEST", "75.50", "KIOT"))
                .andExpect(status().is3xxRedirection());
        assertTrue(apartments.existsByRoomNumber("ACCOUNTANT-TEST"));
    }

    @Test
    @WithAuthenticatedAccount(userId = 9, username = "cashier", authorities = "ROLE_ADMIN")
    void checksDatabaseRoleEvenWhenPrincipalClaimsAdmin() throws Exception {
        mvc.perform(creation("FORBIDDEN-TEST", "75.50", "RESIDENTIAL"))
                .andExpect(status().isForbidden());
        assertFalse(apartments.existsByRoomNumber("FORBIDDEN-TEST"));
    }

    @Test
    @WithAuthenticatedAccount(userId = 10, username = "disabled", authorities = "ROLE_ADMIN")
    void rejectsDisabledAccount() throws Exception {
        mvc.perform(get("/admin/apartments/new")).andExpect(status().isForbidden());
    }

    @Test
    void requiresCsrfForCreation() throws Exception {
        mvc.perform(post("/admin/apartments")).andExpect(status().isForbidden());
    }

    @Test
    void listsByFloorAndRejectsInvalidFilter() throws Exception {
        mvc.perform(creation("FLOOR-SIX", "75.50", "KIOT")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/admin/apartments").param("floor", "6"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("FLOOR-SIX")));
        mvc.perform(get("/admin/apartments"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("FLOOR-SIX")));
        mvc.perform(get("/admin/apartments").param("floor", "31")).andExpect(status().isBadRequest());
    }

    @Test
    void editsWithoutChangingRoomNumberAndWritesAudit() throws Exception {
        mvc.perform(creation("EDIT-SIX", "75.50", "KIOT")).andExpect(status().is3xxRedirection());
        Long id = apartments.findByRoomNumber("EDIT-SIX").orElseThrow().getId();
        mvc.perform(get("/admin/apartments/{id}/edit", id))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chỉnh sửa căn hộ")));
        mvc.perform(post("/admin/apartments/{id}", id).with(csrf())
                        .param("roomNumber", "EDIT-SIX").param("floorNumber", "6")
                        .param("areaSqm", "80.00").param("apartmentType", "KIOT")
                        .param("status", "OCCUPIED").param("description", "Updated details"))
                .andExpect(redirectedUrl("/admin/apartments"))
                .andExpect(flash().attribute("successMessage", "Cập nhật căn hộ thành công."));
        assertEquals("OCCUPIED", apartments.findById(id).orElseThrow().getStatus().name());
        assertTrue(audits.findAll().stream().anyMatch(log ->
                id.equals(log.getEntityId()) && "UPDATE".equals(log.getAction())));
        mvc.perform(get("/admin/apartments/{id}/edit", -1)).andExpect(status().isNotFound());
    }

    @Test
    void blocksRenamingAnApartmentToAnotherRoomNumber() throws Exception {
        mvc.perform(creation("EDIT-ONE", "75.50", "KIOT")).andExpect(status().is3xxRedirection());
        mvc.perform(creation("EDIT-TWO", "75.50", "KIOT")).andExpect(status().is3xxRedirection());
        Long id = apartments.findByRoomNumber("EDIT-ONE").orElseThrow().getId();
        mvc.perform(post("/admin/apartments/{id}", id).with(csrf())
                        .param("roomNumber", "edit-two").param("floorNumber", "6")
                        .param("areaSqm", "80.00").param("apartmentType", "KIOT"))
                .andExpect(model().attributeHasFieldErrors("apartmentForm", "roomNumber"));
        assertEquals("EDIT-ONE", apartments.findById(id).orElseThrow().getRoomNumber());
    }
}
