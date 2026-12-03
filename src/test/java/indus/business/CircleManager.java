package indus.business;

import org.testng.asserts.SoftAssert;

import indus.assertions.ToastAssertions;
import indus.pageobjects.admin.Circle;
import indus.pojo.CircleData;
import indus.utils.ToastUtils;

/** Business workflows for Circle Master CRUD and validations. */
public class CircleManager extends BaseMasterManager {

	private final Circle circle;
	private final NationalManager nationalManager;
	private final MasterAdapter adapter;

	public CircleManager(Circle circle, NationalManager nationalManager, ToastUtils toastUtils) {
		super(toastUtils);
		this.circle = circle;
		this.nationalManager = nationalManager;
		this.adapter = new MasterAdapter(
				"Circle",
				circle::goToCircle,
				circle::circleMenu,
				circle::circleScreenName,
				name -> circle.isCirclePresent("Title", name),
				circle::clickAddCircle,
				circle::addCircleModel,
				circle::circleTitle,
				circle::addCircleButtonDisable,
				circle::isSubmitEnabled,
				circle::inputCircleTitle,
				circle::clearCircleTitle,
				circle::getCircleTitleValue,
				circle::inputCircleDescription,
				circle::selectNational,
				circle::createCircle,
				circle::cancelAddCircle,
				circle::searchCircle,
				p -> circle.editCircle(p.currentName, p.updatedName, p.updatedDescription),
				circle::deactivateCircle,
				circle::activateCircle,
				(name, reason) -> {
					circle.deleteCircle(name, reason);
					return true;
				},
				circle::waitForCircleToDisappear,
				circle::dismissAnyOpenModal);
	}

	public void verifyMenu(SoftAssert softAssert) {
		verifyMenu(adapter, "Circle", softAssert);
	}

	public void verifyNavigation(SoftAssert softAssert) {
		verifyNavigation(adapter, "Circle", softAssert);
	}

	public void verifyAddPopup(String nationalName, SoftAssert softAssert) {
		verifyAddModalAndFields(adapter, "Add Circle", "Test Circle Popup", "Popup check", nationalName,
				() -> ensureNational(nationalName), softAssert);
	}

	public void create(CircleData data, String nationalName, SoftAssert softAssert) {
		createRecordAndVerify(adapter, data.getCircleName(), data.getDescription(), nationalName,
				() -> ensureNational(nationalName), softAssert);
	}

	public void create(String circleName, String description, String nationalName, SoftAssert softAssert) {
		createRecordAndVerify(adapter, circleName, description, nationalName,
				() -> ensureNational(nationalName), softAssert);
	}

	public void verifyAppearsInTable(String query, SoftAssert softAssert) {
		verifyAppearsInTable(adapter, query, softAssert);
	}

	public void editAndDeleteLifecycle(CircleData data, String nationalName, SoftAssert softAssert) {
		executeEditDeactivateActivateDelete(adapter, data.getCircleName(), data.getUpdatedCircleName(),
				data.getUpdatedDescription(), data.getDeleteReason(), nationalName,
				() -> ensureNational(nationalName), softAssert);
	}

	public void editAndDeleteLifecycle(String currentName, String updatedName, String updatedDesc, String deleteReason,
			String nationalName, SoftAssert softAssert) {
		executeEditDeactivateActivateDelete(adapter, currentName, updatedName, updatedDesc, deleteReason, nationalName,
				() -> ensureNational(nationalName), softAssert);
	}

	public void ensureExists(String title, String description, String nationalName) {
		ensureExists(adapter, title, description, nationalName, () -> ensureNational(nationalName));
	}

	public void createRecord(String title, String description, String nationalName) {
		circle.goToCircle();
		circle.clickAddCircle();
		circle.selectNational(nationalName);
		circle.inputCircleTitle(title);
		circle.inputCircleDescription(description);
		circle.createCircle();
		ToastAssertions.dismissQuietly(toastUtils);
	}

	public boolean deleteIfPresent(String title, String reason) {
		try {
			circle.dismissAnyOpenModal();
			circle.goToCircle();
			if (circle.isCirclePresent("Title", title)) {
				circle.deleteCircle(title, reason);
				ToastAssertions.dismissQuietly(toastUtils);
				return circle.waitForCircleToDisappear(title);
			}
		} catch (Exception ignored) {
		}
		return false;
	}

	private void ensureNational(String nationalName) {
		if (nationalManager != null && nationalName != null && !nationalName.isBlank()) {
			nationalManager.ensureExists(nationalName, "Parent National entity");
		}
	}
}
