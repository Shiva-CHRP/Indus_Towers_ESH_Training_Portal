# 01 - Framework Architecture Overview

> **Project**: Indus Towers ESH Training Portal Automation  
> **Repository Path**: `D:\eclipseworkspace\Indus_Towers_ESH_Training_Portal`  
> **Target Application**: `https://industower-ui-staging.xrdashboard.com`  
> **Status**: Verified Implementation  
> **Runtime Baseline**: Java 17 Compilation Target (Executed on OpenJDK 26)  

---

## 1. High-Level Architectural Layers

The Indus Towers ESH Training Portal automation engine is a hybrid multi-layer automation framework built with **Selenium WebDriver 4.43.0**, **TestNG 7.12.0**, **ExtentReports 5.1.2**, and **REST Assured 5.4.0**. The framework is designed around separation of concerns, strict synchronization patterns, and portable distribution capabilities.

```mermaid
flowchart TD
    subgraph ExecutionLayer["1. Execution & Invocation Layer"]
        CLI["Maven CLI<br/>(mvn test -DsuiteXmlFile=...)"]
        Eclipse["Eclipse IDE TestNG Plugin"]
        Portable["Standalone Executable<br/>(IndusESHAutomation.exe)"]
        CI["GitHub Actions CI/CD<br/>(.github/workflows/dynamic-test-execution.yml)"]
    end

    subgraph ConfigLayer["2. Configuration & Preflight Layer"]
        Preflight["indus.runner.PreflightChecker<br/>(Validates directories, Chrome binary, Network, Proxy)"]
        Config["indus.utils.ConfigReader & AppPaths<br/>(GlobalData.properties / config.properties)"]
    end

    subgraph OrchestrationLayer["3. Test Lifecycle & Orchestration Layer"]
        Suites["TestNG XML Suites (35+ files in suites/ & root)"]
        Listener["indus.listener.Listener (ITestListener)"]
        BaseTest["indus.testcomponents.BaseTest<br/>(@BeforeClass, @BeforeMethod, @AfterClass)"]
        TestClasses["indus.tests.*<br/>(SuperAdminTest, AdminPortalTest, ManagerPortalTest, etc.)"]
    end

    subgraph DataLayer["4. Test Data & Serialization Layer"]
        JSONFixtures["JSON Test Data (src/main/resources/testdata/*.json)"]
        DataUtil["indus.utils.TestDataUtil (Jackson ObjectMapper)"]
        POJOs["indus.pojo.* (21 Strongly-Typed Models)"]
    end

    subgraph DriverLayer["5. Driver & Action Interception Layer"]
        Factory["indus.utils.WebDriverFactory (ThreadLocal&lt;WebDriver&gt;)"]
        Decorator["org.openqa.selenium.support.events.EventFiringDecorator"]
        SeleniumListener["indus.selenium.listener.SeleniumListener (WebDriverListener)"]
        Drivers["ChromeDriver / FirefoxDriver / EdgeDriver"]
    end

    subgraph POMLayer["6. Page Object Model (POM) Layer"]
        AbstractComp["indus.abstractcomponent.AbstractComponent (Root Superclass)"]
        WaitEngine["indus.utils.WaitUtils (Explicit Wait Engine)"]
        ToastEngine["indus.utils.ToastUtils & ToastResponse (Sonner Alert Engine)"]
        PageObjects["29 Domain Page Objects<br/>(Admin, SuperAdmin, Manager, Learner)"]
    end

    subgraph ReportingLayer["7. Reporting & Diagnostics Layer"]
        Extent["indus.reports.ExtentReportNG & ExtentTestManager"]
        Dashboards["indus.reports.DashboardBuilder & ModuleDashboard"]
        Screenshots["indus.utils.ScreenshotUtils (/screenshots/*.png)"]
        Logger["indus.utils.ExecutionLogger (/logs/*.log)"]
        HTMLReport["ExtentReports HTML Dashboard (/reports/AutomationReport_*.html)"]
    end

    ExecutionLayer --> ConfigLayer
    ConfigLayer --> OrchestrationLayer
    DataLayer --> TestClasses
    OrchestrationLayer --> DriverLayer
    OrchestrationLayer --> POMLayer
    DriverLayer --> POMLayer
    POMLayer --> AbstractComp
    AbstractComp --> WaitEngine
    AbstractComp --> ToastEngine
    OrchestrationLayer --> ReportingLayer
    DriverLayer --> ReportingLayer
    ReportingLayer --> HTMLReport
```

