# 03 - Page Object Model & Synchronization Architecture

> **Components**: `AbstractComponent`, `WaitUtils`, `ToastUtils`, `ToastResponse`, Page Object Packages  
> **Repository Path**: `src/main/java/indus/abstractcomponent/`, `src/main/java/indus/pageobjects/`, `src/main/java/indus/utils/`  
> **Status**: Verified Implementation  

---

## 1. Page Object Model Inheritance & Architecture

All Page Objects in the framework strictly inherit from `AbstractComponent.java` and initialize their elements via Selenium's `PageFactory.initElements(driver, this)`.

```mermaid
classDiagram
    direction BT
    class AbstractComponent {
        #WebDriver driver
        #WaitUtils waitUtils
        +openSidebarSection(menuLabel, subpath)
        +clickElement(element)
        +clickElement(locator)
        +waitElementToAppear(element)
        +waitElementToBeClickable(element)
        +waitForElementToDisappear(element)
        +waitForVisibility(element)
        +waitForVisibility(locator)
        +dismissAnyOpenModal()
        +selectByVisibleText(element, text)
        +selectByValue(element, value)
    }

    class AccessControlPage {
        +clickRolesTab()
        +clickPeopleTab()
        +clickActivityLogTab()
        +searchRole(roleName)
        +deleteRole(roleName)
        +waitForRoleRemoved(roleName)
    }

    class RoleEditorPage {
        +clickPermissionsTab()
        +clickUsersTab()
        +toggleFeatureCheckbox(featureName)
        +clickSaveChanges()
        +clickBack()
    }

    class Organogram {
        +switchView(tabName)
        +clickListView()
        +clickOrgChartView()
        +clickTableView()
        +clickCanvasView()
        +isViewTabActive(tabName)
        +isViewSurfaceDisplayed(tabName)
    }

    class RecoveryCenter {
        +selectDeletedItemsTab()
        +selectRestoredHistoryTab()
        +filterByType(typeLabel)
        +search(query)
    }

    class Department {
        +createDepartment(name)
        +editDepartment(currentName, newName, desc)
        +deactivateDepartment(name)
        +activateDepartment(name)
        +deleteDepartment(name, reason)
    }

    class Group {
        +createGroup(groupData)
        +assignCourseToGroup(course)
        +assignEmployeeToGroup(employee)
        +deactivateGroup(name)
        +deleteGroup(name)
    }

    class ManagerTeamPage {
        +filterByStatus(status)
        +searchMember(name)
        +openMemberDetail(name)
    }

    class LearnerAccessPage {
        +isMobileAppRejectionDisplayed()
        +getRejectionMessage()
        +verifyRestrictedRoutes()
    }

    AccessControlPage --|> AbstractComponent
    RoleEditorPage --|> AbstractComponent
    Organogram --|> AbstractComponent
    RecoveryCenter --|> AbstractComponent
    Department --|> AbstractComponent
    Group --|> AbstractComponent
    ManagerTeamPage --|> AbstractComponent
    LearnerAccessPage --|> AbstractComponent
```

---

## 2. AbstractComponent Core Capabilities

Located at `src/main/java/indus/abstractcomponent/AbstractComponent.java`, it acts as the centralized gateway for:
1. **Dynamic Navigation (`openSidebarSection`)**:
   ```java
   public void openSidebarSection(String menuLabel, String adminOrSuperAdminSubpath) {
       By sidebarLinkBy = By.xpath("//a[.//span[normalize-space()='" + menuLabel + "']]");
       List<WebElement> matches = driver.findElements(sidebarLinkBy);
       for (WebElement link : matches) {
           if (link.isDisplayed()) {
               waitUtils.scrollIntoView(link);
               waitUtils.clickElement(link);
               return;
           }
       }
       String currentUrl = driver.getCurrentUrl();
       String rolePrefix = currentUrl.contains("/super-admin") ? "/super-admin"
               : (currentUrl.contains("/manager") ? "/manager" : "/admin");
       String base = currentUrl.split("#")[0].replaceAll("/(admin|super-admin|manager).*", "");
       driver.get(base + rolePrefix + adminOrSuperAdminSubpath);
   }
   ```
