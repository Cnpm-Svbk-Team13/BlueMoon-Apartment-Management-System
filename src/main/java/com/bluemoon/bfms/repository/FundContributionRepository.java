package com.bluemoon.bfms.repository;

import com.bluemoon.bfms.model.FundContribution;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

/** Truy cập dữ liệu đóng góp tự nguyện (P30, US-009, US-010). */
public interface FundContributionRepository extends JpaRepository<FundContribution, Long> {
    /**
     * Lọc đóng góp quỹ tự nguyện theo đợt vận động, khoảng thời gian và khoảng tầng
     * kèm đợt vận động, căn hộ và người ghi nhận để tổng hợp báo cáo (#P33 / US-010).
     *
     * @param fundId ID đợt vận động (hoặc {@code null} lấy tất cả)
     * @param fromAt mốc thời gian bắt đầu tính gộp (bao gồm), hoặc {@code null}
     * @param toAtExclusive mốc thời gian kết thúc loại trừ (đầu ngày kế tiếp), hoặc {@code null}
     * @param minFloor tầng bắt đầu (1..30), hoặc {@code null}
     * @param maxFloor tầng kết thúc (1..30), hoặc {@code null}
     * @return danh sách khoản đóng góp sắp theo tầng, mã căn và thời gian mới trước
     */
    @EntityGraph(attributePaths = {"fund", "apartment", "recordedBy"})
    @Query("""
            select c
            from FundContribution c
            join c.fund f
            join c.apartment a
            where (:fundId is null or f.id = :fundId)
              and (:fromAt is null or c.contributedAt >= :fromAt)
              and (:toAtExclusive is null or c.contributedAt < :toAtExclusive)
              and (:minFloor is null or a.floorNumber >= :minFloor)
              and (:maxFloor is null or a.floorNumber <= :maxFloor)
            order by a.floorNumber asc, a.roomNumber asc, c.contributedAt desc, c.id desc
            """)
    List<FundContribution> searchForReport(
            @Param("fundId") Long fundId,
            @Param("fromAt") OffsetDateTime fromAt,
            @Param("toAtExclusive") OffsetDateTime toAtExclusive,
            @Param("minFloor") Integer minFloor,
            @Param("maxFloor") Integer maxFloor);
}
