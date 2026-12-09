package com.bluemoon.bfms.exception;

/**
 * Báo lỗi khi không tìm thấy hồ sơ nhân khẩu yêu cầu (US-002, US-003).
 */
public class ResidentNotFoundException extends IllegalArgumentException {
    /**
     * Khởi tạo ngoại lệ với thông điệp mặc định tiếng Việt.
     */
    public ResidentNotFoundException() {
        super("Không tìm thấy hồ sơ nhân khẩu yêu cầu.");
    }
}
