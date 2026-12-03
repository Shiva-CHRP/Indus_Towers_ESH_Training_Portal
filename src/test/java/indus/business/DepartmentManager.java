package indus.business;

import org.testng.asserts.SoftAssert;

import indus.pageobjects.admin.Department;
import indus.pojo.DepartmentData;
import indus.utils.ToastUtils;

/** Business workflows for Department Master CRUD and validations. */
public class DepartmentManager extends BaseMasterManager {

	private final MasterAdapter adapter;

	public DepartmentManager(Department department, ToastUtils toastUtils) {
		super(toastUtils);
		this.adapter = new MasterAdapter(
				"Department",
				department::goToDepartment,
				department::departmentMenu,
				department::departmentScreenName,
				name -> department.isDepartmentPresent("Title", name),
				department::clickAddDepartment,
				department::addDepartmentModel,
				department::departmentTitle,
				department::addDepartmentButtonDisable,
				department::isSubmitEnabled,
				department::inputDepartmentTitle,
				department::clearDepartmentTitle,
				department::getDepartmentTitleValue,
				department::inputDepartmentDescription,
				null,
				department::createDeaprtment,
				department::cancelAddDepartment,
				department::searchDepartment,
				p -> department.editDepartment(p.currentName, p.updatedName, p.updatedDescription),
				department::deactivateDepartment,
				department::activateDepartment,
				(name, reason) -> {
					department.deleteDepartment(name, reason);
					return true;
				},
				department::waitForDepartmentToDisappear,
				department::dismissAnyOpenModal);
	}

	public void verifyMenu(SoftAssert softAssert) {
		verifyMenu(adapter, "Department", softAssert);
	}

	public void verifyNavigation(SoftAssert softAssert) {
		verifyNavigation(adapter, "Department", softAssert);
	}

	public void verifyAddPopup(SoftAssert softAssert) {
		verifyAddModalAndFields(adapter, "Add Department", "Test Dept Popup", "Popup check", null, null, softAssert);
	}

	public void create(DepartmentData data, SoftAssert softAssert) {
		createRecordAndVerify(adapter, data.getDepartmentName(), data.getDescription(), null, null, softAssert);
	}

	public void create(String title, String description, SoftAssert softAssert) {
		createRecordAndVerify(adapter, title, description, null, null, softAssert);
	}

	public void verifyAppearsInTable(String query, SoftAssert softAssert) {
		verifyAppearsInTable(adapter, query, softAssert);
	}

	public void verifyEmptyTitleNegative(SoftAssert softAssert) {
		verifyEmptyTitleRejected(adapter, softAssert);
	}

	public void verifyDuplicateNegative(String existingTitle, SoftAssert softAssert) {
		verifyDuplicateRejected(adapter, existingTitle, "Duplicate validation check", softAssert);
	}

	public void verifyLengthBoundary(SoftAssert softAssert) {
		verifyTitleLengthBoundary(adapter, "D".repeat(120), softAssert);
	}

	public void editAndDeleteLifecycle(DepartmentData data, SoftAssert softAssert) {
		executeEditDeactivateActivateDelete(adapter, data.getDepartmentName(), data.getUpdatedDepartmentName(),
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
