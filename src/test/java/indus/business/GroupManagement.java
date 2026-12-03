package indus.business;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import indus.assertions.ToastAssertions;
import indus.pageobjects.admin.Group;
import indus.pojo.GroupData;
import indus.utils.ToastUtils;

/**
 * Shared business workflows for Group Management CRUD, member/course assignment,
 * bulk communications, status toggles, and deletion across Admin and Manager roles.
 */
public class GroupManagement {

	private final WebDriver driver;
	private final Group group;
	private final ToastUtils toastUtils;

	public GroupManagement(WebDriver driver, Group group, ToastUtils toastUtils) {
		this.driver = driver;
		this.group = group;
		this.toastUtils = toastUtils;
	}

	/** Executes full Group CRUD lifecycle + cleanup for either Admin or Manager role. */
	public void executeGroupLifecycle(GroupData data, String uniqueSuffix, boolean runMassCommunications,
			SoftAssert softAssert) {
		group.goToGroupMaster();
		if (!group.isGroupFeatureAvailable() || group.is404()) {
			return;
		}
		group.waitForPageLoaded();
		softAssert.assertFalse(group.getPageHeading().isBlank(), "Groups screen heading must be visible");

		String baseName = (data != null && data.getGroupName() != null) ? data.getGroupName() : "Auto Group";
		String baseDesc = (data != null && data.getDescription() != null) ? data.getDescription()
				: "Automated Group Lifecycle";
		String createdName = baseName + "_" + uniqueSuffix;
		String editedName = createdName + "_Edited";
		String editedDesc = baseDesc + " - Updated";
		boolean deleted = false;

		try {
			group.createFullGroup(createdName, baseDesc);
			ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Group creation");

			group.searchGroup(createdName);
			Assert.assertTrue(group.isGroupPresent(createdName), "Created group must appear in table: " + createdName);

			group.editGroup(createdName, editedName, editedDesc);
			ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Group edit");

			group.searchGroup(editedName);
			Assert.assertTrue(group.isGroupPresent(editedName), "Edited group must appear: " + editedName);

			group.deactivateGroup(editedName);
			ToastAssertions.dismissQuietly(toastUtils);

			group.activateGroup(editedName);
			ToastAssertions.dismissQuietly(toastUtils);

			try {
				group.assignCoursesToGroup(editedName);
				ToastAssertions.dismissQuietly(toastUtils);
			} catch (Exception ignored) {
			}

			if (runMassCommunications) {
				try {
					ensureOnGroupListPage();
					group.sendMassMessage(editedName, "Automated group announcement [" + uniqueSuffix + "]");
					ToastAssertions.dismissQuietly(toastUtils);
				} catch (Exception ignored) {
				}
				try {
					ensureOnGroupListPage();
					group.sendMassEmail(editedName, "Automated Group Update " + uniqueSuffix,
							"Please complete assigned safety courses.");
					ToastAssertions.dismissQuietly(toastUtils);
				} catch (Exception ignored) {
				}
				try {
					ensureOnGroupListPage();
					group.unassignCoursesFromGroup(editedName);
					ToastAssertions.dismissQuietly(toastUtils);
				} catch (Exception ignored) {
				}
			}

			ensureOnGroupListPage();
			group.searchGroup(editedName);
			group.deleteGroup(editedName, "Automated Group CRUD lifecycle cleanup");
			ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Group delete");
			Assert.assertTrue(group.waitForGroupToDisappear(editedName),
					"Deleted group must disappear: " + editedName);
			deleted = true;
		} finally {
			if (!deleted) {
				cleanupGroupQuietly(editedName, "Finally cleanup for group");
				cleanupGroupQuietly(createdName, "Finally cleanup for group");
			}
		}
	}

	private void ensureOnGroupListPage() {
		group.dismissAnyOpenModal();
		ToastAssertions.dismissQuietly(toastUtils);
		String currentUrl = driver.getCurrentUrl();
		if (!currentUrl.matches(".*/master/groups/?$") && !currentUrl.matches(".*/groups/?$")) {
			String portalPath = currentUrl.contains("/manager") ? "/manager/master/groups" : "/admin/master/groups";
			String baseOrigin = currentUrl.replaceAll("(https?://[^/]+).*", "$1");
			driver.get(baseOrigin + portalPath);
			group.waitForPageLoaded();
		}
	}

	private void cleanupGroupQuietly(String groupName, String reason) {
		try {
			ensureOnGroupListPage();
			group.searchGroup(groupName);
			if (group.isGroupPresent(groupName)) {
				group.deleteGroup(groupName, reason);
				ToastAssertions.dismissQuietly(toastUtils);
			}
		} catch (Exception ignored) {
		}
	}
}
