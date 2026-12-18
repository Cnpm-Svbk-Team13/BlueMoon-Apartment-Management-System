package com.bluemoon.bfms.service;

import com.bluemoon.bfms.dto.ResidenceStatusChangeForm;
import com.bluemoon.bfms.dto.ResidentFilterForm;
import com.bluemoon.bfms.dto.ResidentForm;
import com.bluemoon.bfms.dto.ResidentSummaryView;
import com.bluemoon.bfms.exception.DuplicateNationalIdException;
import com.bluemoon.bfms.exception.ResidentNotFoundException;
import com.bluemoon.bfms.model.AgeGroup;
import com.bluemoon.bfms.model.AuditLog;
import com.bluemoon.bfms.model.Household;
import com.bluemoon.bfms.model.HouseholdStatus;
import com.bluemoon.bfms.model.Person;
import com.bluemoon.bfms.model.RelationshipWithHead;
import com.bluemoon.bfms.model.ResidenceStatus;
import com.bluemoon.bfms.model.Resident;
import com.bluemoon.bfms.model.User;
import com.bluemoon.bfms.repository.AuditLogRepository;
import com.bluemoon.bfms.repository.HouseholdRepository;
import com.bluemoon.bfms.repository.HouseholdWriteLock;
import com.bluemoon.bfms.repository.PersonRepository;
import com.bluemoon.bfms.repository.ResidentDocumentRepository;
import com.bluemoon.bfms.repository.ResidentRepository;
import com.bluemoon.bfms.repository.UserRepository;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Điều phối quản lý nhân khẩu, chặn trùng CCCD toàn cục và biến động cư trú
 * theo US-002, US-003 và Luật Cư trú 2020.
 *
 * <p>Mọi thao tác ghi đều chạy trong {@code @Transactional} với mức cô lập
 * {@code READ_COMMITTED} và lấy khóa {@link HouseholdWriteLock} để đồng bộ với
 * các trigger kiểm tra bất biến dưới PostgreSQL.</p>
 */
@Service
public class ResidentService {
    private static final ZoneId VIETNAM_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final ResidentRepository residents;
    private final ResidentDocumentRepository documents;
    private final PersonRepository persons;
    private final HouseholdRepository households;
    private final UserRepository users;
    private final AuditLogRepository audits;
    private final HouseholdWriteLock writeLock;
    private final Validator validator;
    private final Clock clock;

    /**
     * Constructor Spring sử dụng với múi giờ Việt Nam để tính nhóm tuổi nhất quán.
     */
    @Autowired
    public ResidentService(
            ResidentRepository residents,
            ResidentDocumentRepository documents,
            PersonRepository persons,
            HouseholdRepository households,
            UserRepository users,
            AuditLogRepository audits,
            HouseholdWriteLock writeLock,
            Validator validator) {
        this(residents, documents, persons, households, users, audits, writeLock, validator,
                Clock.system(VIETNAM_ZONE));
    }

    /** Constructor package-private cho phép truyền {@link Clock} cố định trong unit test. */
    ResidentService(
            ResidentRepository residents,
            ResidentDocumentRepository documents,
            PersonRepository persons,
            HouseholdRepository households,
            UserRepository users,
            AuditLogRepository audits,
            HouseholdWriteLock writeLock,
            Validator validator,
            Clock clock) {
        this.residents = residents;
        this.documents = documents;
        this.persons = persons;
        this.households = households;
        this.users = users;
        this.audits = audits;
        this.writeLock = writeLock;
        this.validator = validator;
        this.clock = clock;
    }

