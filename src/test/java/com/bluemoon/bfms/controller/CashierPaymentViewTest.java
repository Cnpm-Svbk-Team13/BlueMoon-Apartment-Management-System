package com.bluemoon.bfms.controller;

import com.bluemoon.bfms.BaseTest;
import com.bluemoon.bfms.dto.PaymentForm;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.FeeCategory;
import com.bluemoon.bfms.model.FeeType;
import com.bluemoon.bfms.model.Invoice;
import com.bluemoon.bfms.model.InvoiceItem;
import com.bluemoon.bfms.model.PaymentMethod;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.model.UserRole;
import com.bluemoon.bfms.repository.FeeTypeRepository;
import com.bluemoon.bfms.repository.InvoiceItemRepository;
import com.bluemoon.bfms.repository.InvoiceRepository;
import com.bluemoon.bfms.security.AuthenticatedPrincipal;
import com.bluemoon.bfms.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static com.bluemoon.bfms.fixture.TestConstants.uniqueUsername;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CashierPaymentViewTest extends BaseTest {
    @Autowired private FeeTypeRepository feeTypes;
    @Autowired private InvoiceRepository invoices;
    @Autowired private InvoiceItemRepository invoiceItems;
    @Autowired private PaymentService payments;

    @Test
    void rendersSearchUnpaidDetailsPaidReceiptAndNavigation() throws Exception {
        User cashier = fixtures.account(uniqueUsername(), UserRole.ROLE_CASHIER, true);
        Apartment apartment = fixtures.apartment();
        BigDecimal area = new BigDecimal("80.00");
        BigDecimal unitPrice = new BigDecimal("5000.00");
        BigDecimal amount = area.multiply(unitPrice);
        FeeType fee = feeTypes.saveAndFlush(new FeeType(
                "VIEW-" + UUID.randomUUID().toString().substring(0, 8),
                "Phí dịch vụ xem thử",
                FeeCategory.SERVICE_MANDATORY,
                unitPrice,
                null));

        Invoice unpaidInvoice = saveInvoice(apartment, fee, area, amount, 12);
        Invoice paidInvoice = saveInvoice(apartment, fee, area, amount, 11);
        PaymentForm payment = new PaymentForm();
        payment.setExpectedVersion(paidInvoice.getVersion());
        payment.setPaymentMethod(PaymentMethod.CASH);
        payment.setPayerName("Người nộp kiểm thử");
        String receiptCode = payments.payInvoice(paidInvoice.getId(), payment, cashier.getId(), "127.0.0.1");
        ReflectionTestUtils.setField(paidInvoice, "paidAt",
                OffsetDateTime.of(2026, 12, 30, 18, 30, 0, 0, ZoneOffset.UTC));
        invoices.saveAndFlush(paidInvoice);

        var cashierAuthentication = authentication(new UsernamePasswordAuthenticationToken(
                new AuthenticatedPrincipal(cashier.getId(), cashier.getUsername()),
                null,
                List.of(new SimpleGrantedAuthority(UserRole.ROLE_CASHIER.name()))));

        mockMvc.perform(get("/cashier/payments")
                        .param("q", apartment.getRoomNumber())
                        .with(cashierAuthentication))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tra cứu theo căn hộ")))
                .andExpect(content().string(containsString("Hóa đơn chưa thanh toán")))
                .andExpect(content().string(containsString(unpaidInvoice.getInvoiceCode())))
                .andExpect(content().string(containsString("Phí dịch vụ xem thử")))
                .andExpect(content().string(containsString("name=\"expectedVersion\" value=\"0\"")))
                .andExpect(content().string(containsString("Xác nhận gạch nợ")))
                .andExpect(content().string(containsString("Hóa đơn đã thanh toán")))
                .andExpect(content().string(containsString(paidInvoice.getInvoiceCode())))
                .andExpect(content().string(containsString("31/12/2026 01:30")))
                .andExpect(content().string(containsString(receiptCode + ".pdf")))
                .andExpect(content().string(containsString("In/Tải Phiếu thu PDF")))
                .andExpect(content().string(containsString("name=\"_csrf\"")))
                .andExpect(content().string(containsString("href=\"/cashier/payments\"")));
    }

    private Invoice saveInvoice(Apartment apartment, FeeType fee, BigDecimal area, BigDecimal amount, int month) {
        Invoice invoice = invoices.saveAndFlush(new Invoice(
                "VIEW-" + month + "-" + UUID.randomUUID().toString().substring(0, 8),
                apartment,
                month,
                2026,
                area,
                amount,
                LocalDate.of(2026, month, 28)));
        invoiceItems.saveAndFlush(new InvoiceItem(
                invoice, fee, fee.getFeeName(), area, fee.getUnitPrice(), amount));
        return invoice;
    }
}
