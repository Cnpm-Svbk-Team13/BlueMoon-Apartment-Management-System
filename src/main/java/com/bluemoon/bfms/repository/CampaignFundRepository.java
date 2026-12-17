package com.bluemoon.bfms.repository;

import com.bluemoon.bfms.model.CampaignFund;
import com.bluemoon.bfms.model.CampaignFundStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/** Truy vấn đợt vận động (P30, US-008). */
public interface CampaignFundRepository extends JpaRepository<CampaignFund, Long> {
    List<CampaignFund> findAllByOrderByStartDateDescIdDesc();

    List<CampaignFund> findAllByStatusOrderByStartDateDescIdDesc(CampaignFundStatus status);

    /** Đồng bộ đóng/mở với thu tiền trên đúng một dòng quỹ (SELECT FOR UPDATE). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from CampaignFund f where f.id = :id")
    Optional<CampaignFund> findByIdForUpdate(@Param("id") Long id);
}
