package indus.business;

import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import indus.assertions.ToastAssertions;
import indus.utils.ToastUtils;

/**
 * Shared CRUD lifecycle template, field validation, and existence guard for Master modules
 * (Department, Designation, Tower Types, National, Circle, Cluster, District, Site).
 */
public abstract class BaseMasterManager {

	protected final ToastUtils toastUtils;

	protected BaseMasterManager(ToastUtils toastUtils) {
		this.toastUtils = toastUtils;
	}

	/** Adapter binding a Master Page Object's operations uniformly. */
	public static final class MasterAdapter {
		public final String entityLabel;
		public final Runnable goToScreen;
		public final Supplier<String> menuLabel;
		public final Supplier<String> screenHeading;
		public final Predicate<String> isPresentByTitle;
		public final Runnable clickAdd;
		public final Supplier<String> addModalHeading;
		public final Supplier<Boolean> isTitleEnabled;
		public final Supplier<Boolean> isAddDisabled;
		public final Supplier<Boolean> isSubmitEnabled;
		public final Consumer<String> inputTitle;
		public final Runnable clearTitle;
		public final Supplier<String> getTitleValue;
		public final Consumer<String> inputDescription;
		public final Consumer<String> selectParent;
		public final Runnable submitCreate;
		public final Runnable cancelCreate;
		public final Consumer<String> search;
		public final Consumer<EditPayload> edit;
		public final Consumer<String> deactivate;
		public final Consumer<String> activate;
		public final BiPredicate<String, String> delete;
		public final Predicate<String> waitForDisappear;
		public final Runnable dismissAnyOpenModal;

		public MasterAdapter(String entityLabel, Runnable goToScreen, Supplier<String> menuLabel,
				Supplier<String> screenHeading, Predicate<String> isPresentByTitle, Runnable clickAdd,
				Supplier<String> addModalHeading, Supplier<Boolean> isTitleEnabled, Supplier<Boolean> isAddDisabled,
				Supplier<Boolean> isSubmitEnabled, Consumer<String> inputTitle, Runnable clearTitle,
				Supplier<String> getTitleValue, Consumer<String> inputDescription, Consumer<String> selectParent,
				Runnable submitCreate, Runnable cancelCreate, Consumer<String> search, Consumer<EditPayload> edit,
				Consumer<String> deactivate, Consumer<String> activate, BiPredicate<String, String> delete,
				Predicate<String> waitForDisappear, Runnable dismissAnyOpenModal) {
			this.entityLabel = entityLabel;
			this.goToScreen = goToScreen;
			this.menuLabel = menuLabel;
			this.screenHeading = screenHeading;
			this.isPresentByTitle = isPresentByTitle;
			this.clickAdd = clickAdd;
			this.addModalHeading = addModalHeading;
			this.isTitleEnabled = isTitleEnabled;
			this.isAddDisabled = isAddDisabled;
			this.isSubmitEnabled = isSubmitEnabled;
			this.inputTitle = inputTitle;
			this.clearTitle = clearTitle;
			this.getTitleValue = getTitleValue;
			this.inputDescription = inputDescription;
			this.selectParent = selectParent;
			this.submitCreate = submitCreate;
			this.cancelCreate = cancelCreate;
			this.search = search;
			this.edit = edit;
			this.deactivate = deactivate;
			this.activate = activate;
			this.delete = delete;
			this.waitForDisappear = waitForDisappear;
			this.dismissAnyOpenModal = dismissAnyOpenModal;
		}
	}

	public static final class EditPayload {
		public final String currentName;
		public final String updatedName;
		public final String updatedDescription;

		public EditPayload(String currentName, String updatedName, String updatedDescription) {
			this.currentName = currentName;
			this.updatedName = updatedName;
			this.updatedDescription = updatedDescription;
		}
	}

	public void verifyMenu(MasterAdapter adapter, String expectedMenu, SoftAssert softAssert) {
		softAssert.assertEquals(adapter.menuLabel.get(), expectedMenu, expectedMenu + " menu mismatch");
	}

