package com.bluemoon.bfms.web;

import com.bluemoon.bfms.repository.AuditLogRepository;
import jakarta.persistence.EntityManager;
import jakarta.servlet.RequestDispatcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Kiểm tra RBAC và form login ở tầng Spring Security bằng H2.
 *
 * <p>H2 chứng minh hành vi MVC/Security cô lập; PostgreSQL lockout/DDL vẫn
 * cần kiểm tra riêng theo profile nghiệp vụ.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityControllerTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private AuditLogRepository auditLogs;

    @BeforeEach
    void seedAccounts() {
        jdbc.execute("""
                CREATE ALIAS IF NOT EXISTS PG_ADVISORY_XACT_LOCK
                AS 'void lock(int key1, int key2) {}'
                """);
        insertAccount(501L, "admin_test", "ROLE_ADMIN", true);
        insertAccount(502L, "accountant_test", "ROLE_ACCOUNTANT", true);
        insertAccount(503L, "cashier_test", "ROLE_CASHIER", true);
        insertAccount(504L, "inactive_test", "ROLE_ACCOUNTANT", false);
        insertAccount(505L, "resident_test", "ROLE_RESIDENT", true);
    }

    private void insertAccount(Long id, String username, String role, boolean active) {
        String email = username + "@example.test";
        jdbc.update(
                "INSERT INTO persons (full_name, phone, email) VALUES (?, ?, ?)",
                "Test " + username,
                "0900000000",
                email);
        Long personId = jdbc.queryForObject(
                "SELECT id FROM persons WHERE email = ?",
                Long.class,
                email);
        jdbc.update("""
                INSERT INTO users
                    (id, username, password_hash, person_id, role,
                     failed_attempts, locked_until, is_active)
                VALUES (?, ?, ?, ?, ?, 0, NULL, ?)
                """,
                id,
                username,
                new BCryptPasswordEncoder(10).encode("Password@123"),
                personId,
                role,
                active);
    }

    @Test
    void anonymousUserIsRedirectedToLogin() throws Exception {
        mvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test
    @WithAuthenticatedAccount(userId = 502, username = "accountant_test", authorities = "ROLE_ACCOUNTANT")
    void accountantCannotAccessAdminUserRoutes() throws Exception {
        mvc.perform(get("/admin/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void adminCanAccessAdminDashboard() throws Exception {
        mvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/admin/users\"")));
    }

    @Test
    @WithAuthenticatedAccount(userId = 502, username = "accountant_test", authorities = "ROLE_ACCOUNTANT")
    void accountantDoesNotSeeAccountManagementSidebarLink() throws Exception {
        String page = mvc.perform(get("/admin/apartments"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertFalse(page.contains("href=\"/admin/users\""));
    }

    @Test
    @WithAuthenticatedAccount(userId = 502, username = "accountant_test", authorities = "ROLE_ACCOUNTANT")
    void forbiddenErrorUsesVietnameseTemplate() throws Exception {
        mvc.perform(get("/error")
                        .accept(MediaType.TEXT_HTML)
                        .requestAttr(RequestDispatcher.ERROR_STATUS_CODE, HttpStatus.FORBIDDEN.value()))
                .andExpect(status().isForbidden())
                .andExpect(content().string(containsString("Bạn không có quyền truy cập")));
    }

    @Test
    void validLoginCreatesSessionAndRedirectsAdmin() throws Exception {
        mvc.perform(post("/login").with(csrf())
                        .param("username", "admin_test")
                        .param("password", "Password@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"));
    }

    @Test
    void loggedInActorKeepsOriginalIdWhenOldUsernameIsReused() throws Exception {
        var login = mvc.perform(post("/login").with(csrf())
                        .param("username", "admin_test")
                        .param("password", "Password@123"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        assertNotNull(session);

        mvc.perform(post("/admin/users/501").session(session).with(csrf())
                        .param("username", "renamed_admin")
                        .param("fullName", "Test admin_test")
                        .param("email", "admin_test@example.test")
                        .param("phone", "0900000000")
                        .param("role", "ROLE_ADMIN")
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection());

        mvc.perform(post("/admin/users/502").session(session).with(csrf())
                        .param("username", "admin_test")
                        .param("fullName", "Test accountant_test")
                        .param("email", "accountant_test@example.test")
                        .param("phone", "0900000000")
                        .param("role", "ROLE_ADMIN")
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection());

        mvc.perform(post("/admin/users").session(session).with(csrf())
                        .param("username", "audit_probe")
                        .param("fullName", "Audit Probe")
                        .param("email", "audit_probe@example.test")
                        .param("phone", "0901234567")
                        .param("role", "ROLE_ACCOUNTANT")
                        .param("password", "Password@123")
                        .param("confirmPassword", "Password@123"))
                .andExpect(status().is3xxRedirection());

        Long createdUserId = jdbc.queryForObject(
                "SELECT id FROM users WHERE username = 'audit_probe'", Long.class);
        var creationAudit = auditLogs.findAllByEntityNameAndEntityIdOrderByCreatedAtDescIdDesc(
                        "User", createdUserId).stream()
                .filter(audit -> "CREATE_USER".equals(audit.getAction()))
                .findFirst()
                .orElseThrow();
        assertEquals(501L, creationAudit.getUserId());
    }

    @Test
    void invalidLoginUsesGenericFailureRedirect() throws Exception {
        mvc.perform(post("/login").with(csrf())
                        .param("username", "unknown_test")
                        .param("password", "wrong-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
        mvc.perform(post("/login").with(csrf())
                        .param("username", "accountant_test")
                        .param("password", "wrong-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
        mvc.perform(get("/login").param("error", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tên đăng nhập hoặc mật khẩu không chính xác.")));
    }

    @Test
    @WithAuthenticatedAccount(userId = 503, username = "cashier_test", authorities = "ROLE_CASHIER")
    void cashierCanAccessPortal() throws Exception {
        String page = mvc.perform(get("/portal"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertTrue(page.contains("Đổi mật khẩu"));
        assertTrue(page.contains("Đăng xuất"));
        assertEquals(1, page.split("name=\"_csrf\"", -1).length - 1);
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void adminCanCreateAccountAndRedirect() throws Exception {
        mvc.perform(post("/admin/users").with(csrf())
                        .param("username", "new_account")
                        .param("fullName", "Tài Khoản Mới")
                        .param("email", "new_account@example.test")
                        .param("phone", "0901234567")
                        .param("role", "ROLE_ACCOUNTANT")
                        .param("password", "Password@123")
                        .param("confirmPassword", "Password@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void adminCanSetAccountStatusUsingFrontendContract() throws Exception {
        mvc.perform(post("/admin/users/502/deactivate").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));

        mvc.perform(post("/admin/users/502/activate").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));

        mvc.perform(post("/admin/users/502/status").with(csrf())
                        .param("active", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));

        mvc.perform(post("/admin/users/502/status").with(csrf())
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void lastAdminCannotDeactivateOwnAccount() throws Exception {
        var selfDisableError = containsString("Không thể tự vô hiệu hóa");
        mvc.perform(post("/admin/users/501/status").with(csrf()).param("active", "false"))
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attribute("errorMessage", selfDisableError));
        mvc.perform(post("/admin/users/501/deactivate").with(csrf()))
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attribute("errorMessage", selfDisableError));

        assertOwnAdminStatePreserved();
        mvc.perform(get("/admin/users")).andExpect(status().isOk());
    }

    @ParameterizedTest
    @CsvSource({"ROLE_ADMIN, false", "ROLE_ACCOUNTANT, true", "ROLE_CASHIER, true"})
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void adminCannotRemoveOwnAccessThroughEditForm(String role, String active) throws Exception {
        insertAccount(506L, "another_admin", "ROLE_ADMIN", true);

        mvc.perform(post("/admin/users/501").with(csrf())
                        .param("username", "admin_test")
                        .param("fullName", "Tên không được lưu")
                        .param("email", "admin_test@example.test")
                        .param("phone", "0912345678")
                        .param("role", role)
                        .param("active", active))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user-form"))
                .andExpect(model().attribute("errorMessage", containsString("Không thể tự vô hiệu hóa")));

        assertOwnAdminStatePreserved();
        assertEquals("Test admin_test", jdbc.queryForObject("""
                SELECT p.full_name FROM persons p JOIN users u ON u.person_id = p.id WHERE u.id = 501
                """, String.class));
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void adminCanDisableAndDemoteOtherAdminsWhileRemainingActive() throws Exception {
        insertAccount(506L, "admin_to_disable", "ROLE_ADMIN", true);
        insertAccount(507L, "admin_to_demote", "ROLE_ADMIN", true);

        mvc.perform(post("/admin/users/506/status").with(csrf()).param("active", "false"))
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("successMessage"));
        mvc.perform(post("/admin/users/507").with(csrf())
                        .param("username", "admin_to_demote")
                        .param("fullName", "Admin To Demote")
                        .param("email", "admin_to_demote@example.test")
                        .param("phone", "0912345678")
                        .param("role", "ROLE_ACCOUNTANT")
                        .param("active", "true"))
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("successMessage"));

        assertOwnAdminStatePreserved();
        assertFalse(jdbc.queryForObject("SELECT is_active FROM users WHERE id = 506", Boolean.class));
        assertEquals("ROLE_ACCOUNTANT", jdbc.queryForObject("SELECT role FROM users WHERE id = 507", String.class));
    }

    private void assertOwnAdminStatePreserved() {
        entityManager.flush();
        assertTrue(jdbc.queryForObject("SELECT is_active FROM users WHERE id = 501", Boolean.class));
        assertEquals("ROLE_ADMIN", jdbc.queryForObject("SELECT role FROM users WHERE id = 501", String.class));
        assertTrue(auditLogs.findAllByEntityNameAndEntityIdOrderByCreatedAtDescIdDesc("User", 501L).isEmpty());
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void adminCanUpdateAccount() throws Exception {
        mvc.perform(post("/admin/users/502").with(csrf())
                        .param("username", "accountant_test")
                        .param("fullName", "Kế Toán Đã Cập Nhật")
                        .param("email", "accountant_test@example.test")
                        .param("phone", "0912345678")
                        .param("role", "ROLE_ACCOUNTANT")
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void editingWithUncheckedActiveCheckboxDisablesAccount() throws Exception {
        mvc.perform(post("/admin/users/502").with(csrf())
                        .param("username", "accountant_test")
                        .param("fullName", "Kế Toán Đã Cập Nhật")
                        .param("email", "accountant_test@example.test")
                        .param("phone", "0912345678")
                        .param("role", "ROLE_ACCOUNTANT"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));

        entityManager.flush();
        assertFalse(jdbc.queryForObject(
                "SELECT is_active FROM users WHERE id = 502", Boolean.class));
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void adminCanLoadEditFormUsingFrontendModelAttribute() throws Exception {
        mvc.perform(get("/admin/users/502/edit"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("userId", 502L))
                .andExpect(view().name("admin/user-form"));
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void accountCreationRejectsMismatchedPasswords() throws Exception {
        mvc.perform(post("/admin/users").with(csrf())
                        .param("username", "new_account")
                        .param("fullName", "Tài Khoản Mới")
                        .param("email", "new_account@example.test")
                        .param("phone", "0901234567")
                        .param("role", "ROLE_ACCOUNTANT")
                        .param("password", "Password@123")
                        .param("confirmPassword", "Different@123"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user-form"))
                .andExpect(model().attribute("errorMessage", "Hai mật khẩu chưa khớp."));
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void duplicateUsernameAndEmailRenderVietnameseErrors() throws Exception {
        assertDuplicateAccountError("accountant_test", "new_account@example.test",
                "Tên đăng nhập đã được sử dụng.");
        assertDuplicateAccountError("new_account", "accountant_test@example.test",
                "Email đã được sử dụng.");
    }

    private void assertDuplicateAccountError(String username, String email, String message) throws Exception {
        mvc.perform(post("/admin/users").with(csrf())
                        .param("username", username)
                        .param("fullName", "Tài Khoản Mới")
                        .param("email", email)
                        .param("phone", "0901234567")
                        .param("role", "ROLE_ACCOUNTANT")
                        .param("password", "Password@123")
                        .param("confirmPassword", "Password@123"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user-form"))
                .andExpect(content().string(containsString(message)));
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void adminCanResetAccountPassword() throws Exception {
        mvc.perform(post("/admin/users/502/reset-password").with(csrf())
                        .param("newPassword", "Replacement@123")
                        .param("confirmPassword", "Replacement@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void rejectsResetPasswordWhenConfirmPasswordIsMissing() throws Exception {
        mvc.perform(post("/admin/users/502/reset-password").with(csrf())
                        .param("newPassword", "Replacement@123"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/reset-password"))
                .andExpect(content().string(containsString("Vui lòng xác nhận mật khẩu mới.")));

        mvc.perform(post("/login").with(csrf())
                        .param("username", "accountant_test")
                        .param("password", "Replacement@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
        mvc.perform(post("/login").with(csrf())
                        .param("username", "accountant_test")
                        .param("password", "Password@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/apartments"));
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void rejectsResetPasswordWhenConfirmPasswordDoesNotMatch() throws Exception {
        mvc.perform(post("/admin/users/502/reset-password").with(csrf())
                        .param("newPassword", "Replacement@123")
                        .param("confirmPassword", "Different@123"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/reset-password"))
                .andExpect(content().string(containsString("Hai mật khẩu chưa khớp.")));

        mvc.perform(post("/login").with(csrf())
                        .param("username", "accountant_test")
                        .param("password", "Replacement@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
        mvc.perform(post("/login").with(csrf())
                        .param("username", "accountant_test")
                        .param("password", "Password@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/apartments"));
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void usersListShowsResetPasswordLinkForAdmin() throws Exception {
        mvc.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/admin/users/502/reset-password\"")))
                .andExpect(content().string(containsString("Cấp lại mật khẩu")));
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void adminCanOpenResetPasswordPageWithOneCsrfTokenPerForm() throws Exception {
        String page = mvc.perform(get("/admin/users/502/reset-password"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/reset-password"))
                .andExpect(content().string(containsString("accountant_test")))
                .andReturn()
                .getResponse()
                .getContentAsString();

        // 2 form POST trên trang (đăng xuất ở Topbar và cấp lại mật khẩu) -> đúng 1 _csrf cho mỗi form.
        assertEquals(2, page.split("name=\"_csrf\"", -1).length - 1);
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void resetPasswordPageRedirectsWhenAccountDoesNotExist() throws Exception {
        mvc.perform(get("/admin/users/99999/reset-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attribute("errorMessage", "Không tìm thấy tài khoản."));
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void shortResetPasswordRendersVietnameseValidationError() throws Exception {
        mvc.perform(post("/admin/users/502/reset-password").with(csrf())
                        .param("newPassword", "short"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/reset-password"))
                .andExpect(content().string(containsString("Mật khẩu mới phải có từ 8 đến 72 ký tự.")))
                .andExpect(content().string(containsString("accountant_test")));
    }

    @Test
    @WithAuthenticatedAccount(userId = 502, username = "accountant_test", authorities = "ROLE_ACCOUNTANT")
    void accountantCannotOpenResetPasswordPage() throws Exception {
        mvc.perform(get("/admin/users/502/reset-password"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void authenticatedUserCanChangeOwnPassword() throws Exception {
        mvc.perform(post("/admin/users/change-password").with(csrf())
                        .param("currentPassword", "Password@123")
                        .param("newPassword", "Changed@123")
                        .param("confirmPassword", "Changed@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void wrongCurrentPasswordRendersVietnameseError() throws Exception {
        mvc.perform(post("/admin/users/change-password").with(csrf())
                        .param("currentPassword", "wrong-password")
                        .param("newPassword", "Changed@123")
                        .param("confirmPassword", "Changed@123"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/change-password"))
                .andExpect(content().string(containsString("Mật khẩu hiện tại không đúng.")));
    }

    @Test
    @WithAuthenticatedAccount(userId = 503, username = "cashier_test", authorities = "ROLE_CASHIER")
    void cashierCanOpenPasswordChangeRouteFromFrontend() throws Exception {
        mvc.perform(get("/admin/users/change-password"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/change-password"));
    }

    @Test
    void loginPageIsAvailableWithoutAuthentication() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk());
    }

    @Test
    @WithAuthenticatedAccount(userId = 503, username = "cashier_test", authorities = "ROLE_CASHIER")
    void logoutUsesFrontendSuccessParameter() throws Exception {
        mvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    void inactiveAccountCannotLogin() throws Exception {
        mvc.perform(post("/login").with(csrf())
                        .param("username", "inactive_test")
                        .param("password", "Password@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void fifthWrongPasswordLocksAccount() throws Exception {
        for (int attempt = 1; attempt <= 5; attempt++) {
            mvc.perform(post("/login").with(csrf())
                            .param("username", "accountant_test")
                            .param("password", "wrong-password"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login?error"));
        }

        mvc.perform(post("/login").with(csrf())
                        .param("username", "accountant_test")
                        .param("password", "Password@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void adminCanAccessDashboardAliasRouteWithStats() throws Exception {
        mvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(model().attributeExists("totalApartments", "occupiedApartments", "vacantApartments"))
                .andExpect(content().string(containsString("/admin/users/change-password")));
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void adminEditUnknownUserRedirectsWithFlashError() throws Exception {
        mvc.perform(get("/admin/users/99999/edit"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attribute("errorMessage", "Không tìm thấy tài khoản."));
    }

    @Test
    @WithAuthenticatedAccount(userId = 501, username = "admin_test", authorities = "ROLE_ADMIN")
    void adminToggleUnknownUserStatusRedirectsWithFlashError() throws Exception {
        mvc.perform(post("/admin/users/99999/status").with(csrf())
                        .param("active", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attribute("errorMessage", "Không tìm thấy tài khoản."));
    }

    @Test
    void loginPostRequiresCsrfToken() throws Exception {
        mvc.perform(post("/login")
                        .param("username", "admin_test")
                        .param("password", "Password@123"))
                .andExpect(status().isForbidden());
    }

    @Test
    void validLoginRedirectsAccountantToApartments() throws Exception {
        mvc.perform(post("/login").with(csrf())
                        .param("username", "accountant_test")
                        .param("password", "Password@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/apartments"));
    }

    @Test
    void validLoginRedirectsCashierToPayments() throws Exception {
        mvc.perform(post("/login").with(csrf())
                        .param("username", "cashier_test")
                        .param("password", "Password@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cashier/payments"));
    }

    @Test
    @WithAuthenticatedAccount(userId = 503, username = "cashier_test", authorities = "ROLE_CASHIER")
    void rootRedirectsCashierToPayments() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cashier/payments"));
    }

    @Test
    void validLoginRedirectsResidentToPortal() throws Exception {
        mvc.perform(post("/login").with(csrf())
                        .param("username", "resident_test")
                        .param("password", "Password@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/portal"));
    }

    @Test
    @WithAuthenticatedAccount(userId = 505, username = "resident_test", authorities = "ROLE_RESIDENT")
    void residentCanAccessPortalButIsForbiddenFromAdminRoutes() throws Exception {
        mvc.perform(get("/portal"))
                .andExpect(status().isOk())
                .andExpect(view().name("portal/home"));
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("portal/home"));
        mvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin/apartments"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin/users"))
                .andExpect(status().isForbidden());
    }
}
