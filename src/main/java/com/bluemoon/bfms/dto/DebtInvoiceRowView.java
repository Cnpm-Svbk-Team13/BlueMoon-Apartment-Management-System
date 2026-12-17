package com.bluemoon.bfms.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Read model một dòng căn hộ còn nợ phí bắt buộc trong báo cáo công nợ (US-011).
 */
public record DebtInvoiceRowView(
        Long invoiceId,
        String invoiceCode,
        Long apartmentId,
        String roomNumber,
        int floorNumber,
        String headFullName,
        BigDecimal areaSqm,
        BigDecimal totalAmount,
        LocalDate dueDate,
        boolean overdue) {
}
