package indus.business;

import org.testng.asserts.SoftAssert;

import indus.assertions.ToastAssertions;
import indus.pageobjects.admin.AssignTraining;
import indus.utils.ToastUtils;

/**
 * Shared business workflows for Assign Training (wizard completion, audience selection,
 * enrolled detail unassign) used by Admin and Manager portals.
 */
public class AssignTrainingManagement {

	private final AssignTraining assignTraining;
	private final ToastUtils toastUtils;

	public AssignTrainingManagement(AssignTraining assignTraining, ToastUtils toastUtils) {
		this.assignTraining = assignTraining;
		this.toastUtils = toastUtils;
	}

	public void verifyAssignTrainingLifecycleAndUnassign(SoftAssert softAssert) {
		assignTraining.goToAssignTraining();
		softAssert.assertTrue(assignTraining.assignTrainingName().contains("Assign"),
				"Assign Training screen heading mismatch");

		assignTraining.clickOnAssignTraining();
		assignTraining.selectFirstCourse();
		assignTraining.clickNextButton();

		assignTraining.selectAudienceMember();
		assignTraining.clickNextButton();
		assignTraining.confirmAssignment();
		ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Assign Training confirm");

		assignTraining.goToAssignTraining();
		if (assignTraining.clickOnViewDetailOnCard()) {
			int beforeCount = assignTraining.getEnrolledLearnersCount();
			if (beforeCount > 0) {
				assignTraining.unassignFirstAssignedMember();
				ToastAssertions.dismissQuietly(toastUtils);
			}
			assignTraining.backToCoursesPage();
		}
	}

	public void verifyManagerAssignScreenAccessible(SoftAssert softAssert) {
		assignTraining.goToAssignTraining();
		softAssert.assertFalse(assignTraining.assignTrainingName().isBlank(),
				"Manager Assign Training screen heading must be visible");
		softAssert.assertTrue(assignTraining.addAssignTrainingButtonEnable(),
				"Assign Training action button should be accessible for Manager");
	}
}
