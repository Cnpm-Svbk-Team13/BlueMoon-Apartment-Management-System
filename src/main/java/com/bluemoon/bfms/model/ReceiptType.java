package com.bluemoon.bfms.model;

/**
 * Phân loại chứng từ biên lai bảo đảm tách bạch tuyệt đối phí bắt buộc và quỹ tự nguyện.
 */
public enum ReceiptType {
    /** Biên lai gạch nợ hóa đơn phí bắt buộc (US-007). */
    MANDATORY_FEE,

    /** Phiếu xác nhận đóng góp quỹ tự nguyện (US-009, Nghị định 93/2021/NĐ-CP). */
    VOLUNTARY_FUND
}
