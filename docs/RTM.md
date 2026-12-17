# Requirements Traceability Matrix (RTM)

Bidirectional traceability mapping every requirement and acceptance criterion from the Requirements Document (`OpenCart Application - Project #1`) and Test Plan to the final implemented tests in `src/test/java/com/opencart/qa/tests/` and `performance/opencart-load-test.js`.

---

## Functional & Non-Functional Traceability

| Req ID & Module | Priority | Source Item (Acceptance Criterion / Scope) | Positive Test ID(s) | Negative Test ID(s) | Implemented Method(s) | Latest Execution Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **`REQ-01` Login** | High | **AC 1.1:** Access login page from homepage | `TC-LOG-01` | `TC-LOG-05` *(auth guard)* | `LoginTests.tcLog01`, `tcLog05` | **PASS** |
| **`REQ-01` Login** | High | **AC 1.2:** Enter credentials and click login | `TC-LOG-01` | `TC-LOG-02`, `TC-LOG-03`, `TC-LOG-04` | `LoginTests.tcLog01`, `tcLog02_04` (`3` JSON rows) | **PASS** *(precondition: `config_login_attempts=1000`)* |
| **`REQ-01` Login** | High | **AC 1.3:** Redirect to account dashboard on success | `TC-LOG-01` | `TC-LOG-02`..`05` | `LoginTests.tcLog01`..`05` | **PASS** |
| **`REQ-02` Registration** | High | **AC 2.1:** Access registration page from homepage | `TC-REG-01` | — *(N/A static link)* | `RegistrationTests.tcReg01` | **PASS** |
| **`REQ-02` Registration** | High | **AC 2.2:** Enter details (`name 1–32`, `password 6–40`) and register | `TC-REG-01`, `04` (`6`), `05` (`32`/`40`) | `TC-REG-02`, `03`, `04` (`5`), `05` (`33`/`41`), `06` | `RegistrationTests.tcReg01`..`06` | **PASS** *(Telephone omitted by default)* |
| **`REQ-02` Registration** | High | **AC 2.3:** Redirect to account dashboard on success | `TC-REG-01` | `TC-REG-02`, `03`, `06` | `RegistrationTests.tcReg01`..`06` | **PASS** |
| **`REQ-02` Registration** | Medium | **US 2.2 (Confirmed Scope):** Update account information | `TC-REG-07` | `TC-REG-08` | `RegistrationTests.tcReg07`, `tcReg08` | **PASS** |
| **`REQ-03` Add to Cart** | High | **Precondition (Confirmed Scope):** Search & open product page | `TC-CART-01` | `TC-CART-02` | `AddToCartTests.tcCart01`, `tcCart02` | **PASS** |
| **`REQ-03` Add to Cart** | High | **AC 3.1:** Click Add to Cart on product page | `TC-CART-01`, `03`, `05` | `TC-CART-06`..`09` | `AddToCartTests.tcCart01`, `03`, `05`..`09` | **PASS** |
| **`REQ-03` Add to Cart** | High | **AC 3.2:** Product is added to cart | `TC-CART-03`, `05` (`929`) | `TC-CART-06` (`930`), `07`..`09` | `AddToCartTests.tcCart03`, `05`..`09` | **PASS** *(assumes `config_stock_checkout=0`)* |
| **`REQ-03` Add to Cart** | High | **AC 3.3 & US 3.2:** View cart & manage contents | `TC-CART-03`, `04`, `05` | `TC-CART-06`, `10` | `tcCart03`, `05`, `06`, `10` (**PASS**); `tcCart04` (**FAIL**) | **1 FAIL (`BUG-OC-001`)** *(assumes per-unit Eco Tax)* |
| **`REQ-04` Checkout** | High | **AC 4.1:** Click Checkout from cart (Logged-in + Guest) | `TC-CHK-01`, `02` | `TC-CHK-05`, `TC-CART-06` | `CheckoutTests.tcChk01_tcPay01`, `tcChk02`, `tcChk05` | **PASS** |
| **`REQ-04` Checkout** | High | **AC 4.2:** Enter shipping and billing information | `TC-CHK-01`, `02` | `TC-CHK-03`, `04` | `CheckoutTests.tcChk01`..`04` | **PASS** *(uses `iPhone`, `shipping=1`)* |
| **`REQ-04` Checkout** | High | **AC 4.3:** Choose payment method & complete purchase | `TC-CHK-01`, `02`, `TC-PAY-01` | `TC-PAY-02`, `TC-PAY-03` | `CheckoutTests.tcChk01_tcPay01`, `tcChk02`, `tcPay02`, `tcPay03` | **PASS** *(Terms enabled: `config_checkout_id=2`)* |
| **`REQ-05` Payment Gateway** | High | **AC 5.1:** Choose supported payment method (COD) | `TC-PAY-01` | `TC-PAY-02` | `CheckoutTests.tcChk01_tcPay01`, `tcPay02` | **PASS** |
| **`REQ-05` Payment Gateway** | High | **AC 5.2:** Secure transmission to external payment gateway | — | — | — | **Out of Scope** *(COD only; external gateways excluded)* |
| **`REQ-05` Payment Gateway** | High | **AC 5.3:** Receive order/payment confirmation | `TC-PAY-01` | `TC-PAY-02`, `03` | `CheckoutTests.tcChk01_tcPay01`, `tcPay02`, `tcPay03` | **PASS** |
| **`REQ-06` Orders** | Medium | **AC 6.1:** Access order history from dashboard | `TC-ORD-01` | `TC-ORD-03`, `04` | `OrderTests.tcOrd01_02`, `tcOrd03`, `tcOrd04` | **PASS** |
| **`REQ-06` Orders** | Medium | **AC 6.2:** View past order details & `Pending` COD status | `TC-ORD-01`, `02` | `TC-ORD-03` *(cross-customer)* | `OrderTests.tcOrd01_02`, `tcOrd03` | **PASS** |
| **`REQ-06` Orders** | Medium | **US 6.2 (Platform):** Admin order fulfillment | — | — | — | **Out of Scope** *(No Admin AC in Requirements Doc)* |
| **`NFR-01` Performance** | High | **Test Plan Scope:** Load testing (`10 → 20` VUs, assumed `p(95) < 2000 ms`, `< 1%` failures) | `opencart-load-test.js` (`smoke` & `load`) | Threshold assertions (`http_req_duration`, `http_req_failed`, `checks`) | `performance/opencart-load-test.js` | **Smoke PASS (`1.33s`)**; **All 3 Load Runs MISSED `p(95) < 2000 ms`** (`5.38s`, `6.91s`, `5.88s`), `0.00%` HTTP failures |

---

## Summary & Flagged Items
- **Selenium Functional Suite:** `36` executions (`35` passed, `1` failed on `TC-CART-04` due to open defect `BUG-OC-001`, `0` skipped).
- **k6 Performance Suite:** `1`-VU smoke passed (`p(95) = 1.33s`); all three `10 → 20` VU load runs had `0.00%` HTTP failures and missed the assumed `p(95) < 2000 ms` target (`5.38s`, `6.91s`, `5.88s`) with several individual flow steps slow.
- **Explicitly Out of Scope:** External third-party payment gateways (`REQ-05 AC 5.2`), Admin back-office fulfillment (`REQ-06 US 6.2`), `Telephone` registration field (OpenCart `4.1.0.4` default omitted), `Forgot Password` (no AC), and public demo execution (`demo.opencart.com`).