2. **Backdrop & Modal Cleanups (`dismissAnyOpenModal`)**:
   Automatically dismisses open modals and waits for modal backdrop disappearance (`bg-black/60` or `backdropFadeIn`).
3. **Synchronization Delegation**:
   Delegates all waits to the protected `WaitUtils waitUtils` instance.

---

## 3. Explicit Synchronization Model: `WaitUtils.java`

`WaitUtils.java` (located at `src/main/java/indus/utils/WaitUtils.java`) provides the single source of truth for synchronization, enforcing a strict rule against writing inline `WebDriverWait` inside Page Objects:

```mermaid
flowchart TD
    MethodCall["Page Object Method Call"] --> WaitEngine["indus.utils.WaitUtils (wait = new WebDriverWait(driver, Duration.ofSeconds(10)))"]
    
    WaitEngine --> V["waitForVisibility(By | WebElement | List&lt;WebElement&gt;)"]
    WaitEngine --> C["waitForClickable(By | WebElement)"]
    WaitEngine --> I["waitForInvisibility(By | WebElement)"]
    WaitEngine --> B["waitForBackdropToDisappear()<br/>(//div[contains(@class,'bg-black/60')])"]
    WaitEngine --> RC["clickElement(WebElement | By)<br/>(Handles ElementClickInterceptedException with JS Click fallback)"]
    WaitEngine --> D["waitUntil(Function&lt;? super WebDriver, T&gt; isTrue)<br/>(Dynamic composite condition evaluation)"]
```

### Key Methods in `WaitUtils.java`
- `waitForVisibility(WebElement element)` / `waitForVisibility(By locator)`: Explicit wait for DOM visibility.
- `waitForClickable(WebElement element)` / `waitForClickable(By locator)`: Explicit wait until element is enabled and visible.
- `waitForInvisibility(By locator)`: Returns `boolean` confirming element detached or hidden.
- `waitForBackdropToDisappear()`: Waits for modal masking backdrops (`bg-black/60` or `backdropFadeIn`) to clear.
- `clickElement(WebElement element)`: Resilient click logic that waits for backdrops to clear, attempts standard click, catches `ElementClickInterceptedException`, and falls back to JavaScript click (`clickUsingJS`).
- `waitUntil(Function<? super WebDriver, T> isTrue)`: Reuses the single wait instance for composite conditions (e.g. alert checks, dynamic table refreshes).

---

## 4. Toast Notification Engine: `ToastUtils.java` & `ToastResponse.java`

The application utilizes **Sonner** toast notifications (`//li[@data-sonner-toast]`). The framework standardizes alert capture using a strongly typed response model.

```mermaid
sequenceDiagram
    participant Test as Test Method (e.g., SuperAdminTest)
    participant POM as Page Object (e.g., AccessControlPage)
    participant Toast as ToastUtils.java
    participant Resp as ToastResponse.java
    participant UI as Browser DOM (Sonner Toast)

    POM->>UI: Action executed (e.g., deleteRole())
    UI-->>UI: Sonner toast rendered in DOM (data-sonner-toast)
    Test->>Toast: captureToast()
    Toast->>UI: waitUtils.waitForVisibility(//li[@data-sonner-toast])
    Toast->>Toast: Extract type attribute ('data-type' or class 'bg-status-pass')
    Toast->>Toast: Extract text content
    Toast->>Resp: new ToastResponse(message, type)
    Resp-->>Test: toast (type, message)
    Test->>Test: Assert.assertEquals(toast.getType(), "SUCCESS")
    Test->>Test: Assert.assertTrue(toast.getMessage().contains("Role deleted"))
    Test->>Toast: waitForToastToDisappear()
    Toast->>UI: waitUtils.waitForInvisibility(//li[@data-sonner-toast])
```

---

## 5. Domain Page Object Catalog (29 Page Objects)

