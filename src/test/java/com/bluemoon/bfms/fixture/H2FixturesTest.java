package com.bluemoon.bfms.fixture;

import static com.bluemoon.bfms.fixture.TestConstants.AREA_TYPICAL;
import static com.bluemoon.bfms.fixture.TestConstants.DEMO_PASSWORD;
import static com.bluemoon.bfms.fixture.TestConstants.FLOOR_MAX;
import static com.bluemoon.bfms.fixture.TestConstants.FLOOR_MIN;
import static com.bluemoon.bfms.fixture.TestConstants.uniqueRoom;
import static org.assertj.core.api.Assertions.assertThat;

import com.bluemoon.bfms.BaseTest;
import com.bluemoon.bfms.model.Apartment;
import com.bluemoon.bfms.model.ApartmentStatus;
import com.bluemoon.bfms.model.ApartmentType;
import com.bluemoon.bfms.model.HouseholdStatus;
import com.bluemoon.bfms.model.RelationshipWithHead;
import com.bluemoon.bfms.model.ResidenceStatus;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.model.UserRole;
import com.bluemoon.bfms.repository.ApartmentRepository;
import com.bluemoon.bfms.repository.HouseholdRepository;
import com.bluemoon.bfms.repository.ResidentRepository;
import com.bluemoon.bfms.repository.UserRepository;
import com.bluemoon.bfms.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Smoke test cho fixture H2 (QA-01): chỉ chứng minh fixture lưu và đọc lại được
 * qua repository trên H2. Không thay cho kiểm thử schema/trigger PostgreSQL.
 */
class H2FixturesTest extends BaseTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ApartmentRepository apartmentRepository;
    @Autowired
    private HouseholdRepository householdRepository;
    @Autowired
    private ResidentRepository residentRepository;
    @Autowired
    private AuthService authService;

    @Test
    @DisplayName("admin(): lưu User ROLE_ADMIN đang hoạt động, liên kết Person, mật khẩu là hash BCrypt")
    void adminIsPersistedWithEncodedPassword() {
        User admin = fixtures.admin();

        User loaded = userRepository.findByUsername(admin.getUsername()).orElseThrow();
        assertThat(loaded.getRole()).isEqualTo(UserRole.ROLE_ADMIN);
        assertThat(loaded.isActive()).isTrue();
        assertThat(loaded.getPerson().getId()).isNotNull();
        assertThat(loaded.getPasswordHash()).isNotEqualTo(DEMO_PASSWORD);
        assertThat(new BCryptPasswordEncoder(10).matches(DEMO_PASSWORD, loaded.getPasswordHash())).isTrue();
    }

    @Test
    @DisplayName("admin() từ H2Fixtures đăng nhập thành công qua AuthService trên H2")
    void adminFixtureWorksWithAuthServiceOnH2() {
        User admin = fixtures.admin();

        var result = authService.authenticate(admin.getUsername(), DEMO_PASSWORD, "127.0.0.1");

        assertThat(result.status()).isEqualTo(AuthService.LoginStatus.SUCCESS);
        assertThat(result.userId()).isEqualTo(admin.getId());
        assertThat(result.role()).isEqualTo(UserRole.ROLE_ADMIN);
    }

    @Test
    @DisplayName("account(..., active=false): tài khoản bị vô hiệu hóa")
    void inactiveAccountIsSupported() {
        User user = fixtures.account("inactive.fixture", UserRole.ROLE_CASHIER, false);

        assertThat(userRepository.findByUsername("inactive.fixture").orElseThrow().isActive()).isFalse();
        assertThat(user.getRole()).isEqualTo(UserRole.ROLE_CASHIER);
    }

    @Test
    @DisplayName("Gọi admin() hai lần: username và Person khác nhau, không đụng unique")
    void valuesAreUniqueAcrossCalls() {
        User first = fixtures.admin();
        User second = fixtures.admin();

        assertThat(first.getUsername()).isNotEqualTo(second.getUsername());
        assertThat(first.getPerson().getNationalId()).isNotEqualTo(second.getPerson().getNationalId());
    }

    @Test
    @DisplayName("apartment(): căn mặc định hợp lệ, VACANT")
    void defaultApartmentIsValid() {
        Apartment saved = fixtures.apartment();

        Apartment loaded = apartmentRepository.findByRoomNumber(saved.getRoomNumber()).orElseThrow();
        assertThat(loaded.getFloorNumber()).isEqualTo(5);
        assertThat(loaded.getAreaSqm()).isEqualByComparingTo(AREA_TYPICAL);
        assertThat(loaded.getApartmentType()).isEqualTo(ApartmentType.RESIDENTIAL);
        assertThat(loaded.getStatus()).isEqualTo(ApartmentStatus.VACANT);
    }

    @ParameterizedTest(name = "tầng biên {0} tạo được")
    @ValueSource(ints = { FLOOR_MIN, FLOOR_MAX })
    @DisplayName("apartment(...): tạo được căn ở tầng 1 và tầng 30")
    void boundaryFloorsCanBeCreated(int floor) {
        Apartment saved = fixtures.apartment(floor);

        assertThat(apartmentRepository.findByFloorNumber(floor)).extracting(Apartment::getId)
                .contains(saved.getId());
        assertThat(saved.getFloorNumber()).isEqualTo(floor);
        assertThat(saved.getAreaSqm()).isEqualByComparingTo(AREA_TYPICAL);
        assertThat(saved.getStatus()).isEqualTo(ApartmentStatus.VACANT);
    }

    @Test
    @DisplayName("apartment(...): loại và tầng độc lập (Penthouse tầng 1, Kiot tầng 30)")
    void typeIsIndependentOfFloor() {
        Apartment penthouseLow = fixtures.apartment(uniqueRoom(), FLOOR_MIN, AREA_TYPICAL,
                ApartmentType.PENTHOUSE, ApartmentStatus.OCCUPIED);
        Apartment kioskHigh = fixtures.apartment(uniqueRoom(), FLOOR_MAX, AREA_TYPICAL,
                ApartmentType.KIOT, ApartmentStatus.VACANT);

        assertThat(apartmentRepository.findById(penthouseLow.getId()).orElseThrow().getStatus())
                .isEqualTo(ApartmentStatus.OCCUPIED);
        assertThat(apartmentRepository.findById(kioskHigh.getId()).orElseThrow().getApartmentType())
                .isEqualTo(ApartmentType.KIOT);
    }

    @Test
    @DisplayName("occupiedHousehold(): căn OCCUPIED, hộ ACTIVE, chủ hộ HEAD/THUONG_TRU")
    void occupiedHouseholdIsConsistent() {
        H2Fixtures.OccupiedHousehold data = fixtures.occupiedHousehold();

        assertThat(data.apartment().getStatus()).isEqualTo(ApartmentStatus.OCCUPIED);
        var household = householdRepository
                .findByApartmentIdAndStatus(data.apartment().getId(), HouseholdStatus.ACTIVE).orElseThrow();
        assertThat(household.getHeadPerson().getId()).isEqualTo(data.head().getId());

        var resident = residentRepository.findByPersonId(data.head().getId()).orElseThrow();
        assertThat(resident.getRelationshipWithHead()).isEqualTo(RelationshipWithHead.HEAD);
        assertThat(resident.getResidenceStatus()).isEqualTo(ResidenceStatus.THUONG_TRU);
        assertThat(resident.getStartDate()).isNull();
        assertThat(resident.getEndDate()).isNull();
    }
}
