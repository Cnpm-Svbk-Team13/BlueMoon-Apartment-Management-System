package com.bluemoon.bfms.dto;

import java.math.BigDecimal;

/**
 * Read model cho một dòng khoản thu thuộc hóa đơn tháng (US-006, US-007).
 *
 * @param itemId ID chi tiết hóa đơn
 * @param feeTypeId ID biểu phí nguồn
 * @param feeCode mã biểu phí nguồn
 * @param itemName tên khoản thu snapshot
 * @param quantity diện tích tính phí (m²)
 * @param unitPrice đơn giá snapshot tại thời điểm lập bảng kê
 * @param amount thành tiền đã làm tròn 2 chữ số thập phân
 */
public record InvoiceItemView(
        Long itemId,
        Long feeTypeId,
        String feeCode,
        String itemName,
        BigDecimal quantity,
        BigDecimal unitPrice,
        BigDecimal amount) {
}
