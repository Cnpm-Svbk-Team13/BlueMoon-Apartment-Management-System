package com.bluemoon.bfms.controller;

import com.bluemoon.bfms.dto.ResidenceStatusChangeForm;
import com.bluemoon.bfms.dto.ResidentFilterForm;
import com.bluemoon.bfms.dto.ResidentForm;
import com.bluemoon.bfms.model.DocumentType;
import com.bluemoon.bfms.model.Gender;
import com.bluemoon.bfms.model.RelationshipWithHead;
import com.bluemoon.bfms.model.ResidenceStatus;
import com.bluemoon.bfms.security.AuthenticatedPrincipal;
import com.bluemoon.bfms.service.ApartmentAccessService;
import com.bluemoon.bfms.service.ApartmentService;
import com.bluemoon.bfms.service.ResidentDocumentService;
import com.bluemoon.bfms.service.ResidentReportService;
import com.bluemoon.bfms.service.ResidentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Điều phối màn hình quản lý nhân khẩu và tải báo cáo hành chính US-002–US-004.
 *
 * <p>Spring Security chặn URL theo vai trò trước khi vào Controller. Controller
 * lấy ID ổn định từ {@link AuthenticatedPrincipal}; Service kiểm tra lại tài
 * khoản đang hoạt động và giữ toàn bộ nghiệp vụ/ghi audit.</p>
 */
@Controller
@RequestMapping("/admin/residents")
public class ResidentController {
    private static final DateTimeFormatter FILE_DATE = DateTimeFormatter.BASIC_ISO_DATE;

    private final ResidentService residentService;
    private final ResidentDocumentService documentService;
    private final ResidentReportService reportService;
    private final ApartmentService apartmentService;
    private final ApartmentAccessService accessService;

    /**
     * Tạo controller với các Service quản lý cư dân, báo cáo, căn hộ và quyền truy cập.
     *
     * @param residentService nghiệp vụ nhân khẩu
     * @param documentService nghiệp vụ tệp đính kèm
     * @param reportService nghiệp vụ xuất Excel/PDF
     * @param apartmentService nguồn danh sách căn hộ cho form
     * @param accessService kiểm tra tài khoản ADMIN/ACCOUNTANT đang hoạt động
     */
    public ResidentController(
            ResidentService residentService,
            ResidentDocumentService documentService,
            ResidentReportService reportService,
            ApartmentService apartmentService,
            ApartmentAccessService accessService) {
        this.residentService = residentService;
        this.documentService = documentService;
        this.reportService = reportService;
        this.apartmentService = apartmentService;
        this.accessService = accessService;
    }

    @ModelAttribute("residenceStatuses")
    public ResidenceStatus[] residenceStatuses() {
        return ResidenceStatus.values();
    }

    @ModelAttribute("relationships")
    public RelationshipWithHead[] relationships() {
        return RelationshipWithHead.values();
    }

    @ModelAttribute("genders")
    public Gender[] genders() {
        return Gender.values();
    }

    @ModelAttribute("documentTypes")
    public DocumentType[] documentTypes() {
        return DocumentType.values();
    }

    /** Hiển thị danh sách nhân khẩu theo bộ lọc đã xác thực. */
    @GetMapping
    public String list(
            @Valid @ModelAttribute("filter") ResidentFilterForm filter,
            BindingResult errors,
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            Model model) {
        requireEditor(principal);
        if (errors.hasErrors()) {
            model.addAttribute("residents", List.of());
            return "admin/residents";
        }
        try {
            model.addAttribute("residents", residentService.getResidents(filter));
        } catch (IllegalArgumentException exception) {
            errors.reject("invalidFilter", exception.getMessage());
            model.addAttribute("residents", List.of());
        }
        return "admin/residents";
    }

