package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.ResidentFilterForm;
import com.bluemoon.bfms.dto.ResidentSummaryView;
import com.bluemoon.bfms.model.RelationshipWithHead;
import com.bluemoon.bfms.model.ResidenceStatus;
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
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Kết xuất báo cáo nhân khẩu hành chính ra Excel và PDF theo US-004.
 *
 * <p>Lớp này chỉ chuyển read model do {@link ResidentService} cung cấp thành
 * tài liệu. Controller không biết chi tiết Apache POI/OpenPDF và Repository
 * không bị lặp lại truy vấn lọc.</p>
 */
@Service
public class ResidentReportService {
    private static final String[] HEADERS = {
            "Mã căn", "Họ tên", "Ngày sinh", "CCCD", "Quan hệ", "Trạng thái"
    };
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String FONT_RESOURCE = "fonts/NotoSans-Regular.ttf";

    private final ResidentService residentService;

    /**
     * Tạo exporter dùng nguồn dữ liệu nhân khẩu đã được chuẩn hóa bởi Service nghiệp vụ.
     *
     * @param residentService service tra cứu nhân khẩu
     */
    public ResidentReportService(ResidentService residentService) {
        this.residentService = residentService;
    }

    /**
     * Xuất danh sách nhân khẩu đã lọc thành workbook OOXML.
     *
     * @param filter bộ lọc tầng, căn hộ, trạng thái và từ khóa
     * @return nội dung tệp {@code .xlsx}
     * @throws IllegalArgumentException nếu bộ lọc không hợp lệ
     * @throws IllegalStateException nếu không thể tạo workbook
     */
    public byte[] exportExcel(ResidentFilterForm filter) {
        List<ResidentSummaryView> residents = residentService.getResidents(filter);
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Danh sách nhân khẩu");
            CellStyle headerStyle = createHeaderStyle(workbook);
            writeExcelHeader(sheet, headerStyle);

            int rowIndex = 1;
            for (ResidentSummaryView resident : residents) {
                Row row = sheet.createRow(rowIndex++);
                writeTextCell(row, 0, resident.roomNumber());
                writeTextCell(row, 1, resident.fullName());
                writeTextCell(row, 2, formatDate(resident.dateOfBirth()));
                writeTextCell(row, 3, resident.nationalId());
                writeTextCell(row, 4, relationshipLabel(resident.relationshipWithHead()));
                writeTextCell(row, 5, residenceStatusLabel(resident.residenceStatus()));
            }

            for (int column = 0; column < HEADERS.length; column++) {
                sheet.autoSizeColumn(column);
                sheet.setColumnWidth(column, Math.min(sheet.getColumnWidth(column) + 512, 12_000));
            }
            sheet.createFreezePane(0, 1);
            workbook.write(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Không thể tạo báo cáo nhân khẩu Excel.", exception);
        }
    }

