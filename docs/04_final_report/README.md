# Báo cáo cuối kỳ IT3180 – Nhóm 13 (BlueMoon BFMS)

- **Hạn nộp:** 25/12/2026 | **Định dạng nộp:** PDF (`build/bao_cao.pdf`) + Checklist `.xlsx`
- **Nhánh làm việc:** `docs/final-report`
- **Tài liệu kế hoạch đã duyệt:** `report_plan_v2.md` (cập nhật từ `report_assignment_plan.md`)

---

## 1. Quy trình làm việc trên GitHub

1. Cả nhóm làm việc chung trên nhánh **`docs/final-report`** (đã mở 1 Draft PR vào `main` để rà soát chéo theo từng dòng).
2. **Mỗi thành viên chỉ sửa đúng các file mang tên mình** (đã tách riêng từng mục ở các chương nhiều người viết, 5 phiếu cá nhân `11c_phieu_01..05`, 5 nhật ký AI `pl_a_01..05`) nên **không xảy ra xung đột Git**.
3. **Cách sửa nhanh trên GitHub web (không cần cài công cụ gì):**
   - Vào repo → chuyển nhánh góc trên trái sang **`docs/final-report`**.
   - Mở file `.md` của mình trong `docs/04_final_report/chapters/` hoặc `appendices/` → bấm nút bút chì ✏️ (**Edit this file**).
   - Viết xong bấm **Commit changes…** → chọn **Commit directly to the `docs/final-report` branch**.
   - Chèn ảnh: tải file `.png` vào đúng thư mục `figures/chXX/` (bấm **Add file → Upload files**), sau đó gọi ảnh bằng cú pháp `../figures/chXX/ten_anh.png`.
4. **Cập nhật tiến độ:** Mỗi thành viên tự đổi dòng `Trạng thái:` trong comment đầu file của mình; **Khánh** cập nhật tập trung bảng tiến độ ở Mục 9 cuối mỗi ngày.
5. **Hoàn tất (sáng 25/12):** Build PDF cuối, chạy kiểm tra trước khi nộp, chuyển PR khỏi Draft → **Sơn và Hoà duyệt PR cuối** (không tự duyệt) → merge vào `main` → gắn tag `report-final`.

---

## 2. Ma trận phân công

