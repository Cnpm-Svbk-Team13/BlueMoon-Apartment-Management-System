package com.bluemoon.bfms.repository;

import com.bluemoon.bfms.model.ResidentDocument;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Truy vấn metadata tệp đính kèm nhân khẩu trong bảng {@code resident_documents} (US-002 AC 4).
 */
public interface ResidentDocumentRepository extends JpaRepository<ResidentDocument, Long> {
    /**
     * Lấy danh sách tài liệu của một nhân khẩu mới nhất trước, kèm thông tin người tải.
     *
     * @param residentId ID nhân khẩu
     * @return danh sách tài liệu sắp xếp mới nhất trước
     */
    @EntityGraph(attributePaths = "uploadedBy")
    List<ResidentDocument> findAllByResidentIdOrderByUploadedAtDescIdDesc(Long residentId);

    /**
     * Tìm đúng tài liệu thuộc về nhân khẩu chỉ định để chặn truy cập chéo (IDOR).
     *
     * @param id ID tài liệu
     * @param residentId ID nhân khẩu
     * @return tài liệu nếu khớp cả hai khóa
     */
    Optional<ResidentDocument> findByIdAndResidentId(Long id, Long residentId);

    /**
     * Đếm số tệp đính kèm của một nhân khẩu.
     *
     * @param residentId ID nhân khẩu
     * @return số tệp hiện có
     */
    long countByResidentId(Long residentId);

    /**
     * Đếm gộp số tệp đính kèm theo tập ID nhân khẩu để tránh truy vấn N+1 khi dựng danh sách.
     *
     * @param residentIds tập ID nhân khẩu
     * @return các cặp {@code [residentId, count]}
     */
    @Query("""
            select d.resident.id, count(d.id)
            from ResidentDocument d
            where d.resident.id in :residentIds
            group by d.resident.id
            """)
    List<Object[]> countByResidentIdIn(@Param("residentIds") Collection<Long> residentIds);
}
