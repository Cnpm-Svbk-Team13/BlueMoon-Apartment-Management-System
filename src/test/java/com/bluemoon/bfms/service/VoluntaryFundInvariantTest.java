package com.bluemoon.bfms.service;

import com.bluemoon.bfms.BaseTest;
import com.bluemoon.bfms.dto.DebtReportView;
import com.bluemoon.bfms.dto.FundContributionForm;
import com.bluemoon.bfms.dto.FundContributionRowView;
import com.bluemoon.bfms.dto.FundReportFilterForm;
import com.bluemoon.bfms.dto.FundReportView;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentStatus;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.CampaignFund;
import com.bluemoon.bfms.model.FundContribution;
import com.bluemoon.bfms.model.Household;
import com.bluemoon.bfms.model.HouseholdStatus;
import com.bluemoon.bfms.model.Invoice;
import com.bluemoon.bfms.model.PaymentMethod;
import com.bluemoon.bfms.model.PaymentStatus;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.model.Receipt;
import com.bluemoon.bfms.model.ReceiptType;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.model.UserRole;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.CampaignFundRepository;
import com.bluemoon.bfms.repository.FundContributionRepository;
import com.bluemoon.bfms.repository.HouseholdRepository;
import com.bluemoon.bfms.repository.InvoiceRepository;
import com.bluemoon.bfms.repository.PersonRepository;
import com.bluemoon.bfms.repository.ReceiptRepository;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static com.bluemoon.bfms.fixture.TestConstants.uniqueRegistrationCode;
import static com.bluemoon.bfms.fixture.TestConstants.uniqueUsername;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Kiểm thử tích hợp liên-service trên H2 cho bất biến Quỹ tự nguyện (0 VNĐ),
 * tách biệt nợ bắt buộc US-011 và che dữ liệu Public Mode (NĐ 13/2023) — #P37 (TC-INV-03, TC-INV-04, TC-DB-01).
 */
class VoluntaryFundInvariantTest extends BaseTest {
    @Autowired private FundContributionService fundContributionService;
    @Autowired private FinancialReportService financialReportService;
    @Autowired private CampaignFundRepository campaignFunds;
    @Autowired private FundContributionRepository fundContributions;
    @Autowired private ReceiptRepository receipts;
    @Autowired private InvoiceRepository invoices;
    @Autowired private AuditLogRepository audits;
    @Autowired private PersonRepository persons;
    @Autowired private HouseholdRepository households;

    /** TC-INV-03 — US-009 AC 5, US-011 AC 1/2, RAW-025, NĐ 93/2021: Căn đóng 0 VNĐ không vào báo cáo nợ. */
    @Test
    @DisplayName("TC-INV-03: 0 VND Voluntary Contribution Never Appears in US-011 Debt Report")
    void tcInv03_zeroVndVoluntaryContributionNeverAppearsInMandatoryDebtReport() throws Exception {
        User cashier = fixtures.account(uniqueUsername(), UserRole.ROLE_CASHIER, true);
        CampaignFund fund = campaignFunds.saveAndFlush(new CampaignFund(
                "FUND-INV03-" + System.nanoTime() % 1_000_000,
                "Quỹ vì người nghèo",
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31),
                "Ủng hộ hộ nghèo",
                "MTTQ Phường",
                new BigDecimal("20000000.00"),
                cashier));

        Apartment apt602 = fixtures.apartment("P.602", 6, new BigDecimal("85.00"),
                ApartmentType.RESIDENTIAL, ApartmentStatus.OCCUPIED);
        Person head602 = persons.saveAndFlush(
                new Person("Lê Bình Mẫu", "001090006002", "0900006002", null));
        households.saveAndFlush(new Household(apt602, head602, uniqueRegistrationCode(), LocalDate.of(2026, 10, 1)));

        Invoice paidInvoice = new Invoice("INV-PAID-P602", apt602, 12, 2026,
                apt602.getAreaSqm(), new BigDecimal("1317500.00"), LocalDate.of(2026, 12, 15));
        paidInvoice.markPaid(cashier, OffsetDateTime.of(2026, 12, 5, 9, 0, 0, 0, ZoneOffset.UTC));
        paidInvoice = invoices.saveAndFlush(paidInvoice);
        receipts.saveAndFlush(Receipt.forMandatoryInvoice(
                "REC-INV-P602-PAID", paidInvoice, head602.getFullName(),
                paidInvoice.getTotalAmount(), PaymentMethod.CASH, cashier));

        String voluntaryReceiptCode = fundContributionService.record(
                new FundContributionForm(fund.getId(), apt602.getId(), head602.getFullName(),
                        BigDecimal.ZERO, PaymentMethod.CASH, "Không tham gia"),
                cashier.getId(), "127.0.0.1");

