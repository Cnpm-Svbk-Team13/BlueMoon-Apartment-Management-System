package com.bluemoon.bfms.model;

/**
 * Trạng thái thanh toán của hóa đơn phí bắt buộc hàng tháng (US-006, US-007).
 */
public enum PaymentStatus {
    /** Hóa đơn chưa được thanh toán. */
    UNPAID,

    /** Hóa đơn đã được thu tiền và gạch nợ. */
    PAID
}
