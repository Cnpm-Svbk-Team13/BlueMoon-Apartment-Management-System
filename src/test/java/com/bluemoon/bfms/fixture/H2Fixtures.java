package com.bluemoon.bfms.fixture;

import static com.bluemoon.bfms.fixture.TestConstants.AREA_TYPICAL;
import static com.bluemoon.bfms.fixture.TestConstants.DEMO_PASSWORD;
import static com.bluemoon.bfms.fixture.TestConstants.uniqueEmail;
import static com.bluemoon.bfms.fixture.TestConstants.uniqueNationalId;
import static com.bluemoon.bfms.fixture.TestConstants.uniquePhone;
import static com.bluemoon.bfms.fixture.TestConstants.uniqueRegistrationCode;
import static com.bluemoon.bfms.fixture.TestConstants.uniqueRoom;
import static com.bluemoon.bfms.fixture.TestConstants.uniqueUsername;

import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentStatus;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.Gender;
import com.bluemoon.bfms.model.Household;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.model.RelationshipWithHead;
import com.bluemoon.bfms.model.ResidenceStatus;
import com.bluemoon.bfms.model.Resident;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.model.UserRole;
import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.HouseholdRepository;
import com.bluemoon.bfms.repository.PersonRepository;
import com.bluemoon.bfms.repository.ResidentRepository;
import com.bluemoon.bfms.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Fixture cho test chạy trên <b>H2 in-memory</b> (profile {@code test}).
 *
 * <p><b>Cách dùng:</b> mọi test kế thừa {@code BaseTest} đều có sẵn field
 * {@code fixtures}. Ví dụ trong test Service hoặc Controller:</p>
 *
 * <pre>{@code
 * User admin = fixtures.admin();
 * Apartment penthouse = fixtures.apartment(uniqueRoom(), 30, AREA_TYPICAL,
 *         ApartmentType.PENTHOUSE, ApartmentStatus.VACANT);
 * }</pre>
 *
 * <p><b>Quan hệ với OOP/SQL (Bridge Rule):</b> mỗi phương thức tạo một đối
 * tượng entity rồi gọi {@code saveAndFlush(...)}. Việc đó tương đương câu lệnh
 * {@code INSERT INTO ...} được gửi tới H2 ngay lập tức (flush), nên lỗi ràng
 * buộc xuất hiện đúng dòng gọi fixture. Thứ tự tạo
 * {@code Person → Apartment → Household → Resident} chính là thứ tự INSERT để
 * không vi phạm khóa ngoại (FK).</p>
 *
 * <p><b>Giới hạn quan trọng:</b></p>
 * <ul>
 *   <li>Dữ liệu nằm trong transaction của {@code BaseTest}
 *       ({@code @Transactional}), tức là {@code BEGIN} đầu test và
 *       {@code ROLLBACK} cuối test, nên không rò rỉ giữa các test.</li>
 *   <li>Vì chưa {@code COMMIT}, thread khác (test đa luồng, ví dụ QA-05) sẽ
 *       <b>không</b> thấy dữ liệu này. {@code MockMvc} chạy cùng thread nên vẫn
 *       thấy.</li>
 *   <li>H2 ở đây do Hibernate tạo bảng từ entity ({@code ddl-auto}); trigger và
 *       CHECK của PostgreSQL không có. Kiểm thử DDL/trigger/quyền dùng
 *       {@code JdbcFixtures} + Testcontainers, không dùng lớp này.</li>
 * </ul>
 *
 * <p>Mọi giá trị định danh (CCCD, SĐT, email, mã phòng, username, mã hộ) được
 * sinh bởi {@link TestConstants} nên duy nhất và không phụ thuộc thứ tự chạy
 * test. Không có dữ liệu cư dân thật.</p>
 */
public class H2Fixtures {

    /** Ngày chuyển vào mặc định của hộ mẫu (dữ liệu giả). */
    private static final LocalDate MOVED_IN = LocalDate.of(2026, 10, 1);

    /** Bộ dữ liệu của một căn có người ở, trả về từ {@link #occupiedHousehold()}. */
    public record OccupiedHousehold(Apartment apartment, Person head, Household household,
            Resident headResident) {
    }

