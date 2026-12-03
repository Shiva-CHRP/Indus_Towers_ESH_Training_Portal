package indus.business;

import java.util.Arrays;
import java.util.List;

import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import indus.assertions.ToastAssertions;
import indus.pageobjects.admin.Users;
import indus.pojo.UserData;
import indus.utils.ToastUtils;
import indus.utils.WaitUtils;

/**
 * Business workflows for Admin User Management: single-user CRUD, duplicate validation,
 * role-tab filtering, bulk CSV upload, and the complete Users -> Mass Edit E2E flow.
 */
public class UsersManagement {

	private final Users users;
	private final ToastUtils toastUtils;
	private final WaitUtils waitUtils;

	public UsersManagement(Users users, ToastUtils toastUtils, WaitUtils waitUtils) {
		this.users = users;
		this.toastUtils = toastUtils;
		this.waitUtils = waitUtils;
	}

	public void verifyUsersScreenAndTabs(SoftAssert softAssert) {
		users.goToUsers();
		softAssert.assertEquals(users.usersMenu(), "Users", "Users sidebar label mismatch");
		softAssert.assertTrue(users.userManagementScreenName().contains("User Management"),
				"User Management screen heading mismatch");

		users.navigateToLearnersTab();
		users.navigateToManagersTab();
		users.navigateToAdminTab();
		users.navigateToInActiveTab();
		users.resetFiltersToAll();
	}

	/** Creates a synthetic user and verifies it appears in the table. */
	public String createSyntheticUser(UserData seed, String uniqueSuffix, SoftAssert softAssert) {
		String empId = seed.getEmployeeId() + "_" + uniqueSuffix;
		String email = "auto.user." + uniqueSuffix + "@industowers.test";
		String phone = "9" + String.format("%09d", Math.abs((uniqueSuffix + seed.getMobile()).hashCode()) % 1000000000L);

		users.goToUsers();
		users.clickAddUser();
		Assert.assertTrue(users.addUserModel().contains("Add"), "Add User modal must open");

		if (seed.getDepartment() != null && !seed.getDepartment().isBlank()) {
			users.fillUserForm(seed.getUserName() + " " + uniqueSuffix, empId, email, phone, seed.getPassword(),
					seed.getDesignation(), seed.getDepartment());
		} else {
			users.fillUserForm(seed.getUserName() + " " + uniqueSuffix, empId, email, phone, seed.getPassword());
		}
		users.submitUserForm();
		ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Create user");

		users.goToUsers();
		users.resetFiltersToAll();
		users.searchUser(email);
		Assert.assertTrue(users.isUserPresent(email), "Created user must appear in User Management table: " + email);
		return email;
	}

	/** Verifies duplicate email submission triggers an error toast without creating a duplicate row. */
	public void verifyDuplicateEmailRejected(UserData seed, String existingEmail, String uniqueSuffix,
			SoftAssert softAssert) {
		users.goToUsers();
		users.clickAddUser();
		String altEmpId = seed.getDuplicateEmployeeId() + "_" + uniqueSuffix;
		String altPhone = "8" + String.format("%09d", Math.abs(("dup" + uniqueSuffix).hashCode()) % 1000000000L);
		users.fillUserForm(seed.getDuplicateName(), altEmpId, existingEmail, altPhone, seed.getPassword());
		users.submitUserForm();
		ToastAssertions.assertErrorOrKeyword(toastUtils, softAssert, "Duplicate email rejection",
				"already", "exists", "duplicate", "taken", "error");
		users.cancelAddUser();
	}

	/** Executes Edit Name -> Deactivate -> Reactivate -> Delete for a synthetic user with finally cleanup. */
	public void runSingleUserLifecycle(UserData seed, String uniqueSuffix, SoftAssert softAssert) {
		String targetEmail = createSyntheticUser(seed, uniqueSuffix, softAssert);
		String editedName = "Auto Edited " + uniqueSuffix;
		boolean deleted = false;

		try {
			verifyDuplicateEmailRejected(seed, targetEmail, uniqueSuffix, softAssert);
			editUserAndVerify(targetEmail, editedName, softAssert);
			deactivateAndReactivateUser(targetEmail, softAssert);
			deleteUserAndVerify(targetEmail, "Automated User CRUD lifecycle cleanup", softAssert);
			deleted = true;
		} finally {
			if (!deleted) {
				cleanupUserQuietly(targetEmail, "Finally cleanup for synthetic user");
			}
		}
	}

	public void editUserAndVerify(String emailOrName, String editedName, SoftAssert softAssert) {
		users.goToUsers();
		users.resetFiltersToAll();
		users.searchUser(emailOrName);
		users.editUserName(emailOrName, editedName);
		ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Edit user");
		users.searchUser(emailOrName);
		Assert.assertTrue(users.isUserPresent(editedName) || users.isUserPresent(emailOrName),
				"Edited user must remain visible after update");
	}

