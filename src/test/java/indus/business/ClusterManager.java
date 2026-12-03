package indus.business;

import org.testng.asserts.SoftAssert;

import indus.assertions.ToastAssertions;
import indus.pageobjects.admin.Cluster;
import indus.utils.ToastUtils;

/** Business workflows for Cluster Master CRUD and validations. */
public class ClusterManager extends BaseMasterManager {

	private final Cluster cluster;
	private final CircleManager circleManager;
	private final MasterAdapter adapter;

	public ClusterManager(Cluster cluster, CircleManager circleManager, ToastUtils toastUtils) {
		super(toastUtils);
		this.cluster = cluster;
		this.circleManager = circleManager;
		this.adapter = new MasterAdapter(
				"Cluster",
				cluster::goToCluster,
				cluster::clusterMenu,
				cluster::clusterScreenName,
				name -> cluster.isClusterPresent("Title", name),
				cluster::clickAddCluster,
				cluster::addClusterModel,
				cluster::clusterTitle,
				cluster::addClusterButtonDisable,
				cluster::isSubmitEnabled,
				cluster::inputClusterTitle,
				cluster::clearClusterTitle,
				cluster::getClusterTitleValue,
				cluster::inputClusterDescription,
				cluster::selectCircle,
				cluster::createCluster,
				cluster::cancelAddCluster,
				cluster::searchCluster,
				p -> cluster.editCluster(p.currentName, p.updatedName, p.updatedDescription),
				cluster::deactivateCluster,
				cluster::activateCluster,
				(name, reason) -> {
					cluster.deleteCluster(name, reason);
					return true;
				},
				cluster::waitForClusterToDisappear,
				cluster::dismissAnyOpenModal);
	}

	public void verifyMenu(SoftAssert softAssert) {
		verifyMenu(adapter, "Cluster", softAssert);
	}

	public void verifyNavigation(SoftAssert softAssert) {
		verifyNavigation(adapter, "Cluster", softAssert);
	}

	public void verifyAddPopup(String circleName, String nationalName, SoftAssert softAssert) {
		verifyAddModalAndFields(adapter, "Add Cluster", "Test Cluster Popup", "Popup check", circleName,
				() -> ensureCircle(circleName, nationalName), softAssert);
	}

	public void create(String clusterName, String description, String circleName, String nationalName,
			SoftAssert softAssert) {
		createRecordAndVerify(adapter, clusterName, description, circleName,
				() -> ensureCircle(circleName, nationalName), softAssert);
	}

	public void verifyAppearsInTable(String query, SoftAssert softAssert) {
		verifyAppearsInTable(adapter, query, softAssert);
	}

	public void editAndDeleteLifecycle(String currentName, String updatedName, String updatedDesc,
			String deleteReason, String circleName, String nationalName, SoftAssert softAssert) {
		executeEditDeactivateActivateDelete(adapter, currentName, updatedName, updatedDesc, deleteReason,
				circleName, () -> ensureCircle(circleName, nationalName), softAssert);
	}

	public void ensureExists(String title, String description, String circleName, String nationalName) {
		ensureExists(adapter, title, description, circleName, () -> ensureCircle(circleName, nationalName));
	}

	public void createRecord(String title, String description, String circleName) {
		cluster.goToCluster();
		cluster.clickAddCluster();
		cluster.selectCircle(circleName);
		cluster.inputClusterTitle(title);
		cluster.inputClusterDescription(description);
		cluster.createCluster();
		ToastAssertions.dismissQuietly(toastUtils);
	}

	public boolean deleteIfPresent(String title, String reason) {
		try {
			cluster.dismissAnyOpenModal();
			cluster.goToCluster();
			if (cluster.isClusterPresent("Title", title)) {
				cluster.deleteCluster(title, reason);
				ToastAssertions.dismissQuietly(toastUtils);
				return cluster.waitForClusterToDisappear(title);
			}
		} catch (Exception ignored) {
		}
		return false;
	}

	private void ensureCircle(String circleName, String nationalName) {
		if (circleManager != null && circleName != null && !circleName.isBlank()) {
			circleManager.ensureExists(circleName, "Parent Circle entity", nationalName);
		}
	}
}
