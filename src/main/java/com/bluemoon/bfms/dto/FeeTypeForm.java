package com.bluemoon.bfms.dto;

import com.bluemoon.bfms.model.FeeCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Dữ liệu form tạo hoặc cập nhật biểu phí bắt buộc theo m² (US-005).
 */
public class FeeTypeForm {
    @NotBlank(message = "Mã biểu phí không được để trống.")
    @Size(max = 30, message = "Mã biểu phí tối đa 30 ký tự.")
    private String feeCode;

    @NotBlank(message = "Tên biểu phí không được để trống.")
    @Size(max = 150, message = "Tên biểu phí tối đa 150 ký tự.")
    private String feeName;

    @NotNull(message = "Loại biểu phí không được để trống.")
    private FeeCategory category;

    @NotNull(message = "Đơn giá không được để trống.")
    @DecimalMin(value = "0.01", message = "Đơn giá phải lớn hơn 0.")
    private BigDecimal unitPrice;

    private Boolean active = Boolean.TRUE;

    @Size(max = 1000, message = "Mô tả tối đa 1000 ký tự.")
    private String description;

    private String revision;

    public String getRevision() {
        return revision;
    }

    public void setRevision(String revision) {
        this.revision = revision;
    }

    public String getFeeCode() {
        return feeCode;
    }

    public void setFeeCode(String feeCode) {
        this.feeCode = feeCode;
    }

    public String getFeeName() {
        return feeName;
    }

    public void setFeeName(String feeName) {
        this.feeName = feeName;
    }

    public FeeCategory getCategory() {
        return category;
    }

    public void setCategory(FeeCategory category) {
        this.category = category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
