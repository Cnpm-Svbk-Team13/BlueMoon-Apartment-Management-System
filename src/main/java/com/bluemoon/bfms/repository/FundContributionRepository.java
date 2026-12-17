package com.bluemoon.bfms.repository;

import com.bluemoon.bfms.model.FundContribution;
import org.springframework.data.jpa.repository.JpaRepository;

/** Truy cập dữ liệu đóng góp tự nguyện (P30, US-009). */
public interface FundContributionRepository extends JpaRepository<FundContribution, Long> {
}
