package com.bluemoon.bfms.dto;

import com.bluemoon.bfms.model.AgeGroup;
import com.bluemoon.bfms.model.Gender;
import com.bluemoon.bfms.model.RelationshipWithHead;
import com.bluemoon.bfms.model.ResidenceStatus;

import java.time.LocalDate;

/**
 * Read model bất biến hiển thị hồ sơ nhân khẩu kèm thông tin căn hộ và nhóm tuổi (US-002, US-004).
 */
public record ResidentSummaryView(
        Long residentId,
        Long personId,
        Long householdId,
        Long apartmentId,
        String roomNumber,
        int floorNumber,
        String fullName,
        LocalDate dateOfBirth,
        Integer age,
        AgeGroup ageGroup,
        Gender gender,
        String nationalId,
        LocalDate nationalIdIssueDate,
        String nationalIdIssuePlace,
        String phone,
        String email,
        RelationshipWithHead relationshipWithHead,
        ResidenceStatus residenceStatus,
        LocalDate startDate,
        LocalDate endDate,
        String notes,
        long documentCount) {
}
