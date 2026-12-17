# Defect Report: `BUG-OC-001`

- **Defect ID:** `BUG-OC-001`
- **Title:** Cart grand total charges fixed Eco Tax once, not per unit
- **Module / Requirement ID:** `REQ-03` Add to Cart / Shopping Cart
- **Test Case ID:** `TC-CART-04` (`AddToCartTests.tcCart04_updateCartQuantityRecalculatesTotals`)
- **Severity:** Major / High
- **Priority:** High
- **Status:** Open *(automated assertion intentionally left failing while defect remains open)*
- **Environment:** OpenCart `4.1.0.4`, local Apache + MySQL + PHP `8.5`, headless Chrome
- **Assigned POC:** Backend

---

## Assumptions & Preconditions
- **Recorded Assumption:** `Eco Tax (-2.00)` (`type = 'F'`, rate `2.0000`) on `MacBook` (`product_id = 43`) is treated as a **per-unit** charge (`$2.00 × quantity`).
- Store setting `config_tax = 1` (Display Prices With Tax = `Yes`).
- Product `MacBook` (`product_id = 43`, base price `$500.00`, `tax_class_id = 9` `"Taxable Goods"`) has two tax rules in `oc_tax_rule` / `oc_tax_rate`:
  1. Priority `1`: `VAT (20%)`, `rate = 20.0000`, `type = 'P'`
  2. Priority `2`: `Eco Tax (-2.00)`, `rate = 2.0000`, `type = 'F'`

---

## Steps to Reproduce
1. Open the storefront (`index.php?route=common/home`) and search for `MacBook`.
2. Open the `MacBook` product page (`product_id=43`) and click **Add to Cart** with quantity `1`.
3. Open Shopping Cart (`index.php?route=checkout/cart`).
4. Change quantity to `3` and click **Update**.

---

## Expected Result
- Under the per-unit Eco Tax assumption, each unit price including tax is `$500.00 + $100.00 (VAT) + $2.00 (Eco Tax) = $602.00`.
- For quantity `3`:
  - `Sub-Total`: `$1,500.00`
  - **Cart row `Total`:** **`$1,806.00`**
  - **Cart `Grand Total`:** **`$1,806.00`** (`$1,500.00` Sub-Total + `$300.00` VAT + `$6.00` Eco Tax)

## Actual Result
- Cart row `Total` displays **`$1,806.00`**.
- Cart summary displays `Sub-Total: $1,500.00`, `Eco Tax (-2.00): $2.00`, `VAT (20%): $300.00`, and **`Total: $1,802.00`** (`$4.00` lower than the row total).
- Automated run failure output:
  ```text
  AssertionError: Cart Grand Total should match per-unit Eco Tax total ($1,806.00). expected [1806.00] but found [1802.00]
  ```

---

## Technical Notes / Code Reference
- `system/library/cart/cart.php` (`Cart::getTaxes()`, lines `480–484`):
  ```php
  if ($tax_rate['type'] == 'P') {
      $quantity = $product['quantity'];
  } else {
      $quantity = 1;
  }
  ```
  `Cart::getTaxes()` applies non-percentage (`type = 'F'`) taxes with `$quantity = 1` instead of `$product['quantity']`, charging `Eco Tax (-2.00)` once (`$2.00`) in order totals.
- Meanwhile, `catalog/model/checkout/cart.php` (line `84`) computes row `total_text` as `$this->tax->calculate($product['price'], ...) * $product['quantity']` (`$602.00 × 3 = $1,806.00`), producing inconsistent totals on the same cart page.

---

## Evidence

![BUG-OC-001 Cart Eco Tax Mismatch](evidence/BUG-OC-001_cart_eco_tax_mismatch.png)

- Screenshot path: `docs/evidence/BUG-OC-001_cart_eco_tax_mismatch.png`
