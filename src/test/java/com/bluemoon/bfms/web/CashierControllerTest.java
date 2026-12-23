package com.bluemoon.bfms.web;

import com.bluemoon.bfms.dto.InvoiceSummaryView;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.AuditLog;
import com.bluemoon.bfms.model.FeeCategory;
import com.bluemoon.bfms.model.FeeType;
import com.bluemoon.bfms.model.Invoice;
import com.bluemoon.bfms.model.InvoiceItem;
import com.bluemoon.bfms.model.PaymentStatus;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.model.UserRole;
import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.FeeTypeRepository;
import com.bluemoon.bfms.repository.InvoiceItemRepository;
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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.hasEntry;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Kiểm tra #107/#108 qua route, Spring Security và giao dịch H2 cô lập. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:cashier;MODE=PostgreSQL",
        "spring.thymeleaf.prefix=classpath:/cashier-test-views/",
        "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CashierControllerTest {
    @Autowired private MockMvc mvc;
    @Autowired private ApartmentRepository apartments;
    @Autowired private FeeTypeRepository fees;
    @Autowired private InvoiceRepository invoices;
    @Autowired private InvoiceItemRepository items;
    @Autowired private PersonRepository persons;
    @Autowired private UserRepository users;
    @Autowired private ReceiptRepository receipts;
    @MockitoSpyBean private AuditLogRepository audits;

    @Test
    void searchesPaysAndDownloadsVietnameseReceiptTwice() throws Exception {
        Invoice invoice = invoice("P.601", "A");
        User cashier = actor("cashier-a", UserRole.ROLE_CASHIER, true);
        var auth = authentication(auth(cashier, UserRole.ROLE_CASHIER));
        mvc.perform(get("/cashier/payments").param("q", "p.601").with(auth))
                .andExpect(status().isOk()).andExpect(view().name("cashier/payment"))
                .andExpect(model().attribute("invoices", hasSize(1)))
                .andExpect(model().attribute("paidInvoices", hasSize(0)))
                .andExpect(model().attributeExists("totalsByApartment", "paymentForm", "paymentMethods"));

        String code = "REC-INV-" + invoice.getId();
        mvc.perform(payment(invoice).with(auth).with(csrf()))
                .andExpect(redirectedUrl("/cashier/payments?q=P.601"))
                .andExpect(flash().attribute("receiptCode", code));
        assertEquals(PaymentStatus.PAID, invoices.findById(invoice.getId()).orElseThrow().getPaymentStatus());
        var receipt = receipts.findByInvoice_Id(invoice.getId()).orElseThrow();
        assertEquals(code, receipt.getReceiptCode());
        assertNull(receipt.getFundContributionId());
        assertEquals(new BigDecimal("400000.00"), receipt.getTotalAmount());

        Invoice stillUnpaid = invoices.save(new Invoice("TEST-A-NOV", invoice.getApartment(), 11, 2026,
                new BigDecimal("80.00"), new BigDecimal("90000.00"), LocalDate.of(2026, 11, 30)));
        var lookup = mvc.perform(get("/cashier/payments").param("q", " p.601 ").with(auth))
                .andExpect(status().isOk())
                .andExpect(model().attribute("invoices", hasSize(1)))
                .andExpect(model().attribute("paidInvoices", hasSize(1)))
                .andExpect(model().attribute("totalsByApartment",
                        hasEntry(invoice.getApartment().getId(), new BigDecimal("90000.00"))))
                .andReturn().getModelAndView().getModel();
        InvoiceSummaryView paid = (InvoiceSummaryView) ((List<?>) lookup.get("paidInvoices")).getFirst();
        InvoiceSummaryView unpaid = (InvoiceSummaryView) ((List<?>) lookup.get("invoices")).getFirst();
        assertEquals(invoice.getId(), paid.invoiceId());
        assertEquals(code, paid.receiptCode());
        assertEquals(stillUnpaid.getId(), unpaid.invoiceId());
        assertNull(unpaid.receiptCode());

        mvc.perform(payment(invoice).with(auth).with(csrf())).andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value(
                        "Hóa đơn đã thay đổi hoặc đã được thanh toán. Vui lòng tải lại."));
        mvc.perform(payment(invoice).with(auth).with(csrf())
                        .header("Accept", "text/html,application/xhtml+xml"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cashier/payments?q=P.601"))
                .andExpect(flash().attribute("errorMessage",
                        "Hóa đơn đã thay đổi hoặc đã được thanh toán. Vui lòng tải lại."));
        mvc.perform(payment(invoice).with(auth)).andExpect(status().isForbidden());

        for (int count = 0; count < 2; count++) {
            byte[] bytes = mvc.perform(get("/cashier/payments/receipts/{code}/pdf", paid.receiptCode()).with(auth))
                    .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_PDF))
                    .andReturn().getResponse().getContentAsByteArray();
            PdfReader reader = new PdfReader(bytes);
            try {
                String text = new PdfTextExtractor(reader).getTextFromPage(1);
                assertTrue(text.contains("PHIẾU THU PHÍ BẮT BUỘC"));
                assertTrue(text.contains("Nguyễn An"));
                assertTrue(text.contains("400.000"));
                assertTrue(text.contains("NGƯỜI NỘP TIỀN"));
                assertTrue(text.contains("THỦ QUỸ"));
            } finally {
                reader.close();
            }
        }
        assertEquals(1, audits.findAllByEntityNameAndEntityIdOrderByCreatedAtDescIdDesc(
                "Invoice", invoice.getId()).size());
    }

    @Test
    void blocksInvalidActorsAndRollsBackAfterAuditFailure() throws Exception {
        Invoice invoice = invoice("P.602", "B");
        User cashier = actor("cashier-b", UserRole.ROLE_CASHIER, true);
        User inactive = actor("inactive-b", UserRole.ROLE_CASHIER, false);
        User resident = actor("resident-b", UserRole.ROLE_RESIDENT, true);

        mvc.perform(get("/cashier/payments").with(authentication(auth(resident, UserRole.ROLE_RESIDENT))))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin/users").with(authentication(auth(cashier, UserRole.ROLE_CASHIER))))
                .andExpect(status().isForbidden());
        mvc.perform(payment(invoice).with(authentication(auth(inactive, UserRole.ROLE_CASHIER))).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/cashier/payments/{id}/pay", invoice.getId())
                        .with(authentication(auth(cashier, UserRole.ROLE_CASHIER))).with(csrf()))
                .andExpect(status().isBadRequest());
        doThrow(new DataIntegrityViolationException("audit fixture failure")).when(audits)
                .save(argThat((AuditLog log) -> invoice.getId().equals(log.getEntityId())));
        mvc.perform(payment(invoice).with(authentication(auth(cashier, UserRole.ROLE_CASHIER))).with(csrf()))
                .andExpect(status().isInternalServerError());
        assertEquals(PaymentStatus.UNPAID, invoices.findById(invoice.getId()).orElseThrow().getPaymentStatus());
        assertTrue(receipts.findByInvoice_Id(invoice.getId()).isEmpty());
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder payment(Invoice invoice) {
        return post("/cashier/payments/{id}/pay", invoice.getId())
                .param("expectedVersion", invoice.getVersion().toString())
                .param("paymentMethod", "CASH").param("payerName", " Nguyễn An ").param("q", "P.601");
    }

    private UsernamePasswordAuthenticationToken auth(User user, UserRole authority) {
        return new UsernamePasswordAuthenticationToken(new AuthenticatedPrincipal(user.getId(), user.getUsername()),
                null, List.of(new SimpleGrantedAuthority(authority.name())));
    }

    private User actor(String username, UserRole role, boolean active) {
        Person person = persons.save(new Person("Nhân viên mẫu", null, "0900000000", username + "@example.test"));
        User user = new User(username, "test-hash", person, role);
        user.updateAccount(username, role, active);
        return users.save(user);
    }

    private Invoice invoice(String room, String suffix) {
        BigDecimal area = new BigDecimal("80.00");
        BigDecimal total = new BigDecimal("400000.00");
        Apartment apartment = apartments.save(new Apartment(room, 6, area, ApartmentType.RESIDENTIAL));
        FeeType fee = fees.save(new FeeType("DV-" + suffix, "Phí dịch vụ",
                FeeCategory.SERVICE_MANDATORY, new BigDecimal("5000.00"), null));
        Invoice invoice = invoices.save(new Invoice("TEST-" + suffix, apartment, 12, 2026,
                area, total, LocalDate.of(2026, 12, 31)));
        items.save(new InvoiceItem(invoice, fee, fee.getFeeName(), area, fee.getUnitPrice(), total));
        return invoice;
    }
}
