package com.bluemoon.bfms.web;

import com.bluemoon.bfms.BaseTest;
import com.bluemoon.bfms.dto.ResidentSummaryView;
import com.bluemoon.bfms.fixture.H2Fixtures;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentStatus;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.AuditLog;
import com.bluemoon.bfms.model.DocumentType;
import com.bluemoon.bfms.model.Household;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.model.RelationshipWithHead;
import com.bluemoon.bfms.model.ResidenceStatus;
import com.bluemoon.bfms.model.Resident;
import com.bluemoon.bfms.model.ResidentDocument;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.model.UserRole;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.ResidentDocumentRepository;
import com.bluemoon.bfms.repository.ResidentRepository;
import com.bluemoon.bfms.security.AuthenticatedPrincipal;
import com.lowagie.text.pdf.PdfReader;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static com.bluemoon.bfms.fixture.TestConstants.AREA_TYPICAL;
import static com.bluemoon.bfms.fixture.TestConstants.uniqueEmail;
import static com.bluemoon.bfms.fixture.TestConstants.uniqueNationalId;
import static com.bluemoon.bfms.fixture.TestConstants.uniquePhone;
import static com.bluemoon.bfms.fixture.TestConstants.uniqueRoom;
import static com.bluemoon.bfms.fixture.TestConstants.uniqueUsername;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Kiểm thử tích hợp HTTP/MockMvc toàn luồng cho Phân hệ Cư dân
 * ({@code /admin/residents/**}).
 *
 * <p><b>Truy vết (Traceability):</b> {@code #P17} ({@code QA-S2-01}),
 * {@code US-002}, {@code US-003}, {@code US-004}, {@code NFR-02}.</p>
 *
 * <p>Chạy trên H2 test context kế thừa {@link BaseTest}; ghi đè thư mục lưu tệp
 * đính kèm vào {@code @TempDir} để không để lại tệp rác sau khi kết thúc.</p>
 */
class ResidentWebTest extends BaseTest {
    private static final String EXCEL_MEDIA_TYPE =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    private static final byte[] VALID_PDF_BYTES =
            "%PDF-1.4\n%BlueMoon synthetic test document\n".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] VALID_PNG_BYTES = new byte[]{
            (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00, 0x00, 0x0D
    };

    @TempDir
    static Path tempDocumentsDir;

    @DynamicPropertySource
    static void overrideStorageProperties(DynamicPropertyRegistry registry) {
        registry.add("bluemoon.storage.resident-documents-dir",
                () -> tempDocumentsDir.toAbsolutePath().toString());
    }

    @Autowired
    private ResidentRepository residentRepository;

    @Autowired
    private ResidentDocumentRepository documentRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    // =========================================================================
    // 1. Bảo mật, RBAC & CSRF (NFR-02)
    // =========================================================================

    @Test
    void adminAndAccountantActiveCanAccessResidentList() throws Exception {
        User admin = fixtures.account(uniqueUsername(), UserRole.ROLE_ADMIN, true);
        User accountant = fixtures.account(uniqueUsername(), UserRole.ROLE_ACCOUNTANT, true);

        mockMvc.perform(get("/admin/residents").with(authenticatedAs(admin)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/residents"));

        mockMvc.perform(get("/admin/residents").with(authenticatedAs(accountant)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/residents"));
    }

    @Test
    void cashierAndResidentRolesAreForbiddenAcrossResidentEndpoints() throws Exception {
        User cashier = fixtures.account(uniqueUsername(), UserRole.ROLE_CASHIER, true);
        User residentUser = fixtures.account(uniqueUsername(), UserRole.ROLE_RESIDENT, true);

        for (User forbiddenUser : List.of(cashier, residentUser)) {
            mockMvc.perform(get("/admin/residents").with(authenticatedAs(forbiddenUser)))
                    .andExpect(status().isForbidden());

            mockMvc.perform(post("/admin/residents")
                            .with(authenticatedAs(forbiddenUser))
                            .with(csrf())
                            .param("fullName", "Người Bị Chặn"))
                    .andExpect(status().isForbidden());

            mockMvc.perform(get("/admin/residents/export/excel").with(authenticatedAs(forbiddenUser)))
                    .andExpect(status().isForbidden());

            mockMvc.perform(get("/admin/residents/export/pdf").with(authenticatedAs(forbiddenUser)))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    void inactiveAdminAccountIsForbiddenEvenWithRoleInSession() throws Exception {
        User inactiveAdmin = fixtures.account(uniqueUsername(), UserRole.ROLE_ADMIN, false);

        mockMvc.perform(get("/admin/residents").with(authenticatedAs(inactiveAdmin)))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousAccessRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/admin/residents"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void postEndpointsRejectMissingCsrfToken() throws Exception {
        User admin = fixtures.admin();
        H2Fixtures.OccupiedHousehold occupied = fixtures.occupiedHousehold();
        Long residentId = occupied.headResident().getId();

        mockMvc.perform(post("/admin/residents")
                        .with(authenticatedAs(admin))
                        .param("apartmentId", occupied.apartment().getId().toString())
                        .param("fullName", "Thiếu CSRF"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/admin/residents/{id}", residentId)
                        .with(authenticatedAs(admin))
                        .param("apartmentId", occupied.apartment().getId().toString())
                        .param("fullName", "Thiếu CSRF"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/admin/residents/{id}/status", residentId)
                        .with(authenticatedAs(admin))
                        .param("residenceStatus", ResidenceStatus.THUONG_TRU.name()))
                .andExpect(status().isForbidden());

        MockMultipartFile validPdf = new MockMultipartFile(
                "file", "cccd.pdf", MediaType.APPLICATION_PDF_VALUE, VALID_PDF_BYTES);
        mockMvc.perform(multipart("/admin/residents/{id}/documents", residentId)
                        .file(validPdf)
                        .param("documentType", DocumentType.CCCD_FRONT.name())
                        .with(authenticatedAs(admin)))
                .andExpect(status().isForbidden());
    }

    // =========================================================================
    // 2. CRUD Nhân khẩu & Global Validation CCCD (US-002)
    // =========================================================================

    @Test
    void showCreateFormRendersResidentFormWithPreselectedApartment() throws Exception {
        User admin = fixtures.admin();
        H2Fixtures.OccupiedHousehold occupied = fixtures.occupiedHousehold();

        MvcResult result = mockMvc.perform(get("/admin/residents/new")
                        .param("apartmentId", occupied.apartment().getId().toString())
                        .with(authenticatedAs(admin)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/resident-form"))
                .andExpect(model().attributeExists("residentForm", "apartments", "documents"))
                .andReturn();

        assertEquals(2, result.getResponse().getContentAsString().split("name=\"_csrf\"", -1).length - 1);
    }

    @Test
    void createResidentValidPersistsToDatabaseAndWritesAuditLog() throws Exception {
        User admin = fixtures.admin();
        H2Fixtures.OccupiedHousehold occupied = fixtures.occupiedHousehold();
        String newCccd = uniqueNationalId();
        String newPhone = uniquePhone();
        String newEmail = uniqueEmail();

        mockMvc.perform(post("/admin/residents")
                        .with(authenticatedAs(admin))
                        .with(csrf())
                        .param("apartmentId", occupied.apartment().getId().toString())
                        .param("fullName", "Nguyễn Minh Khôi")
                        .param("nationalId", newCccd)
                        .param("nationalIdIssueDate", "2023-05-10")
                        .param("nationalIdIssuePlace", "Cục CSQLHC")
                        .param("phone", newPhone)
                        .param("email", newEmail)
                        .param("dateOfBirth", "1998-08-15")
                        .param("gender", "MALE")
                        .param("relationshipWithHead", RelationshipWithHead.SPOUSE.name())
                        .param("residenceStatus", ResidenceStatus.THUONG_TRU.name()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/residents"))
                .andExpect(flash().attributeExists("successMessage"));

        Resident saved = residentRepository.findByPersonNationalId(newCccd).orElseThrow();
        assertEquals("Nguyễn Minh Khôi", saved.getPerson().getFullName());
        assertEquals(occupied.household().getId(), saved.getHousehold().getId());
        assertEquals(RelationshipWithHead.SPOUSE, saved.getRelationshipWithHead());

        List<AuditLog> audits = auditLogRepository
                .findAllByEntityNameAndEntityIdOrderByCreatedAtDescIdDesc("Resident", saved.getId());
        assertTrue(audits.stream().anyMatch(log -> "CREATE_RESIDENT".equals(log.getAction())));
    }

    @Test
    void createResidentValidationErrorsReturnFormWithoutSaving() throws Exception {
        User admin = fixtures.admin();
        H2Fixtures.OccupiedHousehold occupied = fixtures.occupiedHousehold();
        long countBefore = residentRepository.count();

        mockMvc.perform(post("/admin/residents")
                        .with(authenticatedAs(admin))
                        .with(csrf())
                        .param("apartmentId", occupied.apartment().getId().toString())
                        .param("fullName", "   ")
                        .param("nationalId", "12345")
                        .param("phone", "09abc")
                        .param("relationshipWithHead", RelationshipWithHead.CHILD.name())
                        .param("residenceStatus", ResidenceStatus.THUONG_TRU.name()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/resident-form"))
                .andExpect(model().attributeHasFieldErrors("residentForm", "fullName", "nationalId", "phone"));

        assertEquals(countBefore, residentRepository.count());
    }

    @Test
    void createResidentRejectsDuplicateNationalIdFromAnotherApartment() throws Exception {
        User admin = fixtures.admin();
        H2Fixtures.OccupiedHousehold firstHousehold = fixtures.occupiedHousehold();
        H2Fixtures.OccupiedHousehold secondHousehold = fixtures.occupiedHousehold();
        String existingCccd = firstHousehold.head().getNationalId();
        String conflictRoom = firstHousehold.apartment().getRoomNumber();
        long countBefore = residentRepository.count();

        mockMvc.perform(post("/admin/residents")
                        .with(authenticatedAs(admin))
                        .with(csrf())
                        .param("apartmentId", secondHousehold.apartment().getId().toString())
                        .param("fullName", "Trần Trùng CCCD")
                        .param("nationalId", existingCccd)
                        .param("phone", uniquePhone())
                        .param("relationshipWithHead", RelationshipWithHead.SPOUSE.name())
                        .param("residenceStatus", ResidenceStatus.THUONG_TRU.name()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/resident-form"))
                .andExpect(model().attributeHasErrors("residentForm"))
                .andExpect(content().string(containsString(conflictRoom)));

        assertEquals(countBefore, residentRepository.count());
    }

    @Test
    void editAndUpdateResidentPersistsChangesWritesAuditAndBlocksApartmentChange() throws Exception {
        User admin = fixtures.admin();
        H2Fixtures.OccupiedHousehold occupied = fixtures.occupiedHousehold();
        H2Fixtures.OccupiedHousehold otherOccupied = fixtures.occupiedHousehold();
        Person memberPerson = fixtures.person();
        Resident member = fixtures.resident(
                occupied.household(),
                memberPerson,
                RelationshipWithHead.CHILD,
                ResidenceStatus.TAM_VANG,
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2027, 1, 10));

        mockMvc.perform(get("/admin/residents/{id}/edit", member.getId())
                        .with(authenticatedAs(admin)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/resident-form"))
                .andExpect(model().attribute("residentId", member.getId()))
                .andExpect(model().attributeExists("residentForm", "apartment"));

        mockMvc.perform(post("/admin/residents/{id}", member.getId())
                        .with(authenticatedAs(admin))
                        .with(csrf())
                        .param("apartmentId", occupied.apartment().getId().toString())
                        .param("fullName", "Lê Thành Viên Đã Sửa")
                        .param("nationalId", memberPerson.getNationalId())
                        .param("phone", memberPerson.getPhone())
                        .param("email", memberPerson.getEmail())
                        .param("dateOfBirth", "2002-04-12")
                        .param("gender", "FEMALE")
                        .param("relationshipWithHead", RelationshipWithHead.CHILD.name())
                        .param("residenceStatus", ResidenceStatus.THUONG_TRU.name()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/residents/" + member.getId() + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));

        Resident updated = residentRepository.findByIdWithDetails(member.getId()).orElseThrow();
        assertEquals("Lê Thành Viên Đã Sửa", updated.getPerson().getFullName());
        assertEquals(ResidenceStatus.THUONG_TRU, updated.getResidenceStatus());
        assertNull(updated.getStartDate());
        assertNull(updated.getEndDate());
        List<AuditLog> audits = auditLogRepository
                .findAllByEntityNameAndEntityIdOrderByCreatedAtDescIdDesc("Resident", member.getId());
        assertTrue(audits.stream().anyMatch(log -> "UPDATE_RESIDENT".equals(log.getAction())));
        List<AuditLog> statusChanges = audits.stream()
                .filter(log -> "CHANGE_RESIDENCE_STATUS".equals(log.getAction())).toList();
        assertEquals(1, statusChanges.size());
        assertTrue(statusChanges.getFirst().getDetails().contains("TAM_VANG -> THUONG_TRU"));

        mockMvc.perform(post("/admin/residents/{id}", member.getId())
                        .with(authenticatedAs(admin))
                        .with(csrf())
                        .param("apartmentId", otherOccupied.apartment().getId().toString())
                        .param("fullName", "Cố Đổi Căn Hộ")
                        .param("nationalId", memberPerson.getNationalId())
                        .param("phone", memberPerson.getPhone())
                        .param("relationshipWithHead", RelationshipWithHead.CHILD.name())
                        .param("residenceStatus", ResidenceStatus.THUONG_TRU.name()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/resident-form"))
                .andExpect(model().attributeHasErrors("residentForm"));

        Resident reloaded = residentRepository.findByIdWithDetails(member.getId()).orElseThrow();
        assertEquals(occupied.apartment().getId(), reloaded.getHousehold().getApartment().getId());
        assertEquals("Lê Thành Viên Đã Sửa", reloaded.getPerson().getFullName());
    }

    // =========================================================================
    // 3. Biến động Cư trú theo Luật Cư trú 2020 (US-003)
    // =========================================================================

    @Test
    void changeResidenceStatusHandlesValidTempInvalidDatesAndPermanentDateClearing() throws Exception {
        User admin = fixtures.admin();
        H2Fixtures.OccupiedHousehold occupied = fixtures.occupiedHousehold();
        Resident resident = occupied.headResident();

        mockMvc.perform(post("/admin/residents/{id}/status", resident.getId())
                        .with(authenticatedAs(admin))
                        .with(csrf())
                        .param("residenceStatus", ResidenceStatus.TAM_TRU.name())
                        .param("startDate", "2026-12-01")
                        .param("endDate", "2027-06-01")
                        .param("notes", "Đăng ký tạm trú công tác"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/residents/" + resident.getId() + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));

        Resident afterTemp = residentRepository.findByIdWithDetails(resident.getId()).orElseThrow();
        assertEquals(ResidenceStatus.TAM_TRU, afterTemp.getResidenceStatus());
        assertEquals(LocalDate.of(2026, 12, 1), afterTemp.getStartDate());
        assertEquals(LocalDate.of(2027, 6, 1), afterTemp.getEndDate());
        List<AuditLog> audits = auditLogRepository
                .findAllByEntityNameAndEntityIdOrderByCreatedAtDescIdDesc("Resident", resident.getId());
        assertTrue(audits.stream().anyMatch(log -> "CHANGE_RESIDENCE_STATUS".equals(log.getAction())));

        mockMvc.perform(post("/admin/residents/{id}/status", resident.getId())
                        .with(authenticatedAs(admin))
                        .with(csrf())
                        .param("residenceStatus", ResidenceStatus.TAM_VANG.name()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/resident-form"))
                .andExpect(model().attributeHasErrors("residenceStatusChangeForm"));

        mockMvc.perform(post("/admin/residents/{id}/status", resident.getId())
                        .with(authenticatedAs(admin))
                        .with(csrf())
                        .param("residenceStatus", ResidenceStatus.TAM_VANG.name())
                        .param("startDate", "2027-05-10")
                        .param("endDate", "2027-05-01"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/resident-form"))
                .andExpect(model().attributeHasErrors("residenceStatusChangeForm"));

        Resident unchanged = residentRepository.findByIdWithDetails(resident.getId()).orElseThrow();
        assertEquals(ResidenceStatus.TAM_TRU, unchanged.getResidenceStatus());
        assertEquals(LocalDate.of(2026, 12, 1), unchanged.getStartDate());
        assertEquals(LocalDate.of(2027, 6, 1), unchanged.getEndDate());

        mockMvc.perform(post("/admin/residents/{id}/status", resident.getId())
                        .with(authenticatedAs(admin))
                        .with(csrf())
                        .param("residenceStatus", ResidenceStatus.THUONG_TRU.name())
                        .param("startDate", "2026-12-01")
                        .param("endDate", "2027-06-01"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/residents/" + resident.getId() + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));

        Resident permanent = residentRepository.findByIdWithDetails(resident.getId()).orElseThrow();
        assertEquals(ResidenceStatus.THUONG_TRU, permanent.getResidenceStatus());
        assertNull(permanent.getStartDate());
        assertNull(permanent.getEndDate());
    }

    // =========================================================================
    // 4. Upload, Download & Preview Tệp đính kèm (US-002 AC 4)
    // =========================================================================

    @Test
    void uploadDownloadPreviewAndIdorProtectionForResidentDocuments() throws Exception {
        User admin = fixtures.admin();
        H2Fixtures.OccupiedHousehold firstOccupied = fixtures.occupiedHousehold();
        H2Fixtures.OccupiedHousehold secondOccupied = fixtures.occupiedHousehold();
        Long ownerResidentId = firstOccupied.headResident().getId();
        Long otherResidentId = secondOccupied.headResident().getId();

        MockMultipartFile validPdf = new MockMultipartFile(
                "file", "hop-dong.pdf", MediaType.APPLICATION_PDF_VALUE, VALID_PDF_BYTES);
        mockMvc.perform(multipart("/admin/residents/{id}/documents", ownerResidentId)
                        .file(validPdf)
                        .param("documentType", DocumentType.RENTAL_CONTRACT.name())
                        .with(authenticatedAs(admin))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/residents/" + ownerResidentId + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));

        MockMultipartFile validPng = new MockMultipartFile(
                "file", "cccd-truoc.png", MediaType.IMAGE_PNG_VALUE, VALID_PNG_BYTES);
        mockMvc.perform(multipart("/admin/residents/{id}/documents", ownerResidentId)
                        .file(validPng)
                        .param("documentType", DocumentType.CCCD_FRONT.name())
                        .with(authenticatedAs(admin))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/residents/" + ownerResidentId + "/edit"))
                .andExpect(flash().attributeExists("successMessage"));

        List<ResidentDocument> savedDocs =
                documentRepository.findAllByResidentIdOrderByUploadedAtDescIdDesc(ownerResidentId);
        assertEquals(2, savedDocs.size());
        ResidentDocument pdfDoc = savedDocs.stream()
                .filter(d -> "application/pdf".equals(d.getContentType()))
                .findFirst()
                .orElseThrow();
        ResidentDocument pngDoc = savedDocs.stream()
                .filter(d -> "image/png".equals(d.getContentType()))
                .findFirst()
                .orElseThrow();

        assertTrue(Files.isRegularFile(tempDocumentsDir.resolve(pdfDoc.getStoredFilename())));
        assertTrue(Files.isRegularFile(tempDocumentsDir.resolve(pngDoc.getStoredFilename())));

        MvcResult editResult = mockMvc.perform(get("/admin/residents/{id}/edit", ownerResidentId)
                        .with(authenticatedAs(admin)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/resident-form"))
                .andReturn();
        assertTrue(editResult.getResponse().getContentAsString().contains("&lt; 1 KB"));

        List<AuditLog> docAudits = auditLogRepository
                .findAllByEntityNameAndEntityIdOrderByCreatedAtDescIdDesc("ResidentDocument", pdfDoc.getId());
        assertTrue(docAudits.stream().anyMatch(log -> "UPLOAD_RESIDENT_DOCUMENT".equals(log.getAction())));

        MvcResult downloadResult = mockMvc.perform(get(
                        "/admin/residents/{id}/documents/{docId}/download", ownerResidentId, pdfDoc.getId())
                        .with(authenticatedAs(admin)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("attachment")))
                .andReturn();
        assertArrayEquals(VALID_PDF_BYTES, downloadResult.getResponse().getContentAsByteArray());

        MvcResult previewResult = mockMvc.perform(get(
                        "/admin/residents/{id}/documents/{docId}/preview", ownerResidentId, pngDoc.getId())
                        .with(authenticatedAs(admin)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("inline")))
                .andReturn();
        assertArrayEquals(VALID_PNG_BYTES, previewResult.getResponse().getContentAsByteArray());

        mockMvc.perform(get(
                        "/admin/residents/{id}/documents/{docId}/download", otherResidentId, pdfDoc.getId())
                        .with(authenticatedAs(admin)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void uploadRejectsDisallowedMimeSpoofedPdfAndOversizedFile() throws Exception {
        User admin = fixtures.admin();
        H2Fixtures.OccupiedHousehold occupied = fixtures.occupiedHousehold();
        Long residentId = occupied.headResident().getId();

        MockMultipartFile disallowedMime = new MockMultipartFile(
                "file", "malware.exe", "application/x-msdownload", "MZ-fake".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/admin/residents/{id}/documents", residentId)
                        .file(disallowedMime)
                        .param("documentType", DocumentType.OTHER.name())
                        .with(authenticatedAs(admin))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/residents/" + residentId + "/edit"))
                .andExpect(flash().attributeExists("errorMessage"));

        MockMultipartFile spoofedPdf = new MockMultipartFile(
                "file", "spoofed.pdf", MediaType.APPLICATION_PDF_VALUE,
                "<html>not a real pdf</html>".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/admin/residents/{id}/documents", residentId)
                        .file(spoofedPdf)
                        .param("documentType", DocumentType.OTHER.name())
                        .with(authenticatedAs(admin))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/residents/" + residentId + "/edit"))
                .andExpect(flash().attributeExists("errorMessage"));

        byte[] oversizedBytes = new byte[(int) ResidentDocument.MAX_FILE_SIZE_BYTES + 1];
        System.arraycopy(VALID_PDF_BYTES, 0, oversizedBytes, 0, VALID_PDF_BYTES.length);
        MockMultipartFile oversizedPdf = new MockMultipartFile(
                "file", "too-big.pdf", MediaType.APPLICATION_PDF_VALUE, oversizedBytes);
        mockMvc.perform(multipart("/admin/residents/{id}/documents", residentId)
                        .file(oversizedPdf)
                        .param("documentType", DocumentType.RENTAL_CONTRACT.name())
                        .with(authenticatedAs(admin))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/residents/" + residentId + "/edit"))
                .andExpect(flash().attributeExists("errorMessage"));

        assertEquals(0L, documentRepository.countByResidentId(residentId));
    }

    // =========================================================================
    // 5. Lọc, Tìm kiếm & Xuất báo cáo .xlsx / .pdf (US-004)
    // =========================================================================

    @Test
    void filterResidentsSupportsMultiCriteriaAndRejectsInvertedFloorBounds() throws Exception {
        User admin = fixtures.admin();
        String roomFloor12 = uniqueRoom();
        Apartment apt12 = fixtures.apartment(
                roomFloor12, 12, AREA_TYPICAL, ApartmentType.RESIDENTIAL, ApartmentStatus.OCCUPIED);
        Person head12 = fixtures.person();
        head12.updatePersonalDetails(
                "Phạm Hoàng Nam", head12.getNationalId(), head12.getPhone(), head12.getEmail(),
                LocalDate.of(1992, 3, 14), head12.getGender());
        Household hh12 = fixtures.household(apt12, head12);
        fixtures.resident(
                hh12, head12, RelationshipWithHead.HEAD, ResidenceStatus.TAM_TRU,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));

        String roomFloor20 = uniqueRoom();
        Apartment apt20 = fixtures.apartment(
                roomFloor20, 20, AREA_TYPICAL, ApartmentType.RESIDENTIAL, ApartmentStatus.OCCUPIED);
        Person head20 = fixtures.person();
        Household hh20 = fixtures.household(apt20, head20);
        fixtures.resident(hh20, head20, RelationshipWithHead.HEAD, ResidenceStatus.THUONG_TRU, null, null);

        MvcResult filteredResult = mockMvc.perform(get("/admin/residents")
                        .with(authenticatedAs(admin))
                        .param("minFloor", "10")
                        .param("maxFloor", "15")
                        .param("roomNumber", roomFloor12)
                        .param("residenceStatus", ResidenceStatus.TAM_TRU.name())
                        .param("keyword", "Hoàng Nam"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/residents"))
                .andExpect(model().attribute("residents", hasSize(1)))
                .andExpect(content().string(containsString("Tầng 10–15")))
                .andExpect(content().string(containsString("Căn " + roomFloor12)))
                .andExpect(content().string(containsString("Tạm trú")))
                .andExpect(content().string(containsString("Từ khóa: Hoàng Nam")))
                .andExpect(content().string(containsString("Độ tuổi")))
                .andExpect(content().string(containsString("tuổi")))
                .andReturn();

        @SuppressWarnings("unchecked")
        List<ResidentSummaryView> residents =
                (List<ResidentSummaryView>) filteredResult.getModelAndView().getModel().get("residents");
        assertNotNull(residents);
        assertEquals(roomFloor12, residents.getFirst().roomNumber());
        assertEquals("Phạm Hoàng Nam", residents.getFirst().fullName());

        mockMvc.perform(get("/admin/residents")
                        .with(authenticatedAs(admin))
                        .param("minFloor", "20")
                        .param("maxFloor", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/residents"))
                .andExpect(model().attributeHasErrors("filter"))
                .andExpect(model().attribute("residents", hasSize(0)))
                .andExpect(content().string(containsString("Dữ liệu lọc không hợp lệ")));
    }

    @Test
    void exportExcelReturnsValidWorkbookWithSixAdministrativeColumns() throws Exception {
        User admin = fixtures.admin();
        String room = uniqueRoom();
        Apartment apt = fixtures.apartment(
                room, 8, AREA_TYPICAL, ApartmentType.RESIDENTIAL, ApartmentStatus.OCCUPIED);
        Person head = fixtures.person();
        Household hh = fixtures.household(apt, head);
        fixtures.resident(hh, head, RelationshipWithHead.HEAD, ResidenceStatus.THUONG_TRU, null, null);

        MvcResult result = mockMvc.perform(get("/admin/residents/export/excel")
                        .with(authenticatedAs(admin))
                        .param("roomNumber", room))
                .andExpect(status().isOk())
                .andExpect(content().contentType(EXCEL_MEDIA_TYPE))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString(".xlsx")))
                .andReturn();

        byte[] payload = result.getResponse().getContentAsByteArray();
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(payload))) {
            var sheet = workbook.getSheetAt(0);
            assertEquals("Mã căn", sheet.getRow(0).getCell(0).getStringCellValue());
            assertEquals("Họ tên", sheet.getRow(0).getCell(1).getStringCellValue());
            assertEquals("Ngày sinh", sheet.getRow(0).getCell(2).getStringCellValue());
            assertEquals("CCCD", sheet.getRow(0).getCell(3).getStringCellValue());
            assertEquals("Quan hệ", sheet.getRow(0).getCell(4).getStringCellValue());
            assertEquals("Trạng thái", sheet.getRow(0).getCell(5).getStringCellValue());
            assertEquals(room, sheet.getRow(1).getCell(0).getStringCellValue());
            assertEquals(head.getNationalId(), sheet.getRow(1).getCell(3).getStringCellValue());
        }
    }

    @Test
    void exportPdfReturnsValidOpenPdfDocumentAndRejectsInvalidFilterFloor() throws Exception {
        User admin = fixtures.admin();
        String room = uniqueRoom();
        Apartment apt = fixtures.apartment(
                room, 9, AREA_TYPICAL, ApartmentType.RESIDENTIAL, ApartmentStatus.OCCUPIED);
        Person head = fixtures.person();
        Household hh = fixtures.household(apt, head);
        fixtures.resident(hh, head, RelationshipWithHead.HEAD, ResidenceStatus.THUONG_TRU, null, null);

        MvcResult result = mockMvc.perform(get("/admin/residents/export/pdf")
                        .with(authenticatedAs(admin))
                        .param("roomNumber", room))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString(".pdf")))
                .andReturn();

        byte[] payload = result.getResponse().getContentAsByteArray();
        assertTrue(payload.length > 1_000);
        assertArrayEquals("%PDF-".getBytes(StandardCharsets.US_ASCII), Arrays.copyOf(payload, 5));
        PdfReader reader = new PdfReader(payload);
        try {
            assertTrue(reader.getNumberOfPages() >= 1);
            assertFalse(reader.isEncrypted());
        } finally {
            reader.close();
        }

        mockMvc.perform(get("/admin/residents/export/excel")
                        .with(authenticatedAs(admin))
                        .param("minFloor", "50"))
                .andExpect(status().isBadRequest());
    }

    private static RequestPostProcessor authenticatedAs(User user) {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                new AuthenticatedPrincipal(user.getId(), user.getUsername()),
                null,
                List.of(new SimpleGrantedAuthority(user.getRole().name())));
        return authentication(auth);
    }
}
