import http from 'k6/http';
import { check, sleep } from 'k6';
import { htmlReport } from 'https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js';

export const options = {
    stages: [
        { duration: '1m', target: 50 },
        { duration: '4m', target: 50 },
        { duration: '30s', target: 0 },
    ],
    thresholds: {
        http_req_duration: ['p(95)<3000', 'avg<1500'],
        http_req_failed: ['rate<0.10'],
    },
};

const BASE_URL = 'https://opensource-demo.orangehrmlive.com';

export default function () {
    // Step 1: Login
    const loginPayload = {
        username: 'Admin',
        password: 'admin123',
    };

    const loginRes = http.post(
        `${BASE_URL}/web/index.php/auth/validate`,
        loginPayload,
        { redirects: 5 }
    );

    check(loginRes, {
        'login status is 200 or 302': (r) => r.status === 200 || r.status === 302,
        'login has session cookie': (r) => r.cookies['orangehrm'] !== undefined || r.cookies['PHPSESSID'] !== undefined,
    });

    sleep(1);

    // Step 2: Access Dashboard
    const dashboardRes = http.get(`${BASE_URL}/web/index.php/dashboard/index`);

    check(dashboardRes, {
        'dashboard status is 200': (r) => r.status === 200,
    });

    sleep(1);

    // Step 3: Logout
    const logoutRes = http.get(`${BASE_URL}/web/index.php/auth/logout`);

    check(logoutRes, {
        'logout status is 200 or 302': (r) => r.status === 200 || r.status === 302,
    });

    // Think time
    sleep(3);
}

export function handleSummary(data) {
    return {
        'performance/reports/summary.html': htmlReport(data),
    };
}