### 5.1. Authentication Page Object
- **`LoginPage.java`** (`indus.pageobjects.admin`):
  Handles Email/Password sign in, Phone/OTP sign in, 2FA numeric box entry, Active Session Limit modal handling (`handleActiveSessionsIfPresent()`), and user logout (`signOutFromPortal()`).

### 5.2. SuperAdmin Domain (`indus.pageobjects.superadmin`)
- **`AccessControlPage.java`**: Full tab navigation (`clickRolesTab()`, `clickPeopleTab()`, `clickActivityLogTab()`), custom role creation button, custom role search, and deletion lifecycle (`deleteRole()`, `waitForRoleRemoved()`).
- **`RoleEditorPage.java`**: Custom role permissions matrix, tab switching (`clickPermissionsTab()`, `clickUsersTab()`), feature checkbox toggling, and change persistence (`clickSaveChanges()`).
- **`NewRoleModal.java`**: Custom role modal, role name input, duplicate error capture (`getErrorMessage()`).
- **`CascadeConfirmModal.java`**: 409 permission dependency confirmation modal handling (`clickConfirmCascade()`).
- **`ActivityLogPage.java`**: Portal audit feed, category filter chips (`selectFilterTab()`), audit search, export button verification.

### 5.3. Admin Domain (`indus.pageobjects.admin`)
- **Master Taxonomies (8 Classes)**:
  `Department`, `Designation`, `TowerTypes`, `National`, `Circle`, `Cluster`, `District`, `Site`.
  All 8 classes implement the standardized lifecycle methods:
  - `create<Entity>(name)`
  - `edit<Entity>(currentName, newName, desc)`
  - `deactivate<Entity>(name)`
  - `activate<Entity>(name)`
  - `delete<Entity>(name, reason)` (with minimum 10-character reason audit dialog)
  - `waitFor<Entity>ToDisappear(name)`
- **Content Management & Governance**:
  - `Courses.java`: Course search, card actions (`archiveCourse()`, `unarchiveCourse()`, edit).
  - `Group.java`: Group creation with topic dropdown/creation, course assignment/unassignment, employee assignment/unassignment, mass SMS/email triggers, deactivation, and deletion.
  - `Users.java`: User directory search, action menu, `deactivateUser()`, `activateUser()`.
  - `Assessments.java` & `QuestionBank.java`: Assessment setup, passing scores, question bank authoring.
  - `AssignTraining.java`: Assign training workflows by user, group, department, geography.
  - `Organogram.java`: 4-way switcher (`clickListView()`, `clickOrgChartView()`, `clickTableView()`, `clickCanvasView()`).
  - `RecoveryCenter.java`: Tabs (`selectDeletedItemsTab()`, `selectRestoredHistoryTab()`) and type filter chips (`filterByType()`).
  - `RaiseTicket.java`: Support ticket triage status tabs (`selectStatusTab()`), search, and modal handling.
  - `SkillMatrix.java`: Competency matrix hero and Coming Soon status badge verification.
  - `Profile.java`: Personal Information display, 2FA status, and Change Password modal.
  - `Overview.java`, `Reports.java`, `Events.java`, `Feedback.java`: Analytics, compliance exports, safety calendar, and rating audits.

### 5.4. Manager Domain (`indus.pageobjects.manager`)
- **`ManagerTeamPage.java`**: Team directory, status filters (`Overdue`, `In Progress`, `Compliant`, `Not Enrolled`, `All`), member search.
- **`MemberDetailPage.java`**: Learner profile drilldown, course assignment, course unassignment, reminder notification triggers.
- **`ManagerAssessmentViewPage.java`**: Team assessment score verification.
- **`ManagerOverview.java`**: Manager dashboard metrics.

### 5.5. Learner Domain (`indus.pageobjects.learner`)
- **`LearnerAccessPage.java`**: Verifies mobile-first barrier (`"Use the mobile app"`), restricted route redirection (`/admin/*`, `/manager/*`, `/super-admin/*`).
- **`LearnerProfileModal.java`**: Mobile profile and APK download link validation.
