package indus.pageobjects.admin;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;
import indus.annotations.StepName;

/**
 * Page object modeling Master Groups (/admin/master/groups & /manager/master/groups).
 * Features:
 * - Group listing table with member count and course count
 * - Create Group with topic / taxonomy filters and member selection
 * - Edit Group details and member associations (assign / unassign employees)
 * - Assign Courses and Unassign Courses to/from group
 * - Send Mass Message & Send Mass Email to group members
 * - Deactivate & Activate group lifecycle
 * - Delete group with mandatory audit reason
 */
public class Group extends AbstractComponent {

    public Group(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//div[@id='sidebar-group-MANAGEMENT' or @id='sidebar-group-MASTER']//a[.//span[normalize-space()='Group']]")
    private WebElement groupSidebarLink;

    @FindBy(xpath = "//h1[contains(text(),'Group Master') or contains(text(),'Groups')]")
    private WebElement groupMasterHeading;

    @FindBy(xpath = "//button[contains(.,'Create Group')]")
    private WebElement createGroupButton;

    @FindBy(xpath = "//input[@name='name' or @placeholder='Group name' or contains(@placeholder,'South Cluster')] | //label[contains(normalize-space(),'Group Name')]/..//input")
    private WebElement groupNameInput;

    @FindBy(xpath = "//textarea[@name='description' or @placeholder='Group description' or contains(@placeholder,'description')] | //label[contains(normalize-space(),'Description')]/..//textarea")
    private WebElement groupDescriptionInput;

    @FindBy(xpath = "//button[contains(normalize-space(),'Create Group') or normalize-space()='Save Group' or normalize-space()='Save Changes' or @type='submit']")
    private WebElement saveGroupBtn;

    @FindBy(xpath = "//input[contains(@placeholder,'Search groups') or contains(@placeholder,'Search')]")
    private WebElement searchInput;

    public void goToGroupMaster() {
        openSidebarSection("Group", "/master/groups");
        waitForPageLoaded();
    }

    public void waitForPageLoaded() {
        waitUtils.waitForVisibility(groupMasterHeading);
    }

    public String getPageHeading() {
        waitUtils.waitForVisibility(groupMasterHeading);
        return groupMasterHeading.getText().trim();
    }

    @StepName("Click Create Group button to open form")
    public void clickCreateGroup() {
        waitForBackdropToDisappear();
        waitUtils.waitForClickable(createGroupButton);
        createGroupButton.click();
    }

    @StepName("Enter Group Name")
    public void enterGroupName(String name) {
        waitUtils.waitForVisibility(groupNameInput);
        groupNameInput.clear();
        groupNameInput.sendKeys(name);
    }

    @StepName("Enter Group Description")
    public void enterGroupDescription(String desc) {
        waitUtils.waitForVisibility(groupDescriptionInput);
        groupDescriptionInput.clear();
        groupDescriptionInput.sendKeys(desc);
    }

    @StepName("Select Topic or Tower Type requirement in Group Form")
    public void selectTopicOrTowerType(String topicOrType) {
        try {
            waitForBackdropToDisappear();
            By dropdownBtnBy = By.xpath("//label[contains(.,'Tower Type') or contains(.,'Topic')]/..//button | //button[contains(.,'Select tower types') or contains(.,'Topic') or contains(.,'topic')]");
            WebElement btn = waitUtils.waitForVisibility(dropdownBtnBy);
            scrollToElement(btn);
            waitUtils.waitForClickable(btn);
            try {
                clickElement(btn);
            } catch (Exception e) {
                waitUtils.clickUsingJS(btn);
            }

            By optionBy;
            if (topicOrType != null && !topicOrType.trim().isEmpty()) {
                optionBy = By.xpath("//div[contains(@class,'absolute')]//button[contains(.,'" + topicOrType + "') or .//span[contains(text(),'" + topicOrType + "')]]");
            } else {
                optionBy = By.xpath("//div[contains(@class,'absolute')]//div[contains(@class,'overflow')]//button[1] | //div[contains(@class,'absolute')]//button[1]");
            }
            List<WebElement> opts = driver.findElements(optionBy);
            if (opts.isEmpty()) {
                optionBy = By.xpath("//div[contains(@class,'absolute')]//button[1]");
                opts = driver.findElements(optionBy);
            }
            if (!opts.isEmpty()) {
                WebElement opt = opts.get(0);
                scrollToElement(opt);
                try {
                    clickElement(opt);
                } catch (Exception e) {
                    waitUtils.clickUsingJS(opt);
                }
            }

            // Close the dropdown popover by clicking the trigger button again
            try {
                clickElement(btn);
            } catch (Exception e) {
                waitUtils.clickUsingJS(btn);
            }
        } catch (Exception ignored) {}
    }

    @StepName("Select members for group")
    public void selectVisibleMembers() {
        try {
            By selectAllBy = By.xpath("//label[contains(.,'Select All Visible')]//input[@type='checkbox'] | //label[contains(.,'Select All Visible')]/preceding-sibling::input[@type='checkbox'] | //label[contains(.,'Select All Visible')]/..//input[@type='checkbox'] | //input[@type='checkbox' and contains(@class,'accent-indus-green')]");
            List<WebElement> cbs = driver.findElements(selectAllBy);
            if (!cbs.isEmpty()) {
                WebElement cb = cbs.get(0);
                scrollToElement(cb);
                if (!cb.isSelected()) {
                    waitUtils.clickUsingJS(cb);
                }
            } else {
                List<WebElement> rowCbs = driver.findElements(By.xpath("//table//tbody//tr//input[@type='checkbox']"));
                for (int i = 0; i < Math.min(2, rowCbs.size()); i++) {
                    WebElement rcb = rowCbs.get(i);
                    scrollToElement(rcb);
                    if (!rcb.isSelected()) {
                        waitUtils.clickUsingJS(rcb);
                    }
                }
            }
        } catch (Exception ignored) {}
    }

    @StepName("Submit Create Group form")
    public void submitCreateGroup() {
        waitUtils.waitForVisibility(saveGroupBtn);
        scrollToElement(saveGroupBtn);
        waitUtils.waitForClickable(saveGroupBtn);
        saveGroupBtn.click();
        waitForBackdropToDisappear();
    }

    @StepName("Complete Group Creation flow with required fields, topic/tower type, and member selection")
    public void createFullGroup(String name, String desc) {
        clickCreateGroup();
        enterGroupName(name);
        enterGroupDescription(desc);
        selectTopicOrTowerType("Monopoles");
        selectVisibleMembers();
        submitCreateGroup();
    }

    @StepName("Complete Group Creation flow specifying custom topic or tower type")
    public void createFullGroup(String name, String desc, String topicOrTowerType) {
        clickCreateGroup();
        enterGroupName(name);
        enterGroupDescription(desc);
        selectTopicOrTowerType(topicOrTowerType);
        selectVisibleMembers();
        submitCreateGroup();
    }

    @StepName("Open action from group row kebab menu")
    public void openGroupAction(String groupName, String actionName) {
        waitForBackdropToDisappear();
        if (groupName != null && !groupName.trim().isEmpty()) {
            try {
                searchGroup(groupName);
                Thread.sleep(600);
            } catch (Exception ignored) {}
        }
        By rowKebabBy = By.xpath(
                "//table//tbody//tr[contains(.,'" + groupName + "')]//button[@aria-label='Group actions']"
                + " | //table//tbody//tr[1]//button[@aria-label='Group actions']");

        for (int i = 0; i < 3; i++) {
            try {
                WebElement kebab = waitUtils.waitForVisibility(rowKebabBy);
                scrollToElement(kebab);
                waitUtils.waitForClickable(kebab);
                clickElement(kebab);
                break;
            } catch (Exception e) {
                try {
                    Thread.sleep(400);
                } catch (Exception ignored) {}
                if (i == 2) {
                    try {
                        waitUtils.clickUsingJS(driver.findElement(rowKebabBy));
                    } catch (Exception ignored) {}
                }
            }
        }

        By menuActionBy = By.xpath("//div[@role='menu']//button[contains(.,'" + actionName + "')]");
        for (int i = 0; i < 3; i++) {
            try {
                WebElement actionItem = waitUtils.waitForVisibility(menuActionBy);
                waitUtils.waitForClickable(actionItem);
                clickElement(actionItem);
                break;
            } catch (Exception e) {
                try {
                    Thread.sleep(400);
                } catch (Exception ignored) {}
                if (i == 2) {
                    try {
                        waitUtils.clickUsingJS(driver.findElement(menuActionBy));
                    } catch (Exception ignored) {}
                }
            }
        }
        waitForBackdropToDisappear();
    }

    @StepName("Edit group details and save changes")
    public void editGroup(String groupName, String newName, String newDesc) {
        openGroupAction(groupName, "Edit");
        if (newName != null && !newName.trim().isEmpty()) {
            enterGroupName(newName);
        }
        if (newDesc != null) {
            enterGroupDescription(newDesc);
        }
        By saveChangesBy = By.xpath("//button[contains(.,'Save Changes') or contains(.,'Save changes') or @type='submit']");
        WebElement saveBtn = waitUtils.waitForVisibility(saveChangesBy);
        scrollToElement(saveBtn);
        waitUtils.waitForClickable(saveBtn);
        try {
            clickElement(saveBtn);
        } catch (Exception e) {
            waitUtils.clickUsingJS(saveBtn);
        }
        waitForBackdropToDisappear();
    }

    @StepName("Assign courses to group")
    public void assignCoursesToGroup(String groupName) {
        openGroupAction(groupName, "Assign Courses");
        By courseCbBy = By.xpath("//table//tbody//tr//input[@type='checkbox' and not(@disabled)] | //input[@type='checkbox' and not(@disabled)]");
        List<WebElement> cbs = driver.findElements(courseCbBy);
        if (!cbs.isEmpty()) {
            WebElement targetCb = cbs.get(0);
            scrollToElement(targetCb);
            if (!targetCb.isSelected()) {
                waitUtils.clickUsingJS(targetCb);
            }
        }
        By saveChangesBy = By.xpath("//button[contains(.,'Save changes') or contains(.,'Save Changes')]");
        WebElement saveBtn = waitUtils.waitForVisibility(saveChangesBy);
        scrollToElement(saveBtn);
        waitUtils.waitForClickable(saveBtn);
        try {
            clickElement(saveBtn);
        } catch (Exception e) {
            waitUtils.clickUsingJS(saveBtn);
        }
        waitForBackdropToDisappear();
    }

    @StepName("Unassign courses from group")
    public void unassignCoursesFromGroup(String groupName) {
        openGroupAction(groupName, "Assign Courses");
        By courseCbBy = By.xpath("//table//tbody//tr//input[@type='checkbox' and not(@disabled)] | //input[@type='checkbox' and not(@disabled)]");
        List<WebElement> cbs = driver.findElements(courseCbBy);
        if (!cbs.isEmpty()) {
            WebElement targetCb = cbs.get(0);
            scrollToElement(targetCb);
            if (targetCb.isSelected()) {
                waitUtils.clickUsingJS(targetCb);
            }
        }
        By saveChangesBy = By.xpath("//button[contains(.,'Save changes') or contains(.,'Save Changes')]");
        WebElement saveBtn = waitUtils.waitForVisibility(saveChangesBy);
        scrollToElement(saveBtn);
        waitUtils.waitForClickable(saveBtn);
        try {
            clickElement(saveBtn);
        } catch (Exception e) {
            waitUtils.clickUsingJS(saveBtn);
        }
        waitForBackdropToDisappear();
    }

    @StepName("Assign employee / member to group")
    public void assignEmployeeToGroup(String groupName, String employeeIdOrName) {
        openGroupAction(groupName, "Edit");
        By memberCbBy = By.xpath(
                "//tr[contains(.,'" + employeeIdOrName + "')]//input[@type='checkbox']"
                + " | //table//tbody//tr[1]//input[@type='checkbox']");
        WebElement cb = waitUtils.waitForVisibility(memberCbBy);
        scrollToElement(cb);
        if (!cb.isSelected()) {
            waitUtils.clickUsingJS(cb);
        }
        By saveChangesBy = By.xpath("//button[contains(.,'Save Changes') or contains(.,'Save changes')]");
        WebElement saveBtn = waitUtils.waitForVisibility(saveChangesBy);
        scrollToElement(saveBtn);
        waitUtils.waitForClickable(saveBtn);
        try {
            clickElement(saveBtn);
        } catch (Exception e) {
            waitUtils.clickUsingJS(saveBtn);
        }
        waitForBackdropToDisappear();
    }

    @StepName("Unassign employee / member from group")
    public void unassignEmployeeFromGroup(String groupName, String employeeIdOrName) {
        openGroupAction(groupName, "Edit");
        By memberCbBy = By.xpath(
                "//tr[contains(.,'" + employeeIdOrName + "')]//input[@type='checkbox']"
                + " | //table//tbody//tr[1]//input[@type='checkbox']");
        WebElement cb = waitUtils.waitForVisibility(memberCbBy);
        scrollToElement(cb);
        if (cb.isSelected()) {
            waitUtils.clickUsingJS(cb);
        }
        By saveChangesBy = By.xpath("//button[contains(.,'Save Changes') or contains(.,'Save changes')]");
        WebElement saveBtn = waitUtils.waitForVisibility(saveChangesBy);
        scrollToElement(saveBtn);
        waitUtils.waitForClickable(saveBtn);
        try {
            clickElement(saveBtn);
        } catch (Exception e) {
            waitUtils.clickUsingJS(saveBtn);
        }
        waitForBackdropToDisappear();
    }

    @StepName("Send Mass Message to group members")
    public void sendMassMessage(String groupName, String message) {
        openGroupAction(groupName, "Send Mass Message");
        By textareaBy = By.xpath("//div[@role='dialog']//textarea[contains(@placeholder,'Type the message')]");
        WebElement textarea = waitUtils.waitForVisibility(textareaBy);
        textarea.clear();
        textarea.sendKeys(message);

        By sendBtnBy = By.xpath("//div[@role='dialog']//button[contains(.,'Send to') and not(@disabled)]");
        WebElement sendBtn = waitUtils.waitForVisibility(sendBtnBy);
        waitUtils.waitForClickable(sendBtn);
        try {
            clickElement(sendBtn);
        } catch (Exception e) {
            waitUtils.clickUsingJS(sendBtn);
        }
        waitForBackdropToDisappear();
    }

    @StepName("Send Mass Email to group members")
    public void sendMassEmail(String groupName, String subject, String body) {
        openGroupAction(groupName, "Send Mass Email");
        By subjectBy = By.xpath("//div[@role='dialog']//input[contains(@placeholder,'e.g. New compliance') or @type='text']");
        WebElement subjInput = waitUtils.waitForVisibility(subjectBy);
        subjInput.clear();
        subjInput.sendKeys(subject);

        By bodyBy = By.xpath("//div[@role='dialog']//textarea[contains(@placeholder,'Write your email here')]");
        WebElement bodyInput = waitUtils.waitForVisibility(bodyBy);
        bodyInput.clear();
        bodyInput.sendKeys(body);

        By sendBtnBy = By.xpath("//div[@role='dialog']//button[contains(.,'Send to') and not(@disabled)]");
        WebElement sendBtn = waitUtils.waitForVisibility(sendBtnBy);
        waitUtils.waitForClickable(sendBtn);
        try {
            clickElement(sendBtn);
        } catch (Exception e) {
            waitUtils.clickUsingJS(sendBtn);
        }
        waitForBackdropToDisappear();
    }

    @StepName("Deactivate group from kebab menu")
    public void deactivateGroup(String groupName) {
        openGroupAction(groupName, "Deactivate");
        By confirmBtnBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Deactivate']");
        WebElement confirmBtn = waitUtils.waitForVisibility(confirmBtnBy);
        waitUtils.waitForClickable(confirmBtn);
        try {
            clickElement(confirmBtn);
        } catch (Exception e) {
            waitUtils.clickUsingJS(confirmBtn);
        }
        waitForBackdropToDisappear();
    }

    @StepName("Activate group from kebab menu")
    public void activateGroup(String groupName) {
        openGroupAction(groupName, "Activate");
        By confirmBtnBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Activate']");
        WebElement confirmBtn = waitUtils.waitForVisibility(confirmBtnBy);
        waitUtils.waitForClickable(confirmBtn);
        try {
            clickElement(confirmBtn);
        } catch (Exception e) {
            waitUtils.clickUsingJS(confirmBtn);
        }
        waitForBackdropToDisappear();
    }

    @StepName("Delete group with audit reason from kebab menu")
    public void deleteGroup(String groupName, String reason) {
        openGroupAction(groupName, "Delete");
        By reasonAreaBy = By.xpath("//div[@role='dialog']//textarea[contains(@placeholder,'Explain why this item is being deleted') or contains(@class,'resize-none')]");
        WebElement reasonInput = waitUtils.waitForVisibility(reasonAreaBy);
        reasonInput.clear();
        String effectiveReason = (reason != null && reason.trim().length() >= 10)
                ? reason.trim()
                : "Automated regression cleanup - group deletion verification";
        reasonInput.sendKeys(effectiveReason);

        By confirmDeleteBtnBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Delete' and not(@disabled)]");
        WebElement confirmBtn = waitUtils.waitForVisibility(confirmDeleteBtnBy);
        waitUtils.waitForClickable(confirmBtn);
        try {
            clickElement(confirmBtn);
        } catch (Exception e) {
            waitUtils.clickUsingJS(confirmBtn);
        }
        waitForBackdropToDisappear();
    }

    public void searchGroup(String query) {
        try {
            waitUtils.waitForVisibility(searchInput);
            searchInput.clear();
            searchInput.sendKeys(query);
            Thread.sleep(600);
        } catch (Exception ignored) {}
    }

    public boolean isGroupPresent(String groupName) {
        By groupRowBy = By.xpath("//tr[contains(.,'" + groupName + "')] | //div[contains(@class,'card') and contains(.,'" + groupName + "')]");
        try {
            waitUtils.waitForVisibility(groupRowBy);
            return driver.findElement(groupRowBy).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean waitForGroupToDisappear(String groupName) {
        By groupRowBy = By.xpath("//tr[contains(.,'" + groupName + "')] | //div[contains(@class,'card') and contains(.,'" + groupName + "')]");
        try {
            return waitUtils.waitForInvisibility(groupRowBy);
        } catch (Exception e) {
            return driver.findElements(groupRowBy).isEmpty();
        }
    }
}