---

## 2. Layer Responsibilities & Component Directory Mapping

### 2.1. Execution & Invocation Layer
- **`pom.xml`**: Controls compilation target (`<maven.compiler.release>17</maven.compiler.release>`), Surefire suite parameterization (`${suiteXmlFile}`), resources staging via `maven-resources-plugin`, and shaded packaging via `maven-shade-plugin`.
- **`src/main/java/indus/runner/AutomationMain.java`**: Self-contained CLI and interactive console application providing user menus matching GitHub Actions dispatch choices.
- **`packaging/build-portable.ps1`**: Uses JDK 26 `jpackage` to package `target/automation.jar` and runtime into `target/portable/IndusESHAutomation/IndusESHAutomation.exe`.

### 2.2. Configuration & Preflight Layer
- **`src/main/java/indus/runner/PreflightChecker.java`**: Runs environment health checks before TestNG starts: verifies writable directories (`logs`, `screenshots`, `reports`), detects Chrome binary paths across Program Files and AppData, validates target URL/proxy connectivity, and checks existence of suite files.
- **`src/main/java/indus/utils/ConfigReader.java`**: Resolves execution properties with fallback: System Property $\to$ CLI `--config` override $\to$ `GlobalData.properties` $\to$ `config.properties`.
- **`src/main/java/indus/utils/AppPaths.java`**: Detects application home whether running in Eclipse IDE, Maven CLI, or inside a jpackage-bundled installation.

### 2.3. Test Lifecycle & Orchestration Layer
- **`src/test/java/indus/testcomponents/BaseTest.java`**: Base test class for UI tests. Initializes the browser session, navigates to base URL, and instantiates all 29 Page Objects in `@BeforeClass`. Resets `SoftAssert` and `ToastUtils` in `@BeforeMethod`. Tears down driver and flushes ExtentReports in `@AfterClass`.
- **`src/test/java/indus/listener/Listener.java`**: Implements TestNG's `ITestListener`. Creates ExtentTest instances, extracts `@TestInfo` metadata, logs capabilities, records pass/fail metrics in `DashboardBuilder` and `ModuleDashboard`, and captures failure screenshots and browser console logs.
- **`src/test/java/indus/tests/`**: Contains UI test suites (`SuperAdminTest`, `AdminPortalTest`, `AdminTest`, `ManagerPortalTest`, `LearnerPortalTest`, `LoginTestValidation`).

### 2.4. Test Data & Serialization Layer
- **`src/main/resources/testdata/`**: JSON fixtures containing domain state (departments, designations, geography, courses, roles, manager team).
- **`src/main/java/indus/utils/TestDataUtil.java`**: Uses Jackson `ObjectMapper` to parse JSON files into strongly-typed POJOs.
- **`src/main/java/indus/pojo/`**: 21 Java POJO models defining entity schemas with complete getters and setters.

### 2.5. Driver & Action Interception Layer
- **`src/main/java/indus/utils/WebDriverFactory.java`**: Manages browser sessions in `ThreadLocal<WebDriver>`, supports Chrome, Firefox, and Edge, configures headless execution and proxy settings, and decorates drivers using `EventFiringDecorator`.
- **`src/main/java/indus/selenium/listener/SeleniumListener.java`**: Implements `WebDriverListener`. Intercepts `afterClick` and `afterSendKeys` to log human-readable `@StepName` actions and capture step-by-step screenshots into ExtentReports.

### 2.6. Page Object Model (POM) Layer
- **`src/main/java/indus/abstractcomponent/AbstractComponent.java`**: Common superclass for all Page Objects. Contains sidebar navigation logic (`openSidebarSection`), dropdown helpers, safe clicks, and modal cancellations.
- **`src/main/java/indus/utils/WaitUtils.java`**: Centralized explicit synchronization engine (`Duration.ofSeconds(10)`). Mandates zero ad-hoc `WebDriverWait` instantiations across page objects.
- **`src/main/java/indus/utils/ToastUtils.java` & `ToastResponse.java`**: Centralized Sonner toast verification (`//li[@data-sonner-toast]`), capturing toast type and message text.
- **`src/main/java/indus/pageobjects/`**: 29 domain Page Objects separated by portal actor (`admin`, `superadmin`, `manager`, `learner`).

