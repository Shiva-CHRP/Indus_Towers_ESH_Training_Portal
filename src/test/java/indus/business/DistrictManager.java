package indus.business;

import org.testng.asserts.SoftAssert;

import indus.assertions.ToastAssertions;
import indus.pageobjects.admin.District;
import indus.utils.ToastUtils;

/** Business workflows for District Master CRUD and validations. */
public class DistrictManager extends BaseMasterManager {

	private final District district;
	private final ClusterManager clusterManager;
	private final MasterAdapter adapter;

	public DistrictManager(District district, ClusterManager clusterManager, ToastUtils toastUtils) {
		super(toastUtils);
		this.district = district;
		this.clusterManager = clusterManager;
		this.adapter = new MasterAdapter(
				"District",
				district::goToDistrict,
				district::districtMenu,
				district::districtScreenName,
				name -> district.isDistrictPresent("Title", name),
				district::clickAddDistrict,
				district::addDistrictModel,
				district::districtTitle,
				district::addDistrictButtonDisable,
				district::isSubmitEnabled,
				district::inputDistrictTitle,
				district::clearDistrictTitle,
				district::getDistrictTitleValue,
				district::inputDistrictDescription,
				district::selectCluster,
				district::createDistrict,
				district::cancelAddDistrict,
				district::searchDistrict,
				p -> district.editDistrict(p.currentName, p.updatedName, p.updatedDescription),
				district::deactivateDistrict,
				district::activateDistrict,
				(name, reason) -> {
					district.deleteDistrict(name, reason);
					return true;
				},
				district::waitForDistrictToDisappear,
				district::dismissAnyOpenModal);
	}

	public void verifyMenu(SoftAssert softAssert) {
		verifyMenu(adapter, "District", softAssert);
	}

	public void verifyNavigation(SoftAssert softAssert) {
		verifyNavigation(adapter, "District", softAssert);
	}

	public void verifyAddPopup(String clusterName, String circleName, String nationalName, SoftAssert softAssert) {
		verifyAddModalAndFields(adapter, "Add District", "Test District Popup", "Popup check", clusterName,
				() -> ensureCluster(clusterName, circleName, nationalName), softAssert);
	}

	public void create(String districtName, String description, String clusterName, String circleName,
			String nationalName, SoftAssert softAssert) {
		createRecordAndVerify(adapter, districtName, description, clusterName,
				() -> ensureCluster(clusterName, circleName, nationalName), softAssert);
	}

	public void verifyAppearsInTable(String query, SoftAssert softAssert) {
		verifyAppearsInTable(adapter, query, softAssert);
	}

	public void editAndDeleteLifecycle(String currentName, String updatedName, String updatedDesc,
			String deleteReason, String clusterName, String circleName, String nationalName, SoftAssert softAssert) {
		executeEditDeactivateActivateDelete(adapter, currentName, updatedName, updatedDesc, deleteReason,
				clusterName, () -> ensureCluster(clusterName, circleName, nationalName), softAssert);
	}

	public void ensureExists(String title, String description, String clusterName, String circleName,
			String nationalName) {
		ensureExists(adapter, title, description, clusterName,
				() -> ensureCluster(clusterName, circleName, nationalName));
	}

	public void createRecord(String title, String description, String clusterName) {
		district.goToDistrict();
		district.clickAddDistrict();
		district.selectCluster(clusterName);
		district.inputDistrictTitle(title);
		district.inputDistrictDescription(description);
		district.createDistrict();
		ToastAssertions.dismissQuietly(toastUtils);
	}

	public boolean deleteIfPresent(String title, String reason) {
		try {
			district.dismissAnyOpenModal();
			district.goToDistrict();
			if (district.isDistrictPresent("Title", title)) {
				district.deleteDistrict(title, reason);
				ToastAssertions.dismissQuietly(toastUtils);
				return district.waitForDistrictToDisappear(title);
			}
		} catch (Exception ignored) {
		}
		return false;
	}

	private void ensureCluster(String clusterName, String circleName, String nationalName) {
		if (clusterManager != null && clusterName != null && !clusterName.isBlank()) {
			clusterManager.ensureExists(clusterName, "Parent Cluster entity", circleName, nationalName);
		}
	}
}
