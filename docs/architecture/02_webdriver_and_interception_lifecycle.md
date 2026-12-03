# 02 - WebDriver & Action Interception Lifecycle

> **Component**: `indus.utils.WebDriverFactory` & `indus.selenium.listener.SeleniumListener`  
> **Repository Path**: `src/main/java/indus/utils/WebDriverFactory.java`, `src/main/java/indus/selenium/listener/SeleniumListener.java`  
> **Status**: Verified Implementation  

---

## 1. WebDriverFactory Lifecycle & ThreadLocal Management

`WebDriverFactory.java` controls the browser session lifecycle. It uses a `ThreadLocal<WebDriver>` container to ensure thread safety across parallel test executions.

```mermaid
sequenceDiagram
    participant Test as BaseTest / Test Runner
    participant Factory as WebDriverFactory
    participant Config as ConfigReader
    participant WDM as SeleniumManager / WDM
    participant Driver as Raw Browser Driver (ChromeDriver)
    participant Listener as SeleniumListener
    participant Decorator as EventFiringDecorator
    participant TL as ThreadLocal&lt;WebDriver&gt;

    Test->>Factory: initializeDriver()
    Factory->>Config: getBrowser(), headless, proxy
    Factory->>WDM: Resolve browser driver binary
    Factory->>Driver: new ChromeDriver(options)
    Factory->>Listener: new SeleniumListener()
    Factory->>Decorator: new EventFiringDecorator(listener).decorate(rawDriver)
    Decorator-->>Factory: decoratedDriver
    Factory->>TL: driver.set(decoratedDriver)
    Factory->>Decorator: maximize(), timeouts().implicitlyWait(2s)
    Factory-->>Test: decoratedDriver

    Note over Test,TL: Test Methods execute UI interactions

    Test->>Factory: getDriver()
    Factory-->>Test: driver.get()

    Test->>Factory: quitDriver()
    Factory->>TL: active = driver.get()
    alt active != null
        Factory->>Decorator: active.quit()
        Factory->>TL: driver.remove()
    end
```

### 1.1. Core Methods in `WebDriverFactory.java`
- **`public WebDriver initializeDriver() throws IOException`**:
  Reads browser name (`ConfigReader.getBrowser()`), checks system property `headless` or `headless-chrome`, checks `use.wdm` flag, resolves proxy via `resolveProxy()`, instantiates the corresponding driver, wraps it in `EventFiringDecorator`, stores it in `ThreadLocal`, maximizes window if not headless, sets implicit wait to 2 seconds, logs success via `ExecutionLogger`, and returns decorated driver.
- **`private ChromeDriver createChromeDriver(boolean isHeadless, boolean useWdm, String proxyAddress)`**:
  - Sets browser preferences: suppresses native notification prompts (`profile.default_content_setting_values.notifications = 1`).
  - Sets binary path if `-Dchrome.binary` or `ConfigReader.get("chrome.binary")` is specified.
  - Attaches `Proxy` if configured.
  - Adds headless arguments if requested: `--headless=new`, `--no-sandbox`, `--disable-dev-shm-usage`, `--disable-gpu`, `--window-size=1920,1080`.
- **`private FirefoxDriver createFirefoxDriver(...)`** & **`private EdgeDriver createEdgeDriver(...)`**:
  Configures Firefox/Edge with notification suppression, proxy configuration, and headless flags.
- **`public static WebDriver getDriver()`**:
  Returns `driver.get()`.
- **`public static void quitDriver()`**:
  Safely closes active session via `active.quit()`, logs any exceptions, and executes `driver.remove()` in a `finally` block to prevent ThreadLocal memory leaks.

---

## 2. Selenium EventFiringDecorator & Action Interception

The framework implements Selenium 4's `EventFiringDecorator<WebDriver>` to intercept actions at runtime without modifying individual Page Object methods.

```mermaid
flowchart TD
    POAction["Page Object Action<br/>(e.g., element.click() or element.sendKeys())"] --> Decorator["EventFiringDecorator&lt;WebDriver&gt;"]
    Decorator --> ExecuteRaw["Execute Underlying WebDriver / CDP Call"]
    ExecuteRaw --> Listener["SeleniumListener: afterClick() / afterSendKeys()"]
    
    subgraph SafeLogging["Safe Logging & Screenshot Pipeline"]
        Listener --> StepName["StepNameUtil.getStepName()<br/>(Extracts @StepName annotation from calling stack)"]
        Listener --> AlertCheck{"Is native browser alert open?<br/>(driver.switchTo().alert())"}
        AlertCheck -- Alert Open --> SkipLog["Bypass JS page-load check & screenshot<br/>(Prevents ChromeDriver auto-dismissing native confirm modal)"]
        AlertCheck -- No Alert --> PageLoad["WaitUtils.waitForPageLoad(driver)<br/>(document.readyState == 'complete')"]
        PageLoad --> CapturePNG["ScreenshotUtils.getScreenshot(driver, stepName)<br/>(Writes PNG to screenshots/ directory)"]
        CapturePNG --> AttachExtent["ExtentTestManager.getTest().pass(stepName, media)"]
    end
```

### 2.1. Native Browser Alert Safety Check in `SeleniumListener.java`
A critical architectural design in `SeleniumListener.java` prevents ChromeDriver from auto-dismissing native JavaScript `window.confirm()` dialogs (e.g., role deletion):

```java
try {
    // Skip page-load JS checks and screenshots while a native browser alert is open 
    // so ChromeDriver doesn't auto-dismiss it during JavaScript evaluation
    if (driver != null) {
        try {
            driver.switchTo().alert();
            return;
        } catch (NoAlertPresentException ignored) {
        }
    }
    WaitUtils.waitForPageLoad(driver);
    ExtentTestManager.getTest().pass(stepName, MediaEntityBuilder
            .createScreenCaptureFromPath(ScreenshotUtils.getScreenshot(driver, stepName)).build());
} catch (Exception e) {
    e.printStackTrace();
}
```

### 2.2. Supported Interception Hooks
- **`afterClick(WebElement element)`**: Fired after successful click actions. Retrieves the `@StepName` description from the calling Page Object method and attaches screenshot to ExtentReports.
- **`afterSendKeys(WebElement element, CharSequence... keysToSend)`**: Fired after text entry into input fields.
- **`afterGet(WebDriver driver, String url)`**: Updates internal driver reference upon navigation.

---

## 3. Proxy Resolution Architecture

Proxy configuration is resolved dynamically through a multi-tier fallback:
```mermaid
flowchart LR
    SysProp["System Property<br/>-Dproxy=host:port"] --> Resolve["WebDriverFactory.resolveProxy()"]
    EnvVar["Environment Variable<br/>SE_PROXY"] --> Resolve
    ConfigFile["Properties File<br/>config.properties (proxy=...)"] --> Resolve
    Resolve --> ProxyObj["org.openqa.selenium.Proxy<br/>(setHttpProxy, setSslProxy)"]
    ProxyObj --> BrowserOpts["ChromeOptions / EdgeOptions / FirefoxOptions"]
```
If no proxy is set, the browser connects directly to the network.
