package indus.business;

import org.testng.asserts.SoftAssert;

import indus.pageobjects.admin.Designation;
import indus.pojo.DesignationData;
import indus.utils.ToastUtils;

/** Business workflows for Designation Master CRUD and validations. */
public class DesignationManager extends BaseMasterManager {

	private final MasterAdapter adapter;

	public DesignationManager(Designation designation, ToastUtils toastUtils) {
		super(toastUtils);
		this.adapter = new MasterAdapter(
				"Designation",
				designation::goToDesignation,
				designation::designationMenu,
				designation::designationScreenName,
				name -> designation.isDesignationPresent("Title", name),
				designation::clickAddDesignation,
				designation::addDesignationModel,
				designation::designationTitle,
				designation::addDesignationButtonDisable,
				designation::isSubmitEnabled,
				designation::inputDesignationTitle,
				designation::clearDesignationTitle,
				designation::getDesignationTitleValue,
				designation::inputDesignationDescription,
				null,
				designation::createDesignation,
				designation::cancelAddDesignation,
				designation::searchDesignation,
				p -> designation.editDesignation(p.currentName, p.updatedName, p.updatedDescription),
				designation::deactivateDesignation,
				designation::activateDesignation,
				(name, reason) -> {
					designation.deleteDesignation(name, reason);
					return true;
				},
				designation::waitForDesignationToDisappear,
				designation::dismissAnyOpenModal);
	}

	public void verifyMenu(SoftAssert softAssert) {
		verifyMenu(adapter, "Designation", softAssert);
	}

	public void verifyNavigation(SoftAssert softAssert) {
		verifyNavigation(adapter, "Designation", softAssert);
	}

	public void verifyAddPopup(SoftAssert softAssert) {
		verifyAddModalAndFields(adapter, "Add Designation", "Test Desig Popup", "Popup check", null, null, softAssert);
	}

	public void create(DesignationData data, SoftAssert softAssert) {
		createRecordAndVerify(adapter, data.getDesignationName(), data.getDescription(), null, null, softAssert);
	}

	public void create(String title, String description, SoftAssert softAssert) {
		createRecordAndVerify(adapter, title, description, null, null, softAssert);
	}

	public void verifyAppearsInTable(String query, SoftAssert softAssert) {
		verifyAppearsInTable(adapter, query, softAssert);
	}

	public void editAndDeleteLifecycle(DesignationData data, SoftAssert softAssert) {
		executeEditDeactivateActivateDelete(adapter, data.getDesignationName(), data.getUpdatedDesignationName(),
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
}