| Phần | File phụ trách | Người viết | Người rà soát |
|---|---|---|---|
| Phần đầu: bìa (`metadata.yaml`), thông tin nộp, cam kết, thuật ngữ | `00a_thong_tin_cam_ket.md`, `00c_thuat_ngu.md` | **Khánh** | Sơn |
| Lời nói đầu, Kết luận, Tài liệu tham khảo | `00b_loi_noi_dau.md`, `12_ket_luan.md`, `references.md` | **Khánh** | Sơn |
| **Ch1** Tổng quan dự án | `01_tong_quan.md` | **Sơn** | Khánh |
| **Ch2** 2.1–2.2, 2.4–2.7 *(Chủ chương)* | `02a_khai_pha_khanh.md`, `02c_chuan_hoa_khanh.md` | **Khánh** | Sơn |
| **Ch2** 2.3 Activity diagram + IPO | `02b_quy_trinh_son.md` | **Sơn** | Khánh |
| **Ch3** 3.1–3.3, 3.5, 3.7 *(Chủ chương)* | `03a_*`, `03c_*`, `03e_*` | **Khánh** | Hoà |
| **Ch3** 3.4 Repository, 3.6 Quy ước AI | `03b_repo_hoa.md`, `03d_quy_uoc_ai_hoa.md` | **Hoà** | Khánh |
| **Ch4** 4.1–4.2 Tác nhân, danh sách & biểu đồ UC | `04a_tac_nhan_uc_khanh.md` | **Khánh** | Huy |
| **Ch4** 4.3a Đặc tả UC phân hệ Sơn (Căn hộ, Hộ, Cư dân, Thu tiền, Báo cáo) | `04b_dac_ta_uc_huy.md` | **Huy** | Sơn |
| **Ch4** 4.3b Đặc tả UC phân hệ Hoà (Tài khoản, Đăng nhập, Xuất BC cư dân, Phí, Hóa đơn, Quỹ); 4.4 QT; 4.5 NFR; 4.6 AI *(Chủ chương)* | `04c_dac_ta_uc_qt_nfr_hoa.md` | **Hoà** | Huy |
| **Ch5** 5.1, 5.2a (Sequence phân hệ Sơn), 5.3–5.5 | `05a_phan_tich_seq_son.md`, `05c_class_erd_son.md` | **Sơn** | Hoà |
| **Ch5** 5.2b (Sequence phân hệ Hoà) | `05b_seq_hoa.md` | **Hoà** | Sơn |
| **Ch6** 6.1–6.3, 6.5 (Route Controller), 6.7–6.8 *(Chủ chương)* | `06a_*`, `06c_*`, `06e_*` | **Hoà** | Sơn |
| **Ch6** 6.4 Thiết kế CSDL | `06b_csdl_son.md` | **Sơn** | Hoà |
| **Ch6** 6.6 Thiết kế giao diện | `06d_giao_dien_ducanh.md` | **Đức Anh** | Huy |
| **Ch7** 7.1, 7.2 (FE & quy ước), 7.3–7.5 *(Chủ chương)* | `07a_cong_cu_ducanh.md`, `07d_chuc_nang_kl_ducanh.md` | **Đức Anh** | Hoà |
| **Ch7** 7.2 Ánh xạ thiết kế → mã (Backend Sơn / Hoà) | `07b_anh_xa_son.md`, `07c_anh_xa_hoa.md` | **Sơn**, **Hoà** | Hoà / Sơn |
| **Ch8** Kiểm thử | `08_kiem_thu.md` | **Huy** | Khánh |
| **Ch9** 9.1–9.3, 9.6 *(Chủ chương)* | `09a_cai_dat_hoa.md`, `09c_dong_gop_ai_hoa.md` | **Hoà** | Huy (cài thử) |
| **Ch9** 9.4 HDSD (`= sản phẩm #P40`), 9.5 Demo | `09b_hdsd_demo_ducanh.md` | **Đức Anh** | Khánh |
| **Ch10** Sử dụng AI trong dự án | `10_su_dung_ai.md` | **Huy** | Khánh |
| **Ch11** 11.1, 11.4–11.6 | `11a_ke_hoach_khanh.md`, `11d_tong_hop_bai_hoc_khanh.md` | **Khánh** | Sơn |
| **Ch11** 11.2 Mức hoàn thành + ma trận truy vết đầy đủ | `11b_hoan_thanh_truy_vet_son.md` | **Sơn** | Khánh |
| **Ch11** 11.3 Phiếu đóng góp cá nhân | `11c_phieu_01_son.md` … `11c_phieu_05_huy.md` | **Từng người** | Khánh |
| **PL A** Nhật ký AI | `pl_a_00_tong_hop_huy.md` + `pl_a_01..05` | **Từng người → Huy ghép** | Khánh |
| **PL B** Đặc tả bổ sung | `pl_b_01_hoa.md`, `pl_b_02_huy.md` | **Hoà**, **Huy** | Khánh |
| **PL C** Bộ test case đầy đủ | `pl_c_test_case_huy.md` | **Huy** | Sơn |
| **PL D** Commit & PR; **PL F** + file checklist `.xlsx` | `pl_d_commit_pr_hoa.md`, `pl_f_checklist_hoa.md` | **Hoà** | Khánh |
| **PL E** Biên bản họp | `pl_e_bien_ban_hop_khanh.md` | **Khánh** | Sơn |
| Biên tập PDF cuối (căn bảng, hình, ngắt trang) | `build.ps1`, `latex/` | **Đức Anh** | Khánh |
| Rà soát toàn bộ bản cuối (PM-03) | Toàn bộ PDF | **Sơn** | – |
| *Phụ (sau nộp báo cáo):* Slide, Video demo | – | **Đức Anh** | Sơn |

