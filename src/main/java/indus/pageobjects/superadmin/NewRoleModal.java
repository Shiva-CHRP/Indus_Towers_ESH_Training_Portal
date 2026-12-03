package indus.pageobjects.superadmin;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;
import indus.annotations.StepName;

public class NewRoleModal extends AbstractComponent {

	public NewRoleModal(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//div[@role='dialog']//*[self::h1 or self::h2 or self::h3 or self::p or self::div][contains(translate(text(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'NEW ROLE') or contains(translate(text(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'CREATE ROLE') or contains(translate(text(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'ROLE')] | //div[@role='dialog']")
	private WebElement modalTitle;

	@FindBy(xpath = "//div[@role='dialog']//input[not(@type='hidden') and not(@type='checkbox')] | //input[@id='role-name' or @name='name' or @name='roleName' or contains(@placeholder,'Role') or contains(@placeholder,'role') or contains(@placeholder,'Name') or contains(@placeholder,'e.g.')]")
	private WebElement roleNameInput;

	@FindBy(xpath = "//div[@role='dialog']//button[@type='submit' or contains(translate(text(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'CREATE') or contains(translate(text(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'SAVE')] | //button[@type='submit' and contains(normalize-space(),'Create role')]")
	private WebElement createRoleButton;

	@FindBy(xpath = "//div[@role='dialog']//button[normalize-space()='Cancel' or normalize-space()='Close'] | //button[@type='button' and normalize-space()='Cancel']")
	private WebElement cancelButton;

	@FindBy(xpath = "//div[@role='dialog']//*[contains(@class,'text-destructive') or contains(@class,'text-red') or contains(@class,'text-status-fail')] | //p[contains(@class,'text-status-fail')]")
	private WebElement errorMessageBanner;

	@StepName("Check if New Role modal dialog is displayed")
	public boolean isModalOpen() {
		try {
			WebElement dialog = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
			return dialog != null && dialog.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Enter Role Name in New Role modal")
	public void enterRoleName(String name) {
		By inputBy = By.xpath("//div[@role='dialog']//input[contains(@placeholder,'Admin') or contains(@placeholder,'Courses') or contains(@placeholder,'e.g.') or contains(@placeholder,'role') or contains(@placeholder,'Role') or contains(@placeholder,'Name') or contains(@id,'role') or contains(@name,'role')] | //label[contains(normalize-space(),'Role name')]/following::input[1] | //div[@role='dialog']//input[not(@type='hidden') and not(@type='checkbox')]");
		WebElement input = waitUtils.waitForVisibility(inputBy);
		waitUtils.waitForClickable(input);
		input.click();
		input.clear();
		input.sendKeys(name);

		// Ensure React state updates and button activates via native prototype setter
		try {
			String currentVal = input.getAttribute("value");
			if (currentVal == null || !name.equals(currentVal)) {
				((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
					"var el = arguments[0]; " +
					"var val = arguments[1]; " +
					"el.focus(); " +
					"var nativeSetter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set; " +
					"nativeSetter.call(el, val); " +
					"el.dispatchEvent(new Event('input', { bubbles: true })); " +
					"el.dispatchEvent(new Event('change', { bubbles: true })); " +
					"el.blur();",
					input, name);
			}
		} catch (Exception ignored) {}
	}

	@StepName("Click Create Role button")
	public void clickCreateRole() {
		By submitBy = By.xpath("//div[@role='dialog']//button[@type='submit' or (contains(normalize-space(),'Create role') or contains(normalize-space(),'Create Role') or contains(normalize-space(),'Save') or contains(normalize-space(),'Create'))] | //button[@type='submit' and contains(normalize-space(),'Create role')]");
		try {
			waitUtils.clickElement(submitBy);
		} catch (Exception e) {
			try {
				WebElement btn = driver.findElement(submitBy);
				waitUtils.clickUsingJS(btn);
			} catch (Exception ignored) {}
		}
		waitForBackdropToDisappear();
	}

	@StepName("Click Cancel button on New Role modal")
	public void clickCancel() {
		By cancelBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Cancel' or normalize-space()='Close'] | //button[@type='button' and normalize-space()='Cancel']");
		try {
			waitUtils.clickElement(cancelBy);
		} catch (Exception e) {
			try {
				WebElement btn = driver.findElement(cancelBy);
				waitUtils.clickUsingJS(btn);
			} catch (Exception ignored) {}
		}
		waitUtils.waitForBackdropToDisappear();
	}

	@StepName("Verify if Create Role submit button is enabled")
	public boolean isCreateRoleButtonEnabled() {
		try {
			By submitBy = By.xpath("//div[@role='dialog']//button[@type='submit' or contains(translate(text(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'CREATE') or contains(translate(text(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'SAVE')] | //button[@type='submit' and contains(normalize-space(),'Create role')]");
			return driver.findElement(submitBy).isEnabled();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Get duplicate or validation error message from modal")
	public String getErrorMessage() {
		try {
			By errBy = By.xpath("//div[@role='dialog']//*[contains(@class,'text-destructive') or contains(@class,'text-red') or contains(@class,'text-status-fail')] | //p[contains(@class,'text-status-fail')]");
			WebElement err = waitUtils.waitForVisibility(errBy);
			return err.getText().trim();
		} catch (Exception e) {
			return "";
		}
	}
}
