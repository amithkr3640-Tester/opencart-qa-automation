# Test Summary Report

## 1. Blank Test Summary Report Template

```markdown
### Test Cycle Summary
- **Project / Release:** <Project Name & Application Version>
- **Execution Date(s):** <YYYY-MM-DD>
- **Environment:** <Base URL, Browser(s), OS>
- **Test Scope:** <In-scope modules & test types>

### Execution Metrics
| Suite / Type | Total Executed | Passed | Failed | Skipped | Notes |
| :--- | :---: | :---: | :---: | :---: | :--- |
| Functional UI (Selenium) | | | | | |
| Performance (k6) | | | | | |

### Open Defects & Blockers
- <Defect ID, Severity, Summary, Impact on Exit Criteria>

### Assumptions & Out-of-Scope Items
- <Explicit assumptions and excluded flows>

### Exit Criteria Evaluation & Sign-Off
- **Recommendation:** <Pass / Conditional Pass / Fail>
- **Approvals:** <QA Lead / Product Owner / Client>
```

---

## 2. Executed Project Summary: OpenCart `4.1.0.4` E2E & Performance Testing

### 2.1 Functional UI Automation Summary (Selenium + TestNG)
- **Target:** Local OpenCart `4.1.0.4` (`http://localhost/opencart`)
- **Stack:** Java 21, Selenium `4.27.0`, TestNG `7.10.2`, Maven, Page Object Model, ExtentReports `5.1.2`
- **Command:** `mvn clean test`
- **Overall Result:** **`36` executions — `35` passed, `1` failed, `0` errors, `0` skipped**

| Module & Req ID | Test Class | Executed | Passed | Failed | Skipped | Status / Notes |
| :--- | :--- | :---: | :---: | :---: | :---: | :--- |
| **Registration (`REQ-02`)** | `RegistrationTests` (`TC-REG-01`..`08`) | `10` | `10` | `0` | `0` | **PASS** (includes verified `6–40` password & `1–32` name bounds with `33`-char negative check, and Update Account) |
| **Login (`REQ-01`)** | `LoginTests` (`TC-LOG-01`..`05`) | `5` | `5` | `0` | `0` | **PASS** (`config_login_attempts = 1000` precondition for repeated negative runs) |
| **Add to Cart (`REQ-03`)** | `AddToCartTests` (`TC-CART-01`..`10`) | `11` | `10` | `1` | `0` | **`1` FAIL (`TC-CART-04`):** OpenCart defect `BUG-OC-001` (`$1,806.00` expected vs. `$1,802.00` actual Grand Total) |
| **Checkout & COD (`REQ-04`, `REQ-05`)** | `CheckoutTests` (`TC-CHK-01`..`05`, `TC-PAY-01`..`03`) | `7` | `7` | `0` | `0` | **PASS** (Logged-in & Guest COD checkout, negative validations, and Checkout Terms `config_checkout_id = 2`) |
| **Orders (`REQ-06`)** | `OrderTests` (`TC-ORD-01`..`04`) | `3` | `3` | `0` | `0` | **PASS** (Order History, Order Details, `Pending` COD status, logged-out & cross-customer denial, empty history) |
| **Total** | **All Suites** | **`36`** | **`35`** | **`1`** | **`0`** | **1 open defect (`BUG-OC-001`)** |

---

### 2.2 Performance Testing Summary (Grafana k6 `v2.4.0`)
- **Script:** `performance/opencart-load-test.js`
- **Flows Covered:** Home → Search (`iPhone`) → Product (`product_id=40`) → Login (`login_token`, `OCSESSID`, `customer_token`) → Add to Cart → View Cart → Logout *(optional COD order placement disabled by default via `INCLUDE_ORDER`)*
- **Assumed Baseline Targets** *(no SLAs were defined in the Requirements Document)*:
  - `http_req_duration`: **`p(95) < 2000 ms`** (assumed target)
  - `http_req_failed`: **`rate < 1%`** (`< 0.01`)
  - `checks`: **`rate > 99%`**

