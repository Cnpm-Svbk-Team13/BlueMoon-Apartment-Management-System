package com.bluemoon.bfms.dto;

import com.bluemoon.bfms.model.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * Read model lịch sử phát sinh và thanh toán hóa đơn phí bắt buộc theo căn hộ (US-011).
 */
public record ApartmentPaymentHistoryRowView(
        Long invoiceId,
        String invoiceCode,
        String roomNumber,
        int periodMonth,
        int periodYear,
        BigDecimal totalAmount,
        PaymentStatus paymentStatus,
        LocalDate dueDate,
        OffsetDateTime paidAt,
        String paidByUsername,
        String receiptCode) {
}
