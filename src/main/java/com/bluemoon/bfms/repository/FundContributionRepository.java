package com.bluemoon.bfms.repository;

import com.bluemoon.bfms.model.FundContribution;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/** Truy cập dữ liệu đóng góp tự nguyện (P30, US-009, US-010). */
public interface FundContributionRepository
        extends JpaRepository<FundContribution, Long>, JpaSpecificationExecutor<FundContribution> {

    /**
     * Nạp danh sách đóng góp theo {@link Specification} kèm các quan hệ cần thiết cho báo cáo
     * để tránh lỗi N+1 khi render ngoài phiên JPA.
     *
     * @param spec điều kiện lọc động (chỉ sinh mệnh đề {@code WHERE} cho tham số khác {@code null})
     * @param sort thứ tự sắp xếp kết quả
     * @return danh sách đóng góp khớp bộ lọc
     */
    @Override
    @EntityGraph(attributePaths = {"fund", "apartment", "recordedBy"})
    List<FundContribution> findAll(Specification<FundContribution> spec, Sort sort);

    /**
     * Lọc đóng góp quỹ tự nguyện theo đợt vận động, khoảng thời gian và khoảng tầng
     * bằng {@link Specification} để tránh lỗi typed-null ({@code ? IS NULL}) trên PostgreSQL 17
     * khi tham số lọc mang giá trị {@code null} (#172, #P33 / US-010).
     *
     * <p>Chỉ sinh điều kiện {@code WHERE} khi tham số khác {@code null}; giữ nguyên chữ ký
     * tương thích với {@code FinancialReportService} và các kiểm thử hiện hành.</p>
     *
     * @param fundId ID đợt vận động (hoặc {@code null} lấy tất cả)
     * @param fromAt mốc thời gian bắt đầu tính gộp (bao gồm), hoặc {@code null}
     * @param toAtExclusive mốc thời gian kết thúc loại trừ (đầu ngày kế tiếp), hoặc {@code null}
     * @param minFloor tầng bắt đầu (1..30), hoặc {@code null}
     * @param maxFloor tầng kết thúc (1..30), hoặc {@code null}
     * @return danh sách khoản đóng góp sắp theo tầng, mã căn, thời gian mới trước và ID giảm dần
     */
    default List<FundContribution> searchForReport(
            Long fundId,
            OffsetDateTime fromAt,
            OffsetDateTime toAtExclusive,
            Integer minFloor,
            Integer maxFloor) {
        Specification<FundContribution> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (fundId != null) {
                // Đọc trực tiếp khóa ngoại fund_id, tránh phát sinh JOIN trùng với campaign_funds.
                predicates.add(cb.equal(root.get("fund").get("id"), fundId));
            }
            if (fromAt != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("contributedAt"), fromAt));
            }
            if (toAtExclusive != null) {
                predicates.add(cb.lessThan(root.get("contributedAt"), toAtExclusive));
            }
            if (minFloor != null || maxFloor != null) {
                Path<Integer> floor = root.get("apartment").get("floorNumber");
                if (minFloor != null) {
                    predicates.add(cb.greaterThanOrEqualTo(floor, minFloor));
                }
                if (maxFloor != null) {
                    predicates.add(cb.lessThanOrEqualTo(floor, maxFloor));
                }
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        Sort sort = Sort.by(
                Sort.Order.asc("apartment.floorNumber"),
                Sort.Order.asc("apartment.roomNumber"),
                Sort.Order.desc("contributedAt"),
                Sort.Order.desc("id"));
        return findAll(spec, sort);
    }
}
