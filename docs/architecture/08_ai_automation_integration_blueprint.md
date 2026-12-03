# 08 - AI-Powered Automation Integration Blueprint

> **Status**: Proposed Future Architecture Specification (Unimplemented Blueprint)  
> **Target Framework**: Indus Towers ESH Training Portal Automation  
> **Compatibility Mandate**: Zero breakage to existing POM architecture, test cases, or packaging workflows  
> **Date**: November 13, 2026  

---

## 1. Architectural Strategy & Design Principles

To introduce AI-powered capabilities into the existing framework without disrupting current smoke/sanity test suites or violating strict architectural rules, all AI extensions must operate as **non-invasive hooks** into existing components (`WaitUtils`, `Listener`, `TestDataUtil`, `AutomationMain`).

```mermaid
flowchart TD
    subgraph VerifiedFramework["Verified Existing Framework (Preserved 100%)"]
        WaitUtilsNode["indus.utils.WaitUtils"]
        ListenerNode["indus.listener.Listener (onTestFailure)"]
        DataUtilNode["indus.utils.TestDataUtil"]
        RunnerNode["indus.runner.AutomationMain"]
    end

    subgraph AIExtensions["Proposed AI Automation Extensions (Opt-In / Fallback Only)"]
        Pillar1["1. Self-Healing Locator Interceptor<br/>- Hooks into WaitUtils.waitForVisibility<br/>- Triggered ONLY on primary locator timeout<br/>- Computes semantic similarity (tag, aria, text)<br/>- Emits healing event to logs & ExtentReports"]
        
        Pillar2["2. Multimodal Failure Triage Engine<br/>- Hooks into Listener.onTestFailure<br/>- Analyzes stack trace + browser console + screenshot<br/>- Classifies: Product Defect / Flaky Net / Locator Drift<br/>- Attaches AI Diagnosis card to ExtentReport"]
        
        Pillar3["3. Synthetic Test Data Synthesizer<br/>- Hooks into TestDataUtil as dynamic supplier<br/>- Supplements static JSON files<br/>- Generates boundary strings, large taxonomies, edge questions"]
        
        Pillar4["4. Git-Diff Predictive Suite Selector<br/>- Hooks into AutomationMain suite resolution<br/>- Analyzes git diff against main branch<br/>- Maps changed frontend/backend files to TestNG classes<br/>- Executes minimal affected test slice"]
    end

    WaitUtilsNode -.->|fallback interceptor| Pillar1
    ListenerNode -.->|failure event hook| Pillar2
    DataUtilNode -.->|dynamic supplier| Pillar3
    RunnerNode -.->|smart resolution| Pillar4
```

---

## 2. Pillar 1: Self-Healing Locators (`WaitUtils` Interceptor)

### 2.1. Problem Statement
Single-page application UI refactoring (e.g. Tailwind class updates, DOM structure adjustments) can break brittle XPaths, causing `TimeoutException` or `NoSuchElementException` even though the functional element is still present on the page.

### 2.2. Integration Architecture
The Self-Healing Engine plugs directly into `WaitUtils.waitForVisibility(By locator)` as a fallback handler:

```mermaid
flowchart TD
    Call["waitUtils.waitForVisibility(locator)"] --> PrimaryWait["Primary WebDriverWait (10s)"]
    PrimaryWait -- Found --> ReturnEl["Return WebElement (Normal Execution)"]
    PrimaryWait -- TimeoutException --> CheckAI{"Is Self-Healing Enabled?<br/>(-Dself.healing=true)"}
    CheckAI -- No --> ThrowEx["Throw Original TimeoutException"]
    CheckAI -- Yes --> InspectDOM["Extract DOM tree of current view"]
    InspectDOM --> ComputeScore["Score candidates by semantic similarity:<br/>- Tag match (button, input, select)<br/>- Accessible name / aria-label match<br/>- Normalized text content match<br/>- Relative hierarchical proximity"]
    ComputeScore --> CandidateFound{"Best Match Score > 0.85?"}
    CandidateFound -- No --> ThrowEx
    CandidateFound -- Yes --> RecoverElement["Recover WebElement via Healed Locator"]
    RecoverElement --> LogHealing["Log warning to ExecutionLogger & ExtentReport<br/>[HEALED_LOCATOR] from old By to new By"]
    LogHealing --> ReturnEl
```

---

## 3. Pillar 2: Multimodal Failure Triage Engine (`Listener` Hook)

### 3.1. Problem Statement
Triaging failed test runs in enterprise CI/CD pipelines requires extensive manual analysis of stack traces, browser console outputs, and screenshots to distinguish between application bugs, environment instability, test data drift, and locator breakages.

### 3.2. Integration Architecture
Hooks into `indus.listener.Listener.onTestFailure(ITestResult result)`:

