package com.bluemoon.bfms.dto;

import com.bluemoon.bfms.model.ResidenceStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * Tiêu chí lọc và tìm kiếm nhanh danh sách nhân khẩu (US-002, US-004).
 */
public class ResidentFilterForm {
    @Min(value = 1, message = "Tầng tối thiểu phải từ 1.")
    @Max(value = 30, message = "Tầng tối đa là 30.")
    private Integer minFloor;

    @Min(value = 1, message = "Tầng tối thiểu phải từ 1.")
    @Max(value = 30, message = "Tầng tối đa là 30.")
    private Integer maxFloor;

    @Size(max = 20, message = "Mã căn hộ tối đa 20 ký tự.")
    private String roomNumber;

    private ResidenceStatus residenceStatus;

    @Size(max = 100, message = "Từ khóa tìm kiếm tối đa 100 ký tự.")
    private String keyword;

    public Integer getMinFloor() {
        return minFloor;
    }

    public void setMinFloor(Integer minFloor) {
        this.minFloor = minFloor;
    }

    public Integer getMaxFloor() {
        return maxFloor;
    }

    public void setMaxFloor(Integer maxFloor) {
        this.maxFloor = maxFloor;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber == null || roomNumber.isBlank() ? null : roomNumber.strip();
    }

    public ResidenceStatus getResidenceStatus() {
        return residenceStatus;
    }

    public void setResidenceStatus(ResidenceStatus residenceStatus) {
        this.residenceStatus = residenceStatus;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword == null || keyword.isBlank() ? null : keyword.strip();
    }
}
