package com.bluemoon.bfms.web;

import com.bluemoon.bfms.BaseTest;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.Invoice;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.model.UserRole;
import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.InvoiceRepository;
import com.bluemoon.bfms.security.AuthenticatedPrincipal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BillingControllerTest extends BaseTest {
    @Autowired private ApartmentRepository apartments;
    @Autowired private InvoiceRepository invoices;

    @Test
    void rendersMonthlyGenerationFormAndInvoiceStatement() throws Exception {
        User admin = fixtures.admin();
        String roomNumber = "US006-" + UUID.randomUUID().toString().substring(0, 8);
        BigDecimal area = new BigDecimal("83.50");
        Apartment apartment = apartments.save(new Apartment(roomNumber, 6, area, ApartmentType.RESIDENTIAL));
        String invoiceCode = "BILL-202612-" + apartment.getId();
        invoices.save(new Invoice(invoiceCode, apartment, 12, 2026,
                area, new BigDecimal("420000.00"), LocalDate.of(2026, 12, 31)));
        Apartment paidApartment = apartments.save(new Apartment(
                "US006-" + UUID.randomUUID().toString().substring(0, 8), 7, area, ApartmentType.RESIDENTIAL));
        Invoice paidInvoice = new Invoice("BILL-202612-" + paidApartment.getId(), paidApartment, 12, 2026,
                area, new BigDecimal("420000.00"), LocalDate.of(2026, 12, 31));
        paidInvoice.markPaid(admin, OffsetDateTime.now());
        invoices.save(paidInvoice);

        var auth = authentication(new UsernamePasswordAuthenticationToken(
                new AuthenticatedPrincipal(admin.getId(), admin.getUsername()),
                null,
                List.of(new SimpleGrantedAuthority(UserRole.ROLE_ADMIN.name()))));

        mockMvc.perform(get("/admin/invoices")
                        .param("periodMonth", "12")
                        .param("periodYear", "2026")
                        .with(auth))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Lập bảng kê tháng")))
                .andExpect(content().string(containsString("method=\"post\"")))
                .andExpect(content().string(containsString("name=\"_csrf\"")))
                .andExpect(content().string(containsString("Mã hóa đơn")))
                .andExpect(content().string(containsString(invoiceCode)))
                .andExpect(content().string(containsString(roomNumber)))
                .andExpect(content().string(containsString("83.50 m²")))
                .andExpect(content().string(containsString("Chưa nộp")))
                .andExpect(content().string(containsString("Đã nộp")));
    }

    @Test
    void showsValidationErrorsWhenMonthlyPeriodIsInvalid() throws Exception {
        User admin = fixtures.admin();
        var auth = authentication(new UsernamePasswordAuthenticationToken(
                new AuthenticatedPrincipal(admin.getId(), admin.getUsername()),
                null,
                List.of(new SimpleGrantedAuthority(UserRole.ROLE_ADMIN.name()))));

        mockMvc.perform(post("/admin/invoices/generate")
                        .param("periodMonth", "0")
                        .param("periodYear", "2026")
                        .param("dueDate", "2026-12-31")
                        .with(auth)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tháng kỳ thu phải từ 1 đến 12.")));
    }
}
