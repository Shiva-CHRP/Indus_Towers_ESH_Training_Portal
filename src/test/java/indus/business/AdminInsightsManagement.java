package indus.business;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import indus.assertions.ToastAssertions;
import indus.pageobjects.admin.Feedback;
import indus.pageobjects.admin.Organogram;
import indus.pageobjects.admin.Overview;
import indus.pageobjects.admin.Profile;
import indus.pageobjects.admin.RaiseTicket;
import indus.pageobjects.admin.RecoveryCenter;
import indus.pageobjects.admin.Reports;
import indus.pageobjects.admin.SkillMatrix;
import indus.pojo.SupportTicketData;
import indus.utils.ToastUtils;
import indus.utils.WaitUtils;

/**
 * Business workflows for Overview, Organogram, Skill Matrix, Reports, Feedback,
 * Raise Ticket, Recovery Center, and Profile across Admin, SuperAdmin, and Manager portals.
 */
public class AdminInsightsManagement {

	private final Overview overview;
	private final Organogram organogram;
	private final SkillMatrix skillMatrix;
	private final Reports reports;
	private final Feedback feedback;
	private final RaiseTicket raiseTicket;
	private final RecoveryCenter recoveryCenter;
	private final Profile profile;
	private final ToastUtils toastUtils;
	private final WaitUtils waitUtils;

	public AdminInsightsManagement(Overview overview, Organogram organogram, SkillMatrix skillMatrix,
			Reports reports, Feedback feedback, RaiseTicket raiseTicket, RecoveryCenter recoveryCenter,
			Profile profile, ToastUtils toastUtils, WaitUtils waitUtils) {
		this.overview = overview;
		this.organogram = organogram;
		this.skillMatrix = skillMatrix;
		this.reports = reports;
		this.feedback = feedback;
		this.raiseTicket = raiseTicket;
		this.recoveryCenter = recoveryCenter;
		this.profile = profile;
		this.toastUtils = toastUtils;
		this.waitUtils = waitUtils;
	}

	public void verifyOverviewDashboard(SoftAssert softAssert) {
		overview.goToOverview();
		overview.waitForPageLoaded();
		softAssert.assertFalse(overview.getWelcomeText().isBlank(), "Overview welcome banner must be visible");
		softAssert.assertTrue(overview.isOverallComplianceDisplayed(), "Overall compliance section must be visible");
		softAssert.assertFalse(overview.getCompliancePercentage().isBlank(), "Compliance percentage must be shown");
		overview.clickRefresh();
	}

	public void verifyOrganogramViews(String searchQuery, SoftAssert softAssert) {
		organogram.goToOrganogram();
		organogram.waitForPageLoaded();
		softAssert.assertFalse(organogram.getPageHeading().isBlank(), "Organogram heading must be visible");
		organogram.clickListView();
		if (searchQuery != null && !searchQuery.isBlank()
				&& !waitUtils.findElementsImmediate(By.xpath("//input[contains(@placeholder,'Search')]")).isEmpty()) {
			organogram.search(searchQuery);
			organogram.search("");
		}
		organogram.clickTableView();
		organogram.clickOrgChartView();
		organogram.clickCanvasView();
	}

	public void verifySkillMatrix(SoftAssert softAssert) {
		skillMatrix.goToSkillMatrix();
		skillMatrix.waitForPageLoaded();
		softAssert.assertFalse(skillMatrix.getPageHeading().isBlank(), "Skill Matrix heading must be visible");
		softAssert.assertTrue(
				skillMatrix.isCompetencyScaleDisplayed() || skillMatrix.isWorkflowSectionDisplayed()
						|| skillMatrix.isComingSoonBadgeDisplayed(),
				"Skill Matrix sections must render");
	}

	public void verifyReportsAndClusterExport(SoftAssert softAssert) {
		reports.goToReports();
		reports.waitForPageLoaded();
		softAssert.assertTrue(reports.getReportsHeading().contains("Reports"), "Reports heading must be visible");
		Assert.assertTrue(reports.isExportButtonVisible(), "Export button must be visible on Compliance Reports");
		reports.clickExportReport();
		ToastAssertions.dismissQuietly(toastUtils);
		reports.goToClusterWiseReport();
	}

	public void verifyFeedbackSearch(String query, SoftAssert softAssert) {
		feedback.goToFeedback();
		feedback.waitForPageLoaded();
		softAssert.assertFalse(feedback.getPageHeading().isBlank(), "Feedback screen heading must be visible");
		if (query != null && !query.isBlank()
				&& !waitUtils.findElementsImmediate(By.xpath("//input[contains(@placeholder,'Search feedback')]")).isEmpty()) {
			feedback.searchFeedback(query);
			feedback.searchFeedback("");
		}
	}

	public void verifyRaiseTicketValidation(SupportTicketData ticket, SoftAssert softAssert) {
		raiseTicket.goToRaiseTicket();
		raiseTicket.waitForPageLoaded();
		softAssert.assertFalse(raiseTicket.getPageHeading().isBlank(), "Raise Ticket screen heading must be visible");
		if (raiseTicket.isNewTicketButtonPresent()) {
			raiseTicket.openNewTicketModal();
			softAssert.assertTrue(raiseTicket.isNewTicketModalDisplayed(), "New Ticket modal must open");
			raiseTicket.enterSubject(ticket.getTicketSubject());
			raiseTicket.enterDescription(ticket.getDescription());
			raiseTicket.cancelNewTicket();
		}
		raiseTicket.searchTickets(ticket.getTicketSubject());
	}

	public void verifyRecoveryCenterNavigation(SoftAssert softAssert) {
		recoveryCenter.goToRecoveryCenter();
		recoveryCenter.waitForPageLoaded();
		softAssert.assertFalse(recoveryCenter.getPageHeading().isBlank(), "Recovery Center heading must be visible");
		recoveryCenter.selectDeletedItemsTab();
		softAssert.assertTrue(recoveryCenter.isDeletedItemsTabSelected(), "Deleted Items tab must be active");
		recoveryCenter.selectRestoredHistoryTab();
		softAssert.assertTrue(recoveryCenter.isRestoredHistoryTabSelected(), "Restored History tab must be active");
		recoveryCenter.selectDeletedItemsTab();
	}

	public void verifyProfileAndChangePasswordModal(SoftAssert softAssert) {
		profile.goToProfile();
		profile.waitForPageLoaded();
		softAssert.assertTrue(profile.isPersonalInformationDisplayed(), "Personal information section must render");
		softAssert.assertTrue(profile.isSecuritySectionDisplayed(), "Security section must render");
		profile.openChangePasswordModal();
		softAssert.assertTrue(profile.isChangePasswordModalOpen(), "Change Password modal must open");
		profile.cancelChangePassword();
	}
}
