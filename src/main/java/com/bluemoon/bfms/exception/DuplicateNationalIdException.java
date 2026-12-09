package com.bluemoon.bfms.exception;

/**
 * Báo lỗi vi phạm tính duy nhất toàn cục của số CCCD (US-002 AC 2).
 */
public class DuplicateNationalIdException extends IllegalArgumentException {
    private final String conflictingRoomNumber;

    /**
     * Khởi tạo ngoại lệ với thông điệp tùy chỉnh không gắn mã phòng cụ thể.
     *
     * @param message thông báo lỗi hiển thị cho người dùng
     */
    public DuplicateNationalIdException(String message) {
        super(message);
        this.conflictingRoomNumber = null;
    }

    /**
     * Khởi tạo ngoại lệ nêu rõ mã căn hộ đang có số CCCD bị trùng.
     *
     * @param message thông báo lỗi chi tiết
     * @param conflictingRoomNumber mã căn hộ đang chứa CCCD trùng
     */
    public DuplicateNationalIdException(String message, String conflictingRoomNumber) {
        super(message);
        this.conflictingRoomNumber = conflictingRoomNumber;
    }

    /** @return mã căn hộ bị trùng CCCD, hoặc {@code null} nếu không gắn căn hộ */
    public String getConflictingRoomNumber() {
        return conflictingRoomNumber;
    }
}
