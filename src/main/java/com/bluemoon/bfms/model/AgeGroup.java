package com.bluemoon.bfms.model;

import java.time.LocalDate;
import java.time.Period;

/**
 * Phân loại nhóm độ tuổi nhân khẩu phục vụ thống kê cư dân (US-002).
 */
public enum AgeGroup {
    /** Trẻ em dưới 15 tuổi. */
    CHILDREN,

    /** Trong độ tuổi lao động (15 đến 59 tuổi). */
    WORKING_AGE,

    /** Người cao tuổi (từ 60 tuổi trở lên). */
    ELDERLY,

    /** Chưa khai báo ngày sinh hoặc ngày sinh chưa hợp lệ. */
    UNKNOWN;

    /**
     * Tính số tuổi nguyên theo ngày hiện tại.
     *
     * @param dateOfBirth ngày sinh nhân khẩu
     * @param today ngày tham chiếu
     * @return số tuổi hoặc {@code null} nếu thiếu ngày sinh / ngày sinh ở tương lai
     */
    public static Integer calculateAge(LocalDate dateOfBirth, LocalDate today) {
        if (dateOfBirth == null || today == null || dateOfBirth.isAfter(today)) {
            return null;
        }
        return Period.between(dateOfBirth, today).getYears();
    }

    /**
     * Xác định nhóm tuổi dựa trên ngày sinh và ngày tham chiếu.
     *
     * @param dateOfBirth ngày sinh nhân khẩu
     * @param today ngày tham chiếu
     * @return nhóm tuổi tương ứng
     */
    public static AgeGroup from(LocalDate dateOfBirth, LocalDate today) {
        Integer age = calculateAge(dateOfBirth, today);
        if (age == null) {
            return UNKNOWN;
        }
        if (age < 15) {
            return CHILDREN;
        }
        if (age < 60) {
            return WORKING_AGE;
        }
        return ELDERLY;
    }
}
