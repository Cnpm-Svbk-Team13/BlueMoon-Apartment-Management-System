# Báo cáo kiểm thử Sprint 1 — BlueMoon BFMS (Team 13)

> **Báo cáo tổng hợp (QA, TV5).**
> **Trạng thái thực thi:** Đã chạy `./mvnw --batch-mode --no-transfer-progress clean verify -Psprint1-quality -Ppostgres-it` thành công (kèm biến môi trường PostgreSQL cô lập `BLUEMOON_PG_TEST_URL`): **164/164** ca Surefire pass (`0 fail, 0 error, 0 skip`, gồm `HouseholdHeadWebTest` **23/23**, `ApartmentCreationTransactionTest` **5/5**, `Sprint1PostgresTest` **2/2**, `SecurityControllerTest` **28/28**), **10/10** ca Failsafe `FixtureSmokeIT` pass trên Testcontainers PostgreSQL (`0 fail, 0 error, 0 skip`, tổng **174/174 pass**), và JaCoCo đạt **88.99%** line gộp Service + Controller (`889/999` ≥ 85%).

## 1. Mức sẵn sàng của repo theo từng issue

| Issue | Nội dung | Mức sẵn sàng | Ghi chú |
|-------|----------|--------------|---------|
| #15 | Môi trường test, fixture (`QA-01`) | **Đã chạy đủ H2 + PG IT / Chờ CI & review** | Có `application-test.yml`, `BaseTest`, `BaseUnitTest`, `H2Fixtures`, `TestConstants`, `00_test_role.sql` và `pom.xml` nạp `database/{schema,permissions,seed_data}.sql`. Pass 13/13 ca H2 và 10/10 ca `FixtureSmokeIT` (`-Ppostgres-it`). |
| #16 | Basis path `AuthService` (`QA-02`) | **Đã chạy cục bộ / Chờ review & CI** | CFG chốt từ mã thật ($N=20, E=27, V(G)=9$; short-circuit $N=22, E=31, V(G)=11$). `AuthServiceBasisPathTest` 21/21 pass, `AuthServiceTest` 7/7 pass; `authenticate()` đạt 100% line (35/35) và 100% branch (20/20). |
| #17 | Bảng quyết định căn hộ (`QA-03`) | **Đã chạy cục bộ / Chờ review & xác nhận thứ tự** | Các ca R1–R4, R6 và `TC_APT_DT_07` nằm trong `ApartmentServiceTest` (26/26 pass, 13 dòng bảng quyết định); binding enum ngoài danh mục nằm ở `ApartmentControllerTest` (12/12 pass). Chờ Sơn xác nhận thứ tự `TC_APT_DT_07`, CI & review PR. |
| #18 | MockMvc + coverage (`QA-04`) | **Đã pass `-Psprint1-quality` / Chờ CI & review** | Đã có `SecurityConfig`, `AuthController`, `SecurityControllerTest` (**28/28 pass**), `ApartmentControllerTest` (**12/12 pass**), `HouseholdHeadWebTest` (**23/23 pass**), `AdminControllerTest` (**5/5 pass**). JaCoCo gộp Service+Controller đạt **88.99%** line (`889/999` ≥ 85%); chờ CI & review PR. |
| #22 | Hồ sơ và lịch sử chủ hộ (`QA-05`) | **Đã pass đủ H2 + PostgreSQL cô lập / Chờ CI & review** | `HouseholdHeadWebTest` (`TC_HEAD_01`–`17` + hiển thị lịch sử web) **23/23 PASS**; `ApartmentCreationTransactionTest` (gồm 3 ca rollback gán/thay chủ kèm `Resident`/cập nhật hồ sơ) **5/5 PASS**; `Sprint1PostgresTest` **2/2 PASS** trên PostgreSQL test cô lập. |

## 2. Sản phẩm QA đã bàn giao

