package com.bluemoon.bfms.dto;

import com.bluemoon.bfms.model.Gender;
import com.bluemoon.bfms.model.RelationshipWithHead;
import com.bluemoon.bfms.model.ResidenceStatus;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Dữ liệu đầu vào khi thêm mới hoặc cập nhật nhân khẩu (US-002, US-003).
 */
public class ResidentForm {
    @NotNull(message = "Vui lòng chọn căn hộ cho nhân khẩu.")
    private Long apartmentId;

    @NotBlank(message = "Họ và tên nhân khẩu không được để trống.")
    @Size(max = 100, message = "Họ và tên không được dài quá 100 ký tự.")
    private String fullName;

    @Pattern(regexp = "[0-9]{12}", message = "CCCD phải gồm đúng 12 chữ số.")
    private String nationalId;

    @PastOrPresent(message = "Ngày cấp CCCD không được ở tương lai.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate nationalIdIssueDate;

    @Size(max = 150, message = "Nơi cấp CCCD không được dài quá 150 ký tự.")
    private String nationalIdIssuePlace;

    @Pattern(regexp = "[0-9]{10}", message = "Số điện thoại phải gồm đúng 10 chữ số.")
    private String phone;

    @Pattern(regexp = "[^\\s@]+@[^\\s@]+\\.[^\\s@]+", message = "Email không đúng định dạng.")
    @Size(max = 255, message = "Email không được dài quá 255 ký tự.")
    private String email;

    @PastOrPresent(message = "Ngày sinh không được ở tương lai.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateOfBirth;

    private Gender gender;

    @NotNull(message = "Vui lòng chọn mối quan hệ với chủ hộ.")
    private RelationshipWithHead relationshipWithHead;

    @NotNull(message = "Vui lòng chọn trạng thái cư trú.")
    private ResidenceStatus residenceStatus = ResidenceStatus.THUONG_TRU;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @Size(max = 1000, message = "Ghi chú không được dài quá 1000 ký tự.")
    private String notes;

    /**
     * Bảo đảm trạng thái Tạm trú/Tạm vắng có đủ khoảng ngày hợp lệ.
     * Trạng thái Thường trú được Service tự động đưa ngày về {@code null}.
     *
     * @return {@code true} nếu dữ liệu ngày cư trú hợp lệ
     */
    @AssertTrue(message = "Tạm trú hoặc Tạm vắng bắt buộc nhập từ ngày đến ngày hợp lệ (ngày kết thúc >= ngày bắt đầu).")
    public boolean isResidenceDatesValid() {
        if (residenceStatus == null || residenceStatus == ResidenceStatus.THUONG_TRU) {
            return true;
        }
        return startDate != null && endDate != null && !endDate.isBefore(startDate);
    }

    public Long getApartmentId() {
        return apartmentId;
    }

    public void setApartmentId(Long apartmentId) {
        this.apartmentId = apartmentId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = normalizeOptional(fullName);
    }

    public String getNationalId() {
        return nationalId;
    }

    public void setNationalId(String nationalId) {
        this.nationalId = normalizeOptional(nationalId);
    }

    public LocalDate getNationalIdIssueDate() {
        return nationalIdIssueDate;
    }

    public void setNationalIdIssueDate(LocalDate nationalIdIssueDate) {
        this.nationalIdIssueDate = nationalIdIssueDate;
    }

    public String getNationalIdIssuePlace() {
        return nationalIdIssuePlace;
    }

    public void setNationalIdIssuePlace(String nationalIdIssuePlace) {
        this.nationalIdIssuePlace = normalizeOptional(nationalIdIssuePlace);
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = normalizeOptional(phone);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = normalizeOptional(email);
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public RelationshipWithHead getRelationshipWithHead() {
        return relationshipWithHead;
    }

    public void setRelationshipWithHead(RelationshipWithHead relationshipWithHead) {
        this.relationshipWithHead = relationshipWithHead;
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
        this.notes = normalizeOptional(notes);
    }

    private static String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
