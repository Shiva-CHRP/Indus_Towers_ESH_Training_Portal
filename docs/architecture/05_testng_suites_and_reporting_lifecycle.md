# 05 - TestNG Suites & Reporting Lifecycle

> **Components**: `Listener.java`, `ExtentReportNG.java`, `ExtentTestManager.java`, `DashboardBuilder.java`, `ModuleDashboard.java`, TestNG XML Suites  
> **Repository Path**: `src/test/java/indus/listener/`, `src/main/java/indus/reports/`, `src/test/resources/suites/`, `testng.xml`  
> **Status**: Verified Implementation  

---

## 1. TestNG Suite Organization & Execution Matrix

The framework organizes tests across **35+ XML suites** in `src/test/resources/suites/`, `src/test/resources/`, and the repository root:

| Scope | Suite Name / File Path | Target Classes / Groups | Primary Use Case |
| :--- | :--- | :--- | :--- |
| **Master Regression** | `testng.xml` | `LoginTestValidation`, `SuperAdminTest`, `AdminPortalTest`, `AdminTest`, `ManagerPortalTest`, `LearnerPortalTest` | Complete end-to-end multi-role portal regression |
| **Smoke Master** | `suites/smoke-all.xml` / `testng-smoke.xml` | All classes filtered by group `Smoke` | Fast verification of critical happy paths across all roles |
| **Smoke SuperAdmin** | `suites/smoke-superadmin.xml` | `SuperAdminTest` (`Smoke`) | SuperAdmin login and surface verification |
| **Smoke Admin** | `suites/smoke-admin.xml` | `AdminPortalTest` (`Smoke`) | Master taxonomies and course creation smoke checks |
| **Smoke Manager** | `suites/smoke-manager.xml` | `ManagerPortalTest` (`Smoke`) | Manager team list and navigation smoke checks |
| **Smoke Learner** | `suites/smoke-learner.xml` | `LearnerPortalTest` (`Smoke`) | Mobile-only access barrier verification |
| **Sanity Master** | `suites/sanity-all.xml` / `testng-sanity.xml` | All classes filtered by group `Sanity` | Verification of high-priority operational workflows |
| **Sanity SuperAdmin** | `suites/sanity-superadmin.xml` | `SuperAdminTest` (`Sanity`) | SuperAdmin custom roles and permission grids |
| **Sanity Admin** | `suites/sanity-admin.xml` | `AdminPortalTest`, `AdminTest` (`Sanity`) | Master taxonomies CRUD and user activation/deactivation |
| **Sanity Manager** | `suites/sanity-manager.xml` | `ManagerPortalTest` (`Sanity`) | Manager course assignments and team filters |
| **Sanity Learner** | `suites/sanity-learner.xml` | `LearnerPortalTest` (`Sanity`) | Learner route security and APK distribution |
| **Regression Master**| `suites/regression-all.xml` / `testng-regression.xml` | All classes filtered by group `Regression` | Deep functional regression of all features |
| **Regression SuperAdmin**| `suites/regression-superadmin.xml` | `SuperAdminTest` (`Regression`) | Duplicate conflict, 409 cascade confirm, triage |
| **Regression Admin** | `suites/regression-admin.xml` | `AdminPortalTest`, `AdminTest` (`Regression`) | Full CRUD, edge cases, group communication |
| **Regression Manager** | `suites/regression-manager.xml` | `ManagerPortalTest` (`Regression`) | Unassignment workflows, security boundary checks |
| **Regression Learner** | `suites/regression-learner.xml` | `LearnerPortalTest` (`Regression`) | Complete route protection assertion matrix |
| **E2E Master** | `suites/e2e-all.xml` / `testng-e2e.xml` | All classes filtered by group `E2E` | Cross-portal end-to-end integration workflows |
| **Role Master** | `testng-superadmin.xml` / `suites/full-superadmin.xml` | Complete `SuperAdminTest` (all 14 tests) | Dedicated SuperAdmin portal test cycle |
| **Role Master** | `testng-admin.xml` / `suites/full-admin.xml` | Complete `AdminPortalTest` & `AdminTest` | Dedicated Admin portal test cycle |
| **Role Master** | `testng-manager.xml` / `suites/full-manager.xml` | Complete `ManagerPortalTest` | Dedicated Manager portal test cycle |
| **Role Master** | `testng-learner.xml` / `suites/full-learner.xml` | Complete `LearnerPortalTest` | Dedicated Learner portal test cycle |
| **API Suites** | `suites/api-smoke.xml`, `api-sanity.xml`, `api-regression.xml`, `api-healthcheck.xml`, `api-all.xml` | `ApiHealthCheckTest` | Backend availability, headers, latency, JSON schemas |

