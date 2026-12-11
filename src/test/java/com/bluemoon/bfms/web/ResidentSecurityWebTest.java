package com.bluemoon.bfms.web;

import jakarta.servlet.MultipartConfigElement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Kiểm tra matcher RBAC của P14 qua Spring Security và H2 cô lập. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ResidentSecurityWebTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private MultipartConfigElement multipartConfig;

    @BeforeEach
    void seedActors() {
        insertActor(701L, "resident_admin", "ROLE_ADMIN");
        insertActor(702L, "resident_accountant", "ROLE_ACCOUNTANT");
        insertActor(703L, "resident_cashier", "ROLE_CASHIER");
    }

    @Test
    @WithAuthenticatedAccount(userId = 701, username = "resident_admin", authorities = "ROLE_ADMIN")
    void adminCanExportPdf() throws Exception {
        mvc.perform(get("/admin/residents/export/pdf"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"))
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString(".pdf")));
    }

    @Test
    @WithAuthenticatedAccount(
            userId = 702,
            username = "resident_accountant",
            authorities = "ROLE_ACCOUNTANT")
    void accountantCanExportExcel() throws Exception {
        mvc.perform(get("/admin/residents/export/excel"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString(".xlsx")));
    }

    @Test
    @WithAuthenticatedAccount(userId = 703, username = "resident_cashier", authorities = "ROLE_CASHIER")
    void cashierCannotAccessResidentRoutes() throws Exception {
        mvc.perform(get("/admin/residents/export/excel"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin/residents/99/documents/100/preview"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin/residents/99/documents/100/download"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithAuthenticatedAccount(userId = 701, username = "resident_admin", authorities = "ROLE_ADMIN")
    void bothDocumentRoutesReachServiceAndRejectMissingDocument() throws Exception {
        mvc.perform(get("/admin/residents/99/documents/100/preview"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/admin/residents/99/documents/100/download"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void servletAllowsFiveMiBFileWithMultipartOverhead() {
        assertEquals(5 * 1024 * 1024L, multipartConfig.getMaxFileSize());
        assertEquals(6 * 1024 * 1024L, multipartConfig.getMaxRequestSize());
    }

    private void insertActor(Long id, String username, String role) {
        String email = username + "@example.test";
        jdbc.update("INSERT INTO persons (full_name, phone, email) VALUES (?, ?, ?)",
                "Test " + username, "0900000000", email);
        Long personId = jdbc.queryForObject(
                "SELECT id FROM persons WHERE email = ?", Long.class, email);
        jdbc.update("""
                INSERT INTO users
                    (id, username, password_hash, person_id, role, failed_attempts, locked_until, is_active)
                VALUES (?, ?, 'test-hash', ?, ?, 0, NULL, TRUE)
                """, id, username, personId, role);
    }
}
