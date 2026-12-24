# Sổ mã định danh — Báo cáo cuối kỳ Nhóm 13 (C1)

> **Người phụ trách chính:** Phạm Nam Khánh (phát hành C1 trước 10:00 ngày 23/12/2026).
> **Quy ước:** Giữ nguyên kiểu mã có gạch nối của repository (`RAW-001`, `US-001`, `US-SEC-01`, `NFR-01`, `RSK-01`). Các mã mới tạo theo cùng kiểu: `MT-01`, `EP-01`, `FE-01`, `PBI-001`, `UC-001`, `QT-01`, `KB-01`, `TC-001-01`, `BUG-001`, `AI-001`.
> **Công việc trong Sprint:** Giữ nguyên mã sẵn có của repository (`DB-01`, `BE-01`, `FE-01`… cho Sprint 1; `#P01`…`#P47` cho Sprint 2–4), không đánh lại theo kiểu `T0121`.

## 1. Yêu cầu thô (`RAW-001` – `RAW-032`) — Đã nạp 32 mã

| Mã | Tên ngắn | Nguồn | Người phụ trách |
|---|---|---|---|
| RAW-001 | Cần quản lý danh mục căn hộ (mã căn, tầng, diện tích, loại căn hộ) làm cơ sở tính phí. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-002 | Quản lý thông tin hồ sơ chủ hộ (Họ tên, SĐT, CCCD, Email). | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-003 | Quản lý danh sách nhân khẩu thực tế sinh sống theo từng căn hộ. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-004 | Ghi nhận mối quan hệ với chủ hộ (vợ/chồng, con, người thuê...). | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-005 | Lưu trữ chi tiết CCCD/Định danh của cư dân đủ tuổi. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-006 | Quản lý trạng thái cư trú (thường trú, tạm trú, tạm vắng) và thời hạn. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-007 | Tự động phân loại độ tuổi cư dân (trẻ em, người cao tuổi) phục vụ công tác dân phố. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-008 | Đính kèm/Lưu trữ tệp tin hình ảnh giấy tờ (CCCD, hợp đồng thuê nhà). | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-009 | Xuất báo cáo danh sách cư dân (Excel/PDF) theo tầng/tòa nhà phục vụ báo cáo cơ quan chức năng. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-010 | Tìm kiếm nhanh cư dân theo tên, SĐT để tra cứu số căn hộ. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-011 | Quản lý danh mục các khoản phí dịch vụ và phí quản lý chung cư. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-012 | Tự động tính phí quản lý và dịch vụ dựa trên diện tích căn hộ và đơn giá. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-013 | Linh hoạt thiết lập đơn giá phí dịch vụ theo loại căn hộ hoặc từng đợt áp dụng. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-014 | Cho phép thay đổi, điều chỉnh đơn giá phí quản lý chung cư linh hoạt theo thời gian. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-015 | Tự động tổng hợp và lập bảng kê thông báo phí hàng tháng cho từng căn hộ. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-016 | Ghi nhận thanh toán và cập nhật trạng thái nộp tiền phí của căn hộ. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-017 | Tra cứu lịch sử đóng phí cố định chi tiết theo từng căn hộ. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-018 | Xuất báo cáo doanh thu phí dịch vụ/quản lý thực tế thu được định kỳ. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-019 | Tổng hợp và quản lý danh sách căn hộ nợ phí để phục vụ đôn đốc thu nợ. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-020 | In phiếu thu / biên lai xác nhận nộp phí cố định đưa cho cư dân. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-021 | Quản lý tạo và thiết lập các đợt vận động quyên góp/từ thiện độc lập. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-022 | Quy định khoản đóng góp quyên góp mang tính tự nguyện, không được gán định mức/công thức tự động. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-023 | Ghi nhận tiền đóng góp tự nguyện (tiền mặt/chuyển khoản) và in phiếu thu/xác nhận ủng hộ. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-024 | Phân tách rõ ràng giữa Phí bắt buộc (Mục A) và Ủng hộ tự nguyện (Mục B) trên Thông báo thu tiền. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-025 | Không tính nợ xấu hay phạt đọng đối với khoản đóng góp quỹ tự nguyện chưa nộp. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-026 | Xuất danh sách tổng kết đợt quyên góp (chi tiết theo hộ và tổng tiền) phục vụ công khai và bàn giao. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-027 | Cung cấp bộ lọc thống kê thu quỹ theo tầng, đợt vận động, khoảng thời gian để đối soát quỹ. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-028 | Hỗ trợ tính năng ẩn thông tin cá nhân nhạy cảm (CCCD) trên danh sách công khai. | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-029 | Quản lý phương tiện gửi và tự động tính phí gửi xe hàng tháng vào bảng kê. *(Roadmap v2.0)* | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-030 | Tích hợp nhập/đối soát dữ liệu điện, nước, internet từ đối tác để thu hộ. *(Roadmap v2.0)* | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-031 | Tích hợp thanh toán QR Code và tự động gạch nợ trên phần mềm. *(Roadmap v2.0)* | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |
| RAW-032 | Phát triển ứng dụng Mobile / Portal cho cư dân tra cứu thông tin phí và quỹ. *(Roadmap v2.0)* | 06_client_wishlist_as_is_to_be_nfr.md | Khánh |