    /**
     * Xuất danh sách nhân khẩu đã lọc thành PDF hành chính tiếng Việt.
     *
     * @param filter bộ lọc tầng, căn hộ, trạng thái và từ khóa
     * @return nội dung tệp {@code .pdf}
     * @throws IllegalArgumentException nếu bộ lọc không hợp lệ
     * @throws IllegalStateException nếu font Unicode hoặc tài liệu không thể được tạo
     */
    public byte[] exportPdf(ResidentFilterForm filter) {
        List<ResidentSummaryView> residents = residentService.getResidents(filter);
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            BaseFont baseFont = loadVietnameseFont();
            Font normal = new Font(baseFont, 10);
            Font bold = new Font(baseFont, 10, Font.BOLD);
            Font heading = new Font(baseFont, 14, Font.BOLD);

            Document document = new Document(PageSize.A4.rotate(), 30, 30, 28, 28);
            PdfWriter.getInstance(document, output);
            document.open();
            addAdministrativeHeading(document, normal, bold, heading);
            addFilterSummary(document, filter, normal);
            document.add(createResidentTable(residents, normal, bold));
            addSignatureArea(document, normal, bold);
            document.close();
            return output.toByteArray();
        } catch (IOException | DocumentException exception) {
            throw new IllegalStateException("Không thể tạo báo cáo nhân khẩu PDF.", exception);
        }
    }

    private static CellStyle createHeaderStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private static void writeExcelHeader(Sheet sheet, CellStyle style) {
        Row header = sheet.createRow(0);
        for (int index = 0; index < HEADERS.length; index++) {
            Cell cell = header.createCell(index);
            cell.setCellValue(HEADERS[index]);
            cell.setCellStyle(style);
        }
    }

    private static void writeTextCell(Row row, int column, String value) {
        row.createCell(column).setCellValue(value == null ? "" : value);
    }

    private static BaseFont loadVietnameseFont() throws IOException, DocumentException {
        ClassPathResource resource = new ClassPathResource(FONT_RESOURCE);
        try (InputStream input = resource.getInputStream()) {
            byte[] fontBytes = input.readAllBytes();
            return BaseFont.createFont(
                    "NotoSans-Regular.ttf",
                    BaseFont.IDENTITY_H,
                    BaseFont.EMBEDDED,
                    true,
                    fontBytes,
                    null);
        }
    }

    private static void addAdministrativeHeading(
            Document document, Font normal, Font bold, Font heading) throws DocumentException {
        PdfPTable header = new PdfPTable(new float[]{1, 1});
        header.setWidthPercentage(100);
        header.addCell(borderlessCell("BAN QUẢN TRỊ CHUNG CƯ BLUEMOON", bold, Element.ALIGN_CENTER));
        header.addCell(borderlessCell(
                "CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM\nĐộc lập - Tự do - Hạnh phúc",
                bold,
                Element.ALIGN_CENTER));
        document.add(header);

        Paragraph title = new Paragraph("DANH SÁCH NHÂN KHẨU", heading);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingBefore(18);
        title.setSpacingAfter(4);
        document.add(title);

        Paragraph subtitle = new Paragraph("Phục vụ công tác kiểm tra hành chính", normal);
        subtitle.setAlignment(Element.ALIGN_CENTER);
        subtitle.setSpacingAfter(12);
        document.add(subtitle);
    }

    private static void addFilterSummary(Document document, ResidentFilterForm filter, Font font)
            throws DocumentException {
        ResidentFilterForm criteria = filter == null ? new ResidentFilterForm() : filter;
        String floorRange = criteria.getMinFloor() == null && criteria.getMaxFloor() == null
                ? "Tất cả"
                : valueOrDash(criteria.getMinFloor()) + " - " + valueOrDash(criteria.getMaxFloor());
        String summary = "Khoảng tầng: " + floorRange
                + "    |    Mã căn: " + valueOrAll(criteria.getRoomNumber())
                + "    |    Trạng thái: " + (criteria.getResidenceStatus() == null
                        ? "Tất cả" : residenceStatusLabel(criteria.getResidenceStatus()));
        String keyword = criteria.getKeyword();
        if (keyword != null && !keyword.isBlank()) {
            summary += "    |    Từ khóa: " + keyword.strip();
        }
        Paragraph paragraph = new Paragraph(summary, font);
        paragraph.setSpacingAfter(8);
        document.add(paragraph);
    }

    private static PdfPTable createResidentTable(
            List<ResidentSummaryView> residents, Font normal, Font bold) throws DocumentException {
        PdfPTable table = new PdfPTable(new float[]{1.1f, 2.2f, 1.2f, 1.6f, 1.3f, 1.3f});
        table.setWidthPercentage(100);
        table.setHeaderRows(1);
        for (String header : HEADERS) {
            PdfPCell cell = new PdfPCell(new Phrase(header, bold));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setPadding(5);
            cell.setBackgroundColor(new java.awt.Color(225, 235, 245));
            table.addCell(cell);
        }
        for (ResidentSummaryView resident : residents) {
            table.addCell(bodyCell(resident.roomNumber(), normal));
            table.addCell(bodyCell(resident.fullName(), normal));
            table.addCell(bodyCell(formatDate(resident.dateOfBirth()), normal));
            table.addCell(bodyCell(resident.nationalId(), normal));
            table.addCell(bodyCell(relationshipLabel(resident.relationshipWithHead()), normal));
            table.addCell(bodyCell(residenceStatusLabel(resident.residenceStatus()), normal));
        }
        return table;
    }

    private static void addSignatureArea(Document document, Font normal, Font bold) throws DocumentException {
        PdfPTable signatures = new PdfPTable(new float[]{1, 1});
        signatures.setWidthPercentage(100);
        signatures.setSpacingBefore(16);
        signatures.addCell(borderlessCell("NGƯỜI LẬP BIỂU\n(Ký, ghi rõ họ tên)", bold, Element.ALIGN_CENTER));
        signatures.addCell(borderlessCell(
                "TM. BAN QUẢN TRỊ\n(Ký, đóng dấu và ghi rõ họ tên)", bold, Element.ALIGN_CENTER));
        PdfPCell spacerLeft = borderlessCell("\n\n\n", normal, Element.ALIGN_CENTER);
        PdfPCell spacerRight = borderlessCell("\n\n\n", normal, Element.ALIGN_CENTER);
        signatures.addCell(spacerLeft);
        signatures.addCell(spacerRight);
        document.add(signatures);
    }

    private static PdfPCell borderlessCell(String value, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(value, font));
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.setHorizontalAlignment(alignment);
        return cell;
    }

    private static PdfPCell bodyCell(String value, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(value == null ? "" : value, font));
        cell.setPadding(4);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        return cell;
    }

    private static String formatDate(LocalDate date) {
        return date == null ? "" : DATE_FORMAT.format(date);
    }

    private static String relationshipLabel(RelationshipWithHead relationship) {
        if (relationship == null) {
            return "";
        }
        return switch (relationship) {
            case HEAD -> "Chủ hộ";
            case SPOUSE -> "Vợ/chồng";
            case CHILD -> "Con";
            case PARENT -> "Cha/mẹ";
            case TENANT -> "Người thuê";
            case OTHER -> "Khác";
        };
    }

    private static String residenceStatusLabel(ResidenceStatus status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case THUONG_TRU -> "Thường trú";
            case TAM_TRU -> "Tạm trú";
            case TAM_VANG -> "Tạm vắng";
        };
    }

    private static String valueOrAll(String value) {
        return value == null || value.isBlank() ? "Tất cả" : value;
    }

    private static String valueOrDash(Integer value) {
        return value == null ? "..." : value.toString();
    }
}
