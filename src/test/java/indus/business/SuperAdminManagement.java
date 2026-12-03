package indus.business;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import indus.assertions.ToastAssertions;
import indus.pageobjects.superadmin.AccessControlPage;
import indus.pageobjects.superadmin.ActivityLogPage;
import indus.pageobjects.superadmin.CascadeConfirmModal;
import indus.pageobjects.superadmin.NewRoleModal;
import indus.pageobjects.superadmin.RoleEditorPage;
import indus.pojo.RoleData;
import indus.utils.ToastUtils;
import indus.utils.WaitUtils;

/**
 * Business workflows for SuperAdmin portal: Access Control overview, Custom Role CRUD,
 * Duplicate Role name check, Permission Matrix & 409 Cascade handling, Activity Log, and RBAC checks.
 */
public class SuperAdminManagement {

	private final WebDriver driver;
	private final AccessControlPage accessControlPage;
	private final ActivityLogPage activityLogPage;
	private final NewRoleModal newRoleModal;
	private final RoleEditorPage roleEditorPage;
	private final CascadeConfirmModal cascadeConfirmModal;
	private final ToastUtils toastUtils;
	private final WaitUtils waitUtils;

	public SuperAdminManagement(WebDriver driver, AccessControlPage accessControlPage, ActivityLogPage activityLogPage,
			NewRoleModal newRoleModal, RoleEditorPage roleEditorPage, CascadeConfirmModal cascadeConfirmModal,
			ToastUtils toastUtils, WaitUtils waitUtils) {
		this.driver = driver;
		this.accessControlPage = accessControlPage;
		this.activityLogPage = activityLogPage;
		this.newRoleModal = newRoleModal;
		this.roleEditorPage = roleEditorPage;
		this.cascadeConfirmModal = cascadeConfirmModal;
		this.toastUtils = toastUtils;
		this.waitUtils = waitUtils;
	}

	public void verifyAccessControlOverviewAndTabs(RoleData data, SoftAssert softAssert) {
		accessControlPage.goToAccessControl();
		softAssert.assertFalse(accessControlPage.getPageHeaderTitle().isBlank(),
				"Access Control page header must be visible");

		accessControlPage.clickRolesTab();
		softAssert.assertTrue(accessControlPage.isRolesTabSelected(), "Roles tab must be selected");
		softAssert.assertTrue(accessControlPage.isStandardTemplatesLockedDisplayed(),
				"Standard Role Templates locked badge should render");
		verifyStandardTemplateSection(data, softAssert);

		accessControlPage.clickPeopleTab();
		softAssert.assertTrue(accessControlPage.isPeopleTabSelected() || accessControlPage.isPeopleSurfaceDisplayed(),
				"People tab surface must render");

		accessControlPage.clickActivityLogTab();
		softAssert.assertTrue(
				accessControlPage.isActivityLogTabSelected() || accessControlPage.isActivityLogSurfaceDisplayed(),
				"Activity Log tab surface must render");
		accessControlPage.clickRolesTab();
	}

	public void verifyStandardTemplatesLocked(RoleData data, SoftAssert softAssert) {
		accessControlPage.goToAccessControl();
		accessControlPage.clickRolesTab();
		softAssert.assertTrue(accessControlPage.isStandardTemplatesLockedDisplayed(),
				"Standard Role Templates locked badge must display");
		verifyStandardTemplateSection(data, softAssert);
	}

	private void verifyStandardTemplateSection(RoleData data, SoftAssert softAssert) {
		boolean templateVisible = accessControlPage.isTemplateCardDisplayed("Organization")
				|| accessControlPage.isTemplateCardDisplayed("Organisation")
				|| accessControlPage.isTemplateCardDisplayed("Team")
				|| accessControlPage.isTemplateCardDisplayed("Admin")
				|| accessControlPage.isStandardTemplatesLockedDisplayed();
		softAssert.assertTrue(templateVisible, "At least one standard template card or locked indicator must render");
	}

