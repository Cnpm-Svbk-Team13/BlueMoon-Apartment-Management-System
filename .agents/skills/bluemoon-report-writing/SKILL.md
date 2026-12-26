---
name: bluemoon-report-writing
description: Enforce Vietnamese academic writing standards, typography, Pandoc-to-LaTeX formatting, traceability, and automated linting when drafting, editing, or reviewing any file under docs/04_final_report/.
---

# BlueMoon Final Report Writing Standard

Find the repository root from Git. Read `docs/04_final_report/README.md` and `docs/04_final_report/00_so_ma_dinh_danh.md` before drafting or editing any report file.

## Scope & Git Discipline

- Edit **only** the `.md` files assigned to the requesting team member in `docs/04_final_report/README.md` (prevents Git merge conflicts on `docs/final-report`).
- Never scan or read `docs/archive/` unless explicitly requested.
- Update the `Trạng thái:` line inside the top HTML comment of an edited file when transitioning between `Đang viết` and `Chờ rà soát`.

## 1. Dấu ngoặc đơn `(...)`

- **Không** dùng ngoặc đơn để dịch vụn tiếng Anh lặp lại (VD: không viết `Quản lý căn hộ (Apartment Management)`, `Biểu đồ trình tự (Sequence Diagram)` lặp đi lặp lại).
- **Không** lồng ngoặc trong ngoặc `( ... ( ... ) ... )`.
- **Không** đặt mệnh đề giải thích dài (quá ~12 từ) trong ngoặc; hãy tách thành câu riêng hoặc dùng dấu phẩy.
- **Chỉ dùng ngoặc đơn** trong 4 trường hợp:
  1. Giới thiệu từ viết tắt ở **lần xuất hiện đầu tiên** (VD: `Ban Quản trị (BQT)`).
  2. Trích dẫn mã định danh ngắn (VD: `US-007`, `QT-03`, `RSK-11`).
  3. Đơn vị đo hoặc số liệu ngắn (VD: `VNĐ/m²/tháng`).
  4. Chú thích ngắn 1–3 từ thật sự cần thiết cho nghĩa của câu.

## 2. Kiểu chữ: Backtick, Tô đậm, In nghiêng

- **Backtick `` `...` `` (chuyển sang font monospace `Consolas` khi xuất PDF):**
  - **Cấm** dùng cho từ tiếng Việt, vai trò người dùng, trạng thái cư trú hay tên chức năng nghiệp vụ (sai: `` `Ban Quản trị` ``, `` `Thường trú` ``, `` `Phí dịch vụ` ``; đúng: Ban Quản trị, Thường trú, Phí dịch vụ).
  - **Chỉ dùng** cho định danh kỹ thuật thật sự: tên bảng/cột SQL, tên lớp/phương thức Java, endpoint/route, lệnh CLI, tên nhánh/tag Git.
- **Tô đậm (`**...**`):**
  - Không tô đậm cả câu dài hoặc rải nhiều cụm tô đậm trong cùng một đoạn văn xuôi.
  - Chỉ dùng cho nhãn mục ngắn đầu gạch đầu dòng (khi cần) hoặc tối đa 1 cụm từ khóa trọng tâm mỗi đoạn.
- **In nghiêng (`*...*`):**
  - Không in nghiêng cả đoạn ghi chú dài hay thuật ngữ CNTT phổ biến (`Spring Boot`, `PostgreSQL`, `Use Case`, `Sprint`).
  - Chỉ dùng cho tên văn bản/tài liệu tham khảo hoặc nhấn mạnh ngữ nghĩa hiếm gặp.

## 3. Hạn chế đường dẫn file trong văn xuôi

- Trong các chương tổng quan, khai phá, phân tích, thiết kế khái niệm, tổng kết (`Ch1`–`Ch5`, `Ch6.4`–`Ch6.6`, `Ch10`–`Ch12`): **không** trích dẫn đường dẫn nội bộ của repository (VD: `docs/01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md`, `src/main/java/...`) trong câu văn xuôi. Hãy gọi bằng tên tự nhiên (*tài liệu Đặc tả User Story*, *lược đồ cơ sở dữ liệu*, *dịch vụ xử lý thanh toán*).
- **Chỉ được ghi đường dẫn hoặc tên gói mã nguồn** tại: Chương 7.2 (*Ánh xạ thiết kế → mã nguồn*), Chương 9 (*Hướng dẫn cài đặt*), hoặc cột *Minh chứng* trong các bảng Đóng góp/Phụ lục.

