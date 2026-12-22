package com.bluemoon.bfms.dto;

import com.bluemoon.bfms.model.PaymentMethod;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/** Dữ liệu thu quỹ tại quầy (US-009). */
public record FundContributionForm(
        @NotNull(message = "Vui lòng chọn đợt vận động.") @Positive Long fundId,
        @NotNull(message = "Vui lòng chọn căn hộ.") @Positive Long apartmentId,
        @NotBlank(message = "Vui lòng nhập tên người nộp.")
        @Size(max = 100, message = "Tên người nộp tối đa 100 ký tự.") String contributorName,
        @NotNull(message = "Vui lòng nhập số tiền.")
        @DecimalMin(value = "0", message = "Số tiền đóng góp không được âm.")
        @Digits(integer = 10, fraction = 2, message = "Số tiền tối đa 10 chữ số nguyên và 2 chữ số thập phân.")
        BigDecimal amount,
        @NotNull(message = "Vui lòng chọn hình thức thanh toán.") PaymentMethod paymentMethod,
        String notes) {

    public FundContributionForm {
        if (contributorName != null) {
            int start = 0;
            int end = contributorName.length();
            while (start < end && isNameWhitespace(contributorName.charAt(start))) {
                start++;
            }
            while (end > start && isNameWhitespace(contributorName.charAt(end - 1))) {
                end--;
            }
            contributorName = contributorName.substring(start, end);
        }
    }

    private static boolean isNameWhitespace(char character) {
        return Character.isWhitespace(character) || Character.isSpaceChar(character) || character == '\u0085';
    }
}
