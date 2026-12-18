package com.bluemoon.bfms.repository;

import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.List;

/**
 * Tầng truy cập dữ liệu căn hộ.
 *
 * <p>Spring Data JPA tạo truy vấn từ tên phương thức, tương tự các câu
 * {@code SELECT} có điều kiện. Repository chỉ truy vấn/lưu Entity; quy tắc
 * nghiệp vụ và kiểm tra quyền được giữ ở Service.</p>
 */
public interface ApartmentRepository extends JpaRepository<Apartment, Long> {
    /** Giới hạn kết quả tìm theo mã căn tại quầy thu quỹ. */
    List<Apartment> findTop20ByRoomNumberContainingIgnoreCaseOrderByRoomNumberAsc(String roomNumber);
    /**
     * Khóa các căn theo thứ tự ID với SELECT FOR UPDATE đến khi giao dịch lập bảng kê kết thúc.
     *
     * @return các căn hộ cần xét khi lập bảng kê
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Apartment a order by a.id")
    List<Apartment> findAllForBilling();

    /**
     * Tìm căn hộ theo mã căn.
     *
     * <p>Truy vấn tương đương: {@code SELECT a FROM Apartment a WHERE a.roomNumber = ?1}.</p>
     *
     * @param roomNumber mã căn cần tìm
     * @return căn hộ nếu có mã tương ứng
     */
    Optional<Apartment> findByRoomNumber(String roomNumber);

    /**
     * Kiểm tra mã căn đã được sử dụng hay chưa.
     *
     * <p>Truy vấn tương đương: {@code SELECT COUNT(a) FROM Apartment a WHERE a.roomNumber = ?1};
     * kết quả được chuyển thành {@code true} nếu số lượng lớn hơn 0.</p>
     *
     * @param roomNumber mã căn cần kiểm tra
     * @return {@code true} nếu đã tồn tại, ngược lại {@code false}
     */
    boolean existsByRoomNumber(String roomNumber);

    /**
     * Lấy các căn thuộc một tầng.
     *
     * <p>Truy vấn tương đương: {@code SELECT a FROM Apartment a WHERE a.floorNumber = ?1}.
     * Phương thức này không quy định thứ tự kết quả.</p>
     *
     * @param floorNumber số tầng cần lọc
     * @return danh sách căn tại tầng đó
     */
    List<Apartment> findByFloorNumber(Integer floorNumber);

    /**
     * Lấy các căn thuộc một tầng và sắp xếp theo mã căn tăng dần.
     *
     * <p>Truy vấn tương đương:
     * {@code SELECT a FROM Apartment a WHERE a.floorNumber = ?1 ORDER BY a.roomNumber}.</p>
     *
     * @param floorNumber số tầng cần lọc
     * @return danh sách căn đã sắp xếp theo mã căn
     */
    List<Apartment> findByFloorNumberOrderByRoomNumber(Integer floorNumber);

    /**
     * Đếm số căn hộ theo trạng thái sử dụng.
     *
     * <p>Truy vấn tương đương: {@code SELECT COUNT(a) FROM Apartment a WHERE a.apartmentStatus = ?1}.</p>
     *
     * @param status trạng thái căn hộ cần đếm
     * @return số lượng căn hộ có trạng thái tương ứng
     */
    long countByApartmentStatus(ApartmentStatus status);
}
