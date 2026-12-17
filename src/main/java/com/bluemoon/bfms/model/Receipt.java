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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Ánh xạ chứng từ biên lai chỉ-thêm (append-only) trong bảng {@code receipts} (US-007, US-009).
 *
 * <p>Tuân thủ bất biến XOR: một biên lai hoặc gắn với đúng một hóa đơn phí bắt buộc
 * ({@link ReceiptType#MANDATORY_FEE}), hoặc gắn với đúng một khoản đóng góp quỹ tự nguyện
 * ({@link ReceiptType#VOLUNTARY_FUND}).</p>
 */
@Entity
@Table(name = "receipts")
public class Receipt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Mã biên lai không được để trống.")
    @Size(max = 50, message = "Mã biên lai tối đa 50 ký tự.")
    @Column(name = "receipt_code", nullable = false, unique = true, length = 50)
    private String receiptCode;

    @NotNull(message = "Loại biên lai không được để trống.")
    @Enumerated(EnumType.STRING)
    @Column(name = "receipt_type", nullable = false, length = 20)
    private ReceiptType receiptType;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", unique = true)
    private Invoice invoice;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fund_contribution_id", unique = true)
    private FundContribution fundContribution;

    @NotBlank(message = "Tên người nộp tiền không được để trống.")
    @Size(max = 100, message = "Tên người nộp tiền tối đa 100 ký tự.")
    @Column(name = "payer_name", nullable = false, length = 100)
    private String payerName;

    @NotNull(message = "Số tiền trên biên lai không được để trống.")
    @DecimalMin(value = "0.00", message = "Số tiền trên biên lai không được âm.")
    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @NotNull(message = "Hình thức thanh toán không được để trống.")
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 20)
    private PaymentMethod paymentMethod;

    @NotNull(message = "Người xuất biên lai không được để trống.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "issued_by_user_id", nullable = false)
    private User issuedBy;

    @Column(name = "issued_at", insertable = false, updatable = false)
    private OffsetDateTime issuedAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected Receipt() {
    }

    private Receipt(
            String receiptCode,
            ReceiptType receiptType,
            Invoice invoice,
            FundContribution fundContribution,
            String payerName,
            BigDecimal totalAmount,
            PaymentMethod paymentMethod,
            User issuedBy) {
        this.receiptCode = receiptCode;
        this.receiptType = receiptType;
        this.invoice = invoice;
        this.fundContribution = fundContribution;
        this.payerName = payerName;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.issuedBy = issuedBy;
    }

    /**
     * Khởi tạo biên lai thu phí bắt buộc gắn với một hóa đơn, bảo đảm bất biến XOR
     * ({@code invoice != null} và {@code fundContributionId == null}).
     *
     * @param receiptCode mã biên lai viết hoa duy nhất
     * @param invoice hóa đơn đã được gạch nợ
     * @param payerName họ tên người trực tiếp nộp tiền
     * @param totalAmount tổng tiền thu được
     * @param paymentMethod phương thức thanh toán
     * @param issuedBy tài khoản thu ngân/kế toán xuất biên lai
     * @return bản ghi biên lai hợp lệ sẵn sàng lưu
     * @throws IllegalArgumentException nếu thiếu hóa đơn
     */
    public static Receipt forMandatoryInvoice(
            String receiptCode,
            Invoice invoice,
            String payerName,
            BigDecimal totalAmount,
            PaymentMethod paymentMethod,
            User issuedBy) {
        if (invoice == null) {
            throw new IllegalArgumentException("Biên lai phí bắt buộc phải gắn với một hóa đơn.");
        }
        return new Receipt(
                receiptCode,
                ReceiptType.MANDATORY_FEE,
                invoice,
                null,
                payerName,
                totalAmount,
                paymentMethod,
                issuedBy);
    }

    public Long getId() {
        return id;
    }

    public String getReceiptCode() {
        return receiptCode;
    }

    public ReceiptType getReceiptType() {
        return receiptType;
    }

    public Invoice getInvoice() {
        return invoice;
    }

    public Long getFundContributionId() {
        return fundContribution == null ? null : fundContribution.getId();
    }

    public FundContribution getFundContribution() {
        return fundContribution;
    }

    /**
     * Tạo phiếu riêng cho khoản đóng góp đã lưu, không tham chiếu hóa đơn.
     *
     * @param receiptCode mã phiếu tự nguyện
     * @param contribution khoản đóng góp đã lưu
     * @return phiếu mang thông tin người nộp và số tiền của khoản đóng góp
     * @throws IllegalArgumentException nếu khoản đóng góp chưa được lưu
     */
    public static Receipt forVoluntaryContribution(String receiptCode, FundContribution contribution) {
        if (contribution == null || contribution.getId() == null) {
            throw new IllegalArgumentException("Cần lưu khoản đóng góp trước khi cấp phiếu.");
        }
        return new Receipt(receiptCode, ReceiptType.VOLUNTARY_FUND, null, contribution,
                contribution.getContributorName(), contribution.getAmount(),
                contribution.getPaymentMethod(), contribution.getRecordedBy());
    }

    public String getPayerName() {
        return payerName;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public User getIssuedBy() {
        return issuedBy;
    }

    public OffsetDateTime getIssuedAt() {
        return issuedAt;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
