package indus.tests;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import indus.annotations.TestInfo;
import indus.listener.Listener;
import indus.pojo.CircleData;
import indus.pojo.ClusterData;
import indus.pojo.DepartmentData;
import indus.pojo.DesignationData;
import indus.pojo.DistrictData;
import indus.pojo.NationalData;
import indus.pojo.SiteData;
import indus.pojo.TowerTypeData;
import indus.testcomponents.BaseTest;
import indus.utils.AssertUtils;
import indus.utils.TestDataUtil;
import indus.utils.ToastResponse;

@Listeners(Listener.class)
public class AdminPortalTest extends BaseTest {
	String DepartmentName = "Safety Operations";
	String DesignationName = "Site Safety Engineer";
	String TowerTypeName = "Ground Based Tower (GBT)";
	String NationalName = "India";
	String CircleName = "South East";
	String ClusterName = "Andhra Pradesh";
	String DistrictName = "Visakhapatnam";
	String SiteName = "Visakhapatnam";

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression"})
	@TestInfo(module = "Login", description = "Login using valid Email and Password", priority = "Critical")
	public void login() {
		loginPage.loginByEmail();
		loginPage.enterUserEmail(TestDataUtil.getData("loginValidation.validLogin.useremail"));
		loginPage.enterPassword(TestDataUtil.getData("loginValidation.validLogin.password"));
		loginPage.clickLogin();
		boolean evicted = loginPage.handleActiveSessionsIfPresent();
		if (!evicted) {
			ToastResponse toast = toastUtils.captureToast();
			String toastType = toast.getType();
			String toastMessage = toast.getMessage();
			if ("success".equalsIgnoreCase(toastType)) {
				softAssert.assertTrue(toastMessage.toLowerCase().contains("login successful"),
						"Success toast mismatch: " + toastMessage);
			} else if ("error".equalsIgnoreCase(toastType)) {
				softAssert.fail("Toast not displayed or locator not matching UI");
			}
		}
		toastUtils.waitForToastToDisappear();
		String actualText = loginPage.adminOverallCompliance();
		softAssert.assertEquals(actualText, "OVERALL COMPLIANCE", "Overview Loaded Successfully");
	}

	// ── 1. Department ────────────────────────────────────────────────────
	@Test(priority = 2, groups = {"Regression"})
	@TestInfo(module = "Department", description = "Verify Department menu is displayed.", priority = "Critical")
	public void department_Menu_Validations() {
		String departmentMenu = department.departmentMenu();
		softAssert.assertEquals(departmentMenu, "Department", "Department Loaded Successfully in Sidebar");
	}

	@Test(priority = 3, groups = {"Regression"})
	@TestInfo(module = "Department", description = "Verify navigation to the Department Screen.", priority = "Critical")
	public void department_Navigation_Validations() {
		department.goToDepartment();
		String screenName = department.departmentScreenName();
		softAssert.assertEquals(screenName, "Departments", "Department Screen Loaded Successfully.");
	}

	@Test(priority = 4, groups = {"Sanity", "Regression"})
	@TestInfo(module = "Department", description = "Verify Add Department popup opens.", priority = "Critical")
	public void department_Add_Popup() {
		department.goToDepartment();
		AssertUtils.assertEquals(department.departmentAddButtonEnable(), true, "Add Department button is enabled.");
		department.clickAddDepartment();
		String addDepartmentModel = department.addDepartmentModel();
		softAssert.assertEquals(addDepartmentModel, "Add Department", "Add Department Model is Opened");
		softAssert.assertEquals(department.departmentTitle(), true, "Add Department button is enabled.");
		department.cancelAddDepartment();
	}

