# Test Scenarios and Test Cases

This document reflects the finalized test suite implemented in `src/test/java/com/opencart/qa/tests/` for **OpenCart `4.1.0.4`**.

---

## Recorded Assumptions & Store Preconditions
1. **OpenCart Version & Registration Fields:** OpenCart `4.1.0.4` default fields (`First Name`, `Last Name`, `Email`, `Password`, `Privacy Policy` with `config_account_id = 3`). `Telephone` is omitted unless enabled. `Update Account Information` is covered under `REQ-02`.
2. **Verified Field Boundaries (`register.php` & `oc_setting`):**
   - `First Name` / `Last Name`: `1–32` characters (`0` and `33` invalid).
   - `Password`: `6–40` characters (`config_password_length = 6` in DB; `40` max in `register.php`; `5` and `41` invalid).
3. **Login Precondition:** `config_login_attempts = 1000` (raised locally so repeated automated invalid-login runs in `TC-LOG-04` receive `"No match"` instead of triggering the default `5`-attempt lockout).
4. **Catalog & Stock Assumptions (`AddToCartTests` vs. `CheckoutTests`):**
   - `AddToCartTests` uses `MacBook` (`product_id=43`, `test.product.stock=929`, `shipping=0`), assuming `config_stock_checkout = 0` for `stock` (`929`) vs. `stock + 1` (`930`) checks.
   - `TC-CART-04` assumes `Eco Tax (-2.00)` (`type='F'`) on `MacBook` is a **per-unit** charge, so quantity `3` totals `$1,806.00` in both the row total and grand total (`BUG-OC-001` tracks the `$1,802.00` grand total mismatch).
   - `CheckoutTests` and `OrderTests` use `iPhone` (`product_id=40`, `shipping=1`) so Shipping Address and Shipping Method sections are exercised.
5. **Checkout & Payment:** Both Logged-in (prioritized) and Guest checkout are covered. Only **Cash on Delivery (`cod.cod`, `payment_cod_status=1`)** is automated; external payment gateways are out of scope. Checkout Terms (`config_checkout_id = 2`, `Terms & Conditions`) is enabled for `TC-PAY-03`.
6. **Orders:** Initial COD order status matches `payment_cod_order_status_id = 1` / `config_order_status_id = 1` (`Pending`).

---

## Test Design Techniques Applied
- **Equivalence Partitioning (EP):** Valid/invalid login credentials, email formats, product search keywords (`iPhone` / `MacBook` vs. non-existent `zzznotfound999`), non-numeric cart quantity (`"abc"`).
- **Boundary Value Analysis (BVA):** Password length (`5`, `6`, `40`, `41`), First Name length (`0`, `1`, `32`, `33`), cart quantity (`0`, `-1`, `1`, `stock=929`, `stock+1=930`).
- **Decision Table Testing:** Registration form (`Valid Fields`, `Unique Email`, `Privacy Policy`), Checkout & COD (`Address`, `Shipping Method`, `COD Payment`, `Terms & Conditions`).
- **State Transition Testing:** `Logged Out ↔ Logged In`, `Empty Cart ↔ Populated Cart → COD Order Placed (Pending)`.

---

## Module 1: Login (`REQ-01` — `LoginTests.java`)