| File | Issue | Nội dung |
|------|-------|----------|
| `src/test/resources/application-test.yml` | #15 | Cấu hình H2 in-memory độc lập (`MODE=PostgreSQL`, `ddl-auto: create-drop`, `sql.init.mode: never`). |
| `src/test/java/com/bluemoon/bfms/BaseTest.java`, `BaseUnitTest.java` | #15 | Lớp nền `@SpringBootTest` + `MockMvc` + `@Transactional` (H2) và nền thuần Mockito. |
| `src/test/java/com/bluemoon/bfms/fixture/H2Fixtures.java`, `TestConstants.java` | #15 | Fixture H2 dùng chung (`person`, `account`, `admin`, `apartment`, `household`, `resident`, `occupiedHousehold`), alias `PG_ADVISORY_XACT_LOCK`, hằng số và bộ sinh định danh duy nhất. |
| `src/test/java/com/bluemoon/bfms/TestEnvironmentSmokeTest.java`, `fixture/H2FixturesTest.java` | #15 | Smoke test môi trường H2 (3 ca) và fixture H2 (9 ca). |
| `src/test/resources/db/00_test_role.sql`, `pom.xml` (`<testResources>`), `fixture/PgContainers.java`, `fixture/JdbcFixtures.java`, `fixture/FixtureSmokeIT.java` | #15 | Hạ tầng fixture PostgreSQL/Testcontainers (opt-in `-Ppostgres-it`), đóng gói `database/{schema,permissions,seed_data}.sql` vào classpath `db/`. |
| `src/test/java/com/bluemoon/bfms/service/AuthServiceBasisPathTest.java` | #16 | 9 basis path + 9 ca biên, API thật (`LoginStatus`, `Clock`). |
| `src/test/java/com/bluemoon/bfms/service/ApartmentServiceTest.java`, `web/ApartmentControllerTest.java` | #17 | `decisionTable_createApartment`: 13 dòng tham số hóa (R1–R4, R6) + `TC_APT_DT_07` (khóa thứ tự hiện tại) cùng 13 unit test `ApartmentService`; binding chuỗi enum sai kiểm tra tại `ApartmentControllerTest.rejectsZeroAreaAndInvalidEnum`. |
| `src/test/java/com/bluemoon/bfms/web/HouseholdHeadWebTest.java`, `service/ApartmentCreationTransactionTest.java`, `service/Sprint1PostgresTest.java` | #22 | Kiểm thử web/H2 cho hồ sơ, ràng buộc, lịch sử chủ hộ (`TC_HEAD_01`–`17`, 23 lượt chạy), rollback transaction khi ghi audit lỗi (5 ca trong `ApartmentCreationTransactionTest`, gồm 3 ca gán/thay chủ/cập nhật hồ sơ) và đua đồng thời trên PostgreSQL cô lập (`Sprint1PostgresTest`). |
| `src/test/java/com/bluemoon/bfms/web/SecurityControllerTest.java`, `web/ApartmentControllerTest.java`, `web/HouseholdHeadWebTest.java`, `controller/AdminControllerTest.java` | #18 | Bộ MockMvc cho login, route bảo mật, RBAC, CSRF, căn hộ, chủ hộ và unit test `AdminController` (tổng 68 ca: 28 + 12 + 23 + 5). |
| `docs/sprints/sprint-1/QA_ISSUE_16_18_TEST_PLAN.md` | #16–18, #22 | Kế hoạch, ánh xạ, DoD. |


`AuthServiceBasisPathTest` đặt tên riêng để **không ghi đè** `AuthServiceTest` của Hoà; các ca bảng quyết định Issue #17 được tích hợp trực tiếp trong `ApartmentServiceTest`.

### 2.1. Chi tiết thực thi & đối chiếu nghiệm thu Issue #15 (QA-01)

- **Truy vết:** `QA-01` · Deliverable D5 · `docs/sprints/sprint-1/github_issues_backlog.md#qa-01`.

