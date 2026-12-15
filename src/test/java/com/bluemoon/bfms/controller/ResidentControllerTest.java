package com.bluemoon.bfms.controller;

import com.bluemoon.bfms.dto.ApartmentForm;
import com.bluemoon.bfms.dto.ResidentFilterForm;
import com.bluemoon.bfms.dto.ResidenceStatusChangeForm;
import com.bluemoon.bfms.dto.ResidentForm;
import com.bluemoon.bfms.model.DocumentType;
import com.bluemoon.bfms.model.ResidenceStatus;
import com.bluemoon.bfms.security.AuthenticatedPrincipal;
import com.bluemoon.bfms.service.ApartmentAccessService;
import com.bluemoon.bfms.service.ApartmentService;
import com.bluemoon.bfms.service.ResidentDocumentService;
import com.bluemoon.bfms.service.ResidentReportService;
import com.bluemoon.bfms.service.ResidentService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Kiểm thử đơn vị Mockito cho {@link ResidentController} (US-002, US-003,
 * US-004, NFR-02, BE-S2-04, #P17/QA-S2-01).
 */
@ExtendWith(MockitoExtension.class)
class ResidentControllerTest {
    @Mock
    private ResidentService residentService;
    @Mock
    private ResidentDocumentService documentService;
    @Mock
    private ResidentReportService reportService;
    @Mock
    private ApartmentService apartmentService;
    @Mock
    private ApartmentAccessService accessService;
    @Mock
    private HttpServletRequest request;

    private ResidentController controller;
    private final AuthenticatedPrincipal principal = new AuthenticatedPrincipal(501L, "admin_test");

    @BeforeEach
    void setUp() {
        controller = new ResidentController(
                residentService, documentService, reportService, apartmentService, accessService);
        when(accessService.requireEditorId(501L)).thenReturn(501L);
    }

    @Test
    void listDelegatesValidatedFilterToService() {
        ResidentFilterForm filter = new ResidentFilterForm();
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(filter, "residentFilterForm");
        ExtendedModelMap model = new ExtendedModelMap();
        when(residentService.getResidents(filter)).thenReturn(List.of());

        String view = controller.list(filter, errors, principal, model);

        assertEquals("admin/residents", view);
        assertEquals(List.of(), model.getAttribute("residents"));
        verify(residentService).getResidents(filter);
    }

    @Test
    void invalidListFilterDoesNotCallService() {
        ResidentFilterForm filter = new ResidentFilterForm();
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(filter, "residentFilterForm");
        errors.rejectValue("minFloor", "invalid");

        String view = controller.list(filter, errors, principal, new ExtendedModelMap());

        assertEquals("admin/residents", view);
        verify(residentService, never()).getResidents(filter);
    }

    @Test
    void excelDownloadReturnsRequiredHeadersAndPayload() {
        ResidentFilterForm filter = new ResidentFilterForm();
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(filter, "residentFilterForm");
        byte[] content = {1, 2, 3};
        when(reportService.exportExcel(filter)).thenReturn(content);

        var response = controller.exportExcel(filter, errors, principal);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
                response.getHeaders().getContentType());
        assertTrue(response.getHeaders().getFirst("Content-Disposition").contains(".xlsx"));
        assertArrayEquals(content, response.getBody());
    }

    @Test
    void invalidExportReturnsBadRequestBeforeReportService() {
        ResidentFilterForm filter = new ResidentFilterForm();
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(filter, "residentFilterForm");
        errors.rejectValue("maxFloor", "invalid");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.exportPdf(filter, errors, principal));

        assertEquals(400, exception.getStatusCode().value());
        verify(reportService, never()).exportPdf(filter);
    }

    @Test
    void createFormSelectsApartmentAndLoadsReferences() {
        when(apartmentService.listApartments(null)).thenReturn(List.of());
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.showCreateForm(44L, principal, model);

        assertEquals("admin/resident-form", view);
        ResidentForm form = (ResidentForm) model.getAttribute("residentForm");
        assertEquals(44L, form.getApartmentId());
        assertEquals(List.of(), model.getAttribute("apartments"));
        assertEquals(List.of(), model.getAttribute("documents"));
    }

    @Test
    void createsResidentAndUsesAuthenticatedActor() {
        ResidentForm form = new ResidentForm();
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(form, "residentForm");
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");

        String view = controller.create(
                form, errors, principal, request, new ExtendedModelMap(), redirect);

        assertEquals("redirect:/admin/residents", view);
        assertEquals("Đã thêm nhân khẩu.", redirect.getFlashAttributes().get("successMessage"));
        verify(residentService).createResident(form, 501L, "127.0.0.1");
    }

    @Test
    void editFormIncludesApartmentFromResidentProfile() {
        ResidentForm form = new ResidentForm();
        form.setApartmentId(44L);
        ApartmentForm apartment = new ApartmentForm();
        apartment.setRoomNumber("P.1204");
        apartment.setFloorNumber(12);
        when(residentService.getResidentFormForEdit(77L)).thenReturn(form);
        when(apartmentService.getApartmentForEdit(44L)).thenReturn(apartment);
        ExtendedModelMap model = new ExtendedModelMap();

        assertEquals("admin/resident-form", controller.showEditForm(77L, principal, model));
        assertEquals(apartment, model.getAttribute("apartment"));
    }

    @Test
    void updateKeepsFormAndDocumentsWhenServiceRejects() {
        ResidentForm form = new ResidentForm();
        form.setApartmentId(999L);
        ResidentForm storedForm = new ResidentForm();
        storedForm.setApartmentId(44L);
        ApartmentForm apartment = new ApartmentForm();
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(form, "residentForm");
        when(residentService.getResidentFormForEdit(77L)).thenReturn(storedForm);
        when(apartmentService.getApartmentForEdit(44L)).thenReturn(apartment);
        when(apartmentService.listApartments(null)).thenReturn(List.of());
        when(documentService.getDocuments(77L)).thenReturn(List.of());
        doThrow(new IllegalArgumentException("CCCD đã tồn tại."))
                .when(residentService).updateResident(77L, form, 501L, null);
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.update(
                77L, form, errors, principal, request, model, new RedirectAttributesModelMap());

        assertEquals("admin/resident-form", view);
        assertTrue(errors.hasErrors());
        assertEquals(77L, model.getAttribute("residentId"));
        assertEquals(apartment, model.getAttribute("apartment"));
    }

    @Test
    void changesResidenceStatusAndRedirectsToEdit() {
        ResidenceStatusChangeForm form = new ResidenceStatusChangeForm();
        form.setResidenceStatus(ResidenceStatus.THUONG_TRU);
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(form, "residenceStatusChangeForm");
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");

        String view = controller.changeStatus(
                88L, form, errors, principal, request, new ExtendedModelMap(), redirect);

        assertEquals("redirect:/admin/residents/88/edit", view);
        assertEquals("Đã cập nhật trạng thái cư trú.",
                redirect.getFlashAttributes().get("successMessage"));
        verify(residentService).changeResidenceStatus(88L, form, 501L, "127.0.0.1");
    }

    @Test
    void uploadFailureReturnsFlashErrorWithoutLosingResidentRoute() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "fake.pdf", "application/pdf", new byte[]{1});
        doThrow(new IllegalArgumentException("Nội dung tệp không hợp lệ."))
                .when(documentService).uploadDocument(99L, DocumentType.OTHER, file, 501L, null);
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        String view = controller.uploadDocument(
                99L, DocumentType.OTHER, file, principal, request, redirect);

        assertEquals("redirect:/admin/residents/99/edit", view);
        assertEquals("Nội dung tệp không hợp lệ.", redirect.getFlashAttributes().get("errorMessage"));
    }

    @Test
    void downloadsOnlyDocumentReturnedByDocumentService() {
        ByteArrayResource resource = new ByteArrayResource(new byte[]{1, 2, 3});
        when(documentService.loadDocument(99L, 100L)).thenReturn(
                new ResidentDocumentService.LoadedDocument(
                        resource, "giay-to.pdf", "application/pdf", 3L));

        var response = controller.downloadDocument(99L, 100L, principal);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(MediaType.APPLICATION_PDF, response.getHeaders().getContentType());
        assertEquals(3L, response.getHeaders().getContentLength());
        assertTrue(response.getHeaders().getFirst("Content-Disposition").contains("giay-to.pdf"));
        assertTrue(response.getHeaders().getContentDisposition().isAttachment());
        assertEquals(resource, response.getBody());
    }

    @Test
    void previewsMatchingDocumentInline() {
        ByteArrayResource resource = new ByteArrayResource(new byte[]{1, 2, 3});
        when(documentService.loadDocument(99L, 100L)).thenReturn(
                new ResidentDocumentService.LoadedDocument(resource, "giay-to.pdf", "application/pdf", 3L));

        var response = controller.previewDocument(99L, 100L, principal);

        assertTrue(response.getHeaders().getContentDisposition().isInline());
        assertEquals("giay-to.pdf", response.getHeaders().getContentDisposition().getFilename());
        assertEquals(MediaType.APPLICATION_PDF, response.getHeaders().getContentType());
        assertEquals(resource, response.getBody());
    }

    @Test
    void pdfDownloadReturnsRequiredHeadersAndPayload() {
        ResidentFilterForm filter = new ResidentFilterForm();
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(filter, "residentFilterForm");
        byte[] content = "%PDF-1.4".getBytes();
        when(reportService.exportPdf(filter)).thenReturn(content);

        var response = controller.exportPdf(filter, errors, principal);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(MediaType.APPLICATION_PDF, response.getHeaders().getContentType());
        assertTrue(response.getHeaders().getFirst("Content-Disposition").contains(".pdf"));
        assertArrayEquals(content, response.getBody());
        verify(reportService).exportPdf(filter);
    }

    @Test
    void uploadSuccessRedirectsWithFlashSuccessMessage() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "cccd.pdf", "application/pdf", "%PDF-1.4".getBytes());
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        String view = controller.uploadDocument(
                99L, DocumentType.CCCD_FRONT, file, principal, request, redirect);

        assertEquals("redirect:/admin/residents/99/edit", view);
        assertEquals("Đã tải giấy tờ lên hồ sơ.", redirect.getFlashAttributes().get("successMessage"));
        verify(documentService).uploadDocument(99L, DocumentType.CCCD_FRONT, file, 501L, "127.0.0.1");
    }
}
