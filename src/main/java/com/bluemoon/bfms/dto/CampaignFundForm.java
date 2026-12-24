package com.bluemoon.bfms.dto;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Dữ liệu tạo/sửa đợt vận động (US-008). */
public record CampaignFundForm(
        @NotBlank(message = "Vui lòng nhập tên đợt vận động.")
        @Size(max = 150, message = "Tên đợt vận động tối đa 150 ký tự.") String fundName,
        @NotNull(message = "Vui lòng chọn ngày bắt đầu.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @NotNull(message = "Vui lòng chọn ngày kết thúc.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
        String purpose,
        @Size(max = 200, message = "Đơn vị tiếp nhận tối đa 200 ký tự.") String recipientOrganization,
        @DecimalMin(value = "0", message = "Mục tiêu vận động không được âm.")
        @Digits(integer = 10, fraction = 2, message = "Mục tiêu tối đa 10 chữ số nguyên và 2 chữ số thập phân.")
        BigDecimal targetAmount) {

    public CampaignFundForm {
        if (fundName != null) {
            int start = 0;
            int end = fundName.length();
            while (start < end && isNameWhitespace(fundName.charAt(start))) {
                start++;
            }
            while (end > start && isNameWhitespace(fundName.charAt(end - 1))) {
                end--;
            }
            fundName = fundName.substring(start, end);
        }
    }

    private static boolean isNameWhitespace(char character) {
        return Character.isWhitespace(character) || Character.isSpaceChar(character) || character == '\u0085';
    }
}