## 2. User Story (`US-SEC-01/02`, `US-001` – `US-011`) — Đã nạp 13 mã

| Mã | Tên ngắn | Nguồn | Người phụ trách |
|---|---|---|---|
| US-SEC-01 | Quản lý Tài khoản Ban Quản trị & Phân quyền RBAC | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| US-SEC-02 | Xác thực Người dùng, Đăng nhập hệ thống & Đổi mật khẩu | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| US-001 | Quản lý Thông tin Căn hộ và Chủ hộ | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| US-002 | Thêm mới và Quản lý Chi tiết Nhân khẩu | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| US-003 | Quản lý Trạng thái và Biến động Cư trú | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| US-004 | Trích xuất Báo cáo Nhân khẩu học Hành chính | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| US-005 | Khởi tạo & Quản lý Biểu phí | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| US-006 | Tính phí tự động hàng tháng | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| US-007 | Thu tiền, Gạch nợ & In phiếu PDF | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| US-008 | Tạo và Quản lý Đợt Vận động Quyên góp | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| US-009 | Ghi nhận Đóng góp Tự nguyện & In Phiếu Xác nhận | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| US-010 | Báo cáo Tổng kết Đợt Vận động & Công khai Quỹ | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| US-011 | Tra cứu Lịch sử & Báo cáo Nợ phí | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |

## 3. Yêu cầu phi chức năng (`NFR-01` – `NFR-05`) — Đã nạp 5 mã