| ID | Method & Data | Technique | Steps | Test Data | Expected Result | Priority |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `TC-LOG-01` | `tcLog01_validLoginFromHomepage` | Use Case / EP | 1. Open homepage.<br>2. My Account → Login.<br>3. Enter valid credentials and submit. | Seeded dummy user email + valid dummy password | Authenticated and redirected to `route=account/account` dashboard. | High |
| `TC-LOG-02` | `tcLog02_04_invalidLoginScenarios` (`login-data.json`) | EP | 1. Open Login page.<br>2. Enter registered email + wrong password and submit. | Registered dummy email + `"WrongPassword999!"` | Warning containing `"No match"`; user remains on `route=account/login`. | High |
| `TC-LOG-03` | `tcLog02_04_invalidLoginScenarios` (`login-data.json`) | EP | 1. Open Login page.<br>2. Enter unregistered email + password and submit. | `unregistered_<ts>@example.com` + valid password | Warning containing `"No match"`; user remains on `route=account/login`. | High |
| `TC-LOG-04` | `tcLog02_04_invalidLoginScenarios` (`login-data.json`) | EP / Error Guessing | 1. Open Login page.<br>2. Submit blank email and password. | `email=""`, `password=""` | Warning containing `"No match"`; user remains on `route=account/login` *(requires `config_login_attempts` raised above `5` across repeated runs)*. | Medium |
| `TC-LOG-05` | `tcLog05_logoutProtectsAccountAndOrderRoutes` | State Transition | 1. Log in as valid user.<br>2. Click My Account → Logout.<br>3. Navigate to `route=account/order`. | Valid dummy user session | Redirected to `route=account/login`. | Medium |

---

## Module 2: Registration & Update Account (`REQ-02` — `RegistrationTests.java`)

| ID | Method & Data | Technique | Steps | Test Data | Expected Result | Priority |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `TC-REG-01` | `tcReg01_validRegistrationFromHomepage` | Decision Table (R1) | 1. Open homepage → My Account → Register.<br>2. Fill valid details, check Privacy Policy, submit. | `Alex`, `Tester`, `tc_reg01_<ts>@example.com`, dummy password, `agree=true` | Account created; lands on `route=account/success`. | High |
| `TC-REG-02` | `tcReg02_duplicateEmailRegistrationBlocked` | Decision Table (R2) / EP | 1. Register user and log out.<br>2. Attempt second registration with same email. | Duplicate dummy email | Validation error displayed; user stays on `route=account/register`. | High |
| `TC-REG-03` | `tcReg03_privacyPolicyUncheckedBlocked` | Decision Table (R3) | 1. Open Register page.<br>2. Fill valid data, leave Privacy Policy unchecked, submit. | Unique dummy email, `agree=false` | Privacy Policy warning displayed; stays on `route=account/register`. | High |
| `TC-REG-04` | `tcReg04_06_dataDrivenRegistrationValidation` (`registration-data.json`) | BVA (Min) | 1. Submit password of `5` chars.<br>2. Submit password of `6` chars with unique email. | `"abcde"` (`5`) vs. `"abcdef"` (`6`) | `5` chars fails validation; `6` chars succeeds (`config_password_length=6`). | High |
| `TC-REG-05` | `tcReg05_upperBoundaryValidation` | BVA (Max & Over-Max) | 1. Register with `32`-char First Name & `40`-char Password.<br>2. Attempt `33`-char First Name.<br>3. Attempt `41`-char Password. | `32`/`33` chars `'A'`; `40`/`41` chars `'P'` | `32`-char name + `40`-char password succeed; `33`-char name and `41`-char password fail validation and stay on Register page. | Medium |
| `TC-REG-06` | `tcReg04_06_dataDrivenRegistrationValidation` (`registration-data.json`) | EP / Decision Table (R4) | 1. Submit malformed email.<br>2. Submit blank required fields. | `"invalid-email-format"` and `""` | Validation error (HTML5 or server feedback) displayed; stays on Register page. | Medium |
| `TC-REG-07` | `tcReg07_updateAccountInformationPositive` | Use Case | 1. Register user and open Edit Account.<br>2. Update First Name & Last Name, submit, refresh. | `"Updated"`, `"QaUser"` | Success alert shown and updated names persist on reload. | Medium |
| `TC-REG-08` | `tcReg08_updateAccountInformationBlankFirstNameBlocked` | EP / Error Guessing | 1. Register user and open Edit Account.<br>2. Clear First Name and submit. | `firstName=""` | Validation error displayed; update blocked. | Medium |

---

## Module 3: Add to Cart — Search Precondition & Quantity Checks (`REQ-03` — `AddToCartTests.java`)

