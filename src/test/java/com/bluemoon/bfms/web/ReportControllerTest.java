package com.bluemoon.bfms.web;

import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.CampaignFund;
import com.bluemoon.bfms.model.FundContribution;
import com.bluemoon.bfms.model.Household;
import com.bluemoon.bfms.model.Invoice;
import com.bluemoon.bfms.model.PaymentMethod;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.model.Receipt;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.model.UserRole;
import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.CampaignFundRepository;
import com.bluemoon.bfms.repository.FundContributionRepository;
import com.bluemoon.bfms.repository.HouseholdRepository;
import com.bluemoon.bfms.repository.InvoiceRepository;
import com.bluemoon.bfms.repository.PersonRepository;
import com.bluemoon.bfms.repository.ReceiptRepository;
import com.bluemoon.bfms.repository.UserRepository;
import com.bluemoon.bfms.security.AuthenticatedPrincipal;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Kiểm thử MockMvc cho {@link com.bluemoon.bfms.controller.ReportController} (#P34 / US-011).
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:report_test;MODE=PostgreSQL",
        "spring.thymeleaf.prefix=classpath:/report-test-views/",
        "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ReportControllerTest {
    @Autowired private MockMvc mvc;
    @Autowired private ApartmentRepository apartments;
    @Autowired private HouseholdRepository households;
    @Autowired private InvoiceRepository invoices;
    @Autowired private ReceiptRepository receipts;
    @Autowired private CampaignFundRepository campaignFunds;
    @Autowired private FundContributionRepository fundContributions;
    @Autowired private PersonRepository persons;
    @Autowired private UserRepository users;

    @Test
    void enforcesRbacAndRedirectsIndexForAdminAndAccountant() throws Exception {
        User admin = createUser("report-admin", UserRole.ROLE_ADMIN);
        User accountant = createUser("report-acc", UserRole.ROLE_ACCOUNTANT);
        User cashier = createUser("report-cashier", UserRole.ROLE_CASHIER);
        User resident = createUser("report-resident", UserRole.ROLE_RESIDENT);

        mvc.perform(get("/admin/reports").with(auth(admin)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/reports/debt"));

        mvc.perform(get("/admin/reports/debt").with(auth(accountant)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/debt-report"));

        mvc.perform(get("/admin/reports/debt").with(auth(cashier)))
                .andExpect(status().isForbidden());

        mvc.perform(get("/admin/reports/debt").with(auth(resident)))
                .andExpect(status().isForbidden());
    }

    @Test
    void debtReportShowsUnpaidAndHistoryAndHandlesInvalidPeriodGracefully() throws Exception {
        User accountant = createUser("report-acc-2", UserRole.ROLE_ACCOUNTANT);
        seedSampleInvoices(accountant);

        mvc.perform(get("/admin/reports/debt")
                        .param("periodMonth", "12")
                        .param("periodYear", "2026")
                        .param("roomNumber", "P.601")
                        .with(auth(accountant)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/debt-report"))
                .andExpect(model().attribute("periodMonth", 12))
                .andExpect(model().attribute("periodYear", 2026))
                .andExpect(model().attribute("roomNumber", "P.601"))
                .andExpect(model().attributeExists("debtSummary"))
                .andExpect(model().attribute("unpaidInvoices", hasSize(1)))
                .andExpect(model().attribute("paymentHistory", hasSize(1)));

        mvc.perform(get("/admin/reports/debt")
                        .param("periodMonth", "13")
                        .param("periodYear", "2026")
                        .with(auth(accountant)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/debt-report"))
                .andExpect(model().attributeExists("errorMessage"))
                .andExpect(model().attribute("unpaidInvoices", hasSize(0)))
                .andExpect(model().attribute("paymentHistory", hasSize(0)));
    }

    @Test
    void exportEndpointsReturnFilesWithProperHeadersAndRejectInvalidPeriodWith400() throws Exception {
        User admin = createUser("report-admin-3", UserRole.ROLE_ADMIN);
        seedSampleInvoices(admin);

        mvc.perform(get("/admin/reports/debt/export/excel")
                        .param("periodMonth", "12")
                        .param("periodYear", "2026")
                        .with(auth(admin)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        containsString("bao-cao-no-phi-2026-12.xlsx")));

        mvc.perform(get("/admin/reports/debt/export/pdf")
                        .param("periodMonth", "12")
                        .param("periodYear", "2026")
                        .param("roomNumber", "P.601")
                        .with(auth(admin)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        containsString("bao-cao-no-phi-2026-12.pdf")));

        mvc.perform(get("/admin/reports/debt/export/excel")
                        .param("periodMonth", "0")
                        .param("periodYear", "2026")
                        .with(auth(admin)))
                .andExpect(status().isBadRequest());

        mvc.perform(get("/admin/reports/debt/export/pdf")
                        .param("periodMonth", "12")
                        .param("periodYear", "2019")
                        .with(auth(admin)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void fundReportSupportsPublicModeFilterValidationAndExports() throws Exception {
        User accountant = createUser("report-fund-acc", UserRole.ROLE_ACCOUNTANT);
        User cashier = createUser("report-fund-cashier", UserRole.ROLE_CASHIER);
        CampaignFund fund = seedSampleFundContributions(accountant);

        mvc.perform(get("/admin/reports/funds").with(auth(cashier)))
                .andExpect(status().isForbidden());

        mvc.perform(get("/admin/reports/funds")
                        .param("fundId", fund.getId().toString())
                        .param("minFloor", "6")
                        .param("maxFloor", "10")
                        .param("publicMode", "true")
                        .with(auth(accountant)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/fund-report"))
                .andExpect(model().attributeExists("fundSummary"))
                .andExpect(model().attribute("contributions", hasSize(1)))
                .andExpect(content().string(containsString("Lê Bình Mẫu")))
                .andExpect(content().string(containsString("P.602")))
                .andExpect(content().string(not(containsString("P.603"))))
                .andExpect(content().string(not(containsString("Nguyễn Văn Không"))))
                .andExpect(content().string(not(containsString("001099887766"))))
                .andExpect(content().string(not(containsString("0977665544"))));

        mvc.perform(get("/admin/reports/funds")
                        .param("minFloor", "10")
                        .param("maxFloor", "5")
                        .with(auth(accountant)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/fund-report"))
                .andExpect(model().attributeExists("errorMessage"))
                .andExpect(model().attribute("contributions", hasSize(0)));

        mvc.perform(get("/admin/reports/funds/export/excel")
                        .param("fundId", fund.getId().toString())
                        .param("publicMode", "true")
                        .with(auth(accountant)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        containsString("bao-cao-quy-tu-nguyen-cong-khai-")));

        byte[] pdfBytes = mvc.perform(get("/admin/reports/funds/export/pdf")
                        .param("fundId", fund.getId().toString())
                        .param("publicMode", "true")
                        .with(auth(accountant)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        containsString("bao-cao-quy-tu-nguyen-cong-khai-")))
                .andReturn().getResponse().getContentAsByteArray();

        try (PdfReader reader = new PdfReader(pdfBytes)) {
            String text = new PdfTextExtractor(reader).getTextFromPage(1);
            assertFalse(text.contains("001099887766"));
            assertFalse(text.contains("0977665544"));
            assertTrue(text.contains("TỔ DÂN PHỐ"));
            assertTrue(text.contains("BAN QUẢN TRỊ"));
        }

        mvc.perform(get("/admin/reports/funds/export/excel")
                        .param("fromDate", "2026-12-20")
                        .param("toDate", "2026-12-10")
                        .with(auth(accountant)))
                .andExpect(status().isBadRequest());

        mvc.perform(get("/admin/reports/funds/export/pdf")
                        .param("minFloor", "31")
                        .with(auth(accountant)))
                .andExpect(status().isBadRequest());
    }

    private CampaignFund seedSampleFundContributions(User actor) {
        Apartment apt602 = apartments.save(new Apartment(
                "P.602", 6, new BigDecimal("85.00"), ApartmentType.RESIDENTIAL));
        Apartment apt603 = apartments.save(new Apartment(
                "P.603", 6, new BigDecimal("85.00"), ApartmentType.RESIDENTIAL));

        Person head602 = persons.save(new Person(
                "Lê Bình Mẫu", "001099887766", "0977665544", null));
        households.save(new Household(apt602, head602, "HK-FUND-602", LocalDate.of(2026, 10, 1)));

        CampaignFund fund = campaignFunds.save(new CampaignFund(
                "FUND-RPT-01", "Quỹ Đền Ơn Đáp Nghĩa",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                null, null, new BigDecimal("5000000.00"), actor));

        FundContribution positive = fundContributions.save(new FundContribution(
                fund, apt602, "Lê Bình Mẫu", new BigDecimal("500000.00"),
                PaymentMethod.CASH, null, actor));
        receipts.save(Receipt.forVoluntaryContribution("REC-FUND-RPT-1", positive));

        FundContribution zero = fundContributions.save(new FundContribution(
                fund, apt603, "Nguyễn Văn Không", BigDecimal.ZERO,
                PaymentMethod.CASH, null, actor));
        receipts.save(Receipt.forVoluntaryContribution("REC-FUND-RPT-2", zero));
        return fund;
    }

    private void seedSampleInvoices(User cashier) {
        Apartment apt601 = apartments.save(new Apartment(
                "P.601", 6, new BigDecimal("75.50"), ApartmentType.RESIDENTIAL));
        Apartment apt602 = apartments.save(new Apartment(
                "P.602", 6, new BigDecimal("85.00"), ApartmentType.RESIDENTIAL));

        Person head602 = persons.save(new Person(
                "Lê Bình Mẫu", "000000000092", "0900000092", null));
        households.save(new Household(apt602, head602, "HK-RPT-602", LocalDate.of(2026, 10, 1)));

        Invoice paid601 = new Invoice("INV-RPT-601", apt601, 12, 2026,
                new BigDecimal("75.50"), new BigDecimal("1170250.00"), LocalDate.of(2026, 12, 15));
        paid601.markPaid(cashier, OffsetDateTime.of(2026, 12, 5, 9, 0, 0, 0, ZoneOffset.UTC));
        paid601 = invoices.save(paid601);
        receipts.save(Receipt.forMandatoryInvoice(
                "REC-RPT-601", paid601, "Trần Lan Mẫu",
                paid601.getTotalAmount(), PaymentMethod.CASH, cashier));

        invoices.save(new Invoice("INV-RPT-602", apt602, 12, 2026,
                new BigDecimal("85.00"), new BigDecimal("1317500.00"), LocalDate.of(2026, 12, 15)));
    }

    private User createUser(String username, UserRole role) {
        String suffix = String.format("%04d", Math.abs(username.hashCode()) % 10000);
        Person person = persons.save(new Person(
                username, null, "098888" + suffix, username + "@example.test"));
        return users.save(new User(username, "hash", person, role));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor auth(User user) {
        AuthenticatedPrincipal principal = new AuthenticatedPrincipal(
                user.getId(), user.getUsername());
        var token = new UsernamePasswordAuthenticationToken(
                principal, "n/a", List.of(new SimpleGrantedAuthority(user.getRole().name())));
        return authentication(token);
    }
}
