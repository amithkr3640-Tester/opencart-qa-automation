# Defect Report Template

Use this template when logging defects in JIRA (or GitHub Issues) per the Test Plan's Defect Reporting Procedure:

```markdown
### Defect ID: BUG-OC-XXX
- **Title:** <Short, specific summary of expected vs. actual behavior>
- **Module / Requirement ID:** <e.g., REQ-03 Add to Cart>
- **Test Case ID:** <e.g., TC-CART-04>
- **Severity:** <Blocker | Critical | Major | Minor | Trivial>
- **Priority:** <High | Medium | Low>
- **Status:** <Open | In Progress | Fixed | Retest | Closed>
- **Environment:** <App version, Web/DB stack, OS, Browser>
- **Assigned POC:** <Frontend | Backend | DevOps>

#### Assumptions & Preconditions
- <Any store settings, tax/stock config, or test preconditions required to reproduce>

#### Steps to Reproduce
1. <Step 1>
2. <Step 2>
3. <Step 3>

#### Expected Result
- <Behavior defined by Acceptance Criteria / verified rules>

#### Actual Result
- <Observed behavior, exact values, error messages>

#### Technical Notes / Code Reference (if investigated)
- `<relative-path>:<line-range>` — <Observed implementation detail>

#### Evidence / Attachments
- `<docs/evidence/BUG-OC-XXX_*.png or Extent report>`
```

---

## Logged Defects
- **`BUG-OC-001`:** [Cart grand total charges fixed Eco Tax once, not per unit](BUG-OC-001.md) *(with screenshot evidence in `docs/evidence/BUG-OC-001_cart_eco_tax_mismatch.png`)*
