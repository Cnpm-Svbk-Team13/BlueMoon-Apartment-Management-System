package com.bluemoon.bfms.dto;

import com.bluemoon.bfms.model.ResidenceStatus;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Dữ liệu đầu vào khi cập nhật riêng trạng thái và thời hạn cư trú (US-003, Luật Cư trú 2020).
 */
public class ResidenceStatusChangeForm {
    @NotNull(message = "Vui lòng chọn trạng thái cư trú.")
    private ResidenceStatus residenceStatus;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @Size(max = 1000, message = "Ghi chú không được dài quá 1000 ký tự.")
    private String notes;

    /**
     * Bảo đảm Tạm trú/Tạm vắng có đủ hai mốc ngày hợp lệ.
     *
     * @return {@code true} nếu khoảng ngày phù hợp với trạng thái cư trú
     */
    @AssertTrue(message = "Tạm trú hoặc Tạm vắng bắt buộc nhập từ ngày đến ngày hợp lệ (ngày kết thúc >= ngày bắt đầu).")
    public boolean isDateRangeValid() {
        if (residenceStatus == null || residenceStatus == ResidenceStatus.THUONG_TRU) {
            return true;
        }
        return startDate != null && endDate != null && !endDate.isBefore(startDate);
    }

    public ResidenceStatus getResidenceStatus() {
        return residenceStatus;
    }

    public void setResidenceStatus(ResidenceStatus residenceStatus) {
        this.residenceStatus = residenceStatus;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes == null || notes.isBlank() ? null : notes.strip();
    }
}
