package com.bluemoon.bfms.controller;

import com.bluemoon.bfms.BaseTest;
import com.bluemoon.bfms.dto.PaymentForm;
import com.bluemoon.bfms.fixture.H2Fixtures;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentStatus;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.CampaignFund;
import com.bluemoon.bfms.model.CampaignFundStatus;
import com.bluemoon.bfms.model.FeeCategory;
import com.bluemoon.bfms.model.FeeType;
import com.bluemoon.bfms.model.FundContribution;
import com.bluemoon.bfms.model.Invoice;
import com.bluemoon.bfms.model.InvoiceItem;
import com.bluemoon.bfms.model.PaymentMethod;
import com.bluemoon.bfms.model.Receipt;
import com.bluemoon.bfms.model.ReceiptType;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.model.UserRole;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.CampaignFundRepository;
import com.bluemoon.bfms.repository.FeeTypeRepository;
import com.bluemoon.bfms.repository.FundContributionRepository;
import com.bluemoon.bfms.repository.InvoiceItemRepository;
import com.bluemoon.bfms.repository.InvoiceRepository;
import com.bluemoon.bfms.repository.ReceiptRepository;
import com.bluemoon.bfms.security.AuthenticatedPrincipal;
import com.bluemoon.bfms.service.PaymentService;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import static com.bluemoon.bfms.fixture.TestConstants.AREA_TYPICAL;
import static com.bluemoon.bfms.fixture.TestConstants.uniqueRoom;
import static com.bluemoon.bfms.fixture.TestConstants.uniqueUsername;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Kiểm thử tích hợp MockMvc + RBAC + CSRF + H2 cho {@link FundController}
 * (#P38 / QA-S4-02, US-008, US-009, US-SEC-01, NFR-02, Nghị định 93/2021).
 */
class FundControllerTest extends BaseTest {
    private static final AtomicLong SEQ = new AtomicLong(1);

    @Autowired
    private CampaignFundRepository campaignFundRepository;
    @Autowired
    private FundContributionRepository fundContributionRepository;
    @Autowired
    private ReceiptRepository receiptRepository;
    @Autowired
    private AuditLogRepository auditLogRepository;
    @Autowired
    private FeeTypeRepository feeTypeRepository;
    @Autowired
    private InvoiceRepository invoiceRepository;
    @Autowired
    private InvoiceItemRepository invoiceItemRepository;
    @Autowired
    private PaymentService paymentService;
    @Autowired
    private EntityManager entityManager;

    @ParameterizedTest
    @EnumSource(value = UserRole.class, names = { "ROLE_ADMIN", "ROLE_ACCOUNTANT" })
    void adminAndAccountantCanManageFundsLifecycleAndSeeOverdueWarning(UserRole role) throws Exception {
        User actor = activeAccount(role);
        LocalDate start = LocalDate.now().minusDays(10);
        LocalDate overdueEnd = LocalDate.now().minusDays(2);

        mockMvc.perform(get("/admin/funds/new").with(authOf(actor)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/fund-form"))
                .andExpect(model().attributeExists("campaignFundForm"));

        mockMvc.perform(post("/admin/funds")
                        .with(authOf(actor))
                        .with(csrf())
                        .param("fundName", "Quỹ vì người nghèo quá hạn")
                        .param("startDate", start.toString())
                        .param("endDate", overdueEnd.toString())
                        .param("purpose", "Hỗ trợ hộ khó khăn")
                        .param("recipientOrganization", "UB MTTQ Phường")
                        .param("targetAmount", "5000000.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/funds"))
                .andExpect(flash().attribute("successMessage", "Đã tạo đợt vận động."));

        entityManager.flush();
        entityManager.clear();

        CampaignFund created = campaignFundRepository.findAll().stream()
                .filter(f -> "Quỹ vì người nghèo quá hạn".equals(f.getFundName()))
                .findFirst()
                .orElseThrow();

        mockMvc.perform(get("/admin/funds").with(authOf(actor)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/funds"))
                .andExpect(content().string(containsString("Đã quá hạn · cần đóng quỹ")));

        mockMvc.perform(get("/admin/funds/{id}/edit", created.getId()).with(authOf(actor)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/fund-form"))
                .andExpect(model().attribute("fundId", created.getId()))
                .andExpect(model().attribute("fundCode", created.getFundCode()));

        mockMvc.perform(post("/admin/funds/{id}", created.getId())
                        .with(authOf(actor))
                        .with(csrf())
                        .param("fundName", "Quỹ khuyến học cập nhật")
                        .param("startDate", start.toString())
                        .param("endDate", LocalDate.now().plusDays(15).toString())
                        .param("purpose", "Khen thưởng học sinh")
                        .param("recipientOrganization", "Ban Khuyến học")
                        .param("targetAmount", "10000000.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/funds"))
                .andExpect(flash().attribute("successMessage", "Đã cập nhật đợt vận động."));

        mockMvc.perform(post("/admin/funds/{id}/status", created.getId())
                        .with(authOf(actor))
                        .with(csrf())
                        .param("status", "CLOSED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/funds"))
                .andExpect(flash().attribute("successMessage", "Đã cập nhật trạng thái quỹ."));

        entityManager.flush();
        entityManager.clear();

        CampaignFund reloaded = campaignFundRepository.findById(created.getId()).orElseThrow();
        assertEquals("Quỹ khuyến học cập nhật", reloaded.getFundName());
        assertEquals(CampaignFundStatus.CLOSED, reloaded.getStatus());
    }

    @Test
    void reopenClosedFundAllowsCollectionAgainAndEditingClosedFundPreservesStatusAndCode() throws Exception {
        // TC-P38-STATE-05: sửa quỹ CLOSED giữ nguyên CLOSED + fundCode; mở lại qua HTTP cho phép quầy thu lại
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        User cashier = activeAccount(UserRole.ROLE_CASHIER);
        CampaignFund fund = createFund(admin, CampaignFundStatus.CLOSED, LocalDate.now().plusDays(10));
        String originalCode = fund.getFundCode();
        Apartment apartment = fixtures.apartment();

        // Sửa quỹ đang CLOSED vẫn giữ nguyên trạng thái CLOSED và fundCode
        mockMvc.perform(post("/admin/funds/{id}", fund.getId())
                        .with(authOf(admin))
                        .with(csrf())
                        .param("fundName", "Quỹ đóng đã sửa tên")
                        .param("startDate", fund.getStartDate().toString())
                        .param("endDate", fund.getEndDate().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/funds"));

        entityManager.flush();
        entityManager.clear();
        CampaignFund afterEdit = campaignFundRepository.findById(fund.getId()).orElseThrow();
        assertEquals(CampaignFundStatus.CLOSED, afterEdit.getStatus());
        assertEquals(originalCode, afterEdit.getFundCode());

        // Mở lại CLOSED -> ACTIVE: quầy thu nhận đóng góp trở lại
        mockMvc.perform(post("/admin/funds/{id}/status", fund.getId())
                        .with(authOf(admin))
                        .with(csrf())
                        .param("status", "ACTIVE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/funds"));

        mockMvc.perform(post("/cashier/funds/contributions")
                        .with(authOf(cashier))
                        .with(csrf())
                        .param("q", apartment.getRoomNumber())
                        .param("fundId", String.valueOf(fund.getId()))
                        .param("apartmentId", String.valueOf(apartment.getId()))
                        .param("contributorName", "Cư dân ủng hộ sau mở lại")
                        .param("amount", "50000.00")
                        .param("paymentMethod", "CASH"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("receiptCode"));
    }

    @ParameterizedTest
    @MethodSource("invalidCampaignForms")
    void createAndUpdateFundRejectInvalidInputAndRenderFormWithErrors(
            String fundName, String startDate, String endDate, String recipientOrganization, String targetAmount)
            throws Exception {
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        CampaignFund existing = createFund(admin, CampaignFundStatus.ACTIVE, LocalDate.now().plusDays(10));
        long countBefore = campaignFundRepository.count();

        var createReq = post("/admin/funds").with(authOf(admin)).with(csrf());
        var updateReq = post("/admin/funds/{id}", existing.getId()).with(authOf(admin)).with(csrf());
        if (fundName != null) {
            createReq.param("fundName", fundName);
            updateReq.param("fundName", fundName);
        }
        if (startDate != null) {
            createReq.param("startDate", startDate);
            updateReq.param("startDate", startDate);
        }
        if (endDate != null) {
            createReq.param("endDate", endDate);
            updateReq.param("endDate", endDate);
        }
        if (recipientOrganization != null) {
            createReq.param("recipientOrganization", recipientOrganization);
            updateReq.param("recipientOrganization", recipientOrganization);
        }
        if (targetAmount != null) {
            createReq.param("targetAmount", targetAmount);
            updateReq.param("targetAmount", targetAmount);
        }

        mockMvc.perform(createReq)
                .andExpect(status().isOk())
                .andExpect(view().name("admin/fund-form"))
                .andExpect(model().hasErrors());

        mockMvc.perform(updateReq)
                .andExpect(status().isOk())
                .andExpect(view().name("admin/fund-form"))
                .andExpect(model().attribute("fundId", existing.getId()))
                .andExpect(model().attribute("fundCode", existing.getFundCode()))
                .andExpect(model().hasErrors());

        assertEquals(countBefore, campaignFundRepository.count());
    }

    @Test
    void editAndUpdateMissingFundReturnNotFound() throws Exception {
        User admin = activeAccount(UserRole.ROLE_ADMIN);

        mockMvc.perform(get("/admin/funds/{id}/edit", 999_999L).with(authOf(admin)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());

        mockMvc.perform(post("/admin/funds/{id}", 999_999L)
                        .with(authOf(admin))
                        .with(csrf())
                        .param("fundName", "Quỹ không tồn tại")
                        .param("startDate", "2026-12-01")
                        .param("endDate", "2026-12-31"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void statusEndpointRejectsMissingOrInvalidEnumAndInvalidOrMissingId() throws Exception {
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        CampaignFund fund = createFund(admin, CampaignFundStatus.ACTIVE, LocalDate.now().plusDays(10));

        mockMvc.perform(post("/admin/funds/{id}/status", fund.getId())
                        .with(authOf(admin))
                        .with(csrf()))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/admin/funds/{id}/status", fund.getId())
                        .with(authOf(admin))
                        .with(csrf())
                        .param("status", "INVALID_STATUS"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/admin/funds/abc/status")
                        .with(authOf(admin))
                        .with(csrf())
                        .param("status", "CLOSED"))
                .andExpect(status().isBadRequest());

        for (long missingId : List.of(0L, -1L, 999_999L)) {
            mockMvc.perform(post("/admin/funds/{id}/status", missingId)
                            .with(authOf(admin))
                            .with(csrf())
                            .param("status", "CLOSED"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error").exists());
        }
    }

    @Test
    void cashierCanRecordZeroVndContributionOnLargePenthouseAndDownloadVoluntaryPdf() throws Exception {
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        User cashier = activeAccount(UserRole.ROLE_CASHIER);
        CampaignFund overdueActiveFund = createFund(admin, CampaignFundStatus.ACTIVE, LocalDate.now().minusDays(2));
        String penthouseRoom = "PH." + (3000 + SEQ.getAndIncrement());
        Apartment penthouse = fixtures.apartment(
                penthouseRoom, 30, new BigDecimal("220.00"), ApartmentType.PENTHOUSE, ApartmentStatus.OCCUPIED);

        MvcResult postResult = mockMvc.perform(post("/cashier/funds/contributions")
                        .with(authOf(cashier))
                        .with(csrf())
                        .param("q", penthouseRoom)
                        .param("fundId", String.valueOf(overdueActiveFund.getId()))
                        .param("apartmentId", String.valueOf(penthouse.getId()))
                        .param("contributorName", "Nguyễn Văn Tự Nguyện")
                        .param("amount", "0")
                        .param("paymentMethod", "CASH")
                        .param("notes", "Không đóng góp đợt này"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cashier/funds?q=" + penthouseRoom))
                .andExpect(flash().attribute("successMessage", "Đã ghi nhận đóng góp tự nguyện."))
                .andExpect(flash().attributeExists("receiptCode"))
                .andReturn();

        String receiptCode = (String) postResult.getFlashMap().get("receiptCode");
        assertNotNull(receiptCode);
        assertTrue(receiptCode.startsWith("REC-FUND-"));

        entityManager.flush();
        entityManager.clear();

        Receipt receipt = receiptRepository.findByReceiptCode(receiptCode).orElseThrow();
        assertEquals(ReceiptType.VOLUNTARY_FUND, receipt.getReceiptType());
        assertNull(receipt.getInvoice());
        assertEquals(0, BigDecimal.ZERO.compareTo(receipt.getTotalAmount()));

        FundContribution saved = fundContributionRepository.findById(receipt.getFundContributionId()).orElseThrow();
        assertEquals(0, BigDecimal.ZERO.compareTo(saved.getAmount()));

        long auditCount = auditLogRepository.findAllByEntityNameAndEntityIdOrderByCreatedAtDescIdDesc(
                        "FundContribution", saved.getId()).stream()
                .filter(log -> "RECORD_FUND_CONTRIBUTION".equals(log.getAction()))
                .count();
        assertEquals(1L, auditCount);

        MvcResult pdfResult = mockMvc.perform(get("/cashier/funds/receipts/{receiptCode}/pdf", receiptCode)
                        .with(authOf(cashier)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("no-store")))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("attachment")))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString(receiptCode + ".pdf")))
                .andReturn();

        byte[] body = pdfResult.getResponse().getContentAsByteArray();
        assertArrayEquals("%PDF-".getBytes(StandardCharsets.US_ASCII), Arrays.copyOf(body, 5));
        PdfReader reader = new PdfReader(body);
        try {
            assertFalse(reader.isEncrypted());
            String text = extractAllPdfText(reader);
            assertTrue(text.contains("PHIẾU XÁC NHẬN ỦNG HỘ TỰ NGUYỆN"));
            assertTrue(text.contains(receiptCode));
            assertTrue(text.contains(penthouseRoom));
            assertTrue(text.contains("Số tiền: 0 VNĐ"));
            assertTrue(text.contains("NGƯỜI NỘP TIỀN"));
            assertTrue(text.contains("THỦ QUỸ"));
            assertFalse(text.contains("m²"));
            assertFalse(text.toLowerCase().contains("nợ phí"));
        } finally {
            reader.close();
        }
    }

    @Test
    void recordContributionRedirectsWithoutQueryParamWhenSearchIsBlank() throws Exception {
        // TC-P38-STATE-04: nhánh PRG redirect:/cashier/funds không kèm ?q= khi q trắng
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        User cashier = activeAccount(UserRole.ROLE_CASHIER);
        CampaignFund fund = createFund(admin, CampaignFundStatus.ACTIVE, LocalDate.now().plusDays(5));
        Apartment apartment = fixtures.apartment();

        mockMvc.perform(post("/cashier/funds/contributions")
                        .with(authOf(cashier))
                        .with(csrf())
                        .param("q", "   ")
                        .param("fundId", String.valueOf(fund.getId()))
                        .param("apartmentId", String.valueOf(apartment.getId()))
                        .param("contributorName", "Trần Thị Chuyển Khoản")
                        .param("amount", "150000.00")
                        .param("paymentMethod", "BANK_TRANSFER"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cashier/funds"))
                .andExpect(flash().attributeExists("receiptCode"));
    }

    @Test
    void recordContributionRejectsClosedFundAfterAdminClosesIt() throws Exception {
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        User cashier = activeAccount(UserRole.ROLE_CASHIER);
        CampaignFund fund = createFund(admin, CampaignFundStatus.ACTIVE, LocalDate.now().plusDays(10));
        Apartment apartment = fixtures.apartment();

        mockMvc.perform(post("/admin/funds/{id}/status", fund.getId())
                        .with(authOf(admin))
                        .with(csrf())
                        .param("status", "CLOSED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/funds"));

        long contribBefore = fundContributionRepository.count();

        mockMvc.perform(post("/cashier/funds/contributions")
                        .with(authOf(cashier))
                        .with(csrf())
                        .param("q", apartment.getRoomNumber())
                        .param("fundId", String.valueOf(fund.getId()))
                        .param("apartmentId", String.valueOf(apartment.getId()))
                        .param("contributorName", "Nguyễn Văn C")
                        .param("amount", "100000.00")
                        .param("paymentMethod", "CASH"))
                .andExpect(status().isOk())
                .andExpect(view().name("cashier/fund-contribution"))
                .andExpect(model().hasErrors())
                .andExpect(content().string(containsString("Quỹ đã đóng")));

        assertEquals(contribBefore, fundContributionRepository.count());
    }

    @Test
    void recordContributionDisplaysValidationErrorsEvenWhenQueryBlankOrUnmatched() throws Exception {
        // TC-P38-NEG-01 / R38-01: không được nuốt thông báo lỗi khi q bị bỏ trống hoặc không khớp căn
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        User cashier = activeAccount(UserRole.ROLE_CASHIER);
        CampaignFund closedFund = createFund(admin, CampaignFundStatus.CLOSED, LocalDate.now().plusDays(10));
        Apartment apartment = fixtures.apartment();

        // (a) Thiếu q + quỹ CLOSED
        mockMvc.perform(post("/cashier/funds/contributions")
                        .with(authOf(cashier))
                        .with(csrf())
                        .param("fundId", String.valueOf(closedFund.getId()))
                        .param("apartmentId", String.valueOf(apartment.getId()))
                        .param("contributorName", "Nguyễn Văn D")
                        .param("amount", "100000.00")
                        .param("paymentMethod", "CASH"))
                .andExpect(status().isOk())
                .andExpect(view().name("cashier/fund-contribution"))
                .andExpect(model().hasErrors())
                .andExpect(content().string(containsString("Quỹ đã đóng")));

        // (b) q không khớp căn nào + quỹ CLOSED
        mockMvc.perform(post("/cashier/funds/contributions")
                        .with(authOf(cashier))
                        .with(csrf())
                        .param("q", "KHONG_TON_TAI_999")
                        .param("fundId", String.valueOf(closedFund.getId()))
                        .param("apartmentId", String.valueOf(apartment.getId()))
                        .param("contributorName", "Nguyễn Văn D")
                        .param("amount", "100000.00")
                        .param("paymentMethod", "CASH"))
                .andExpect(status().isOk())
                .andExpect(view().name("cashier/fund-contribution"))
                .andExpect(model().hasErrors())
                .andExpect(content().string(containsString("Quỹ đã đóng")));

        // (c) Thiếu q + lỗi field validation (số tiền âm & tên rỗng)
        mockMvc.perform(post("/cashier/funds/contributions")
                        .with(authOf(cashier))
                        .with(csrf())
                        .param("fundId", String.valueOf(closedFund.getId()))
                        .param("apartmentId", String.valueOf(apartment.getId()))
                        .param("contributorName", "")
                        .param("amount", "-100")
                        .param("paymentMethod", "CASH"))
                .andExpect(status().isOk())
                .andExpect(view().name("cashier/fund-contribution"))
                .andExpect(model().hasErrors())
                .andExpect(content().string(containsString("Số tiền đóng góp không được âm")));
    }

    @ParameterizedTest
    @MethodSource("invalidContributionForms")
    void recordContributionRejectsInvalidInputAndKeepsOptions(
            String fundIdOverride, String apartmentIdOverride,
            String contributorName, String amount, String paymentMethod) throws Exception {
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        User cashier = activeAccount(UserRole.ROLE_CASHIER);
        CampaignFund fund = createFund(admin, CampaignFundStatus.ACTIVE, LocalDate.now().plusDays(10));
        Apartment apartment = fixtures.apartment();
        long countBefore = fundContributionRepository.count();

        var req = post("/cashier/funds/contributions")
                .with(authOf(cashier))
                .with(csrf())
                .param("q", apartment.getRoomNumber())
                .param("fundId", fundIdOverride != null ? fundIdOverride : String.valueOf(fund.getId()))
                .param("apartmentId", apartmentIdOverride != null ? apartmentIdOverride : String.valueOf(apartment.getId()));
        if (contributorName != null) {
            req.param("contributorName", contributorName);
        }
        if (amount != null) {
            req.param("amount", amount);
        }
        if (paymentMethod != null) {
            req.param("paymentMethod", paymentMethod);
        }

        mockMvc.perform(req)
                .andExpect(status().isOk())
                .andExpect(view().name("cashier/fund-contribution"))
                .andExpect(model().hasErrors())
                .andExpect(model().attributeExists("activeFunds", "apartments", "paymentMethods"));

        assertEquals(countBefore, fundContributionRepository.count());
    }

    @Test
    void recordContributionReturnsNotFoundForMissingFundOrApartment() throws Exception {
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        User cashier = activeAccount(UserRole.ROLE_CASHIER);
        CampaignFund fund = createFund(admin, CampaignFundStatus.ACTIVE, LocalDate.now().plusDays(10));
        Apartment apartment = fixtures.apartment();

        mockMvc.perform(post("/cashier/funds/contributions")
                        .with(authOf(cashier))
                        .with(csrf())
                        .param("q", apartment.getRoomNumber())
                        .param("fundId", "999999")
                        .param("apartmentId", String.valueOf(apartment.getId()))
                        .param("contributorName", "Nguyễn Văn A")
                        .param("amount", "100000")
                        .param("paymentMethod", "CASH"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());

        mockMvc.perform(post("/cashier/funds/contributions")
                        .with(authOf(cashier))
                        .with(csrf())
                        .param("q", apartment.getRoomNumber())
                        .param("fundId", String.valueOf(fund.getId()))
                        .param("apartmentId", "999999")
                        .param("contributorName", "Nguyễn Văn A")
                        .param("amount", "100000")
                        .param("paymentMethod", "CASH"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void downloadVoluntaryPdfReturnsNotFoundForMissingOrMandatoryOrMalformedReceipt() throws Exception {
        // TC-P38-STATE-03 & TC-P38-SEC-08
        User cashier = activeAccount(UserRole.ROLE_CASHIER);
        H2Fixtures.OccupiedHousehold occupied = fixtures.occupiedHousehold();
        Invoice invoice = createUnpaidInvoice(occupied.apartment(), 12, 2026);
        PaymentForm form = new PaymentForm();
        form.setExpectedVersion(0L);
        form.setPaymentMethod(PaymentMethod.CASH);
        form.setPayerName("Chủ hộ nộp phí");
        String mandatoryCode = paymentService.payInvoice(invoice.getId(), form, cashier.getId(), "127.0.0.1");
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/cashier/funds/receipts/{receiptCode}/pdf", "REC-FUND-MISSING")
                        .with(authOf(cashier)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());

        mockMvc.perform(get("/cashier/funds/receipts/{receiptCode}/pdf", mandatoryCode)
                        .with(authOf(cashier)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());

        mockMvc.perform(get("/cashier/funds/receipts/{receiptCode}/pdf", "REC-FUND-1;filename=evil.exe")
                        .with(authOf(cashier)))
                .andExpect(status().is4xxClientError());
    }

    @ParameterizedTest
    @EnumSource(value = UserRole.class, names = { "ROLE_ADMIN", "ROLE_ACCOUNTANT" })
    void adminAndAccountantCanUseCashierFundEndpointsAndDownloadPdf(UserRole role) throws Exception {
        User actor = activeAccount(role);
        CampaignFund fund = createFund(actor, CampaignFundStatus.ACTIVE, LocalDate.now().plusDays(10));
        Apartment apartment = fixtures.apartment();

        mockMvc.perform(get("/cashier/funds").param("q", apartment.getRoomNumber()).with(authOf(actor)))
                .andExpect(status().isOk())
                .andExpect(view().name("cashier/fund-contribution"));

        MvcResult postResult = mockMvc.perform(post("/cashier/funds/contributions")
                        .with(authOf(actor))
                        .with(csrf())
                        .param("q", apartment.getRoomNumber())
                        .param("fundId", String.valueOf(fund.getId()))
                        .param("apartmentId", String.valueOf(apartment.getId()))
                        .param("contributorName", "Người nộp theo vai trò")
                        .param("amount", "50000")
                        .param("paymentMethod", "CASH"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("receiptCode"))
                .andReturn();

        String receiptCode = (String) postResult.getFlashMap().get("receiptCode");
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/cashier/funds/receipts/{code}/pdf", receiptCode).with(authOf(actor)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
    }

    @Test
    void rbacMatrixForCashierResidentAndAnonymousAcrossAllFundRoutes() throws Exception {
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        User cashier = activeAccount(UserRole.ROLE_CASHIER);
        User resident = activeAccount(UserRole.ROLE_RESIDENT);
        CampaignFund fund = createFund(admin, CampaignFundStatus.ACTIVE, LocalDate.now().plusDays(10));

        // ROLE_CASHIER bị chặn toàn bộ /admin/funds/** nhưng được mở /cashier/funds
        mockMvc.perform(get("/admin/funds").with(authOf(cashier))).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/funds/new").with(authOf(cashier))).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/funds/{id}/edit", fund.getId()).with(authOf(cashier)))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/funds").with(authOf(cashier)).with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/funds/{id}", fund.getId()).with(authOf(cashier)).with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/funds/{id}/status", fund.getId())
                        .with(authOf(cashier)).with(csrf()).param("status", "CLOSED"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/cashier/funds").with(authOf(cashier)))
                .andExpect(status().isOk())
                .andExpect(view().name("cashier/fund-contribution"));

        // ROLE_RESIDENT bị chặn cả /admin/funds/** và /cashier/funds/**
        mockMvc.perform(get("/admin/funds").with(authOf(resident))).andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/funds").with(authOf(resident)).with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(get("/cashier/funds").with(authOf(resident))).andExpect(status().isForbidden());
        mockMvc.perform(post("/cashier/funds/contributions").with(authOf(resident)).with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/cashier/funds/receipts/REC-FUND-1/pdf").with(authOf(resident)))
                .andExpect(status().isForbidden());

        // Anonymous bị chuyển hướng về /login trên cả GET lẫn POST (có CSRF)
        mockMvc.perform(get("/admin/funds"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(post("/admin/funds").with(csrf()))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(post("/admin/funds/{id}", fund.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(post("/admin/funds/{id}/status", fund.getId()).with(csrf()).param("status", "CLOSED"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(get("/cashier/funds"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(post("/cashier/funds/contributions").with(csrf()))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(get("/cashier/funds/receipts/REC-FUND-1/pdf"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void inactiveAccountsAreForbiddenAcrossAllFundEndpointsIncludingInvalidCreateForm() throws Exception {
        User activeAdmin = activeAccount(UserRole.ROLE_ADMIN);
        User inactiveAdmin = fixtures.account(uniqueUsername(), UserRole.ROLE_ADMIN, false);
        User inactiveAccountant = fixtures.account(uniqueUsername(), UserRole.ROLE_ACCOUNTANT, false);
        User inactiveCashier = fixtures.account(uniqueUsername(), UserRole.ROLE_CASHIER, false);
        CampaignFund fund = createFund(activeAdmin, CampaignFundStatus.ACTIVE, LocalDate.now().plusDays(10));

        for (User inactiveEditor : List.of(inactiveAdmin, inactiveAccountant)) {
            mockMvc.perform(get("/admin/funds").with(authOf(inactiveEditor))).andExpect(status().isForbidden());
            mockMvc.perform(get("/admin/funds/new").with(authOf(inactiveEditor))).andExpect(status().isForbidden());
            mockMvc.perform(get("/admin/funds/{id}/edit", fund.getId()).with(authOf(inactiveEditor)))
                    .andExpect(status().isForbidden());
            mockMvc.perform(post("/admin/funds/{id}", fund.getId())
                            .with(authOf(inactiveEditor)).with(csrf()).param("fundName", "Blocked"))
                    .andExpect(status().isForbidden());
            mockMvc.perform(post("/admin/funds/{id}/status", fund.getId())
                            .with(authOf(inactiveEditor)).with(csrf()).param("status", "CLOSED"))
                    .andExpect(status().isForbidden());
            // TC-P38-SEC-03 / R38-02: tài khoản đã khóa gửi form lỗi vẫn phải bị chặn 403, không trả 200 OK
            mockMvc.perform(post("/admin/funds")
                            .with(authOf(inactiveEditor))
                            .with(csrf())
                            .param("fundName", ""))
                    .andExpect(status().isForbidden());
        }

        mockMvc.perform(get("/cashier/funds").with(authOf(inactiveCashier))).andExpect(status().isForbidden());
        mockMvc.perform(post("/cashier/funds/contributions")
                        .with(authOf(inactiveCashier))
                        .with(csrf())
                        .param("fundId", String.valueOf(fund.getId()))
                        .param("apartmentId", "1")
                        .param("contributorName", "Test")
                        .param("amount", "0")
                        .param("paymentMethod", "CASH"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/cashier/funds/receipts/REC-FUND-1/pdf").with(authOf(inactiveCashier)))
                .andExpect(status().isForbidden());
    }

    @Test
    void demotedEditorCannotSubmitInvalidFundFormWithStaleSession() throws Exception {
        // US-SEC-01 / NFR-02: phiên giữ quyền cũ sau khi tài khoản bị hạ quyền.
        User editor = activeAccount(UserRole.ROLE_ACCOUNTANT);
        RequestPostProcessor staleSession = authOf(editor);
        editor.updateAccount(editor.getUsername(), UserRole.ROLE_RESIDENT, true);
        entityManager.flush();
        entityManager.clear();
        long fundsBefore = campaignFundRepository.count();
        long auditsBefore = auditLogRepository.count();

        mockMvc.perform(post("/admin/funds").with(staleSession).with(csrf())
                        .param("fundName", ""))
                .andExpect(status().isForbidden());

        assertEquals(fundsBefore, campaignFundRepository.count());
        assertEquals(auditsBefore, auditLogRepository.count());
    }

    @Test
    void demotedCashierCannotUseCashierFundRoutesWithStaleSession() throws Exception {
        // BUG-NEW-09 (US-SEC-01 / NFR-02): thủ quỹ bị hạ quyền xuống RESIDENT vẫn dùng phiên cũ.
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        User cashier = activeAccount(UserRole.ROLE_CASHIER);
        CampaignFund fund = createFund(admin, CampaignFundStatus.ACTIVE, LocalDate.now().plusDays(10));
        Apartment apartment = fixtures.apartment();
        RequestPostProcessor staleCashier = authOf(cashier);

        cashier.updateAccount(cashier.getUsername(), UserRole.ROLE_RESIDENT, true);
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/cashier/funds").with(staleCashier))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/cashier/funds/contributions")
                        .with(staleCashier)
                        .with(csrf())
                        .param("q", apartment.getRoomNumber())
                        .param("fundId", String.valueOf(fund.getId()))
                        .param("apartmentId", String.valueOf(apartment.getId()))
                        .param("contributorName", "")
                        .param("amount", "-1"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/cashier/funds/receipts/REC-FUND-1/pdf").with(staleCashier))
                .andExpect(status().isForbidden());
    }

    @Test
    void createFundRejectsUnicodeWhitespaceFundNameWithoutPersistingEmptyName() throws Exception {
        // BUG-NEW-01 (D7a): '\u2000'/'\u3000' vượt @NotBlank của CampaignFundForm rồi bị .strip() thành "" trong DB.
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        long fundsBefore = campaignFundRepository.count();

        mockMvc.perform(post("/admin/funds")
                        .with(authOf(admin))
                        .with(csrf())
                        .param("fundName", "\u2000\u3000")
                        .param("startDate", "2026-12-01")
                        .param("endDate", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/fund-form"))
                .andExpect(model().hasErrors());

        entityManager.flush();
        assertEquals(fundsBefore, campaignFundRepository.count(),
                "Tên quỹ chỉ gồm khoảng trắng Unicode không được lưu thành chuỗi rỗng vào DB.");
    }

    @Test
    void cashierRoomSearchTreatsSqlWildcardsLiterally() throws Exception {
        // BUG-NEW-05 (US-009 AC 1): nhập "%" hoặc "_" không được khớp mọi căn hộ như SQL LIKE wildcard.
        User cashier = activeAccount(UserRole.ROLE_CASHIER);
        fixtures.apartment(uniqueRoom(), 6, AREA_TYPICAL, ApartmentType.RESIDENTIAL, ApartmentStatus.OCCUPIED);
        entityManager.flush();

        mockMvc.perform(get("/cashier/funds").param("q", "%").with(authOf(cashier)))
                .andExpect(status().isOk())
                .andExpect(model().attribute("apartments", List.of()));

        mockMvc.perform(get("/cashier/funds").param("q", "_").with(authOf(cashier)))
                .andExpect(status().isOk())
                .andExpect(model().attribute("apartments", List.of()));
    }

    @Test
    void postEndpointsRejectMissingCsrfToken() throws Exception {
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        User cashier = activeAccount(UserRole.ROLE_CASHIER);
        CampaignFund fund = createFund(admin, CampaignFundStatus.ACTIVE, LocalDate.now().plusDays(10));
        Apartment apartment = fixtures.apartment();
        long fundCountBefore = campaignFundRepository.count();
        long contribCountBefore = fundContributionRepository.count();

        mockMvc.perform(post("/admin/funds")
                        .with(authOf(admin))
                        .param("fundName", "No CSRF")
                        .param("startDate", LocalDate.now().toString())
                        .param("endDate", LocalDate.now().plusDays(5).toString()))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/admin/funds/{id}", fund.getId())
                        .with(authOf(admin))
                        .param("fundName", "No CSRF Edit")
                        .param("startDate", LocalDate.now().toString())
                        .param("endDate", LocalDate.now().plusDays(5).toString()))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/admin/funds/{id}/status", fund.getId())
                        .with(authOf(admin))
                        .param("status", "CLOSED"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/cashier/funds/contributions")
                        .with(authOf(cashier))
                        .param("fundId", String.valueOf(fund.getId()))
                        .param("apartmentId", String.valueOf(apartment.getId()))
                        .param("contributorName", "No CSRF")
                        .param("amount", "10000")
                        .param("paymentMethod", "CASH"))
                .andExpect(status().isForbidden());

        assertEquals(fundCountBefore, campaignFundRepository.count());
        assertEquals(contribCountBefore, fundContributionRepository.count());
    }

    @Test
    void storedAndReflectedXssPayloadsAreHtmlEscapedAcrossFundViews() throws Exception {
        // TC-P38-SEC-07 & TC-P38-SEC-09
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        User cashier = activeAccount(UserRole.ROLE_CASHIER);
        String xssPayload = "<script>alert('xss')</script>";
        CampaignFund fund = campaignFundRepository.saveAndFlush(new CampaignFund(
                "QXSS-" + SEQ.getAndIncrement(),
                xssPayload,
                LocalDate.now(),
                LocalDate.now().plusDays(5),
                xssPayload,
                xssPayload,
                null,
                admin));

        mockMvc.perform(get("/admin/funds").with(authOf(admin)))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(xssPayload))))
                .andExpect(content().string(containsString("&lt;script&gt;alert(&#39;xss&#39;)&lt;/script&gt;")));

        mockMvc.perform(get("/admin/funds/{id}/edit", fund.getId()).with(authOf(admin)))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(xssPayload))));

        mockMvc.perform(get("/cashier/funds").param("q", xssPayload).with(authOf(cashier)))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(xssPayload))));
    }

    @Test
    void emptyStatesWorkAcrossAdminFundListAndCashierSearch() throws Exception {
        // TC-P38-EDGE-03
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        User cashier = activeAccount(UserRole.ROLE_CASHIER);

        // Xóa dữ liệu quỹ trong transaction test hiện tại để kiểm tra empty-state 0 đợt vận động
        receiptRepository.deleteAll();
        fundContributionRepository.deleteAll();
        campaignFundRepository.deleteAll();
        entityManager.flush();

        mockMvc.perform(get("/admin/funds").with(authOf(admin)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chưa có đợt vận động")));

        createFund(admin, CampaignFundStatus.CLOSED, LocalDate.now().plusDays(10));
        Apartment apartment = fixtures.apartment(uniqueRoom(), 8, AREA_TYPICAL,
                ApartmentType.RESIDENTIAL, ApartmentStatus.OCCUPIED);
        entityManager.flush();

        mockMvc.perform(get("/cashier/funds").param("q", "   ").with(authOf(cashier)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tra cứu căn hộ để bắt đầu")));

        mockMvc.perform(get("/cashier/funds").param("q", "KHONG_CO_CAN_NAO_999").with(authOf(cashier)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Không tìm thấy mã căn")));

        mockMvc.perform(get("/cashier/funds").param("q", apartment.getRoomNumber()).with(authOf(cashier)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Không có đợt vận động đang mở")));
    }

    private User activeAccount(UserRole role) {
        return fixtures.account(uniqueUsername(), role, true);
    }

    private CampaignFund createFund(User creator, CampaignFundStatus status, LocalDate endDate) {
        long seq = SEQ.getAndIncrement();
        CampaignFund fund = new CampaignFund(
                "QTEST-" + seq,
                "Quỹ tự nguyện test " + seq,
                endDate.minusDays(5),
                endDate,
                "Mục đích test",
                "Tổ dân phố BlueMoon",
                new BigDecimal("10000000.00"),
                creator);
        fund.setStatus(status);
        return campaignFundRepository.saveAndFlush(fund);
    }

    private Invoice createUnpaidInvoice(Apartment apartment, int month, int year) {
        long seq = SEQ.getAndIncrement();
        FeeType fee = feeTypeRepository.saveAndFlush(new FeeType(
                "FEE-FND-" + seq,
                "Phí dịch vụ test",
                FeeCategory.SERVICE_MANDATORY,
                new BigDecimal("8000.00"),
                null));
        BigDecimal total = AREA_TYPICAL.multiply(new BigDecimal("8000.00")).setScale(2, RoundingMode.HALF_UP);
        Invoice invoice = invoiceRepository.saveAndFlush(new Invoice(
                "BILL-FND-" + year + month + "-" + apartment.getId() + "-" + seq,
                apartment,
                month,
                year,
                AREA_TYPICAL,
                total,
                LocalDate.of(year, month, 28)));
        invoiceItemRepository.saveAndFlush(new InvoiceItem(
                invoice, fee, fee.getFeeName(), AREA_TYPICAL, fee.getUnitPrice(), total));
        return invoice;
    }

    private static RequestPostProcessor authOf(User user) {
        var principal = new AuthenticatedPrincipal(user.getId(), user.getUsername());
        var auth = new UsernamePasswordAuthenticationToken(
                principal, null, List.of(new SimpleGrantedAuthority(user.getRole().name())));
        return authentication(auth);
    }

    private static String extractAllPdfText(PdfReader reader) throws Exception {
        PdfTextExtractor extractor = new PdfTextExtractor(reader);
        StringBuilder sb = new StringBuilder();
        for (int page = 1; page <= reader.getNumberOfPages(); page++) {
            sb.append(extractor.getTextFromPage(page)).append('\n');
        }
        return sb.toString();
    }

    private static Stream<Arguments> invalidCampaignForms() {
        return Stream.of(
                Arguments.of("", "2026-12-01", "2026-12-31", null, "1000000"),
                Arguments.of("A".repeat(151), "2026-12-01", "2026-12-31", null, "1000000"),
                Arguments.of("Quỹ hợp lệ", null, "2026-12-31", null, "1000000"),
                Arguments.of("Quỹ hợp lệ", "2026-12-01", null, null, "1000000"),
                Arguments.of("Quỹ hợp lệ", "not-a-date", "2026-12-31", null, "1000000"),
                Arguments.of("Quỹ hợp lệ", "2026-12-20", "2026-12-10", null, "1000000"),
                Arguments.of("Quỹ hợp lệ", "2026-12-01", "2026-12-31", "O".repeat(201), "1000000"),
                Arguments.of("Quỹ hợp lệ", "2026-12-01", "2026-12-31", null, "-0.01"),
                Arguments.of("Quỹ hợp lệ", "2026-12-01", "2026-12-31", null, "10000000000.00"),
                Arguments.of("Quỹ hợp lệ", "2026-12-01", "2026-12-31", null, "abc"));
    }

    private static Stream<Arguments> invalidContributionForms() {
        return Stream.of(
                Arguments.of("0", null, "Nguyễn Văn A", "100000", "CASH"),
                Arguments.of("-1", null, "Nguyễn Văn A", "100000", "CASH"),
                Arguments.of(null, "0", "Nguyễn Văn A", "100000", "CASH"),
                Arguments.of(null, "-5", "Nguyễn Văn A", "100000", "CASH"),
                Arguments.of(null, null, "", "100000", "CASH"),
                Arguments.of(null, null, "\u2000\u3000\u00A0", "100000", "CASH"),
                Arguments.of(null, null, "A".repeat(101), "100000", "CASH"),
                Arguments.of(null, null, "Nguyễn Văn A", "-0.01", "CASH"),
                Arguments.of(null, null, "Nguyễn Văn A", "0.001", "CASH"),
                Arguments.of(null, null, "Nguyễn Văn A", "abc", "CASH"),
                Arguments.of(null, null, "Nguyễn Văn A", "100000", "CRYPTO"),
                Arguments.of(null, null, "Nguyễn Văn A", "100000", null));
    }
}