| Mã | Tên ngắn | Nguồn | Người phụ trách |
|---|---|---|---|
| NFR-01 | Hiệu năng & Chịu tải: Hệ thống phản hồi nhanh chóng, hoạt động mượt mà ngay cả trong giờ cao điểm (đầu tháng/cuố… | 06_client_wishlist_as_is_to_be_nfr.md | Hoà |
| NFR-02 | Bảo mật, Phân quyền & Pháp lý: Bảo vệ nghiêm ngặt dữ liệu cá nhân cư dân và số liệu tài chính; tuân thủ tuyệt đối quy địn… | 06_client_wishlist_as_is_to_be_nfr.md | Hoà |
| NFR-03 | Toàn vẹn & Chính xác dữ liệu: Số liệu tiền bạc và thông tin cư dân phải đảm bảo chính xác tuyệt đối, không được phép sai… | 06_client_wishlist_as_is_to_be_nfr.md | Hoà |
| NFR-04 | Khả dụng & Trải nghiệm (UI/UX): Giao diện trực quan, thuần Việt, thiết kế thân thiện cho người dùng không chuyên IT hoặc n… | 06_client_wishlist_as_is_to_be_nfr.md | Hoà |
| NFR-05 | Tin cậy, Bảo trì & Khả năng mở rộng: Hệ thống vận hành ổn định, an toàn dữ liệu và có kiến trúc sẵn sàng mở rộng các tính năng … | 06_client_wishlist_as_is_to_be_nfr.md | Hoà |

## 4. Rủi ro (`RSK-01` – `RSK-13`) — Đã nạp 13 mã

> *Lưu ý:* Bộ `RSK-01..RSK-13` từ `10_ke_hoach_quan_ly_rui_ro_toan_dien.md` là nguồn chuẩn duy nhất (4 rủi ro kỹ thuật trong `07_traceability_matrix_va_quan_ly_rui_ro.md` đã được gộp vào `RSK-10..RSK-13`).

| Mã | Tên ngắn | Nguồn | Người phụ trách |
|---|---|---|---|
| RSK-01 | Nhân sự phải tham gia nhiều môn học/dự án cùng lúc hoặc rời dự án | 10_ke_hoach_quan_ly_rui_ro_toan_dien.md | Khánh |
| RSK-02 | Các bên liên quan (BQT/Kế toán) thay đổi yêu cầu hoặc bổ sung yêu cầu mới sau khi bắt đầu dự án | 10_ke_hoach_quan_ly_rui_ro_toan_dien.md | Khánh |
| RSK-03 | Các tài liệu kỹ thuật và tài liệu thiết kế kèm theo mã nguồn chưa hoàn thiện | 10_ke_hoach_quan_ly_rui_ro_toan_dien.md | Khánh |
| RSK-04 | Thiếu sự tương tác, trao đổi đa chiều dẫn đến hiểu lầm, bất đồng quan điểm nghiệp vụ | 10_ke_hoach_quan_ly_rui_ro_toan_dien.md | Khánh |
| RSK-05 | Sự chậm trễ trong các giai đoạn dự án trước đó dồn áp lực sang giai đoạn sau | 10_ke_hoach_quan_ly_rui_ro_toan_dien.md | Khánh |
| RSK-06 | Hành động pháp lý trì hoãn hoặc tạm dừng dự án (Tranh chấp BQT cũ - mới) | 10_ke_hoach_quan_ly_rui_ro_toan_dien.md | Khánh |
| RSK-07 | Khách hàng từ chối nghiệm thu sản phẩm do giao diện khó dùng hoặc sai lệch số liệu | 10_ke_hoach_quan_ly_rui_ro_toan_dien.md | Khánh |
| RSK-08 | Cắt giảm ngân sách dự án bất ngờ | 10_ke_hoach_quan_ly_rui_ro_toan_dien.md | Khánh |
| RSK-09 | Ước tính thời gian và chi phí quá lạc quan (Over-optimistic estimation) | 10_ke_hoach_quan_ly_rui_ro_toan_dien.md | Khánh |
| RSK-10 | Dữ liệu Excel lịch sử của BQT bị phân mảnh, sai lệch định dạng diện tích và số phòng khi import | 10_ke_hoach_quan_ly_rui_ro_toan_dien.md | Khánh |
| RSK-11 | Xung đột pháp lý giữa khoản thu bắt buộc (theo $m^2$) và tự nguyện (đóng góp), kế toán gộp nhầm gây phản ứng từ cư dân | 10_ke_hoach_quan_ly_rui_ro_toan_dien.md | Khánh |
| RSK-12 | Trùng lặp mã định danh CCCD/ĐDCN giữa các căn hộ khi một cư dân sở hữu hoặc thuê nhiều phòng | 10_ke_hoach_quan_ly_rui_ro_toan_dien.md | Khánh |
| RSK-13 | Lỗi giao dịch đồng thời (ACID Transaction Failure) khi nhiều kế toán cùng gạch nợ cho một căn hộ tại quầy | 10_ke_hoach_quan_ly_rui_ro_toan_dien.md | Khánh |
| RSK-14 | Lệch quy tắc nghiệp vụ, thiếu kiểm chứng hoặc rò rỉ dữ liệu nhạy cảm khi sử dụng công cụ AI hỗ trợ phát triển | Ch3 (`03c_rui_ro_khanh.md`, `03d_quy_uoc_ai_hoa.md`) | Khánh / Hoà |

## 5. Mục tiêu sản phẩm (`MT-01`…)

*Người phụ trách:* Nguyễn Xuân Sơn

| Mã | Tên ngắn | Nguồn | Người phụ trách |
|---|---|---|---|
| MT-01 | Số hóa toàn diện hồ sơ căn hộ, hộ gia đình và biến động cư trú tuân thủ Luật Cư trú 2020 | Ch1 (`01_tong_quan.md`), `03_tuyen_ngon_du_an.md` | Sơn |
| MT-02 | Tự động hóa lập bảng kê phí bắt buộc theo diện tích thông thủy và gạch nợ an toàn giao dịch | Ch1 (`01_tong_quan.md`), `03_tuyen_ngon_du_an.md` | Sơn |
| MT-03 | Tách biệt tuyệt đối quỹ đóng góp tự nguyện (NĐ 93/2021) và bảo vệ dữ liệu cá nhân công khai (NĐ 13/2023) | Ch1 (`01_tong_quan.md`), `08_phu_luc_tuan_thu_phap_ly.md` | Sơn |
| MT-04 | Đảm bảo chất lượng kỹ thuật, bảo mật phân quyền RBAC và khả năng truy vết 100% ở phiên bản v1.0 | Ch1 (`01_tong_quan.md`), `AGENTS.md` | Sơn |

## 6. Epic (`EP-00` – `EP-06`) — Đã chốt 7 mã

*Người phụ trách:* Phạm Nam Khánh *(Quyết định `24/12/2026`: `US-004` thuộc `EP-06` để thống nhất phân hệ Nhân khẩu, Cư trú và Báo cáo hành chính; thay thế vị trí `EPIC 1` trong bản nháp ban đầu.)*

| Mã | Tên ngắn | Nguồn | Người phụ trách |
|---|---|---|---|
| EP-00 | Quản trị hệ thống và bảo mật phân quyền RBAC (`US-SEC-01`, `US-SEC-02`) | 04_ke_hoach_du_an_va_user_story_map.md | Khánh |
| EP-01 | Quản lý căn hộ 30 tầng và hồ sơ chủ hộ (`US-001`) | 04_ke_hoach_du_an_va_user_story_map.md | Khánh |
| EP-02 | Quản lý biểu phí và tính phí bắt buộc theo diện tích (`US-005`, `US-006`) | 04_ke_hoach_du_an_va_user_story_map.md | Khánh |
| EP-03 | Thu phí bắt buộc tại quầy, tra cứu lịch sử và báo cáo nợ phí (`US-007`, `US-011`) | 04_ke_hoach_du_an_va_user_story_map.md | Khánh |
| EP-04 | Quản lý quỹ đóng góp tự nguyện và báo cáo công khai sảnh (`US-008`, `US-009`, `US-010`) | 04_ke_hoach_du_an_va_user_story_map.md | Khánh |
| EP-05 | Hệ thống tiện ích mở rộng tòa nhà ngoài phạm vi v1.0 (`RAW-029`–`RAW-032`, lộ trình v2.0) | 04_ke_hoach_du_an_va_user_story_map.md | Khánh |
| EP-06 | Quản lý nhân khẩu, biến động cư trú và báo cáo hành chính (`US-002`, `US-003`, `US-004`) | 04_ke_hoach_du_an_va_user_story_map.md | Khánh |

## 7. Feature (`FE-01` – `FE-14`) — Đã chốt 14 mã

*Người phụ trách:* Phạm Nam Khánh

| Mã | Tên ngắn | Nguồn | Người phụ trách |
|---|---|---|---|
| FE-01 | Quản lý tài khoản Ban Quản trị và phân quyền theo vai trò (`EP-00`, `US-SEC-01`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| FE-02 | Xác thực đăng nhập, khóa tự động sau 5 lần sai và đổi mật khẩu (`EP-00`, `US-SEC-02`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| FE-03 | Quản lý danh mục căn hộ 30 tầng và hồ sơ chủ hộ kèm lịch sử bất biến (`EP-01`, `US-001`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| FE-04 | Quản lý hồ sơ nhân khẩu, chặn trùng CCCD toàn cục và tệp đính kèm (`EP-06`, `US-002`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| FE-05 | Quản lý trạng thái và thời hạn cư trú theo Luật Cư trú 2020 (`EP-06`, `US-003`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| FE-06 | Lọc đa tiêu chí và xuất báo cáo nhân khẩu học hành chính Excel/PDF (`EP-06`, `US-004`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| FE-07 | Cấu hình biểu phí dịch vụ và quản lý theo Thông tư 02/2016/TT-BXD (`EP-02`, `US-005`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| FE-08 | Tính phí tự động theo diện tích thông thủy và lập bảng kê tháng (`EP-02`, `US-006`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| FE-09 | Quầy thu ngân gạch nợ an toàn đồng thời và xuất phiếu thu PDF (`EP-03`, `US-007`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| FE-10 | Khởi tạo, cập nhật và đóng mở đợt vận động quyên góp tự nguyện (`EP-04`, `US-008`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| FE-11 | Ghi nhận đóng góp tùy tâm từ 0 VNĐ và xuất phiếu xác nhận độc lập (`EP-04`, `US-009`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| FE-12 | Báo cáo tổng kết quỹ tự nguyện và chế độ công khai sảnh ẩn CCCD/SĐT (`EP-04`, `US-010`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| FE-13 | Tra cứu lịch sử thanh toán theo mã căn và báo cáo nợ phí bắt buộc (`EP-03`, `US-011`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| FE-14 | Phí gửi xe, thu hộ tiện ích, VietQR và cổng cư dân *(lộ trình v2.0)* (`EP-05`, `RAW-029`–`RAW-032`) | 04_ke_hoach_du_an_va_user_story_map.md | Khánh |

## 8. Product Backlog Item (`PBI-001` – `PBI-013`) — Đã chốt 13 mã phạm vi v1.0

*Người phụ trách:* Phạm Nam Khánh

| Mã | Tên ngắn | Nguồn | Người phụ trách |
|---|---|---|---|
| PBI-001 | Quản lý tài khoản Ban Quản trị và phân quyền RBAC (`US-SEC-01`, `FE-01`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| PBI-002 | Xác thực đăng nhập, khóa 15 phút và đổi mật khẩu (`US-SEC-02`, `FE-02`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| PBI-003 | Quản lý thông tin căn hộ 30 tầng và chủ hộ kèm lịch sử (`US-001`, `FE-03`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| PBI-004 | Thêm mới, cập nhật nhân khẩu, chặn trùng CCCD và đính kèm giấy tờ (`US-002`, `FE-04`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| PBI-005 | Quản lý trạng thái Thường trú, Tạm trú, Tạm vắng và thời hạn (`US-003`, `FE-05`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| PBI-006 | Lọc nhân khẩu đa tiêu chí và xuất báo cáo Excel/PDF (`US-004`, `FE-06`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| PBI-007 | Khởi tạo và quản lý biểu phí bắt buộc theo diện tích (`US-005`, `FE-07`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| PBI-008 | Tính phí tự động hàng tháng và lập bảng kê bất biến (`US-006`, `FE-08`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| PBI-009 | Thu tiền, gạch nợ chống trùng bằng khóa lạc quan và in phiếu thu PDF (`US-007`, `FE-09`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| PBI-010 | Tạo, chỉnh sửa và đóng mở đợt vận động quyên góp tự nguyện (`US-008`, `FE-10`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| PBI-011 | Ghi nhận đóng góp tự nguyện từ 0 VNĐ và in phiếu xác nhận PDF (`US-009`, `FE-11`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| PBI-012 | Tổng hợp báo cáo quỹ tự nguyện và chế độ công khai sảnh (`US-010`, `FE-12`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |
| PBI-013 | Tra cứu lịch sử thanh toán theo căn hộ và xuất báo cáo nợ phí (`US-011`, `FE-13`) | 05_chi_tiet_us_va_acceptance_criteria.md | Khánh |

## 9. Use Case (`UC-01` – `UC-13` và `UC-B01` – `UC-B03`) — Đã chốt đồng bộ C3

*Người phụ trách:* Phạm Nam Khánh *(chốt đồng nhất với đặc tả chi tiết tại `04b`, `04c`, `pl_b_01` và `pl_b_02`)*

| Mã | Tên ngắn | Nguồn | Người phụ trách |
|---|---|---|---|
| UC-01 | Thêm mới và cập nhật thông tin căn hộ (`US-001`) | Ch4 (`04a`, `04b`) | Khánh / Huy |
| UC-02 | Gán và thay đổi chủ hộ của căn hộ (`US-001`) | Ch4 (`04a`, `04b`) | Khánh / Huy |
| UC-03 | Thêm mới nhân khẩu và quản lý biến động cư trú (`US-002`, `US-003`) | Ch4 (`04a`, `04b`) | Khánh / Huy |
| UC-04 | Thu tiền, gạch nợ hóa đơn bắt buộc và in phiếu thu PDF (`US-007`) | Ch4 (`04a`, `04b`) | Khánh / Huy |
| UC-05 | Tổng hợp và xuất báo cáo quỹ tự nguyện công khai (`US-010`) | Ch4 (`04a`, `04b`) | Khánh / Huy |
| UC-06 | Tra cứu lịch sử thanh toán và xuất báo cáo nợ phí bắt buộc (`US-011`) | Ch4 (`04a`, `04b`) | Khánh / Huy |
| UC-07 | Quản lý tài khoản Ban Quản trị (`US-SEC-01`) | Ch4 (`04a`, `04c`) | Khánh / Hoà |
| UC-08 | Xuất báo cáo cư dân (`US-004`) | Ch4 (`04a`, `04c`) | Khánh / Hoà |
| UC-09 | Cấu hình biểu phí bắt buộc (`US-005`) | Ch4 (`04a`, `04c`) | Khánh / Hoà |
| UC-10 | Lập hóa đơn phí bắt buộc theo tháng (`US-006`) | Ch4 (`04a`, `04c`) | Khánh / Hoà |
| UC-11 | Quản lý đợt vận động tự nguyện (`US-008`) | Ch4 (`04a`, `04c`) | Khánh / Hoà |
| UC-12 | Ghi nhận đóng góp tự nguyện và xuất phiếu xác nhận (`US-009`) | Ch4 (`04a`, `04c`) | Khánh / Hoà |
| UC-13 | Đăng nhập và đổi mật khẩu (`US-SEC-02`) | Ch4 (`04a`), PL B (`pl_b_01`) | Khánh / Hoà |
| UC-B01 | Cập nhật hồ sơ chủ hộ dùng chung (`US-001`) | Ch4 (`04a`), PL B (`pl_b_02`) | Khánh / Huy |
| UC-B02 | Quản lý giấy tờ đính kèm hồ sơ nhân khẩu (`US-002`) | Ch4 (`04a`), PL B (`pl_b_02`) | Khánh / Huy |
| UC-B03 | Tra cứu nhanh và lọc danh sách nhân khẩu (`US-004`) | Ch4 (`04a`), PL B (`pl_b_02`) | Khánh / Huy |

## 10. Quy tắc nghiệp vụ (`QT-01`…)

*Người phụ trách:* Phạm Thái Hoà

| Mã | Tên ngắn | Nguồn | Người phụ trách |
|---|---|---|---|
|  |  |  |  |

## 11. Kịch bản kiểm thử (`KB-01`…)

*Người phụ trách:* Nguyễn Hợp Huy

| Mã | Tên ngắn | Nguồn | Người phụ trách |
|---|---|---|---|
|  |  |  |  |

## 12. Test Case (`TC-001-01`…)

*Người phụ trách:* Nguyễn Hợp Huy

| Mã | Tên ngắn | Nguồn | Người phụ trách |
|---|---|---|---|
|  |  |  |  |

## 13. Lỗi (`BUG-001`…)

*Người phụ trách:* Nguyễn Hợp Huy

| Mã | Tên ngắn | Nguồn | Người phụ trách |
|---|---|---|---|
|  |  |  |  |

## 14. Nhật ký sử dụng AI (`AI-001`…)

*Người phụ trách:* Mỗi thành viên tự đăng ký theo dải: Đức Anh `AI-001`–`AI-020`, Khánh `AI-021`–`AI-040`, Sơn `AI-041`–`AI-060`, Hoà `AI-061`–`AI-080`, Huy `AI-081`–`AI-100`.

| Mã | Tên ngắn | Nguồn | Người phụ trách |
|---|---|---|---|
| AI-001 – AI-011 | Nhật ký sử dụng AI xây dựng giao diện Thymeleaf và kiểm thử giao diện | `pl_a_04_ducanh.md` | Đức Anh |
| AI-021 | Khởi tạo kế hoạch và bộ 22 kịch bản UAT Sprint 1 | `pl_a_02_khanh.md` | Khánh |
| AI-022 | Thực thi UAT Sprint 1 trên Chrome kết nối PostgreSQL 17 và tổng hợp báo cáo | `pl_a_02_khanh.md` | Khánh |
| AI-023 | Rà soát đối chiếu lỗi UAT Sprint 1 với backlog để tách gói sửa lỗi `#P42`–`#P44` | `pl_a_02_khanh.md` | Khánh |
| AI-024 | Soạn thảo, thực thi UAT Chặng 1 (Cư dân, Cư trú, Excel/PDF) và lập báo cáo | `pl_a_02_khanh.md` | Khánh |
| AI-025 | Xây dựng kế hoạch phát hành theo chuẩn SemVer và ghi chú phát hành `v0.1.0`–`v0.3.0` | `pl_a_02_khanh.md` | Khánh |
| AI-026 | Đồng bộ tài liệu kiến trúc hệ thống và phụ lục tuân thủ pháp lý với mã nguồn thực tế | `pl_a_02_khanh.md` | Khánh |
| AI-027 | Soạn thảo, thực thi UAT Chặng 2 (Biểu phí, Bảng kê, Quầy thu, `@Version`) và kiểm chứng PDF | `pl_a_02_khanh.md` | Khánh |
| AI-028 | Thực thi Final UAT tổng thể `v1.0` (4 luồng cốt lõi, Public Mode, PostgreSQL 17) | `pl_a_02_khanh.md` | Khánh |
| AI-061 | Triển khai xuất báo cáo cư dân | `pl_a_03_hoa.md` | Hoà |
| AI-062 | Đồng bộ giao diện cư dân và xử lý tệp | `pl_a_03_hoa.md` | Hoà |
| AI-063 | Triển khai biểu phí và lập hóa đơn | `pl_a_03_hoa.md` | Hoà |
| AI-064 | Sửa lỗi ở tầng dịch vụ biểu phí và lập hóa đơn | `pl_a_03_hoa.md` | Hoà |
| AI-065 | Triển khai gạch nợ và phiếu thu phí | `pl_a_03_hoa.md` | Hoà |
| AI-066 | Bổ sung tra cứu hóa đơn đã thanh toán | `pl_a_03_hoa.md` | Hoà |
| AI-067 | Điều chỉnh bộ kiểm thử biểu phí | `pl_a_03_hoa.md` | Hoà |
| AI-068 | Việt hóa thông báo tài khoản và xác thực | `pl_a_03_hoa.md` | Hoà |
| AI-069 | Triển khai đợt vận động, đóng góp và phiếu thu quỹ | `pl_a_03_hoa.md` | Hoà |
| AI-070 | Sửa lỗi kiểm thử chấp nhận phân hệ cư dân | `pl_a_03_hoa.md` | Hoà |
| AI-071 | Chuyển hướng thu ngân sau đăng nhập | `pl_a_03_hoa.md` | Hoà |
| AI-072 | Kiểm tra dữ liệu đóng góp và xuất phiếu thu | `pl_a_03_hoa.md` | Hoà |
