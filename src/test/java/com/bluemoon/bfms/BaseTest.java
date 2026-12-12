package com.bluemoon.bfms;

import com.bluemoon.bfms.fixture.H2Fixtures;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/***
 * Lớp cơ sở cho test CẦN Spring context (repository thật trên H2, MockMvc).
 * Mỗi test tự rollback nhờ @Transactional nên dữ liệu không rò rỉ giữa các
 * test.
 *
 * Có sẵn field {@link #fixtures} để tạo dữ liệu mẫu qua repository/entity,
 * ví dụ {@code fixtures.admin()} hoặc {@code fixtures.apartment()}, và
 * {@link #mockMvc} để kiểm thử Controller qua MVC.
 * {@code @Import} đăng ký H2Fixtures thành bean của test context (không cần
 * thêm @Component vào code ứng dụng). Fixture PostgreSQL/Testcontainers
 * (JdbcFixtures, PgContainers) là hệ thống riêng, không đi qua lớp này.
 ***/

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@Import(H2Fixtures.class)
public abstract class BaseTest {

    /** Fixture H2 dùng chung cho test Service và Controller. */
    @Autowired
    protected H2Fixtures fixtures;

    /** MockMvc dùng chung cho test Controller trên H2 test context. */
    @Autowired
    protected MockMvc mockMvc;
}