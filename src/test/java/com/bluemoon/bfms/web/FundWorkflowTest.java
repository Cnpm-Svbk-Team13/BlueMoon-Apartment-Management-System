package com.bluemoon.bfms.web;

import com.bluemoon.bfms.dto.CampaignFundForm;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.CampaignFundStatus;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.model.ReceiptType;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.model.UserRole;
import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.CampaignFundRepository;
import com.bluemoon.bfms.repository.FundContributionRepository;
import com.bluemoon.bfms.repository.InvoiceRepository;
import com.bluemoon.bfms.repository.PersonRepository;
import com.bluemoon.bfms.repository.ReceiptRepository;
import com.bluemoon.bfms.repository.UserRepository;
import com.bluemoon.bfms.security.AuthenticatedPrincipal;
import com.bluemoon.bfms.service.CampaignFundService;
import com.bluemoon.bfms.service.FundContributionService;
import com.bluemoon.bfms.dto.FundContributionForm;
import com.bluemoon.bfms.model.PaymentMethod;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** US-008/009 qua route, RBAC và giao dịch H2 cô lập. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:fund_workflow;MODE=PostgreSQL",
        "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FundWorkflowTest {
    @Autowired private MockMvc mvc;
    @Autowired private CampaignFundService campaigns;
    @Autowired private FundContributionService collection;
    @Autowired private CampaignFundRepository funds;
    @Autowired private FundContributionRepository contributions;
    @Autowired private InvoiceRepository invoices;
    @Autowired private ReceiptRepository receipts;
    @Autowired private PersonRepository persons;
    @Autowired private UserRepository users;
    @Autowired private ApartmentRepository apartments;

    @Test
    void overdueActiveFundStillAcceptsZeroAndStopsWhenManuallyClosed() throws Exception {
        var manager = actor("fund_manager", UserRole.ROLE_ACCOUNTANT);
        var cashier = actor("fund_cashier", UserRole.ROLE_CASHIER);
        var today = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        var apartment = apartments.save(new Apartment("P.801", 8, new BigDecimal("70.00"),
                ApartmentType.RESIDENTIAL));

        mvc.perform(post("/admin/funds").with(authentication(auth(manager))).with(csrf())
                        .param("fundName", "Ủng hộ cư dân")
                        .param("startDate", today.minusDays(2).toString())
                        .param("endDate", today.minusDays(1).toString()))
                .andExpect(redirectedUrl("/admin/funds"));
        var fund = funds.findAllByOrderByStartDateDescIdDesc().stream()
                .filter(candidate -> candidate.getFundName().equals("Ủng hộ cư dân")).findFirst().orElseThrow();
        assertTrue(campaigns.list(manager.getId()).stream()
                .anyMatch(row -> row.fund().getId().equals(fund.getId()) && row.overdue()));
        assertTrue(collection.options(" p.80 ", cashier.getId()).activeFunds().stream()
                .anyMatch(candidate -> candidate.getId().equals(fund.getId())));
        assertEquals(apartment.getId(), collection.options(" p.80 ", cashier.getId()).apartments().getFirst().id());
        long invoiceCount = invoices.count();

        var response = mvc.perform(post("/cashier/funds/contributions").with(authentication(auth(cashier))).with(csrf())
                        .param("fundId", fund.getId().toString())
                        .param("apartmentId", apartment.getId().toString())
                        .param("amount", "0")
                        .param("contributorName", "Nguyễn An")
                        .param("paymentMethod", "CASH"))
                .andExpect(redirectedUrl("/cashier/funds"))
                .andExpect(flash().attributeExists("receiptCode")).andReturn();
        String code = (String) response.getFlashMap().get("receiptCode");
        var receipt = receipts.findByReceiptCodeAndReceiptType(code, ReceiptType.VOLUNTARY_FUND).orElseThrow();
        assertNull(receipt.getInvoice());
        assertNotNull(receipt.getFundContributionId());
        assertEquals(0, receipt.getTotalAmount().compareTo(BigDecimal.ZERO));
        assertEquals(invoiceCount, invoices.count());

        byte[] content = mvc.perform(get("/cashier/funds/receipts/{code}/pdf", code)
                        .with(authentication(auth(cashier))))
                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn().getResponse().getContentAsByteArray();
        var reader = new PdfReader(content);
        try {
            String text = new PdfTextExtractor(reader).getTextFromPage(1);
            assertTrue(text.contains("PHIẾU XÁC NHẬN ỦNG HỘ TỰ NGUYỆN"));
            assertTrue(text.contains("Nguyễn An"));
        } finally {
            reader.close();
        }
        mvc.perform(get("/cashier/payments/receipts/{code}/pdf", code).with(authentication(auth(cashier))))
                .andExpect(status().isNotFound());

        var positive = new FundContributionForm(fund.getId(), apartment.getId(), "Nguyễn An",
                new BigDecimal("12345.67"), PaymentMethod.BANK_TRANSFER, null);
        String paidCode = collection.record(positive, cashier.getId(), null);
        var paidReceipt = receipts.findByReceiptCodeAndReceiptType(paidCode, ReceiptType.VOLUNTARY_FUND)
                .orElseThrow();
        assertEquals(new BigDecimal("12345.67"), paidReceipt.getTotalAmount());
        assertEquals(PaymentMethod.BANK_TRANSFER, paidReceipt.getPaymentMethod());

        long beforeFailure = contributions.count();
        long receiptsBeforeFailure = receipts.count();
        var negative = new FundContributionForm(fund.getId(), apartment.getId(), "Nguyễn An",
                new BigDecimal("-0.01"), PaymentMethod.CASH, null);
        assertThrows(IllegalArgumentException.class, () -> collection.record(negative, cashier.getId(), null));
        // Ép lỗi ở lệnh chèn audit sau khi hai bản ghi tài chính đã được tạo trong giao dịch.
        assertThrows(DataIntegrityViolationException.class,
                () -> collection.record(positive, cashier.getId(), "x".repeat(51)));
        assertEquals(beforeFailure, contributions.count());
        assertEquals(receiptsBeforeFailure, receipts.count());
        assertEquals(invoiceCount, invoices.count());

        mvc.perform(post("/admin/funds/{id}/status", fund.getId()).param("status", "CLOSED")
                        .with(authentication(auth(cashier))).with(csrf())).andExpect(status().isForbidden());
        campaigns.changeStatus(fund.getId(), CampaignFundStatus.CLOSED, manager.getId(), null);
        assertTrue(collection.options("P.801", cashier.getId()).activeFunds().stream()
                .noneMatch(candidate -> candidate.getId().equals(fund.getId())));
        assertTrue(campaigns.list(manager.getId()).stream()
                .anyMatch(row -> row.fund().getId().equals(fund.getId()) && !row.overdue()));
        long recorded = contributions.count();
        var stale = new FundContributionForm(fund.getId(), apartment.getId(), "Nguyễn An", BigDecimal.ZERO,
                PaymentMethod.CASH, null);
        assertThrows(IllegalStateException.class, () -> collection.record(stale, cashier.getId(), null));
        assertEquals(recorded, contributions.count());
    }

    @Test
    void validatesCampaignDatesAndDoesNotWarnOnEndDate() {
        var manager = actor("fund_dates", UserRole.ROLE_ADMIN);
        var today = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        var invalid = new CampaignFundForm("Ngày đảo", today, today.minusDays(1), null, null, null);
        assertThrows(IllegalArgumentException.class, () -> campaigns.create(invalid, manager.getId(), null));
        var valid = new CampaignFundForm("Kết thúc hôm nay", today, today, null, null, null);
        campaigns.create(valid, manager.getId(), null);
        var row = campaigns.list(manager.getId()).stream()
                .filter(candidate -> candidate.fund().getFundName().equals("Kết thúc hôm nay")).findFirst().orElseThrow();
        assertFalse(row.overdue());
    }

    private User actor(String username, UserRole role) {
        var person = persons.save(new Person("Nhân viên mẫu", null, "0900000000", username + "@example.test"));
        return users.save(new User(username, "test-hash", person, role));
    }

    private UsernamePasswordAuthenticationToken auth(User user) {
        return new UsernamePasswordAuthenticationToken(new AuthenticatedPrincipal(user.getId(), user.getUsername()),
                null, List.of(new SimpleGrantedAuthority(user.getRole().name())));
    }
}