#### Smoke Test (`TEST_MODE=smoke`, `1` VU, `3` iterations)
- **Checks:** `100.00%` (`48/48`) — **PASS**
- **HTTP Failures:** `0.00%` (`0/34`) — **PASS**
- **Response Time `p(95)`:** **`1.33s`** (`< 2000 ms` assumed target) — **PASS**

#### Load Tests (`TEST_MODE=load`, `10 → 20` VUs over 4 stages / `65s`)
All three load runs **missed the assumed `p(95) < 2000 ms` target** (thresholds were kept unchanged):

| Load Run | User Pool | Iterations | HTTP Reqs | `checks` | `http_req_failed` | Overall `p(95)` | Target (`p(95) < 2000 ms`) |
| :--- | :--- | :---: | :---: | :---: | :---: | :---: | :--- |
| **Run 0 (Initial Baseline)** | `5` shared accounts | `50` | `520` | `99.87%` (`799/800`, 1 add-to-cart check failed) | `0.00%` (`0/520`) | **`5.38s`** | **MISSED** |
| **Run 1 (Revised)** | `20` accounts (`1` per VU) | `44` | `520` | `100.00%` (`704/704`) | `0.00%` (`0/520`) | **`6.91s`** | **MISSED** |
| **Run 2 (Revised)** | `20` accounts (`1` per VU) | `51` | `590` | `100.00%` (`816/816`) | `0.00%` (`0/590`) | **`5.88s`** | **MISSED** |

#### Per-Step `p(95)` Latency Observations (Run 1 & Run 2)
Several steps exceeded the assumed `2000 ms` target during the `10 → 20` VU runs:

| Step Metric | Run 1 `p(95)` | Run 2 `p(95)` | Comparison to `2000 ms` Assumed Target |
| :--- | :---: | :---: | :--- |
| `step_04_login_post` | `8.75s` | `8.05s` | Slow (`> 2000 ms` in both runs) |
| `step_01_home` | `4.29s` | `3.09s` | Slow (`> 2000 ms` in both runs) |
| `step_06_view_cart` | `3.60s` | `3.05s` | Slow (`> 2000 ms` in both runs) |
| `step_03_product` | `2.96s` | `2.41s` | Slow (`> 2000 ms` in both runs) |
| `step_02_search` | `2.63s` | `2.50s` | Slow (`> 2000 ms` in both runs) |
| `step_04_account_get` | `2.20s` | `2.09s` | Slow (`> 2000 ms` in both runs) |
| `step_04_login_get` | `2.32s` | `1.89s` | Slow in Run 1 (`> 2000 ms`); `< 2000 ms` in Run 2 |
| `step_05_add_to_cart` | `512.75ms` | `439.15ms` | Within `2000 ms` in both runs (`0` check failures) |

---

### 2.3 Changed Store Settings (Test Preconditions)
- `config_checkout_id = 2` (`Terms & Conditions` enabled for `TC-PAY-03`)
- `config_login_attempts = 1000` (raised from default `5` for repeated automated negative login runs)
- `config_password_length = 6` (OpenCart `4.1.0.4` verified range `6–40`)
- `payment_cod_status = 1`, `shipping_flat_status = 1`, `config_checkout_guest = 1`, `config_order_status_id = 1` (`Pending`), `config_stock_checkout = 0`

### 2.4 Open Defects & Exit Recommendation
- **Open Defect:** `BUG-OC-001` (`Cart grand total charges fixed Eco Tax once, not per unit`) remains **Open** and causes `TC-CART-04` to fail (`35/36` Selenium executions passing).
- **Performance Target:** All three `10 → 20` VU k6 load runs missed the assumed `p(95) < 2000 ms` target (`5.38s`, `6.91s`, `5.88s`), with several individual steps slow, even though HTTP failures remained `0.00%`.
- **Recommendation:** Fix `BUG-OC-001` (or confirm store tax-calculation specification for fixed `type='F'` taxes) and investigate/tune the slow endpoints before release sign-off.
