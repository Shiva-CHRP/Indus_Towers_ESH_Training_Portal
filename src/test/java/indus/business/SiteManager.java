package indus.business;

import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import indus.assertions.ToastAssertions;
import indus.pageobjects.admin.Site;
import indus.utils.ToastUtils;

/** Business workflows for Site Master CRUD and validations. */
public class SiteManager extends BaseMasterManager {

	private final Site site;
	private final DistrictManager districtManager;
	private final MasterAdapter adapter;

	public SiteManager(Site site, DistrictManager districtManager, ToastUtils toastUtils) {
		super(toastUtils);
		this.site = site;
		this.districtManager = districtManager;
		this.adapter = new MasterAdapter(
				"Site",
				site::goToSite,
				site::siteMenu,
				site::siteScreenName,
				name -> site.isSitePresent("Title", name),
				site::clickAddSite,
				site::addSiteModel,
				site::siteTitle,
				site::addSiteButtonDisable,
				site::isSubmitEnabled,
				site::inputSiteTitle,
				site::clearSiteTitle,
				site::getSiteTitleValue,
				site::inputSiteDescription,
				site::selectDistrict,
				site::createSite,
				site::cancelAddSite,
				site::searchSite,
				p -> site.editSite(p.currentName, p.updatedName, p.updatedDescription),
				site::deactivateSite,
				site::activateSite,
				(name, reason) -> {
					site.deleteSite(name, reason);
					return true;
				},
				site::waitForSiteToDisappear,
				site::dismissAnyOpenModal);
	}

	public void verifyMenu(SoftAssert softAssert) {
		verifyMenu(adapter, "Site", softAssert);
	}

	public void verifyNavigation(SoftAssert softAssert) {
		verifyNavigation(adapter, "Site", softAssert);
	}

	public void verifyAddPopup(String clusterName, String districtName, String circleName, String nationalName,
			SoftAssert softAssert) {
		ensureDistrict(districtName, clusterName, circleName, nationalName);
		site.goToSite();
		site.clickAddSite();
		softAssert.assertEquals(site.addSiteModel(), "Add Site", "Add Site modal mismatch");
		softAssert.assertTrue(site.siteTitle(), "Site title field should be enabled");
		softAssert.assertTrue(site.addSiteButtonDisable(), "Create Site button must be disabled initially");
		if (clusterName != null && !clusterName.isBlank()) {
			site.selectCluster(clusterName);
		}
		if (districtName != null && !districtName.isBlank()) {
			site.selectDistrict(districtName);
		}
		site.inputSiteTitle("Test Site Popup");
		site.inputSiteDescription("Popup check");
		softAssert.assertTrue(site.isSubmitEnabled(), "Create Site button must be enabled with valid inputs");
		site.cancelAddSite();
	}

	public void create(String siteName, String description, String clusterName, String districtName, String circleName,
			String nationalName, SoftAssert softAssert) {
		ensureDistrict(districtName, clusterName, circleName, nationalName);
		site.goToSite();
		if (site.isSitePresent("Title", siteName)) {
			return;
		}
		site.clickAddSite();
		if (clusterName != null && !clusterName.isBlank()) {
			site.selectCluster(clusterName);
		}
		site.selectDistrict(districtName);
		site.inputSiteTitle(siteName);
		site.inputSiteDescription(description != null ? description : siteName + " description");
		site.createSite();
		ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Site create");
	}

	public void verifyAppearsInTable(String query, SoftAssert softAssert) {
		verifyAppearsInTable(adapter, query, softAssert);
	}

	public void editAndDeleteLifecycle(String currentName, String updatedName, String updatedDesc, String deleteReason,
			String clusterName, String districtName, String circleName, String nationalName, SoftAssert softAssert) {
		ensureDistrict(districtName, clusterName, circleName, nationalName);
		boolean deleted = false;

		try {
			create(currentName, updatedDesc, clusterName, districtName, circleName, nationalName, softAssert);

			site.goToSite();
			Assert.assertTrue(site.isSitePresent("Title", currentName),
					"Site must exist before edit: " + currentName);

			site.editSite(currentName, updatedName, updatedDesc);
			ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Site edit");
			Assert.assertTrue(site.isSitePresent("Title", updatedName),
					"Edited Site must appear: " + updatedName);

			site.deactivateSite(updatedName);
			ToastAssertions.dismissQuietly(toastUtils);

			site.activateSite(updatedName);
			ToastAssertions.dismissQuietly(toastUtils);

			site.deleteSite(updatedName, deleteReason != null ? deleteReason : "Automated cleanup for Site");
			ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Site delete");
			Assert.assertTrue(site.waitForSiteToDisappear(updatedName),
					"Site must disappear after delete: " + updatedName);
			deleted = true;
		} finally {
			if (!deleted) {
				deleteIfPresent(updatedName, "Automated finally cleanup for Site");
				deleteIfPresent(currentName, "Automated finally cleanup for Site");
			}
		}
	}

	public void createRecord(String title, String description, String clusterName, String districtName) {
		site.goToSite();
		site.clickAddSite();
		if (clusterName != null && !clusterName.isBlank()) {
			site.selectCluster(clusterName);
		}
		site.selectDistrict(districtName);
		site.inputSiteTitle(title);
		site.inputSiteDescription(description);
		site.createSite();
		ToastAssertions.dismissQuietly(toastUtils);
	}

	public boolean deleteIfPresent(String title, String reason) {
		try {
			site.dismissAnyOpenModal();
			site.goToSite();
			if (site.isSitePresent("Title", title)) {
				site.deleteSite(title, reason);
				ToastAssertions.dismissQuietly(toastUtils);
				return site.waitForSiteToDisappear(title);
			}
		} catch (Exception ignored) {
		}
		return false;
	}

	private void ensureDistrict(String districtName, String clusterName, String circleName, String nationalName) {
		if (districtManager != null && districtName != null && !districtName.isBlank()) {
			districtManager.ensureExists(districtName, "Parent District entity", clusterName, circleName, nationalName);
		}
	}
}
