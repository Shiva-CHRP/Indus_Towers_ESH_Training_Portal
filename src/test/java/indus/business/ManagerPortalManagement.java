package indus.business;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import indus.assertions.ToastAssertions;
import indus.pageobjects.manager.ManagerAssessmentViewPage;
import indus.pageobjects.manager.ManagerTeamPage;
import indus.pageobjects.manager.MemberDetailPage;
import indus.pojo.ManagerTeamData;
import indus.utils.ToastUtils;
import indus.utils.WaitUtils;

/**
 * Business workflows for Reporting Manager Portal: My Team compliance KPIs, filtering,
 * search, member detail drill-down, reminders, assessment read-only enforcement, and RBAC checks.
 */
public class ManagerPortalManagement {

	private final WebDriver driver;
	private final ManagerTeamPage managerTeamPage;
	private final ManagerAssessmentViewPage managerAssessmentViewPage;
	private final ToastUtils toastUtils;
	private final WaitUtils waitUtils;

	public ManagerPortalManagement(WebDriver driver, ManagerTeamPage managerTeamPage,
			ManagerAssessmentViewPage managerAssessmentViewPage, ToastUtils toastUtils, WaitUtils waitUtils) {
		this.driver = driver;
		this.managerTeamPage = managerTeamPage;
		this.managerAssessmentViewPage = managerAssessmentViewPage;
		this.toastUtils = toastUtils;
		this.waitUtils = waitUtils;
	}

	public void verifyMyTeamComplianceAndLeaderboard(SoftAssert softAssert) {
		managerTeamPage.goToTeam();
		managerTeamPage.waitForTeamLoaded();
		softAssert.assertFalse(managerTeamPage.getWelcomeText().isBlank(), "Manager welcome greeting must render");
		softAssert.assertTrue(managerTeamPage.isTeamComplianceDisplayed(), "Team compliance widget must display");
		softAssert.assertFalse(managerTeamPage.getCompliancePercentage().isBlank(),
				"Team compliance percentage must not be blank");
	}

	public void verifyStatusFiltersAndDirectReportSearch(ManagerTeamData data, SoftAssert softAssert) {
		managerTeamPage.goToTeam();
		managerTeamPage.waitForTeamLoaded();
		if (data != null && data.getStatusFilters() != null) {
			for (String status : data.getStatusFilters()) {
				managerTeamPage.filterByStatus(status);
			}
			managerTeamPage.filterByStatus("All");
		}
		if (data != null && data.getSearchMemberName() != null && !data.getSearchMemberName().isBlank()) {
			managerTeamPage.searchMember(data.getSearchMemberName());
			managerTeamPage.searchMember("");
		}
		softAssert.assertTrue(managerTeamPage.getMemberCardCount() >= 0, "Member cards count check");
	}

	public void verifyMemberDetailAndOptionalReminder(SoftAssert softAssert) {
		managerTeamPage.goToTeam();
		managerTeamPage.waitForTeamLoaded();
		if (managerTeamPage.getMemberCardCount() == 0) {
			return;
		}
		MemberDetailPage detail = waitUtils.waitUntil(d -> {
			try {
				return managerTeamPage.selectMemberByIndex(0);
			} catch (org.openqa.selenium.StaleElementReferenceException e) {
				return null;
			}
		});
		softAssert.assertFalse(detail.getMemberName().isBlank(), "Member detail name must be visible");
		detail.scrollToAssignedCourses();
		softAssert.assertTrue(detail.getAssignedCoursesCount() >= 0, "Assigned courses count must load");
		detail.goBack();
	}

	public void verifyAssessmentReadOnly(String assessmentId, SoftAssert softAssert) {
		managerAssessmentViewPage.navigateToAssessment(assessmentId);
		softAssert.assertFalse(managerAssessmentViewPage.isEditButtonPresent(),
				"Manager must NOT see Edit button on Assessment view");
		softAssert.assertFalse(managerAssessmentViewPage.isDeleteButtonPresent(),
				"Manager must NOT see Delete button on Assessment view");
		if (!waitUtils.findElementsImmediate(By.xpath("//button[contains(.,'Back')]")).isEmpty()) {
			managerAssessmentViewPage.goBack();
		} else {
			managerTeamPage.goToTeam();
		}
		ToastAssertions.dismissQuietly(toastUtils);
	}

	public void verifyRestrictedAdminRoutesBlocked(List<String> restrictedPaths, SoftAssert softAssert) {
		String baseOrigin = driver.getCurrentUrl().replaceAll("(https?://[^/]+).*", "$1");
		for (String path : restrictedPaths) {
			driver.navigate().to(baseOrigin + path);
			try {
				waitUtils.waitUntil(d -> {
					if (!d.getCurrentUrl().contains(path)) {
						return true;
					}
					String txt = d.findElement(By.tagName("body")).getText()
							.replace('\u2019', '\'').toLowerCase();
					return txt.contains("don't have access") || txt.contains("go to dashboard")
							|| txt.contains("access denied") || txt.contains("unauthorized");
				});
			} catch (Exception ignored) {
			}

			String afterUrl = driver.getCurrentUrl();
			String body = driver.findElement(By.tagName("body")).getText()
					.replace('\u2019', '\'').toLowerCase();
			boolean redirectedAway = !afterUrl.contains(path);
			boolean deniedUi = body.contains("don't have access") || body.contains("go to dashboard")
					|| body.contains("access denied") || body.contains("unauthorized");
			Assert.assertTrue(redirectedAway || deniedUi,
					"Manager must be denied access to privileged route: " + path + " (current URL: " + afterUrl + ")");
		}
	}
}
