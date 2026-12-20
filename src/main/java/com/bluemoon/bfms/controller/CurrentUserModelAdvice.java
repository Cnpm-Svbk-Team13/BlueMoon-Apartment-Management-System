package com.bluemoon.bfms.controller;

import com.bluemoon.bfms.security.AuthenticatedPrincipal;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Locale;
import java.util.Map;

/**
 * Adds the signed-in user's display information to every server-rendered view.
 */
@ControllerAdvice(annotations = Controller.class)
public class CurrentUserModelAdvice {
    private static final String DEFAULT_DISPLAY_NAME = "Tài khoản";
    private static final String DEFAULT_ROLE_LABEL = "Người dùng hệ thống";
    private static final String DEFAULT_INITIALS = "BM";

    private static final Map<String, String> ROLE_LABELS = Map.of(
            "ROLE_ADMIN", "Quản trị viên",
            "ROLE_ACCOUNTANT", "Kế toán",
            "ROLE_CASHIER", "Thủ quỹ",
            "ROLE_RESIDENT", "Cư dân");

    @ModelAttribute
    public void addCurrentUserAttributes(Model model, Authentication authentication) {
        model.addAttribute("currentUserDisplayName", DEFAULT_DISPLAY_NAME);
        model.addAttribute("currentUserRoleLabel", DEFAULT_ROLE_LABEL);
        model.addAttribute("currentUserInitials", DEFAULT_INITIALS);

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return;
        }

        String displayName = authentication.getPrincipal() instanceof AuthenticatedPrincipal principal
                ? principal.username()
                : authentication.getName();
        if (displayName == null || displayName.isBlank()) {
            return;
        }

        model.addAttribute("currentUserDisplayName", displayName);
        model.addAttribute("currentUserInitials", initialsFor(displayName));
        model.addAttribute("currentUserRoleLabel", authentication.getAuthorities().stream()
                .map(authority -> ROLE_LABELS.get(authority.getAuthority()))
                .filter(label -> label != null)
                .findFirst()
                .orElse(DEFAULT_ROLE_LABEL));
    }

    private String initialsFor(String displayName) {
        String normalizedName = displayName.trim();
        String[] parts = normalizedName.split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) {
            return DEFAULT_INITIALS;
        }
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.ROOT);
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1))
                .toUpperCase(Locale.ROOT);
    }
}
