package com.bluemoon.bfms.controller;

import com.bluemoon.bfms.security.AuthenticatedPrincipal;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.ui.ExtendedModelMap;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CurrentUserModelAdviceTest {
    private final CurrentUserModelAdvice advice = new CurrentUserModelAdvice();

    @Test
    void addsUsernameRoleAndInitialsForAuthenticatedUser() {
        ExtendedModelMap model = new ExtendedModelMap();
        var authentication = UsernamePasswordAuthenticationToken.authenticated(
                new AuthenticatedPrincipal(1L, "admin"),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        advice.addCurrentUserAttributes(model, authentication);

        assertEquals("admin", model.getAttribute("currentUserDisplayName"));
        assertEquals("Quản trị viên", model.getAttribute("currentUserRoleLabel"));
        assertEquals("AD", model.getAttribute("currentUserInitials"));
    }

    @Test
    void derivesInitialsFromFirstAndLastWordsOfDisplayName() {
        ExtendedModelMap model = new ExtendedModelMap();
        var authentication = UsernamePasswordAuthenticationToken.authenticated(
                new AuthenticatedPrincipal(2L, "Nguyễn Xuân Sơn"),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_ACCOUNTANT")));

        advice.addCurrentUserAttributes(model, authentication);

        assertEquals("Nguyễn Xuân Sơn", model.getAttribute("currentUserDisplayName"));
        assertEquals("Kế toán", model.getAttribute("currentUserRoleLabel"));
        assertEquals("NS", model.getAttribute("currentUserInitials"));
    }

    @Test
    void keepsFallbackAttributesForAnonymousUser() {
        ExtendedModelMap model = new ExtendedModelMap();
        var authentication = new AnonymousAuthenticationToken(
                "test-key", "anonymousUser", List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS")));

        advice.addCurrentUserAttributes(model, authentication);

        assertEquals("Tài khoản", model.getAttribute("currentUserDisplayName"));
        assertEquals("Người dùng hệ thống", model.getAttribute("currentUserRoleLabel"));
        assertEquals("BM", model.getAttribute("currentUserInitials"));
    }
}
