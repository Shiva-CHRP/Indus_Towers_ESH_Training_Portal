package indus.business;

import org.testng.asserts.SoftAssert;

import indus.pageobjects.admin.TowerTypes;
import indus.pojo.TowerTypeData;
import indus.utils.ToastUtils;

/** Business workflows for Tower Types Master CRUD and validations. */
public class TowerTypeManager extends BaseMasterManager {

	private final MasterAdapter adapter;

	public TowerTypeManager(TowerTypes towerTypes, ToastUtils toastUtils) {
		super(toastUtils);
		this.adapter = new MasterAdapter(
				"Tower Type",
				towerTypes::goToTowerType,
				towerTypes::towerTypeMenu,
				towerTypes::towerTypeScreenName,
				name -> towerTypes.isTowerTypePresent("Title", name),
				towerTypes::clickAddTowerType,
				towerTypes::addTowerTypeModel,
				towerTypes::towerTypeTitle,
				towerTypes::addTowerTypeButtonDisable,
				towerTypes::isSubmitEnabled,
				towerTypes::inputTowerTypeTitle,
				towerTypes::clearTowerTypeTitle,
				towerTypes::getTowerTypeTitleValue,
				towerTypes::inputTowerTypeDescription,
				null,
				towerTypes::createTowerType,
				towerTypes::cancelAddTowerType,
				towerTypes::searchTowerType,
				p -> towerTypes.editTowerType(p.currentName, p.updatedName, p.updatedDescription),
				towerTypes::deactivateTowerType,
				towerTypes::activateTowerType,
				(name, reason) -> {
					towerTypes.deleteTowerType(name, reason);
					return true;
				},
				towerTypes::waitForTowerTypeToDisappear,
				towerTypes::dismissAnyOpenModal);
	}

	public void verifyMenu(SoftAssert softAssert) {
		verifyMenu(adapter, "Tower Type", softAssert);
	}

	public void verifyNavigation(SoftAssert softAssert) {
		verifyNavigation(adapter, "Tower Type", softAssert);
	}

	public void verifyAddPopup(SoftAssert softAssert) {
		verifyAddModalAndFields(adapter, "Add Tower Type", "Test Tower Popup", "Popup check", null, null, softAssert);
	}

	public void create(TowerTypeData data, SoftAssert softAssert) {
		createRecordAndVerify(adapter, data.getTowerTypeName(), data.getDescription(), null, null, softAssert);
	}

	public void create(String title, String description, SoftAssert softAssert) {
		createRecordAndVerify(adapter, title, description, null, null, softAssert);
	}

	public void verifyAppearsInTable(String query, SoftAssert softAssert) {
		verifyAppearsInTable(adapter, query, softAssert);
	}

	public void editAndDeleteLifecycle(TowerTypeData data, SoftAssert softAssert) {
		executeEditDeactivateActivateDelete(adapter, data.getTowerTypeName(), data.getUpdatedTowerTypeName(),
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
