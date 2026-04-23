# Bug Report — ParaBank Test Automation Framework

> **Project:** ParaBank Selenium Java Test Automation  
> **Author:** Jingling Jin — QA Engineer | SDET  
> **Repository:** https://github.com/ellen20/parabank-selenium-java  
> **Last Updated:** April 2026

---

## Bug Summary

| Bug ID | Severity | Title | Status | Discovered | Fixed |
|--------|----------|-------|--------|------------|-------|
| [BUG-001](#bug-001) | Medium | john only has 1 account — transfer tests flaky | ✅ Resolved | March 2026 | April 2026 |
| [BUG-002](#bug-002) | Low | No CSRF token on transfer form | ✅ Accepted | March 2026 | N/A |
| [BUG-003](#bug-003) | Critical | Authentication bypass — any credentials accepted | ✅ Fixed | March 2026 | April 2026 |
| [BUG-004](#bug-004) | High | Session not invalidated after logout | 🔄 Open | April 2026 | - |
| [BUG-005](#bug-005) | Medium | Transfer form accepts invalid and malicious amounts | 🔄 Open | April 2026 | - |

---

## BUG-001

**Title:** john only has 1 account — transfer tests flaky

**Severity:** Medium  
**Status:** ✅ Resolved  
**Discovered:** March 2026  
**Fixed:** April 2026 — john now has 12 accounts  
**Test File:** `TransferFundsTest.java`

### Description
The demo account `john` initially had only one bank account. ParaBank rejects transfers where the from and to accounts are the same, causing `testValidTransfer` to fail intermittently.

### Root Cause
Demo environment limitation — john's account was reset or initialized with only one account.

### Resolution
After multiple test runs, john accumulated 12 accounts in the demo environment. All transfer tests now pass reliably. No code change required.

---

## BUG-002

**Title:** No CSRF token on transfer form

**Severity:** Low  
**Status:** ✅ Accepted (Demo Limitation)  
**Discovered:** March 2026  
**Test File:** `TransferFundsSecurityTest.java` — `testCsrfProtection`

### Description
No CSRF token detected in the ParaBank transfer form page source. CSRF protection prevents unauthorized form submissions from malicious external websites.

### Expected Behavior
CSRF token present in all form submissions.

### Actual Behavior
No `_csrf`, `csrf_token`, or `csrfToken` found in page source.

### Resolution
Accepted as a known demo environment limitation. In a production banking application this would be **HIGH severity** requiring immediate remediation.

---

## BUG-003

**Title:** Authentication bypass — any credentials accepted

**Severity:** Critical  
**Status:** ✅ Fixed  
**Discovered:** March 2026  
**Fixed:** April 2026  
**Test File:** `LoginNegativeTest.java` — `testAuthenticationBypassBug`

### Description
ParaBank accepted **any** username and password combination, completely bypassing authentication. SQL injection, XSS payloads, and random credentials all granted full account access.

### Discovery Method
**Exploratory testing** — thinking like an attacker and testing with completely random credentials outside of standard test cases.

### Steps to Reproduce (Historical)
1. Go to https://parabank.parasoft.com
2. Enter any username: `randomuser123`
3. Enter any password: `randompass456`
4. Click Log In → User was logged in ❌

### Expected Behavior
Invalid credentials rejected with error message.

### Actual Behavior (Historical)
Any credentials granted full access to Accounts Overview.

### Impact
- Authentication completely bypassed
- Any person could access any account
- SQL injection and XSS attacks accepted
- In production: complete account takeover risk

### Fix Verification
`testAuthenticationBypassBug` now verifies the fix by attempting login with random credentials and asserting rejection. If this test FAILS — BUG-003 has returned.

### Lesson Learned
This demonstrates the critical value of exploratory testing. Standard scripted tests only verify valid login — they would never catch this vulnerability.

---

## BUG-004

**Title:** Session not invalidated after logout

**Severity:** High  
**Status:** 🔄 Open  
**Discovered:** April 2026  
**Test File:** `LoginSecurityTest.java` — `testBackButtonAfterLogout`

### Description
After logout, pressing the browser Back button restores the session and shows the Accounts Overview page. The session is not properly invalidated server-side on logout.

### Steps to Reproduce
1. Login as john/demo
2. Click Log Out
3. Press browser Back button
4. Accounts Overview page is displayed ❌

### Expected Behavior
Back button should redirect to login page. Session should be invalidated server-side.

### Actual Behavior
```
URL after back button:
https://parabank.parasoft.com/parabank/overview.htm
```
Full account access restored.

### Impact
Anyone can access an account after the user logs out at a shared or public computer.

### Proposed Fix
1. Implement server-side session invalidation on logout
2. Add `Cache-Control: no-store` headers to authenticated pages
3. Implement client-side session check on page load

---

## BUG-005

**Title:** Transfer form accepts invalid and malicious amounts

**Severity:** Medium  
**Status:** 🔄 Open  
**Discovered:** April 2026  
**Test Files:** `TransferFundsNegativeTest.java`, `TransferFundsSecurityTest.java`

### Description
The transfer amount field accepts invalid inputs including zero, negative numbers, letters, special characters, amounts exceeding balance, and security attack vectors including XSS and SQL injection — without any validation error.

### Steps to Reproduce
1. Login as john/demo
2. Navigate to Transfer Funds
3. Enter any of the following in amount field:
   - `0` → Transfer accepted ❌
   - `-100` → Transfer accepted ❌
   - `abc` → Transfer accepted ❌
   - `<script>alert('xss')</script>` → Transfer accepted ❌
   - `' OR '1'='1` → Transfer accepted ❌
4. Click Transfer
5. No validation error shown

### Expected Behavior
Invalid amounts rejected with clear error message. Attack vectors rejected and flagged.

### Actual Behavior
All inputs accepted without validation. No error message shown to user.

### Impact
- Users can submit meaningless transfers without feedback
- Attack vectors accepted in financial form field
- In production: potential for financial fraud or data injection

### Proposed Fix
1. Add client-side validation for numeric input only
2. Add server-side validation for amount range
3. Sanitize all input fields against injection attacks

---

## How These Bugs Were Found

| Bug | Discovery Method | Why It Matters |
|-----|-----------------|----------------|
| BUG-001 | Scripted test failure | Standard test execution caught environment issue |
| BUG-002 | Security checklist testing | Systematic security review of all form fields |
| BUG-003 | **Exploratory testing** | Thinking like an attacker — random credentials |
| BUG-004 | **Exploratory testing** | Testing session behavior after logout |
| BUG-005 | **Exploratory testing** | Testing ALL input fields for attack vectors |

> BUG-003, BUG-004, and BUG-005 were all discovered through **exploratory testing** — going beyond scripted test cases to think like an attacker. This demonstrates the critical value of exploratory testing in finding vulnerabilities that scripted tests miss.

---

## Bug Lifecycle

```
Discovery → Documentation → Reproduction →
Reporting → Fix → Verification → Closure
```

All bugs follow the standard defect lifecycle:
1. **Discovery** — Found during test execution or exploratory testing
2. **Documentation** — Reproduction steps, severity, and business impact recorded
3. **Reproduction** — Verified reproducible with automated test
4. **Reporting** — Added to BUGS.md with full details
5. **Fix** — Developer implements fix
6. **Verification** — Automated regression test verifies fix
7. **Closure** — Bug marked fixed, regression test monitors for recurrence