    private final PersonRepository personRepository;
    private final UserRepository userRepository;
    private final ApartmentRepository apartmentRepository;
    private final HouseholdRepository householdRepository;
    private final ResidentRepository residentRepository;

    /** BCrypt cost 10, cùng cấu hình mà AuthService/UserService dùng. */
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);

    /**
     * Hash của {@code DEMO_PASSWORD}, tính một lần vì BCrypt cố ý chậm (~100 ms).
     * Dùng chung salt cho mọi tài khoản test là chấp nhận được với dữ liệu giả.
     */
    private final String demoPasswordHash;

    /**
     * Spring tiêm các repository (constructor injection), giống cách một Service
     * nhận Repository trong ứng dụng.
     *
     * @param personRepository truy cập bảng {@code persons}
     * @param userRepository truy cập bảng {@code users}
     * @param apartmentRepository truy cập bảng {@code apartments}
     * @param householdRepository truy cập bảng {@code households}
     * @param residentRepository truy cập bảng {@code residents}
     * @param jdbcTemplate dùng để đăng ký alias {@code PG_ADVISORY_XACT_LOCK} trên H2
     */
    public H2Fixtures(PersonRepository personRepository, UserRepository userRepository,
            ApartmentRepository apartmentRepository, HouseholdRepository householdRepository,
            ResidentRepository residentRepository, JdbcTemplate jdbcTemplate) {
        this.personRepository = personRepository;
        this.userRepository = userRepository;
        this.apartmentRepository = apartmentRepository;
        this.householdRepository = householdRepository;
        this.residentRepository = residentRepository;
        this.demoPasswordHash = passwordEncoder.encode(DEMO_PASSWORD);
        // Đăng ký hàm giả lập một lần ngoài transaction test để các Service dùng HouseholdWriteLock chạy được trên H2.
        jdbcTemplate.execute("""
                CREATE ALIAS IF NOT EXISTS PG_ADVISORY_XACT_LOCK
                AS 'void lock(int key1, int key2) {}'
                """);
    }

    // ---------- persons ----------

    /**
     * Lưu một người hợp lệ đầy đủ (CCCD 12 số, SĐT 10 số, email), đủ điều kiện làm
     * chủ hộ hoặc chủ tài khoản.
     *
     * @return Person đã lưu, có id
     */
    public Person person() {
        Person person = new Person("Người Test", uniqueNationalId(), uniquePhone(), uniqueEmail());
        person.updatePersonalDetails(person.getFullName(), person.getNationalId(), person.getPhone(),
                person.getEmail(), LocalDate.of(1990, 1, 1), Gender.MALE);
        return personRepository.saveAndFlush(person);
    }

    // ---------- users ----------

    /**
     * Tạo Person liên kết (quan hệ một-một, cột {@code users.person_id} duy nhất)
     * rồi tạo User với mật khẩu {@code DEMO_PASSWORD} đã băm BCrypt.
     *
     * @param username tên đăng nhập (chữ thường, không khoảng trắng)
     * @param role vai trò của tài khoản
     * @param active {@code false} để tạo tài khoản bị vô hiệu hóa
     * @return User đã lưu
     */
    public User account(String username, UserRole role, boolean active) {
        String normalizedUsername = username.strip().toLowerCase(Locale.ROOT);
        User user = new User(normalizedUsername, demoPasswordHash, person(), role);
        if (!active) {
            user.updateAccount(normalizedUsername, role, false);
        }
        return userRepository.saveAndFlush(user);
    }

    /**
     * Tài khoản {@code ROLE_ADMIN} đang hoạt động, username duy nhất, mật khẩu
     * {@code DEMO_PASSWORD}. Test đăng nhập dùng
     * {@code admin.getUsername()} và {@code TestConstants.DEMO_PASSWORD}.
     *
     * @return User admin đã lưu
     */
    public User admin() {
        return account(uniqueUsername(), UserRole.ROLE_ADMIN, true);
    }

    // ---------- apartments ----------

    /**
     * Lưu một mặt bằng tùy chỉnh. Fixture cố ý <b>không kiểm tra</b> giá trị để
     * test có thể tạo biên hợp lệ như tầng 1 và tầng 30 (loại mặt bằng độc lập với
     * tầng). Muốn thử giá trị sai, tạo bằng entity và gọi Service/validator thay vì
     * gọi hàm này.
     *
     * @param roomNumber mã phòng (duy nhất, tối đa 20 ký tự)
     * @param floor tầng, hợp lệ từ 1 đến 30
     * @param area diện tích thông thủy, lớn hơn 0, tối đa 2 chữ số thập phân
     * @param type loại mặt bằng
     * @param status trạng thái căn
     * @return Apartment đã lưu
     */
    public Apartment apartment(String roomNumber, int floor, BigDecimal area, ApartmentType type,
            ApartmentStatus status) {
        Apartment apartment = new Apartment(roomNumber, floor, area, type);
        apartment.updateDetails(roomNumber, floor, area, type, status, null);
        return apartmentRepository.saveAndFlush(apartment);
    }

    /**
     * Căn hộ hợp lệ tại một tầng chỉ định: mã duy nhất, 75.50 m², RESIDENTIAL, VACANT.
     *
     * @param floor tầng, hợp lệ từ 1 đến 30
     * @return Apartment đã lưu
     */
    public Apartment apartment(int floor) {
        return apartment(uniqueRoom(), floor, AREA_TYPICAL, ApartmentType.RESIDENTIAL,
                ApartmentStatus.VACANT);
    }

    /**
     * Căn hộ hợp lệ mặc định: mã duy nhất, tầng 5, 75.50 m², RESIDENTIAL, VACANT.
     *
     * @return Apartment đã lưu
     */
    public Apartment apartment() {
        return apartment(uniqueRoom(), 5, AREA_TYPICAL, ApartmentType.RESIDENTIAL,
                ApartmentStatus.VACANT);
    }

    // ---------- households / residents ----------

    /**
     * Lưu hộ ACTIVE cho căn đã có. Chưa có dòng {@code residents}; thêm bằng
     * {@link #resident(Household, Person, RelationshipWithHead, ResidenceStatus, LocalDate, LocalDate)}.
     *
     * @param apartment căn của hộ (hộ gắn cố định với một căn)
     * @param head chủ hộ
     * @return Household đã lưu
     */
    public Household household(Apartment apartment, Person head) {
        return householdRepository.saveAndFlush(
                new Household(apartment, head, uniqueRegistrationCode(), MOVED_IN));
    }

    /**
     * Lưu hồ sơ cư trú. Quy tắc từ entity: THUONG_TRU phải có ngày bắt đầu/kết thúc
     * là {@code null}; TAM_TRU và TAM_VANG bắt buộc có cả hai ngày, ngày kết thúc
     * không trước ngày bắt đầu. Mỗi người chỉ có một hồ sơ cư trú.
     *
     * @param household hộ chứa người này
     * @param person người cư trú
     * @param relationship quan hệ với chủ hộ
     * @param status trạng thái cư trú
     * @param start ngày bắt đầu hoặc {@code null}
     * @param end ngày kết thúc hoặc {@code null}
     * @return Resident đã lưu
     */
    public Resident resident(Household household, Person person, RelationshipWithHead relationship,
            ResidenceStatus status, LocalDate start, LocalDate end) {
        return residentRepository.saveAndFlush(
                new Resident(person, household, relationship, status, start, end, null));
    }

    /**
     * Căn OCCUPIED + hộ ACTIVE + chủ hộ (HEAD, THUONG_TRU).
     *
     * @return gói gồm căn, chủ hộ, hộ và hồ sơ cư trú của chủ hộ
     */
    public OccupiedHousehold occupiedHousehold() {
        Person head = person();
        Apartment apartment = apartment(uniqueRoom(), 5, AREA_TYPICAL, ApartmentType.RESIDENTIAL,
                ApartmentStatus.OCCUPIED);
        Household household = household(apartment, head);
        Resident headResident = resident(household, head, RelationshipWithHead.HEAD,
                ResidenceStatus.THUONG_TRU, null, null);
        return new OccupiedHousehold(apartment, head, household, headResident);
    }
}