    /**
     * Tra cứu và lọc danh sách nhân khẩu theo khoảng tầng, mã căn, trạng thái cư trú và từ khóa.
     *
     * @param filter tiêu chí lọc tùy chọn (có thể {@code null} để lấy toàn bộ)
     * @return danh sách nhân khẩu kèm nhóm tuổi và số lượng tệp đính kèm
     * @throws IllegalArgumentException nếu khoảng tầng không hợp lệ
     */
    @Transactional(readOnly = true)
    public List<ResidentSummaryView> getResidents(ResidentFilterForm filter) {
        ResidentFilterForm criteria = filter == null ? new ResidentFilterForm() : filter;
        Integer minFloor = criteria.getMinFloor();
        Integer maxFloor = criteria.getMaxFloor();
        if (minFloor != null && maxFloor != null && minFloor > maxFloor) {
            throw new IllegalArgumentException("Tầng bắt đầu không được lớn hơn tầng kết thúc.");
        }
        String roomNumber = criteria.getRoomNumber() == null
                ? null
                : criteria.getRoomNumber().strip().toUpperCase(Locale.ROOT);
        String keywordPattern = criteria.getKeyword() == null
                ? null
                : "%" + criteria.getKeyword().strip().toLowerCase(Locale.ROOT) + "%";

        List<Resident> matched = residents.searchResidents(
                minFloor, maxFloor, roomNumber, criteria.getResidenceStatus(), keywordPattern);
        return toSummaryViews(matched);
    }

    /**
     * Lấy danh sách nhân khẩu thuộc hộ đang hoạt động của một căn hộ.
     *
     * @param apartmentId ID căn hộ
     * @return danh sách nhân khẩu trong hộ, hoặc danh sách rỗng nếu căn hộ chưa có hộ ACTIVE
     * @throws IllegalArgumentException nếu {@code apartmentId} không hợp lệ
     */
    @Transactional(readOnly = true)
    public List<ResidentSummaryView> getResidentsByApartment(Long apartmentId) {
        if (apartmentId == null || apartmentId <= 0) {
            throw new IllegalArgumentException("Mã căn hộ không hợp lệ.");
        }
        Household activeHousehold = households.findByApartmentIdAndStatus(apartmentId, HouseholdStatus.ACTIVE)
                .orElse(null);
        if (activeHousehold == null) {
            return List.of();
        }
        return toSummaryViews(residents.findAllByHouseholdIdOrderByIdAsc(activeHousehold.getId()));
    }

    /**
     * Lấy thông tin chi tiết một nhân khẩu theo ID.
     *
     * @param residentId ID nhân khẩu
     * @return dữ liệu tóm tắt đầy đủ của nhân khẩu
     * @throws ResidentNotFoundException nếu không tìm thấy nhân khẩu
     */
    @Transactional(readOnly = true)
    public ResidentSummaryView getResidentById(Long residentId) {
        if (residentId == null || residentId <= 0) {
            throw new ResidentNotFoundException();
        }
        Resident resident = residents.findByIdWithDetails(residentId)
                .orElseThrow(ResidentNotFoundException::new);
        long docCount = documents.countByResidentId(resident.getId());
        return toSummaryView(resident, docCount);
    }

    /**
     * Tạo DTO chỉnh sửa từ hồ sơ nhân khẩu hiện có.
     *
     * @param residentId ID nhân khẩu
     * @return form đã điền dữ liệu hiện tại
     * @throws ResidentNotFoundException nếu không tìm thấy nhân khẩu
     */
    @Transactional(readOnly = true)
    public ResidentForm getResidentFormForEdit(Long residentId) {
        ResidentSummaryView resident = getResidentById(residentId);
        ResidentForm form = new ResidentForm();
        form.setApartmentId(resident.apartmentId());
        form.setFullName(resident.fullName());
        form.setNationalId(resident.nationalId());
        form.setNationalIdIssueDate(resident.nationalIdIssueDate());
        form.setNationalIdIssuePlace(resident.nationalIdIssuePlace());
        form.setPhone(resident.phone());
        form.setEmail(resident.email());
        form.setDateOfBirth(resident.dateOfBirth());
        form.setGender(resident.gender());
        form.setRelationshipWithHead(resident.relationshipWithHead());
        form.setResidenceStatus(resident.residenceStatus());
        form.setStartDate(resident.startDate());
        form.setEndDate(resident.endDate());
        form.setNotes(resident.notes());
        return form;
    }

