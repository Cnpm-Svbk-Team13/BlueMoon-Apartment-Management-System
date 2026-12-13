package com.bluemoon.bfms.dto;

import com.bluemoon.bfms.model.PaymentMethod;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Dữ liệu form thu tiền và gạch nợ hóa đơn tại quầy thu ngân (US-007).
 *
 * <p>{@code expectedVersion} dùng để kiểm tra khớp với cột {@code @Version}
 * của hóa đơn, ngăn chặn thanh toán trùng đồng thời.</p>
 */
public class PaymentForm {
    @NotNull(message = "Thiếu phiên bản hóa đơn để kiểm soát đồng thời.")
    @Min(value = 0, message = "Phiên bản hóa đơn không hợp lệ.")
    private Long expectedVersion;

    @NotNull(message = "Vui lòng chọn hình thức thanh toán.")
    private PaymentMethod paymentMethod;

    @NotBlank(message = "Họ tên người nộp tiền không được để trống.")
    @Size(max = 100, message = "Họ tên người nộp tiền tối đa 100 ký tự.")
    private String payerName;

    public Long getExpectedVersion() {
        return expectedVersion;
    }

    public void setExpectedVersion(Long expectedVersion) {
        this.expectedVersion = expectedVersion;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPayerName() {
        return payerName;
    }

    public void setPayerName(String payerName) {
        this.payerName = payerName;
    }
}
