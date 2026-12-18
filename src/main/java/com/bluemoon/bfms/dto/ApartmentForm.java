package com.bluemoon.bfms.dto;

import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.ApartmentStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * DTO nhận dữ liệu từ form tạo hoặc chỉnh sửa căn hộ.
 *
 * <p>DTO tách hợp đồng HTTP khỏi Entity JPA. Các annotation kiểm tra dữ liệu
 * đầu vào ở tầng web; Service vẫn chịu trách nhiệm áp dụng quy tắc nghiệp vụ
 * và lưu thay đổi.</p>
 */
public class ApartmentForm {

    /** Mã định danh căn, bắt buộc và tối đa 20 ký tự. */
    @NotBlank(message = "Vui lòng nhập mã căn hộ.")
    @Size(max = 20, message = "Mã căn hộ tối đa 20 ký tự.")
    private String roomNumber;

    /** Tầng của căn; giới hạn theo tòa nhà từ tầng 1 đến tầng 30. */
    @NotNull(message = "Vui lòng nhập số tầng.")
    @Min(value = 1, message = "Số tầng phải từ 1 đến 30.")
    @Max(value = 30, message = "Số tầng phải từ 1 đến 30.")
    private Integer floorNumber;

    /**
     * Diện tích sử dụng (m²), dùng BigDecimal để tránh sai số số thực.
     *
     * <p>Giá trị phải lớn hơn 0 và có tối đa 10 chữ số phần nguyên,
     * 2 chữ số thập phân, tương ứng kiểu dữ liệu tiền/diện tích trong schema.</p>
     */
    @NotNull(message = "Vui lòng nhập diện tích sử dụng.")
    @DecimalMin(value = "0.01", message = "Diện tích sử dụng phải lớn hơn 0.")
    @Digits(
            integer = 10,
            fraction = 2,
            message = "Diện tích tối đa 10 chữ số phần nguyên và 2 chữ số thập phân."
    )
    private BigDecimal areaSqm;

    /** Loại hình mặt bằng lấy từ danh mục ApartmentType, không nhận chuỗi tự do. */
    @NotNull(message = "Vui lòng chọn loại căn hộ.")
    private ApartmentType apartmentType;

    /** Trạng thái khai thác; mặc định là căn đang trống khi tạo mới. */
    private ApartmentStatus status = ApartmentStatus.VACANT;

    /** Ghi chú bổ sung tùy chọn về căn hộ. */
    private String description;

    public ApartmentStatus getStatus() {
        return status;
    }

    public void setStatus(ApartmentStatus status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRoomNumber(){
        return this.roomNumber;
    }

    public void setRoomNumber(String roomNumber){
        this.roomNumber = roomNumber;
    }

    public Integer getFloorNumber(){
        return this.floorNumber;
    }

    public void setFloorNumber(Integer floorNumber){
        this.floorNumber = floorNumber;
    }

    public BigDecimal getAreaSqm(){
        return this.areaSqm;
    }

    public void setAreaSqm(BigDecimal areaSqm){
        this.areaSqm = areaSqm;
    }

    public ApartmentType getApartmentType(){
        return this.apartmentType;
    }

    public void setApartmentType(ApartmentType apartmentType){
        this.apartmentType = apartmentType;
    }
}