## 4. Văn phong học thuật tiếng Việt (chống "văn AI")

- Dùng ngôi thứ ba khách quan (*Hệ thống...*, *Nhóm thực hiện...*, *Phân hệ này...*). Không dùng *tôi/mình/chúng tôi* trong các chương kỹ thuật (chỉ dùng ở Lời nói đầu `00b` và Phiếu cá nhân `11c_phieu_*`).
- Tránh các cụm từ sáo rỗng kiểu marketing (*đóng vai trò then chốt*, *giải pháp toàn diện vượt trội*, *trong bối cảnh chuyển đổi số mạnh mẽ*, lặp lại *không chỉ... mà còn...*).
- Không lạm dụng dấu gạch ngang dài (`—`) để ngắt giữa câu; dùng dấu phẩy, chấm phẩy hoặc tách câu ngắn.
- **Tuyệt đối không dùng emoji** (`✅`, `🚀`, `📌`, `⚠️`, `⬜`) trong nội dung chương và phụ lục.
- Ưu tiên viết thành đoạn văn hoàn chỉnh có câu chủ đề; tránh biến cả mục thành danh sách gạch đầu dòng liên tiếp kiểu slide (chỉ dùng danh sách khi liệt kê từ 3 mục đồng đẳng hoặc các bước tuần tự).

## 5. Thuật ngữ, Viết tắt & Định dạng số liệu

- Từ viết tắt chỉ giải thích **1 lần duy nhất** khi xuất hiện đầu tiên và phải đồng bộ với `chapters/00c_thuat_ngu.md`.
- **Số tiền và số đếm (đồng bộ với UI dự án):** Dùng **dấu phẩy** phân cách hàng nghìn, VD: `2,500 – 16,500 VNĐ/m²/tháng`, `7,000 VNĐ/m²/tháng`, `70,000 VNĐ/tháng`, `1,200,000 VNĐ/tháng`; ngày tháng theo dạng `dd/MM/yyyy`.

## 6. Chuẩn Markdown cho Pandoc → LaTeX (`build.ps1`)

- **Không gõ tay số chương/mục:** Viết `# Tổng quan dự án`, `## Bối cảnh và bài toán` (không viết `# 1. Tổng quan`).
- **Không gõ tay số bảng/hình:** Không viết `Bảng 1.2`, `Hình 5.1` trong văn xuôi.
  - Chú thích bảng đặt ngay **trên** bảng: `: Tên bảng {#tbl:chX-ten-bang}`.
  - Chèn hình: `![Tên hình](../figures/chXX/ten_hinh.png){#fig:chX-ten-hinh width=80%}`.
  - Tham chiếu chéo: `Bảng \ref{tbl:chX-ten-bang}`, `Hình \ref{fig:chX-ten-hinh}`.
- Giữ ô bảng `longtable` ngắn gọn; không nhồi URL dài hoặc chuỗi không có khoảng trắng vào ô bảng gây tràn lề PDF.
- Khối mã nguồn minh họa ngắn **≤ 15 dòng**; không chép nguyên file mã nguồn.
- Xóa sạch mọi placeholder dạng `[...]` và thay hết `placeholder.png` bằng hình thật trước khi đánh dấu hoàn thành.

## 7. Trung thực dữ liệu, Truy vết & Bất biến BlueMoon

- Mọi mã định danh (`RAW-001..032`, `US-001..011`, `US-SEC-01/02`, `NFR-01..05`, `RSK-01..13`, `MT-xx`, `EP-xx`, `FE-xx`, `PBI-xxx`, `UC-xxx`, `QT-xx`, `KB-xx`, `TC-xxx`, `BUG-xxx`, `AI-xxx`) phải khớp `docs/04_final_report/00_so_ma_dinh_danh.md`.
- **Không bịa số liệu:** Số liệu phụ thuộc tag `v1.0.0` (C2/C6) nếu chưa có thì ghi chú rõ chờ cập nhật ở Đợt 2.
- Tuân thủ tuyệt đối 4 bất biến nghiệp vụ: tách biệt quỹ tự nguyện (Nghị định 93/2021/NĐ-CP), đơn giá phí bắt buộc (Thông tư 02/2016/TT-BXD), trạng thái cư trú (Luật Cư trú 2020), bảo vệ dữ liệu cá nhân (Nghị định 13/2023/NĐ-CP — không lộ CCCD 12 số thật, mật khẩu, chuỗi kết nối ngoài `localhost`).

