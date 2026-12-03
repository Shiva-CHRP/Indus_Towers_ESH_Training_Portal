package indus.business;

import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import indus.assertions.ToastAssertions;
import indus.pageobjects.admin.Courses;
import indus.pageobjects.admin.RecoveryCenter;
import indus.pojo.CourseData;
import indus.utils.ToastResponse;
import indus.utils.ToastUtils;

/**
 * Business workflows for Course Catalog CRUD, Archive/Unarchive, Content Manager uploads,
 * boundary checks, and Recovery Center soft-delete/restore round-trip.
 */
public class CourseManagement {

	private final Courses courses;
	private final RecoveryCenter recoveryCenter;
	private final ToastUtils toastUtils;

	public CourseManagement(Courses courses, RecoveryCenter recoveryCenter, ToastUtils toastUtils) {
		this.courses = courses;
		this.recoveryCenter = recoveryCenter;
		this.toastUtils = toastUtils;
	}

	public void createCourseAndVerify(String title, String code, String description, SoftAssert softAssert) {
		courses.goToCourses();
		softAssert.assertTrue(courses.courseCatalogScreenName().contains("Course"),
				"Course Catalog heading mismatch");
		courses.clickOnAddCourse();
		softAssert.assertTrue(courses.addCourseModel().contains("Add Course"), "Add Course modal must open");
		courses.fillCourseForm(title, code, description);
		courses.submitCourse();
		ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Course creation");
		courses.goToCourses();
		Assert.assertTrue(courses.isCoursePresent(title), "Created course must appear: " + title);
	}

	public void editCourseAndVerify(String currentTitle, String updatedTitle, String updatedLanguage,
			String updatedDesc, SoftAssert softAssert) {
		courses.goToCourses();
		courses.editCourseDetails(currentTitle, updatedTitle, updatedLanguage, updatedDesc);
		ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Course edit");
		Assert.assertTrue(courses.isCoursePresent(updatedTitle), "Edited course must appear: " + updatedTitle);
	}

	public void archiveAndUnarchiveCourse(String courseTitle) {
		courses.goToCourses();
		courses.archiveCourse(courseTitle);
		ToastAssertions.dismissQuietly(toastUtils);
		courses.selectArchivedTab();
		Assert.assertTrue(courses.isCoursePresent(courseTitle), "Archived course must appear under Archived tab");
		courses.unarchiveCourse(courseTitle);
		ToastAssertions.dismissQuietly(toastUtils);
		courses.selectAllTab();
	}

	public void verifyContentManagerNavigation(SoftAssert softAssert) {
		courses.goToCourses();
		courses.clickOnManageContent();
		softAssert.assertTrue(courses.courseContentName().contains("Course Content"),
				"Course Content manager screen must open");
		courses.clickOnBackToCourses();
	}

	public void deleteCourseAndVerify(String courseTitle, String reason, SoftAssert softAssert) {
		courses.dismissAnyOpenModal();
		courses.goToCourses();
		courses.selectAllTab();
		if (courses.isCoursePresent(courseTitle)) {
			courses.deleteCourse(courseTitle, reason);
			ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Course delete");
			Assert.assertTrue(courses.waitForCourseToDisappear(courseTitle),
					"Deleted course must disappear from catalog: " + courseTitle);
		}
	}

	/** Full Course lifecycle: Create -> Edit -> Archive -> Unarchive -> Delete + finally cleanup. */
	public void runCourseCrudLifecycle(CourseData data, String uniqueSuffix, SoftAssert softAssert) {
		String createdTitle = data.getCourseTitle() + " " + uniqueSuffix;
		String code = data.getCourseCode() + "-" + uniqueSuffix;
		String updatedTitle = createdTitle + " Edited";
		String updatedDesc = data.getDescription() + " - Updated by Automation";
		boolean deleted = false;

		try {
			createCourseAndVerify(createdTitle, code, data.getDescription(), softAssert);
			editCourseAndVerify(createdTitle, updatedTitle, "Hindi", updatedDesc, softAssert);
			archiveAndUnarchiveCourse(updatedTitle);
			deleteCourseAndVerify(updatedTitle, "Automated Course CRUD lifecycle cleanup", softAssert);
			deleted = true;
		} finally {
			if (!deleted) {
				cleanupCourseQuietly(updatedTitle);
				cleanupCourseQuietly(createdTitle);
			}
		}
	}