```mermaid
sequenceDiagram
    participant Runner as TestNG Runner
    participant Listener as indus.listener.Listener
    participant Triage as AIFailureTriageEngine (Proposed)
    participant Extent as ExtentTestManager

    Runner->>Listener: onTestFailure(result)
    Listener->>Listener: Standard failure handling (captures screenshot, browser logs)
    
    opt If AI Triage Enabled (-Dai.triage=true)
        Listener->>Triage: analyzeFailure(throwable, browserLogs, currentUrl, screenshotPath)
        Triage->>Triage: Correlate error patterns against heuristic failure models:
        Note over Triage: 1. HTTP 502/504 / Connection Refused -> [ENVIRONMENT_FLAKINESS]<br/>2. Sonner toast text != expected -> [APPLICATION_DEFECT]<br/>3. NoSuchElementException -> [LOCATOR_DRIFT]<br/>4. Duplicate entity error -> [TEST_DATA_DRIFT]
        Triage-->>Listener: TriageResult (Category, Confidence, RootCauseSummary, SuggestedFix)
        Listener->>Extent: Injected HTML card: "AI Root Cause Diagnosis"
    end
```

---

## 4. Pillar 3: Synthetic Test Data Synthesizer (`TestDataUtil` Provider)

### 4.1. Problem Statement
Static JSON fixtures represent a fixed set of test data. They lack automated boundary values (e.g., maximum length strings, SQL/XSS injections, unicode characters, and large nested taxonomies).

### 4.2. Integration Architecture
Plugs into `TestDataUtil.java` as an optional dynamic supplier:
- **Baseline**: Default execution reads static JSON fixtures (`departmentHierarchy.json`, `geographyHierarchy.json`).
- **AI Extension**: When activated via `-Ddata.synthetic=true`, a schema synthesizer dynamically generates compliant POJO models with boundary values (e.g., generating 50 unique sub-districts or edge-case assessment questions) validating against enterprise POJO schemas.

---

## 5. Pillar 4: Risk-Based Predictive Suite Selector (`AutomationMain` Model)

### 5.1. Problem Statement
Running the complete regression suite across all 4 portals takes considerable time. In rapid commit cycles or pull requests, running tests unrelated to modified code paths causes unnecessary latency.

### 5.2. Integration Architecture
Plugs into `AutomationMain.resolveSuitesToRun(RunOptions opts)`:
- Executes `git diff --name-only origin/main...HEAD`.
- Matches changed code patterns against a test-to-code traceability matrix:
  - Changes in `src/main/.../superadmin/` $\longrightarrow$ triggers `suites/regression-superadmin.xml`.
  - Changes in `src/main/.../admin/` $\longrightarrow$ triggers `suites/regression-admin.xml`.
  - Changes in `src/main/.../manager/` $\longrightarrow$ triggers `suites/regression-manager.xml`.
- When no diff match is confident, automatically defaults to `suites/smoke-all.xml`.

---

## 6. Phased AI Implementation Roadmap

```mermaid
flowchart LR
    subgraph P1["Phase 1: Diagnostics"]
        P1_1["AI Failure Classifier<br/>(in Listener.java)"] --> P1_2["Screenshot Vision<br/>Triage Integration"]
    end

    subgraph P2["Phase 2: Resilience"]
        P2_1["Self-Healing Locator Engine<br/>(in WaitUtils.java)"] --> P2_2["Drift Reporting &<br/>Metrics Logging"]
    end

    subgraph P3["Phase 3: Data & Synthesis"]
        P3_1["Synthetic Test Data<br/>Synthesizer"] --> P3_2["Dynamic Boundary<br/>Case Generator"]
    end

    subgraph P4["Phase 4: CI Optimization"]
        P4_1["Git-Diff Predictive<br/>Suite Selector"] --> P4_2["Flakiness & Health<br/>Predictor"]
    end

    P1_2 --> P2_1
    P2_2 --> P3_1
    P3_2 --> P4_1
```

| Phase | Milestone Name | Target Component | Description |
| :--- | :--- | :--- | :--- |
| **Phase 1** | Failure Diagnostics & Vision Triage | `indus.listener.Listener` | Classifies failures into Product Defect, Flaky Net, or Locator Drift |
| **Phase 2** | Self-Healing Locator Engine | `indus.utils.WaitUtils` | Recovers elements on timeout using semantic tag, aria, and text scoring |
| **Phase 3** | Synthetic Data & Boundary Synthesizer | `indus.utils.TestDataUtil` | Generates schema-compliant edge case values and boundary objects |
| **Phase 4** | Predictive Risk-Based Test Selector | `indus.runner.AutomationMain` | Executes minimal targeted TestNG suites based on PR Git code diffs |

---

## 7. Strict Architectural Governance

1. **Non-Breaking Invariant**: Every AI extension must be gated by a boolean feature flag (e.g. `-Dself.healing=false` by default). The framework must run identically to its verified state when AI flags are off.
2. **Zero Modification to Page Objects**: Page objects must remain purely declarative. All healing and diagnostic logic resides in central utility and listener hooks.
3. **Deterministic Failures**: When self-healing recovers an element, the test must still record an informational warning in ExtentReports so UI drift can be addressed in source code.