| ID | Method & Data | Technique | Steps | Test Data | Assumed Settings & Expected Result | Priority |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `TC-CART-01` | `tcCart01_searchExistingProductAndOpenDetailPage` | EP / Use Case | 1. Search `MacBook` from header.<br>2. Open product detail page. | `search="MacBook"` | Product appears in results; detail page shows title, price, and Add to Cart button. | High |
| `TC-CART-02` | `tcCart02_searchNonExistentProductShowsNoResults` | EP | 1. Search non-existent keyword. | `search="zzznotfound999"` | Displays *"There is no product that matches the search criteria."* | Low |
| `TC-CART-03` | `tcCart03_addProductWithMinQuantityOne` | State Transition / BVA | 1. Open `MacBook` with Qty `1`, click Add to Cart.<br>2. Open Shopping Cart. | `MacBook`, `Qty="1"` | Success alert + header `1 item`; Cart shows `MacBook` with Qty `1`. | High |
| `TC-CART-04` | `tcCart04_updateCartQuantityRecalculatesTotals` | State Transition / BVA | 1. Add `MacBook` Qty `1`.<br>2. Update Qty to `3` in Cart.<br>3. Check Sub-Total, Row Total, Grand Total. | `MacBook` (`$500.00` base, `20%` VAT, `$2.00` Eco Tax), `Qty="3"` | **Assumes per-unit Eco Tax:** Sub-Total `$1,500.00`, Row Total `$1,806.00`, Grand Total `$1,806.00`. *(Currently fails on Grand Total `$1,802.00` — logged as `BUG-OC-001`.)* | High |
| `TC-CART-05` | `tcCart05_cartAcceptsExactStockQuantity` | BVA (Max Stock) | 1. Add `MacBook` with `Qty = 929` (exact stock).<br>2. View Cart. | `Qty="929"` | **Assumes `config_stock_checkout=0` & stock=`929`.** Qty `929` accepted with no `***` marker and no stock alert. | High |
| `TC-CART-06` | `tcCart06_cartFlagsOverStockQuantityAndBlocksCheckout` | BVA (Over Stock) | 1. Add `MacBook` with `Qty = 930` (`stock + 1`).<br>2. View Cart and click Checkout. | `Qty="930"` | **Assumes `config_stock_checkout=0`.** Shows `***` marker and danger alert; Checkout redirects back to `route=checkout/cart`. | High |
| `TC-CART-07` | `tcCart07_09_edgeAndInvalidQuantityInputs` (`cart-quantity-data.json`) | BVA / Error Guessing | 1. Add `Qty = 2`.<br>2. Update Cart Qty to `"0"` and `"-1"`. | `"0"`, `"-1"` | Item cleared safely (`"Your shopping cart is empty!"`); no negative total. | Medium |
| `TC-CART-08` | `tcCart07_09_edgeAndInvalidQuantityInputs` (`cart-quantity-data.json`) | Error Guessing | 1. Add `Qty = 2`.<br>2. Update Cart Qty to `"1.5"`. | `"1.5"` | OpenCart `(int)` cast updates Qty to `1`; line total equals `1 × unit price` (no fractional billing). | Medium |
| `TC-CART-09` | `tcCart07_09_edgeAndInvalidQuantityInputs` (`cart-quantity-data.json`) | EP / Error Guessing | 1. Add `Qty = 2`.<br>2. Update Cart Qty to `"abc"`. | `"abc"` | `(int)"abc" = 0` clears item safely to empty cart without errors. | Medium |
| `TC-CART-10` | `tcCart10_removeItemTransitionsToEmptyCart` | State Transition | 1. Add `Qty = 1`.<br>2. Click Remove in Cart. | `MacBook` | Cart transitions to empty state (*"Your shopping cart is empty!"*). | High |

---

## Module 4 & 5: Checkout & Cash on Delivery Payment (`REQ-04`, `REQ-05` — `CheckoutTests.java`)