### Khối lượng dự kiến (ước lượng)
| Người | Việc chính | Giờ |
|---|---|---|
| Khánh | Sổ mã + theo dõi (3), Ch2 trừ 2.3 (7), Ch3 (4), Ch4.1–4.2 (3), phần đầu + PL E + 11.1 (3), 11.4–11.6 (2), Lời nói đầu + Kết luận (2) | **24** |
| Sơn | Ch1 (3), Ch2.3 (4), Ch5 (6), Ch6.4 (2), Ch11.2 (3), rà soát bản cuối (3) | **21** |
| Hoà | Ch3.4 + 3.6 (2), UC + QT + NFR (6), Ch6 phần mình (7), Ch9.1–9.3 (2), số liệu + checklist xlsx + PL D (5) | **22** |
| Huy | Ch4.3 phân hệ Sơn + PL B (4), Ch8 (9), PL C (3), Ch10 + PL A (4), cài thử (1) | **21** |
| Đức Anh | Ch6.6 (4), Ch7 (6), Ch9.4–9.5 (`#P40`) (4), biên tập PDF (3), *slide + video phụ (6)* | **17 + 6** |
| Mỗi người | Phiếu cá nhân `11c_phieu_*` + nhật ký AI `pl_a_*` + dòng bảng "Đóng góp & AI" | +2 |

---

## 3. Hợp đồng bàn giao (C1–C8)

| Mã | Nội dung | Giao → Nhận | Hạn | Tiêu chí "Đã giao" |
|---|---|---|---|---|
| **C1** | Sổ mã định danh `00_so_ma_dinh_danh.md` | Khánh → tất cả | 23/12 10:00 | Có đủ MT, EP, FE, PBI, UC; mã sẵn có nạp từ repo |
| **C3** | Danh sách UC + biểu đồ UC tổng quan (`04a_*`) | Khánh → Hoà, Huy, Sơn, Đức Anh | 23/12 10:00 | Mỗi UC truy về ≥ 1 US |
| **C4** | Quy tắc nghiệp vụ (QT) + NFR có ngưỡng đo | Hoà → Huy | 23/12 17:00 | Mỗi mục có cách kiểm |
| **C5** | ERD khái niệm + lược đồ vật lý | Sơn → Hoà | 23/12 17:00 | Khớp `database/schema.sql` & migration 002 |
| **C6** | `FINAL_TEST_REPORT.md`, `FINAL_UAT_REPORT.md` | Huy, Khánh → Ch8, Ch11 | 23/12 tối | Đã merge, có lệnh và số liệu thật |
| **C2** | Số liệu phiên bản nộp tại tag `v1.0.0` | Hoà → cả nhóm | 24/12 10:00 | Sinh bằng script, chạy lại cho cùng kết quả |
| **C8** | Nhật ký AI cá nhân (`pl_a_01..05`) | Từng người → Huy | 24/12 12:00 | Theo mẫu Bảng A.1, từ dấu vết thật |

---

## 4. Lịch thực hiện

| Thời điểm | Việc | Ai |
|---|---|---|
| **22/12 tối** | Dựng nhánh, khung file tách theo người, template LaTeX, `build.ps1`; build thử PDF | Đã hoàn thành |
| **23/12 sáng** | Phát hành C1, C3 trước 10:00; cả nhóm đọc README và file của mình | Khánh |
| **23/12 cả ngày** | **Đợt 1:** Ch1–6, Ch8.1–8.3, Ch9.1–9.3 (không phụ thuộc tag) | Tất cả |
| **23/12 tối** | Nghiệm thu nội bộ (`#P41a`), gắn tag **`v1.0.0`**; merge C6 | Sơn, Huy, Khánh |
| **24/12 đến 18:00** | **Đợt 2:** C2 số liệu; Ch7, Ch8.4–8.8, Ch9.4–9.5 (`#P40`), Ch10, Ch11, 6 phụ lục, checklist `.xlsx` | Tất cả |
| **24/12 18:00–23:00** | **Rà soát chéo** qua comment Draft PR; build PDF bản nháp | Người rà soát; Đức Anh build |
| **25/12 đến 11:00** | Sửa theo rà soát; viết Lời nói đầu, Kết luận; điền bìa `latex/metadata.yaml` | Tác giả; Khánh |
| **25/12 trưa** | Build PDF cuối, chạy kiểm tra trước nộp, ký cam kết; Sơn + Hoà duyệt PR cuối → merge | Đức Anh, Khánh, Sơn, Hoà |
| **25/12** | **Nộp báo cáo + checklist** | Khánh |

