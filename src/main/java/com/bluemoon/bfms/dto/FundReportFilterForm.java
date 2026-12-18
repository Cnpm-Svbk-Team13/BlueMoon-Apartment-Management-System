package com.bluemoon.bfms.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

/** Bộ lọc bàn giao báo cáo quỹ cho P33 (US-010). */
public record FundReportFilterForm(
        @Positive Long fundId,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
        @Min(1) @Max(30) Integer minFloor,
        @Min(1) @Max(30) Integer maxFloor,
        boolean publicMode) {
}