    /** Trả báo cáo nhân khẩu Excel với cùng bộ lọc đang hiển thị. */
    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportExcel(
            @Valid @ModelAttribute ResidentFilterForm filter,
            BindingResult errors,
            @AuthenticationPrincipal AuthenticatedPrincipal principal) {
        requireEditor(principal);
        rejectInvalidExport(errors);
        return downloadableReport(
                reportService.exportExcel(filter),
                "bao-cao-nhan-khau-" + LocalDate.now().format(FILE_DATE) + ".xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }

    /** Trả báo cáo nhân khẩu PDF tiếng Việt với cùng bộ lọc đang hiển thị. */
    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportPdf(
            @Valid @ModelAttribute ResidentFilterForm filter,
            BindingResult errors,
            @AuthenticationPrincipal AuthenticatedPrincipal principal) {
        requireEditor(principal);
        rejectInvalidExport(errors);
        return downloadableReport(
                reportService.exportPdf(filter),
                "bao-cao-nhan-khau-" + LocalDate.now().format(FILE_DATE) + ".pdf",
                MediaType.APPLICATION_PDF_VALUE);
    }

    /** Hiển thị form thêm nhân khẩu, tùy chọn chọn sẵn căn hộ. */
    @GetMapping("/new")
    public String showCreateForm(
            @RequestParam(required = false) Long apartmentId,
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            Model model) {
        requireEditor(principal);
        ResidentForm form = new ResidentForm();
        form.setApartmentId(apartmentId);
        model.addAttribute("residentForm", form);
        populateFormReferences(model, null);
        return "admin/resident-form";
    }

    /** Tạo nhân khẩu sau khi DTO vượt qua Bean Validation. */
    @PostMapping
    public String create(
            @Valid @ModelAttribute("residentForm") ResidentForm form,
            BindingResult errors,
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {
        Long actorId = requireEditor(principal);
        if (!errors.hasErrors()) {
            try {
                residentService.createResident(form, actorId, request.getRemoteAddr());
                redirectAttributes.addFlashAttribute("successMessage", "Đã thêm nhân khẩu.");
                return "redirect:/admin/residents";
            } catch (IllegalArgumentException exception) {
                errors.reject("invalidResident", exception.getMessage());
            }
        }
        populateFormReferences(model, null);
        return "admin/resident-form";
    }

    /** Hiển thị form chỉnh sửa và danh sách giấy tờ của nhân khẩu. */
    @GetMapping("/{id}/edit")
    public String showEditForm(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            Model model) {
        requireEditor(principal);
        ResidentForm form = residentService.getResidentFormForEdit(id);
        model.addAttribute("residentForm", form);
        populateEditReferences(model, id, form.getApartmentId());
        return "admin/resident-form";
    }

    /** Cập nhật hồ sơ nhân khẩu sau khi DTO vượt qua Bean Validation. */
    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("residentForm") ResidentForm form,
            BindingResult errors,
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {
        Long actorId = requireEditor(principal);
        if (!errors.hasErrors()) {
            try {
                residentService.updateResident(id, form, actorId, request.getRemoteAddr());
                redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật nhân khẩu.");
                return "redirect:/admin/residents/" + id + "/edit";
            } catch (IllegalArgumentException exception) {
                errors.reject("invalidResident", exception.getMessage());
            }
        }
        // Khi POST lỗi, lấy căn hộ hiện tại từ hồ sơ thay vì tin apartmentId gửi lên.
        populateEditReferences(model, id, residentService.getResidentFormForEdit(id).getApartmentId());
        return "admin/resident-form";
    }

    /** Đổi trạng thái cư trú và khoảng ngày theo Luật Cư trú 2020. */
    @PostMapping("/{id}/status")
    public String changeStatus(
            @PathVariable Long id,
            @Valid @ModelAttribute("residenceStatusChangeForm") ResidenceStatusChangeForm form,
            BindingResult errors,
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {
        Long actorId = requireEditor(principal);
        if (!errors.hasErrors()) {
            try {
                residentService.changeResidenceStatus(id, form, actorId, request.getRemoteAddr());
                redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật trạng thái cư trú.");
                return "redirect:/admin/residents/" + id + "/edit";
            } catch (IllegalArgumentException exception) {
                errors.reject("invalidStatus", exception.getMessage());
            }
        }
        ResidentForm residentForm = residentService.getResidentFormForEdit(id);
        model.addAttribute("residentForm", residentForm);
        populateEditReferences(model, id, residentForm.getApartmentId());
        return "admin/resident-form";
    }

    /** Tải giấy tờ ảnh/PDF hợp lệ lên hồ sơ nhân khẩu. */
    @PostMapping("/{id}/documents")
    public String uploadDocument(
            @PathVariable Long id,
            @RequestParam DocumentType documentType,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal AuthenticatedPrincipal principal,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        Long actorId = requireEditor(principal);
        try {
            documentService.uploadDocument(id, documentType, file, actorId, request.getRemoteAddr());
            redirectAttributes.addFlashAttribute("successMessage", "Đã tải giấy tờ lên hồ sơ.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/admin/residents/" + id + "/edit";
    }

    /** Tải giấy tờ thuộc đúng hồ sơ nhân khẩu, không nhận đường dẫn từ client. */
    @GetMapping({"/{id}/documents/{documentId}", "/{id}/documents/{documentId}/download"})
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long id,
            @PathVariable Long documentId,
            @AuthenticationPrincipal AuthenticatedPrincipal principal) {
        return serveDocument(id, documentId, principal, ContentDisposition.attachment());
    }

    /** Xem trước giấy tờ thuộc hồ sơ nhân khẩu. */
    @GetMapping("/{id}/documents/{documentId}/preview")
    public ResponseEntity<Resource> previewDocument(
            @PathVariable Long id,
            @PathVariable Long documentId,
            @AuthenticationPrincipal AuthenticatedPrincipal principal) {
        return serveDocument(id, documentId, principal, ContentDisposition.inline());
    }

    private ResponseEntity<Resource> serveDocument(Long id, Long documentId,
            AuthenticatedPrincipal principal, ContentDisposition.Builder dispositionBuilder) {
        requireEditor(principal);
        ResidentDocumentService.LoadedDocument loaded = documentService.loadDocument(id, documentId);
        ContentDisposition disposition = dispositionBuilder
                .filename(loaded.originalFilename(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(loaded.contentType()))
                .contentLength(loaded.fileSizeBytes())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(loaded.resource());
    }

    private Long requireEditor(AuthenticatedPrincipal principal) {
        return accessService.requireEditorId(principal == null ? null : principal.userId());
    }

    private void populateEditReferences(Model model, Long residentId, Long apartmentId) {
        model.addAttribute("apartment", apartmentService.getApartmentForEdit(apartmentId));
        populateFormReferences(model, residentId);
    }

    private void populateFormReferences(Model model, Long residentId) {
        model.addAttribute("apartments", apartmentService.listApartments(null));
        model.addAttribute("residentId", residentId);
        model.addAttribute("documents", residentId == null
                ? List.of() : documentService.getDocuments(residentId));
        if (!model.containsAttribute("residenceStatusChangeForm")) {
            model.addAttribute("residenceStatusChangeForm", new ResidenceStatusChangeForm());
        }
    }

    private static void rejectInvalidExport(BindingResult errors) {
        if (errors.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bộ lọc báo cáo không hợp lệ.");
        }
    }

    private static ResponseEntity<byte[]> downloadableReport(byte[] content, String filename, String mediaType) {
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(filename, StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(mediaType))
                .contentLength(content.length)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(content);
    }
}
