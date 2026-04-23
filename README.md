# ParaBank Selenium Java Test Automation Framework

A comprehensive test automation framework for [ParaBank](https://parabank.parasoft.com) — a demo banking application. Built with Selenium WebDriver, Java, and TestNG following enterprise-grade design patterns.

---

## Tech Stack

| Tool | Version | Purpose |
|------|---------|---------|
| Java | 11+ | Primary language |
| Selenium WebDriver | 4.18.1 | Browser automation |
| TestNG | 7.9.0 | Test framework |
| REST Assured | 5.4.0 | API testing |
| Maven | 3.9+ | Build & dependency management |
| ExtentReports | 5.1.1 | HTML test reporting |
| ChromeDriver | Latest | Browser driver |

---

## Project Structure

```
src/
├── main/java/com/parabank/
│   ├── config/
│   │   └── ConfigManager.java        # Singleton config reader
│   ├── pages/
│   │   ├── BasePage.java             # Shared page helpers
│   │   ├── LoginPage.java            # Login page POM
│   │   ├── AccountOverviewPage.java  # Dashboard POM
│   │   ├── TransferFundsPage.java    # Transfer page POM
│   │   ├── OpenAccountPage.java      # Open account POM
│   │   └── RegistrationPage.java     # Registration POM
│   └── utils/
│       ├── DriverFactory.java        # WebDriver lifecycle
│       ├── RetryAnalyzer.java        # Flaky test retry (2x)
│       ├── ScreenshotUtils.java      # Failure screenshots
│       └── TestListener.java         # ExtentReports listener
│
└── test/java/com/parabank/
    ├── base/
    │   └── BaseTest.java             # Setup/teardown parent
    ├── ui/
    │   ├── LoginUITest.java          # Login page UI (6 tests)
    │   ├── LoginPositiveTest.java    # Valid login flows (3 tests)
    │   ├── LoginNegativeTest.java    # Invalid credentials (4 tests)
    │   ├── LoginSecurityTest.java    # Security attacks (3 tests)
    │   ├── TransferFundsTest.java    # Core transfer (7 tests)
    │   ├── TransferFundsNegativeTest.java    # Invalid amounts (6 tests)
    │   ├── TransferFundsConcurrencyTest.java # Concurrent transfers (4 tests)
    │   └── TransferFundsSecurityTest.java    # Transfer security (5 tests)
    └── api/
        └── AccountApiTest.java       # REST API tests (10 tests)
```

---

## Design Patterns

**Page Object Model (POM)** — each page has its own class with locators and actions, keeping test logic separate from UI interaction.

**Single Responsibility Principle** — each test class has one clear purpose. When a test fails, you immediately know which category of issue to investigate.

**ThreadLocal WebDriver** — each test thread gets its own browser instance, preventing interference in parallel execution.

**DataProvider Pattern** — test data separated from test logic, making it easy to add new scenarios with one line.

---

## Test Coverage

| Suite | Methods | Scenarios | Coverage |
|-------|---------|-----------|---------|
| LoginUITest | 6 | 6 | Page load, elements, navigation |
| LoginPositiveTest | 3 | 3 | Valid login, logout, re-login |
| LoginNegativeTest | 4 | 13 | Invalid credentials, boundary inputs, BUG-003 regression |
| LoginSecurityTest | 3 | 8 | SQL injection, XSS, session management |
| TransferFundsTest | 7 | 7 | Core transfer, UI, performance |
| TransferFundsNegativeTest | 6 | 24 | Invalid amounts, boundaries, decimals |
| TransferFundsConcurrencyTest | 4 | 4 | Sequential, concurrent, stress, double-click |
| TransferFundsSecurityTest | 5 | 5 | Attack vectors, session, CSRF, audit trail |
| AccountApiTest | 10 | 20 | REST endpoints, schema, auth, performance |
| **Total** | **48 methods** | **90 scenarios** | **100% pass rate** |

---

## Security Findings

| Bug | Severity | Description | Status |
|-----|----------|-------------|--------|
| BUG-003 | Critical | Authentication bypass — any credentials accepted | ✅ Fixed April 2026 |
| BUG-004 | High | Session not invalidated after logout | 🔄 Open |
| BUG-006 | High | API accessible without authentication — returns 200 | 🔄 Open |
| BUG-005 | Medium | Transfer form accepts invalid/malicious amounts | 🔄 Open |
| BUG-002 | Low | No CSRF token on transfer form | ✅ Accepted (demo) |

See [BUGS.md](BUGS.md) for full defect documentation.

---

## Quick Start

### Prerequisites
- Java 11+
- Maven 3.9+
- Chrome browser (latest)

### Clone and run
```bash
git clone https://github.com/ellen20/parabank-selenium-java.git
cd parabank-selenium-java
mvn test
```

### Run specific suite
```bash
# Login tests only
mvn test -Dtest=LoginUITest,LoginPositiveTest,LoginNegativeTest,LoginSecurityTest

# Transfer tests only
mvn test -Dtest=TransferFundsTest,TransferFundsNegativeTest

# Security tests only
mvn test -Dgroups=security

# Smoke tests only (fastest)
mvn test -Dgroups=smoke

# API tests only
mvn test -Dtest=AccountApiTest

# Headless mode (CI/CD)
mvn test -Dheadless=true
```

---

## Test Reports

After running tests, HTML reports are generated at:
```
test-output/ExtentReport.html
test-output/screenshots/        # Failure screenshots
```

---

## Configuration

Edit `src/test/resources/config.properties`:
```properties
base.url=https://parabank.parasoft.com/parabank
default.username=john
default.password=demo
headless=false
```

---

## Key Highlights

**Concurrency testing** — inspired by a real race condition bug discovered in a fintech payment processing system where simultaneous transactions could cause customer fund losses. These tests verify every transaction results in a clear SUCCESS or ERROR — never an undefined state.

**Security-first mindset** — security attack vectors are tested on ALL input fields, not just login forms. This approach discovered BUG-003 (authentication bypass), BUG-005 (malicious input accepted in transfer form), and BUG-006 (API accessible without authentication).

**Complete bug lifecycle** — bugs are discovered through exploratory testing, documented in BUGS.md with reproduction steps and severity, verified with automated regression tests, and monitored for recurrence.

---

## Documentation

| File | Description |
|------|-------------|
| [BUGS.md](BUGS.md) | Full bug report with reproduction steps and lifecycle |

---

## Author

**Jingling Jin** — QA Engineer | SDET  
GitHub: [ellen20](https://github.com/ellen20)  
LinkedIn: [Jingling Jin](https://linkedin.com/in/jljin)