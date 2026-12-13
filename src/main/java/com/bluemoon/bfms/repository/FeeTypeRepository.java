package com.bluemoon.bfms.repository;

import com.bluemoon.bfms.model.FeeType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Truy vấn cấu hình biểu phí bắt buộc trong bảng {@code fee_types} (US-005, US-006).
 */
public interface FeeTypeRepository extends JpaRepository<FeeType, Long> {
    /**
     * Kiểm tra mã biểu phí đã tồn tại hay chưa.
     *
     * <p>Truy vấn tương đương: {@code SELECT COUNT(f) > 0 FROM fee_types f WHERE f.fee_code = ?1}.</p>
     *
     * @param feeCode mã biểu phí chuẩn hóa chữ hoa
     * @return {@code true} nếu đã tồn tại
     */
    boolean existsByFeeCode(String feeCode);

    /**
     * Tìm biểu phí theo mã duy nhất.
     *
     * <p>Truy vấn tương đương: {@code SELECT * FROM fee_types WHERE fee_code = ?1}.</p>
     *
     * @param feeCode mã biểu phí chuẩn hóa chữ hoa
     * @return biểu phí nếu tìm thấy
     */
    Optional<FeeType> findByFeeCode(String feeCode);

    /**
     * Lấy danh sách biểu phí đang kích hoạt để lập bảng kê hàng tháng.
     *
     * <p>Truy vấn tương đương:
     * {@code SELECT * FROM fee_types WHERE is_active = TRUE ORDER BY fee_code ASC}.</p>
     *
     * @return danh sách biểu phí đang áp dụng
     */
    List<FeeType> findAllByActiveTrueOrderByFeeCodeAsc();

    /**
     * Lấy toàn bộ biểu phí phục vụ màn hình quản trị cấu hình.
     *
     * <p>Truy vấn tương đương:
     * {@code SELECT * FROM fee_types ORDER BY category ASC, fee_code ASC}.</p>
     *
     * @return danh sách biểu phí sắp xếp theo nhóm và mã
     */
    List<FeeType> findAllByOrderByCategoryAscFeeCodeAsc();
}
