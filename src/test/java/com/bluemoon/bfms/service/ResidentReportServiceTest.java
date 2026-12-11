package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.ResidentFilterForm;
import com.bluemoon.bfms.dto.ResidentSummaryView;
import com.bluemoon.bfms.model.AgeGroup;
import com.bluemoon.bfms.model.Gender;
import com.bluemoon.bfms.model.RelationshipWithHead;
import com.bluemoon.bfms.model.ResidenceStatus;
import com.lowagie.text.pdf.PdfReader;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResidentReportServiceTest {
    @Mock
    private ResidentService residentService;

    private ResidentReportService reportService;
    private ResidentFilterForm filter;

    @BeforeEach
    void setUp() {
        reportService = new ResidentReportService(residentService);
        filter = new ResidentFilterForm();
        filter.setMinFloor(6);
        filter.setMaxFloor(12);
    }

    @Test
    void exportsExcelWithRequiredColumnOrderAndVietnameseValues() throws Exception {
        when(residentService.getResidents(filter)).thenReturn(List.of(sampleResident()));

        byte[] content = reportService.exportExcel(filter);

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(content))) {
            var sheet = workbook.getSheetAt(0);
            assertEquals("Mã căn", sheet.getRow(0).getCell(0).getStringCellValue());
            assertEquals("Họ tên", sheet.getRow(0).getCell(1).getStringCellValue());
            assertEquals("Ngày sinh", sheet.getRow(0).getCell(2).getStringCellValue());
            assertEquals("CCCD", sheet.getRow(0).getCell(3).getStringCellValue());
            assertEquals("Quan hệ", sheet.getRow(0).getCell(4).getStringCellValue());
            assertEquals("Trạng thái", sheet.getRow(0).getCell(5).getStringCellValue());
            assertEquals("P.1204", sheet.getRow(1).getCell(0).getStringCellValue());
            assertEquals("Nguyễn Thị Ánh", sheet.getRow(1).getCell(1).getStringCellValue());
            assertEquals("20/05/1995", sheet.getRow(1).getCell(2).getStringCellValue());
            assertEquals("001095012345", sheet.getRow(1).getCell(3).getStringCellValue());
            assertEquals("Vợ/chồng", sheet.getRow(1).getCell(4).getStringCellValue());
            assertEquals("Tạm trú", sheet.getRow(1).getCell(5).getStringCellValue());
        }
        verify(residentService).getResidents(filter);
    }

    @Test
    void exportsReadablePdfWithEmbeddedReportContent() throws Exception {
        when(residentService.getResidents(filter)).thenReturn(List.of(sampleResident()));

        byte[] content = reportService.exportPdf(filter);

        assertTrue(content.length > 1_000);
        assertArrayEquals("%PDF-".getBytes(StandardCharsets.US_ASCII),
                java.util.Arrays.copyOf(content, 5));
        PdfReader reader = new PdfReader(content);
        try {
            assertEquals(1, reader.getNumberOfPages());
            assertTrue(reader.getPageSizeWithRotation(1).getWidth()
                    > reader.getPageSizeWithRotation(1).getHeight());
        } finally {
            reader.close();
        }
        verify(residentService).getResidents(filter);
    }

    @Test
    void propagatesInvalidFilterWithoutProducingAFile() {
        when(residentService.getResidents(filter))
                .thenThrow(new IllegalArgumentException("Tầng bắt đầu không được lớn hơn tầng kết thúc."));

        assertThrows(IllegalArgumentException.class, () -> reportService.exportExcel(filter));
        assertThrows(IllegalArgumentException.class, () -> reportService.exportPdf(filter));
    }

    private ResidentSummaryView sampleResident() {
        return new ResidentSummaryView(
                1L,
                2L,
                3L,
                4L,
                "P.1204",
                12,
                "Nguyễn Thị Ánh",
                LocalDate.of(1995, 5, 20),
                31,
                AgeGroup.WORKING_AGE,
                Gender.FEMALE,
                "001095012345",
                LocalDate.of(2020, 1, 2),
                "Cục Cảnh sát QLHC về TTXH",
                "0900000000",
                "anh@example.test",
                RelationshipWithHead.SPOUSE,
                ResidenceStatus.TAM_TRU,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31),
                null,
                0L);
    }
}