---

## 5. Quy ước viết Markdown để xuất PDF LaTeX đẹp

| Mục đích | Cách viết chuẩn |
|---|---|
| Tiêu đề chương/mục | **Không gõ tay số**: `# Tổng quan dự án`, `## Bối cảnh và bài toán` — LaTeX tự đánh số |
| Chú thích bảng | Đặt dòng `: Tên bảng {#tbl:ch2-wishlist}` ngay **trên** bảng |
| Chèn hình | `![Biểu đồ use case tổng quan](../figures/ch04/uc_tong_quan.png){#fig:ch4-uc-tong-quan width=85%}` *(chú ý đường dẫn `../figures/...` để hiện trên GitHub web; `build.ps1` tự chuẩn hóa sang LaTeX)* |
| Tham chiếu chéo | `Bảng \ref{tbl:ch2-wishlist}`, `Hình \ref{fig:ch4-uc-tong-quan}` — **tuyệt đối không gõ tay số bảng/hình** (vì nhân bản bảng sẽ tự dịch số) |
| Mã nguồn | Khối ```` ```java ```` ngắn ≤ 15 dòng; không chép mã dài |
| Công thức | `$...$` như LaTeX |
| Mã định danh | Giữ kiểu repo có gạch nối: `RAW-001…032`, `US-001…011`, `US-SEC-01/02`, `NFR-01…05`, `RSK-01…13`; mã mới cùng kiểu: `MT-01`, `EP-01`, `FE-01`, `PBI-001`, `UC-001`, `QT-01`, `KB-01`, `TC-001-01`, `BUG-001`, `AI-001` |

### Thang mức độ sử dụng AI (0–3 — khi phân vân chọn mức cao hơn)
- **0 – Không sử dụng:** Thành viên tự thực hiện toàn bộ.
- **1 – AI hỗ trợ:** AI giải thích, gợi ý hoặc soát lỗi; thành viên tự tạo ra sản phẩm.
- **2 – Cùng thực hiện:** AI tạo bản nháp hoặc một phần; thành viên chỉnh sửa, bổ sung đáng kể.
- **3 – AI thực hiện chính:** Sản phẩm giữ phần lớn kết quả của AI; thành viên đặt yêu cầu, rà soát và kiểm chứng.

---

## 6. Cách build PDF

**Yêu cầu:** Pandoc ≥ 3.0 + MiKTeX (`xelatex`). Các thành viên chỉ viết Markdown **không cần cài đặt gì**.

Mở PowerShell tại gốc repo và chạy:
```powershell
cd docs\04_final_report
.\build.ps1          # Xuất báo cáo chính -> build/bao_cao.pdf
.\build_guide.ps1    # Xuất tài liệu HDSD & Cài đặt độc lập -> build/huong_dan_cai_dat_va_su_dung.pdf
```
- Báo cáo chính nằm tại `docs\04_final_report\build\bao_cao.pdf`.
- Tài liệu Hướng dẫn Cài đặt & Sử dụng độc lập (tách từ Chương 9) có mã nguồn tại `docs/03_operations_and_guides/USER_GUIDE_V1.md` và bản PDF tại `docs\04_final_report\build\huong_dan_cai_dat_va_su_dung.pdf`.
- Các tệp trung gian LaTeX trong `build/` (`*.aux`, `*.log`, `*.tex`, `*.synctex.gz`, `build/tex/`, `.sync_base/`) vẫn được `.gitignore` bỏ qua; riêng 2 tệp PDF (`build/bao_cao.pdf` và `build/huong_dan_cai_dat_va_su_dung.pdf`) được mở khóa để **1 người phụ trách build** push đồng bộ theo từng mốc cho cả nhóm xem trực tiếp trên GitHub (tránh nhiều người cùng commit PDF gây xung đột nhị phân).

> **Cập nhật thông tin bìa (MSSV, Email, Lớp, Mã lớp):** Mở file `docs/04_final_report/latex/metadata.yaml` và điền vào các trường đang để trống `""`, sau đó chạy lại `.\build.ps1` (và `.\build_guide.ps1`).

---

## 7. Kiểm tra trước khi nộp

### 8 mục bắt buộc của template
- [ ] Đã xóa mọi dòng chữ mẫu trong ngoặc vuông `[...]` và thay ảnh `placeholder.png` bằng hình thật.
- [ ] Mục lục, Danh mục hình, Danh mục bảng đầy đủ, không có dấu `??` lỗi tham chiếu.
- [ ] Mọi link (repo, demo, checklist, bảng công việc) mở được bằng tài khoản ngoài nhóm.
- [ ] Mọi số liệu lấy từ cùng một phiên bản nộp (`tag v1.0.0`), không đếm tay.
- [ ] Mọi mã định danh trong ma trận truy vết đều có trong `00_so_ma_dinh_danh.md` và phần tương ứng.
- [ ] Bảng "Đóng góp & AI" cuối chương, Phụ lục A và Phiếu đóng góp cá nhân (11.3) khớp nhau.
- [ ] Không chứa mật khẩu, khóa truy cập, connection string hay dữ liệu cá nhân người thật (chạy quét bí mật: `git grep -nE "password=|secret=|token=|PRIVATE KEY|jdbc:postgresql://[^l]|[0-9]{12}" -- docs/04_final_report`).
- [ ] Ít nhất một thành viên không viết chương đó đã đọc lại toàn bộ chương.

### Rà soát kỹ thuật chéo
- [ ] Tên lớp, bảng CSDL, route tìm được bằng `git grep` tại tag `v1.0.0`.
- [ ] Kết quả mong đợi của test lấy từ đặc tả (không chép từ hành vi hiện tại của code).
- [ ] Phụ lục F khớp 100% với file `20261_IT3180_Nhom_13_Checklist.xlsx`.

---

## 8. Bảng tiến độ (Khánh cập nhật tập trung — cập nhật `25/12/2026 12:45`)

*Trạng thái:* ⬜ Chưa bắt đầu | 🟨 Đang viết | 🟦 Chờ rà soát | ✅ Đã rà soát

| Phần | Người viết | Rà soát | Trạng thái | Ghi chú |
|---|---|---|---|---|
| Phần đầu (`00a`, `00c`, `metadata.yaml`) | Khánh | Sơn | 🟨 Đang viết | `00c` xong; `metadata.yaml` đã đủ 5/5 MSSV & vai trò; còn `00a` và email/lớp |
| Lời nói đầu (`00b`), Kết luận (`12`), TLTK | Khánh | Sơn | 🟦 Chờ rà soát | Đã hoàn tất cả `00b`, `12` và `references.md` |
| Ch1 Tổng quan (`01`) | Sơn | Khánh | 🟦 Chờ rà soát | |
| Ch2.1–2.2, 2.4–2.7 (`02a`, `02c`) | Khánh | Sơn | 🟦 Chờ rà soát | Đã xong đủ 32 `RAW`, 13 `US`/`PBI`, `EP-00..06`, truy vết 2 chiều |
| Ch2.3 Quy trình & IPO (`02b`) | Sơn | Khánh | 🟦 Chờ rà soát | Đã có 2 sơ đồ Activity |
| Ch3.1–3.3, 3.5, 3.7 (`03a`, `03c`, `03e`) | Khánh | Hoà | 🟦 Chờ rà soát | Đã xong tổ chức nhóm, DoD, 4 Sprint, 6 rủi ro (gồm `RSK-14` AI), Đóng góp Ch3 |
| Ch3.4 Repo & 3.6 Quy ước AI (`03b`, `03d`) | Hoà | Khánh | 🟦 Chờ rà soát | |
| Ch4.1–4.2 Tác nhân & UC (`04a`) | Khánh | Huy | 🟦 Chờ rà soát | C1 + C3 đã merge PR `#201` (2 sơ đồ UML 2.5 sạch) |
| Ch4.3a Đặc tả UC phân hệ Sơn (`04b`) | Huy | Sơn | 🟦 Chờ rà soát | |
| Ch4.3b, 4.4–4.6 (`04c`) | Hoà | Huy | 🟦 Chờ rà soát | C4 đã viết |
| Ch5.1, 5.2a, 5.3–5.5 (`05a`, `05c`) | Sơn | Hoà | 🟦 Chờ rà soát | Đã xong `05a`, `05c` và fix `#200` (PR `#210`, `#211`, `#215`) |
| Ch5.2b Sequence phân hệ Hoà (`05b`) | Hoà | Sơn | 🟦 Chờ rà soát | |
| Ch6.1–6.3, 6.5, 6.7–6.8 (`06a`, `06c`, `06e`) | Hoà | Sơn | 🟦 Chờ rà soát | |
| Ch6.4 Thiết kế CSDL (`06b`) | Sơn | Hoà | 🟦 Chờ rà soát | C5 hoàn tất |
| Ch6.6 Thiết kế giao diện (`06d`) | Đức Anh | Huy | 🟦 Chờ rà soát | Đã đồng bộ Public Mode ở PR `#202` |
| Ch7 Xây dựng (`07a`, `07d`) | Đức Anh | Hoà | 🟦 Chờ rà soát | Đã sửa ánh xạ US/BE/BUG-S3 ở PR `#202` & `584a360` |
| Ch7.2 Ánh xạ BE (`07b`, `07c`) | Sơn, Hoà | Hoà / Sơn | ⬜ Chưa bắt đầu | Cần bổ sung gấp chiều `25/12` |
| Ch8 Kiểm thử (`08`) | Huy | Khánh | 🟦 Chờ rà soát | Đã có bản đầy đủ (`362` dòng); có nhánh nén gọn `report-compact-ch8-pla-plc` chờ merge |
| Ch9.1–9.3, 9.6 (`09a`, `09c`) | Hoà | Huy | 🟦 Chờ rà soát | |
| Ch9.4–9.5 HDSD & Demo (`09b`, `#P40`) | Đức Anh | Khánh | 🟦 Chờ rà soát | Đã rút gọn đồng bộ cùng bản HDSD độc lập (PR `#213`) |
| Ch10 Sử dụng AI (`10`) | Huy | Khánh | 🟨 Đang viết | Đã có bản nháp `144` dòng; chờ `pl_a_01_son.md` để chốt số liệu |
| Ch11.1, 11.4–11.6 (`11a`, `11d`) | Khánh | Sơn | 🟨 Đang viết | `11a` đã xong (`Chờ rà soát`); `11d` chờ `11c_phieu_01_son.md` |
| Ch11.2 Hoàn thành & Truy vết (`11b`) | Sơn | Khánh | ⬜ Chưa bắt đầu | Đã mở khóa bởi `02c`, cần bổ sung gấp chiều `25/12` |
| Ch11.3 Phiếu cá nhân (`11c_phieu_01..05`) | 5 thành viên | Khánh | 🟨 Đang viết | Đã xong `4/5` (`02` Khánh, `03` Hoà, `04` Đức Anh, `05` Huy); còn Sơn (`01`) |
| PL A Nhật ký AI (`pl_a_00..05`) | 5 người → Huy | Khánh | 🟨 Đang viết | Đã xong `4/5` (`02`, `03`, `04`, `05`); còn Sơn (`01`) để Huy chốt `pl_a_00` |
| PL B Đặc tả bổ sung (`pl_b_01..02`) | Hoà, Huy | Khánh | 🟦 Chờ rà soát | |
| PL C Bộ test case (`pl_c`) | Huy | Sơn | 🟦 Chờ rà soát | Đã có bản đầy đủ (`342` dòng) |
| PL D Commit/PR & PL F Checklist (`pl_d`, `pl_f`) | Hoà | Khánh | 🟨 Đang viết | `pl_d` xong; còn `pl_f` và file `20261_IT3180_Nhom_13_Checklist.xlsx` |
| PL E Biên bản họp (`pl_e`) | Khánh | Sơn | 🟦 Chờ rà soát | Đã xong 8 buổi họp (gồm 3 đợt rà lỗi/chỉnh sửa) + 2 biên bản tiêu biểu |
