package com.bluemoon.bfms.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Ánh xạ một dòng chi tiết khoản thu trong bảng {@code invoice_items} (US-006).
 *
 * <p>Lưu snapshot tên khoản phí, diện tích, đơn giá và thành tiền tại thời điểm
 * lập bảng kê để bảo toàn số liệu lịch sử khi biểu phí thay đổi về sau.</p>
 */
@Entity
@Table(
        name = "invoice_items",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_invoice_items_invoice_fee",
                columnNames = {"invoice_id", "fee_type_id"}))
public class InvoiceItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Chi tiết phí phải gắn với một hóa đơn.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    @NotNull(message = "Chi tiết phí phải tham chiếu một biểu phí.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fee_type_id", nullable = false)
    private FeeType feeType;

    @NotBlank(message = "Tên khoản thu không được để trống.")
    @Size(max = 150, message = "Tên khoản thu tối đa 150 ký tự.")
    @Column(name = "item_name", nullable = false, length = 150)
    private String itemName;

    @NotNull(message = "Số lượng/diện tích tính phí không được để trống.")
    @DecimalMin(value = "0.01", message = "Số lượng/diện tích phải lớn hơn 0.")
    @Column(name = "quantity", nullable = false, precision = 12, scale = 2)
    private BigDecimal quantity;

    @NotNull(message = "Đơn giá không được để trống.")
    @DecimalMin(value = "0.01", message = "Đơn giá phải lớn hơn 0.")
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @NotNull(message = "Thành tiền không được để trống.")
    @DecimalMin(value = "0.01", message = "Thành tiền phải lớn hơn 0.")
    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected InvoiceItem() {
    }

    /**
     * Khởi tạo một dòng chi tiết khoản phí thuộc hóa đơn tháng.
     *
     * @param invoice hóa đơn cha
     * @param feeType biểu phí nguồn
     * @param itemName tên khoản phí tại thời điểm lập bảng kê
     * @param quantity diện tích tính phí (m²)
     * @param unitPrice đơn giá áp dụng tại thời điểm lập bảng kê
     * @param amount thành tiền đã làm tròn 2 chữ số thập phân
     */
    public InvoiceItem(
            Invoice invoice,
            FeeType feeType,
            String itemName,
            BigDecimal quantity,
            BigDecimal unitPrice,
            BigDecimal amount) {
        this.invoice = invoice;
        this.feeType = feeType;
        this.itemName = itemName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.amount = amount;
    }

    public Long getId() {
        return id;
    }

    public Invoice getInvoice() {
        return invoice;
    }

    public FeeType getFeeType() {
        return feeType;
    }

    public String getItemName() {
        return itemName;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
