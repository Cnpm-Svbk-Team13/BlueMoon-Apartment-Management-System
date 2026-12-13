package com.bluemoon.bfms.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Ánh xạ một biểu phí bắt buộc theo mét vuông trong bảng {@code fee_types} (US-005).
 *
 * <p>Đơn giá lưu bằng {@link BigDecimal} với {@code DECIMAL(12,2)}; ràng buộc
 * khoảng giá theo Thông tư 02/2016/TT-BXD được kiểm tra ở tầng Service và
 * ràng buộc CHECK của PostgreSQL.</p>
 */
@Entity
@Table(name = "fee_types")
public class FeeType {
    public static final String DEFAULT_CALCULATION_UNIT = "VND_PER_SQM_MONTH";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Mã biểu phí không được để trống.")
    @Size(max = 30, message = "Mã biểu phí tối đa 30 ký tự.")
    @Column(name = "fee_code", nullable = false, unique = true, length = 30)
    private String feeCode;

    @NotBlank(message = "Tên biểu phí không được để trống.")
    @Size(max = 150, message = "Tên biểu phí tối đa 150 ký tự.")
    @Column(name = "fee_name", nullable = false, length = 150)
    private String feeName;

    @NotNull(message = "Loại biểu phí không được để trống.")
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private FeeCategory category;

    @NotNull(message = "Đơn giá không được để trống.")
    @DecimalMin(value = "0.01", message = "Đơn giá phải lớn hơn 0.")
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @NotBlank(message = "Đơn vị tính không được để trống.")
    @Size(max = 30)
    @Column(name = "calculation_unit", nullable = false, length = 30)
    private String calculationUnit = DEFAULT_CALCULATION_UNIT;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private OffsetDateTime updatedAt;

    protected FeeType() {
    }

    /**
     * Khởi tạo biểu phí mới ở trạng thái đang kích hoạt.
     *
     * @param feeCode mã biểu phí viết hoa duy nhất
     * @param feeName tên hiển thị của biểu phí
     * @param category nhóm phí dịch vụ hoặc quản lý
     * @param unitPrice đơn giá theo m²/tháng
     * @param description mô tả tùy chọn
     */
    public FeeType(
            String feeCode,
            String feeName,
            FeeCategory category,
            BigDecimal unitPrice,
            String description) {
        this.feeCode = feeCode;
        this.feeName = feeName;
        this.category = category;
        this.unitPrice = unitPrice;
        this.description = description;
    }

    /**
     * Cập nhật thông tin biểu phí được phép điều chỉnh qua nghiệp vụ US-005.
     *
     * @param feeName tên biểu phí mới
     * @param category phân loại biểu phí
     * @param unitPrice đơn giá mới theo m²/tháng
     * @param active trạng thái áp dụng trong kỳ lập bảng kê mới
     * @param description mô tả tùy chọn
     */
    public void updateDetails(
            String feeName,
            FeeCategory category,
            BigDecimal unitPrice,
            boolean active,
            String description) {
        this.feeName = feeName;
        this.category = category;
        this.unitPrice = unitPrice;
        this.active = active;
        this.description = description;
    }

    /**
     * Bật hoặc tắt áp dụng biểu phí.
     *
     * @param active {@code true} nếu đang áp dụng
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getFeeCode() {
        return feeCode;
    }

    public String getFeeName() {
        return feeName;
    }

    public FeeCategory getCategory() {
        return category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public String getCalculationUnit() {
        return calculationUnit;
    }

    public boolean isActive() {
        return active;
    }

    public String getDescription() {
        return description;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}