    /**
     * Thêm mới nhân khẩu vào hộ đang hoạt động của căn hộ và kiểm tra trùng CCCD toàn cục.
     *
     * @param form thông tin nhân khẩu đã nhập từ biểu mẫu
     * @param actorId ID tài khoản thực hiện thao tác
     * @param ipAddress địa chỉ IP client tùy chọn
     * @return hồ sơ nhân khẩu vừa được tạo
     * @throws DuplicateNationalIdException nếu CCCD đã gắn với hộ/nhân khẩu khác
     * @throws IllegalArgumentException nếu dữ liệu, hộ ACTIVE hoặc quan hệ chủ hộ không hợp lệ
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    public ResidentSummaryView createResident(ResidentForm form, Long actorId, String ipAddress) {
        validateResidentForm(form, actorId, ipAddress);
        writeLock.acquire();

        Household household = households.findByApartmentIdAndStatus(form.getApartmentId(), HouseholdStatus.ACTIVE)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Căn hộ chưa có hộ gia đình hoạt động. Vui lòng gán chủ hộ trước."));

        String nationalId = normalizeOptional(form.getNationalId());
        String fullName = form.getFullName().strip();
        String phone = normalizeOptional(form.getPhone());
        String email = normalizeEmail(form.getEmail());
        String issuePlace = normalizeOptional(form.getNationalIdIssuePlace());
        String notes = normalizeOptional(form.getNotes());
        ResidenceDates dates = normalizeResidenceDates(
                form.getResidenceStatus(), form.getStartDate(), form.getEndDate());

        Person person = resolvePersonForCreate(
                household, nationalId, fullName, phone, email, form, issuePlace);

        Resident saved = residents.save(new Resident(
                person,
                household,
                form.getRelationshipWithHead(),
                form.getResidenceStatus(),
                dates.startDate(),
                dates.endDate(),
                notes));

        recordAudit(actorId, "CREATE_RESIDENT", saved.getId(),
                "Thêm nhân khẩu " + person.getFullName() + " vào căn hộ "
                        + household.getApartment().getRoomNumber(),
                ipAddress);
        return toSummaryView(saved, 0L);
    }

    /**
     * Cập nhật thông tin nhân khẩu hiện có, giữ nguyên các bất biến CCCD, chủ hộ và tài khoản.
     *
     * @param residentId ID nhân khẩu cần sửa
     * @param form thông tin mới của nhân khẩu
     * @param actorId ID tài khoản thực hiện thao tác
     * @param ipAddress địa chỉ IP client tùy chọn
     * @return hồ sơ nhân khẩu sau khi cập nhật
     * @throws ResidentNotFoundException nếu không tìm thấy nhân khẩu
     * @throws DuplicateNationalIdException nếu CCCD mới bị trùng với người khác
     * @throws IllegalArgumentException nếu vi phạm ràng buộc chủ hộ, tài khoản hoặc ngày cư trú
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    public ResidentSummaryView updateResident(
            Long residentId, ResidentForm form, Long actorId, String ipAddress) {
        validateResidentForm(form, actorId, ipAddress);
        if (residentId == null || residentId <= 0) {
            throw new ResidentNotFoundException();
        }
        writeLock.acquire();

        Resident resident = residents.findByIdWithDetails(residentId)
                .orElseThrow(ResidentNotFoundException::new);
        Household household = resident.getHousehold();
        if (form.getApartmentId() != null
                && !Objects.equals(household.getApartment().getId(), form.getApartmentId())) {
            throw new IllegalArgumentException(
                    "Không thể đổi căn hộ trực tiếp trên hồ sơ nhân khẩu đang cư trú.");
        }

        Person person = resident.getPerson();
        validateHeadRelationship(household, person.getId(), form.getRelationshipWithHead());

        String nationalId = normalizeOptional(form.getNationalId());
        String fullName = form.getFullName().strip();
        String phone = normalizeOptional(form.getPhone());
        String email = normalizeEmail(form.getEmail());
        String issuePlace = normalizeOptional(form.getNationalIdIssuePlace());
        String notes = normalizeOptional(form.getNotes());
        ResidenceDates dates = normalizeResidenceDates(
                form.getResidenceStatus(), form.getStartDate(), form.getEndDate());

        validateAccountAndHeadRequiredFields(person, nationalId, phone, email);
        if (nationalId != null) {
            assertNationalIdAvailableForPerson(nationalId, person.getId());
        }

        person.updatePersonalDetails(
                fullName,
                nationalId,
                phone,
                email,
                form.getDateOfBirth(),
                form.getGender(),
                form.getNationalIdIssueDate(),
                issuePlace);

        resident.changeRelationship(form.getRelationshipWithHead());
        ResidenceStatus previousStatus = resident.getResidenceStatus();
        resident.changeResidence(form.getResidenceStatus(), dates.startDate(), dates.endDate());
        resident.updateNotes(notes);

        recordAudit(actorId, "UPDATE_RESIDENT", resident.getId(),
                "Cập nhật nhân khẩu " + person.getFullName() + " tại căn hộ "
                        + household.getApartment().getRoomNumber(),
                ipAddress);
        if (previousStatus != resident.getResidenceStatus()) {
            recordResidenceStatusChange(resident, previousStatus, dates, actorId, ipAddress);
        }
        long docCount = documents.countByResidentId(resident.getId());
        return toSummaryView(resident, docCount);
    }

    /**
     * Cập nhật trạng thái và khoảng thời gian cư trú theo Luật Cư trú 2020 (US-003).
     *
     * <p>Chuyển sang {@code THUONG_TRU} tự động xóa {@code startDate} và {@code endDate};
     * {@code TAM_TRU}/{@code TAM_VANG} bắt buộc có ngày hợp lệ và được ghi nhận vào {@link AuditLog}.</p>
     *
     * @param residentId ID nhân khẩu cần chuyển trạng thái
     * @param form trạng thái mới và khoảng thời gian hiệu lực
     * @param actorId ID tài khoản thực hiện thao tác
     * @param ipAddress địa chỉ IP client tùy chọn
     * @return hồ sơ nhân khẩu sau khi đổi trạng thái
     * @throws ResidentNotFoundException nếu không tìm thấy nhân khẩu
     * @throws IllegalArgumentException nếu trạng thái hoặc khoảng ngày không hợp lệ
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    public ResidentSummaryView changeResidenceStatus(
            Long residentId, ResidenceStatusChangeForm form, Long actorId, String ipAddress) {
        if (form == null || !validator.validate(form).isEmpty()) {
            throw new IllegalArgumentException("Thông tin thay đổi trạng thái cư trú không hợp lệ.");
        }
        validateAuditContext(actorId, ipAddress);
        if (residentId == null || residentId <= 0) {
            throw new ResidentNotFoundException();
        }
        writeLock.acquire();

        Resident resident = residents.findByIdWithDetails(residentId)
                .orElseThrow(ResidentNotFoundException::new);

        ResidenceStatus previousStatus = resident.getResidenceStatus();
        ResidenceDates dates = normalizeResidenceDates(
                form.getResidenceStatus(), form.getStartDate(), form.getEndDate());
        resident.changeResidence(form.getResidenceStatus(), dates.startDate(), dates.endDate());
        String notes = normalizeOptional(form.getNotes());
        if (notes != null) {
            resident.updateNotes(notes);
        }

        recordResidenceStatusChange(resident, previousStatus, dates, actorId, ipAddress);

        long docCount = documents.countByResidentId(resident.getId());
        return toSummaryView(resident, docCount);
    }

    private Person resolvePersonForCreate(
            Household household,
            String nationalId,
            String fullName,
            String phone,
            String email,
            ResidentForm form,
            String issuePlace) {
        if (nationalId != null) {
            residents.findByPersonNationalId(nationalId).ifPresent(existing -> {
                String roomNumber = existing.getHousehold().getApartment().getRoomNumber();
                if (Objects.equals(existing.getHousehold().getId(), household.getId())) {
                    throw new DuplicateNationalIdException(
                            "Nhân khẩu có số CCCD " + nationalId + " đã tồn tại trong hộ.", roomNumber);
                }
                throw new DuplicateNationalIdException(
                        "Số CCCD " + nationalId + " đã được đăng ký cư trú tại căn hộ " + roomNumber + ".",
                        roomNumber);
            });

            Person existingPerson = persons.findByNationalId(nationalId).orElse(null);
            if (existingPerson != null) {
                validateHeadRelationship(household, existingPerson.getId(), form.getRelationshipWithHead());
                String effectivePhone = phone != null ? phone : existingPerson.getPhone();
                String effectiveEmail = email != null ? email : existingPerson.getEmail();
                validateAccountAndHeadRequiredFields(existingPerson, nationalId, effectivePhone, effectiveEmail);
                existingPerson.updatePersonalDetails(
                        fullName,
                        nationalId,
                        effectivePhone,
                        effectiveEmail,
                        form.getDateOfBirth(),
                        form.getGender(),
                        form.getNationalIdIssueDate(),
                        issuePlace);
                return existingPerson;
            }
        }

        if (form.getRelationshipWithHead() == RelationshipWithHead.HEAD) {
            throw new IllegalArgumentException(
                    "Không thể thêm nhân khẩu mới với quan hệ Chủ hộ; vui lòng dùng chức năng gán/thay chủ hộ.");
        }
        Person created = new Person(fullName, nationalId, phone, email);
        created.updatePersonalDetails(
                fullName,
                nationalId,
                phone,
                email,
                form.getDateOfBirth(),
                form.getGender(),
                form.getNationalIdIssueDate(),
                issuePlace);
        return persons.save(created);
    }

    private void validateResidentForm(ResidentForm form, Long actorId, String ipAddress) {
        if (form == null || !validator.validate(form).isEmpty()) {
            throw new IllegalArgumentException("Thông tin nhân khẩu chưa hợp lệ. Vui lòng kiểm tra lại.");
        }
        validateAuditContext(actorId, ipAddress);
    }

    private void validateAuditContext(Long actorId, String ipAddress) {
        if (actorId == null || actorId <= 0 || (ipAddress != null && ipAddress.length() > 50)) {
            throw new IllegalArgumentException("Thông tin người thao tác hoặc IP không hợp lệ.");
        }
    }

    private void validateHeadRelationship(
            Household household, Long personId, RelationshipWithHead relationship) {
        boolean isCurrentHead = Objects.equals(personId, household.getHeadPerson().getId());
        if (isCurrentHead && relationship != RelationshipWithHead.HEAD) {
            throw new IllegalArgumentException(
                    "Người đang là chủ hộ phải giữ quan hệ Chủ hộ; hãy thay chủ hộ trước nếu muốn đổi quan hệ.");
        }
        if (!isCurrentHead && relationship == RelationshipWithHead.HEAD) {
            throw new IllegalArgumentException(
                    "Không thể gán quan hệ Chủ hộ cho thành viên khác; vui lòng dùng chức năng thay chủ hộ.");
        }
    }

    private void validateAccountAndHeadRequiredFields(
            Person person, String nationalId, String phone, String email) {
        boolean isAnyHead = !households.findAllByHeadPersonIdOrderById(person.getId()).isEmpty();
        if (isAnyHead && (nationalId == null || phone == null)) {
            throw new IllegalArgumentException("Chủ hộ bắt buộc phải có đầy đủ CCCD và số điện thoại.");
        }
        boolean hasAccount = users.existsByPerson_Id(person.getId());
        if (hasAccount) {
            if (phone == null || email == null) {
                throw new IllegalArgumentException(
                        "Người dùng đang gắn tài khoản hệ thống bắt buộc phải có email và số điện thoại.");
            }
            if (!email.equalsIgnoreCase(person.getEmail()) && users.existsByPerson_EmailIgnoreCase(email)) {
                throw new IllegalArgumentException("Email đã thuộc về một tài khoản khác.");
            }
        }
    }

    private void assertNationalIdAvailableForPerson(String nationalId, Long currentPersonId) {
        persons.findByNationalId(nationalId).ifPresent(other -> {
            if (!Objects.equals(other.getId(), currentPersonId)) {
                String conflictRoom = residents.findByPersonId(other.getId())
                        .map(r -> r.getHousehold().getApartment().getRoomNumber())
                        .orElse(null);
                if (conflictRoom != null) {
                    throw new DuplicateNationalIdException(
                            "Số CCCD " + nationalId + " đã được đăng ký cư trú tại căn hộ " + conflictRoom + ".",
                            conflictRoom);
                }
                throw new DuplicateNationalIdException(
                        "Số CCCD " + nationalId + " đã thuộc về một hồ sơ khác trong hệ thống.");
            }
        });
    }

    private ResidenceDates normalizeResidenceDates(
            ResidenceStatus status, LocalDate startDate, LocalDate endDate) {
        if (status == null) {
            throw new IllegalArgumentException("Trạng thái cư trú không được để trống.");
        }
        if (status == ResidenceStatus.THUONG_TRU) {
            return new ResidenceDates(null, null);
        }
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "Tạm trú hoặc Tạm vắng bắt buộc nhập từ ngày đến ngày hợp lệ.");
        }
        return new ResidenceDates(startDate, endDate);
    }

    private List<ResidentSummaryView> toSummaryViews(List<Resident> residentList) {
        if (residentList.isEmpty()) {
            return List.of();
        }
        List<Long> ids = residentList.stream().map(Resident::getId).toList();
        Map<Long, Long> docCounts = new HashMap<>();
        for (Object[] row : documents.countByResidentIdIn(ids)) {
            docCounts.put((Long) row[0], (Long) row[1]);
        }
        return residentList.stream()
                .map(r -> toSummaryView(r, docCounts.getOrDefault(r.getId(), 0L)))
                .toList();
    }

    private ResidentSummaryView toSummaryView(Resident resident, long documentCount) {
        Person person = resident.getPerson();
        Household household = resident.getHousehold();
        LocalDate today = LocalDate.now(clock);
        return new ResidentSummaryView(
                resident.getId(),
                person.getId(),
                household.getId(),
                household.getApartment().getId(),
                household.getApartment().getRoomNumber(),
                household.getApartment().getFloorNumber(),
                person.getFullName(),
                person.getDateOfBirth(),
                AgeGroup.calculateAge(person.getDateOfBirth(), today),
                AgeGroup.from(person.getDateOfBirth(), today),
                person.getGender(),
                person.getNationalId(),
                person.getNationalIdIssueDate(),
                person.getNationalIdIssuePlace(),
                person.getPhone(),
                person.getEmail(),
                resident.getRelationshipWithHead(),
                resident.getResidenceStatus(),
                resident.getStartDate(),
                resident.getEndDate(),
                resident.getNotes(),
                documentCount);
    }

    private void recordResidenceStatusChange(
            Resident resident, ResidenceStatus previousStatus, ResidenceDates dates, Long actorId, String ipAddress) {
        String details = String.format(
                "Đổi trạng thái cư trú %s -> %s (%s) tại căn hộ %s",
                previousStatus,
                resident.getResidenceStatus(),
                formatDateWindow(dates),
                resident.getHousehold().getApartment().getRoomNumber());
        recordAudit(actorId, "CHANGE_RESIDENCE_STATUS", resident.getId(), details, ipAddress);
    }

    private void recordAudit(Long actorId, String action, Long entityId, String details, String ipAddress) {
        User actor = users.getReferenceById(actorId);
        audits.save(new AuditLog(actor, action, "Resident", entityId, details, ipAddress));
    }

    private static String formatDateWindow(ResidenceDates dates) {
        if (dates.startDate() == null && dates.endDate() == null) {
            return "Không giới hạn thời hạn";
        }
        return dates.startDate() + " -> " + dates.endDate();
    }

    private static String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    private static String normalizeEmail(String email) {
        return email == null || email.isBlank() ? null : email.strip().toLowerCase(Locale.ROOT);
    }

    private record ResidenceDates(LocalDate startDate, LocalDate endDate) {
    }
}
