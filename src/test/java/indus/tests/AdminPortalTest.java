package indus.tests;

import java.util.List;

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
import indus.utils.TestDataUtil;

/**
 * Admin Masters Test Suite: Department, Designation, Tower Types, National,
 * Circle, Cluster, District, and Site field validations and full CRUD lifecycles.
 */
@Listeners(Listener.class)
public class AdminPortalTest extends BaseTest {

	private String nationalName;
	private String circleName;
	private String clusterName;
	private String districtName;

	@Test(priority = 1, groups = {"Smoke", "Sanity", "Regression", "E2E"})
	@TestInfo(author = "Shiva", module = "Admin Auth", description = "Verify Admin portal login and dashboard landing")
	public void login() {
		authManagement.loginAsAdmin();
	}

	// ── DEPARTMENT ───────────────────────────────────────────────────────────
	@Test(priority = 2, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Department", description = "Verify Department sidebar menu label")
	public void department_Menu_Validations() {
		departmentManager.verifyMenu(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 3, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Department", description = "Verify Department screen navigation and heading")
	public void department_Navigation_Validations() {
		departmentManager.verifyNavigation(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 4, groups = {"Sanity", "Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Department", description = "Verify Add Department modal field states and submit guard")
	public void department_Add_Popup() {
		departmentManager.verifyAddPopup(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 5, dataProvider = "departmentHierarchy", groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Department", description = "Verify Department creation from test dataset")
	public void department_Creation(DepartmentData data) {
		departmentManager.create(uniqueTitle(data.getDepartmentName()), data.getDescription(), softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 6, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Department", description = "Verify Department appears in Master table")
	public void department_Appears_In_Table() {
		departmentManager.verifyAppearsInTable("", softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 7, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Department", description = "Verify empty title keeps Create Department disabled")
	public void department_Empty_Title_Negative_Validation() {
		departmentManager.verifyEmptyTitleNegative(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 8, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Department", description = "Verify duplicate Department creation triggers rejection alert")
	public void department_Duplicate_Creation_Negative_Validation() {
		String existingTitle = uniqueTitle(TestDataUtil.getDepartmentHierarchy("departmentHierarchy.json").get(0).getDepartmentName());
		departmentManager.verifyDuplicateNegative(existingTitle, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 9, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Department", description = "Verify Department title input length boundary")
	public void department_Length_Boundary_Validation() {
		departmentManager.verifyLengthBoundary(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 10, dataProvider = "departmentHierarchy", groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Department", description = "Complete Department Edit, Deactivate, Activate, and Delete lifecycle")
	public void department_Edit_And_Delete_Validation(DepartmentData data) {
		departmentManager.editAndDeleteLifecycle(uniqueTitle(data.getDepartmentName()),
				uniqueTitle(data.getUpdatedDepartmentName()), data.getUpdatedDescription(),
				data.getDeleteReason(), softAssert);
		softAssert.assertAll();
	}

	// ── DESIGNATION ──────────────────────────────────────────────────────────
	@Test(priority = 11, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Designation", description = "Verify Designation sidebar menu label")
	public void designation_Menu_Validations() {
		designationManager.verifyMenu(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 12, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Designation", description = "Verify Designation screen navigation")
	public void designation_Navigation_Validations() {
		designationManager.verifyNavigation(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 13, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Designation", description = "Verify Add Designation modal field states")
	public void designation_Add_Popup() {
		designationManager.verifyAddPopup(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 14, dataProvider = "designationHierarchy", groups = {"Smoke", "Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Designation", description = "Verify Designation creation from test dataset")
	public void designation_Creation(DesignationData data) {
		designationManager.create(uniqueTitle(data.getDesignationName()), data.getDescription(), softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 15, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Designation", description = "Verify Designation appears in Master table")
	public void designation_Appears_In_Table() {
		designationManager.verifyAppearsInTable("", softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 16, dataProvider = "designationHierarchy", groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Designation", description = "Complete Designation Edit, Deactivate, Activate, and Delete lifecycle")
	public void designation_Edit_And_Delete_Validation(DesignationData data) {
		designationManager.editAndDeleteLifecycle(uniqueTitle(data.getDesignationName()),
				uniqueTitle(data.getUpdatedDesignationName()), data.getUpdatedDescription(),
				data.getDeleteReason(), softAssert);
		softAssert.assertAll();
	}

	// ── TOWER TYPES ──────────────────────────────────────────────────────────
	@Test(priority = 17, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Tower Types", description = "Verify Tower Types sidebar menu label")
	public void tower_Type_Menu_Validations() {
		towerTypeManager.verifyMenu(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 18, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Tower Types", description = "Verify Tower Types screen navigation")
	public void tower_Type_Navigation_Validations() {
		towerTypeManager.verifyNavigation(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 19, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Tower Types", description = "Verify Add Tower Type modal field states")
	public void tower_Type_Add_Popup() {
		towerTypeManager.verifyAddPopup(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 20, dataProvider = "towerTypeHierarchy", groups = {"Smoke", "Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Tower Types", description = "Verify Tower Type creation from test dataset")
	public void tower_Type_Creation(TowerTypeData data) {
		towerTypeManager.create(uniqueTitle(data.getTowerTypeName()), data.getDescription(), softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 21, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Tower Types", description = "Verify Tower Type appears in Master table")
	public void tower_Type_Appears_In_Table() {
		towerTypeManager.verifyAppearsInTable("", softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 22, dataProvider = "towerTypeHierarchy", groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Tower Types", description = "Complete Tower Type Edit, Deactivate, Activate, and Delete lifecycle")
	public void tower_Type_Edit_And_Delete_Validation(TowerTypeData data) {
		towerTypeManager.editAndDeleteLifecycle(uniqueTitle(data.getTowerTypeName()),
				uniqueTitle(data.getUpdatedTowerTypeName()), data.getUpdatedDescription(),
				data.getDeleteReason(), softAssert);
		softAssert.assertAll();
	}

	// ── NATIONAL ─────────────────────────────────────────────────────────────
	@Test(priority = 23, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "National", description = "Verify National sidebar menu label")
	public void national_Menu_Validations() {
		nationalManager.verifyMenu(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 24, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "National", description = "Verify National screen navigation")
	public void national_Navigation_Validations() {
		nationalManager.verifyNavigation(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 25, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "National", description = "Verify Add National modal field states")
	public void national_Add_Popup() {
		nationalManager.verifyAddPopup(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 26, dataProvider = "nationalDataProvider", groups = {"Smoke", "Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "National", description = "Verify National creation from test dataset")
	public void national_Creation(NationalData data) {
		nationalName = data.getNationalName();
		nationalManager.create(uniqueTitle(data.getNationalName()), data.getDescription(), softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 27, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "National", description = "Verify National appears in Master table")
	public void national_Appears_In_Table() {
		nationalManager.verifyAppearsInTable("", softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 28, dataProvider = "nationalDataProvider", groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "National", description = "Complete National Edit, Deactivate, Activate, and Delete lifecycle")
	public void national_Edit_And_Delete_Validation(NationalData data) {
		nationalManager.editAndDeleteLifecycle(uniqueTitle(data.getNationalName()),
				uniqueTitle(data.getUpdatedNationalName()), data.getUpdatedDescription(),
				data.getDeleteReason(), softAssert);
		softAssert.assertAll();
	}

	// ── CIRCLE ───────────────────────────────────────────────────────────────
	@Test(priority = 29, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Circle", description = "Verify Circle sidebar menu label")
	public void circle_Menu_Validations() {
		circleManager.verifyMenu(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 30, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Circle", description = "Verify Circle screen navigation")
	public void circle_Navigation_Validations() {
		circleManager.verifyNavigation(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 31, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Circle", description = "Verify Add Circle modal field states")
	public void circle_Add_Popup() {
		circleManager.verifyAddPopup(resolveDefaultNational(), softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 32, dataProvider = "singleCircleDataProvider", groups = {"Smoke", "Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Circle", description = "Verify Circle creation from test dataset")
	public void circle_Creation(CircleData data) {
		circleName = data.getCircleName();
		String nat = resolveNationalForCircle(data.getCircleName());
		circleManager.create(uniqueTitle(data.getCircleName()), data.getDescription(), nat, softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 33, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Circle", description = "Verify Circle appears in Master table")
	public void circle_Appears_In_Table() {
		circleManager.verifyAppearsInTable("", softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 34, dataProvider = "singleCircleDataProvider", groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Circle", description = "Complete Circle Edit, Deactivate, Activate, and Delete lifecycle")
	public void circle_Edit_And_Delete_Validation(CircleData data) {
		String nat = resolveNationalForCircle(data.getCircleName());
		circleManager.editAndDeleteLifecycle(uniqueTitle(data.getCircleName()),
				uniqueTitle(data.getUpdatedCircleName()), data.getUpdatedDescription(),
				data.getDeleteReason(), nat, softAssert);
		softAssert.assertAll();
	}

	// ── CLUSTER ──────────────────────────────────────────────────────────────
	@Test(priority = 35, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Cluster", description = "Verify Cluster sidebar menu label")
	public void cluster_Menu_Validations() {
		clusterManager.verifyMenu(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 36, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Cluster", description = "Verify Cluster screen navigation")
	public void cluster_Navigation_Validations() {
		clusterManager.verifyNavigation(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 37, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Cluster", description = "Verify Add Cluster modal field states")
	public void cluster_Add_Popup() {
		String cir = resolveDefaultCircle();
		clusterManager.verifyAddPopup(cir, resolveNationalForCircle(cir), softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 38, dataProvider = "singleClusterDataProvider", groups = {"Smoke", "Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Cluster", description = "Verify Cluster creation from test dataset")
	public void cluster_Creation(CircleData data) {
		String nat = resolveNationalForCircle(data.getCircleName());
		ClusterData cl = (data.getClusters() != null && !data.getClusters().isEmpty()) ? data.getClusters().get(0) : null;
		if (cl != null) {
			clusterName = cl.getClusterName();
			clusterManager.create(uniqueTitle(cl.getClusterName()), cl.getDescription(), data.getCircleName(), nat,
					softAssert);
		}
		softAssert.assertAll();
	}

	@Test(priority = 39, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Cluster", description = "Verify Cluster appears in Master table")
	public void cluster_Appears_In_Table() {
		clusterManager.verifyAppearsInTable("", softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 40, dataProvider = "singleClusterDataProvider", groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Cluster", description = "Complete Cluster Edit, Deactivate, Activate, and Delete lifecycle")
	public void cluster_Edit_And_Delete_Validation(CircleData data) {
		ClusterData cl = (data.getClusters() != null && !data.getClusters().isEmpty()) ? data.getClusters().get(0) : null;
		if (cl != null) {
			String nat = resolveNationalForCircle(data.getCircleName());
			clusterManager.editAndDeleteLifecycle(uniqueTitle(cl.getClusterName()),
					uniqueTitle(cl.getUpdatedClusterName()), cl.getUpdatedDescription(), cl.getDeleteReason(),
					data.getCircleName(), nat, softAssert);
		}
		softAssert.assertAll();
	}

	// ── DISTRICT ─────────────────────────────────────────────────────────────
	@Test(priority = 41, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "District", description = "Verify District sidebar menu label")
	public void district_Menu_Validations() {
		districtManager.verifyMenu(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 42, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "District", description = "Verify District screen navigation")
	public void district_Navigation_Validations() {
		districtManager.verifyNavigation(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 43, groups = {"Sanity", "Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "District", description = "Verify Add District modal field states")
	public void district_Add_Popup() {
		String clus = resolveDefaultCluster();
		String cir = resolveCircleForCluster(clus);
		districtManager.verifyAddPopup(clus, cir, resolveNationalForCircle(cir), softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 44, dataProvider = "singleDistrictDataProvider", groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "District", description = "Verify District creation from test dataset")
	public void district_Creation(ClusterData data) {
		String cir = resolveCircleForCluster(data.getClusterName());
		String nat = resolveNationalForCircle(cir);
		DistrictData d = (data.getDistricts() != null && !data.getDistricts().isEmpty())
				? data.getDistricts().get(0) : null;
		if (d != null) {
			districtName = d.getDistrictName();
			districtManager.create(uniqueTitle(d.getDistrictName()), d.getDescription(), data.getClusterName(), cir,
					nat, softAssert);
		}
		softAssert.assertAll();
	}

	@Test(priority = 45, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "District", description = "Verify District appears in Master table")
	public void district_Appears_In_Table() {
		districtManager.verifyAppearsInTable("", softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 46, dataProvider = "singleDistrictDataProvider", groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "District", description = "Complete District Edit, Deactivate, Activate, and Delete lifecycle")
	public void district_Edit_And_Delete_Validation(ClusterData data) {
		DistrictData d = (data.getDistricts() != null && !data.getDistricts().isEmpty())
				? data.getDistricts().get(0) : null;
		if (d != null) {
			String cir = resolveCircleForCluster(data.getClusterName());
			String nat = resolveNationalForCircle(cir);
			districtManager.editAndDeleteLifecycle(uniqueTitle(d.getDistrictName()),
					uniqueTitle(d.getUpdatedDistrictName()), d.getUpdatedDescription(), d.getDeleteReason(),
					data.getClusterName(), cir, nat, softAssert);
		}
		softAssert.assertAll();
	}

	// ── SITE ─────────────────────────────────────────────────────────────────
	@Test(priority = 47, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Site", description = "Verify Site sidebar menu label")
	public void site_Menu_Validations() {
		siteManager.verifyMenu(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 48, groups = {"Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Site", description = "Verify Site screen navigation")
	public void site_Navigation_Validations() {
		siteManager.verifyNavigation(softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 49, groups = {"Sanity", "Regression"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Site", description = "Verify Add Site modal field states")
	public void site_Add_Popup() {
		String dist = resolveDefaultDistrict();
		String clus = resolveClusterForDistrict(dist);
		String cir = resolveCircleForDistrict(dist);
		siteManager.verifyAddPopup(clus, dist, cir, resolveNationalForCircle(cir), softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 50, dataProvider = "singleSiteDataProvider", groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Site", description = "Verify Site creation from test dataset")
	public void site_Creation(DistrictData data) {
		String dist = data.getDistrictName();
		String clus = resolveClusterForDistrict(dist);
		String cir = resolveCircleForDistrict(dist);
		String nat = resolveNationalForCircle(cir);
		SiteData s = (data.getSites() != null && !data.getSites().isEmpty()) ? data.getSites().get(0) : null;
		if (s != null) {
			siteManager.create(uniqueTitle(s.getSiteName()), s.getDescription(), clus, dist, cir, nat, softAssert);
		}
		softAssert.assertAll();
	}

	@Test(priority = 51, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Site", description = "Verify Site appears in Master table")
	public void site_Appears_In_Table() {
		siteManager.verifyAppearsInTable("", softAssert);
		softAssert.assertAll();
	}

	@Test(priority = 52, dataProvider = "singleSiteDataProvider", groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"})
	@TestInfo(author = "Shiva", module = "Site", description = "Complete Site Edit, Deactivate, Activate, and Delete lifecycle")
	public void site_Edit_And_Delete_Validation(DistrictData data) {
		SiteData s = (data.getSites() != null && !data.getSites().isEmpty()) ? data.getSites().get(0) : null;
		if (s != null) {
			String dist = data.getDistrictName();
			String clus = resolveClusterForDistrict(dist);
			String cir = resolveCircleForDistrict(dist);
			String nat = resolveNationalForCircle(cir);
			siteManager.editAndDeleteLifecycle(uniqueTitle(s.getSiteName()), uniqueTitle(s.getUpdatedSiteName()),
					s.getUpdatedDescription(), s.getDeleteReason(), clus, dist, cir, nat, softAssert);
		}
		softAssert.assertAll();
	}

	private String uniqueTitle(String baseTitle) {
		return baseTitle + "_" + UNIQUE_SUFFIX;
	}

	@Test(priority = 53, groups = {"Smoke", "Sanity", "Regression", "E2E"}, dependsOnMethods = {"login"}, alwaysRun = true)
	@TestInfo(author = "Shiva", module = "Logout", description = "Clean sign out from Admin Masters portal")
	public void logout_from_Portal() {
		authManagement.signOut();
	}

	// ── HIERARCHY RESOLUTION & DATA PROVIDERS ────────────────────────────────
	private String resolveDefaultNational() {
		if (nationalName != null) return nationalName;
		List<NationalData> list = getHierarchy();
		return list.isEmpty() ? "National" : list.get(0).getNationalName();
	}

	private String resolveDefaultCircle() {
		if (circleName != null) return circleName;
		List<NationalData> list = getHierarchy();
		return list.isEmpty() || list.get(0).getCircles().isEmpty() ? "South East"
				: list.get(0).getCircles().get(0).getCircleName();
	}

	private String resolveDefaultCluster() {
		if (clusterName != null) return clusterName;
		List<NationalData> list = getHierarchy();
		if (!list.isEmpty() && !list.get(0).getCircles().isEmpty()
				&& !list.get(0).getCircles().get(0).getClusters().isEmpty()) {
			return list.get(0).getCircles().get(0).getClusters().get(0).getClusterName();
		}
		return "Andhra Pradesh";
	}

	private String resolveDefaultDistrict() {
		if (districtName != null) return districtName;
		List<NationalData> list = getHierarchy();
		if (!list.isEmpty() && !list.get(0).getCircles().isEmpty()
				&& !list.get(0).getCircles().get(0).getClusters().isEmpty()
				&& !list.get(0).getCircles().get(0).getClusters().get(0).getDistricts().isEmpty()) {
			return list.get(0).getCircles().get(0).getClusters().get(0).getDistricts().get(0).getDistrictName();
		}
		return "Vijayawada";
	}

	private String resolveNationalForCircle(String cirName) {
		String nat = geographyHierarchyManager.findNationalForCircle(cirName);
		return nat != null ? nat : resolveDefaultNational();
	}

	private String resolveCircleForCluster(String clusName) {
		String cir = geographyHierarchyManager.findCircleForCluster(clusName);
		return cir != null ? cir : resolveDefaultCircle();
	}

	private String resolveClusterForDistrict(String distName) {
		String clus = geographyHierarchyManager.findClusterForDistrict(distName);
		return clus != null ? clus : resolveDefaultCluster();
	}

	private String resolveCircleForDistrict(String distName) {
		String cir = geographyHierarchyManager.findCircleForDistrict(distName);
		return cir != null ? cir : resolveDefaultCircle();
	}

	public List<NationalData> getHierarchy() {
		return TestDataUtil.getGeographyHierarchy("geographyHierarchy.json");
	}

	@DataProvider(name = "departmentHierarchy")
	public Object[][] departmentHierarchy() {
		List<DepartmentData> dataList = TestDataUtil.getDepartmentHierarchy("departmentHierarchy.json");
		return dataList.stream().map(d -> new Object[] { d }).toArray(Object[][]::new);
	}

	@DataProvider(name = "designationHierarchy")
	public Object[][] designationHierarchy() {
		List<DesignationData> dataList = TestDataUtil.getDesignationHierarchy("designationHierarchy.json");
		return dataList.stream().map(d -> new Object[] { d }).toArray(Object[][]::new);
	}

	@DataProvider(name = "towerTypeHierarchy")
	public Object[][] towerTypeHierarchy() {
		List<TowerTypeData> dataList = TestDataUtil.getTowerTypeHierarchy("towerTypeHierarchy.json");
		return dataList.stream().map(d -> new Object[] { d }).toArray(Object[][]::new);
	}

	@DataProvider(name = "nationalDataProvider")
	public Object[][] nationalDataProvider() {
		return getHierarchy().stream().map(n -> new Object[] { n }).toArray(Object[][]::new);
	}

	@DataProvider(name = "circleDataProvider")
	public Object[][] circleDataProvider() {
		List<CircleData> circles = getHierarchy().stream().flatMap(n -> n.getCircles().stream()).toList();
		return circles.stream().map(c -> new Object[] { c }).toArray(Object[][]::new);
	}

	@DataProvider(name = "clusterDataProvider")
	public Object[][] clusterDataProvider() {
		return circleDataProvider();
	}

	@DataProvider(name = "districtDataProvider")
	public Object[][] districtDataProvider() {
		List<ClusterData> clusters = getHierarchy().stream().flatMap(n -> n.getCircles().stream())
				.flatMap(c -> c.getClusters().stream()).toList();
		return clusters.stream().map(c -> new Object[] { c }).toArray(Object[][]::new);
	}

	@DataProvider(name = "siteDataProvider")
	public Object[][] siteDataProvider() {
		List<DistrictData> districts = getHierarchy().stream().flatMap(n -> n.getCircles().stream())
				.flatMap(c -> c.getClusters().stream()).flatMap(cl -> cl.getDistricts().stream()).toList();
		return districts.stream().map(d -> new Object[] { d }).toArray(Object[][]::new);
	}

	private Object[][] firstRowOnly(Object[][] allRows) {
		return (allRows != null && allRows.length > 0) ? new Object[][] { allRows[0] } : new Object[0][];
	}

	@DataProvider(name = "singleCircleDataProvider")
	public Object[][] singleCircleDataProvider() {
		return firstRowOnly(circleDataProvider());
	}

	@DataProvider(name = "singleClusterDataProvider")
	public Object[][] singleClusterDataProvider() {
		return firstRowOnly(clusterDataProvider());
	}

	@DataProvider(name = "singleDistrictDataProvider")
	public Object[][] singleDistrictDataProvider() {
		return firstRowOnly(districtDataProvider());
	}

	@DataProvider(name = "singleSiteDataProvider")
	public Object[][] singleSiteDataProvider() {
		return firstRowOnly(siteDataProvider());
	}

	@DataProvider(name = "geographyHierarchy")
	public Object[][] geographyHierarchy() {
		return nationalDataProvider();
	}
}