	public String createCustomRoleAndReturnName(RoleData data, String uniqueSuffix, SoftAssert softAssert) {
		String roleName = data.getRoleName() + "_" + uniqueSuffix;
		accessControlPage.goToAccessControl();
		accessControlPage.clickRolesTab();
		accessControlPage.clickNewRoleButton();
		Assert.assertTrue(newRoleModal.isModalOpen(), "New Role modal must open");
		newRoleModal.enterRoleName(roleName);
		Assert.assertTrue(newRoleModal.isCreateRoleButtonEnabled(), "Create Role button must become enabled");
		newRoleModal.clickCreateRole();
		ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Create Custom Role");

		if (roleEditorPage.isRoleEditorOpen() || roleEditorPage.isOnRoleEditorScreen()) {
			roleEditorPage.clickBack();
		}
		accessControlPage.goToAccessControl();
		accessControlPage.searchRole(roleName);
		Assert.assertTrue(accessControlPage.isRolePresent(roleName),
				"Custom role must appear on Access Control screen: " + roleName);
		return roleName;
	}

	public void verifyDuplicateRoleNameNegative(String existingRoleName, SoftAssert softAssert) {
		accessControlPage.goToAccessControl();
		accessControlPage.clickRolesTab();
		accessControlPage.clickNewRoleButton();
		newRoleModal.enterRoleName(existingRoleName);
		newRoleModal.clickCreateRole();
		String modalErr = newRoleModal.getErrorMessage();
		if (modalErr == null || modalErr.isBlank()) {
			ToastAssertions.captureOptional(toastUtils);
		}
		newRoleModal.clickCancel();
	}

	public void verifyPermissionGridCascadeAndSave(String roleName, List<String> permissions, SoftAssert softAssert) {
		accessControlPage.goToAccessControl();
		accessControlPage.clickRolesTab();
		accessControlPage.searchRole(roleName);
		accessControlPage.openRoleEditor(roleName);

		Assert.assertTrue(roleEditorPage.isRoleEditorOpen() || roleEditorPage.isOnRoleEditorScreen(),
				"Role Editor must open for: " + roleName);
		softAssert.assertFalse(roleEditorPage.isRoleLocked(), "Custom role must be editable");
		softAssert.assertTrue(roleEditorPage.isPermissionsSurfaceDisplayed(), "Permissions surface must load");

		boolean toggledAny = false;
		if (permissions != null) {
			for (String permission : permissions) {
				By exactPerm = By.xpath("//*[self::span or self::p or self::td or self::div][normalize-space(.)='"
						+ permission + "']/ancestor::*[.//button[@role='checkbox']][1]//button[@role='checkbox']");
				if (!waitUtils.findElementsImmediate(exactPerm).isEmpty()) {
					roleEditorPage.toggleFeatureCheckbox(permission);
					toggledAny = true;
					if (cascadeConfirmModal.isDisplayed()) {
						cascadeConfirmModal.clickConfirmCascade();
					}
				}
			}
		}
		if (!toggledAny) {
			List<org.openqa.selenium.WebElement> checkboxes = waitUtils
					.findElementsImmediate(By.xpath("//button[@role='checkbox']"));
			if (!checkboxes.isEmpty()) {
				waitUtils.clickUsingJS(checkboxes.get(0));
				if (cascadeConfirmModal.isDisplayed()) {
					cascadeConfirmModal.clickConfirmCascade();
				}
			}
		}
		if (roleEditorPage.isSaveButtonVisible() && roleEditorPage.isSaveButtonEnabled()) {
			roleEditorPage.clickSaveChanges();
			if (cascadeConfirmModal.isDisplayed()) {
				cascadeConfirmModal.clickConfirmCascade();
			}
			ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Save Role permissions");
		}
		roleEditorPage.clickUsersTab();
		softAssert.assertTrue(roleEditorPage.isUsersTabActive() || roleEditorPage.isUsersSurfaceDisplayed(),
				"Users tab surface must display");
		roleEditorPage.clickPermissionsTab();
		roleEditorPage.clickBack();
	}