| Tiêu chí AC (Issue #15) | Trạng thái | Ghi chú kiểm chứng |
|---|---|---|
| AC 1: Cấu hình `src/test/resources/application-test.yml` chạy độc lập với H2 in-memory | **Đạt** | Dùng `jdbc:h2:mem:bluemoon_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE;MODE=PostgreSQL`, `ddl-auto: create-drop`, `sql.init.mode: never` (không chạy trigger PostgreSQL). |
| AC 2: Lệnh `mvn test` / `clean verify` chạy sạch sẽ không cần PostgreSQL thật | **Đạt (trên H2)** | 13/13 ca thuộc nhóm `#15` pass (`0 fail`, `0 error`, `0 skip`). |
| AC 3: Dữ liệu fixture mẫu sẵn sàng cho các ca kiểm thử Service và Controller | **Đạt** | `BaseTest` + `H2Fixtures` + `TestConstants` chạy tốt trên H2; hạ tầng PostgreSQL Testcontainers (`PgContainers`, `JdbcFixtures`, `FixtureSmokeIT`) đã chạy pass 10/10 ca qua `-Ppostgres-it` trên 2 container `postgres:16-alpine` (`PLAIN` + `SEEDED`). |

**Bằng chứng thực chạy cục bộ:**
- **Lệnh:** `./mvnw --batch-mode --no-transfer-progress clean verify -Psprint1-quality -Ppostgres-it`
- **Tài nguyên test tại `target/test-classes/`:** đã có đủ `application-test.yml`, `db/00_test_role.sql`, `db/schema.sql`, `db/permissions.sql`, `db/seed_data.sql`.
- **Báo cáo Failsafe:** `target/failsafe-reports/com.bluemoon.bfms.fixture.FixtureSmokeIT.txt` (`10 run, 0 failures, 0 errors, 0 skipped`).

| Lớp kiểm thử (Issue #15) | Số ca chạy | Pass | Fail | Error | Skip |
|---|---:|---:|---:|---:|---:|
| `BlueMoonBfmsApplicationTest` | 1 | 1 | 0 | 0 | 0 |
| `TestEnvironmentSmokeTest` | 3 | 3 | 0 | 0 | 0 |
| `H2FixturesTest` | 9 | 9 | 0 | 0 | 0 |
| `FixtureSmokeIT` (`-Ppostgres-it`) | 10 | 10 | 0 | 0 | 0 |
| **Tổng nhóm #15 (H2 + PG IT)** | **23** | **23** | **0** | **0** | **0** |

**Tách bạch trạng thái & giới hạn chưa kiểm tra:**
- *Đã thiết kế / Đã triển khai / Đã chạy kiểm tra (H2 + PostgreSQL Testcontainers):* Hoàn tất (**13/13** H2 + **10/10** `FixtureSmokeIT`).
- *Giới hạn:* H2 smoke test chỉ chứng minh khởi động Spring context, kết nối H2 cô lập và fixture JPA, không thay thế kiểm thử DDL/CHECK/trigger/quyền PostgreSQL (phần này đã được xác minh riêng bởi `FixtureSmokeIT` trên Testcontainers `postgres:16-alpine`); kết quả cục bộ không thay thế bằng chứng GitHub Actions CI xanh; `H2Fixtures` chưa có helper dựng sẵn tài khoản đang khóa/hết hạn khóa (hiện dùng `account()` kết hợp `AuthService`/`Clock`).
- *Đã nghiệm thu:* **Chưa** — chờ CI GitHub Actions xanh trên PR, review/approve của Sơn hoặc Hoà, và xác nhận nghiệm thu nội bộ (`PM-03`).

## 3. Issue #16 — CFG `AuthService.authenticate`

- **Truy vết:** `US-SEC-02` / `NFR-02` · `QA-02` · đồ thị chi tiết và ánh xạ tại [kiem_thu_hoc_thuat_cfg_decision_table.md](./kiem_thu_hoc_thuat_cfg_decision_table.md#1-cfg-đăng-nhập--chốt-theo-mã-nguồn-authserviceauthenticate).

### 3.1 Phân tích CFG theo mã thật

- **Mức câu lệnh quyết định (`if`/`else if`, không tách `&&`/`||`):** $N = 20$ nút, $E = 27$ cạnh ⇒ $V(G) = E - N + 2 = 27 - 20 + 2 = 9$ (8 điểm quyết định `D1`–`D8`).
- **Mức tách short-circuit (khớp bytecode & JaCoCo):** Tách `D5` (`&&`) và `D7` (`||`) cho $N = 22$, $E = 31$ ⇒ $V(G) = 11$ (10 điều kiện nguyên tử = 20 nhánh bytecode). Tổ hợp `(D5a = F, D6 = T)` bất khả thi về ngữ nghĩa nên có **10 đường thực thi khả thi** (`BP1`–`BP9` + nhánh ngắn mạch `EDGE_09`: `rawPassword == null`).
- **Hàm trợ giúp trong `authenticate()`:** `validateIpAddress` ($V(G) = 3$, phủ bởi `EDGE_10a/10b`), `normalizeUsername` ($V(G) = 3$), `auditFailure` ($V(G) = 2$).

| Mã | Điều kiện | Kết quả khi đúng |
|----|-----------|------------------|
| D1 | `normalizedUsername == null` (null/blank) | `USER_NOT_FOUND`, không tra cứu |
| D2 | `!users.existsByUsername(...)` | `USER_NOT_FOUND`, chưa lấy khóa |
| D3 | `findByUsernameForUpdate` rỗng (race) | `USER_NOT_FOUND` |
| D4 | `!user.isActive()` | `DISABLED` (ưu tiên trước khóa) |
| D5 | `lockedUntil != null && !now.isBefore(lockedUntil)` | Mở khóa, reset bộ đếm về 0 |
| D6 | `lockedUntil != null` (còn khóa) | `ACCOUNT_LOCKED`, giữ nguyên `lockedUntil` |
| D7 | `rawPassword == null \|\| !matches` | Sai mật khẩu |
| D8 | `failedAttempts + 1 >= 5` | `LOCKED_NOW`, khóa 15 phút |

### 3.2 Kết quả 9 basis path (`AuthServiceBasisPathTest`)

| BP | Đường đi | Test | TC ID | Kết quả | Ghi chú |
|----|----------|------|-------|---------|---------|
| BP1 | Chuẩn: thành công | `bp1_success_resetsCounterAndReturnsSafeIdentity` | `TC_LOGIN_BP_05` | **PASS** (1/1) | Reset `failedAttempts`, ghi `LOGIN_SUCCESS` |
| BP2 | `D1 = T` | `bp2_blankOrNullUsername_isRejectedWithoutLookup` | `TC_LOGIN_BP_01a` | **PASS** (4/4) | Tham số hóa `null`, `""`, `"   "`, `"\t"` |
| BP3 | `D2 = T` | `bp3_unknownUser_isRejectedBeforeLock` | `TC_LOGIN_BP_01` | **PASS** (1/1) | Từ chối trước `writeLock` |
| BP4 | `D3 = T` | `bp4_userVanishesAfterLock_isUserNotFound` | `TC_LOGIN_BP_06` | **PASS** (1/1) | Race sau khi lấy khóa |
| BP5 | `D4 = T` | `bp5_disabledAccount_isBlockedWithoutPasswordCheck` | `TC_LOGIN_EDGE_01` | **PASS** (1/1) | Không gọi BCrypt `matches` |
| BP6 | `D5 = F, D6 = T` | `bp6_activeLock_blocksEvenWithCorrectPassword` | `TC_LOGIN_BP_02` | **PASS** (1/1) | Đúng mật khẩu vẫn bị chặn |
| BP7 | `D5 = T`, mật khẩu đúng | `bp7_expiredLockWithCorrectPassword_unlocksAndSucceeds` | `TC_LOGIN_EDGE_04` | **PASS** (1/1) | Mở khóa và đăng nhập thành công |
| BP8 | `D7 = T, D8 = F` | `bp8_wrongPasswordUnderLimit_incrementsCounterWithoutLock` | `TC_LOGIN_BP_04` | **PASS** (1/1) | `BAD_CREDENTIALS`, tăng bộ đếm |
| BP9 | `D7 = T, D8 = T` | `bp9_fifthFailure_locksForFifteenMinutes` | `TC_LOGIN_BP_03` | **PASS** (1/1) | `LOCKED_NOW`, `lockedUntil = now + 15m` |

### 3.3 Ca biên (`AuthServiceBasisPathTest`)

| ID | Kịch bản | Kết quả |
|----|----------|---------|
| `TC_LOGIN_EDGE_02` | `now = lockedUntil − 1s`, mật khẩu đúng: vẫn khóa | **PASS** (1/1) |
| `TC_LOGIN_EDGE_03` | `now == lockedUntil`, sai mật khẩu: mở khóa rồi bộ đếm = 1 | **PASS** (1/1) |
| `TC_LOGIN_EDGE_05` | Sau hết khóa 1s, sai mật khẩu: bộ đếm = 1 | **PASS** (1/1) |
| `TC_LOGIN_EDGE_06` | Sai 4 lần rồi nhập đúng: thành công, không khóa | **PASS** (1/1) |
| `TC_LOGIN_EDGE_07` | Vô hiệu hóa và đang khóa: `DISABLED` được ưu tiên | **PASS** (1/1) |
| `TC_LOGIN_EDGE_08` | Sai lần thứ 4 (3→4): chưa khóa | **PASS** (1/1) |
| `TC_LOGIN_EDGE_09` | Mật khẩu `null`: `BAD_CREDENTIALS`, không gọi `encoder` (nhánh `D7a = T`) | **PASS** (1/1) |
| `TC_LOGIN_EDGE_10a/b` | IP 51 ký tự bị từ chối; 50 ký tự chấp nhận | **PASS** (2/2) |

### 3.4 Bằng chứng thực chạy, quan hệ với test sẵn có & trạng thái nghiệm thu

- **Quan hệ với `AuthServiceTest`:** `AuthServiceTest` (7 ca: 5 ca `authenticate` + 2 ca `changePassword`) do Hoà viết sẵn để kiểm tra thứ tự `InOrder` khóa ghi và đổi mật khẩu. `AuthServiceBasisPathTest` (21 lượt chạy: 12 lượt thuộc 9 BP + 9 ca biên) được giữ tách riêng có chủ đích để **không ghi đè** `AuthServiceTest` và bảo đảm truy vết 1-1 toàn bộ CFG Issue #16. Cả hai lớp dùng `Clock.fixed(2026-11-14T04:30:00Z, UTC)`, không dùng `sleep`.
- **Kết quả thực chạy cục bộ:**
  - Lệnh đã chạy: `./mvnw --batch-mode --no-transfer-progress clean verify -Psprint1-quality -Ppostgres-it` (bộ full suite đạt **164 tests run** ở Surefire + **10 tests run** ở Failsafe `FixtureSmokeIT` = **174 tests run, 0 failures, 0 errors, 0 skipped**, trong đó có mặt đầy đủ hai lớp Issue #16).
  - Kết quả riêng nhóm Issue #16:
    - `AuthServiceBasisPathTest`: **21 run, 0 fail, 0 error, 0 skip**.
    - `AuthServiceTest`: **7 run, 0 fail, 0 error, 0 skip**.
  - **Độ bao phủ JaCoCo (`target/site/jacoco/com.bluemoon.bfms.service/AuthService.html`):**
    - Phương thức `authenticate(String, String, String)`: **100% instruction (143/143)**, **100% branch (20/20)**, **100% line (35/35)**, `Cxty = 11` (0 missed). Các hàm trợ giúp (`validateIpAddress`, `normalizeUsername`, `auditFailure`) đều đạt **100%** line và branch.
    - Toàn lớp `AuthService`: **94.59% line (70/74)**, **85.42% branch (41/48)**, **92.28% instruction (299/324)** — 4 dòng và 7 nhánh thiếu nằm hoàn toàn ở `changePassword` / `validateNewPassword`, ngoài phạm vi `authenticate()`.
- **Tách bạch trạng thái:**
  - *Đã thiết kế:* Chốt CFG và bảng ánh xạ trong `kiem_thu_hoc_thuat_cfg_decision_table.md`.
  - *Đã triển khai:* Đủ 9 basis path + 9 ca biên dùng `Clock` cố định trong `AuthServiceBasisPathTest` cùng 7 ca trong `AuthServiceTest`.
  - *Đã chạy kiểm tra (cục bộ):* Pass 21/21 (`AuthServiceBasisPathTest`) và 7/7 (`AuthServiceTest`), đạt 100% line/branch cho `authenticate()`.
  - *Giới hạn / Chưa nghiệm thu:* Số liệu trên đo bằng Mockito/H2 cục bộ (không mở giao dịch PostgreSQL thật); chưa có bằng chứng GitHub Actions CI chạy trên PR của nhánh hiện tại và chưa có review/approve của Sơn hoặc Hoà (`PM-03`/`SEC-04`).

## 4. Issue #17 — Bảng quyết định căn hộ (`QA-03`)

- **Truy vết:** `US-001` / `RAW-001`, `RAW-002` · `QA-03` · bảng quyết định chi tiết tại [kiem_thu_hoc_thuat_cfg_decision_table.md](./kiem_thu_hoc_thuat_cfg_decision_table.md#2-kiểm-thử-hộp-đen-bảng-quyết-định-decision-table-cho-quản-lý-căn-hộ-us-001).

### 4.1 Kết quả 13 ca tham số hóa (`ApartmentServiceTest.decisionTable_createApartment`)

| Rule | Mã ca | Đầu vào / kịch bản | Kết quả chạy (Mockito) | Ghi chú ranh giới |
|---|---|---|---|---|
| R1 (trùng mã) | `TC_APT_DT_01` | `P.601` đã tồn tại, tầng `6`, `85.50`, `RESIDENTIAL` | **PASS** (1/1) | Ném `DuplicateRoomNumberException`, không gọi `saveAndFlush` |
| R2 (tầng) | `TC_APT_DT_02a`, `02b`, `02c` | Tầng `0`, `31`, `−1` | **PASS** (3/3) | Ném `IllegalArgumentException` (`1..30`) |
| R3 (diện tích) | `TC_APT_DT_03a`, `03b` | Diện tích `0.00`, `−75.50` | **PASS** (2/2) | Ném `IllegalArgumentException` (`> 0`) |
| R4 (loại hình) | `TC_APT_DT_04` | `apartmentType = null` (tầng Service) | **PASS** (1/1) | Chuỗi enum không hợp lệ từ HTTP form (ví dụ `"INVALID"`) được kiểm tra tại `ApartmentControllerTest.rejectsZeroAreaAndInvalidEnum` (**PASS**) |
| R6 (hợp lệ — hồi quy R5 cũ) | `TC_APT_DT_05a`, `05b`, `05c` | `KIOT` tầng 1, `PENTHOUSE` tầng 1, `KIOT` tầng 30 | **PASS** (3/3) | Xác minh lời gọi `apartmentRepository.saveAndFlush` và `auditLogRepository.saveAndFlush` qua repository mock |
| R6 (hợp lệ — chuẩn & biên) | `TC_APT_DT_06`, `06b` | `RESIDENTIAL` tầng 7 (`85.50`), `COMMERCIAL` tầng 7 (`0.01`) | **PASS** (2/2) | Xác minh lời gọi lưu + audit qua repository mock (không lưu CSDL thật trong unit test) |
| Thứ tự kiểm tra | `TC_APT_DT_07` | Trùng mã `P.601` và tầng `0` | **PASS** (1/1) | Khóa hành vi hiện tại: kiểm tra tầng/diện tích/loại **trước** `existsByRoomNumber`; **chờ Sơn xác nhận chính thức** |

Biên đã phủ trong bảng quyết định: tầng `−1`, `0 | 1`, `7`, `30 | 31`; diện tích `−75.50`, `0.00 | 0.01` (ngoài ra các ca unit test còn lại của `ApartmentServiceTest` phủ thêm `-0.01`, `0.001`, `10000000000.00` và race `ConstraintViolationException`).

### 4.2 Bằng chứng thực chạy & tách bạch trạng thái

- **Kết quả thực chạy cục bộ mới nhất:**
  - Lệnh chạy riêng Issue #17: `./mvnw --batch-mode --no-transfer-progress "-Dtest=ApartmentServiceTest,ApartmentControllerTest" test` (cũng đã nằm trong lượt chạy đầy đủ `clean verify -Psprint1-quality -Ppostgres-it`).
  - `ApartmentServiceTest`: **26 run, 0 fail, 0 error, 0 skip** — gồm 13 ca bảng quyết định + 13 ca unit test khác của `ApartmentService` (Mockito).
  - `ApartmentControllerTest`: **12 run, 0 fail, 0 error, 0 skip** — kiểm tra MVC/Thymeleaf trên H2, gồm `rejectsZeroAreaAndInvalidEnum`.
  - JaCoCo `ApartmentService` (từ `target/site/jacoco/jacoco.csv` sau `clean verify -Psprint1-quality -Ppostgres-it`): **98.97% line (96/97)**, **86.67% branch (52/60)**, **98.90% instruction (450/455)**.
- **Tách bạch trạng thái:**
  - *Đã thiết kế:* Bảng quyết định 5 Rules (`R1–R4, R6`) và 13 ca tham số hóa trong `kiem_thu_hoc_thuat_cfg_decision_table.md`.
  - *Đã triển khai:* `ApartmentServiceTest.decisionTable_createApartment` (13 ca) và `ApartmentControllerTest.rejectsZeroAreaAndInvalidEnum` (chuỗi enum sai từ HTTP request).
  - *Đã chạy kiểm tra (cục bộ):* 26/26 pass (`ApartmentServiceTest`, Mockito) và 12/12 pass (`ApartmentControllerTest`, H2 MVC); ràng buộc `CHECK`/`UNIQUE` mức PostgreSQL đã được xác minh riêng qua `FixtureSmokeIT` (**10/10 pass**) và `Sprint1PostgresTest` (**2/2 pass**).
  - *Giới hạn / Chưa nghiệm thu:* Unit test `ApartmentServiceTest` dùng Mockito mock nên chỉ xác minh logic tầng Service; `TC_APT_DT_07` khóa thứ tự hiện tại của service nhưng **Sơn chưa xác nhận đây là thứ tự nghiệp vụ chính thức**; chưa có bằng chứng GitHub Actions CI trên PR hiện tại và review/approve của Hoà hoặc Sơn.

## 5. Issue #22 — Hồ sơ và lịch sử chủ hộ (`QA-05`)

- **Truy vết:** `US-001` / `RAW-002` / AC 3–4, `NFR-03` · `QA-05` (`docs/sprints/sprint-1/github_issues_backlog.md#qa-05`).

### 5.1 Ánh xạ `TC_HEAD_01`–`17` tới mã test thật (`HouseholdHeadWebTest`)

*(Tất cả chạy trên Spring MVC + Thymeleaf + H2 in-memory cô lập với dữ liệu giả, không dùng thông tin cư dân thật.)*

| Mã ca | Nhóm & kịch bản kiểm thử | Phương thức trong `web/HouseholdHeadWebTest.java` | Trạng thái thực thi |
|---|---|---|---|
| `TC_HEAD_01` | Thiếu / rỗng họ tên chủ hộ | `rejectsBlankFullName` | **PASS** |
| `TC_HEAD_02` | CCCD sai độ dài hoặc chứa chữ (`11` số, `13` số, có chữ) | `rejectsNationalIdWithInvalidLengthOrLetters` (3 ca `@ParameterizedTest`), `rejectsInvalidNationalIdAndPhone` | **PASS** (4/4 lượt) |
| `TC_HEAD_03` | SĐT sai độ dài hoặc chứa chữ (`9` số, `11` số, có chữ) | `rejectsPhoneWithInvalidLengthOrLetters` (3 ca `@ParameterizedTest`), `rejectsInvalidNationalIdAndPhone` | **PASS** (4/4 lượt) |
| `TC_HEAD_04` | Email sai định dạng (`not-an-email`) | `rejectsInvalidEmailFormat` | **PASS** |
| `TC_HEAD_05`, `06` | Chuẩn hóa trim họ tên và trim + lowercase email khi lưu & hiển thị | `normalizesFullNameAndEmailOnCreate` | **PASS** |
| `TC_HEAD_07` | Gán hộ lần đầu thiếu `movedInDate` | `rejectsFirstAssignmentWithoutMovedInDate` | **PASS** |
| `TC_HEAD_08` | CCCD trùng khi gán chưa xác nhận; CCCD trùng người khác khi sửa hồ sơ; dùng lại hồ sơ đã xác nhận | `rejectsDuplicateNationalIdWithoutConfirmationOnAssign`, `rejectsDuplicateNationalIdBelongingToAnotherPersonOnProfileUpdate`, `reusesConfirmedPersonWithoutOverwritingProfile` | **PASS** (3/3) |
| `TC_HEAD_09` | Gán lại chính người đang làm chủ hộ hiện tại | `rejectsReassigningCurrentHead` | **PASS** |
| `TC_HEAD_10` | Thay chủ hộ thiếu quan hệ mới cho chủ hộ cũ; cập nhật quan hệ cả hai người | `rejectsReplacingHeadWhenPreviousResidentMissingNewRelationship`, `updatesBothResidentRelationshipsWhenReplacingHead` | **PASS** (2/2) |
| `TC_HEAD_11` | Chọn người đang cư trú ở hộ khác làm chủ hộ | `rejectsAssigningPersonWhoResidesInAnotherHousehold` | **PASS** |
| `TC_HEAD_12` | Sửa hồ sơ khi căn hộ chưa có hộ `ACTIVE` | `rejectsProfileUpdateWhenApartmentHasNoActiveHousehold` | **PASS** |
| `TC_HEAD_13`, `14` | Form lỗi thời (`expectedHeadPersonId` không khớp chủ hộ hiện tại) | `rejectsStaleAssignmentAfterFirstHeadWasSaved` | **PASS** |
| `TC_HEAD_15` | Sửa hồ sơ không thay đổi trường nào → không sinh thêm dòng lịch sử | `skipsHistoryEntryWhenProfileUpdateMakesNoChanges` | **PASS** |
| `TC_HEAD_16`, `17` | Gán lần đầu, thay chủ hộ, sửa hồ sơ không ghi đè snapshot cũ; kiểm tra web hiển thị lịch sử & entity graph | `assignsReplacesAndUpdatesProfileWithoutOverwritingSnapshots`, `loadsActiveHouseholdHeadWithRepositoryEntityGraph` | **PASS** (2/2) |

### 5.2 Rollback transaction, đua đồng thời PostgreSQL & tách bạch trạng thái

| Hạng mục | Lớp & phương thức | Môi trường | Kết quả xác minh |
|---|---|---|---|
| Web hiển thị dữ liệu & lịch sử chủ hộ | `web/HouseholdHeadWebTest` (`TC_HEAD_01`–`17`, 23 lượt chạy) | H2 MVC cô lập | **23/23 PASS** (`0 fail, 0 error, 0 skip`). |
| Transaction rollback khi ghi audit lỗi | `service/ApartmentCreationTransactionTest`: `rollsBackHeadHouseholdAndHistoryWhenAuditWriteFails`, `rollsBackHeadReplacementAndHistoryWhenAuditWriteFails`, `rollsBackProfileUpdateAndHistoryWhenAuditWriteFails` | H2 + `@MockitoBean AuditLogRepository` | **5/5 PASS** toàn lớp (`0 fail, 0 error, 0 skip`), xác minh rollback cả gán chủ đầu, thay chủ kèm quan hệ `Resident` và cập nhật hồ sơ `updateProfile`. |
| Hai lần gán/đổi chủ đồng thời trên PostgreSQL cô lập | `service/Sprint1PostgresTest`: `concurrentApartmentCreatesKeepExactlyOneRoom`, `concurrentAssignmentsAndReplacementsKeepOneActiveHouseholdAndValidHistory` | PostgreSQL cô lập (`BLUEMOON_PG_TEST_URL` khớp `bluemoon_sprint1_test*`), đồng bộ `CountDownLatch`, không `sleep` | **2/2 PASS** (`0 fail, 0 error, 0 skip`) — xác minh đúng 1 căn hộ và tối đa 1 hộ `ACTIVE` kèm lịch sử hợp lệ trên PostgreSQL thật. |

- **Tách bạch trạng thái Issue #22:**
  - *Đã thiết kế:* Bộ ca `TC_HEAD_01`–`17`, kiểm tra rollback khi audit lỗi (gán chủ đầu, thay chủ kèm quan hệ `Resident`, cập nhật hồ sơ `updateProfile`) và kiểm tra đua đồng thời bằng `CountDownLatch` trên PostgreSQL cô lập.
  - *Đã triển khai:* Đầy đủ 23 lượt ca web/H2 trong `HouseholdHeadWebTest`, 3 ca rollback chủ hộ (trong tổng 5 ca của `ApartmentCreationTransactionTest`), và 2 ca concurrency trong `Sprint1PostgresTest`.
  - *Đã chạy kiểm tra (cục bộ):* **PASS 23/23** `HouseholdHeadWebTest` (H2 MVC); **PASS 5/5** `ApartmentCreationTransactionTest` (H2 rollback); **PASS 2/2** `Sprint1PostgresTest` (PostgreSQL cô lập).
  - *Giới hạn / Chưa nghiệm thu:* Đã hoàn tất kỹ thuật toàn bộ AC của Issue `#22` cục bộ (H2 + PostgreSQL cô lập); **chưa nghiệm thu** vì còn chờ GitHub Actions CI xanh trên PR và review/approve của Sơn hoặc Hoà (`PM-03`).

## 6. Issue #18 — MockMvc và coverage (`QA-04`)

- **Truy vết:** `QA-04` · `US-SEC-01`, `US-SEC-02`, `US-001` / `NFR-02`, SoICT DoD.

### 6.1 Kết quả bộ kiểm thử Controller & MockMvc

| Lớp kiểm thử | Số ca | Pass / Fail / Error / Skip | Phạm vi hành vi đã kiểm thử |
|---|---:|---|---|
| `web/SecurityControllerTest` | 28 | **28 / 0 / 0 / 0** | `GET /login`, `POST /login` đúng (Admin → `/admin`, Accountant → `/admin/apartments`, Cashier/Resident → `/portal`) & sai (`/login?error`), `POST /login` thiếu CSRF → `403`, tài khoản `is_active=false`, khóa lần sai thứ 5, ẩn danh vào `/admin` chuyển `/login`, RBAC (`ROLE_ADMIN`, `ROLE_ACCOUNTANT`, `ROLE_CASHIER`, `ROLE_RESIDENT`), `POST /logout` kèm CSRF, quản trị tài khoản & đổi mật khẩu. |
| `web/ApartmentControllerTest` | 12 | **12 / 0 / 0 / 0** | `POST /admin/apartments` thiếu CSRF → `403`, phân quyền `ROLE_ACCOUNTANT` vs `ROLE_CASHIER` vs disabled, bind lỗi enum/diện tích/tầng & audit trên H2. |
| `web/HouseholdHeadWebTest` | 23 | **23 / 0 / 0 / 0** | Đầy đủ 23 lượt ca `TC_HEAD_01`–`17`, chuẩn hóa dữ liệu, ràng buộc CCCD/SĐT/email, thay chủ và kiểm tra HTML hiển thị lịch sử trên H2. |
| `controller/AdminControllerTest` | 5 | **5 / 0 / 0 / 0** | Unit test `AdminController` (lỗi `@Valid` form reset password, điều hướng/trạng thái controller). |
| **Tổng nhóm Controller / MockMvc** | **68** | **68 / 0 / 0 / 0** | — |

### 6.2 Bằng chứng thực chạy & tách bạch trạng thái

- **Kết quả thực chạy cục bộ:**
  - Lệnh: `./mvnw --batch-mode --no-transfer-progress clean verify -Psprint1-quality -Ppostgres-it`
  - Bộ Surefire chạy **164 tests run, 0 failures, 0 errors, 0 skipped** (gồm nhóm Controller/MockMvc **68/68 pass** và `Sprint1PostgresTest` **2/2 pass**); Failsafe chạy `FixtureSmokeIT` **10/10 pass**.
  - JaCoCo báo **`All coverage checks have been met.`**, báo cáo `target/site/jacoco/jacoco.csv` đạt **88.99%** line gộp `service` + `controller` (`889/999` ≥ 85%).
- **Tách bạch trạng thái:**
  - *Đã thiết kế & Đã triển khai:* `SecurityConfig`, `AuthController` và 68 ca Controller/MockMvc.
  - *Đã chạy kiểm tra (cục bộ):* Pass **68/68** ca Controller/MockMvc và đạt ngưỡng coverage ≥ 85% (**88.99%** line gộp `service` + `controller`) qua `-Psprint1-quality`.
  - *Giới hạn / Chưa nghiệm thu:* MockMvc chạy trên H2 cô lập; chưa có bằng chứng GitHub Actions CI trên PR nhánh hiện tại và review/approve của Sơn hoặc Hoà (`PM-03`/`SEC-04`).

## 7. Phát hiện và điểm lệch so với tài liệu nguồn

| # | Phát hiện | Đề xuất |
|---|-----------|---------|
| 1 | Thẻ Issue 16 ghi 5 test; CFG trong tài liệu cho V(G)=7; mã thật cho V(G)=9. | Dùng 9 basis path; đếm lại nếu `AuthService` đổi. |
| 2 | Thẻ Issue 17 cũ dùng diện tích `−50`, tài liệu dùng `−75.50`; báo cáo cũ từng ghi nhầm tên file `ApartmentDecisionTableTest.java` và ghi "lưu CSDL" cho Mockito test. | Đã đồng bộ sang `−75.50`, `ApartmentServiceTest.java` và diễn đạt rõ mock vs CSDL thật. |
| 3 | `ApartmentForm.apartmentType` là enum `ApartmentType`, nên Service chỉ kiểm tra `null` (`TC_APT_DT_04`); chuỗi ngoài enum như `"INVALID"`/`"WAREHOUSE"` bị chặn ở tầng binding/Controller. | Đã tách rõ ranh giới: Service test `null` (`ApartmentServiceTest`), Controller test chuỗi sai (`ApartmentControllerTest.rejectsZeroAreaAndInvalidEnum`). |
| 4 | Mã `ApartmentService` hiện kiểm tra thông số căn hộ **trước** khi kiểm tra trùng mã (`TC_APT_DT_07`). | Giữ nguyên hành vi hiện tại trong `ApartmentService`; **chờ Sơn xác nhận** giữ làm chuẩn hoặc đổi thứ tự. |
| 5 | Các test dùng `Clock` cố định; nhiều ca lỗi chạy trong một transaction chung. | Giữ thứ tự "ném ngoại lệ trước khi ghi"; xem lại assert nếu service đổi thứ tự. |
| 6 | Thông điệp lỗi được assert theo chữ tiếng Anh hiện tại. | Đổi chữ thì cập nhật test. |

## 8. Độ bao phủ

Số liệu trích xuất trực tiếp từ `target/site/jacoco/jacoco.csv` sau khi chạy `./mvnw --batch-mode --no-transfer-progress clean verify -Psprint1-quality -Ppostgres-it` (đã bao gồm đầy đủ bộ test QA-05 `HouseholdHeadWebTest` 23/23, `ApartmentCreationTransactionTest` 5/5, `Sprint1PostgresTest` 2/2 và `FixtureSmokeIT` 10/10):

| Gói / lớp | Line coverage | Branch coverage |
|-----------|---------------|-----------------|
| `AuthService` (toàn lớp / `authenticate`) | 94.59% (70/74) · `authenticate`: **100% (35/35)** | 85.42% (41/48) · `authenticate`: **100% (20/20)** |
| `HouseholdHeadService` | **95.92%** (94/98) | **83.87%** (52/62) |
| `com.bluemoon.bfms.service` | **91.64%** (702/766) | **67.78%** (345/509) |
| `com.bluemoon.bfms.controller` | **80.26%** (187/233) | **67.86%** (38/56) |
| **Gộp Service + Controller** | **88.99%** (889/999) | **67.79%** (383/565) |

Ngưỡng nghiệm thu: ≥ 85% line coverage gộp `com/bluemoon/bfms/service/**` và `com/bluemoon/bfms/controller/**` (profile `sprint1-quality`). Báo cáo JaCoCo: `target/site/jacoco/index.html`. Lớp loại trừ khỏi coverage: **Không loại trừ lớp/gói nào** khỏi phạm vi `service/**` và `controller/**`.

## 9. Rủi ro và kiến nghị

1. **Giới hạn còn lại ngoài môi trường cục bộ:** Toàn bộ test H2, `Sprint1PostgresTest` trên PostgreSQL cô lập (`2/2 pass`), `FixtureSmokeIT` trên Testcontainers PostgreSQL (`-Ppostgres-it`, `10/10 pass`) và cổng độ bao phủ JaCoCo (**88.99%** ≥ 85%) đã pass đầy đủ (**174/174**); chỉ còn chờ bằng chứng GitHub Actions CI xanh khi mở PR.
2. **Xác nhận nghiệp vụ & quy trình review:** Cần Sơn xác nhận chính thức thứ tự kiểm tra trong `TC_APT_DT_07` (Issue `#17`), cùng với review chéo từ Sơn/Hoà và nghiệm thu nội bộ (`PM-03`).

## 10. Kết luận nghiệm thu

- [ ] #15: H2 smoke/fixture pass (13/13) + `FixtureSmokeIT` (`-Ppostgres-it`) pass (10/10), đã đóng gói `db/*.sql`; chờ CI GitHub Actions và review PR bởi Sơn/Hoà
- [ ] #16: 9 basis path + 9 ca biên pass cục bộ (21/21 + 7/7), V(G)=9 / short-circuit V(G)=11 đã đối chiếu, `authenticate()` đạt 100% line/branch; chờ CI GitHub Actions và review PR bởi Sơn/Hoà
- [ ] #17: 13 dòng bảng quyết định trong `ApartmentServiceTest` (26/26 pass) + `ApartmentControllerTest` (12/12 pass) đã chạy cục bộ; chờ Sơn xác nhận thứ tự nghiệp vụ chính thức cho `TC_APT_DT_07`, CI GitHub Actions và review PR bởi Sơn/Hoà
- [ ] #22: Đã pass cục bộ đầy đủ H2 + PostgreSQL cô lập (`HouseholdHeadWebTest` **23/23**, `ApartmentCreationTransactionTest` **5/5** gồm 3 ca rollback chủ hộ, `Sprint1PostgresTest` **2/2**); chờ CI GitHub Actions và review PR bởi Sơn/Hoà
- [ ] #18: Đã pass cục bộ `clean verify -Psprint1-quality -Ppostgres-it` (`SecurityControllerTest` **28/28**, Controller/MockMvc **68/68**, JaCoCo đạt **88.99%** ≥ 85%); chờ CI GitHub Actions và review PR bởi Sơn/Hoà
- [x] Coverage ≥ 85% (cục bộ): **88.99%** line gộp Service + Controller (`889/999`, `target/site/jacoco/jacoco.csv`)
- [x] Không còn test fail / skipped không có lý do (cục bộ): **174/174** pass (`164` Surefire gồm `Sprint1PostgresTest` **2/2** + `10` Failsafe `FixtureSmokeIT`); lưu ý khi chạy không bật `BLUEMOON_PG_TEST_URL` thì `Sprint1PostgresTest` skip có chủ đích theo rào chắn an toàn
- Chữ ký: QA … | Nghiệm thu: …
