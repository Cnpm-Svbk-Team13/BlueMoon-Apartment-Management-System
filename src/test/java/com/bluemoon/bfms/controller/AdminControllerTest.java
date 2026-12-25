package com.bluemoon.bfms.controller;

import com.bluemoon.bfms.dto.ResetPasswordForm;
import com.bluemoon.bfms.model.UserRole;
import com.bluemoon.bfms.security.AuthenticatedPrincipal;
import com.bluemoon.bfms.service.ApartmentAccessService;
import com.bluemoon.bfms.service.ApartmentService;
import com.bluemoon.bfms.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {
    @Mock
    private UserService userService;

    @Mock
    private ApartmentService apartmentService;

    @Mock
    private ApartmentAccessService accessService;

    @Mock
    private HttpServletRequest request;

    private AdminController controller;
    private final AuthenticatedPrincipal principal = new AuthenticatedPrincipal(501L, "admin_test");

    @BeforeEach
    void setUp() {
        controller = new AdminController(userService, apartmentService, accessService);
        when(accessService.requireAdminId(501L)).thenReturn(501L);
    }

    @Test
    void preservesAccountIdWhenDtoValidationFails() {
        ResetPasswordForm form = new ResetPasswordForm();
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(form, "resetPasswordForm");
        errors.rejectValue("newPassword", "invalid");
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.resetPassword(
                502L, form, errors, principal, request, new RedirectAttributesModelMap(), model);

        assertEquals("admin/reset-password", view);
        assertEquals(502L, model.getAttribute("accountId"));
        assertTrue(errors.hasErrors());
    }

    @Test
    void preservesAccountIdWhenServiceRejectsPasswordReset() {
        ResetPasswordForm form = new ResetPasswordForm();
        form.setNewPassword("valid-password");
        form.setConfirmPassword("valid-password");
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(form, "resetPasswordForm");
        ExtendedModelMap model = new ExtendedModelMap();
        doThrow(new IllegalArgumentException("Không tìm thấy tài khoản."))
                .when(userService).resetPassword(502L, "valid-password", 501L, null);

        String view = controller.resetPassword(
                502L, form, errors, principal, request, new RedirectAttributesModelMap(), model);

        assertEquals("admin/reset-password", view);
        assertEquals(502L, model.getAttribute("accountId"));
        assertTrue(errors.hasErrors());
    }

    @Test
    void rejectsResetPasswordWhenConfirmationDoesNotMatch() {
        ResetPasswordForm form = new ResetPasswordForm();
        form.setNewPassword("Replacement@123");
        form.setConfirmPassword("Different@123");
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(form, "resetPasswordForm");
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.resetPassword(
                502L, form, errors, principal, request, new RedirectAttributesModelMap(), model);

        assertEquals("admin/reset-password", view);
        assertEquals(502L, model.getAttribute("accountId"));
        assertEquals("Hai mật khẩu chưa khớp.", model.getAttribute("errorMessage"));
        assertTrue(errors.hasFieldErrors("confirmPassword"));
        verify(userService, never()).resetPassword(any(), any(), any(), any());
    }

    @Test
    void dashboardLoadsApartmentStatsIntoModel() {
        when(apartmentService.getDashboardStats())
                .thenReturn(new ApartmentService.DashboardStats(7L, 3L, 4L));
        when(userService.getAllUsers(501L)).thenReturn(List.of());
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.dashboard(principal, model);

        assertEquals("admin/dashboard", view);
        assertEquals(7L, model.getAttribute("totalApartments"));
        assertEquals(3L, model.getAttribute("occupiedApartments"));
        assertEquals(4L, model.getAttribute("vacantApartments"));
    }

    @Test
    void editUserRedirectsWithErrorFlashWhenAccountDoesNotExist() {
        when(userService.getUserById(999L, 501L))
                .thenThrow(new IllegalArgumentException("Không tìm thấy tài khoản."));
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        String view = controller.editUser(999L, principal, redirect, new ExtendedModelMap());

        assertEquals("redirect:/admin/users", view);
        assertEquals("Không tìm thấy tài khoản.", redirect.getFlashAttributes().get("errorMessage"));
    }

    @Test
    void setUserStatusRedirectsWithErrorFlashWhenServiceRejects() {
        doThrow(new IllegalArgumentException("Không tìm thấy tài khoản."))
                .when(userService).toggleUserStatus(999L, false, 501L, null);
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        String view = controller.updateUserStatus(999L, false, principal, request, redirect);

        assertEquals("redirect:/admin/users", view);
        assertEquals("Không tìm thấy tài khoản.", redirect.getFlashAttributes().get("errorMessage"));
    }

    @Test
    void resetPasswordPageRedirectsWithErrorFlashWhenAccountDoesNotExist() {
        when(userService.getUserById(999L, 501L))
                .thenThrow(new IllegalArgumentException("Không tìm thấy tài khoản."));
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        String view = controller.resetPasswordPage(999L, principal, redirect, new ExtendedModelMap());

        assertEquals("redirect:/admin/users", view);
        assertEquals("Không tìm thấy tài khoản.", redirect.getFlashAttributes().get("errorMessage"));
    }

    @Test
    void resetPasswordPageLoadsTargetUserWhenAccountExists() {
        UserService.UserSummary summary = new UserService.UserSummary(
                502L, "accountant_test", "Kế Toán Mẫu", "kt@example.test", "0901234567",
                UserRole.ROLE_ACCOUNTANT, true);
        when(userService.getUserById(502L, 501L)).thenReturn(summary);
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.resetPasswordPage(502L, principal, new RedirectAttributesModelMap(), model);

        assertEquals("admin/reset-password", view);
        assertEquals(502L, model.getAttribute("accountId"));
        assertEquals(summary, model.getAttribute("targetUser"));
        assertTrue(model.getAttribute("resetPasswordForm") instanceof ResetPasswordForm);
    }
}
