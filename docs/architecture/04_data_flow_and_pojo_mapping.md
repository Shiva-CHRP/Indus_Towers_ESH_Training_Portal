# 04 - Data Flow & POJO Mapping Architecture

> **Components**: JSON Fixtures, `TestDataUtil.java`, `indus.pojo.*`  
> **Repository Path**: `src/main/resources/testdata/`, `src/main/java/indus/pojo/`, `src/main/java/indus/utils/TestDataUtil.java`  
> **Status**: Verified Implementation  

---

## 1. End-to-End Test Data Flow Architecture

The framework separates test data definition from test code logic. JSON fixtures act as the single source of truth, parsed into Java models via Jackson `ObjectMapper`, and passed into TestNG methods and Page Objects.

```mermaid
sequenceDiagram
    participant Disk as JSON Fixture<br/>(src/main/resources/testdata/*.json)
    participant Reader as AppPaths.java<br/>(openResource / resolveExistingFile)
    participant Parser as TestDataUtil.java<br/>(Jackson ObjectMapper)
    participant POJO as POJO Model<br/>(indus.pojo.*)
    participant Test as TestNG Test Class<br/>(indus.tests.*)
    participant POM as Page Object<br/>(indus.pageobjects.*)
    participant DOM as Browser DOM<br/>(Staging Portal)

    Disk->>Reader: Load InputStream
    Reader->>Parser: Stream raw JSON bytes
    Parser->>POJO: mapper.readValue(stream, ModelClass.class)
    POJO-->>Test: strongly-typed data object
    Test->>Test: Build dynamic names (e.g. name + "-" + UNIQUE_SUFFIX)
    Test->>POM: pageObject.createEntity(pojo.getName(), ...)
    POM->>DOM: Type into input fields & submit
    POM->>DOM: Capture Sonner alert response
    Test->>POM: pageObject.deleteEntity(name, pojo.getDeleteReason())
    POM->>DOM: Modal reason input & submit
```

---

## 2. TestDataUtil Implementation (`src/main/java/indus/utils/TestDataUtil.java`)

`TestDataUtil` uses a shared Jackson `ObjectMapper` instance with `DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES` disabled, providing backward compatibility when JSON schemas expand.

```java
public class TestDataUtil {
    private static final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public static DepartmentData[] getDepartmentData() {
        return read("testdata/departmentHierarchy.json", DepartmentData[].class);
    }

    public static DesignationData[] getDesignationData() {
        return read("testdata/designationHierarchy.json", DesignationData[].class);
    }

    public static TowerTypeData[] getTowerTypeData() {
        return read("testdata/towerTypeHierarchy.json", TowerTypeData[].class);
    }

    public static NationalData[] getNationalData() {
        return read("testdata/geographyHierarchy.json", "national", NationalData[].class);
    }

    public static RoleData getSingleRoleData() {
        return read("testdata/testdata.json", "superAdminRoles", RoleData.class);
    }

    public static CourseData getCourseData() {
        return read("testdata/coursesData.json", CourseData.class);
    }

    public static GroupData getGroupData() {
        return read("testdata/groupsData.json", GroupData.class);
    }
}
```

---

## 3. POJO Data Models Catalog (21 Models in `indus.pojo`)