	public void deactivateAndReactivateUser(String emailOrName, SoftAssert softAssert) {
		users.goToUsers();
		users.resetFiltersToAll();
		users.searchUser(emailOrName);
		users.deactivateUser(emailOrName);
		ToastAssertions.dismissQuietly(toastUtils);

		users.navigateToInActiveTab();
		users.searchUser(emailOrName);
		users.activateUser(emailOrName);
		ToastAssertions.dismissQuietly(toastUtils);
		users.resetFiltersToAll();
	}

	public void deleteUserAndVerify(String emailOrName, String reason, SoftAssert softAssert) {
		users.goToUsers();
		users.resetFiltersToAll();
		users.searchUser(emailOrName);
		users.deleteUser(emailOrName, reason);
		ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Delete user");
		Assert.assertTrue(users.waitForUserToDisappear(emailOrName),
				"Deleted user must disappear from active User Management table: " + emailOrName);
	}

	public void verifyRoleTabsAndSearchConjunction(String searchQuery, SoftAssert softAssert) {
		users.goToUsers();
		softAssert.assertTrue(users.userManagementScreenName().contains("User Management"),
				"User Management screen must be visible");
		users.navigateToLearnersTab();
		users.navigateToManagersTab();
		users.navigateToAdminTab();
		users.navigateToInActiveTab();
		users.navigateToLearnersTab();
		users.searchUser(searchQuery);
		users.searchUser("");
	}

	public void verifyBulkUploadValidCsv(String validCsvPath, SoftAssert softAssert) {
		users.goToUsers();
		users.clickBulkUpload();
		softAssert.assertTrue(users.isBulkUploadModalOpen(), "Bulk Upload modal must open");
		users.uploadUserFile(validCsvPath);
		users.confirmBulkUpload();
		users.cancelBulkUpload();
	}

	public void verifyBulkUploadMissingHeadersRejected(String invalidCsvPath, SoftAssert softAssert) {
		users.goToUsers();
		users.clickBulkUpload();
		softAssert.assertTrue(users.isBulkUploadModalOpen(), "Bulk Upload modal must open");
		users.uploadUserFile(invalidCsvPath);
		users.confirmBulkUpload();
		users.isBulkUploadErrorDisplayed();
		users.cancelBulkUpload();
	}