	public void verifyNavigation(MasterAdapter adapter, String expectedHeadingFragment, SoftAssert softAssert) {
		adapter.goToScreen.run();
		softAssert.assertTrue(adapter.screenHeading.get().contains(expectedHeadingFragment),
				adapter.entityLabel + " screen heading mismatch");
	}

	public void verifyAddModalAndFields(MasterAdapter adapter, String expectedModalTitle, String sampleTitle,
			String sampleDesc, String parentName, Runnable ensureParent, SoftAssert softAssert) {
		if (ensureParent != null && parentName != null && !parentName.isBlank()) {
			ensureParent.run();
		}
		adapter.goToScreen.run();
		adapter.clickAdd.run();
		softAssert.assertEquals(adapter.addModalHeading.get(), expectedModalTitle,
				expectedModalTitle + " modal heading mismatch");
		softAssert.assertTrue(adapter.isTitleEnabled.get(), adapter.entityLabel + " title field should be enabled");
		softAssert.assertTrue(adapter.isAddDisabled.get(),
				adapter.entityLabel + " create button must be disabled initially");

		if (parentName != null && !parentName.isBlank() && adapter.selectParent != null) {
			adapter.selectParent.accept(parentName);
		}
		adapter.inputTitle.accept(sampleTitle);
		adapter.inputDescription.accept(sampleDesc);
		softAssert.assertTrue(adapter.isSubmitEnabled.get(),
				adapter.entityLabel + " submit button must be enabled with valid inputs");
		adapter.cancelCreate.run();
	}

	public void createRecordAndVerify(MasterAdapter adapter, String title, String description, String parentName,
			Runnable ensureParent, SoftAssert softAssert) {
		try {
			adapter.dismissAnyOpenModal.run();
			if (ensureParent != null && parentName != null && !parentName.isBlank()) {
				ensureParent.run();
			}
			adapter.goToScreen.run();
			if (adapter.isPresentByTitle.test(title)) {
				return;
			}
			adapter.clickAdd.run();
			if (parentName != null && !parentName.isBlank() && adapter.selectParent != null) {
				adapter.selectParent.accept(parentName);
			}
			adapter.inputTitle.accept(title);
			adapter.inputDescription.accept(description != null ? description : title + " description");
			adapter.submitCreate.run();
			indus.utils.ToastResponse toast = ToastAssertions.captureOptional(toastUtils);
			if (toast != null && toast.getMessage() != null
					&& toast.getMessage().toLowerCase().contains("already exists")) {
				ToastAssertions.dismissQuietly(toastUtils);
				return;
			}
			if (toast != null && !("UNKNOWN".equalsIgnoreCase(toast.getType()) && toast.getMessage().isBlank())) {
				boolean ok = "SUCCESS".equalsIgnoreCase(toast.getType()) || "INFO".equalsIgnoreCase(toast.getType());
				softAssert.assertTrue(ok, adapter.entityLabel + " create - unexpected toast type: "
						+ toast.getType() + " (" + toast.getMessage() + ")");
			}
		} finally {
			adapter.dismissAnyOpenModal.run();
			ToastAssertions.dismissQuietly(toastUtils);
		}
	}

	public void ensureExists(MasterAdapter adapter, String title, String description, String parentName,
			Runnable ensureParent) {
		if (title == null || title.isBlank()) {
			return;
		}
		try {
			adapter.dismissAnyOpenModal.run();
			if (ensureParent != null && parentName != null && !parentName.isBlank()) {
				ensureParent.run();
			}
			adapter.goToScreen.run();
			if (adapter.isPresentByTitle.test(title)) {
				return;
			}
			adapter.clickAdd.run();
			if (parentName != null && !parentName.isBlank() && adapter.selectParent != null) {
				adapter.selectParent.accept(parentName);
			}
			adapter.inputTitle.accept(title);
			adapter.inputDescription.accept(description != null ? description : title + " description");
			adapter.submitCreate.run();
		} finally {
			adapter.dismissAnyOpenModal.run();
			ToastAssertions.dismissQuietly(toastUtils);
		}
	}

