package indus.business;

import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import indus.assertions.ToastAssertions;
import indus.pageobjects.admin.Events;
import indus.pojo.EventData;
import indus.utils.ToastUtils;

/**
 * Shared business workflows for In-Person Events CRUD and modal validations across Admin & Manager.
 */
public class EventsManagement {

	private final Events events;
	private final ToastUtils toastUtils;

	public EventsManagement(Events events, ToastUtils toastUtils) {
		this.events = events;
		this.toastUtils = toastUtils;
	}

	/** Full Events CRUD lifecycle: Create -> Verify Present -> Edit -> Verify -> Delete -> Disappear + finally cleanup. */
	public void runInPersonEventCrudLifecycle(EventData data, String uniqueSuffix, SoftAssert softAssert) {
		String baseTitle = (data != null && data.getEventTitle() != null) ? data.getEventTitle() : "Auto InPerson Event";
		String createdTitle = baseTitle + "_" + uniqueSuffix;
		String editedTitle = createdTitle + "_Edited";
		String venue = (data != null && data.getLocation() != null && !data.getLocation().isBlank())
				? data.getLocation()
				: "Indus Towers Training Hall B";
		boolean deleted = false;

		try {
			events.goToEvents();
			events.waitForPageLoaded();
			softAssert.assertFalse(events.getPageHeading().isBlank(), "Events screen heading must be visible");

			events.createInPersonEvent(createdTitle, venue);
			ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Event creation");

			events.goToEvents();
			events.waitForPageLoaded();
			events.searchEvents(createdTitle);
			Assert.assertTrue(events.isEventPresent(createdTitle),
					"Created Event must appear in Events list: " + createdTitle);

			events.editEvent(createdTitle, editedTitle);
			ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Event edit");

			events.searchEvents(editedTitle);
			Assert.assertTrue(events.isEventPresent(editedTitle),
					"Edited Event must appear in Events list: " + editedTitle);

			events.deleteEvent(editedTitle, "Automated Event CRUD lifecycle cleanup");
			ToastAssertions.assertSuccessOrInfoIfPresent(toastUtils, softAssert, "Event delete");
			Assert.assertTrue(events.waitForEventToDisappear(editedTitle),
					"Deleted Event must disappear from Events list: " + editedTitle);
			deleted = true;
		} finally {
			if (!deleted) {
				cleanupEventQuietly(editedTitle);
				cleanupEventQuietly(createdTitle);
			}
		}
	}

	public void verifyEventScreenAndCreateModal(String titleQuery, SoftAssert softAssert) {
		events.goToEvents();
		events.waitForPageLoaded();
		softAssert.assertFalse(events.getPageHeading().isBlank(), "Events page heading must render");
		events.openCreateEventModal();
		softAssert.assertTrue(events.isCreateEventModalOpen(), "Create Event modal must open");
		events.enterEventTitle(titleQuery);
		events.cancelCreateEvent();
		events.searchEvents(titleQuery);
		events.searchEvents("");
	}

	private void cleanupEventQuietly(String eventName) {
		try {
			events.dismissAnyOpenModal();
			events.goToEvents();
			events.waitForPageLoaded();
			events.searchEvents(eventName);
			if (events.isEventPresent(eventName)) {
				events.deleteEvent(eventName, "Finally cleanup for synthetic event");
				ToastAssertions.dismissQuietly(toastUtils);
			}
		} catch (Exception ignored) {
		}
	}
}
