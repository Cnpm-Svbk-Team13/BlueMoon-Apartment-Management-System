package com.bluemoon.bfms.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.multipart.MultipartResolver;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.FlashMapManager;
import org.springframework.web.util.WebUtils;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Xử lý lỗi vượt dung lượng trước khi Spring Security đọc CSRF từ form multipart. */
public class ResidentUploadLimitFilter extends OncePerRequestFilter {
    private static final Pattern UPLOAD_PATH = Pattern.compile("/admin/residents/([0-9]+)/documents");

    private final MultipartResolver multipartResolver;
    private final FlashMapManager flashMapManager;

    public ResidentUploadLimitFilter(MultipartResolver multipartResolver, FlashMapManager flashMapManager) {
        this.multipartResolver = multipartResolver;
        this.flashMapManager = flashMapManager;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        Matcher upload = UPLOAD_PATH.matcher(path);
        if (!"POST".equals(request.getMethod()) || !upload.matches()
                || !multipartResolver.isMultipart(request) || !hasResidentEditorRole()
                || WebUtils.getNativeRequest(request, MultipartHttpServletRequest.class) != null) {
            chain.doFilter(request, response);
            return;
        }

        MultipartHttpServletRequest multipartRequest;
        try {
            multipartRequest = multipartResolver.resolveMultipart(request);
        } catch (MaxUploadSizeExceededException exception) {
            String editPath = request.getContextPath() + "/admin/residents/" + upload.group(1) + "/edit";
            FlashMap flash = new FlashMap();
            flash.setTargetRequestPath(editPath);
            flash.put("errorMessage", "Dung lượng tệp vượt quá giới hạn tối đa 5 MB.");
            flashMapManager.saveOutputFlashMap(flash, request, response);
            response.sendRedirect(editPath);
            return;
        } catch (MultipartException exception) {
            chain.doFilter(request, response);
            return;
        }

        try {
            chain.doFilter(multipartRequest, response);
        } finally {
            multipartResolver.cleanupMultipart(multipartRequest);
        }
    }

    private static boolean hasResidentEditorRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated()
                && authentication.getAuthorities().stream().anyMatch(authority ->
                        "ROLE_ADMIN".equals(authority.getAuthority())
                                || "ROLE_ACCOUNTANT".equals(authority.getAuthority()));
    }
}