	public void verifyScormAssetUpload(String scormZipPath, SoftAssert softAssert) {
		courses.goToCourses();
		courses.clickOnManageContent();
		softAssert.assertTrue(courses.courseContentName().contains("Course Content"),
				"Course Content manager screen must open");
		courses.clickOnAddContent();
		courses.uploadPackageFile(scormZipPath);
		courses.cancelAddContent();
		courses.clickOnBackToCourses();
	}

	public void verifyDisallowedScriptRejected(String scriptPath, SoftAssert softAssert) {
		courses.goToCourses();
		courses.clickOnManageContent();
		courses.clickOnAddContent();
		courses.uploadPackageFile(scriptPath);

		ToastResponse alertToast = ToastAssertions.captureOptional(toastUtils);
		if (alertToast != null) {
			String msg = alertToast.getMessage() == null ? "" : alertToast.getMessage();
			softAssert.assertTrue(msg.contains(".sh") || msg.contains("accepted") || msg.contains("SCORM"),
					"Alert toast should explain disallowed format: " + msg);
			ToastAssertions.dismissQuietly(toastUtils);
		} else {
			Assert.assertTrue(courses.uploadAllButtonDisable(),
					"Upload button must remain disabled when disallowed script file format is selected");
		}
		courses.cancelAddContent();
		courses.clickOnBackToCourses();
	}

	public void verifyTitleBoundaryCharacters(SoftAssert softAssert, int... lengths) {
		courses.goToCourses();
		courses.clickOnAddCourse();
		Assert.assertTrue(courses.addCourseModel().contains("Add Course"), "Add Course modal must open");
		for (int len : lengths) {
			courses.fillCourseForm("A".repeat(len), "BND-" + len, "Boundary testing " + len + " characters");
		}
		courses.cancelCreateCourse();
	}

	/** Complete Recovery Center round-trip: Create -> Soft-Delete -> Recovery Restore -> Verify -> Delete. */
	public void runSoftDeleteAndRecoveryRestoreLifecycle(String courseTitle, String courseCode,
			SoftAssert softAssert) {
		boolean cleanedUp = false;
		try {
			courses.goToCourses();
			courses.clickOnAddCourse();
			courses.fillCourseForm(courseTitle, courseCode,
					"Synthetic course for recovery center restoration verification");
			courses.submitCourse();
			ToastAssertions.dismissQuietly(toastUtils);
			Assert.assertTrue(courses.isCoursePresent(courseTitle), "Newly created course must appear");

			courses.deleteCourse(courseTitle, "Automated soft-delete for recovery verification");
			ToastAssertions.dismissQuietly(toastUtils);

			courses.goToCourses();
			Assert.assertFalse(courses.isCoursePresent(courseTitle),
					"Soft-deleted course must no longer appear in active catalog");

			recoveryCenter.goToRecoveryCenter();
			recoveryCenter.selectDeletedItemsTab();
			recoveryCenter.filterByType("Courses");
			Assert.assertTrue(recoveryCenter.isItemPresentInDeletedTab(courseTitle),
					"Soft-deleted course must appear in Recovery Center Deleted Items list");

			recoveryCenter.restoreItemByName(courseTitle);
			ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Course restoration");

			courses.goToCourses();
			Assert.assertTrue(courses.isCoursePresent(courseTitle),
					"Restored course must reappear in active Course Catalog");

			courses.deleteCourse(courseTitle, "Final automated cleanup after restoration test");
			ToastAssertions.dismissQuietly(toastUtils);
			cleanedUp = true;
		} finally {
			if (!cleanedUp) {
				cleanupCourseQuietly(courseTitle);
			}
		}
	}

	private void cleanupCourseQuietly(String courseTitle) {
		try {
			courses.dismissAnyOpenModal();
			courses.goToCourses();
			courses.selectAllTab();
			if (courses.isCoursePresent(courseTitle)) {
				courses.deleteCourse(courseTitle, "Finally cleanup for course");
				ToastAssertions.dismissQuietly(toastUtils);
			}
		} catch (Exception ignored) {
		}
	}
}
