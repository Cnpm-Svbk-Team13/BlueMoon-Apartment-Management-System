package com.bluemoon.bfms.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * Ánh xạ một hóa đơn phí bắt buộc hàng tháng trong bảng {@code invoices} (US-006, US-007, US-011).
 *
 * <p>Sử dụng khóa lạc quan {@link Version} trên cột {@code version} để ngăn
 * thanh toán trùng đồng thời (double-payment) khi nhiều thủ quỹ thao tác cùng lúc.</p>
 */
@Entity
@Table(
        name = "invoices",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_invoices_apartment_period",
                columnNames = {"apartment_id", "period_month", "period_year"}))
public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Mã hóa đơn không được để trống.")
    @Size(max = 50, message = "Mã hóa đơn tối đa 50 ký tự.")
    @Column(name = "invoice_code", nullable = false, unique = true, length = 50)
    private String invoiceCode;

    @NotNull(message = "Hóa đơn phải gắn với một căn hộ.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment;

    @NotNull(message = "Tháng kỳ thu không được để trống.")
    @Min(value = 1, message = "Tháng kỳ thu phải từ 1 đến 12.")
    @Max(value = 12, message = "Tháng kỳ thu phải từ 1 đến 12.")
    @Column(name = "period_month", nullable = false)
    private Integer periodMonth;

    @NotNull(message = "Năm kỳ thu không được để trống.")
    @Min(value = 2020, message = "Năm kỳ thu không hợp lệ.")
    @Max(value = 2100, message = "Năm kỳ thu không hợp lệ.")
    @Column(name = "period_year", nullable = false)
    private Integer periodYear;

    @NotNull(message = "Diện tích snapshot không được để trống.")
    @DecimalMin(value = "0.01", message = "Diện tích tính phí phải lớn hơn 0.")
    @Column(name = "area_sqm_snapshot", nullable = false, precision = 12, scale = 2)
    private BigDecimal areaSqmSnapshot;

    @NotNull(message = "Tổng tiền hóa đơn không được để trống.")
    @DecimalMin(value = "0.00", message = "Tổng tiền hóa đơn không được âm.")
    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @NotNull(message = "Trạng thái thanh toán không được để trống.")
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    @NotNull(message = "Hạn thanh toán không được để trống.")
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "paid_at")
    private OffsetDateTime paidAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paid_by_user_id")
    private User paidBy;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private OffsetDateTime updatedAt;

    protected Invoice() {
    }

    /**
     * Khởi tạo hóa đơn mới ở trạng thái {@link PaymentStatus#UNPAID}.
     *
     * @param invoiceCode mã hóa đơn viết hoa duy nhất
     * @param apartment căn hộ chịu phí
     * @param periodMonth tháng kỳ thu (1..12)
     * @param periodYear năm kỳ thu (2020..2100)
     * @param areaSqmSnapshot diện tích thông thủy tại thời điểm lập bảng kê
     * @param totalAmount tổng tiền phải thu
     * @param dueDate hạn nộp phí
     */
    public Invoice(
            String invoiceCode,
            Apartment apartment,
            Integer periodMonth,
            Integer periodYear,
            BigDecimal areaSqmSnapshot,
            BigDecimal totalAmount,
            LocalDate dueDate) {
        this.invoiceCode = invoiceCode;
        this.apartment = apartment;
        this.periodMonth = periodMonth;
        this.periodYear = periodYear;
        this.areaSqmSnapshot = areaSqmSnapshot;
        this.totalAmount = totalAmount;
        this.dueDate = dueDate;
    }

    /**
     * Chuyển hóa đơn từ chưa thanh toán sang đã thanh toán trong giao dịch gạch nợ.
     *
     * @param paidBy tài khoản thu ngân/kế toán xác nhận thu tiền
     * @param paidAt thời điểm thanh toán
     * @throws IllegalStateException nếu hóa đơn đã được thanh toán trước đó
     * @throws IllegalArgumentException nếu thiếu tài khoản xác nhận hoặc thời điểm thu
     */
    public void markPaid(User paidBy, OffsetDateTime paidAt) {
        if (this.paymentStatus == PaymentStatus.PAID) {
            throw new IllegalStateException("Hóa đơn đã được thanh toán trước đó.");
        }
        if (paidBy == null) {
            throw new IllegalArgumentException("Cần tài khoản xác nhận thu tiền.");
        }
        if (paidAt == null) {
            throw new IllegalArgumentException("Cần thời điểm xác nhận thanh toán.");
        }
        this.paymentStatus = PaymentStatus.PAID;
        this.paidBy = paidBy;
        this.paidAt = paidAt;
    }

    public Long getId() {
        return id;
    }

    public String getInvoiceCode() {
        return invoiceCode;
    }

    public Apartment getApartment() {
        return apartment;
    }

    public Integer getPeriodMonth() {
        return periodMonth;
    }

    public Integer getPeriodYear() {
        return periodYear;
    }

    public BigDecimal getAreaSqmSnapshot() {
        return areaSqmSnapshot;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public OffsetDateTime getPaidAt() {
        return paidAt;
    }

    public User getPaidBy() {
        return paidBy;
    }

    public Long getVersion() {
        return version;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}
