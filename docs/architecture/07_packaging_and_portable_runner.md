# 07 - Packaging & Portable Runner Architecture

> **Components**: `pom.xml`, `AutomationMain.java`, `PreflightChecker.java`, `packaging/build-portable.ps1`  
> **Repository Path**: `src/main/java/indus/runner/`, `packaging/build-portable.ps1`, `packaging/README-DEPLOYMENT.md`  
> **Status**: Verified Implementation  

---

## 1. Portable Architecture Overview

The framework provides a complete build-and-packaging pipeline that converts the Maven/Selenium project into a standalone, portable Windows application (`IndusESHAutomation.exe`). This allows QA engineers, DevOps pipelines, and business stakeholders to execute automation suites on any 64-bit Windows machine without installing Java, Maven, or Eclipse.

```mermaid
flowchart TD
    subgraph Stage1["Stage 1: Maven Build & Uber-JAR Assembly"]
        Source["Java Sources (src/main & src/test)"] --> MvnCompile["mvn compile & test-compile"]
        TestClasses["target/test-classes"] --> MvnResources["maven-resources-plugin<br/>(prepare-package phase)"]
        TestXML["testng.xml"] --> MvnResources
        MvnResources --> StagedClasses["Copies test classes and XML<br/>into target/classes"]
        StagedClasses --> MvnShade["maven-shade-plugin (package phase)"]
        MvnShade --> UberJar["target/automation.jar<br/>(Main-Class: indus.runner.AutomationMain)"]
    end

    subgraph Stage2["Stage 2: JDK jpackage Windows App-Image Creation"]
        UberJar --> PowerShellScript["packaging/build-portable.ps1"]
        JDKJPackage["JDK jpackage.exe (C:\\Program Files\\Java\\jdk-26\\bin)"] --> PowerShellScript
        PowerShellScript --> AppImage["target/portable/IndusESHAutomation/"]
        AppImage --> Exe["IndusESHAutomation.exe (Native Windows Executable)"]
        AppImage --> BundledRuntime["runtime/ (Embedded Java 26 Runtime)"]
        AppImage --> BundledConfig["config/ (testdata, properties)"]
        AppImage --> AppDirs["logs/, screenshots/, reports/"]
        PowerShellScript --> DistZip["IndusESHAutomation-win64-1.0.0.zip"]
    end
```

---

## 2. Maven Build Configuration (`pom.xml`)

### 2.1. Staging Test Classes (`maven-resources-plugin:3.3.1`)
In standard Maven projects, test classes reside in `target/test-classes` and are excluded from the main JAR. To make tests executable from a standalone fat-JAR, `maven-resources-plugin` stages test classes into `target/classes` during the `prepare-package` phase:

```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-resources-plugin</artifactId>
  <version>3.3.1</version>
  <executions>
    <execution>
      <id>stage-test-classes-for-package</id>
      <phase>prepare-package</phase>
      <goals>
        <goal>copy-resources</goal>
      </goals>
      <configuration>
        <outputDirectory>${project.build.outputDirectory}</outputDirectory>
        <overwrite>true</overwrite>
        <resources>
          <resource>
            <directory>${project.build.testOutputDirectory}</directory>
          </resource>
          <resource>
            <directory>${project.basedir}</directory>
            <includes>
              <include>testng.xml</include>
            </includes>
          </resource>
        </resources>
      </configuration>
    </execution>
  </executions>
</plugin>
```

### 2.2. Shaded Uber-JAR Assembly (`maven-shade-plugin:3.6.0`)
The Shade plugin aggregates all dependencies and test classes into a single executable `target/automation.jar`:
- **`ServicesResourceTransformer`**: Merges SPI service provider files in `META-INF/services/` (required for OpenTelemetry and Selenium drivers).
- **`ManifestResourceTransformer`**: Sets `Main-Class` to `indus.runner.AutomationMain`.
- **Signature Exclusion**: Strips cryptographic signatures (`*.SF`, `*.DSA`, `*.RSA`) to prevent `SecurityException: Invalid signature file digest`.

---

## 3. AutomationMain Runner (`src/main/java/indus/runner/AutomationMain.java`)

`AutomationMain` acts as the unified CLI and interactive runner. It replicates the parameter choices of the repository's GitHub Actions workflow (`.github/workflows/dynamic-test-execution.yml`).