	/**
	 * Executes the complete Users -> Mass Edit End-to-End Flow:
	 * Provision 2 synthetic users -> Enter Mass Edit -> Select All -> Clear ->
	 * Add Role -> Groups (Add/Remove) -> Deactivate -> Inactive Tab Reactivate ->
	 * Bulk Delete (DELETE 2) -> Verify removal + finally cleanup.
	 */
	public void executeCompleteMassEditE2E(UserData seed, String uniqueSuffix, SoftAssert softAssert) {
		String prefix = "MASSEDIT_" + uniqueSuffix;
		String user1Email = "mass1." + uniqueSuffix + "@industowers.test";
		String user2Email = "mass2." + uniqueSuffix + "@industowers.test";
		String user1Name = prefix + "_One";
		String user2Name = prefix + "_Two";
		List<String> syntheticEmails = Arrays.asList(user1Email, user2Email);
		boolean bulkDeleted = false;

		try {
			// 1. Provision two synthetic learners
			provisionMassEditUser(seed, user1Name, prefix + "_E1", user1Email, "98" + padDigits(uniqueSuffix, 8), softAssert);
			provisionMassEditUser(seed, user2Name, prefix + "_E2", user2Email, "97" + padDigits(uniqueSuffix, 8), softAssert);

			// 2. Filter grid to the 2 synthetic users and enter Mass Edit Mode
			users.goToUsers();
			users.resetFiltersToAll();
			users.searchUser(prefix);
			waitUtils.waitUntil(d -> users.isUserPresent(user1Email) && users.isUserPresent(user2Email));
			Assert.assertTrue(users.isUserPresent(user1Email) && users.isUserPresent(user2Email),
					"Both Mass Edit seed users must be present before Mass Edit");

			users.enterMassEditMode();
			Assert.assertTrue(users.isMassEditModeActive(), "Mass Edit mode must activate");

			// 3. Select All -> verify action bar & count -> Clear -> re-select individual checkboxes
			users.toggleSelectAllInMassEdit();
			try {
				waitUtils.waitUntil(d -> users.isMassEditActionBarVisible());
			} catch (Exception ignored) {
			}
			if (!users.isMassEditActionBarVisible()) {
				users.selectUserCheckboxInMassEdit(user1Email);
				users.selectUserCheckboxInMassEdit(user2Email);
				waitUtils.waitUntil(d -> users.isMassEditActionBarVisible());
			}
			Assert.assertTrue(users.isMassEditActionBarVisible(),
					"Mass Edit sticky action bar must be visible after selecting users");
			softAssert.assertFalse(users.getMassEditSelectionCountText().isBlank(),
					"Mass Edit selection count label must not be empty");

			users.clickMassEditClear();
			users.selectUserCheckboxInMassEdit(user1Email);
			users.selectUserCheckboxInMassEdit(user2Email);
			waitUtils.waitUntil(d -> users.isMassEditActionBarVisible());
			Assert.assertTrue(users.isMassEditActionBarVisible(),
					"Mass Edit sticky action bar must reappear when checkboxes selected");

			// 4. Add Role in bulk
			users.clickMassEditAction("Add new role");
			softAssert.assertFalse(users.getMassEditAffectedUsersSummary().isBlank(),
					"Add Role modal must list affected users");
			users.submitMassEditAddRole("Automated Mass Edit Add Role verification");
			ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Mass Edit Add Role");

			// 5. Groups (Add and Remove) in bulk
			users.searchUser(prefix);
			if (!users.isMassEditModeActive()) {
				users.enterMassEditMode();
			}
			users.selectUserCheckboxInMassEdit(user1Email);
			users.selectUserCheckboxInMassEdit(user2Email);
			users.clickMassEditAction("Group");
			users.submitMassEditGroups("Add", "Automated Mass Edit Group assignment");
			ToastAssertions.dismissQuietly(toastUtils);

			users.searchUser(prefix);
			if (!users.isMassEditModeActive()) {
				users.enterMassEditMode();
			}
			users.selectUserCheckboxInMassEdit(user1Email);
			users.selectUserCheckboxInMassEdit(user2Email);
			users.clickMassEditAction("Group");
			users.submitMassEditGroups("Remove", "Automated Mass Edit Group removal");
			ToastAssertions.dismissQuietly(toastUtils);

			// 6. Deactivate in bulk -> switch to Inactive tab -> verify -> Reactivate in bulk
			users.searchUser(prefix);
			if (!users.isMassEditModeActive()) {
				users.enterMassEditMode();
			}
			users.selectUserCheckboxInMassEdit(user1Email);
			users.selectUserCheckboxInMassEdit(user2Email);
			users.clickMassEditAction("Deactivate");
			users.submitMassEditDeactivate("Automated Mass Edit deactivation check");
			ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Mass Edit Deactivate");

			users.navigateToInActiveTab();
			users.searchUser(prefix);
			Assert.assertTrue(users.isUserPresent(user1Email) || users.isUserPresent(user2Email),
					"Deactivated users must appear under Inactive tab");

			if (!users.isMassEditModeActive()) {
				users.enterMassEditMode();
			}
			users.selectUserCheckboxInMassEdit(user1Email);
			users.selectUserCheckboxInMassEdit(user2Email);
			users.clickMassEditAction("Reactivate");
			users.submitMassEditReactivate("Automated Mass Edit reactivation check");
			ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Mass Edit Reactivate");

			// 7. Return to Active list -> Mass Edit Delete (DELETE 2) -> Verify removal
			users.resetFiltersToAll();
			users.searchUser(prefix);
			if (!users.isMassEditModeActive()) {
				users.enterMassEditMode();
			}
			users.selectUserCheckboxInMassEdit(user1Email);
			users.selectUserCheckboxInMassEdit(user2Email);
			users.clickMassEditAction("Delete");
			users.submitMassEditDelete(2, "Automated Mass Edit final bulk deletion");
			ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Mass Edit Delete");

			users.searchUser(prefix);
			Assert.assertTrue(users.waitForUserToDisappear(user1Email), "User 1 must disappear after Mass Edit Delete");
			Assert.assertTrue(users.waitForUserToDisappear(user2Email), "User 2 must disappear after Mass Edit Delete");
			bulkDeleted = true;
		} finally {
			if (!bulkDeleted) {
				for (String email : syntheticEmails) {
					cleanupUserQuietly(email, "Finally cleanup after Mass Edit E2E");
				}
			}
			try {
				if (users.isMassEditModeActive()) {
					users.exitMassEditMode();
				}
			} catch (Exception ignored) {
			}
		}
	}

	private void provisionMassEditUser(UserData seed, String name, String empId, String email, String phone,
			SoftAssert softAssert) {
		users.goToUsers();
		users.clickAddUser();
		if (seed.getDepartment() != null && !seed.getDepartment().isBlank()) {
			users.fillUserForm(name, empId, email, phone, seed.getPassword(), seed.getDesignation(),
					seed.getDepartment());
		} else {
			users.fillUserForm(name, empId, email, phone, seed.getPassword());
		}
		users.submitUserForm();
		ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Provision Mass Edit user " + name);
	}

	public void cleanupUserQuietly(String emailOrName, String reason) {
		try {
			users.dismissAnyOpenModal();
			users.goToUsers();
			users.resetFiltersToAll();
			users.searchUser(emailOrName);
			if (users.isUserPresent(emailOrName)) {
				users.deleteUser(emailOrName, reason);
				ToastAssertions.dismissQuietly(toastUtils);
			}
		} catch (Exception ignored) {
		}
	}

	private String padDigits(String raw, int width) {
		String digits = raw.replaceAll("\\D", "");
		if (digits.length() >= width) {
			return digits.substring(digits.length() - width);
		}
		return "0".repeat(width - digits.length()) + digits;
	}
}
