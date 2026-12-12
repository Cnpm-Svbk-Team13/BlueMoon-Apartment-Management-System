# Thiết kế kiểm thử Sprint 1 — CFG và Decision Table

Truy vết: US-SEC-02 / NFR-02; US-001 / RAW-001, RAW-002.

## 1. CFG đăng nhập — chốt theo mã nguồn `AuthService.authenticate()`

Truy vết: `US-SEC-02` / `NFR-02` · `QA-02` (Issue #16) · đối chiếu trực tiếp từ [AuthService.java](../../../src/main/java/com/bluemoon/bfms/service/AuthService.java#L70-L127).

### 1.1. Đồ thị CFG chuẩn hóa (mức câu lệnh `if` / `else if`)

Đồ thị dưới đây chuẩn hóa một điểm vào (`N1`) và một điểm ra (`EXIT`) theo đúng thứ tự nhánh trong `AuthService.authenticate(username, rawPassword, ipAddress)`:

```mermaid
flowchart TD
    N1["N1: validateIpAddress + normalizeUsername"] --> D1{"D1: normalizedUsername == null?"}
    D1 -->|Đúng| R1["R1: auditFailure(null) → USER_NOT_FOUND"]
    D1 -->|Sai| D2{"D2: !users.existsByUsername?"}
    D2 -->|Đúng| R2["R2: auditFailure(null) → USER_NOT_FOUND"]
    D2 -->|Sai| N2["N2: writeLock.acquire + findByUsernameForUpdate"]
    N2 --> D3{"D3: user == null?"}
    D3 -->|Đúng| R3["R3: auditFailure(null) → USER_NOT_FOUND"]
    D3 -->|Sai| D4{"D4: !user.isActive?"}
    D4 -->|Đúng| R4["R4: auditFailure(user) → DISABLED"]
    D4 -->|Sai| D5{"D5: lockedUntil != null && !now.isBefore(lockedUntil)?"}
    D5 -->|Đúng| A5["A5: user.resetLoginFailureState()"]
    D5 -->|Sai| D6{"D6: lockedUntil != null?"}
    D6 -->|Đúng| R5["R5: auditFailure(user) → ACCOUNT_LOCKED"]
    D6 -->|Sai| D7{"D7: rawPassword == null || !matches?"}
    A5 --> D7
    D7 -->|Đúng| D8{"D8: failedAttempts + 1 >= 5?"}
    D7 -->|Sai| R8["R8: resetLoginFailureState + LOGIN_SUCCESS → SUCCESS"]
    D8 -->|Đúng| R6["R6: lock 15m + auditFailure → LOCKED_NOW"]
    D8 -->|Sai| R7["R7: updateFailedAttempts + auditFailure → BAD_CREDENTIALS"]
    R1 --> EXIT(["EXIT"])
    R2 --> EXIT
    R3 --> EXIT
    R4 --> EXIT
    R5 --> EXIT
    R6 --> EXIT
    R7 --> EXIT
    R8 --> EXIT
```

> **Quy tắc biên & hiển thị:** Đúng thời điểm hết hạn (`now == lockedUntil`, tức `!now.isBefore(lockedUntil)`) đi qua nhánh mở khóa `A5` rồi mới kiểm tra mật khẩu ở `D7`. Tài khoản vô hiệu hóa (`D4`) luôn bị chặn trước khi kiểm tra khóa (`D5`) và không băm BCrypt. Các trạng thái trả về (`USER_NOT_FOUND`, `DISABLED`, `ACCOUNT_LOCKED`, `LOCKED_NOW`, `BAD_CREDENTIALS`) là nội bộ; UI chỉ hiển thị thông báo thất bại chung.

### 1.2. Tính độ phức tạp Cyclomatic $V(G)$ và quy ước short-circuit

1. **Mức câu lệnh quyết định (không tách `&&` / `||` — khớp đồ thị 1.1):**
   - Số nút: $N = 20$ (`N1`, `D1`–`D8`, `N2`, `A5`, `R1`–`R8`, `EXIT`).
   - Số cạnh: $E = 27$ (1 cạnh `N1→D1`, 16 cạnh rẽ nhánh từ 8 nút `D1`–`D8`, 2 cạnh nối tuần tự `N2→D3` và `A5→D7`, 8 cạnh thoát `R1..R8→EXIT`).
   - Độ phức tạp Cyclomatic:
     $$V(G) = E - N + 2 = 27 - 20 + 2 = 9$$
     *(Khớp với công thức $V(G) = P + 1 = 8 + 1 = 9$ cho 8 nút điều kiện `D1`–`D8`.)*

2. **Mức tách điều kiện short-circuit (`&&` / `||` — khớp bytecode & JaCoCo):**
   - Khi tách điều kiện ghép `D5` thành `D5a: lockedUntil != null` và `D5b: !now.isBefore(lockedUntil)`, và tách `D7` thành `D7a: rawPassword == null` và `D7b: !passwordEncoder.matches(...)`:
     - Số nút tăng thêm 2: $N = 22$.
     - Số cạnh tăng thêm 4: $E = 31$.
     - Độ phức tạp Cyclomatic: $V(G) = 31 - 22 + 2 = 11$ (tương ứng 10 điều kiện nguyên tử = 20 nhánh bytecode trong báo cáo JaCoCo của `authenticate()`).
   - **Tính khả thi của nhánh:** Tổ hợp `(D5a = F, D6 = T)` là bất khả thi về mặt ngữ nghĩa vì khi `lockedUntil == null` thì `D6` không thể đúng. Do đó có **10 đường thực thi độc lập khả thi**: 9 đường của mức câu lệnh (`BP1`–`BP9`) cộng thêm 1 đường ngắn mạch `D7a = T` (`EDGE_09`: mật khẩu `null`, không gọi `passwordEncoder.matches`).

3. **Các hàm trợ giúp gọi bên trong `authenticate()`:**
   - `validateIpAddress(ipAddress)`: $V(G) = 3$ (4 nhánh bytecode: `ipAddress != null`, `ipAddress.length() > 50` — ngoại lệ `IllegalArgumentException` thoát trước khi chạm DB/lock, kiểm thử riêng bởi `EDGE_10a` / `EDGE_10b`).
   - `normalizeUsername(username)`: $V(G) = 3$ (4 nhánh bytecode: `username == null`, `username.isBlank()`).
   - `auditFailure(user, ipAddress)`: $V(G) = 2$ (2 nhánh bytecode: `user == null ? null : user.getId()`).

### 1.3. Tập Basis Paths độc lập và bảng ánh xạ kiểm thử (`AuthServiceBasisPathTest`)

Bộ test trong [AuthServiceBasisPathTest.java](../../../src/test/java/com/bluemoon/bfms/service/AuthServiceBasisPathTest.java) giữ tách biệt có chủ đích với [AuthServiceTest.java](../../../src/test/java/com/bluemoon/bfms/service/AuthServiceTest.java) (test gốc của Hoà) để không ghi đè test sẵn có và bảo đảm truy vết 1-1 cho toàn bộ CFG Issue #16. Mọi test dùng `Clock.fixed(2026-11-14T04:30:00Z, UTC)`, **không dùng `sleep`**.

| Path | Đường đi trong CFG | Test ID | Phương thức kiểm thử (`AuthServiceBasisPathTest`) | Trạng thái |
|---|---|---|---|---|
| **BP1** *(chuẩn)* | `N1 → D1(F) → D2(F) → N2 → D3(F) → D4(F) → D5(F) → D6(F) → D7(F) → R8 → EXIT` | `TC_LOGIN_BP_05` | `bp1_success_resetsCounterAndReturnsSafeIdentity` | Khả thi (`SUCCESS`) |
| **BP2** | `N1 → D1(T) → R1 → EXIT` | `TC_LOGIN_BP_01a` | `bp2_blankOrNullUsername_isRejectedWithoutLookup` (4 đầu vào: `null`, `""`, `"   "`, `"\t"`) | Khả thi (`USER_NOT_FOUND`) |
| **BP3** | `N1 → D1(F) → D2(T) → R2 → EXIT` | `TC_LOGIN_BP_01` | `bp3_unknownUser_isRejectedBeforeLock` | Khả thi (`USER_NOT_FOUND`) |
| **BP4** | `N1 → D1(F) → D2(F) → N2 → D3(T) → R3 → EXIT` | `TC_LOGIN_BP_06` | `bp4_userVanishesAfterLock_isUserNotFound` | Khả thi (`USER_NOT_FOUND`, race) |
| **BP5** | `N1 → D1(F) → D2(F) → N2 → D3(F) → D4(T) → R4 → EXIT` | `TC_LOGIN_EDGE_01` | `bp5_disabledAccount_isBlockedWithoutPasswordCheck` | Khả thi (`DISABLED`) |
| **BP6** | `N1 → D1(F) → D2(F) → N2 → D3(F) → D4(F) → D5(F) → D6(T) → R5 → EXIT` | `TC_LOGIN_BP_02` | `bp6_activeLock_blocksEvenWithCorrectPassword` | Khả thi (`ACCOUNT_LOCKED`) |
| **BP7** | `N1 → D1(F) → D2(F) → N2 → D3(F) → D4(F) → D5(T) → A5 → D7(F) → R8 → EXIT` | `TC_LOGIN_EDGE_04` | `bp7_expiredLockWithCorrectPassword_unlocksAndSucceeds` | Khả thi (`SUCCESS` sau mở khóa) |
| **BP8** | `N1 → D1(F) → D2(F) → N2 → D3(F) → D4(F) → D5(F) → D6(F) → D7(T) → D8(F) → R7 → EXIT` | `TC_LOGIN_BP_04` | `bp8_wrongPasswordUnderLimit_incrementsCounterWithoutLock` | Khả thi (`BAD_CREDENTIALS`) |
| **BP9** | `N1 → D1(F) → D2(F) → N2 → D3(F) → D4(F) → D5(F) → D6(F) → D7(T) → D8(T) → R6 → EXIT` | `TC_LOGIN_BP_03` | `bp9_fifthFailure_locksForFifteenMinutes` | Khả thi (`LOCKED_NOW`) |
| **SC-D7a** | `N1 → … → D6(F) → D7a(T) → D8(F) → R7 → EXIT` *(short-circuit `rawPassword == null`)* | `TC_LOGIN_EDGE_09` | `edge09_nullPassword_isBadCredentialsWithoutEncoder` | Khả thi (`BAD_CREDENTIALS`) |

**Các ca kiểm thử biên & điều kiện bổ sung (`AuthServiceBasisPathTest`):**

| Test ID | Phương thức kiểm thử | Kịch bản biên phủ |
|---|---|---|
| `TC_LOGIN_EDGE_02` | `edge02_oneSecondBeforeExpiry_stillLocked` | Trước hạn khóa 1 giây (`now = lockedUntil - 1s`), đúng mật khẩu: vẫn `ACCOUNT_LOCKED` |
| `TC_LOGIN_EDGE_03` | `edge03_exactlyAtExpiry_wrongPassword_restartsCounterAtOne` | Đúng hạn khóa (`now == lockedUntil`), sai mật khẩu: reset rồi đếm lại `1` |
| `TC_LOGIN_EDGE_05` | `edge05_afterExpiry_wrongPassword_restartsCounterAtOne` | Sau hạn khóa 1 giây (`now = lockedUntil + 1s`), sai mật khẩu: reset rồi đếm lại `1` |
| `TC_LOGIN_EDGE_06` | `edge06_correctPasswordAtFourFailures_succeedsAndResets` | Đã sai 4 lần rồi nhập đúng: `SUCCESS`, reset `failedAttempts = 0` |
| `TC_LOGIN_EDGE_07` | `edge07_disabledTakesPriorityOverLock` | Vừa `isActive = false` vừa đang bị khóa: ưu tiên trả `DISABLED`, không sửa `lockedUntil` |
| `TC_LOGIN_EDGE_08` | `edge08_fourthFailure_doesNotLock` | Sai lần thứ 4 (`3 → 4`): `BAD_CREDENTIALS`, chưa khóa (`lockedUntil = null`) |
| `TC_LOGIN_EDGE_10a` | `edge10a_ipAddressTooLong_isRejectedBeforeAnyAccess` | IP 51 ký tự (`validateIpAddress`): ném `IllegalArgumentException` trước mọi truy cập repository/lock |
| `TC_LOGIN_EDGE_10b` | `edge10b_ipAddressAtLimit_isAccepted` | IP đúng 50 ký tự (`validateIpAddress`): được chấp nhận đi tiếp |

---

## 2. KIỂM THỬ HỘP ĐEN: BẢNG QUYẾT ĐỊNH (DECISION TABLE) CHO QUẢN LÝ CĂN HỘ (`US-001`)

Truy vết: `US-001` / `RAW-001`, `RAW-002` · `QA-03` (Issue #17) · đối chiếu với [ApartmentService.java](../../../src/main/java/com/bluemoon/bfms/service/ApartmentService.java), [ApartmentForm.java](../../../src/main/java/com/bluemoon/bfms/dto/ApartmentForm.java) và [ApartmentServiceTest.java](../../../src/test/java/com/bluemoon/bfms/service/ApartmentServiceTest.java#L194-L340).

### 2.1. Phân tích Điều kiện & Hành động (SoICT Chapter 9)
- **Điều kiện đầu vào (Conditions):**
  - **C1:** Mã căn hộ (`roomNumber`) đã tồn tại chưa? (T / F)
  - **C2:** Số tầng có nằm trong dải thiết kế $1 \le \text{floor} \le 30$? (T / F)
  - **C3:** Diện tích thông thủy có strictly positive ($> 0\text{ m}^2$)? (T / F)
  - **C4:** Loại hình căn hộ (`apartmentType`) có khác `null` và thuộc enum `ApartmentType` (`KIOT`, `COMMERCIAL`, `RESIDENTIAL`, `PENTHOUSE`)? (T / F)
    * *Ranh giới tầng:* `ApartmentForm.apartmentType` mang kiểu enum `ApartmentType`, nên `ApartmentService` chỉ kiểm tra `apartmentType == null`; chuỗi không thuộc enum từ request (như `"INVALID"`/`"WAREHOUSE"`) được chặn tại tầng binding/Controller.
- **Hành động hệ thống (Actions):**
  - **A1:** Dữ liệu hợp lệ $\rightarrow$ Service gọi `apartmentRepository.saveAndFlush(...)` và ghi `AuditLog` (trong unit test dùng Mockito xác minh lời gọi repository; kiểm chứng lưu CSDL thực nằm ở integration/PostgreSQL test).
  - **A2:** Báo lỗi trùng mã căn (`DuplicateRoomNumberException`).
  - **A3:** Báo lỗi số tầng ngoài dải $1 \le \text{floor} \le 30$ (`IllegalArgumentException`).
  - **A4:** Báo lỗi diện tích thông thủy phải lớn hơn 0 (`IllegalArgumentException`).
  - **A5:** Báo lỗi loại hình căn hộ không hợp lệ (`IllegalArgumentException` khi `null` ở Service; lỗi binding field `apartmentType` ở Controller nếu chuỗi ngoài enum).

---

### 2.2. Bảng Quyết định Kiểm thử Toàn diện (5 Rules: R1–R4, R6)

| Quy tắc (Rule) | R1 | R2 | R3 | R4 | R6 |
|---|:---:|:---:|:---:|:---:|:---:|
| **Điều kiện C1 (Trùng mã phòng?)** | **True** | False | False | False | False |
| **Điều kiện C2 (Số tầng $1 \le \text{floor} \le 30$?)** | - | **False** (`< 1` hoặc `> 30`) | True | True | **True** |
| **Điều kiện C3 (Diện tích $m^2 > 0$?)** | - | - | **False** ($\le 0$) | True | **True** |
| **Điều kiện C4 (Loại hình hợp lệ / khác `null`?)** | - | - | - | **False** | **True** |
| **Hành động A1 (Gọi lưu căn hộ + audit)** | | | | | **X** |
| **Hành động A2 (Báo lỗi Trùng mã căn)** | **X** | | | | |
| **Hành động A3 (Báo lỗi Số tầng sai)** | | **X** | | | |
| **Hành động A4 (Báo lỗi Diện tích $\le 0$)** | | | **X** | | |
| **Hành động A5 (Báo lỗi Loại hình)** | | | | **X** | |

> **Ghi chú thứ tự thực thi hiện tại (`TC_APT_DT_07`):** Trong `ApartmentService.createApartment()`, `validateApartmentDetails(form)` (`C2`/`C3`/`C4`) chạy **trước** `validateNewRoomNumber()` (`C1` / `existsByRoomNumber`). Trong bảng quyết định, mỗi dòng đơn lẻ vẫn kích hoạt đúng một hành động bằng cách giữ các điều kiện khác hợp lệ; riêng ca `TC_APT_DT_07` khóa hành vi thứ tự hiện tại (`P.601` trùng mã + `floor = 0` $\rightarrow$ báo lỗi tầng, không gọi `existsByRoomNumber`) và **cần owner (Sơn) xác nhận** xem có giữ thứ tự này làm chuẩn chính thức hay không.

---

### 2.3. Bộ Ca Kiểm thử Tham số hóa Tương ứng (`ApartmentServiceTest.java` & Controller binding)

1. `TC_APT_DT_01` (R1): `room = "P.601"` (đã tồn tại), tầng `6`, `85.50`, `RESIDENTIAL` $\rightarrow$ ném `DuplicateRoomNumberException` (`"Room number already exists."`), không gọi `saveAndFlush`.
2. `TC_APT_DT_02a` (R2 biên dưới): `floor = 0`, `room = "P.001"` $\rightarrow$ ném `IllegalArgumentException` (`"Floor Number must be between 1 and 30."`).
3. `TC_APT_DT_02b` (R2 biên trên): `floor = 31`, `room = "P.3101"` $\rightarrow$ ném `IllegalArgumentException` (`"Floor Number must be between 1 and 30."`).
4. `TC_APT_DT_02c` (R2 tầng âm): `floor = -1`, `room = "P.M01"` $\rightarrow$ ném `IllegalArgumentException` (`"Floor Number must be between 1 and 30."`).
5. `TC_APT_DT_03a` (R3 biên `0`): `area = 0.00`, `room = "P.300"` $\rightarrow$ ném `IllegalArgumentException` (`"Area Sqm must be larger than 0."`).
6. `TC_APT_DT_03b` (R3 biên âm): `area = -75.50`, `room = "P.301"` $\rightarrow$ ném `IllegalArgumentException` (`"Area Sqm must be larger than 0."`).
7. `TC_APT_DT_04` (R4 — tầng Service): `apartmentType = null`, `room = "P.401"` $\rightarrow$ ném `IllegalArgumentException` (`"Please select apartment type!"`). *(Với đầu vào chuỗi ngoài enum từ HTTP form như `"INVALID"`, kiểm tra tại tầng Controller/binding trong [ApartmentControllerTest.java](../../../src/test/java/com/bluemoon/bfms/web/ApartmentControllerTest.java#L107-L113) — `rejectsZeroAreaAndInvalidEnum`.)*
8. `TC_APT_DT_05a` (R6 — hồi quy loại/tầng): `room = "K.101"`, tầng `1`, `85.50`, `KIOT` $\rightarrow$ gọi `saveAndFlush` và ghi `AuditLog` qua mock.
9. `TC_APT_DT_05b` (R6 — hồi quy quy tắc R5 cũ đã bỏ): `room = "PH.101"`, tầng `1`, `85.50`, `PENTHOUSE` $\rightarrow$ gọi `saveAndFlush` và ghi `AuditLog` qua mock (không phụ thuộc tầng).
10. `TC_APT_DT_05c` (R6 — hồi quy quy tắc R5 cũ đã bỏ): `room = "K.3001"`, tầng `30`, `85.50`, `KIOT` $\rightarrow$ gọi `saveAndFlush` và ghi `AuditLog` qua mock.
11. `TC_APT_DT_06` (R6 — hợp lệ chuẩn): `room = "P.702"`, tầng `7`, `85.50`, `RESIDENTIAL` $\rightarrow$ gọi `saveAndFlush` và ghi `AuditLog` qua mock.
12. `TC_APT_DT_06b` (R6 — biên diện tích nhỏ nhất `0.01`): `room = "C.701"`, tầng `7`, `0.01`, `COMMERCIAL` $\rightarrow$ gọi `saveAndFlush` và ghi `AuditLog` qua mock.
13. `TC_APT_DT_07` (Thứ tự kiểm tra hiện tại — chờ owner xác nhận): `room = "P.601"` (trùng mã) và `floor = 0` $\rightarrow$ báo lỗi tầng trước khi gọi `existsByRoomNumber`.