	@Test(priority = 5, dataProvider = "departmentHierarchy", groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(module = "Department", description = "Verify a department can be created with valid data", priority = "Critical")
	public void department_Creation(DepartmentData data) {
		department.goToDepartment();
		DepartmentName = data.getDepartmentName();
		boolean exists = department.isDepartmentPresent("Title", DepartmentName);
		if (!exists) {
			department.clickAddDepartment();
			department.inputDepartmentTitle(DepartmentName);
			department.createDeaprtment();
			ToastResponse toast = toastUtils.captureToast();
			String toastType = toast.getType();
			String toastMessage = toast.getMessage();

			toastUtils.verifyToast(softAssert, toast, "Department added",
					"A department titled '" + DepartmentName + "' already exists.");
			department.cancelAddDepartment();
		} else {
			softAssert.assertTrue(exists, "Department Already exists in the Table");
		}
	}

	@Test(priority = 6, groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(module = "Department", description = "Verify department appears in the grid after creation", priority = "Critical")
	public void department_Appears_In_Table() {
		boolean exists = department.isDepartmentPresent("Title", DepartmentName);
		softAssert.assertTrue(exists, "Department should exist in the Table");
		softAssert.assertAll();
	}

	@Test(priority = 7, groups = {"Regression"})
	@TestInfo(module = "Department", description = "Verify Add Department submit is disabled when title is blank or whitespace", priority = "P2")
	public void department_Empty_Title_Negative_Validation() {
		department.goToDepartment();
		department.clickAddDepartment();
		department.clearDepartmentTitle();
		softAssert.assertTrue(department.addDepartmentButtonDisable(), "Submit button should be disabled for empty title");
		department.cancelAddDepartment();
	}

	@Test(priority = 8, groups = {"Regression"})
	@TestInfo(module = "Department", description = "Verify duplicate department title creation displays error notification", priority = "P2")
	public void department_Duplicate_Creation_Negative_Validation() {
		department.goToDepartment();
		if (DepartmentName != null && !DepartmentName.isEmpty()) {
			department.clickAddDepartment();
			department.inputDepartmentTitle(DepartmentName);
			department.createDeaprtment();

			try {
				ToastResponse toast = toastUtils.captureToast();
				softAssert.assertEquals(toast.getType(), "ERROR", "Toast type should be ERROR for duplicate department");
				softAssert.assertTrue(toast.getMessage().toLowerCase().contains("already exists") 
						|| toast.getMessage().toLowerCase().contains("could not save"), "Toast should report duplicate name conflict");
				toastUtils.waitForToastToDisappear();
			} catch (Exception ignored) {}

			department.cancelAddDepartment();
		}
	}

	@Test(priority = 9, groups = {"Regression"})
	@TestInfo(module = "Department", description = "Verify department title length boundary enforcement at 80 characters", priority = "P3")
	public void department_Length_Boundary_Validation() {
		department.goToDepartment();
		department.clickAddDepartment();
		String longTitle = "A".repeat(100);
		department.inputDepartmentTitle(longTitle);
		String actualValue = department.getDepartmentTitleValue();
		softAssert.assertTrue(actualValue.length() <= 80, "Department title should be truncated to max 80 characters");
		department.cancelAddDepartment();
	}

	@Test(priority = 10, dataProvider = "departmentHierarchy", groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(module = "Department", description = "Verify Department edit and delete lifecycle with audit reason", priority = "Critical")
	public void department_Edit_And_Delete_Validation(DepartmentData data) {
		department.goToDepartment();
		String testDept = "Dept_" + UNIQUE_SUFFIX;
		String updatedDept = "Dept_Upd_" + UNIQUE_SUFFIX;
		String initialDesc = data.getDescription() != null ? data.getDescription() : "Initial department test description";
		String updatedDesc = data.getUpdatedDescription() != null ? data.getUpdatedDescription() : "Updated department test description";
		String reason = data.getDeleteReason() != null ? data.getDeleteReason() : "Automated cleanup of test department";

		// 1. Create test entity
		department.clickAddDepartment();
		department.inputDepartmentTitle(testDept);
		department.inputDepartmentDescription(initialDesc);
		department.createDeaprtment();
		toastUtils.waitForToastToDisappear();
		department.cancelAddDepartment();

		boolean created = department.isDepartmentPresent("Title", testDept);
		softAssert.assertTrue(created, "Created department should appear in table");

		// 2. Edit entity
		if (created) {
			department.editDepartment(testDept, updatedDept, updatedDesc);
			toastUtils.waitForToastToDisappear();
			boolean edited = department.isDepartmentPresent("Title", updatedDept);
			softAssert.assertTrue(edited, "Updated department should appear in table");

			// 3. Deactivate entity
			department.deactivateDepartment(updatedDept);
			toastUtils.waitForToastToDisappear();

			// 4. Activate entity
			department.activateDepartment(updatedDept);
			toastUtils.waitForToastToDisappear();

			// 5. Delete entity with audit reason
			department.deleteDepartment(updatedDept, reason);
			toastUtils.waitForToastToDisappear();
			boolean disappeared = department.waitForDepartmentToDisappear(updatedDept);
			softAssert.assertTrue(disappeared, "Deleted department should no longer appear in table");
		}
		softAssert.assertAll();
	}

	// ── 2. Designation ───────────────────────────────────────────────────
	@Test(priority = 11, groups = {"Regression"})
	@TestInfo(module = "Designation", description = "Verify Designation menu is displayed.", priority = "Critical")
	public void designation_Menu_Validations() {
		String designationMenu = designation.designationMenu();
		softAssert.assertEquals(designationMenu, "Designation", "Designation Loaded Successfully in Sidebar");
	}

	@Test(priority = 12, groups = {"Regression"})
	@TestInfo(module = "Designation", description = "Verify navigation to the Designation Screen.", priority = "Critical")
	public void designation_Navigation_Validations() {
		designation.goToDesignation();
		String screenName = designation.designationScreenName();
		softAssert.assertEquals(screenName, "Designations", "Designation Screen Loaded Successfully.");
	}

	@Test(priority = 13, groups = {"Regression"})
	@TestInfo(module = "Designation", description = "Verify Add Designation popup opens.", priority = "Critical")
	public void designation_Add_Popup() {
		AssertUtils.assertEquals(designation.designationAddButtonEnable(), true, "Add Designation button is enabled.");
		designation.clickAddDesignation();
		String addDesignationModel = designation.addDesignationModel();
		softAssert.assertEquals(addDesignationModel, "Add Designation", "Add Designation Model is Opened");
		softAssert.assertEquals(designation.designationTitle(), true, "Add Designation button is enabled.");
		designation.cancelAddDesignation();
	}

	@Test(priority = 14, dataProvider = "designationHierarchy", groups = {"Smoke", "Regression"})
	@TestInfo(module = "Designation", description = "Verify a Designation can be created with valid data", priority = "Critical")
	public void designation_Creation(DesignationData data) {
		designation.goToDesignation();
		DesignationName = data.getDesignationName();
		boolean exists = designation.isDesignationPresent("Title", DesignationName);
		if (!exists) {
			designation.clickAddDesignation();
			designation.inputDesignationTitle(DesignationName);
			designation.createDesignation();
			ToastResponse toast = toastUtils.captureToast();
			String toastType = toast.getType();
			String toastMessage = toast.getMessage();
			toastUtils.verifyToast(softAssert, toast, "Designation added",
					"A designation titled '" + DesignationName + "' already exists.");
			designation.cancelAddDesignation();
		} else {
			softAssert.assertTrue(exists, "Designation Already exists in the Table");
		}
	}

	@Test(priority = 15, groups = {"Regression"})
	@TestInfo(module = "Designation", description = "Verify Designation appears in the grid after creation", priority = "Critical")
	public void designation_Appears_In_Table() {
		boolean exists = designation.isDesignationPresent("Title", DesignationName);
		softAssert.assertTrue(exists, "Designation Already exists in the Table");
		softAssert.assertAll();
	}

	@Test(priority = 16, dataProvider = "designationHierarchy", groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(module = "Designation", description = "Verify Designation edit and delete lifecycle with audit reason", priority = "Critical")
	public void designation_Edit_And_Delete_Validation(DesignationData data) {
		designation.goToDesignation();
		String testDesig = "Desig_" + UNIQUE_SUFFIX;
		String updatedDesig = "Desig_Upd_" + UNIQUE_SUFFIX;
		String initialDesc = data.getDescription() != null ? data.getDescription() : "Initial designation test description";
		String updatedDesc = data.getUpdatedDescription() != null ? data.getUpdatedDescription() : "Updated designation test description";
		String reason = data.getDeleteReason() != null ? data.getDeleteReason() : "Automated cleanup of test designation";

		// 1. Create test entity
		designation.clickAddDesignation();
		designation.inputDesignationTitle(testDesig);
		designation.inputDesignationDescription(initialDesc);
		designation.createDesignation();
		toastUtils.waitForToastToDisappear();
		designation.cancelAddDesignation();

		boolean created = designation.isDesignationPresent("Title", testDesig);
		softAssert.assertTrue(created, "Created designation should appear in table");

		// 2. Edit entity
		if (created) {
			designation.editDesignation(testDesig, updatedDesig, updatedDesc);
			toastUtils.waitForToastToDisappear();
			boolean edited = designation.isDesignationPresent("Title", updatedDesig);
			softAssert.assertTrue(edited, "Updated designation should appear in table");

			// 3. Deactivate entity
			designation.deactivateDesignation(updatedDesig);
			toastUtils.waitForToastToDisappear();

			// 4. Activate entity
			designation.activateDesignation(updatedDesig);
			toastUtils.waitForToastToDisappear();

			// 5. Delete entity with audit reason
			designation.deleteDesignation(updatedDesig, reason);
			toastUtils.waitForToastToDisappear();
			boolean disappeared = designation.waitForDesignationToDisappear(updatedDesig);
			softAssert.assertTrue(disappeared, "Deleted designation should no longer appear in table");
		}
		softAssert.assertAll();
	}

	// ── 3. Tower Type ────────────────────────────────────────────────────
	@Test(priority = 17, groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(module = "Tower Type", description = "Verify Tower Type menu is displayed.", priority = "Critical")
	public void tower_Type_Menu_Validations() {
		String towerTypeMenu = towerTypes.towerTypeMenu();
		softAssert.assertEquals(towerTypeMenu, "Tower Type", "Designation Loaded Successfully in Sidebar");
	}

	@Test(priority = 18, groups = {"Regression"})
	@TestInfo(module = "Tower Type", description = "Verify navigation to the Tower Type Screen.", priority = "Critical")
	public void tower_Type_Navigation_Validations() {
		towerTypes.goToTowerType();
		String screenName = towerTypes.towerTypeScreenName();
		softAssert.assertEquals(screenName, "Tower Types", "Tower Types Screen Loaded Successfully.");
	}

	@Test(priority = 19, groups = {"Regression"})
	@TestInfo(module = "Tower Type", description = "Verify Add Tower Type popup opens.", priority = "Critical")
	public void tower_Type_Add_Popup() {
		AssertUtils.assertEquals(towerTypes.towerTypeAddButtonEnable(), true, "Add Tower Type button is enabled.");
		towerTypes.clickAddTowerType();
		String addTowerTypesModel = towerTypes.addTowerTypeModel();
		softAssert.assertEquals(addTowerTypesModel, "Add Tower Type", "Add Tower Type Model is Opened");
		softAssert.assertEquals(towerTypes.towerTypeTitle(), true, "Add Tower Type button is enabled.");
		towerTypes.cancelAddTowerType();
	}

	@Test(priority = 20, dataProvider = "towerTypeHierarchy", groups = {"Smoke", "Regression"})
	@TestInfo(module = "Tower Type", description = "Verify a Tower Type can be created with valid data", priority = "Critical")
	public void tower_Type_Creation(TowerTypeData data) {
		towerTypes.goToTowerType();
		TowerTypeName = data.getTowerTypeName();
		boolean exists = towerTypes.isTowerTypePresent("Title", TowerTypeName);
		if (!exists) {
			towerTypes.clickAddTowerType();
			towerTypes.inputTowerTypeTitle(TowerTypeName);
			towerTypes.createTowerType();
			ToastResponse toast = toastUtils.captureToast();
			String toastType = toast.getType();
			String toastMessage = toast.getMessage();
			toastUtils.verifyToast(softAssert, toast, "Tower Type added",
					"A tower type titled '" + TowerTypeName + "' already exists.");
			towerTypes.cancelAddTowerType();
		} else {
			softAssert.assertTrue(exists, "Tower Type Already exists in the Table");
		}
	}

	@Test(priority = 21, groups = {"Regression"})
	@TestInfo(module = "Tower Type", description = "Verify Tower Type appears in the grid after creation", priority = "Critical")
	public void tower_Type_Appears_In_Table() {
		boolean exists = towerTypes.isTowerTypePresent("Title", TowerTypeName);
		softAssert.assertTrue(exists, "Tower Type Already exists in the Table");
		softAssert.assertAll();
	}

	@Test(priority = 22, dataProvider = "towerTypeHierarchy", groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(module = "Tower Type", description = "Verify Tower Type edit and delete lifecycle with audit reason", priority = "Critical")
	public void tower_Type_Edit_And_Delete_Validation(TowerTypeData data) {
		towerTypes.goToTowerType();
		String testTower = "Tower_" + UNIQUE_SUFFIX;
		String updatedTower = "Tower_Upd_" + UNIQUE_SUFFIX;
		String initialDesc = data.getDescription() != null ? data.getDescription() : "Initial tower type test description";
		String updatedDesc = data.getUpdatedDescription() != null ? data.getUpdatedDescription() : "Updated tower type test description";
		String reason = data.getDeleteReason() != null ? data.getDeleteReason() : "Automated cleanup of test tower type";

		// 1. Create test entity
		towerTypes.clickAddTowerType();
		towerTypes.inputTowerTypeTitle(testTower);
		towerTypes.inputTowerTypeDescription(initialDesc);
		towerTypes.createTowerType();
		toastUtils.waitForToastToDisappear();
		towerTypes.cancelAddTowerType();

		boolean created = towerTypes.isTowerTypePresent("Title", testTower);
		softAssert.assertTrue(created, "Created tower type should appear in table");

		// 2. Edit entity
		if (created) {
			towerTypes.editTowerType(testTower, updatedTower, updatedDesc);
			toastUtils.waitForToastToDisappear();
			boolean edited = towerTypes.isTowerTypePresent("Title", updatedTower);
			softAssert.assertTrue(edited, "Updated tower type should appear in table");

			// 3. Deactivate entity
			towerTypes.deactivateTowerType(updatedTower);
			toastUtils.waitForToastToDisappear();

			// 4. Activate entity
			towerTypes.activateTowerType(updatedTower);
			toastUtils.waitForToastToDisappear();

			// 5. Delete entity with audit reason
			towerTypes.deleteTowerType(updatedTower, reason);
			toastUtils.waitForToastToDisappear();
			boolean disappeared = towerTypes.waitForTowerTypeToDisappear(updatedTower);
			softAssert.assertTrue(disappeared, "Deleted tower type should no longer appear in table");
		}
		softAssert.assertAll();
	}

	// ── 4. National ──────────────────────────────────────────────────────
	@Test(priority = 23, groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(module = "National", description = "Verify National menu is displayed.", priority = "Critical")
	public void national_Menu_Validations() {
		String nationalMenu = national.nationalMenu();
		softAssert.assertEquals(nationalMenu, "National", "National Loaded Successfully in Sidebar");
	}

	@Test(priority = 24, groups = {"Regression"})
	@TestInfo(module = "National", description = "Verify navigation to the National Screen.", priority = "Critical")
	public void national_Navigation_Validations() {
		national.goToNational();
		String screenName = national.nationalScreenName();
		softAssert.assertEquals(screenName, "Nationals", "National Screen Loaded Successfully.");
	}

	@Test(priority = 25, groups = {"Regression"})
	@TestInfo(module = "National", description = "Verify Add National popup opens.", priority = "Critical")
	public void national_Add_Popup() {
		AssertUtils.assertEquals(national.nationalAddButtonEnable(), true, "Add National button is enabled.");
		national.clickAddNational();
		String addNationalModel = national.addNationalModel();
		softAssert.assertEquals(addNationalModel, "Add National", "Add National Model is Opened");
		softAssert.assertEquals(national.nationalTitle(), true, "Add National button is enabled.");
		national.cancelAddNational();
	}

	@Test(priority = 26, dataProvider = "nationalDataProvider", groups = {"Smoke", "Regression"})
	@TestInfo(module = "National", description = "Verify a National can be created with valid data", priority = "Critical")
	public void national_Creation(NationalData data) {
		national.goToNational();
		NationalName = data.getNationalName();
		boolean exists = national.isNationalPresent("Title", NationalName);
		if (!exists) {
			national.clickAddNational();
			national.inputNationalTitle(NationalName);
			national.createNational();
			ToastResponse toast = toastUtils.captureToast();
			String toastType = toast.getType();
			String toastMessage = toast.getMessage();
			toastUtils.verifyToast(softAssert, toast, "National added",
					"A national titled '" + NationalName + "' already exists.");
			national.cancelAddNational();
		} else {
			softAssert.assertTrue(exists, "National Already exists in the Table");
		}
	}

	@Test(priority = 27, groups = {"Regression"})
	@TestInfo(module = "National", description = "Verify National appears in the grid after creation", priority = "Critical")
	public void national_Appears_In_Table() {
		boolean exists = national.isNationalPresent("Title", NationalName);
		softAssert.assertTrue(exists, "National Already exists in the Table");
		softAssert.assertAll();
	}

	@Test(priority = 28, dataProvider = "nationalDataProvider", groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(module = "National", description = "Verify National edit and delete lifecycle with audit reason", priority = "Critical")
	public void national_Edit_And_Delete_Validation(NationalData data) {
		national.goToNational();
		String testNat = "Nat_" + UNIQUE_SUFFIX;
		String updatedNat = "Nat_Upd_" + UNIQUE_SUFFIX;
		String initialDesc = data.getDescription() != null ? data.getDescription() : "Initial national test description";
		String updatedDesc = data.getUpdatedDescription() != null ? data.getUpdatedDescription() : "Updated national test description";
		String reason = data.getDeleteReason() != null ? data.getDeleteReason() : "Automated cleanup of test national";

		// 1. Create test entity
		national.clickAddNational();
		national.inputNationalTitle(testNat);
		national.inputNationalDescription(initialDesc);
		national.createNational();
		toastUtils.waitForToastToDisappear();
		national.cancelAddNational();

		boolean created = national.isNationalPresent("Title", testNat);
		softAssert.assertTrue(created, "Created national should appear in table");

		// 2. Edit entity
		if (created) {
			national.editNational(testNat, updatedNat, updatedDesc);
			toastUtils.waitForToastToDisappear();
			boolean edited = national.isNationalPresent("Title", updatedNat);
			softAssert.assertTrue(edited, "Updated national should appear in table");

			// 3. Deactivate entity
			national.deactivateNational(updatedNat);
			toastUtils.waitForToastToDisappear();

			// 4. Activate entity
			national.activateNational(updatedNat);
			toastUtils.waitForToastToDisappear();

			// 5. Delete entity with audit reason
			national.deleteNational(updatedNat, reason);
			toastUtils.waitForToastToDisappear();
			boolean disappeared = national.waitForNationalToDisappear(updatedNat);
			softAssert.assertTrue(disappeared, "Deleted national should no longer appear in table");
		}
		softAssert.assertAll();
	}

	// ── 5. Circle ────────────────────────────────────────────────────────
	@Test(priority = 29, groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(module = "Circle", description = "Verify Circle menu is displayed.", priority = "Critical")
	public void circle_Menu_Validations() {
		String circleMenu = circle.circleMenu();
		softAssert.assertEquals(circleMenu, "Circle", "Circle Loaded Successfully in Sidebar");
	}

	@Test(priority = 30, groups = {"Regression"})
	@TestInfo(module = "Circle", description = "Verify navigation to the Circle Screen.", priority = "Critical")
	public void circle_Navigation_Validations() {
		circle.goToCircle();
		String screenName = circle.circleScreenName();
		softAssert.assertEquals(screenName, "Circles", "Circle Screen Loaded Successfully.");
	}

	@Test(priority = 31, groups = {"Regression"})
	@TestInfo(module = "Circle", description = "Verify Add Circle popup opens.", priority = "Critical")
	public void circle_Add_Popup() {
		AssertUtils.assertEquals(circle.circleAddButtonEnable(), true, "Add Circle button is enabled.");
		circle.clickAddCircle();
		String addCircleModel = circle.addCircleModel();
		softAssert.assertEquals(addCircleModel, "Add Circle", "Add Circle Model is Opened");
		softAssert.assertEquals(circle.circleTitle(), true, "Add Circle button is enabled.");
		circle.cancelAddCircle();
	}

	@Test(priority = 32, dataProvider = "circleDataProvider", groups = {"Smoke", "Regression"})
	@TestInfo(module = "Circle", description = "Verify a Circle can be created with valid data", priority = "Critical")
	public void circle_Creation(CircleData data) {
		national.goToNational();
		ensureNationalExists(NationalName);
		circle.goToCircle();
		CircleName = data.getCircleName();

		boolean exists = circle.isCirclePresent("Title", CircleName);
		if (!exists) {
			circle.clickAddCircle();
			circle.inputCircleTitle(CircleName);
			circle.selectNational(NationalName);
			circle.createCircle();
			ToastResponse toast = toastUtils.captureToast();
			String toastType = toast.getType();
			String toastMessage = toast.getMessage();
			toastUtils.verifyToast(softAssert, toast, "Circle added",
					"A circle titled '" + CircleName + "' already exists.");
			circle.cancelAddCircle();
		} else {
			softAssert.assertTrue(exists, "Circle Already exists in the Table");
		}
	}

	@Test(priority = 33, groups = {"Regression"})
	@TestInfo(module = "Circle", description = "Verify Circle appears in the grid after creation", priority = "Critical")
	public void circle_Appears_In_Table() {
		boolean exists = circle.isCirclePresent("Title", CircleName);
		softAssert.assertTrue(exists, "Circle Already exists in the Table");
		softAssert.assertAll();
	}

	@Test(priority = 34, dataProvider = "circleDataProvider", groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(module = "Circle", description = "Verify Circle edit and delete lifecycle with audit reason", priority = "Critical")
	public void circle_Edit_And_Delete_Validation(CircleData data) {
		national.goToNational();
		ensureNationalExists(NationalName);
		circle.goToCircle();

		String testCircle = "Circle_" + UNIQUE_SUFFIX;
		String updatedCircle = "Circle_Upd_" + UNIQUE_SUFFIX;
		String initialDesc = data.getDescription() != null ? data.getDescription() : "Initial circle test description";
		String updatedDesc = data.getUpdatedDescription() != null ? data.getUpdatedDescription() : "Updated circle test description";
		String reason = data.getDeleteReason() != null ? data.getDeleteReason() : "Automated cleanup of test circle";

		// 1. Create test entity
		circle.clickAddCircle();
		circle.inputCircleTitle(testCircle);
		circle.selectNational(NationalName);
		circle.inputCircleDescription(initialDesc);
		circle.createCircle();
		toastUtils.waitForToastToDisappear();
		circle.cancelAddCircle();

		boolean created = circle.isCirclePresent("Title", testCircle);
		softAssert.assertTrue(created, "Created circle should appear in table");

		// 2. Edit entity
		if (created) {
			circle.editCircle(testCircle, updatedCircle, updatedDesc);
			toastUtils.waitForToastToDisappear();
			boolean edited = circle.isCirclePresent("Title", updatedCircle);
			softAssert.assertTrue(edited, "Updated circle should appear in table");

			// 3. Deactivate entity
			circle.deactivateCircle(updatedCircle);
			toastUtils.waitForToastToDisappear();

			// 4. Activate entity
			circle.activateCircle(updatedCircle);
			toastUtils.waitForToastToDisappear();

			// 5. Delete entity with audit reason
			circle.deleteCircle(updatedCircle, reason);
			toastUtils.waitForToastToDisappear();
			boolean disappeared = circle.waitForCircleToDisappear(updatedCircle);
			softAssert.assertTrue(disappeared, "Deleted circle should no longer appear in table");
		}
		softAssert.assertAll();
	}

	// ── 6. Cluster ───────────────────────────────────────────────────────
	@Test(priority = 35, groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(module = "Cluster", description = "Verify Cluster menu is displayed.", priority = "Critical")
	public void cluster_Menu_Validations() {
		String clusterMenu = cluster.clusterMenu();
		softAssert.assertEquals(clusterMenu, "Cluster", "Cluster Loaded Successfully in Sidebar");
	}

	@Test(priority = 36, groups = {"Regression"})
	@TestInfo(module = "Cluster", description = "Verify navigation to the Cluster Screen.", priority = "Critical")
	public void cluster_Navigation_Validations() {
		cluster.goToCluster();
		String screenName = cluster.clusterScreenName();
		softAssert.assertEquals(screenName, "Clusters", "Cluster Screen Loaded Successfully.");
	}

	@Test(priority = 37, groups = {"Regression"})
	@TestInfo(module = "Cluster", description = "Verify Add Cluster popup opens.", priority = "Critical")
	public void cluster_Add_Popup() {
		AssertUtils.assertEquals(cluster.clusterAddButtonEnable(), true, "Add Cluster button is enabled.");
		cluster.clickAddCluster();
		String addClusterModel = cluster.addClusterModel();
		softAssert.assertEquals(addClusterModel, "Add Cluster", "Add Cluster Model is Opened");
		softAssert.assertEquals(cluster.clusterTitle(), true, "Add Cluster button is enabled.");
		cluster.cancelAddCluster();
	}

	@Test(priority = 38, dataProvider = "clusterDataProvider", groups = {"Smoke", "Regression"})
	@TestInfo(module = "Cluster", description = "Verify a Cluster can be created with valid data", priority = "Critical")
	public void cluster_Creation(CircleData data) {
		circle.goToCircle();
		CircleName = data.getCircleName();
		ensureCircleExists(CircleName, NationalName);

		for (ClusterData clusterData : data.getClusters()) {
			cluster.goToCluster();
			ClusterName = clusterData.getClusterName();
			boolean exists = cluster.isClusterPresent("Title", ClusterName);
			if (!exists) {
				cluster.clickAddCluster();
				cluster.inputClusterTitle(ClusterName);
				cluster.selectCircle(CircleName);
				cluster.createCluster();
				ToastResponse toast = toastUtils.captureToast();
				String toastType = toast.getType();
				String toastMessage = toast.getMessage();
				toastUtils.verifyToast(softAssert, toast, "Cluster added",
						"A cluster titled '" + ClusterName + "' already exists.");
				cluster.cancelAddCluster();
			} else {
				softAssert.assertTrue(exists, "Cluster Already exists in the Table");
			}
		}
	}

	@Test(priority = 39, groups = {"Regression"})
	@TestInfo(module = "Cluster", description = "Verify Cluster appears in the grid after creation", priority = "Critical")
	public void cluster_Appears_In_Table() {
		boolean exists = cluster.isClusterPresent("Title", ClusterName);
		softAssert.assertTrue(exists, "Cluster Already exists in the Table");
		softAssert.assertAll();
	}

	@Test(priority = 40, dataProvider = "clusterDataProvider", groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(module = "Cluster", description = "Verify Cluster edit and delete lifecycle with audit reason", priority = "Critical")
	public void cluster_Edit_And_Delete_Validation(CircleData data) {
		circle.goToCircle();
		String circleName = data.getCircleName();
		ensureCircleExists(circleName, NationalName);
		cluster.goToCluster();

		ClusterData clusterInfo = (data.getClusters() != null && !data.getClusters().isEmpty()) ? data.getClusters().get(0) : null;
		String testCluster = "Cluster_" + UNIQUE_SUFFIX;
		String updatedCluster = "Cluster_Upd_" + UNIQUE_SUFFIX;
		String initialDesc = (clusterInfo != null && clusterInfo.getDescription() != null) ? clusterInfo.getDescription() : "Initial cluster test description";
		String updatedDesc = (clusterInfo != null && clusterInfo.getUpdatedDescription() != null) ? clusterInfo.getUpdatedDescription() : "Updated cluster test description";
		String reason = (clusterInfo != null && clusterInfo.getDeleteReason() != null) ? clusterInfo.getDeleteReason() : "Automated cleanup of test cluster";

		// 1. Create test entity
		cluster.clickAddCluster();
		cluster.inputClusterTitle(testCluster);
		cluster.selectCircle(circleName);
		cluster.inputClusterDescription(initialDesc);
		cluster.createCluster();
		toastUtils.waitForToastToDisappear();
		cluster.cancelAddCluster();

		boolean created = cluster.isClusterPresent("Title", testCluster);
		softAssert.assertTrue(created, "Created cluster should appear in table");

		// 2. Edit entity
		if (created) {
			cluster.editCluster(testCluster, updatedCluster, updatedDesc);
			toastUtils.waitForToastToDisappear();
			boolean edited = cluster.isClusterPresent("Title", updatedCluster);
			softAssert.assertTrue(edited, "Updated cluster should appear in table");

			// 3. Deactivate entity
			cluster.deactivateCluster(updatedCluster);
			toastUtils.waitForToastToDisappear();

			// 4. Activate entity
			cluster.activateCluster(updatedCluster);
			toastUtils.waitForToastToDisappear();

			// 5. Delete entity with audit reason
			cluster.deleteCluster(updatedCluster, reason);
			toastUtils.waitForToastToDisappear();
			boolean disappeared = cluster.waitForClusterToDisappear(updatedCluster);
			softAssert.assertTrue(disappeared, "Deleted cluster should no longer appear in table");
		}
		softAssert.assertAll();
	}

	// ── 7. District ──────────────────────────────────────────────────────
	@Test(priority = 41, groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(module = "District", description = "Verify District menu is displayed.", priority = "Critical")
	public void district_Menu_Validations() {
		String districtMenu = district.districtMenu();
		softAssert.assertEquals(districtMenu, "District", "District Loaded Successfully in Sidebar");
	}

	@Test(priority = 42, groups = {"Regression"})
	@TestInfo(module = "District", description = "Verify navigation to the District Screen.", priority = "Critical")
	public void district_Navigation_Validations() {
		district.goToDistrict();
		String screenName = district.districtScreenName();
		softAssert.assertEquals(screenName, "Districts", "District Screen Loaded Successfully.");
	}

	@Test(priority = 43, groups = {"Sanity", "Regression"})
	@TestInfo(module = "District", description = "Verify Add District popup opens.", priority = "Critical")
	public void district_Add_Popup() {
		district.goToDistrict();
		AssertUtils.assertEquals(district.districtAddButtonEnable(), true, "Add District button is enabled.");
		district.clickAddDistrict();
		String addDistrictModel = district.addDistrictModel();
		softAssert.assertEquals(addDistrictModel, "Add District", "Add District Model is Opened");
		softAssert.assertEquals(district.districtTitle(), true, "Add District button is enabled.");
		district.cancelAddDistrict();
	}

	@Test(priority = 44, dataProvider = "districtDataProvider", groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(module = "District", description = "Verify a District can be created with valid data", priority = "Critical")
	public void district_Creation(ClusterData data) {
		ClusterName = data.getClusterName();
		CircleName = findCircleForCluster(ClusterName);
		NationalName = "India";

		cluster.goToCluster();
		ensureClusterExists(ClusterName, CircleName, NationalName);
		for (DistrictData districtData : data.getDistricts()) {
			district.goToDistrict();
			DistrictName = districtData.getDistrictName();
			boolean exists = district.isDistrictPresent("Title", DistrictName);
			if (!exists) {
				district.clickAddDistrict();
				district.inputDistrictTitle(DistrictName);
				district.selectCluster(ClusterName);
				district.createDistrict();
				ToastResponse toast = toastUtils.captureToast();
				String toastType = toast.getType();
				String toastMessage = toast.getMessage();
				toastUtils.verifyToast(softAssert, toast, "District added",
						"A district titled '" + DistrictName + "' already exists.");
				district.cancelAddDistrict();
			} else {
				softAssert.assertTrue(exists, "District Already exists in the Table");
			}
		}
	}

	@Test(priority = 45, groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(module = "District", description = "Verify District appears in the grid after creation", priority = "Critical")
	public void district_Appears_In_Table() {
		district.goToDistrict();
		boolean exists = district.isDistrictPresent("Title", DistrictName);
		softAssert.assertTrue(exists, "District Already exists in the Table");
		softAssert.assertAll();
	}

	@Test(priority = 46, dataProvider = "districtDataProvider", groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(module = "District", description = "Verify District edit and delete lifecycle with audit reason", priority = "Critical")
	public void district_Edit_And_Delete_Validation(ClusterData data) {
		String clusterName = data.getClusterName();
		String circleName = findCircleForCluster(clusterName);
		cluster.goToCluster();
		ensureClusterExists(clusterName, circleName, "India");
		district.goToDistrict();

		DistrictData distInfo = (data.getDistricts() != null && !data.getDistricts().isEmpty()) ? data.getDistricts().get(0) : null;
		String testDist = "Dist_" + UNIQUE_SUFFIX;
		String updatedDist = "Dist_Upd_" + UNIQUE_SUFFIX;
		String initialDesc = (distInfo != null && distInfo.getDescription() != null) ? distInfo.getDescription() : "Initial district test description";
		String updatedDesc = (distInfo != null && distInfo.getUpdatedDescription() != null) ? distInfo.getUpdatedDescription() : "Updated district test description";
		String reason = (distInfo != null && distInfo.getDeleteReason() != null) ? distInfo.getDeleteReason() : "Automated cleanup of test district";

		// 1. Create test entity
		district.clickAddDistrict();
		district.inputDistrictTitle(testDist);
		district.selectCluster(clusterName);
		district.inputDistrictDescription(initialDesc);
		district.createDistrict();
		toastUtils.waitForToastToDisappear();
		district.cancelAddDistrict();

		boolean created = district.isDistrictPresent("Title", testDist);
		softAssert.assertTrue(created, "Created district should appear in table");

		// 2. Edit entity
		if (created) {
			district.editDistrict(testDist, updatedDist, updatedDesc);
			toastUtils.waitForToastToDisappear();
			boolean edited = district.isDistrictPresent("Title", updatedDist);
			softAssert.assertTrue(edited, "Updated district should appear in table");

			// 3. Deactivate entity
			district.deactivateDistrict(updatedDist);
			toastUtils.waitForToastToDisappear();

			// 4. Activate entity
			district.activateDistrict(updatedDist);
			toastUtils.waitForToastToDisappear();

			// 5. Delete entity with audit reason
			district.deleteDistrict(updatedDist, reason);
			toastUtils.waitForToastToDisappear();
			boolean disappeared = district.waitForDistrictToDisappear(updatedDist);
			softAssert.assertTrue(disappeared, "Deleted district should no longer appear in table");
		}
		softAssert.assertAll();
	}

	// ── 8. Site ──────────────────────────────────────────────────────────
	@Test(priority = 47, groups = {"Regression"})
	@TestInfo(module = "Site", description = "Verify Site menu is displayed.", priority = "Critical")
	public void site_Menu_Validations() {
		String siteMenu = site.siteMenu();
		softAssert.assertEquals(siteMenu, "Site", "Site Loaded Successfully in Sidebar");
	}

	@Test(priority = 48, groups = {"Regression"})
	@TestInfo(module = "Site", description = "Verify navigation to the Site Screen.", priority = "Critical")
	public void site_Navigation_Validations() {
		site.goToSite();
		String screenName = site.siteScreenName();
		softAssert.assertEquals(screenName, "Sites", "Site Screen Loaded Successfully.");
	}

	@Test(priority = 49, groups = {"Sanity", "Regression"})
	@TestInfo(module = "Site", description = "Verify Add Site popup opens.", priority = "Critical")
	public void site_Add_Popup() {
		site.goToSite();
		AssertUtils.assertEquals(site.siteAddButtonEnable(), true, "Add Site button is enabled.");
		site.clickAddSite();
		String addSiteModel = site.addSiteModel();
		softAssert.assertEquals(addSiteModel, "Add Site", "Add Site Model is Opened");
		softAssert.assertEquals(site.siteTitle(), true, "Add Site button is enabled.");
		site.cancelAddSite();
	}

	@Test(priority = 50, dataProvider = "siteDataProvider", groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(module = "Site", description = "Verify a Site can be created with valid data", priority = "Critical")
	public void site_Creation(DistrictData data) {
		DistrictName = data.getDistrictName();
		ClusterName = findClusterForDistrict(DistrictName);
		CircleName = findCircleForDistrict(DistrictName);
		NationalName = "India";

		district.goToDistrict();
		ensureDistrictExists(DistrictName, ClusterName, CircleName, NationalName);
		for (SiteData siteName : data.getSites()) {
			site.goToSite();
			SiteName = siteName.getSiteName();
			boolean exists = site.isSitePresent("Title", SiteName);
			if (!exists) {
				site.clickAddSite();
				site.inputSiteTitle(SiteName);
				site.selectCluster(ClusterName);
				site.selectDistrict(DistrictName);
				site.createSite();
				ToastResponse toast = toastUtils.captureToast();
				String toastType = toast.getType();
				String toastMessage = toast.getMessage();
				toastUtils.verifyToast(softAssert, toast, "Site added",
						"A site titled '" + SiteName + "' already exists.");
				site.cancelAddSite();
			} else {
				softAssert.assertTrue(exists, "Site Already exists in the Table");
			}
		}
	}

	@Test(priority = 51, groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(module = "Site", description = "Verify Site appears in the grid after creation", priority = "Critical")
	public void site_Appears_In_Table() {
		site.goToSite();
		boolean exists = site.isSitePresent("Title", SiteName);
		softAssert.assertTrue(exists, "Site Already exists in the Table");
		softAssert.assertAll();
	}

	@Test(priority = 52, dataProvider = "siteDataProvider", groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(module = "Site", description = "Verify Site edit and delete lifecycle with audit reason", priority = "Critical")
	public void site_Edit_And_Delete_Validation(DistrictData data) {
		String districtName = data.getDistrictName();
		String clusterName = findClusterForDistrict(districtName);
		String circleName = findCircleForDistrict(districtName);
		district.goToDistrict();
		ensureDistrictExists(districtName, clusterName, circleName, "India");
		site.goToSite();

		SiteData siteInfo = (data.getSites() != null && !data.getSites().isEmpty()) ? data.getSites().get(0) : null;
		String testSite = "Site_" + UNIQUE_SUFFIX;
		String updatedSite = "Site_Upd_" + UNIQUE_SUFFIX;
		String initialDesc = (siteInfo != null && siteInfo.getDescription() != null) ? siteInfo.getDescription() : "Initial site test description";
		String updatedDesc = (siteInfo != null && siteInfo.getUpdatedDescription() != null) ? siteInfo.getUpdatedDescription() : "Updated site test description";
		String reason = (siteInfo != null && siteInfo.getDeleteReason() != null) ? siteInfo.getDeleteReason() : "Automated cleanup of test site";

		// 1. Create test entity
		site.clickAddSite();
		site.inputSiteTitle(testSite);
		site.selectCluster(clusterName);
		site.selectDistrict(districtName);
		site.inputSiteDescription(initialDesc);
		site.createSite();
		toastUtils.waitForToastToDisappear();
		site.cancelAddSite();

		boolean created = site.isSitePresent("Title", testSite);
		softAssert.assertTrue(created, "Created site should appear in table");

		// 2. Edit entity
		if (created) {
			site.editSite(testSite, updatedSite, updatedDesc);
			toastUtils.waitForToastToDisappear();
			boolean edited = site.isSitePresent("Title", updatedSite);
			softAssert.assertTrue(edited, "Updated site should appear in table");

			// 3. Deactivate entity
			site.deactivateSite(updatedSite);
			toastUtils.waitForToastToDisappear();

			// 4. Activate entity
			site.activateSite(updatedSite);
			toastUtils.waitForToastToDisappear();

			// 5. Delete entity with audit reason
			site.deleteSite(updatedSite, reason);
			toastUtils.waitForToastToDisappear();
			boolean disappeared = site.waitForSiteToDisappear(updatedSite);
			softAssert.assertTrue(disappeared, "Deleted site should no longer appear in table");
		}
		softAssert.assertAll();
	}

	// ── 9. Authentication SignOut ────────────────────────────────────────
	@Test(priority = 53, groups = {"Smoke", "Sanity", "Regression"})
	@TestInfo(module = "Login", description = "Verify Sign Out from Portal", priority = "Critical")
	public void logout_from_Portal() {
		loginPage.clickProfile();
		loginPage.clickSignOut();
		loginPage.clickConfirmSignOut();
	}

	public void ensureNationalExists(String nationalName) {
		if (nationalName == null || nationalName.trim().isEmpty()) {
			nationalName = (NationalName != null) ? NationalName : "India";
		}

		national.goToNational();
		boolean exists = national.isNationalPresent("Title", nationalName);

		if (!exists) {
			national.clickAddNational();
			national.inputNationalTitle(nationalName);
			national.createNational();

			ToastResponse toast = toastUtils.captureToast();
			if (!toast.getMessage().isEmpty()) {
				Assert.assertTrue(toast.getMessage().toLowerCase().contains("national added")
						|| toast.getMessage().toLowerCase().contains("already exists"),
						"Expected national added or already exists toast, got: " + toast.getMessage());
			}

			toastUtils.waitForToastToDisappear();
			national.cancelAddNational();
		}
	}

	public void ensureCircleExists(String circleName, String nationalName) {
		if (nationalName == null || nationalName.trim().isEmpty()) {
			nationalName = (NationalName != null) ? NationalName : "India";
		}
		if (circleName == null || circleName.trim().isEmpty()) {
			circleName = (CircleName != null) ? CircleName : "South East";
		}

		ensureNationalExists(nationalName);
		circle.goToCircle();

		boolean exists = circle.isCirclePresent("Title", circleName);

		if (!exists) {
			circle.clickAddCircle();
			circle.inputCircleTitle(circleName);
			circle.selectNational(nationalName);
			circle.createCircle();

			ToastResponse toast = toastUtils.captureToast();
			if (!toast.getMessage().isEmpty()) {
				Assert.assertTrue(toast.getMessage().toLowerCase().contains("circle added")
						|| toast.getMessage().toLowerCase().contains("already exists"),
						"Expected circle added or already exists toast, got: " + toast.getMessage());
			}

			toastUtils.waitForToastToDisappear();
			circle.cancelAddCircle();
		}
	}

	public void ensureClusterExists(String clusterName, String circleName, String nationalName) {
		if (nationalName == null || nationalName.trim().isEmpty()) {
			nationalName = (NationalName != null) ? NationalName : "India";
		}
		if (circleName == null || circleName.trim().isEmpty()) {
			circleName = (CircleName != null) ? CircleName : "South East";
		}
		if (clusterName == null || clusterName.trim().isEmpty()) {
			clusterName = (ClusterName != null) ? ClusterName : "Andhra Pradesh";
		}

		ensureCircleExists(circleName, nationalName);
		cluster.goToCluster();

		boolean exists = cluster.isClusterPresent("Title", clusterName);

		if (!exists) {
			cluster.clickAddCluster();
			cluster.inputClusterTitle(clusterName);
			cluster.selectCircle(circleName);
			cluster.createCluster();

			ToastResponse toast = toastUtils.captureToast();
			if (!toast.getMessage().isEmpty()) {
				Assert.assertTrue(toast.getMessage().toLowerCase().contains("cluster added")
						|| toast.getMessage().toLowerCase().contains("already exists"),
						"Expected cluster added or already exists toast, got: " + toast.getMessage());
			}

			toastUtils.waitForToastToDisappear();
			cluster.cancelAddCluster();
		}
	}

	public void ensureDistrictExists(String districtName, String clusterName, String circleName, String nationalName) {
		if (nationalName == null || nationalName.trim().isEmpty()) {
			nationalName = (NationalName != null) ? NationalName : "India";
		}
		if (circleName == null || circleName.trim().isEmpty()) {
			circleName = (CircleName != null) ? CircleName : "South East";
		}
		if (clusterName == null || clusterName.trim().isEmpty()) {
			clusterName = (ClusterName != null) ? ClusterName : "Andhra Pradesh";
		}
		if (districtName == null || districtName.trim().isEmpty()) {
			districtName = (DistrictName != null) ? DistrictName : "Visakhapatnam";
		}

		ensureClusterExists(clusterName, circleName, nationalName);
		district.goToDistrict();

		boolean exists = district.isDistrictPresent("Title", districtName);

		if (!exists) {
			district.clickAddDistrict();
			district.inputDistrictTitle(districtName);
			district.selectCluster(clusterName);
			district.createDistrict();

			ToastResponse toast = toastUtils.captureToast();
			if (!toast.getMessage().isEmpty()) {
				Assert.assertTrue(toast.getMessage().toLowerCase().contains("district added")
						|| toast.getMessage().toLowerCase().contains("already exists"),
						"Expected district added or already exists toast, got: " + toast.getMessage());
			}

			toastUtils.waitForToastToDisappear();
			district.cancelAddDistrict();
		}
	}

	@DataProvider(name = "departmentHierarchy")
	public Object[][] departmentHierarchy() {
		List<DepartmentData> dataList = TestDataUtil.getDepartmentHierarchy("departmentHierarchy.json");
		Object[][] data = new Object[dataList.size()][1];
		for (int i = 0; i < dataList.size(); i++) {
			data[i][0] = dataList.get(i);
		}
		return data;
	}

	@DataProvider(name = "designationHierarchy")
	public Object[][] designationHierarchy() {
		List<DesignationData> dataList = TestDataUtil.getDesignationHierarchy("designationHierarchy.json");
		Object[][] data = new Object[dataList.size()][1];
		for (int i = 0; i < dataList.size(); i++) {
			data[i][0] = dataList.get(i);
		}
		return data;
	}

	@DataProvider(name = "towerTypeHierarchy")
	public Object[][] towerTypeHierarchy() {
		List<TowerTypeData> dataList = TestDataUtil.getTowerTypeHierarchy("towerTypeHierarchy.json");
		Object[][] data = new Object[dataList.size()][1];
		for (int i = 0; i < dataList.size(); i++) {
			data[i][0] = dataList.get(i);
		}
		return data;
	}

	public List<NationalData> getHierarchy() {
		return TestDataUtil.getGeographyHierarchy("geographyHierarchy.json");
	}

	public String findClusterForDistrict(String districtName) {
		List<NationalData> list = getHierarchy();
		for (NationalData n : list) {
			for (CircleData c : n.getCircles()) {
				for (ClusterData cl : c.getClusters()) {
					for (DistrictData d : cl.getDistricts()) {
						if (d.getDistrictName().equalsIgnoreCase(districtName)) {
							return cl.getClusterName();
						}
					}
				}
			}
		}
		return ClusterName != null ? ClusterName : "Andhra Pradesh";
	}

	public String findCircleForDistrict(String districtName) {
		List<NationalData> list = getHierarchy();
		for (NationalData n : list) {
			for (CircleData c : n.getCircles()) {
				for (ClusterData cl : c.getClusters()) {
					for (DistrictData d : cl.getDistricts()) {
						if (d.getDistrictName().equalsIgnoreCase(districtName)) {
							return c.getCircleName();
						}
					}
				}
			}
		}
		return CircleName != null ? CircleName : "South East";
	}

	public String findCircleForCluster(String clusterName) {
		List<NationalData> list = getHierarchy();
		for (NationalData n : list) {
			for (CircleData c : n.getCircles()) {
				for (ClusterData cl : c.getClusters()) {
					if (cl.getClusterName().equalsIgnoreCase(clusterName)) {
						return c.getCircleName();
					}
				}
			}
		}
		return CircleName != null ? CircleName : "South East";
	}

	@DataProvider(name = "nationalDataProvider")
	public Object[][] nationalDataProvider() {
		List<NationalData> list = getHierarchy();
		return list.stream().map(n -> new Object[] { n }).toArray(Object[][]::new);
	}

	@DataProvider(name = "circleDataProvider")
	public Object[][] circleDataProvider() {
		List<NationalData> list = getHierarchy();
		List<CircleData> circles = list.stream().flatMap(n -> n.getCircles().stream()).toList();
		return circles.stream().map(c -> new Object[] { c }).toArray(Object[][]::new);
	}

	@DataProvider(name = "clusterDataProvider")
	public Object[][] clusterDataProvider() {
		List<NationalData> list = getHierarchy();
		List<CircleData> circles = list.stream().flatMap(n -> n.getCircles().stream()).toList();
		return circles.stream().map(c -> new Object[] { c }).toArray(Object[][]::new);
	}

	@DataProvider(name = "districtDataProvider")
	public Object[][] districtDataProvider() {
		List<NationalData> list = getHierarchy();
		List<ClusterData> clusters = list.stream().flatMap(n -> n.getCircles().stream())
				.flatMap(c -> c.getClusters().stream()).toList();
		return clusters.stream().map(c -> new Object[] { c }).toArray(Object[][]::new);
	}

	@DataProvider(name = "siteDataProvider")
	public Object[][] siteDataProvider() {
		List<NationalData> list = getHierarchy();
		List<DistrictData> districts = list.stream().flatMap(n -> n.getCircles().stream())
				.flatMap(c -> c.getClusters().stream()).flatMap(cl -> cl.getDistricts().stream()).toList();
		return districts.stream().map(d -> new Object[] { d }).toArray(Object[][]::new);
	}

	@DataProvider(name = "geographyHierarchy")
	public Object[][] geographyHierarchy() {
		List<NationalData> dataList = TestDataUtil.getGeographyHierarchy("geographyHierarchy.json");
		Object[][] data = new Object[dataList.size()][1];
		for (int i = 0; i < dataList.size(); i++) {
			data[i][0] = dataList.get(i);
		}
		return data;
	}
}