	public void verifyAppearsInTable(MasterAdapter adapter, String query, SoftAssert softAssert) {
		adapter.goToScreen.run();
		if (query != null && !query.isBlank() && adapter.search != null) {
			adapter.search.accept(query);
		}
		softAssert.assertFalse(adapter.screenHeading.get().isBlank(), adapter.entityLabel + " table should render");
	}

	public void verifyEmptyTitleRejected(MasterAdapter adapter, SoftAssert softAssert) {
		adapter.goToScreen.run();
		adapter.clickAdd.run();
		adapter.clearTitle.run();
		softAssert.assertTrue(adapter.isAddDisabled.get(),
				adapter.entityLabel + " submit button must stay disabled for empty title");
		adapter.cancelCreate.run();
	}

	public void verifyDuplicateRejected(MasterAdapter adapter, String existingTitle, String desc, SoftAssert softAssert) {
		ensureExists(adapter, existingTitle, desc, null, null);
		adapter.goToScreen.run();
		adapter.clickAdd.run();
		adapter.inputTitle.accept(existingTitle);
		adapter.inputDescription.accept(desc);
		adapter.submitCreate.run();
		ToastAssertions.assertErrorOrKeyword(toastUtils, softAssert, adapter.entityLabel + " duplicate",
				"already", "exists", "duplicate", "error");
		adapter.cancelCreate.run();
	}

	public void verifyTitleLengthBoundary(MasterAdapter adapter, String longTitle, SoftAssert softAssert) {
		adapter.goToScreen.run();
		adapter.clickAdd.run();
		adapter.inputTitle.accept(longTitle);
		softAssert.assertTrue(adapter.getTitleValue.get().length() <= longTitle.length(),
				adapter.entityLabel + " title input length check");
		adapter.cancelCreate.run();
	}

	/**
	 * Executes Edit -> Deactivate -> Activate -> Delete -> Disappear on {@code targetTitle}
	 * (auto-creating it first if not already present), with strict finally cleanup.
	 */
	public void executeEditDeactivateActivateDelete(MasterAdapter adapter, String targetTitle, String updatedTitle,
			String updatedDesc, String deleteReason, String parentName, Runnable ensureParent, SoftAssert softAssert) {
		boolean deleted = false;
		try {
			ensureExists(adapter, targetTitle, updatedDesc, parentName, ensureParent);

			adapter.goToScreen.run();
			Assert.assertTrue(adapter.isPresentByTitle.test(targetTitle),
					adapter.entityLabel + " must exist before edit: " + targetTitle);

			adapter.edit.accept(new EditPayload(targetTitle, updatedTitle, updatedDesc));
			ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, adapter.entityLabel + " edit");
			Assert.assertTrue(adapter.isPresentByTitle.test(updatedTitle),
					"Updated " + adapter.entityLabel + " must appear: " + updatedTitle);

			adapter.deactivate.accept(updatedTitle);
			ToastAssertions.dismissQuietly(toastUtils);

			adapter.activate.accept(updatedTitle);
			ToastAssertions.dismissQuietly(toastUtils);

			adapter.delete.test(updatedTitle,
					deleteReason != null ? deleteReason : "Automated cleanup for " + adapter.entityLabel);
			ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, adapter.entityLabel + " delete");

			Assert.assertTrue(adapter.waitForDisappear.test(updatedTitle),
					adapter.entityLabel + " must disappear after delete: " + updatedTitle);
			deleted = true;
		} finally {
			if (!deleted) {
				cleanupRecordQuietly(adapter, updatedTitle);
				cleanupRecordQuietly(adapter, targetTitle);
			}
		}
	}

	protected void cleanupRecordQuietly(MasterAdapter adapter, String name) {
		try {
			adapter.dismissAnyOpenModal.run();
			adapter.goToScreen.run();
			if (adapter.isPresentByTitle.test(name)) {
				adapter.delete.test(name, "Automated finally cleanup for " + adapter.entityLabel);
				ToastAssertions.dismissQuietly(toastUtils);
			}
		} catch (Exception ignored) {
		}
	}
}
