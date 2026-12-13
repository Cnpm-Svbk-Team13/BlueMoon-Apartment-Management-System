package com.bluemoon.bfms.controller;

import com.bluemoon.bfms.dto.FeeTypeForm;
import com.bluemoon.bfms.model.FeeCategory;
import com.bluemoon.bfms.security.AuthenticatedPrincipal;
import com.bluemoon.bfms.service.ApartmentAccessService;
import com.bluemoon.bfms.service.FeeTypeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Điều phối cấu hình biểu phí bắt buộc cho #P20 / US-005. */
@Controller
@RequestMapping("/admin/fees")
public class FeeTypeController {
    private final FeeTypeService feeTypeService;
    private final ApartmentAccessService accessService;

    public FeeTypeController(FeeTypeService feeTypeService, ApartmentAccessService accessService) {
        this.feeTypeService = feeTypeService;
        this.accessService = accessService;
    }

    @ModelAttribute("feeCategories")
    public FeeCategory[] feeCategories() {
        return FeeCategory.values();
    }

    @GetMapping
    public String list(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            Model model) {
        requireEditor(principal);
        model.addAttribute("feeTypes", feeTypeService.listFeeTypes());
        return "admin/fees";
    }

    @GetMapping("/new")
    public String showCreateForm(
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            Model model) {
        requireEditor(principal);
        model.addAttribute("feeTypeForm", new FeeTypeForm());
        return "admin/fee-form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            Model model) {
        requireEditor(principal);
        model.addAttribute("feeTypeForm", feeTypeService.getFeeTypeForm(id));
        model.addAttribute("feeTypeId", id);
        return "admin/fee-form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("feeTypeForm") FeeTypeForm form,
            BindingResult errors,
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        Long actorId = requireEditor(principal);
        return save(
                errors,
                redirectAttributes,
                "Đã tạo biểu phí.",
                () -> feeTypeService.createFeeType(form, actorId, request.getRemoteAddr()));
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("feeTypeForm") FeeTypeForm form,
            BindingResult errors,
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {
        Long actorId = requireEditor(principal);
        model.addAttribute("feeTypeId", id);
        return save(
                errors,
                redirectAttributes,
                "Đã cập nhật biểu phí.",
                () -> feeTypeService.updateFeeType(id, form, actorId, request.getRemoteAddr()));
    }

    @PostMapping("/{id}/status")
    public String setStatus(
            @PathVariable Long id,
            @RequestParam boolean active,
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        Long actorId = requireEditor(principal);
        try {
            feeTypeService.setActive(id, active, actorId, request.getRemoteAddr());
            redirectAttributes.addFlashAttribute(
                    "successMessage", active ? "Đã bật biểu phí." : "Đã tắt biểu phí.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        } catch (DataAccessException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Không thể cập nhật trạng thái biểu phí. Vui lòng thử lại.");
        }
        return "redirect:/admin/fees";
    }

    private String save(
            BindingResult errors,
            RedirectAttributes redirectAttributes,
            String successMessage,
            Runnable operation) {
        if (errors.hasErrors()) {
            return "admin/fee-form";
        }
        try {
            operation.run();
        } catch (IllegalArgumentException exception) {
            errors.reject("invalid", exception.getMessage());
        } catch (DataAccessException exception) {
            errors.reject("storage", "Không thể lưu biểu phí. Vui lòng thử lại.");
        }
        if (errors.hasErrors()) {
            return "admin/fee-form";
        }
        redirectAttributes.addFlashAttribute("successMessage", successMessage);
        return "redirect:/admin/fees";
    }

    private Long requireEditor(AuthenticatedPrincipal principal) {
        return accessService.requireEditorId(principal == null ? null : principal.userId());
    }
}
