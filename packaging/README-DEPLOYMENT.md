# IndusESHAutomation — Portable Windows Deployment Guide

## Prerequisites on Target Computer
- Windows 10 / Windows 11 (64-bit)
- Google Chrome installed (compatible 64-bit browser)
- Internet access for initial Selenium Manager ChromeDriver download and reaching target portal URLs
- Read/write permissions in the folder where `IndusESHAutomation\` is placed (avoid `C:\Program Files\` unless running with write access; `Documents\`, `Desktop\`, or `D:\` is recommended)
- **No Java (JDK/JRE), Maven, IDE, or Selenium setup required** — Java runtime and all libraries are bundled inside `runtime\` and `app\`.

## Folder Structure
```text
IndusESHAutomation\
├── IndusESHAutomation.exe   # Double-click for interactive menu or run via CMD/PowerShell
├── app\                     # Packaged automation.jar and launcher configuration
├── runtime\                 # Embedded Java runtime
├── config\                  # Editable configuration & testdata overrides
├── logs\                    # Timestamped execution logs (credentials redacted)
├── screenshots\             # Captured step & failure screenshots
└── reports\                 # Timestamped ExtentReports HTML reports
```

## Running the Automation

### Interactive Mode (Double-Click or No Arguments)
Double-click `IndusESHAutomation.exe` to launch the interactive runner (mirrors GitHub Actions workflow choices):
1. Select Category (`UI`, `API`, or `Both`)
2. Choose Suite (`Smoke`, `Sanity`, `Regression`, `E2E`, `Full`), Portal (`All`, `SuperAdmin`, `Admin`, `Manager`, `Learner`), and Browser (`chrome`, `firefox`, `edge`, `headless-chrome`)
3. Choose Target Environment (`Stage`, `Dev`, `Local`, `Prod` — `Prod` requires typing `YES`)

### Command-Line Mode (Automated / Scheduled Runs)
```powershell
.\IndusESHAutomation.exe --help
.\IndusESHAutomation.exe --list-suites
.\IndusESHAutomation.exe --category API --api-suite HealthCheck --env Stage
.\IndusESHAutomation.exe --category UI --ui-suite Smoke --portal Admin --env Stage --browser chrome
.\IndusESHAutomation.exe --category Both --ui-suite Smoke --portal All --api-suite Smoke --env Stage --headless
```

### Overriding Configuration or Proxy
- Edit `config\GlobalData.properties` or `config\config.properties` directly without rebuilding.
- Override at runtime with environment variables or flags:
  - `--url https://custom-url/login`
  - `--proxy proxyhost:8080` or `SE_PROXY=http://proxyhost:8080`
  - `--chrome-binary "C:\Path\To\chrome.exe"`