## 8. Ví dụ chuẩn hóa nhanh

| Lỗi thường gặp (Sai) | Cách viết đạt chuẩn (Đúng) |
|---|---|
| ``Hệ thống quản lý `Phí dịch vụ` (Service Fee - theo Thông tư 02/2016 quy định mức thu bắt buộc) được mô tả trong `docs/01_requirements_and_planning/05_chi_tiet_us_va_acceptance_criteria.md`.`` | Hệ thống quản lý phí dịch vụ bắt buộc theo Thông tư 02/2016/TT-BXD. Yêu cầu chi tiết được đặc tả tại tài liệu User Story (`US-005`, `US-006`). |
| `Xem chi tiết tại Bảng 5.2 và Hình 5.1 — nơi thể hiện **toàn bộ** *luồng xử lý* của **phân hệ thu phí**.` | Chi tiết luồng xử lý của phân hệ thu phí được trình bày tại Bảng \ref{tbl:ch5-lop-phan-tich-theo-use-case} và Hình \ref{fig:ch5-seq-thu-phi}. |
| `Đơn giá phí quản lý tối thiểu là 7.000 VNĐ/m²/tháng.` | Đơn giá phí quản lý tối thiểu là 7,000 VNĐ/m²/tháng. |

## 9. Kiểm chứng bắt buộc trước khi bàn giao

Sau khi hoàn tất viết hoặc chỉnh sửa bất kỳ file nào trong `docs/04_final_report/`, chạy script kiểm tra tự động từ gốc repo:

```powershell
powershell -ExecutionPolicy Bypass -File .agents/skills/bluemoon-report-writing/scripts/lint_report.ps1 -Path <duong_dan_file_hoac_thu_muc>
```

- Khắc phục **100% lỗi `ERROR`** (placeholder, emoji, đánh số tay, rò rỉ bí mật/CCCD).
- Rà soát từng cảnh báo **`WARN`** (mật độ ngoặc đơn, ngoặc lồng, backtick tiếng Việt, đường dẫn trong văn xuôi, em-dash, tô đậm quá mức) và chỉnh sửa nếu không có lý do chính đáng.

## 10. Quy tắc khi chỉnh sửa trực tiếp file LaTeX trong `build/tex/`

Dự án hỗ trợ bộ file LaTeX modular tại `docs/04_final_report/build/tex/` (đồng bộ 3-Way Merge qua `sync_tex.ps1` và hỗ trợ SyncTeX):

- **Phân tách `.md` và `build/tex/`:** `build/` nằm trong `.gitignore`. Sửa nội dung cần commit/chia sẻ cho cả nhóm → sửa ở file `.md` gốc; chỉ chỉnh layout/dàn trang PDF trên local → sửa trong `build/tex/`.
- **Không chạm vùng hệ thống Sync & SyncTeX:** Tuyệt đối **không** xóa hoặc sửa `build/.sync_base/`, `build/.sync_manifest.json`, dòng đầu `% !TEX root = ...` của từng file `.tex`, hay sửa tay `build/bao_cao.tex` (muốn đổi preamble/bìa thì sửa `latex/template.tex`, `latex/cover.tex`, `latex/metadata.yaml`).
- **Biên dịch an toàn:** Không xóa `build/` và không chạy `sync_tex.ps1 -Force` hay `build.ps1 -ForceSync` khi đang sửa `.tex`. Kiểm chứng bằng `.\build.ps1 -OnlyTex` (hoặc `.\build.ps1 -OnlyTex -Quick`).
- **Giữ chuẩn ảnh, nhãn & kiểu chữ LaTeX:** Giữ nguyên đường dẫn ảnh `figures/...`, không xóa `\label{tbl:...}` / `\label{fig:...}`, không dùng `\texttt{...}` cho từ/cụm tiếng Việt, giữ tiền tệ dấu phẩy (`7,000 VNĐ`).
- **Xử lý xung đột 3-Way Merge:** Khi gặp khối `<<<<<<< Ban_Tex_Son_Sua ... >>>>>>> Ban_MD_Moi_Pull`, ưu tiên giữ layout đã căn chỉnh kết hợp lấy đủ nội dung mới từ `.md`, sau đó xóa `.tex.bak`.
