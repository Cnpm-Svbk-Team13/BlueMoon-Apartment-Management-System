import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = 'http://127.0.0.1:8080';
const USERNAME = 'admin';
const PASSWORD = 'Password@123';

export const options = {
  scenarios: {
    // 1. Test giới hạn CPU (BCrypt khi đăng nhập)
    cpu_bcrypt_login: {
      executor: 'ramping-vus',
      exec: 'loginStress',
      startVUs: 0,
      stages: [
        { duration: '15s', target: 100 },
        { duration: '20s', target: 200 },
        { duration: '20s', target: 400 },
        { duration: '10s', target: 0 },
      ],
    },
    // 2. Test giới hạn DB Connection Pool (HikariCP) + Render Thymeleaf
    //db_heavy_read: {
    //  executor: 'ramping-vus',
    //  exec: 'browseApartments',
    //  startVUs: 0,
    //  stages: [
    //    { duration: '15s', target: 20 },
    //    { duration: '20s', target: 50 },
    //    { duration: '20s', target: 100 },
    //    { duration: '10s', target: 0 },
    //  ],
    //},
  },
  thresholds: {
    http_req_duration: ['p(95)<1000'], // 95% request < 1s
    http_req_failed: ['rate<0.05'],    // lỗi < 5%
  },
};

function getCsrfToken(html) {
  const match = html.match(/name="_csrf"\s+value="([^"]+)"/);
  return match ? match[1] : null;
}

function performLogin() {
  const loginPage = http.get(`${BASE_URL}/login`);
  const csrf = getCsrfToken(loginPage.body);

  if (!csrf) {
    return null;
  }

  return http.post(
    `${BASE_URL}/login`,
    {
      username: USERNAME,
      password: PASSWORD,
      _csrf: csrf,
    },
    { redirects: 0 } // Spring Security trả 302 khi login thành công
  );
}

// Kịch bản 1: Login liên tục để vắt CPU (BCrypt)
export function loginStress() {
  const res = performLogin();
  check(res, {
    'login ok (302)': (r) => r && r.status === 302,
  });
  sleep(0);
}

// Kịch bản 2: Giữ session và gọi danh sách căn hộ liên tục
export function browseApartments() {
  // Chỉ login 1 lần cho mỗi VU ở vòng lặp đầu
  if (__ITER === 0) {
    const loginRes = performLogin();
    check(loginRes, {
      'session login ok': (r) => r && r.status === 302,
    });
  }

  const res = http.get(`${BASE_URL}/admin/apartments`);
  check(res, {
    'apartments 200': (r) => r.status === 200,
  });
  sleep(0.1);
}