        DebtReportView debtReport = financialReportService.getDebtReport(12, 2026, "P.602");

        assertTrue(debtReport.unpaidInvoices().stream().noneMatch(r -> r.roomNumber().equals("P.602")));
        assertEquals(0, BigDecimal.ZERO.compareTo(debtReport.summary().totalUnpaidAmount()));
        assertTrue(debtReport.paymentHistory().stream()
                .noneMatch(h -> voluntaryReceiptCode.equals(h.receiptCode())));

        byte[] debtXlsx = financialReportService.exportDebtReportExcel(12, 2026, "P.602");
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(debtXlsx))) {
            assertNull(wb.getSheetAt(0).getRow(9),
                    "Sheet 'Danh sách nợ phí' không được có dòng nợ nào khi căn chỉ đóng quỹ 0 VNĐ.");
        }
        String debtExcel = extractAllExcelText(debtXlsx);
        assertFalse(debtExcel.contains(voluntaryReceiptCode));

        String debtPdf = extractAllPdfText(financialReportService.exportDebtReportPdf(12, 2026, "P.602"));
        assertFalse(debtPdf.contains(voluntaryReceiptCode));
        assertTrue(debtPdf.contains("Không có căn hộ nào còn nợ phí trong kỳ báo cáo."));
    }

    /** TC-INV-04 — US-009 AC 5, US-011 AC 1, NĐ 93/2021: Đóng góp tự nguyện không làm đổi nợ phí bắt buộc. */
    @Test
    @DisplayName("TC-INV-04: Voluntary Contributions Never Alter Existing Mandatory Debt")
    void tcInv04_voluntaryContributionsDoNotAlterExistingMandatoryDebt() {
        User cashier = fixtures.account(uniqueUsername(), UserRole.ROLE_CASHIER, true);
        CampaignFund fund = campaignFunds.saveAndFlush(new CampaignFund(
                "FUND-INV04-" + System.nanoTime() % 1_000_000,
                "Quỹ khuyến học",
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31),
                null, null, null, cashier));

        Apartment apt1204 = fixtures.apartment("P.1204", 12, new BigDecimal("92.00"),
                ApartmentType.RESIDENTIAL, ApartmentStatus.OCCUPIED);
        invoices.saveAndFlush(new Invoice("INV-UNPAID-1204", apt1204, 12, 2026,
                apt1204.getAreaSqm(), new BigDecimal("1317500.00"), LocalDate.of(2026, 12, 15)));

        fundContributionService.record(
                new FundContributionForm(fund.getId(), apt1204.getId(), "Hoàng Cường",
                        new BigDecimal("0.00"), PaymentMethod.CASH, null),
                cashier.getId(), "127.0.0.1");
        fundContributionService.record(
                new FundContributionForm(fund.getId(), apt1204.getId(), "Hoàng Cường",
                        new BigDecimal("200000.00"), PaymentMethod.BANK_TRANSFER, null),
                cashier.getId(), "127.0.0.1");

        DebtReportView debtReport = financialReportService.getDebtReport(12, 2026, "P.1204");

        assertEquals(1, debtReport.unpaidInvoices().size());
        assertEquals("P.1204", debtReport.unpaidInvoices().getFirst().roomNumber());
        assertEquals(0, new BigDecimal("1317500.00").compareTo(debtReport.unpaidInvoices().getFirst().totalAmount()));
        assertEquals(0, new BigDecimal("1317500.00").compareTo(debtReport.summary().totalUnpaidAmount()));
        assertEquals(PaymentStatus.UNPAID, debtReport.paymentHistory().getFirst().paymentStatus());
    }

    /** TC-DB-01 — US-009/010/011, NĐ 93/2021, NĐ 13/2023: Luồng đầy đủ H2 lưu quỹ, biên lai XOR và che PII. */
    @Test
    @DisplayName("TC-DB-01: End-to-End Voluntary Persistence, XOR Receipt, and Public Mode Privacy on H2")
    void tcDb01_endToEndVoluntaryFundPersistenceAndPublicModePrivacyOnH2() throws Exception {
        long initialContributions = fundContributions.count();
        long initialReceipts = receipts.count();
        long initialAudits = audits.count();

        User cashier = fixtures.account(uniqueUsername(), UserRole.ROLE_CASHIER, true);
        CampaignFund fund = campaignFunds.saveAndFlush(new CampaignFund(
                "FUND-DB01-" + System.nanoTime() % 1_000_000,
                "Quỹ Biển Đảo",
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31),
                "Hỗ trợ hải đảo", "MTTQ Phường", new BigDecimal("10000000.00"), cashier));

        Apartment apt601 = fixtures.apartment("P.601", 6, new BigDecimal("75.50"),
                ApartmentType.RESIDENTIAL, ApartmentStatus.OCCUPIED);
        Person oldHead601 = persons.saveAndFlush(
                new Person("Chủ Hộ Cũ", "001090006666", "0966666666", null));
        Household movedOut = households.saveAndFlush(
                new Household(apt601, oldHead601, uniqueRegistrationCode(), LocalDate.of(2025, 1, 1)));
        movedOut.close(HouseholdStatus.MOVED_OUT, LocalDate.of(2026, 9, 30));
        households.saveAndFlush(movedOut);

        Person activeHead601 = persons.saveAndFlush(
                new Person("Trần Lan Mẫu", "001090007777", "0977777777", null));
        households.saveAndFlush(
                new Household(apt601, activeHead601, uniqueRegistrationCode(), LocalDate.of(2026, 10, 1)));

        Apartment apt602 = fixtures.apartment("P.602", 6, new BigDecimal("85.00"),
                ApartmentType.RESIDENTIAL, ApartmentStatus.OCCUPIED);
        Person activeHead602 = persons.saveAndFlush(
                new Person("Lê Bình Mẫu", "001090008888", "0988888888", null));
        households.saveAndFlush(
                new Household(apt602, activeHead602, uniqueRegistrationCode(), LocalDate.of(2026, 10, 1)));

        String code1 = fundContributionService.record(
                new FundContributionForm(fund.getId(), apt601.getId(), "Trần Lan Mẫu",
                        new BigDecimal("200000.00"), PaymentMethod.CASH,
                        "Ghi chú nhạy cảm 001090007777 0977777777"),
                cashier.getId(), "127.0.0.1");
        String code2 = fundContributionService.record(
                new FundContributionForm(fund.getId(), apt602.getId(), "Lê Bình Mẫu",
                        new BigDecimal("0.00"), PaymentMethod.BANK_TRANSFER, null),
                cashier.getId(), "127.0.0.1");

        assertEquals(initialContributions + 2, fundContributions.count());
        assertEquals(initialReceipts + 2, receipts.count());
        assertEquals(initialAudits + 2, audits.count());

        List<Receipt> savedReceipts = List.of(
                receipts.findByReceiptCode(code1).orElseThrow(),
                receipts.findByReceiptCode(code2).orElseThrow());
        for (Receipt receipt : savedReceipts) {
            assertEquals(ReceiptType.VOLUNTARY_FUND, receipt.getReceiptType());
            assertNull(receipt.getInvoice());
        }

        // H2 không gán DEFAULT CURRENT_TIMESTAMP cho contributed_at (insertable=false), nên để trống khoảng ngày.
        FundReportFilterForm publicFilter = new FundReportFilterForm(fund.getId(), null, null, 6, 10, true);
        FundReportView report = financialReportService.getFundReport(publicFilter);

        for (FundContributionRowView row : report.contributions()) {
            assertNull(row.headNationalId());
            assertNull(row.headPhone());
            assertNull(row.paymentMethod());
            assertNull(row.receiptCode());
        }

        String excelText = extractAllExcelText(financialReportService.exportFundReportExcel(publicFilter));
        String pdfText = extractAllPdfText(financialReportService.exportFundReportPdf(publicFilter));

        for (String sensitive : List.of("001090007777", "0977777777", "001090006666",
                "0966666666", "001090008888", "0988888888")) {
            assertFalse(excelText.contains(sensitive), "Excel rò rỉ dữ liệu nhạy cảm: " + sensitive);
            assertFalse(pdfText.contains(sensitive), "PDF rò rỉ dữ liệu nhạy cảm: " + sensitive);
        }

        assertTrue(financialReportService.getDebtReport(12, 2026, null).unpaidInvoices().stream()
                .noneMatch(row -> row.roomNumber().equals("P.602")));
    }

    private static String extractAllExcelText(byte[] xlsx) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(xlsx))) {
            for (int s = 0; s < wb.getNumberOfSheets(); s++) {
                for (Row row : wb.getSheetAt(s)) {
                    for (Cell cell : row) {
                        sb.append(cell.toString()).append(' ');
                    }
                }
            }
        }
        return sb.toString();
    }

    private static String extractAllPdfText(byte[] pdf) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (PdfReader reader = new PdfReader(pdf)) {
            PdfTextExtractor extractor = new PdfTextExtractor(reader);
            for (int p = 1; p <= reader.getNumberOfPages(); p++) {
                sb.append(extractor.getTextFromPage(p)).append('\n');
            }
        }
        return sb.toString();
    }
}
