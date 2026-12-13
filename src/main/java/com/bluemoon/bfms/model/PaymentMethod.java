package com.bluemoon.bfms.model;

/**
 * Hình thức thanh toán được ghi nhận tại quầy thu ngân hoặc đóng góp quỹ (US-007, US-009).
 */
public enum PaymentMethod {
    /** Tiền mặt tại quầy. */
    CASH,

    /** Chuyển khoản ngân hàng. */
    BANK_TRANSFER
}
