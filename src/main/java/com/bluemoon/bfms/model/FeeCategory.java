package com.bluemoon.bfms.model;

/**
 * Phân loại biểu phí bắt buộc theo Thông tư 02/2016/TT-BXD (US-005).
 */
public enum FeeCategory {
    /** Phí dịch vụ chung cư (2.500 - 16.500 VNĐ/m²/tháng). */
    SERVICE_MANDATORY,

    /** Phí quản lý vận hành chung cư (tối thiểu 7.000 VNĐ/m²/tháng). */
    MANAGEMENT_MANDATORY
}