| ID | Method | Technique | Steps | Test Data | Expected Result | Priority |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `TC-CHK-01` / `TC-PAY-01` | `tcChk01_tcPay01_loggedInCheckoutWithCashOnDelivery` | Decision Table (R1) / Use Case | 1. Register user, add `iPhone` (`shipping=1`), open Checkout.<br>2. Save dummy shipping address, Flat Shipping, **Cash On Delivery**, check Terms, click Confirm Order. | Dummy US/Texas address, `cod.cod`, `agree=1` | Redirects to `route=checkout/success` and clears Cart. | High |
| `TC-CHK-02` | `tcChk02_guestCheckoutWithCashOnDelivery` | Use Case | 1. Add `iPhone` as guest, open Checkout.<br>2. Choose Guest Checkout, save dummy details/address, Flat Shipping, COD, Terms, Confirm Order. | `Sam Guest`, `guest_chk_<ts>@example.com`, dummy US/Texas address | Redirects to `route=checkout/success`. | Medium |
| `TC-CHK-03` | `tcChk03_missingShippingAddressBlocked` | Decision Table (R2) | 1. Open Checkout logged in with `iPhone`.<br>2. Submit blank Address 1, City, Postcode. | `address1=""`, `city=""`, `postcode=""` | Address errors shown; Confirm Order button remains disabled. | High |
| `TC-CHK-04` | `tcChk04_missingShippingMethodBlocked` | Decision Table (R3) | 1. Save valid shipping address.<br>2. Open Payment Methods without choosing Shipping Method. | Valid address, no shipping method | Shipping method required error displayed; Confirm Order remains disabled. | High |
| `TC-CHK-05` | `tcChk05_emptyCartRedirectsFromCheckoutToCart` | State Transition / Error Guessing | 1. Navigate directly to `route=checkout/checkout` with empty cart. | Empty cart | Redirects back to `route=checkout/cart`. | Medium |
| `TC-PAY-02` | `tcPay02_noPaymentMethodSelectedKeepsConfirmDisabled` | Decision Table (R4) | 1. Save valid shipping address and Shipping Method.<br>2. Do not select any Payment Method. | No payment method selected | Confirm Order button remains disabled. | High |
| `TC-PAY-03` | `tcPay03_checkoutTermsUncheckedBlocksConfirmation` | Decision Table (R5) | 1. Save address, Shipping Method, and COD.<br>2. Leave `#input-checkout-agree` unchecked. | `config_checkout_id=2`, `agree` unchecked | Terms checkbox visible & unchecked; Confirm Order button remains disabled. | Medium |

---

## Module 6: Orders (`REQ-06` — `OrderTests.java`)

| ID | Method | Technique | Steps | Test Data | Expected Result | Priority |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `TC-ORD-01` / `TC-ORD-02` | `tcOrd01_02_codOrderHistoryAndOrderDetailsVerified` | State Transition / Use Case | 1. Register fresh user and place COD order for `2 × iPhone`.<br>2. Open Order History.<br>3. Open Order Details. | `2 × iPhone`, COD | History shows numeric Order ID, `Pending` status, and matching Checkout total; Details matches Order ID, `Cash On Delivery`, Shipping Method, `iPhone`, Qty `2`, Grand Total, and `Pending` history. | High / Medium |
| `TC-ORD-03` | `tcOrd03_loggedOutAndCrossCustomerOrderAccessDenied` | Error Guessing / Security | 1. User A places order (`orderIdA`) and logs out.<br>2. Access `account/order` & `account/order.info` logged out.<br>3. Register User B and open `orderIdA` with User B's `customer_token`. | Logged-out session & independent User B session | Logged-out redirects to `route=account/login`; User B receives `#error-not-found` (*"The page you requested cannot be found"*). | Medium |
| `TC-ORD-04` | `tcOrd04_newCustomerHasEmptyOrderHistory` | State Transition | 1. Register brand-new user.<br>2. Open Order History before placing any order. | Fresh dummy user (`0` orders) | Shows `0` orders and *"You have not made any previous orders!"*. | Low |
