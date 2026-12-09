package com.bluemoon.bfms.model;

/**
 * Phân loại giấy tờ đính kèm hồ sơ nhân khẩu theo bảng {@code resident_documents} (US-002 AC 4).
 */
public enum DocumentType {
    /** Ảnh mặt trước CCCD. */
    CCCD_FRONT,

    /** Ảnh mặt sau CCCD. */
    CCCD_BACK,

    /** Hợp đồng thuê nhà. */
    RENTAL_CONTRACT,

    /** Giấy tờ cư trú hợp lệ khác. */
    OTHER
}