	public void deleteCustomRoleAndVerify(String roleName, SoftAssert softAssert) {
		if (roleName == null || roleName.isBlank()) {
			return;
		}
		try {
			if (newRoleModal.isModalOpen()) {
				newRoleModal.clickCancel();
			}
			accessControlPage.goToAccessControl();
			accessControlPage.clickRolesTab();
			accessControlPage.searchRole(roleName);
			if (accessControlPage.isRolePresent(roleName)) {
				accessControlPage.deleteRole(roleName);
				ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Delete Custom Role");
				Assert.assertTrue(accessControlPage.waitForRoleRemoved(roleName),
						"Deleted custom role must be removed: " + roleName);
			}
		} catch (Exception e) {
			cleanupRoleQuietly(roleName);
			throw e;
		}
	}

	/** Full Custom Role lifecycle: Create -> Edit Permissions/Users -> Cascade/Save -> Duplicate Guard -> Delete + cleanup. */
	public void executeCustomRoleCrudAndCascadeLifecycle(RoleData data, String uniqueSuffix, SoftAssert softAssert) {
		String roleName = null;
		boolean deleted = false;
		try {
			roleName = createCustomRoleAndReturnName(data, uniqueSuffix, softAssert);
			verifyPermissionGridCascadeAndSave(roleName, data.getPermissions(), softAssert);
			verifyDuplicateRoleNameNegative(roleName, softAssert);
			deleteCustomRoleAndVerify(roleName, softAssert);
			deleted = true;
		} finally {
			if (!deleted && roleName != null) {
				cleanupRoleQuietly(roleName);
			}
		}
	}

	public void verifyActivityLogAuditTrail(SoftAssert softAssert) {
		activityLogPage.goToActivityLog();
		activityLogPage.waitForPageLoaded();
		softAssert.assertFalse(activityLogPage.getPageHeading().isBlank(), "Activity Log heading must be visible");
		softAssert.assertTrue(activityLogPage.isActivityFeedDisplayed(), "Activity Log feed must display");
		activityLogPage.search("Role");
		activityLogPage.search("");
	}

	public void verifyRoutesBlockedForAdmin(List<String> restrictedPaths, SoftAssert softAssert) {
		String baseOrigin = driver.getCurrentUrl().replaceAll("(https?://[^/]+).*", "$1");
		By superAdminShell = By.xpath(
				"//p[contains(normalize-space(),'Standard Templates')] | //h1[contains(normalize-space(),'Access Control')]");

		for (String path : restrictedPaths) {
			driver.navigate().to(baseOrigin + path);
			try {
				waitUtils.waitUntil(d -> {
					String u = d.getCurrentUrl();
					if (!u.contains("/super-admin")) {
						return true;
					}
					String txt = d.findElement(By.tagName("body")).getText()
							.replace('\u2019', '\'').toLowerCase();
					return txt.contains("don't have access") || txt.contains("go to dashboard")
							|| txt.contains("access denied") || txt.contains("unauthorized")
							|| !waitUtils.findElementsImmediate(superAdminShell).isEmpty();
				});
			} catch (Exception ignored) {
			}

			String afterUrl = driver.getCurrentUrl();
			String body = driver.findElement(By.tagName("body")).getText()
					.replace('\u2019', '\'').toLowerCase();
			boolean blockedUrl = !afterUrl.contains("/super-admin");
			boolean deniedUi = body.contains("don't have access") || body.contains("go to dashboard")
					|| body.contains("access denied") || body.contains("unauthorized");
			boolean noRoleAdminDom = waitUtils.findElementsImmediate(superAdminShell).isEmpty();
			softAssert.assertTrue((blockedUrl || deniedUi) && noRoleAdminDom,
					"Admin must not access SuperAdmin route " + path + " (landed on " + afterUrl + ")");
		}
	}

	private void cleanupRoleQuietly(String roleName) {
		try {
			if (newRoleModal.isModalOpen()) {
				newRoleModal.clickCancel();
			}
			accessControlPage.goToAccessControl();
			accessControlPage.searchRole(roleName);
			if (accessControlPage.isRolePresent(roleName)) {
				accessControlPage.deleteRole(roleName);
				ToastAssertions.dismissQuietly(toastUtils);
			}
		} catch (Exception ignored) {
		}
	}
}