| Category | POJO Class | Source JSON File | Mapped Attributes |
| :--- | :--- | :--- | :--- |
| **Master Taxonomy** | `DepartmentData.java` | `departmentHierarchy.json` | `departmentName`, `updatedDepartmentName`, `description`, `updatedDescription`, `deleteReason` |
| **Master Taxonomy** | `DesignationData.java` | `designationHierarchy.json` | `designationName`, `updatedDesignationName`, `description`, `updatedDescription`, `deleteReason` |
| **Master Taxonomy** | `TowerTypeData.java` | `towerTypeHierarchy.json` | `towerTypeName`, `updatedTowerTypeName`, `description`, `updatedDescription`, `deleteReason` |
| **Master Geography** | `NationalData.java` | `geographyHierarchy.json` | `nationalName`, `updatedNationalName`, `description`, `updatedDescription`, `deleteReason`, `circles` |
| **Master Geography** | `CircleData.java` | `geographyHierarchy.json` | `circleName`, `updatedCircleName`, `description`, `updatedDescription`, `deleteReason`, `clusters` |
| **Master Geography** | `ClusterData.java` | `geographyHierarchy.json` | `clusterName`, `updatedClusterName`, `description`, `updatedDescription`, `deleteReason`, `districts` |
| **Master Geography** | `DistrictData.java` | `geographyHierarchy.json` | `districtName`, `updatedDistrictName`, `description`, `updatedDescription`, `deleteReason`, `sites` |
| **Master Geography** | `SiteData.java` | `geographyHierarchy.json` | `siteName`, `updatedSiteName`, `description`, `updatedDescription`, `deleteReason` |
| **Governance** | `RoleData.java` | `testdata.json` / `rolesData.json` | `roleName`, `description`, `templateName`, `expectedDuplicateError`, `permissions` |
| **User Mgmt** | `UserData.java` | `usersData.json` | `name`, `email`, `role`, `department`, `designation`, `phone`, `status` |
| **Content Mgmt** | `CourseData.java` | `coursesData.json` | `courseTitle`, `updatedCourseTitle`, `description`, `category`, `duration`, `tags` |
| **Content Mgmt** | `GroupData.java` | `groupsData.json` | `groupTitle`, `updatedGroupTitle`, `topic`, `description`, `assignedLearners`, `assignedCourses` |
| **Assessments** | `AssessmentData.java` | `assessmentsData.json` | `title`, `category`, `passPercentage`, `durationMinutes`, `questionCount` |
| **Assessments** | `QuestionBankData.java`| `questionBankData.json` | `questionText`, `questionType`, `options`, `correctAnswer`, `marks` |
| **Assignments** | `AssignTrainingData.java`| `assignTrainingData.json` | `trainingType`, `targetEntity`, `deadlineDays`, `mandatory` |
| **Manager Portal**| `ManagerTeamData.java` | `managerTeamData.json` | `searchMemberName`, `remindNote`, `statusFilters` |
| **Learner Portal**| `LearnerData.java` | `learnerData.json` | `apkFileName`, `expectedRejectionMessage`, `restrictedRoutes` |
| **Support** | `SupportTicketData.java`| `supportTicketsData.json` | `subject`, `category`, `description`, `priority` |
| **Insights** | `FeedbackData.java` | `feedbackData.json` | `category`, `comment`, `rating` |
| **Calendar** | `EventData.java` | `eventsData.json` | `eventTitle`, `eventType`, `startDate`, `location`, `capacity` |
| **Auth Matrix** | `LoginValidationData.java`| `testdata.json` | `validEmail`, `validPassword`, `invalidPassword`, `nonExistentEmail`, `staticOtp` |

---

## 4. Sample JSON Fixture Structures

### 4.1. Master Taxonomy Fixture (`departmentHierarchy.json`)
```json
[
  {
    "departmentName": "Operations & Maintenance",
    "updatedDepartmentName": "Global Operations & Safety",
    "description": "Core field tower operations and equipment maintenance division.",
    "updatedDescription": "Comprehensive field tower operations and high-altitude safety division.",
    "deleteReason": "Decommissioning legacy operational taxonomy per Q4 audit compliance."
  }
]
```

### 4.2. SuperAdmin Role Matrix Fixture (`testdata.json`)
```json
{
  "superAdminRoles": {
    "roleName": "Regional Safety Auditor",
    "description": "Custom role for periodic auditing of site safety checklists and compliance logs.",
    "templateName": "Organisation",
    "expectedDuplicateError": "A role with this name already exists",
    "permissions": [
      "View Assessments",
      "Export Compliance Reports",
      "Access Recovery Center"
    ]
  }
}
```

---

## 5. Architectural Invariants for Test Data Handling

1. **Unique Suffix Policy**: To prevent test data collision during concurrent runs, tests append a runtime timestamp suffix:
   ```java
   private static final String UNIQUE_SUFFIX = String.valueOf(System.currentTimeMillis() % 100000);
   private static final String TEST_ROLE_NAME = roleData.getRoleName() + "-" + UNIQUE_SUFFIX;
   ```
2. **Audit Reason Requirement**: The staging application mandates minimum 10-character deletion audit reasons. All POJOs define a compliant `deleteReason` ($\ge 10$ characters).
3. **No Direct Hardcoding**: All test credentials, messages, error strings, and entity titles must originate from `testdata/*.json` or `ConfigReader`.
