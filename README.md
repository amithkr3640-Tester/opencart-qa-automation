# OpenCart 4.x E2E & Performance QA Automation Framework

End-to-end QA automation project built for **OpenCart `4.1.0.4`** covering **Login (`REQ-01`)**, **Registration (`REQ-02`)**, **Add to Cart (`REQ-03`)**, **Checkout (`REQ-04`)**, **Cash on Delivery Payment (`REQ-05`)**, **Orders (`REQ-06`)**, and **k6 Load Testing (`NFR-01`)**.

---

## Tech Stack
- **Language & Build:** Java 21, Maven (`maven-compiler-plugin`, `maven-surefire-plugin`)
- **UI Automation:** Selenium WebDriver `4.27.0` (Selenium Manager, Page Object Model, explicit `WebDriverWait` only)
- **Test Runner & Data:** TestNG `7.10.2`, Jackson `2.18.2` (JSON `@DataProvider`)
- **Reporting & Evidence:** ExtentReports `5.1.2` (`SparkReporter`) + automatic PNG screenshots on failure
- **Performance Testing:** Grafana `k6` (`2.4.0`) with custom per-step `Trend` metrics

---

## Project Structure

```text
opencart-qa-automation/
├── .gitignore
├── pom.xml
├── testng.xml
├── docs/
│   ├── BUG-OC-001.md                  # Logged Eco Tax defect + evidence link
│   ├── DEFECT_REPORT_TEMPLATE.md      # Reusable defect report template
│   ├── RTM.md                         # Requirements Traceability Matrix
│   ├── TEST_CASES.md                  # Test scenarios & cases matching final code
│   ├── TEST_SUMMARY_REPORT.md         # Summary template + Selenium & k6 results
│   └── evidence/
│       └── BUG-OC-001_cart_eco_tax_mismatch.png
├── performance/
│   └── opencart-load-test.js          # k6 smoke & 10->20 VU load test script
└── src/
    └── test/
        ├── java/com/opencart/qa/
        │   ├── config/ConfigManager.java
        │   ├── drivers/DriverFactory.java
        │   ├── listeners/TestListener.java
        │   ├── pages/
        │   │   ├── AccountPage.java
        │   │   ├── BasePage.java
        │   │   ├── CartPage.java
        │   │   ├── CheckoutPage.java
        │   │   ├── EditAccountPage.java
        │   │   ├── HomePage.java
        │   │   ├── LoginPage.java
        │   │   ├── OrderHistoryPage.java
        │   │   ├── OrderInfoPage.java
        │   │   ├── ProductPage.java
        │   │   ├── RegisterPage.java
        │   │   └── SearchPage.java
        │   ├── tests/
        │   │   ├── AddToCartTests.java
        │   │   ├── BaseTest.java
        │   │   ├── CheckoutTests.java
        │   │   ├── LoginTests.java
        │   │   ├── OrderTests.java
        │   │   └── RegistrationTests.java
        │   └── utils/
        │       ├── ExtentReportManager.java
        │       ├── JsonDataReader.java
        │       └── ScreenshotUtil.java
        └── resources/
            ├── config.properties
            ├── config.local.properties.example
            └── testdata/
                ├── cart-quantity-data.json
                ├── login-data.json
                └── registration-data.json
```

---

## Setup Steps

### 1. Local Server Setup (XAMPP + PHP 8.5 + OpenCart `4.1.0.4`)
1. **Install XAMPP (with PHP 8.5 + MariaDB/MySQL):**
   - Open the **XAMPP Control Panel** and start **Apache** and **MySQL**.
   - Verify `http://localhost/dashboard/` loads.
2. **Enable Required PHP Extensions in `php.ini`:**
   - Stop **Apache** in XAMPP Control Panel, open **Config → PHP (`php.ini`)**, and uncomment:
     - `extension=zip` *(required by OpenCart Pre-Installation)*
     - `extension=gd` *(required for image handling)*
   - Save `php.ini` and start **Apache** again.
3. **Install OpenCart `4.1.0.4`:**
   - Download `opencart-4.1.0.4.zip` from the official `opencart/opencart` GitHub Releases page and extract it.
   - Copy the contents of the `upload/` directory into your Apache web root under `opencart/` (e.g., `<xampp-htdocs>/opencart/`, so `index.php` sits directly inside `opencart/`).
   - Rename `config-dist.php` → `config.php` and `admin/config-dist.php` → `admin/config.php`.
   - Open `http://localhost/phpmyadmin` and create an empty database named `opencart`.
   - Open `http://localhost/opencart` and complete the web installer (`MySQLi`, host `localhost`, username `root`, empty password, database `opencart`, prefix `oc_`, plus your chosen admin credentials).
   - Delete the `install/` directory inside `<xampp-htdocs>/opencart/` once installation finishes.

### 2. Automation Tooling Prerequisites
- **Java 21 (JDK)** and **Apache Maven 3.9+**
- **Google Chrome** (or Microsoft Edge / Firefox)
- **Grafana k6 `2.4.0+`** (for performance tests)

### 3. Changed Store Settings (Test Preconditions)
Configure these store settings in OpenCart Admin (`System → Settings → Edit → Option` and `Extensions`) before running the full suite:

