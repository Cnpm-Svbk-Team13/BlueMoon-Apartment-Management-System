package com.bluemoon.bfms.repository;

import com.bluemoon.bfms.model.ResidenceStatus;
import com.bluemoon.bfms.model.Resident;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Truy vấn hồ sơ cư trú trong bảng {@code residents}, hỗ trợ Sprint 1 (US-001)
 * và Sprint 2 (US-002, US-003, US-004).
 */
public interface ResidentRepository extends JpaRepository<Resident, Long> {
    /**
     * Tìm hồ sơ cư trú hiện tại theo ID hồ sơ cá nhân.
     *
     * @param personId ID trong bảng {@code persons}
     * @return hồ sơ cư trú nếu có
     */
    Optional<Resident> findByPersonId(Long personId);

    /**
     * Tìm hồ sơ cư trú hiện tại theo số CCCD kèm hộ và căn hộ để kiểm tra trùng toàn cục.
     *
     * @param nationalId số CCCD 12 chữ số
     * @return hồ sơ cư trú nếu số CCCD đã gắn vào một hộ
     */
    @EntityGraph(attributePaths = {"person", "household", "household.apartment"})
    Optional<Resident> findByPersonNationalId(String nationalId);

    /**
     * Tải chi tiết một nhân khẩu kèm thông tin cá nhân, hộ và căn hộ.
     *
     * @param id ID nhân khẩu
     * @return nhân khẩu nếu tồn tại
     */
    @EntityGraph(attributePaths = {"person", "household", "household.apartment"})
    @Query("select r from Resident r where r.id = :id")
    Optional<Resident> findByIdWithDetails(@Param("id") Long id);

    /**
     * Lấy toàn bộ nhân khẩu thuộc một hộ gia đình theo thứ tự ổn định.
     *
     * @param householdId ID hộ gia đình
     * @return danh sách nhân khẩu trong hộ
     */
    @EntityGraph(attributePaths = {"person", "household", "household.apartment"})
    List<Resident> findAllByHouseholdIdOrderByIdAsc(Long householdId);

    /**
     * Lọc nhân khẩu đa tiêu chí theo khoảng tầng, mã căn, trạng thái cư trú và từ khóa
     * (tên, CCCD hoặc mã căn) phục vụ tra cứu và xuất báo cáo (US-002, US-004).
     *
     * @param minFloor tầng nhỏ nhất (hoặc {@code null})
     * @param maxFloor tầng lớn nhất (hoặc {@code null})
     * @param roomNumber mã căn hộ viết hoa (hoặc {@code null})
     * @param residenceStatus trạng thái cư trú (hoặc {@code null})
     * @param keywordPattern mẫu LIKE chữ thường dạng {@code %...%} (hoặc {@code null})
     * @return danh sách nhân khẩu sắp xếp theo tầng, mã căn và ID
     */
    @EntityGraph(attributePaths = {"person", "household", "household.apartment"})
    @Query("""
            select r
            from Resident r
            join r.person p
            join r.household h
            join h.apartment a
            where (:minFloor is null or a.floorNumber >= :minFloor)
              and (:maxFloor is null or a.floorNumber <= :maxFloor)
              and (:roomNumber is null or a.roomNumber = :roomNumber)
              and (:residenceStatus is null or r.residenceStatus = :residenceStatus)
              and (:keywordPattern is null
                   or lower(p.fullName) like :keywordPattern
                   or lower(coalesce(p.nationalId, '')) like :keywordPattern
                   or lower(a.roomNumber) like :keywordPattern)
            order by a.floorNumber asc, a.roomNumber asc, r.id asc
            """)
    List<Resident> searchResidents(
            @Param("minFloor") Integer minFloor,
            @Param("maxFloor") Integer maxFloor,
            @Param("roomNumber") String roomNumber,
            @Param("residenceStatus") ResidenceStatus residenceStatus,
            @Param("keywordPattern") String keywordPattern);
}