### 2.7. Reporting & Diagnostics Layer
- **`src/main/java/indus/reports/ExtentReportNG.java`**: Manages singleton `ExtentReports` instance configuring ExtentSparkReporter with embedded Indus logo and system info.
- **`src/main/java/indus/reports/ExtentTestManager.java`**: ThreadLocal storage for active `ExtentTest` nodes.
- **`src/main/java/indus/reports/DashboardBuilder.java` & `ModuleDashboard.java`**: Generates customized HTML summary tables embedded as final nodes in the Extent report.
- **`src/main/java/indus/utils/ScreenshotUtils.java`**: Captures viewport screenshots as PNGs into the `screenshots/` directory.
- **`src/main/java/indus/utils/ExecutionLogger.java`**: Writes timestamped logs to `logs/execution_YYYYMMDD_HHmmss.log` with simultaneous console output.

---

## 3. Package Dependency Architecture

The package structure enforces clear separation of concerns, preventing circular dependencies between test components, business logic, page objects, and utilities.

```mermaid
graph TD
    indus_runner["indus.runner<br/>(AutomationMain, PreflightChecker)"]
    indus_testcomponents["indus.testcomponents<br/>(BaseTest)"]
    indus_tests["indus.tests<br/>(SuperAdminTest, AdminPortalTest, etc.)"]
    indus_api["indus.api<br/>(ApiHealthCheckTest)"]
    indus_listener["indus.listener<br/>(Listener)"]
    indus_pageobjects_superadmin["indus.pageobjects.superadmin<br/>(AccessControlPage, RoleEditorPage, etc.)"]
    indus_pageobjects_admin["indus.pageobjects.admin<br/>(Department, Designation, Courses, etc.)"]
    indus_pageobjects_manager["indus.pageobjects.manager<br/>(ManagerTeamPage, MemberDetailPage, etc.)"]
    indus_pageobjects_learner["indus.pageobjects.learner<br/>(LearnerAccessPage, LearnerProfileModal)"]
    indus_abstractcomponent["indus.abstractcomponent<br/>(AbstractComponent)"]
    indus_pojo["indus.pojo<br/>(21 POJO Data Models)"]
    indus_utils["indus.utils<br/>(WaitUtils, ToastUtils, ConfigReader, AppPaths, WebDriverFactory)"]
    indus_reports["indus.reports<br/>(ExtentReportNG, ExtentTestManager, Dashboards)"]
    indus_selenium_listener["indus.selenium.listener<br/>(SeleniumListener)"]
    indus_annotations["indus.annotations<br/>(@TestInfo, @StepName)"]

    indus_runner --> indus_utils
    indus_runner --> indus_reports
    indus_testcomponents --> indus_utils
    indus_testcomponents --> indus_pageobjects_superadmin
    indus_testcomponents --> indus_pageobjects_admin
    indus_testcomponents --> indus_pageobjects_manager
    indus_testcomponents --> indus_pageobjects_learner
    indus_testcomponents --> indus_reports
    indus_tests --> indus_testcomponents
    indus_tests --> indus_pojo
    indus_tests --> indus_annotations
    indus_api --> indus_utils
    indus_listener --> indus_reports
    indus_listener --> indus_utils
    indus_listener --> indus_annotations
    indus_pageobjects_superadmin --> indus_abstractcomponent
    indus_pageobjects_admin --> indus_abstractcomponent
    indus_pageobjects_manager --> indus_abstractcomponent
    indus_pageobjects_learner --> indus_abstractcomponent
    indus_abstractcomponent --> indus_utils
    indus_abstractcomponent --> indus_annotations
    indus_utils --> indus_pojo
    indus_utils --> indus_selenium_listener
    indus_selenium_listener --> indus_reports
    indus_selenium_listener --> indus_utils
```

---

## 4. Architectural Invariants & Guardrails

The following structural invariants are strictly enforced in code:
1. **Inheritance Rule**: Every Page Object in `indus.pageobjects.*` must extend `indus.abstractcomponent.AbstractComponent`.
2. **Explicit Wait Rule**: All element synchronization must rely on the protected `waitUtils` instance or `AbstractComponent` helper methods. Ad-hoc instantiations (`new WebDriverWait(...)`) are strictly prohibited.
3. **Toast Verification Rule**: Any action producing an alert must be validated using `toastUtils.captureToast()` and verified via `ToastResponse`. Inline XPaths (e.g. `//div[@role='alert']`) are prohibited.
4. **Git Safety Rule**: No autonomous Git execution (`git add`, `git commit`, `git push`) is allowed without explicit user instructions for that specific turn. All remote operations require user confirmation.
