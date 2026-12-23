package com.bluemoon.bfms.controller;

import com.bluemoon.bfms.BaseTest;
import com.bluemoon.bfms.dto.PaymentForm;
import com.bluemoon.bfms.fixture.H2Fixtures;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.CampaignFund;
import com.bluemoon.bfms.model.FeeCategory;
import com.bluemoon.bfms.model.FeeType;
import com.bluemoon.bfms.model.FundContribution;
import com.bluemoon.bfms.model.Invoice;
import com.bluemoon.bfms.model.InvoiceItem;
import com.bluemoon.bfms.model.PaymentMethod;
import com.bluemoon.bfms.model.PaymentStatus;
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
import com.bluemoon.bfms.service.ReceiptPdfService;
import com.lowagie.text.pdf.PdfReader;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.View;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import static com.bluemoon.bfms.fixture.TestConstants.AREA_TYPICAL;
import static com.bluemoon.bfms.fixture.TestConstants.uniqueUsername;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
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
 * Kiểm thử tích hợp MockMvc + RBAC + H2 cho {@link CashierController}
 * (#P28 / QA-S3-02, US-007, US-SEC-01, NFR-02).
 */
class CashierControllerTest extends BaseTest {
        private static final AtomicLong SEQ = new AtomicLong(1);

        @Autowired
        private FeeTypeRepository feeTypeRepository;
        @Autowired
        private InvoiceRepository invoiceRepository;
        @Autowired
        private InvoiceItemRepository invoiceItemRepository;
        @Autowired
        private ReceiptRepository receiptRepository;
        @Autowired
        private CampaignFundRepository campaignFundRepository;
        @Autowired
        private FundContributionRepository fundContributionRepository;
        @Autowired
        private AuditLogRepository auditLogRepository;
        @Autowired
        private PaymentService paymentService;
        @Autowired
        private EntityManager entityManager;

        @Test
        void paySucceedsRedirectsWithFlashAndPersistsPaidInvoiceReceiptAndAudit() throws Exception {
                User cashier = activeAccount(UserRole.ROLE_CASHIER);
                Invoice invoice = createUnpaidInvoice(fixtures.apartment(), 12, 2026);

                mockMvc.perform(post("/cashier/payments/{invoiceId}/pay", invoice.getId())
                                .with(authOf(cashier))
                                .with(csrf())
                                .param("expectedVersion", "0")
                                .param("paymentMethod", "CASH")
                                .param("payerName", "Nguyễn Văn An"))
                                .andExpect(status().is3xxRedirection())
                                .andExpect(redirectedUrl("/cashier/payments"))
                                .andExpect(flash().attribute("receiptCode", "REC-INV-" + invoice.getId()))
                                .andExpect(flash().attribute("successMessage", "Đã ghi nhận thanh toán."));

                entityManager.flush();
                entityManager.clear();

                Invoice reloaded = invoiceRepository.findById(invoice.getId()).orElseThrow();
                assertEquals(PaymentStatus.PAID, reloaded.getPaymentStatus());
                assertEquals(1L, reloaded.getVersion());
                assertEquals(cashier.getId(), reloaded.getPaidBy().getId());
                assertNotNull(reloaded.getPaidAt());

                Receipt receipt = receiptRepository.findByInvoice_Id(invoice.getId()).orElseThrow();
                assertEquals("REC-INV-" + invoice.getId(), receipt.getReceiptCode());
                assertEquals(ReceiptType.MANDATORY_FEE, receipt.getReceiptType());
                assertNull(receipt.getFundContributionId());
                assertEquals("Nguyễn Văn An", receipt.getPayerName());
                assertEquals(0, reloaded.getTotalAmount().compareTo(receipt.getTotalAmount()));

                long auditCount = auditLogRepository.findAllByEntityNameAndEntityIdOrderByCreatedAtDescIdDesc(
                                "Invoice", invoice.getId()).stream()
                                .filter(log -> "PAY_INVOICE".equals(log.getAction()))
                                .count();
                assertEquals(1L, auditCount);
        }

        @Test
        void payRedirectsPreservingSearchQueryParameter() throws Exception {
                User cashier = activeAccount(UserRole.ROLE_CASHIER);
                Invoice invoice = createUnpaidInvoice(fixtures.apartment(), 12, 2026);

                mockMvc.perform(post("/cashier/payments/{invoiceId}/pay", invoice.getId())
                                .with(authOf(cashier))
                                .with(csrf())
                                .param("q", "P.1204")
                                .param("expectedVersion", "0")
                                .param("paymentMethod", "BANK_TRANSFER")
                                .param("payerName", "Nguyễn Văn An"))
                                .andExpect(status().is3xxRedirection())
                                .andExpect(redirectedUrl("/cashier/payments?q=P.1204"));
        }

        @Test
        void payRejectsAlreadyPaidInvoiceWithConflictAndDoesNotDuplicateReceipt() throws Exception {
                User cashier = activeAccount(UserRole.ROLE_CASHIER);
                Invoice invoice = createUnpaidInvoice(fixtures.apartment(), 12, 2026);
                String receiptCode = paymentService.payInvoice(
                                invoice.getId(), paymentForm(0L, PaymentMethod.CASH, "Nguyễn Văn An"), cashier.getId(),
                                "127.0.0.1");
                entityManager.flush();
                entityManager.clear();

                long receiptCountBefore = receiptRepository.count();
                long auditCountBefore = auditLogRepository.findAllByEntityNameAndEntityIdOrderByCreatedAtDescIdDesc(
                                "Invoice", invoice.getId()).size();

                mockMvc.perform(post("/cashier/payments/{invoiceId}/pay", invoice.getId())
                                .with(authOf(cashier))
                                .with(csrf())
                                .param("expectedVersion", "1")
                                .param("paymentMethod", "CASH")
                                .param("payerName", "Nguyễn Văn An"))
                                .andExpect(status().isConflict())
                                .andExpect(jsonPath("$.error")
                                                .value("Hóa đơn đã thay đổi hoặc đã được thanh toán. Vui lòng tải lại."));

                assertEquals("REC-INV-" + invoice.getId(), receiptCode);
                assertEquals(receiptCountBefore, receiptRepository.count());
                assertEquals(auditCountBefore,
                                auditLogRepository.findAllByEntityNameAndEntityIdOrderByCreatedAtDescIdDesc(
                                                "Invoice", invoice.getId()).size());
        }

        @Test
        void payRejectsStaleExpectedVersionWithConflict() throws Exception {
                User cashier = activeAccount(UserRole.ROLE_CASHIER);
                Invoice invoice = createUnpaidInvoice(fixtures.apartment(), 12, 2026);

                mockMvc.perform(post("/cashier/payments/{invoiceId}/pay", invoice.getId())
                                .with(authOf(cashier))
                                .with(csrf())
                                .param("expectedVersion", "99")
                                .param("paymentMethod", "CASH")
                                .param("payerName", "Nguyễn Văn An"))
                                .andExpect(status().isConflict())
                                .andExpect(jsonPath("$.error")
                                                .value("Hóa đơn đã thay đổi hoặc đã được thanh toán. Vui lòng tải lại."));

                Invoice reloaded = invoiceRepository.findById(invoice.getId()).orElseThrow();
                assertEquals(PaymentStatus.UNPAID, reloaded.getPaymentStatus());
        }

        @Test
        void payRedirectsWithFlashErrorOnConflictWhenClientAcceptsHtml() throws Exception {
                User cashier = activeAccount(UserRole.ROLE_CASHIER);
                Invoice invoice = createUnpaidInvoice(fixtures.apartment(), 12, 2026);
                paymentService.payInvoice(
                                invoice.getId(), paymentForm(0L, PaymentMethod.CASH, "Nguyễn Văn An"), cashier.getId(),
                                "127.0.0.1");
                entityManager.flush();
                entityManager.clear();

                long receiptCountBefore = receiptRepository.count();

                mockMvc.perform(post("/cashier/payments/{invoiceId}/pay", invoice.getId())
                                .with(authOf(cashier))
                                .with(csrf())
                                .header(HttpHeaders.ACCEPT, MediaType.TEXT_HTML_VALUE)
                                .param("expectedVersion", "0")
                                .param("paymentMethod", "CASH")
                                .param("payerName", "Nguyễn Văn An")
                                .param("q", "P.602"))
                                .andExpect(status().is3xxRedirection())
                                .andExpect(redirectedUrl("/cashier/payments?q=P.602"))
                                .andExpect(flash().attribute("errorMessage",
                                                "Hóa đơn đã thay đổi hoặc đã được thanh toán. Vui lòng tải lại."));

                assertEquals(receiptCountBefore, receiptRepository.count());
        }

        @Test
        void payReturnsNotFoundWhenInvoiceDoesNotExist() throws Exception {
                User cashier = activeAccount(UserRole.ROLE_CASHIER);

                mockMvc.perform(post("/cashier/payments/{invoiceId}/pay", 999_999L)
                                .with(authOf(cashier))
                                .with(csrf())
                                .param("expectedVersion", "0")
                                .param("paymentMethod", "CASH")
                                .param("payerName", "Nguyễn Văn An"))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.error").value("Không tìm thấy hóa đơn."));
        }

        @ParameterizedTest
        @MethodSource("invalidPayForms")
        void payRejectsInvalidPaymentFormWithBadRequest(String expectedVersion, String paymentMethod, String payerName)
                        throws Exception {
                User cashier = activeAccount(UserRole.ROLE_CASHIER);
                Invoice invoice = createUnpaidInvoice(fixtures.apartment(), 12, 2026);

                var requestBuilder = post("/cashier/payments/{invoiceId}/pay", invoice.getId())
                                .with(authOf(cashier))
                                .with(csrf());
                if (expectedVersion != null) {
                        requestBuilder.param("expectedVersion", expectedVersion);
                }
                if (paymentMethod != null) {
                        requestBuilder.param("paymentMethod", paymentMethod);
                }
                if (payerName != null) {
                        requestBuilder.param("payerName", payerName);
                }

                mockMvc.perform(requestBuilder)
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error").value("Thông tin thanh toán không hợp lệ."));

                Invoice reloaded = invoiceRepository.findById(invoice.getId()).orElseThrow();
                assertEquals(PaymentStatus.UNPAID, reloaded.getPaymentStatus());
        }

        @Test
        void payRejectsMissingCsrfToken() throws Exception {
                User cashier = activeAccount(UserRole.ROLE_CASHIER);
                Invoice invoice = createUnpaidInvoice(fixtures.apartment(), 12, 2026);

                mockMvc.perform(post("/cashier/payments/{invoiceId}/pay", invoice.getId())
                                .with(authOf(cashier))
                                .param("expectedVersion", "0")
                                .param("paymentMethod", "CASH")
                                .param("payerName", "Nguyễn Văn An"))
                                .andExpect(status().isForbidden());

                Invoice reloaded = invoiceRepository.findById(invoice.getId()).orElseThrow();
                assertEquals(PaymentStatus.UNPAID, reloaded.getPaymentStatus());
        }

        @Test
        void downloadReceiptPdfReturnsOkApplicationPdfAttachmentAndValidPdfDocument() throws Exception {
                User cashier = activeAccount(UserRole.ROLE_CASHIER);
                H2Fixtures.OccupiedHousehold occupied = fixtures.occupiedHousehold();
                Invoice invoice = createUnpaidInvoice(occupied.apartment(), 12, 2026);
                String receiptCode = paymentService.payInvoice(
                                invoice.getId(), paymentForm(0L, PaymentMethod.CASH, "Trần Lan Mẫu"), cashier.getId(),
                                "127.0.0.1");
                entityManager.flush();
                entityManager.clear();

                MvcResult result = mockMvc.perform(get("/cashier/payments/receipts/{receiptCode}/pdf", receiptCode)
                                .with(authOf(cashier)))
                                .andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                                                containsString("attachment")))
                                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                                                containsString(receiptCode + ".pdf")))
                                .andReturn();

                byte[] body = result.getResponse().getContentAsByteArray();
                assertTrue(body.length > 1_000);
                assertArrayEquals("%PDF-".getBytes(StandardCharsets.US_ASCII), Arrays.copyOf(body, 5));
                PdfReader reader = new PdfReader(body);
                try {
                        assertFalse(reader.isEncrypted());
                        assertTrue(reader.getNumberOfPages() >= 1);
                } finally {
                        reader.close();
                }
        }

        @Test
        void downloadReceiptPdfReturnsNotFoundForMissingOrVoluntaryReceipt() throws Exception {
                User cashier = activeAccount(UserRole.ROLE_CASHIER);

                mockMvc.perform(get("/cashier/payments/receipts/{receiptCode}/pdf", "REC-MISSING")
                                .with(authOf(cashier)))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.error").value("Không tìm thấy phiếu thu bắt buộc."));

                long seq = SEQ.getAndIncrement();
                String voluntaryCode = "RCP-FND-TEST-" + seq;
                CampaignFund fund = campaignFundRepository.saveAndFlush(new CampaignFund(
                                "QTEST-" + seq,
                                "Quỹ ủng hộ test",
                                LocalDate.of(2026, 12, 1),
                                LocalDate.of(2026, 12, 31),
                                null,
                                null,
                                null,
                                cashier));
                FundContribution contribution = fundContributionRepository.saveAndFlush(new FundContribution(
                                fund,
                                fixtures.apartment(),
                                "Cư dân ủng hộ",
                                new BigDecimal("100000.00"),
                                PaymentMethod.CASH,
                                null,
                                cashier));
                receiptRepository.saveAndFlush(Receipt.forVoluntaryContribution(voluntaryCode, contribution));
                entityManager.flush();
                entityManager.clear();

                mockMvc.perform(get("/cashier/payments/receipts/{receiptCode}/pdf", voluntaryCode)
                                .with(authOf(cashier)))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.error").value("Không tìm thấy phiếu thu bắt buộc."));
        }

        @Test
        void downloadReceiptPdfReturnsInternalServerErrorWhenPdfGenerationFails() throws Exception {
                PaymentService mockPayments = mock(PaymentService.class);
                ReceiptPdfService mockPdf = mock(ReceiptPdfService.class);
                when(mockPdf.exportMandatoryReceipt("REC-ERR", null))
                                .thenThrow(new IllegalStateException("Font error"));
                MockMvc standalone = MockMvcBuilders.standaloneSetup(new CashierController(mockPayments, mockPdf))
                                .build();

                standalone.perform(get("/cashier/payments/receipts/REC-ERR/pdf"))
                                .andExpect(status().isInternalServerError())
                                .andExpect(jsonPath("$.error")
                                                .value("Không thể tạo PDF. Vui lòng thử tải lại phiếu thu."));
        }

        @Test
        void cashierCannotAccessAdminUsersEndpoints() throws Exception {
                User cashier = activeAccount(UserRole.ROLE_CASHIER);

                mockMvc.perform(get("/admin/users").with(authOf(cashier)))
                                .andExpect(status().isForbidden());
                mockMvc.perform(get("/admin/users/new").with(authOf(cashier)))
                                .andExpect(status().isForbidden());
                mockMvc.perform(post("/admin/users").with(authOf(cashier)).with(csrf()))
                                .andExpect(status().isForbidden());
        }

        @Test
        void cashierCannotAccessOtherAdminRoutes() throws Exception {
                User cashier = activeAccount(UserRole.ROLE_CASHIER);

                for (String route : List.of(
                                "/admin", "/admin/dashboard", "/admin/fees", "/admin/invoices",
                                "/admin/apartments", "/admin/residents")) {
                        mockMvc.perform(get(route).with(authOf(cashier)))
                                        .andExpect(status().isForbidden());
                }
        }

        @ParameterizedTest
        @EnumSource(value = UserRole.class, names = { "ROLE_ADMIN", "ROLE_ACCOUNTANT" })
        void adminAndAccountantCanPayInvoiceAndDownloadReceiptPdf(UserRole role) throws Exception {
                User actor = activeAccount(role);
                Invoice invoice = createUnpaidInvoice(fixtures.apartment(), 12, 2026);
                String expectedReceiptCode = "REC-INV-" + invoice.getId();

                mockMvc.perform(post("/cashier/payments/{invoiceId}/pay", invoice.getId())
                                .with(authOf(actor))
                                .with(csrf())
                                .param("expectedVersion", "0")
                                .param("paymentMethod", "CASH")
                                .param("payerName", "Cư dân nộp phí"))
                                .andExpect(status().is3xxRedirection())
                                .andExpect(redirectedUrl("/cashier/payments"));

                entityManager.flush();
                entityManager.clear();

                mockMvc.perform(get("/cashier/payments/receipts/{receiptCode}/pdf", expectedReceiptCode)
                                .with(authOf(actor)))
                                .andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
        }

        @Test
        void residentIsForbiddenAcrossAllCashierEndpoints() throws Exception {
                User resident = activeAccount(UserRole.ROLE_RESIDENT);
                Invoice invoice = createUnpaidInvoice(fixtures.apartment(), 12, 2026);

                mockMvc.perform(get("/cashier/payments").with(authOf(resident)))
                                .andExpect(status().isForbidden());
                mockMvc.perform(post("/cashier/payments/{invoiceId}/pay", invoice.getId())
                                .with(authOf(resident))
                                .with(csrf())
                                .param("expectedVersion", "0")
                                .param("paymentMethod", "CASH")
                                .param("payerName", "Cư dân"))
                                .andExpect(status().isForbidden());
                mockMvc.perform(get("/cashier/payments/receipts/REC-INV-1/pdf").with(authOf(resident)))
                                .andExpect(status().isForbidden());
        }

        @Test
        void inactiveCashierAccountIsForbiddenEvenWithRoleInSession() throws Exception {
                User inactiveCashier = fixtures.account(uniqueUsername(), UserRole.ROLE_CASHIER, false);
                Invoice invoice = createUnpaidInvoice(fixtures.apartment(), 12, 2026);

                mockMvc.perform(post("/cashier/payments/{invoiceId}/pay", invoice.getId())
                                .with(authOf(inactiveCashier))
                                .with(csrf())
                                .param("expectedVersion", "0")
                                .param("paymentMethod", "CASH")
                                .param("payerName", "Nguyễn Văn An"))
                                .andExpect(status().isForbidden());

                mockMvc.perform(get("/cashier/payments/receipts/REC-INV-1/pdf")
                                .with(authOf(inactiveCashier)))
                                .andExpect(status().isForbidden());
        }

        @Test
        void anonymousUserRedirectsToLoginAcrossCashierEndpoints() throws Exception {
                mockMvc.perform(get("/cashier/payments"))
                                .andExpect(status().is3xxRedirection())
                                .andExpect(redirectedUrlPattern("**/login"));
                mockMvc.perform(post("/cashier/payments/1/pay")
                                .with(csrf())
                                .param("expectedVersion", "0")
                                .param("paymentMethod", "CASH")
                                .param("payerName", "Nguyễn Văn An"))
                                .andExpect(status().is3xxRedirection())
                                .andExpect(redirectedUrlPattern("**/login"));
                mockMvc.perform(get("/cashier/payments/receipts/REC-INV-1/pdf"))
                                .andExpect(status().is3xxRedirection())
                                .andExpect(redirectedUrlPattern("**/login"));
        }

        @Test
        void listPopulatesModelAttributesAndReturnsCashierPaymentView() throws Exception {
                PaymentService mockPayments = mock(PaymentService.class);
                ReceiptPdfService mockPdf = mock(ReceiptPdfService.class);
                when(mockPayments.searchInvoices("P.1204", null))
                                .thenReturn(new PaymentService.CashierSearchResult(List.of(), List.of(), Map.of()));
                View noopView = (model, request, response) -> {
                };
                MockMvc standalone = MockMvcBuilders.standaloneSetup(new CashierController(mockPayments, mockPdf))
                                .setViewResolvers((viewName, locale) -> noopView)
                                .build();

                standalone.perform(get("/cashier/payments").param("q", "P.1204"))
                                .andExpect(status().isOk())
                                .andExpect(view().name("cashier/payment"))
                                .andExpect(model().attribute("q", "P.1204"))
                                .andExpect(model().attribute("invoices", List.of()))
                                .andExpect(model().attribute("paidInvoices", List.of()))
                                .andExpect(model().attribute("totalsByApartment", Map.of()))
                                .andExpect(model().attribute("paymentForm", instanceOf(PaymentForm.class)))
                                .andExpect(model().attribute("paymentMethods", PaymentMethod.values()));
        }

        private User activeAccount(UserRole role) {
                return fixtures.account(uniqueUsername(), role, true);
        }

        private Invoice createUnpaidInvoice(Apartment apartment, int month, int year) {
                long seq = SEQ.getAndIncrement();
                FeeType fee = feeTypeRepository.saveAndFlush(new FeeType(
                                "FEE-" + seq,
                                "Phí dịch vụ test",
                                FeeCategory.SERVICE_MANDATORY,
                                new BigDecimal("8000.00"),
                                null));
                BigDecimal total = AREA_TYPICAL.multiply(new BigDecimal("8000.00")).setScale(2, RoundingMode.HALF_UP);
                Invoice invoice = invoiceRepository.saveAndFlush(new Invoice(
                                "BILL-" + year + month + "-" + apartment.getId() + "-" + seq,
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

        private static PaymentForm paymentForm(Long expectedVersion, PaymentMethod method, String payerName) {
                PaymentForm form = new PaymentForm();
                form.setExpectedVersion(expectedVersion);
                form.setPaymentMethod(method);
                form.setPayerName(payerName);
                return form;
        }

        private static Stream<Arguments> invalidPayForms() {
                return Stream.of(
                                Arguments.of(null, "CASH", "Nguyễn Văn An"),
                                Arguments.of("-1", "CASH", "Nguyễn Văn An"),
                                Arguments.of("0", null, "Nguyễn Văn An"),
                                Arguments.of("0", "CASH", ""),
                                Arguments.of("0", "CASH", "   "),
                                Arguments.of("0", "CASH", "A".repeat(101)));
        }
}