| Setting (`oc_setting`) | Value Used | Purpose |
| :--- | :---: | :--- |
| `config_checkout_id` | `2` (`Terms & Conditions`) | Enables Checkout Terms checkbox for `TC-PAY-03` |
| `config_login_attempts` | `1000` | Prevents brute-force lockout (`5` default) across repeated automated negative runs (`TC-LOG-04`) |
| `config_password_length` | `6` | Matches verified `6–40` password boundaries (`TC-REG-04`, `TC-REG-05`) |
| `payment_cod_status` | `1` | Enables Cash on Delivery (`cod.cod`) for `REQ-04` / `REQ-05` |
| `shipping_flat_status` | `1` | Enables Flat Rate Shipping for `REQ-04` |
| `config_checkout_guest` | `1` | Enables Guest Checkout (`TC-CHK-02`) |
| `config_order_status_id` / `payment_cod_order_status_id` | `1` (`Pending`) | Verifies initial COD order status (`TC-ORD-01`) |
| `config_stock_checkout` | `0` | Blocks checkout when cart quantity exceeds available stock (`TC-CART-06`) |

> **Security Note:** Never commit real passwords. Keep `test.user.email` and `test.user.password` blank in `src/test/resources/config.properties`, or copy `src/test/resources/config.local.properties.example` to `src/test/resources/config.local.properties` (gitignored). When left blank, tests register disposable dummy users at runtime.

---

## Run Commands

### Selenium Functional Suite
Run with defaults (`http://localhost/opencart`, headless Chrome):
```bash
mvn clean test
```

Override base URL, browser, or headless mode via Maven CLI:
```bash
mvn clean test -Dbase.url=http://localhost/opencart -Dbrowser=chrome -Dheadless=false
```

Generated reports & artifacts:
- **Extent HTML Report:** `target/reports/extent-report.html`
- **Failure Screenshots:** `target/screenshots/*.png`
- **Surefire Reports:** `target/surefire-reports/`

### k6 Performance Tests
Run the 1-user smoke test (`3` iterations):
```bash
k6 run -e BASE_URL=http://localhost/opencart -e TEST_MODE=smoke performance/opencart-load-test.js
```

Run the `10 → 20` VU load test (`65s` across 4 stages; order placement is **off by default**):
```bash
k6 run -e BASE_URL=http://localhost/opencart -e TEST_MODE=load performance/opencart-load-test.js
```

Optional: include COD order placement in k6 (`INCLUDE_ORDER=true` — mutates DB orders/stock):
```bash
k6 run -e BASE_URL=http://localhost/opencart -e TEST_MODE=load -e INCLUDE_ORDER=true performance/opencart-load-test.js
```

---

## Documentation & Latest Execution Snapshot

- **Test Cases:** [docs/TEST_CASES.md](docs/TEST_CASES.md)
- **Traceability Matrix:** [docs/RTM.md](docs/RTM.md)
- **Defect Report Template:** [docs/DEFECT_REPORT_TEMPLATE.md](docs/DEFECT_REPORT_TEMPLATE.md)
- **Logged Defect (`BUG-OC-001`):** [docs/BUG-OC-001.md](docs/BUG-OC-001.md) *(with screenshot in [docs/evidence/BUG-OC-001_cart_eco_tax_mismatch.png](docs/evidence/BUG-OC-001_cart_eco_tax_mismatch.png))*
- **Test Summary Report:** [docs/TEST_SUMMARY_REPORT.md](docs/TEST_SUMMARY_REPORT.md)

### Snapshot
- **Selenium (`mvn clean test`):** **`36` executions — `35` passed, `1` failed** (`TC-CART-04` intentionally left failing on `BUG-OC-001`: *"Cart grand total charges fixed Eco Tax once, not per unit"* under the per-unit Eco Tax assumption).
- **k6 Performance (`performance/opencart-load-test.js`):** `1`-VU smoke passed (`48/48` checks, `0.00%` failures, `p(95) = 1.33s` within the assumed `2000 ms` target). All three `10 → 20` VU load runs had `0.00%` HTTP failures and missed the assumed `p(95) < 2000 ms` target (`5.38s`, `6.91s`, `5.88s`), with several individual flow steps slow.

---

## Known Limitations
1. **Live Order Stock Decrement:** `CheckoutTests` (`TC-CHK-01`, `TC-CHK-02`) and `OrderTests` (`TC-ORD-01..03`) place real COD orders on `iPhone`, decrementing its stock in `oc_product`. `AddToCartTests` uses `MacBook` (`test.product.stock=929`), whose `shipping = 0` flag keeps Checkout tests isolated on `iPhone`.
2. **Stock Boundary Dependency:** `TC-CART-05` and `TC-CART-06` rely on `test.product.stock` matching the database quantity of `test.product.name` and `config_stock_checkout = 0`.
3. **Login Attempt Counter:** Repeatedly executing `TC-LOG-04` (blank email) against OpenCart's default `config_login_attempts = 5` triggers a 1-hour IP/email lockout in `oc_customer_login` unless `config_login_attempts` is raised locally.
4. **Open Defect Behavior:** `TC-CART-04` remains failing while `BUG-OC-001` is open under the per-unit Eco Tax assumption.
5. **Localhost Guard in k6:** `opencart-load-test.js` refuses to run against non-localhost URLs to prevent unintended load against external hosts.

## Out-of-Scope Items
- **External Payment Gateways (`REQ-05 AC 5.2`):** Live card processors, Stripe, and PayPal integrations are excluded; only **Cash on Delivery (`cod.cod`)** is automated.
- **Admin Order Fulfillment (`REQ-06 US 6.2`):** Admin back-office order management/fulfillment is excluded; `OrderTests` covers storefront customer Order History, Order Details, `Pending` status verification, and access control.
- **Registration `Telephone` Field:** Omitted by default in OpenCart `4.1.0.4` (`config_telephone_display` disabled).
- **Password Recovery (`Forgot Password`):** Not covered in the project Acceptance Criteria.
- **Public Demo Execution (`demo.opencart.com`):** Excluded from automated Selenium/k6 execution due to anti-bot verification gates; automation targets the configurable local OpenCart instance.
