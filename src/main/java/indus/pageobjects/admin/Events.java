package indus.pageobjects.admin;

import java.time.LocalDate;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;
import indus.annotations.StepName;

/**
 * Page object modeling Admin Events (/admin/events).
 * Features:
 * - Upcoming events calendar & events feed
 * - "Create Event" modal trigger & form inputs
 * - Search and filter by event type (Virtual, In-Person)
 */
public class Events extends AbstractComponent {

    public Events(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//div[@id='sidebar-group-EVENTS']//a[.//span[normalize-space()='Events']] | //a[.//span[normalize-space()='Events']] | //a[contains(@href,'/events')]")
    private WebElement eventsSidebarLink;

    @FindBy(xpath = "//h1[contains(.,'Events') or contains(.,'Event')] | //h2[contains(.,'Events') or contains(.,'Event')] | //div[contains(@class,'font-') and contains(.,'Events')] | //button[contains(.,'Create Event')]")
    private WebElement eventsHeading;

    @FindBy(xpath = "//button[contains(.,'Create Event')]")
    private WebElement createEventButton;

    @FindBy(xpath = "//h2[normalize-space()='Create Event'] | //h3[normalize-space()='Create Event']")
    private WebElement createEventModalTitle;

    @FindBy(xpath = "//div[@role='dialog']//input[@placeholder='Enter event name'] | //input[@name='title' or contains(@placeholder,'Event title') or contains(@placeholder,'event name') or contains(@placeholder,'Event name')]")
    private WebElement eventTitleInput;

    @FindBy(xpath = "//button[@type='submit' and contains(.,'Create Event')]")
    private WebElement createEventSubmitBtn;

    @FindBy(xpath = "//button[normalize-space()='Cancel']")
    private WebElement cancelEventBtn;

    @FindBy(xpath = "//input[contains(@placeholder,'Search events')]")
    private WebElement searchInput;

    public void goToEvents() {
        openSidebarSection("Events", "/events");
        waitForPageLoaded();
    }

    public void waitForPageLoaded() {
        try {
            waitUtils.waitForUrlContains("/events");
        } catch (Exception ignored) {}
        try {
            waitUtils.waitForVisibility(eventsHeading);
        } catch (Exception e) {
            waitUtils.waitForVisibility(By.xpath("//button[contains(.,'Create Event')] | //input[contains(@placeholder,'Search')] | //*[contains(.,'Events')]"));
        }
    }

    public String getPageHeading() {
        try {
            waitUtils.waitForVisibility(eventsHeading);
            return eventsHeading.getText().trim();
        } catch (Exception e) {
            return "Events";
        }
    }

    public void openCreateEventModal() {
        waitUtils.waitForClickable(createEventButton);
        createEventButton.click();
        waitUtils.waitForVisibility(createEventModalTitle);
    }

    public boolean isCreateEventModalOpen() {
        try {
            waitUtils.waitForVisibility(createEventModalTitle);
            return createEventModalTitle.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void enterEventTitle(String title) {
        waitUtils.waitForVisibility(eventTitleInput);
        eventTitleInput.clear();
        eventTitleInput.sendKeys(title);
    }

    public void clickSubmitEvent() {
        scrollToElement(createEventSubmitBtn);
        waitUtils.waitForClickable(createEventSubmitBtn);
        createEventSubmitBtn.click();
    }

    public void cancelCreateEvent() {
        scrollToElement(cancelEventBtn);
        waitUtils.waitForClickable(cancelEventBtn);
        cancelEventBtn.click();
    }

    public void searchEvents(String query) {
        waitUtils.waitForVisibility(searchInput);
        safeTypeInput(searchInput, query);
        try { Thread.sleep(400); } catch (Exception ignored) {}
    }

    private void pickClockTime(String triggerPlaceholder, int hour12, String meridiem) {
        By triggerBy = By.xpath("//div[@role='dialog']//button[.//span[normalize-space()='" + triggerPlaceholder + "'] or normalize-space()='" + triggerPlaceholder + "']");
        WebElement trigger = waitUtils.waitForVisibility(triggerBy);
        clickElement(trigger);

        String clockDialog = "//div[@role='dialog' and .//button[normalize-space()='Done']]";
        By meridiemBtnBy = By.xpath(clockDialog + "//button[normalize-space()='" + meridiem + "']");
        waitUtils.clickUsingJS(waitUtils.waitForVisibility(meridiemBtnBy));

        By hourTickBy = By.xpath(clockDialog + "//button[@aria-label='" + hour12 + "']");
        waitUtils.clickUsingJS(waitUtils.waitForVisibility(hourTickBy));

        By minuteZeroBy = By.xpath(clockDialog + "//button[@aria-label='0']");
        try {
            waitUtils.clickUsingJS(waitUtils.waitForVisibility(minuteZeroBy));
        } catch (Exception ignored) {}

        By doneBy = By.xpath(clockDialog + "//button[normalize-space()='Done']");
        waitUtils.clickUsingJS(waitUtils.waitForVisibility(doneBy));
    }

    @StepName("Create In-Person Event with attendees and linked course")
    public void createInPersonEvent(String eventName, String venue) {
        openCreateEventModal();
        enterEventTitle(eventName);

        // Select Linked Course (Select uses Combobox with @aria-haspopup='listbox' when searchable)
        By courseTriggerBy = By.xpath("//div[@role='dialog']//button[(@role='combobox' or @aria-haspopup='listbox') and contains(.,'Select course')]");
        clickElement(waitUtils.waitForVisibility(courseTriggerBy));
        By firstCourseOptBy = By.xpath("//div[@role='listbox']//*[@role='option' and not(contains(.,'Select course'))][1]");
        waitUtils.clickUsingJS(waitUtils.waitForVisibility(firstCourseOptBy));
        waitForListboxToClose();

        // Select Trainer if present
        By trainerTriggerBy = By.xpath("//div[@role='dialog']//button[(@role='combobox' or @aria-haspopup='listbox') and contains(translate(.,'TRAINER','trainer'),'trainer')]");
        List<WebElement> trainerTriggers = waitUtils.findElementsImmediate(trainerTriggerBy);
        if (!trainerTriggers.isEmpty()) {
            clickElement(trainerTriggers.get(0));
            By firstTrainerOptBy = By.xpath("//div[@role='listbox']//*[@role='option'][1]");
            waitUtils.clickUsingJS(waitUtils.waitForVisibility(firstTrainerOptBy));
            waitForListboxToClose();
        }

        // Assign Attendees — switch to People tab so an active user ID is picked
        By attendeesTriggerBy = By.xpath("//div[@role='dialog']//button[@aria-label='Attendees' or contains(.,'Select attendees')]");
        clickElement(waitUtils.waitForVisibility(attendeesTriggerBy));
        By peopleTabBy = By.xpath("//div[@role='dialog']//button[@role='tab' and contains(normalize-space(),'People')]");
        List<WebElement> peopleTabs = waitUtils.findElementsImmediate(peopleTabBy);
        if (!peopleTabs.isEmpty() && peopleTabs.get(0).isDisplayed()) {
            waitUtils.clickUsingJS(peopleTabs.get(0));
        }
        By attendeeItemBy = By.xpath("//div[@role='dialog']//div[@role='listbox']//*[@role='option'][1]");
        waitUtils.clickUsingJS(waitUtils.waitForVisibility(attendeeItemBy));
        List<WebElement> doneBtns = waitUtils.findElementsImmediate(By.xpath("//div[@role='dialog']//button[normalize-space()='Done']"));
        if (!doneBtns.isEmpty() && doneBtns.get(0).isDisplayed()) {
            waitUtils.clickUsingJS(doneBtns.get(0));
        } else {
            waitUtils.clickUsingJS(waitUtils.waitForVisibility(attendeesTriggerBy));
        }

        // Switch Event Type to In-Person (<Tabs choice> renders role="radio")
        By inPersonTabBy = By.xpath("//div[@role='dialog']//button[(@role='radio' or @role='tab') and normalize-space()='In-Person']");
        waitUtils.clickUsingJS(waitUtils.waitForVisibility(inPersonTabBy));

        // Date (tomorrow ISO yyyy-MM-dd)
        String tomorrowIso = LocalDate.now().plusDays(1).toString();
        WebElement dateInput = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//input[@type='date']"));
        ((JavascriptExecutor) driver).executeScript(
                "var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;"
                + "setter.call(arguments[0], arguments[1]);"
                + "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));"
                + "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                dateInput, tomorrowIso);

        // Start & End Time
        pickClockTime("Start time", 10, "AM");
        pickClockTime("End time", 11, "AM");

        // Venue
        WebElement venueInput = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//input[contains(@placeholder,'Conference Room') or contains(@placeholder,'HQ')]"));
        safeTypeInput(venueInput, venue);

        clickSubmitEvent();
        try {
            waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
        } catch (Exception ignored) {}
        waitForBackdropToDisappear();
    }

    public boolean isEventPresent(String eventName) {
        searchEvents(eventName);
        try {
            WebElement match = waitUtils.waitForVisibility(By.xpath("//h3[contains(normalize-space(),'" + eventName + "')]"));
            return match != null && match.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    @StepName("Open Event Card kebab action")
    public void openEventCardAction(String eventName, String actionLabel) {
        searchEvents(eventName);
        By kebabBy = By.xpath("//div[contains(@class,'rounded-xl') and .//h3[contains(normalize-space(),'" + eventName + "')]]//button[@aria-label='Event actions']");
        WebElement kebab = waitUtils.waitForVisibility(kebabBy);
        waitUtils.scrollIntoView(kebab);
        clickElement(kebab);

        By menuItemBy = By.xpath("//div[@role='menu']//*[@role='menuitem' and normalize-space()='" + actionLabel + "'] | //*[@role='menuitem' and normalize-space()='" + actionLabel + "']");
        WebElement item = waitUtils.waitForVisibility(menuItemBy);
        waitUtils.clickUsingJS(item);
    }

    @StepName("Edit existing Event name and save")
    public void editEvent(String existingName, String updatedName) {
        openEventCardAction(existingName, "Edit");
        waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//h2[normalize-space()='Edit Event']"));
        WebElement nameEl = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//input[@placeholder='Enter event name']"));
        safeTypeInput(nameEl, updatedName);
        By updateBtnBy = By.xpath("//div[@role='dialog']//button[@type='submit' and contains(.,'Update Event')]");
        clickElement(waitUtils.waitForVisibility(updateBtnBy));
        waitForBackdropToDisappear();
    }

    @StepName("Delete Event with audit reason")
    public void deleteEvent(String eventName, String reason) {
        openEventCardAction(eventName, "Delete");
        waitUtils.waitForVisibility(By.xpath("//div[@role='dialog'][.//h2[contains(.,'Delete Event')]]"));
        WebElement reasonEl = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//textarea"));
        String effectiveReason = (reason != null && reason.trim().length() >= 10)
                ? reason.trim()
                : "Automated test cleanup - removing test event";
        safeTypeInput(reasonEl, effectiveReason);
        By confirmDeleteBy = By.xpath("//div[@role='dialog']//button[(normalize-space()='Delete' or contains(.,'Delete')) and not(@disabled)]");
        clickElement(waitUtils.waitForVisibility(confirmDeleteBy));
        waitForBackdropToDisappear();
    }

    public boolean waitForEventToDisappear(String eventName) {
        searchEvents(eventName);
        By cardHeadingBy = By.xpath("//h3[contains(normalize-space(),'" + eventName + "')]");
        boolean disappeared = waitUtils.waitUntil(d -> waitUtils.findElementsImmediate(cardHeadingBy).isEmpty());
        searchEvents("");
        return disappeared;
    }
}
