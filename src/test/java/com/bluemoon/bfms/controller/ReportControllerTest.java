package com.bluemoon.bfms.controller;

import com.bluemoon.bfms.BaseTest;
import com.bluemoon.bfms.dto.FundContributionForm;
import com.bluemoon.bfms.dto.PaymentForm;
import com.bluemoon.bfms.fixture.H2Fixtures;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentStatus;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.CampaignFund;
import com.bluemoon.bfms.model.CampaignFundStatus;
import com.bluemoon.bfms.model.FeeCategory;
import com.bluemoon.bfms.model.FeeType;
import com.bluemoon.bfms.model.Household;
import com.bluemoon.bfms.model.HouseholdStatus;
import com.bluemoon.bfms.model.Invoice;
import com.bluemoon.bfms.model.InvoiceItem;
import com.bluemoon.bfms.model.PaymentMethod;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.model.UserRole;
import com.bluemoon.bfms.repository.CampaignFundRepository;
import com.bluemoon.bfms.repository.FeeTypeRepository;
import com.bluemoon.bfms.repository.HouseholdRepository;
import com.bluemoon.bfms.repository.InvoiceItemRepository;
import com.bluemoon.bfms.repository.InvoiceRepository;
import com.bluemoon.bfms.security.AuthenticatedPrincipal;
import com.bluemoon.bfms.service.FundContributionService;
import com.bluemoon.bfms.service.PaymentService;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import jakarta.persistence.EntityManager;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static com.bluemoon.bfms.fixture.TestConstants.AREA_TYPICAL;
import static com.bluemoon.bfms.fixture.TestConstants.uniqueRegistrationCode;
import static com.bluemoon.bfms.fixture.TestConstants.uniqueRoom;
import static com.bluemoon.bfms.fixture.TestConstants.uniqueUsername;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Kiểm thử tích hợp MockMvc + RBAC + Public Mode (NĐ 13/2023) + H2 cho {@link ReportController}
 * (#P38 / QA-S4-02, US-010, US-011, US-SEC-01, NFR-02).
 */
class ReportControllerTest extends BaseTest {
    private static final String XLSX_CONTENT_TYPE =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    private static final AtomicLong SEQ = new AtomicLong(1);

    @Autowired
    private CampaignFundRepository campaignFundRepository;
    @Autowired
    private FundContributionService fundContributionService;
    @Autowired
    private PaymentService paymentService;
    @Autowired
    private FeeTypeRepository feeTypeRepository;
    @Autowired
    private InvoiceRepository invoiceRepository;
    @Autowired
    private InvoiceItemRepository invoiceItemRepository;
    @Autowired
    private HouseholdRepository householdRepository;
    @Autowired
    private EntityManager entityManager;

    @Test
    void demotedEditorCannotReadReportsWithStaleSession() throws Exception {
        // US-SEC-01 / NFR-02: quyền trong phiên cũ phải được kiểm tra lại tại server.
        User editor = activeAccount(UserRole.ROLE_ACCOUNTANT);
        RequestPostProcessor staleSession = authOf(editor);
        editor.updateAccount(editor.getUsername(), UserRole.ROLE_RESIDENT, true);
        entityManager.flush();
        entityManager.clear();

        for (String route : List.of("/admin/reports", "/admin/reports/debt",
                "/admin/reports/debt/export/excel", "/admin/reports/debt/export/pdf",
                "/admin/reports/funds", "/admin/reports/funds/export/excel", "/admin/reports/funds/export/pdf")) {
            mockMvc.perform(get(route).with(staleSession)).andExpect(status().isForbidden());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "/export/excel", "/export/pdf"})
    void publicFundOutputNeverContainsPrivateHeadIdentifiers(String suffix) throws Exception {
        // US-010 AC 3 / NFR-02: kiểm tra từng định dạng độc lập kèm hộ MOVED_OUT, căn VACANT, notes chứa PII và link export đồng bộ.
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        Apartment apt = fixtures.apartment(
                uniqueRoom(), 6, AREA_TYPICAL, ApartmentType.RESIDENTIAL, ApartmentStatus.OCCUPIED);
        Person formerHead = fixtures.person();
        Household movedOut = new Household(apt, formerHead, uniqueRegistrationCode(), LocalDate.of(2025, 1, 1));
        movedOut.close(HouseholdStatus.MOVED_OUT, LocalDate.of(2026, 10, 15));
        householdRepository.saveAndFlush(movedOut);
        Person currentHead = fixtures.person();
        fixtures.household(apt, currentHead);

        Apartment vacantApt = fixtures.apartment(9);
        CampaignFund fund = createFund(admin, "Quỹ kiểm tra công khai");
        String receipt = fundContributionService.record(new FundContributionForm(
                fund.getId(), apt.getId(), "Người nộp mẫu",
                new BigDecimal("123000.00"), PaymentMethod.CASH,
                "Ghi chú chứa " + currentHead.getNationalId() + " và " + currentHead.getPhone()),
                admin.getId(), "127.0.0.1");
        String vacantReceipt = fundContributionService.record(new FundContributionForm(
                fund.getId(), vacantApt.getId(), "Khách đóng căn trống",
                new BigDecimal("50000.00"), PaymentMethod.BANK_TRANSFER, null),
                admin.getId(), "127.0.0.1");
        entityManager.flush();
        entityManager.clear();

        var request = mockMvc.perform(get("/admin/reports/funds" + suffix).with(authOf(admin))
                        .param("fundId", fund.getId().toString()).param("publicMode", "true"))
                .andExpect(status().isOk());

        String output;
        if (suffix.equals("/export/excel")) {
            MvcResult result = request
                    .andExpect(content().contentType(XLSX_CONTENT_TYPE))
                    .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("no-store")))
                    .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                            containsString("bao-cao-quy-tu-nguyen-cong-khai-")))
                    .andReturn();
            output = extractAllExcelText(result.getResponse().getContentAsByteArray());
        } else if (suffix.equals("/export/pdf")) {
            MvcResult result = request
                    .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                    .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("no-store")))
                    .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                            containsString("bao-cao-quy-tu-nguyen-cong-khai-")))
                    .andReturn();
            byte[] pdfBytes = result.getResponse().getContentAsByteArray();
            assertArrayEquals("%PDF-".getBytes(StandardCharsets.US_ASCII), Arrays.copyOf(pdfBytes, 5));
            PdfReader reader = new PdfReader(pdfBytes);
            try {
                assertFalse(reader.isEncrypted());
                output = extractAllPdfText(reader);
            } finally {
                reader.close();
            }
            assertTrue(output.contains("DANH SÁCH CÔNG KHAI ĐÓNG GÓP QUỸ TỰ NGUYỆN"));
            assertTrue(output.contains("BAN QUẢN TRỊ"));
        } else {
            String expectedExportQuery = "?fundId=" + fund.getId()
                    + "&amp;fromDate=&amp;toDate=&amp;minFloor=&amp;maxFloor=&amp;publicMode=true";
            MvcResult result = request
                    .andExpect(view().name("admin/fund-report"))
                    .andExpect(content().string(containsString("CHẾ ĐỘ CÔNG KHAI")))
                    .andExpect(content().string(containsString(
                            "/admin/reports/funds/export/excel" + expectedExportQuery)))
                    .andExpect(content().string(containsString(
                            "/admin/reports/funds/export/pdf" + expectedExportQuery)))
                    .andExpect(content().string(not(containsString("CCCD chủ hộ"))))
                    .andExpect(content().string(not(containsString("SĐT chủ hộ"))))
                    .andReturn();
            output = result.getResponse().getContentAsString();
        }

        assertTrue(output.contains(currentHead.getFullName()));
        assertTrue(output.contains(vacantApt.getRoomNumber()));
        for (String secret : List.of(
                currentHead.getNationalId(), currentHead.getPhone(),
                formerHead.getNationalId(), formerHead.getPhone(),
                receipt, vacantReceipt)) {
            assertFalse(output.contains(secret), "Public Mode làm lộ thông tin nhạy cảm: " + secret);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "/export/excel", "/export/pdf"})
    void exactRoomLookupDoesNotIncludeAnotherRoomsHistory(String suffix) throws Exception {
        // US-011 AC 2: mã đầy đủ xác định một căn, kể cả khi là tiền tố của mã khác.
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        Apartment exact = fixtures.apartment("P.1204", 12, AREA_TYPICAL,
                com.bluemoon.bfms.model.ApartmentType.RESIDENTIAL,
                com.bluemoon.bfms.model.ApartmentStatus.OCCUPIED);
        Apartment other = fixtures.apartment("P.12040", 12, AREA_TYPICAL,
                com.bluemoon.bfms.model.ApartmentType.RESIDENTIAL,
                com.bluemoon.bfms.model.ApartmentStatus.OCCUPIED);
        Invoice expected = createUnpaidInvoice(exact, 2, 2025, LocalDate.of(2025, 2, 20));
        Invoice unrelated = createUnpaidInvoice(other, 3, 2025, LocalDate.of(2025, 3, 20));
        entityManager.flush();
        entityManager.clear();

        MvcResult result = mockMvc.perform(get("/admin/reports/debt" + suffix).with(authOf(admin))
                        .param("periodMonth", "12").param("periodYear", "2026")
                        .param("roomNumber", exact.getRoomNumber()))
                .andExpect(status().isOk()).andReturn();
        if (suffix.isEmpty()) {
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.model()
                    .attribute("paymentHistory", hasSize(1)).match(result);
        } else {
            byte[] bytes = result.getResponse().getContentAsByteArray();
            String text;
            if (suffix.equals("/export/excel")) {
                text = extractAllExcelText(bytes);
            } else {
                PdfReader reader = new PdfReader(bytes);
                try {
                    text = extractAllPdfText(reader);
                } finally {
                    reader.close();
                }
            }
            assertTrue(text.contains(expected.getInvoiceCode()));
            assertFalse(text.contains(unrelated.getInvoiceCode()), "Lịch sử chứa hóa đơn của căn khác.");
        }
    }

    @ParameterizedTest
    @EnumSource(value = UserRole.class, names = { "ROLE_ADMIN", "ROLE_ACCOUNTANT" })
    void indexRedirectsAdminAndAccountantToDebtReport(UserRole role) throws Exception {
        User actor = activeAccount(role);

        mockMvc.perform(get("/admin/reports").with(authOf(actor)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/reports/debt"));
    }

    @Test
    void publicModeHtmlTableMatchesMinimalPublicColumnsSpec() throws Exception {
        // TC-P38-INV-03 (D1): đối chiếu cột <th> bảng Public Mode HTML theo 08_phu_luc_tuan_thu_phap_ly.md §2.5
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        H2Fixtures.OccupiedHousehold occupied = fixtures.occupiedHousehold();
        CampaignFund fund = createFund(admin, "Quỹ kiểm tra cột Public Mode");
        fundContributionService.record(
                new FundContributionForm(fund.getId(), occupied.apartment().getId(), "Cư dân mẫu",
                        new BigDecimal("150000.00"), PaymentMethod.CASH, null),
                admin.getId(), "127.0.0.1");
        entityManager.flush();
        entityManager.clear();

        MvcResult result = mockMvc.perform(get("/admin/reports/funds")
                        .with(authOf(admin))
                        .param("fundId", String.valueOf(fund.getId()))
                        .param("publicMode", "true"))
                .andExpect(status().isOk())
                .andReturn();

        String html = result.getResponse().getContentAsString();
        assertFalse(html.contains("<th>CCCD chủ hộ</th>"));
        assertFalse(html.contains("<th>SĐT chủ hộ</th>"));
        assertFalse(html.contains("<th>Hình thức</th>"));
        assertFalse(html.contains("<th>Mã phiếu</th>"));
        assertTrue(html.contains("<th>Mã căn</th>"));
        assertTrue(html.contains("<th>Tầng</th>"));
        assertTrue(html.contains("<th>Người đóng góp</th>"));
        assertTrue(html.contains("<th>Số tiền (VNĐ)</th>"));
        assertTrue(html.contains("<th>Thời gian</th>"));
    }

    @Test
    void internalModeShowsAuditFieldsAndSetsNoStoreHeaderAcrossExcelAndPdf() throws Exception {
        // TC-P38-SEC-06
        User accountant = activeAccount(UserRole.ROLE_ACCOUNTANT);
        H2Fixtures.OccupiedHousehold occupied = fixtures.occupiedHousehold();
        String rawNationalId = occupied.head().getNationalId();
        String rawPhone = occupied.head().getPhone();

        CampaignFund fund = createFund(accountant, "Quỹ nội bộ đối soát");
        String receiptCode = fundContributionService.record(
                new FundContributionForm(
                        fund.getId(),
                        occupied.apartment().getId(),
                        "Trần Nội Bộ",
                        new BigDecimal("300000.00"),
                        PaymentMethod.BANK_TRANSFER,
                        null),
                accountant.getId(),
                "127.0.0.1");
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/admin/reports/funds")
                        .with(authOf(accountant))
                        .param("fundId", String.valueOf(fund.getId()))
                        .param("publicMode", "false"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(rawNationalId)))
                .andExpect(content().string(containsString(rawPhone)))
                .andExpect(content().string(containsString(receiptCode)));

        MvcResult excelResult = mockMvc.perform(get("/admin/reports/funds/export/excel")
                        .with(authOf(accountant))
                        .param("fundId", String.valueOf(fund.getId()))
                        .param("publicMode", "false"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(XLSX_CONTENT_TYPE))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("no-store")))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, not(containsString("cong-khai"))))
                .andReturn();

        String excelText = extractAllExcelText(excelResult.getResponse().getContentAsByteArray());
        assertTrue(excelText.contains(rawNationalId));
        assertTrue(excelText.contains(rawPhone));
        assertTrue(excelText.contains(receiptCode));

        MvcResult pdfResult = mockMvc.perform(get("/admin/reports/funds/export/pdf")
                        .with(authOf(accountant))
                        .param("fundId", String.valueOf(fund.getId()))
                        .param("publicMode", "false"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("no-store")))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, not(containsString("cong-khai"))))
                .andReturn();

        PdfReader reader = new PdfReader(pdfResult.getResponse().getContentAsByteArray());
        try {
            String pdfText = extractAllPdfText(reader);
            assertTrue(pdfText.contains(rawNationalId));
            assertTrue(pdfText.contains(rawPhone));
            assertTrue(pdfText.contains(receiptCode));
        } finally {
            reader.close();
        }
    }

    @Test
    void unauthorizedAndInactiveUsersAreForbiddenAcrossAllReportEndpoints() throws Exception {
        User cashier = activeAccount(UserRole.ROLE_CASHIER);
        User resident = activeAccount(UserRole.ROLE_RESIDENT);
        User inactiveAdmin = fixtures.account(uniqueUsername(), UserRole.ROLE_ADMIN, false);
        User inactiveAccountant = fixtures.account(uniqueUsername(), UserRole.ROLE_ACCOUNTANT, false);

        List<String> routes = List.of(
                "/admin/reports",
                "/admin/reports/debt",
                "/admin/reports/debt/export/excel",
                "/admin/reports/debt/export/pdf",
                "/admin/reports/funds",
                "/admin/reports/funds/export/excel",
                "/admin/reports/funds/export/pdf");

        for (User forbiddenUser : List.of(cashier, resident, inactiveAdmin, inactiveAccountant)) {
            for (String route : routes) {
                mockMvc.perform(get(route).with(authOf(forbiddenUser)))
                        .andExpect(status().isForbidden());
            }
        }

        for (String route : routes) {
            mockMvc.perform(get(route))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("**/login"));
        }
    }

    @Test
    void voluntaryContributionsNeverAppearInDebtReportOrDebtExports() throws Exception {
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        H2Fixtures.OccupiedHousehold zeroDonorApt = fixtures.occupiedHousehold();
        H2Fixtures.OccupiedHousehold debtorApt = fixtures.occupiedHousehold();
        Invoice unpaidInvoice = createUnpaidInvoice(debtorApt.apartment(), 12, 2026, LocalDate.of(2026, 12, 28));

        CampaignFund fund = createFund(admin, "Quỹ khuyến học 2026");
        String zeroReceipt = fundContributionService.record(
                new FundContributionForm(
                        fund.getId(), zeroDonorApt.apartment().getId(), "Hộ đóng 0 đồng",
                        BigDecimal.ZERO, PaymentMethod.CASH, null),
                admin.getId(), "127.0.0.1");
        String paidReceipt = fundContributionService.record(
                new FundContributionForm(
                        fund.getId(), debtorApt.apartment().getId(), "Hộ nợ phí vẫn ủng hộ quỹ",
                        new BigDecimal("200000.00"), PaymentMethod.CASH, null),
                admin.getId(), "127.0.0.1");
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/admin/reports/debt")
                        .with(authOf(admin))
                        .param("periodMonth", "12")
                        .param("periodYear", "2026")
                        .param("roomNumber", zeroDonorApt.apartment().getRoomNumber()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/debt-report"))
                .andExpect(content().string(containsString(unpaidInvoice.getInvoiceCode())))
                .andExpect(content().string(not(containsString(zeroReceipt))))
                .andExpect(content().string(not(containsString(paidReceipt))));

        MvcResult excelResult = mockMvc.perform(get("/admin/reports/debt/export/excel")
                        .with(authOf(admin))
                        .param("periodMonth", "12")
                        .param("periodYear", "2026")
                        .param("roomNumber", debtorApt.apartment().getRoomNumber()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(XLSX_CONTENT_TYPE))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("no-store")))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        containsString("bao-cao-no-phi-2026-12.xlsx")))
                .andReturn();

        String excelText = extractAllExcelText(excelResult.getResponse().getContentAsByteArray());
        assertTrue(excelText.contains(unpaidInvoice.getInvoiceCode()));
        assertFalse(excelText.contains(zeroDonorApt.apartment().getRoomNumber()));
        assertFalse(excelText.contains(zeroReceipt));
        assertFalse(excelText.contains(paidReceipt));

        MvcResult pdfResult = mockMvc.perform(get("/admin/reports/debt/export/pdf")
                        .with(authOf(admin))
                        .param("periodMonth", "12")
                        .param("periodYear", "2026"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("no-store")))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        containsString("bao-cao-no-phi-2026-12.pdf")))
                .andReturn();

        PdfReader debtReader = new PdfReader(pdfResult.getResponse().getContentAsByteArray());
        try {
            String pdfText = extractAllPdfText(debtReader);
            assertTrue(pdfText.contains(unpaidInvoice.getInvoiceCode()));
            assertFalse(pdfText.contains(zeroDonorApt.apartment().getRoomNumber()));
            assertFalse(pdfText.contains(zeroReceipt));
        } finally {
            debtReader.close();
        }
    }

    @Test
    void debtReportAndExportsDisplayPaidHistoryAndOverdueStatusAccurately() throws Exception {
        // TC-P38-INV-06: căn A đã PAID (hiện ở paymentHistory kèm REC-INV-*), căn B quá hạn, căn C chưa đến hạn
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        User cashier = activeAccount(UserRole.ROLE_CASHIER);
        H2Fixtures.OccupiedHousehold paidApt = fixtures.occupiedHousehold();
        H2Fixtures.OccupiedHousehold overdueApt = fixtures.occupiedHousehold();
        H2Fixtures.OccupiedHousehold upcomingApt = fixtures.occupiedHousehold();

        Invoice paidInvoice = createUnpaidInvoice(paidApt.apartment(), 11, 2026, LocalDate.now().minusDays(5));
        Invoice overdueInvoice = createUnpaidInvoice(overdueApt.apartment(), 11, 2026, LocalDate.now().minusDays(3));
        Invoice upcomingInvoice = createUnpaidInvoice(upcomingApt.apartment(), 11, 2026, LocalDate.now().plusDays(10));

        PaymentForm payForm = new PaymentForm();
        payForm.setExpectedVersion(0L);
        payForm.setPaymentMethod(PaymentMethod.CASH);
        payForm.setPayerName("Chủ hộ đã nộp");
        String mandatoryReceipt = paymentService.payInvoice(paidInvoice.getId(), payForm, cashier.getId(), "127.0.0.1");
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/admin/reports/debt")
                        .with(authOf(admin))
                        .param("periodMonth", "11")
                        .param("periodYear", "2026")
                        .param("roomNumber", paidApt.apartment().getRoomNumber()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(overdueInvoice.getInvoiceCode())))
                .andExpect(content().string(containsString(upcomingInvoice.getInvoiceCode())))
                .andExpect(content().string(containsString("Quá hạn")))
                .andExpect(content().string(containsString("Chưa đến hạn")))
                .andExpect(content().string(containsString(mandatoryReceipt)))
                .andExpect(content().string(containsString(cashier.getUsername())));
    }

    @Test
    void fundReportFloorFilterExcludesOutOfRangeFloorsAndSyncsExportLinks() throws Exception {
        // TC-P38-EDGE-04: tách riêng lọc tầng 6..10 (không phụ thuộc lọc ngày của P37) và xác minh link xuất đồng bộ đủ tham số
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        CampaignFund fund = createFund(admin, "Quỹ lọc tầng");
        Apartment floor5 = fixtures.apartment(5);
        Apartment floor8 = fixtures.apartment(8);
        Apartment floor30 = fixtures.apartment(30);

        fundContributionService.record(
                new FundContributionForm(fund.getId(), floor5.getId(), "Cư dân tầng 5",
                        new BigDecimal("100000.00"), PaymentMethod.CASH, null),
                admin.getId(), "127.0.0.1");
        fundContributionService.record(
                new FundContributionForm(fund.getId(), floor8.getId(), "Cư dân tầng 8",
                        new BigDecimal("200000.00"), PaymentMethod.CASH, null),
                admin.getId(), "127.0.0.1");
        fundContributionService.record(
                new FundContributionForm(fund.getId(), floor30.getId(), "Cư dân tầng 30",
                        new BigDecimal("300000.00"), PaymentMethod.CASH, null),
                admin.getId(), "127.0.0.1");
        entityManager.flush();
        entityManager.clear();

        MvcResult htmlRes = mockMvc.perform(get("/admin/reports/funds")
                        .with(authOf(admin))
                        .param("fundId", String.valueOf(fund.getId()))
                        .param("minFloor", "6")
                        .param("maxFloor", "10")
                        .param("publicMode", "true"))
                .andExpect(status().isOk())
                .andReturn();
        String html = htmlRes.getResponse().getContentAsString();
        assertTrue(html.contains(floor8.getRoomNumber()));
        assertFalse(html.contains(floor5.getRoomNumber()));
        assertFalse(html.contains(floor30.getRoomNumber()));
        String expectedParams = "fundId=" + fund.getId()
                + "&amp;fromDate=&amp;toDate=&amp;minFloor=6&amp;maxFloor=10&amp;publicMode=true";
        assertTrue(html.contains("/admin/reports/funds/export/excel?" + expectedParams));
        assertTrue(html.contains("/admin/reports/funds/export/pdf?" + expectedParams));

        MvcResult excelRes = mockMvc.perform(get("/admin/reports/funds/export/excel")
                        .with(authOf(admin))
                        .param("fundId", String.valueOf(fund.getId()))
                        .param("minFloor", "6")
                        .param("maxFloor", "10")
                        .param("publicMode", "true"))
                .andExpect(status().isOk())
                .andReturn();
        String excelText = extractAllExcelText(excelRes.getResponse().getContentAsByteArray());
        assertTrue(excelText.contains(floor8.getRoomNumber()));
        assertFalse(excelText.contains(floor5.getRoomNumber()));
        assertFalse(excelText.contains(floor30.getRoomNumber()));

        MvcResult pdfRes = mockMvc.perform(get("/admin/reports/funds/export/pdf")
                        .with(authOf(admin))
                        .param("fundId", String.valueOf(fund.getId()))
                        .param("minFloor", "6")
                        .param("maxFloor", "10")
                        .param("publicMode", "true"))
                .andExpect(status().isOk())
                .andReturn();
        PdfReader reader = new PdfReader(pdfRes.getResponse().getContentAsByteArray());
        try {
            String pdfText = extractAllPdfText(reader);
            assertTrue(pdfText.contains(floor8.getRoomNumber()));
            assertFalse(pdfText.contains(floor5.getRoomNumber()));
            assertFalse(pdfText.contains(floor30.getRoomNumber()));
        } finally {
            reader.close();
        }
    }

    @Test
    void fundReportRejectsInvalidFiltersAndTypeMismatches() throws Exception {
        // TC-P38-NEG-05
        User admin = activeAccount(UserRole.ROLE_ADMIN);

        mockMvc.perform(get("/admin/reports/funds")
                        .with(authOf(admin))
                        .param("fromDate", "2026-12-20")
                        .param("toDate", "2026-12-10"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/fund-report"))
                .andExpect(model().attributeExists("errorMessage"))
                .andExpect(model().attribute("contributions", List.of()));

        mockMvc.perform(get("/admin/reports/funds/export/excel")
                        .with(authOf(admin)).param("minFloor", "15").param("maxFloor", "6"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/admin/reports/funds/export/pdf")
                        .with(authOf(admin)).param("minFloor", "0"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/admin/reports/funds/export/pdf")
                        .with(authOf(admin)).param("maxFloor", "31"))
                .andExpect(status().isBadRequest());
        for (String badFundId : List.of("0", "-1", "999999")) {
            mockMvc.perform(get("/admin/reports/funds/export/pdf")
                            .with(authOf(admin)).param("fundId", badFundId))
                    .andExpect(status().isBadRequest());
        }

        // Tham số sai kiểu không được nổ 500
        mockMvc.perform(get("/admin/reports/funds").with(authOf(admin)).param("fromDate", "invalid-date"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/admin/reports/funds").with(authOf(admin)).param("minFloor", "abc"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/admin/reports/funds").with(authOf(admin)).param("publicMode", "not-a-bool"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void debtReportRejectsInvalidPeriodWithoutRenderingNullHeadingAndBadRequestOnExports() throws Exception {
        // TC-P38-NEG-06 / R38-05 (Low — giữ nguyên kiểm tra): tiêu đề HTML không được in "13/null" hoặc "null/1999"
        User admin = activeAccount(UserRole.ROLE_ADMIN);

        mockMvc.perform(get("/admin/reports/debt")
                        .with(authOf(admin))
                        .param("periodMonth", "13"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/debt-report"))
                .andExpect(model().attributeExists("errorMessage"))
                .andExpect(model().attribute("unpaidInvoices", List.of()))
                .andExpect(content().string(not(containsString("/null"))));

        mockMvc.perform(get("/admin/reports/debt")
                        .with(authOf(admin))
                        .param("periodYear", "1999"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/debt-report"))
                .andExpect(model().attributeExists("errorMessage"))
                .andExpect(model().attribute("unpaidInvoices", List.of()))
                .andExpect(content().string(not(containsString("null/"))));

        mockMvc.perform(get("/admin/reports/debt")
                        .with(authOf(admin))
                        .param("periodMonth", "12")
                        .param("periodYear", "2026")
                        .param("roomNumber", "A".repeat(25)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/debt-report"));

        mockMvc.perform(get("/admin/reports/debt").with(authOf(admin)).param("periodMonth", "abc"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/admin/reports/debt/export/excel")
                        .with(authOf(admin)).param("periodMonth", "0").param("periodYear", "2026"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/admin/reports/debt/export/pdf")
                        .with(authOf(admin)).param("periodMonth", "12").param("periodYear", "2019"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/admin/reports/debt/export/pdf")
                        .with(authOf(admin)).param("periodMonth", "12").param("periodYear", "2101"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void emptyReportsRenderCleanlyAndExportValidDocumentsAcrossAllSixRoutes() throws Exception {
        // TC-P38-EDGE-01: phủ cả 6 endpoint (cả publicMode=true & false)
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        CampaignFund emptyFund = createFund(admin, "Quỹ chưa có ai đóng");

        for (String mode : List.of("true", "false")) {
            mockMvc.perform(get("/admin/reports/funds")
                            .with(authOf(admin))
                            .param("fundId", String.valueOf(emptyFund.getId()))
                            .param("publicMode", mode))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("Chưa có đóng góp phù hợp")));

            MvcResult emptyFundExcel = mockMvc.perform(get("/admin/reports/funds/export/excel")
                            .with(authOf(admin))
                            .param("fundId", String.valueOf(emptyFund.getId()))
                            .param("publicMode", mode))
                    .andExpect(status().isOk())
                    .andReturn();
            assertFalse(extractAllExcelText(emptyFundExcel.getResponse().getContentAsByteArray()).isBlank());

            MvcResult emptyFundPdf = mockMvc.perform(get("/admin/reports/funds/export/pdf")
                            .with(authOf(admin))
                            .param("fundId", String.valueOf(emptyFund.getId()))
                            .param("publicMode", mode))
                    .andExpect(status().isOk())
                    .andReturn();
            PdfReader fundReader = new PdfReader(emptyFundPdf.getResponse().getContentAsByteArray());
            try {
                assertTrue(fundReader.getNumberOfPages() >= 1);
            } finally {
                fundReader.close();
            }
        }

        mockMvc.perform(get("/admin/reports/debt")
                        .with(authOf(admin)).param("periodMonth", "1").param("periodYear", "2025"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Không có khoản nợ trong kỳ")));

        MvcResult emptyDebtExcel = mockMvc.perform(get("/admin/reports/debt/export/excel")
                        .with(authOf(admin)).param("periodMonth", "1").param("periodYear", "2025"))
                .andExpect(status().isOk())
                .andReturn();
        assertFalse(extractAllExcelText(emptyDebtExcel.getResponse().getContentAsByteArray()).isBlank());

        MvcResult emptyDebtPdf = mockMvc.perform(get("/admin/reports/debt/export/pdf")
                        .with(authOf(admin)).param("periodMonth", "1").param("periodYear", "2025"))
                .andExpect(status().isOk())
                .andReturn();
        PdfReader debtReader = new PdfReader(emptyDebtPdf.getResponse().getContentAsByteArray());
        try {
            assertTrue(debtReader.getNumberOfPages() >= 1);
        } finally {
            debtReader.close();
        }
    }

    @Test
    void leapYearDateFilterAndDefaultDebtPeriodWithRoomStripWorkProperly() throws Exception {
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        YearMonth nowVn = YearMonth.now(ZoneId.of("Asia/Ho_Chi_Minh"));

        mockMvc.perform(get("/admin/reports/funds")
                        .with(authOf(admin))
                        .param("fromDate", "2028-02-29")
                        .param("toDate", "2028-02-29")
                        .param("minFloor", "1")
                        .param("maxFloor", "30")
                        .param("publicMode", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/fund-report"));

        mockMvc.perform(get("/admin/reports/debt")
                        .with(authOf(admin))
                        .param("roomNumber", "  P.601  "))
                .andExpect(status().isOk())
                .andExpect(model().attribute("periodMonth", nowVn.getMonthValue()))
                .andExpect(model().attribute("periodYear", nowVn.getYear()))
                .andExpect(model().attribute("roomNumber", "P.601"));
    }

    @Test
    void storedAndReflectedXssPayloadsAreEscapedAcrossReportViews() throws Exception {
        // TC-P38-SEC-07 & TC-P38-SEC-09
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        Apartment apartment = fixtures.apartment();
        CampaignFund fund = createFund(admin, "Quỹ test XSS");
        String xss = "<script>alert('report')</script>";

        fundContributionService.record(
                new FundContributionForm(
                        fund.getId(), apartment.getId(), xss,
                        new BigDecimal("50000.00"), PaymentMethod.CASH, null),
                admin.getId(), "127.0.0.1");
        entityManager.flush();
        entityManager.clear();

        for (String mode : List.of("true", "false")) {
            mockMvc.perform(get("/admin/reports/funds")
                            .with(authOf(admin))
                            .param("fundId", String.valueOf(fund.getId()))
                            .param("publicMode", mode))
                    .andExpect(status().isOk())
                    .andExpect(content().string(not(containsString(xss))))
                    .andExpect(content().string(containsString("&lt;script&gt;alert(&#39;report&#39;)&lt;/script&gt;")));
        }

        mockMvc.perform(get("/admin/reports/debt")
                        .with(authOf(admin))
                        .param("roomNumber", xss))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(xss))));
    }

    @Test
    void decimalContributionsDoNotMismatchTotalOnFundReportHtml() throws Exception {
        // TC-P38-INV-02 / R38-04 (D6a): PDF/Excel đã được P37 sửa, riêng fund-report.html vẫn làm tròn 0 số thập phân
        // gây lệch tổng 200,001 đ trong khi từng dòng hiển thị 100,000 đ.
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        Apartment apt1 = fixtures.apartment(6);
        Apartment apt2 = fixtures.apartment(7);
        CampaignFund fund = createFund(admin, "Quỹ đối soát thập phân HTML");

        fundContributionService.record(
                new FundContributionForm(fund.getId(), apt1.getId(), "Hộ 1",
                        new BigDecimal("100000.40"), PaymentMethod.CASH, null),
                admin.getId(), "127.0.0.1");
        fundContributionService.record(
                new FundContributionForm(fund.getId(), apt2.getId(), "Hộ 2",
                        new BigDecimal("100000.40"), PaymentMethod.CASH, null),
                admin.getId(), "127.0.0.1");
        entityManager.flush();
        entityManager.clear();

        MvcResult result = mockMvc.perform(get("/admin/reports/funds")
                        .with(authOf(admin))
                        .param("fundId", String.valueOf(fund.getId()))
                        .param("publicMode", "true"))
                .andExpect(status().isOk())
                .andReturn();

        String html = result.getResponse().getContentAsString();
        assertFalse(html.contains("200,001") || html.contains("200.001"),
                "HTML fund-report.html làm tròn tổng thành 200,001 đ trong khi từng dòng là 100,000 đ (R38-04)");
    }

    @Test
    void debtRoomLookupTreatsSqlWildcardsLiterally() throws Exception {
        // BUG-NEW-05 (US-011 AC 2): nhập "%" hoặc "_" không được khớp mọi hóa đơn toàn tòa nhà.
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        Apartment apt = fixtures.apartment(10);
        createUnpaidInvoice(apt, 12, 2026, LocalDate.of(2026, 12, 28));
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/admin/reports/debt")
                        .with(authOf(admin))
                        .param("periodMonth", "12")
                        .param("periodYear", "2026")
                        .param("roomNumber", "%"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("paymentHistory", hasSize(0)));

        mockMvc.perform(get("/admin/reports/debt")
                        .with(authOf(admin))
                        .param("periodMonth", "12")
                        .param("periodYear", "2026")
                        .param("roomNumber", "_"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("paymentHistory", hasSize(0)));
    }

    @Test
    void debtReportDoesNotRenderMisleadingEmptyHistoryWhenPeriodIsInvalid() throws Exception {
        // BUG-NEW-06 (D5 — Medium, US-011): khi kỳ thu sai (tháng 13), không được hiển thị empty-state
        // "Không có khoản nợ trong kỳ" / "Chưa có lịch sử nộp phí" gây hiểu nhầm cho BQT.
        User admin = activeAccount(UserRole.ROLE_ADMIN);
        Apartment apt = fixtures.apartment(11);
        createUnpaidInvoice(apt, 12, 2026, LocalDate.of(2026, 12, 28));
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/admin/reports/debt")
                        .with(authOf(admin))
                        .param("periodMonth", "13")
                        .param("periodYear", "2026")
                        .param("roomNumber", apt.getRoomNumber()))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/debt-report"))
                .andExpect(model().attributeExists("errorMessage"))
                .andExpect(content().string(not(containsString("Không có khoản nợ trong kỳ"))))
                .andExpect(content().string(not(containsString("Chưa có lịch sử nộp phí"))));
    }

    private User activeAccount(UserRole role) {
        return fixtures.account(uniqueUsername(), role, true);
    }

    private CampaignFund createFund(User creator, String name) {
        long seq = SEQ.getAndIncrement();
        CampaignFund fund = new CampaignFund(
                "QREP-" + seq,
                name,
                LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(15),
                "Mục đích báo cáo",
                "Ban Quản trị BlueMoon",
                new BigDecimal("20000000.00"),
                creator);
        fund.setStatus(CampaignFundStatus.ACTIVE);
        return campaignFundRepository.saveAndFlush(fund);
    }

    private Invoice createUnpaidInvoice(Apartment apartment, int month, int year, LocalDate dueDate) {
        long seq = SEQ.getAndIncrement();
        FeeType fee = feeTypeRepository.saveAndFlush(new FeeType(
                "FEE-REP-" + seq,
                "Phí dịch vụ báo cáo",
                FeeCategory.SERVICE_MANDATORY,
                new BigDecimal("8500.00"),
                null));
        BigDecimal total = AREA_TYPICAL.multiply(new BigDecimal("8500.00")).setScale(2, RoundingMode.HALF_UP);
        Invoice invoice = invoiceRepository.saveAndFlush(new Invoice(
                "BILL-REP-" + year + month + "-" + apartment.getId() + "-" + seq,
                apartment,
                month,
                year,
                AREA_TYPICAL,
                total,
                dueDate));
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

    private static String extractAllExcelText(byte[] bytes) throws Exception {
        DataFormatter formatter = new DataFormatter();
        StringBuilder sb = new StringBuilder();
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                for (Row row : sheet) {
                    for (Cell cell : row) {
                        sb.append(formatter.formatCellValue(cell)).append('\t');
                    }
                    sb.append('\n');
                }
            }
        }
        return sb.toString();
    }

    private static String extractAllPdfText(PdfReader reader) throws Exception {
        PdfTextExtractor extractor = new PdfTextExtractor(reader);
        StringBuilder sb = new StringBuilder();
        for (int page = 1; page <= reader.getNumberOfPages(); page++) {
            sb.append(extractor.getTextFromPage(page)).append('\n');
        }
        return sb.toString();
    }
}