### 3.1. Dual Execution Modes
1. **Interactive Menu Mode**:
   Triggered when launched without arguments (or with `--interactive`). Prompts user via console:
   - Select Test Category: `[1] UI`, `[2] API`, `[3] Both`
   - Select UI Suite: `[1] Smoke`, `[2] Sanity`, `[3] Regression`, `[4] E2E`, `[5] Full`
   - Select Portal Scope: `[1] All`, `[2] SuperAdmin`, `[3] Admin`, `[4] Manager`, `[5] Learner`
   - Select Browser: `[1] chrome`, `[2] firefox`, `[3] edge`, `[4] headless-chrome`
   - Select Environment: `[1] Stage`, `[2] Dev`, `[3] Local`, `[4] Prod`
2. **Non-Interactive Headless CLI Mode**:
   Supports automated scheduling, CI/CD runners, and headless scripts:
   ```powershell
   # Run Smoke UI tests on Chrome headless against Staging
   IndusESHAutomation.exe --category UI --ui-suite Smoke --portal SuperAdmin --browser chrome --headless --env Stage

   # Run API Regression suite against custom endpoint
   IndusESHAutomation.exe --category API --api-suite Regression --api-base-url "https://api.staging.xrdashboard.com"
   ```

### 3.2. Complete CLI Flag Matrix

| Flag | Argument | Default | Description |
| :--- | :--- | :--- | :--- |
| `--category` | `UI` \| `API` \| `Both` | `UI` | Selects execution category |
| `--ui-suite` | `Smoke` \| `Sanity` \| `Regression` \| `E2E` \| `Full` | `Smoke` | Selects UI test tier |
| `--portal` | `All` \| `SuperAdmin` \| `Admin` \| `Manager` \| `Learner` | `All` | Scopes portal actor |
| `--api-suite`| `Smoke` \| `Sanity` \| `Regression` \| `All` \| `HealthCheck` | `Smoke` | Selects API test tier |
| `--api-base-url` | `<url>` | System default | Overrides API target base URL |
| `--suite` | `<xmlPathOrResource>` | None | Dispatches an explicit TestNG XML suite |
| `--env` | `Stage` \| `Dev` \| `Local` \| `Prod` | `Stage` | Selects target environment |
| `--prod-confirm` | Flag | `false` | Mandatory safety gate when targeting Production |
| `--browser` | `chrome` \| `firefox` \| `edge` \| `headless-chrome` | `chrome` | Selects browser driver |
| `--headless`| Flag | `false` | Forces headless browser mode |
| `--url` | `<customUrl>` | Config default | Overrides portal login URL |
| `--chrome-binary`| `<path>` | Auto-detected | Explicit path to `chrome.exe` |
| `--proxy` | `<host:port>` | None | Sets HTTP/HTTPS network proxy |
| `--config` | `<directory>` | None | Overrides external configuration folder |
| `--app-home` | `<directory>` | Working dir | Overrides application root folder |
| `--list-suites` | Flag | N/A | Prints all bundled TestNG XML suites |
| `--version` | Flag | N/A | Displays application version (`1.0.0`) |
| `--help` | Flag | N/A | Displays usage instructions |

---

## 4. PreflightChecker Implementation (`src/main/java/indus/runner/PreflightChecker.java`)

To prevent ambiguous test crashes on unconfigured machines, `PreflightChecker` executes four validation gates prior to TestNG suite execution:
1. **Writable Directories Gate**: Verifies that `logs/`, `screenshots/`, and `reports/` directories exist and are writable.
2. **Suite Resource Gate**: Verifies that requested TestNG XML files exist physically on disk or within the JAR classpath.
3. **Browser Binary Discovery Gate**: When UI testing is selected, searches standard Windows directories for `chrome.exe` (`PROGRAMFILES`, `PROGRAMFILES(X86)`, `LOCALAPPDATA`).
4. **Network Connectivity & Proxy Gate**: Verifies network reachability to target host or proxy on ports 443/80 using socket connection tests (5-second timeout).

---

## 5. Portable Packaging Script (`packaging/build-portable.ps1`)

The packaging script executes in 5 automated phases:
1. **Toolchain Detection**: Locates JDK `jpackage.exe`.
2. **Maven Build**: Executes `mvn clean package -DskipTests` to produce `target/automation.jar`.
3. **Staging Directory Assembly**: Prepares input jars and main application manifest.
4. **App-Image Generation**: Invokes `jpackage` with `--type app-image`, generating `target/portable/IndusESHAutomation/`.
5. **Distribution Archiving**: Copies config, logs, screenshots, and reports folders, and creates `IndusESHAutomation-win64-1.0.0.zip`.
