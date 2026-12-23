package com.bluemoon.bfms.service;

import com.bluemoon.bfms.model.HouseholdStatus;
import com.bluemoon.bfms.model.PaymentMethod;
import com.bluemoon.bfms.model.Receipt;
import com.bluemoon.bfms.model.ReceiptType;
import com.bluemoon.bfms.repository.HouseholdRepository;
import com.bluemoon.bfms.repository.InvoiceItemRepository;
import com.bluemoon.bfms.repository.ReceiptRepository;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.NoSuchElementException;

/** Xuất phiếu thu bắt buộc đã ghi nhận theo #108 / US-007. */
@Service
public class ReceiptPdfService {
    private static final String FONT_NAME = "NotoSans-Regular.ttf";
    private static final DateTimeFormatter RECEIPT_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
            .withZone(ZoneId.of("Asia/Ho_Chi_Minh"));

    private final PaymentService payments;
    private final ReceiptRepository receipts;
    private final InvoiceItemRepository items;
    private final HouseholdRepository households;

    public ReceiptPdfService(PaymentService payments, ReceiptRepository receipts,
            InvoiceItemRepository items, HouseholdRepository households) {
        this.payments = payments;
        this.receipts = receipts;
        this.items = items;
        this.households = households;
    }

    /**
     * Kết xuất phiếu đã lưu thành PDF trong một lượt đọc riêng.
     *
     * @param receiptCode mã phiếu thu bắt buộc
     * @param actorId ID tài khoản tải phiếu từ principal
     * @return nội dung PDF
     * @throws NoSuchElementException nếu không có phiếu bắt buộc hợp lệ
     * @throws IllegalStateException nếu không thể tạo PDF
     */
    @Transactional(readOnly = true)
    public byte[] exportMandatoryReceipt(String receiptCode, Long actorId) {
        payments.requireCashier(actorId);
        Receipt receipt = receipts.findByReceiptCode(receiptCode)
                .filter(found -> found.getReceiptType() == ReceiptType.MANDATORY_FEE && found.getInvoice() != null)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy phiếu thu bắt buộc."));
        var invoice = receipt.getInvoice();
        var apartment = invoice.getApartment();
        String headName = households.findByApartmentIdAndStatus(apartment.getId(), HouseholdStatus.ACTIVE)
                .map(household -> household.getHeadPerson().getFullName()).orElse("—");
        var fees = items.findAllByInvoice_IdOrderByIdAsc(invoice.getId());

        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            BaseFont baseFont = loadFont();
            Font text = new Font(baseFont, 11);
            Font bold = new Font(baseFont, 11, Font.BOLD);
            Font title = new Font(baseFont, 16, Font.BOLD);
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, output);
            document.open();
            try {
                document.add(new Paragraph("PHIẾU THU PHÍ BẮT BUỘC", title));
                document.add(new Paragraph("Mã phiếu: " + receipt.getReceiptCode(), text));
                document.add(new Paragraph("Mã căn: " + apartment.getRoomNumber(), text));
                document.add(new Paragraph("Chủ hộ hiện tại: " + headName, text));
                document.add(new Paragraph("Kỳ thu: " + String.format(Locale.ROOT, "%02d/%d",
                        invoice.getPeriodMonth(), invoice.getPeriodYear()), text));
                document.add(new Paragraph("Người nộp: " + receipt.getPayerName(), text));
                document.add(new Paragraph("Người thu: " + receipt.getIssuedBy().getUsername(), text));
                document.add(new Paragraph("Ngày thu: " + RECEIPT_TIME.format(invoice.getPaidAt()), text));
                document.add(new Paragraph("Hình thức: " + (receipt.getPaymentMethod() == PaymentMethod.CASH
                        ? "Tiền mặt" : "Chuyển khoản"), text));

                PdfPTable table = new PdfPTable(new float[]{4, 2, 2, 2});
                table.setWidthPercentage(100);
                table.setSpacingBefore(12);
                for (String heading : new String[]{"Khoản phí", "Diện tích (m²)", "Đơn giá", "Thành tiền"}) {
                    table.addCell(new Phrase(heading, text));
                }
                table.setHeaderRows(1);
                for (var fee : fees) {
                    table.addCell(new Phrase(fee.getItemName(), text));
                    table.addCell(new Phrase(fee.getQuantity().toPlainString(), text));
                    table.addCell(new Phrase(formatMoney(fee.getUnitPrice()), text));
                    table.addCell(new Phrase(formatMoney(fee.getAmount()), text));
                }
                document.add(table);
                document.add(new Paragraph("Tổng tiền: " + formatMoney(receipt.getTotalAmount()) + " VNĐ", text));
                addReceiptSignatures(document, text, bold);
            } finally {
                document.close();
            }
            return output.toByteArray();
        } catch (IOException | DocumentException exception) {
            throw new IllegalStateException("Không thể tạo PDF. Vui lòng thử tải lại phiếu thu.", exception);
        }
    }

    private BaseFont loadFont() throws IOException, DocumentException {
        try (var input = new ClassPathResource("fonts/" + FONT_NAME).getInputStream()) {
            return BaseFont.createFont(FONT_NAME, BaseFont.IDENTITY_H, BaseFont.EMBEDDED,
                    true, input.readAllBytes(), null);
        }
    }

    /**
     * Tạo phiếu xác nhận từ chứng từ quỹ tự nguyện đã lưu.
     *
     * @param receiptCode mã phiếu
     * @param actorId tài khoản tải phiếu
     * @return nội dung PDF tiếng Việt
     * @throws NoSuchElementException nếu mã không thuộc phiếu tự nguyện
     * @throws IllegalStateException nếu không dựng được PDF
     */
    @Transactional(readOnly = true)
    public byte[] exportVoluntaryReceipt(String receiptCode, Long actorId) {
        payments.requireCashier(actorId);
        Receipt receipt = receipts.findByReceiptCodeAndReceiptType(receiptCode, ReceiptType.VOLUNTARY_FUND)
                .filter(found -> found.getFundContribution() != null)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy phiếu xác nhận ủng hộ."));
        var contribution = receipt.getFundContribution();
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            BaseFont baseFont = loadFont();
            Font text = new Font(baseFont, 11);
            Font bold = new Font(baseFont, 11, Font.BOLD);
            Font title = new Font(baseFont, 16, Font.BOLD);
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, output);
            document.open();
            try {
                var logo = new ClassPathResource("images/bqt-logo.png");
                if (logo.exists()) {
                    try (var input = logo.getInputStream()) {
                        var image = com.lowagie.text.Image.getInstance(input.readAllBytes());
                        image.scaleToFit(96, 64);
                        document.add(image);
                    }
                }
                document.add(new Paragraph("BAN QUẢN TRỊ CHUNG CƯ BLUEMOON", text));
                document.add(new Paragraph("PHIẾU XÁC NHẬN ỦNG HỘ TỰ NGUYỆN", title));
                document.add(new Paragraph("Mã phiếu: " + receipt.getReceiptCode(), text));
                document.add(new Paragraph("Đợt vận động: " + contribution.getFund().getFundName(), text));
                document.add(new Paragraph("Mã căn: " + contribution.getApartment().getRoomNumber(), text));
                document.add(new Paragraph("Người nộp: " + receipt.getPayerName(), text));
                document.add(new Paragraph("Số tiền: " + formatMoney(receipt.getTotalAmount()) + " VNĐ", text));
                document.add(new Paragraph("Hình thức: " + (receipt.getPaymentMethod() == PaymentMethod.CASH
                        ? "Tiền mặt" : "Chuyển khoản"), text));
                document.add(new Paragraph("Người thu: " + receipt.getIssuedBy().getUsername(), text));
                if (receipt.getIssuedAt() != null) {
                    document.add(new Paragraph("Ngày thu: " + RECEIPT_TIME.format(receipt.getIssuedAt()), text));
                }
                document.add(new Paragraph("Xin cảm ơn sự ủng hộ tự nguyện của quý cư dân.", text));
                addReceiptSignatures(document, text, bold);
            } finally {
                document.close();
            }
            return output.toByteArray();
        } catch (IOException | DocumentException exception) {
            throw new IllegalStateException("Không thể tạo PDF. Vui lòng thử tải lại phiếu xác nhận.", exception);
        }
    }

    private static void addReceiptSignatures(Document document, Font normal, Font bold) throws DocumentException {
        PdfPTable sigTable = new PdfPTable(new float[]{1f, 1f});
        sigTable.setWidthPercentage(100);
        sigTable.setSpacingBefore(18);
        sigTable.addCell(signatureCell("NGƯỜI NỘP TIỀN", normal, bold));
        sigTable.addCell(signatureCell("THỦ QUỸ", normal, bold));
        document.add(sigTable);
    }

    private static PdfPCell signatureCell(String heading, Font normal, Font bold) {
        Phrase phrase = new Phrase();
        phrase.add(new Chunk(heading, bold));
        phrase.add(new Chunk("\n(Ký, ghi rõ họ tên)", normal));
        PdfPCell cell = new PdfPCell(phrase);
        cell.setBorder(0);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        return cell;
    }

    private static String formatMoney(BigDecimal amount) {
        BigDecimal normalized = amount.setScale(2, RoundingMode.HALF_UP);
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.ROOT);
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        boolean hasFraction = hasFraction(normalized);
        DecimalFormat formatter = new DecimalFormat(hasFraction ? "#,##0.00" : "#,##0", symbols);
        return formatter.format(hasFraction ? normalized : normalized.setScale(0, RoundingMode.UNNECESSARY));
    }

    private static boolean hasFraction(BigDecimal normalizedAmount) {
        return normalizedAmount.stripTrailingZeros().scale() > 0;
    }
}
