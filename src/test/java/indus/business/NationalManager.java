package indus.business;

import org.testng.asserts.SoftAssert;

import indus.assertions.ToastAssertions;
import indus.pageobjects.admin.National;
import indus.pojo.NationalData;
import indus.utils.ToastUtils;

/** Business workflows for National Master CRUD and validations. */
public class NationalManager extends BaseMasterManager {

	private final National national;
	private final MasterAdapter adapter;

	public NationalManager(National national, ToastUtils toastUtils) {
		super(toastUtils);
		this.national = national;
		this.adapter = new MasterAdapter(
				"National",
				national::goToNational,
				national::nationalMenu,
				national::nationalScreenName,
				name -> national.isNationalPresent("Title", name),
				national::clickAddNational,
				national::addNationalModel,
				national::nationalTitle,
				national::addNationalButtonDisable,
				national::isSubmitEnabled,
				national::inputNationalTitle,
				national::clearNationalTitle,
				national::getNationalTitleValue,
				national::inputNationalDescription,
				null,
				national::createNational,
				national::cancelAddNational,
				national::searchNational,
				p -> national.editNational(p.currentName, p.updatedName, p.updatedDescription),
				national::deactivateNational,
				national::activateNational,
				(name, reason) -> {
					national.deleteNational(name, reason);
					return true;
				},
				national::waitForNationalToDisappear,
				national::dismissAnyOpenModal);
	}

	public void verifyMenu(SoftAssert softAssert) {
		verifyMenu(adapter, "National", softAssert);
	}

	public void verifyNavigation(SoftAssert softAssert) {
		verifyNavigation(adapter, "National", softAssert);
	}

	public void verifyAddPopup(SoftAssert softAssert) {
		verifyAddModalAndFields(adapter, "Add National", "Test National Popup", "Popup check", null, null, softAssert);
	}

	public void create(NationalData data, SoftAssert softAssert) {
		createRecordAndVerify(adapter, data.getNationalName(), data.getDescription(), null, null, softAssert);
	}

	public void create(String title, String description, SoftAssert softAssert) {
		createRecordAndVerify(adapter, title, description, null, null, softAssert);
	}

	public void verifyAppearsInTable(String query, SoftAssert softAssert) {
		verifyAppearsInTable(adapter, query, softAssert);
	}

	public void editAndDeleteLifecycle(NationalData data, SoftAssert softAssert) {
		executeEditDeactivateActivateDelete(adapter, data.getNationalName(), data.getUpdatedNationalName(),
				data.getUpdatedDescription(), data.getDeleteReason(), null, null, softAssert);
	}

	public void editAndDeleteLifecycle(String currentName, String updatedName, String updatedDesc, String deleteReason,
			SoftAssert softAssert) {
		executeEditDeactivateActivateDelete(adapter, currentName, updatedName, updatedDesc, deleteReason, null, null,
				softAssert);
	}

	public void ensureExists(String title, String description) {
		ensureExists(adapter, title, description, null, null);
	}

	public void createRecord(String title, String description) {
		national.goToNational();
		national.clickAddNational();
		national.inputNationalTitle(title);
		national.inputNationalDescription(description);
		national.createNational();
		ToastAssertions.dismissQuietly(toastUtils);
	}

	public boolean deleteIfPresent(String title, String reason) {
		try {
			national.dismissAnyOpenModal();
			national.goToNational();
			if (national.isNationalPresent("Title", title)) {
				national.deleteNational(title, reason);
				ToastAssertions.dismissQuietly(toastUtils);
				return national.waitForNationalToDisappear(title);
			}
		} catch (Exception ignored) {
		}
		return false;
	}
}