---

## 2. TestNG Listener & ExtentReports Lifecycle

`Listener.java` (located at `src/test/java/indus/listener/Listener.java`) intercepts TestNG test events and synchronizes them with ExtentReports 5:

```mermaid
sequenceDiagram
    participant Runner as TestNG Runner
    participant Listener as indus.listener.Listener
    participant Manager as ExtentTestManager
    participant Extent as ExtentReports
    participant Dash as DashboardBuilder & ModuleDashboard
    participant Driver as WebDriverFactory.getDriver()

    Runner->>Listener: onTestStart(result)
    Listener->>Listener: Extract @TestInfo (author, module, priority, description)
    Listener->>Extent: createTest(testName)
    Listener->>Manager: setTest(extentTest)
    Listener->>Manager: assignCategory(groups), assignAuthor(), log metadata
    Listener->>Manager: log browser capabilities (Name, Version)

    alt Test Execution Succeeded
        Runner->>Listener: onTestSuccess(result)
        Listener->>Manager: log duration, pass("Test Passed")
        Listener->>Dash: markPassed(groups, module)
        Listener->>Driver: ScreenshotUtils.getScreenshot(driver, testName)
        Listener->>Manager: addScreenCaptureFromPath(path)
    else Test Execution Failed
        Runner->>Listener: onTestFailure(result)
        Listener->>Manager: fail(result.getThrowable())
        Listener->>Driver: ScreenshotUtils.getScreenshot(driver, testName)
        Listener->>Manager: addScreenCaptureFromPath(path)
        Listener->>Driver: driver.manage().logs().get(LogType.BROWSER)
        Listener->>Manager: log browser console logs & current URL
        Listener->>Dash: markFailed(groups, module)
    else Test Skipped
        Runner->>Listener: onTestSkipped(result)
        Listener->>Manager: skip("Test Skipped")
    end

    Runner->>Listener: onFinish(context)
    Listener->>Dash: generateDashboard(), ModuleDashboard.generateDashboard()
    Listener->>Extent: createTest("Execution Dashboard").info(html)
    Listener->>Extent: createTest("Execution Module Dashboard").info(html)
    Listener->>Extent: flush() (writes AutomationReport_*.html)
```

---

## 3. ExtentReports 5 Engine Configuration (`ExtentReportNG.java`)

Located at `src/main/java/indus/reports/ExtentReportNG.java`, this singleton manages report output:
- **Report Path**: `reports/AutomationReport_YYYYMMDD_HHmmss.html`.
- **Theme**: Standard Light Theme with custom JavaScript injection embedding the Indus Towers logo (`reports/logo.png`) into the report navbar.
- **System Information Injected**:
  - `Project`: Indus ESH Training Portal
  - `Environment`: ConfigReader environment (Stage, Dev, Local, Prod)
  - `Browser`: ConfigReader browser
  - `Java Version`: `System.getProperty("java.version")`
  - `OS`: `System.getProperty("os.name")`

---

## 4. Custom Dashboards (`DashboardBuilder.java` & `ModuleDashboard.java`)

At the conclusion of the suite (`onFinish`), two customized HTML widgets are built and injected into ExtentReports:

1. **`DashboardBuilder.java`**:
   Aggregates total passed and failed counts grouped by TestNG tags/groups (`Smoke`, `Sanity`, `Regression`, `E2E`).
2. **`ModuleDashboard.java`**:
   Aggregates pass/fail metrics grouped by functional application module extracted from the `@TestInfo(module="...")` annotation (e.g. `SuperAdmin`, `Department`, `Courses`, `Users`, `Group`, `ManagerTeam`, `LearnerAccess`).

---

## 5. Diagnostic Attachments on Failure

When a test failure occurs, `Listener.java` performs automated triage collection:
1. **Viewport Screenshot**: Captured via `ScreenshotUtils.getScreenshot()` and saved into `screenshots/`, linked as an interactive thumbnail in ExtentReports.
2. **Browser Console Logs**: Extracted via `driver.manage().logs().get(LogType.BROWSER)` to surface JavaScript exceptions or API 4xx/5xx network errors.
3. **Current Active URL**: Captured via `driver.getCurrentUrl()` to record the exact application route at the time of failure.
4. **Full Exception Stack Trace**: Logged directly into the ExtentTest node.
