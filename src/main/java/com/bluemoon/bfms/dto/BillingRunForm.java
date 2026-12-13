package com.bluemoon.bfms.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Dữ liệu form kích hoạt lập bảng kê thu phí hàng tháng tự động (US-006).
 */
public class BillingRunForm {
    @NotNull(message = "Tháng kỳ thu không được để trống.")
    @Min(value = 1, message = "Tháng kỳ thu phải từ 1 đến 12.")
    @Max(value = 12, message = "Tháng kỳ thu phải từ 1 đến 12.")
    private Integer periodMonth;

    @NotNull(message = "Năm kỳ thu không được để trống.")
    @Min(value = 2020, message = "Năm kỳ thu tối thiểu là 2020.")
    @Max(value = 2100, message = "Năm kỳ thu tối đa là 2100.")
    private Integer periodYear;

    @NotNull(message = "Hạn thanh toán không được để trống.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dueDate;

    public Integer getPeriodMonth() {
        return periodMonth;
    }

    public void setPeriodMonth(Integer periodMonth) {
        this.periodMonth = periodMonth;
    }

    public Integer getPeriodYear() {
        return periodYear;
    }

    public void setPeriodYear(Integer periodYear) {
        this.periodYear = periodYear;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
}
