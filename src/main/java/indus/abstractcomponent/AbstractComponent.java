package indus.abstractcomponent;

import java.util.List;
import java.util.function.Function;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

import indus.utils.ToastUtils;
import indus.utils.WaitUtils;

public class AbstractComponent {

	protected WebDriver driver;
	protected WaitUtils waitUtils;
	public ToastUtils toastUtils;
	
	public AbstractComponent(WebDriver driver) {
		this.driver = driver;
		this.waitUtils = new WaitUtils(driver);
		this.toastUtils = new ToastUtils(driver);
		PageFactory.initElements(driver, this);
	}
	
	public <T> T waitUntil(Function<? super WebDriver, T> isTrue) {
		return waitUtils.waitUntil(isTrue);
	}

	public void waitForBackdropToDisappear() {
		waitUtils.waitForBackdropToDisappear();
	}

	/**
	 * Navigates via a sidebar menu link matching the visible label text, falling back to
	 * a role-appropriate route relative to the current portal base URL.
	 */
	public void openSidebarSection(String menuLabel, String adminOrSuperAdminSubpath) {
		try {
			By leaveBtnBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Leave' or contains(.,'Leave')]");
			List<WebElement> leaves = waitUtils.findElementsImmediate(leaveBtnBy);
			if (!leaves.isEmpty() && leaves.get(0).isDisplayed()) {
				waitUtils.clickUsingJS(leaves.get(0));
			}
		} catch (Exception ignored) {}
		By sidebarLinkBy = By.xpath("//a[.//span[normalize-space()='" + menuLabel + "']]");
		List<WebElement> matches = waitUtils.findElementsImmediate(sidebarLinkBy);
		for (WebElement link : matches) {
			if (!link.isDisplayed()) {
				try {
					List<WebElement> triggers = waitUtils.findElementsImmediate(By.xpath("//aside//button[@aria-expanded='false' or @data-state='closed']"));
					for (WebElement t : triggers) {
						waitUtils.clickUsingJS(t);
					}
				} catch (Exception ignored) {}
			}
			try {
				if (link.isDisplayed()) {
					waitUtils.scrollIntoView(link);
					try {
						new org.openqa.selenium.interactions.Actions(driver).moveToElement(link).click().perform();
					} catch (Exception ex) {
						waitUtils.clickElement(link);
					}
				} else {
					waitUtils.clickUsingJS(link);
				}
			} catch (Exception ignored) {}

			try {
				By leaveBtnBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Leave' or contains(.,'Leave')]");
				List<WebElement> leaves = waitUtils.findElementsImmediate(leaveBtnBy);
				if (!leaves.isEmpty() && leaves.get(0).isDisplayed()) {
					waitUtils.clickUsingJS(leaves.get(0));
				}
			} catch (Exception ignored) {}

			try {
				boolean navigated = waitUtils.waitUntil(d -> d.getCurrentUrl().contains(adminOrSuperAdminSubpath));
				if (navigated) {
					return;
				}
			} catch (Exception ignored) {}
		}
		String currentUrl = driver.getCurrentUrl();
		String rolePrefix = currentUrl.contains("/super-admin") ? "/super-admin"
				: (currentUrl.contains("/manager") ? "/manager" : "/admin");
		String base = currentUrl.replaceAll("(https?://[^/]+).*", "$1");
		String targetUrl = base + rolePrefix + adminOrSuperAdminSubpath;
		if (!currentUrl.equals(targetUrl)) {
			driver.get(targetUrl);
			try {
				By leaveBtnBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Leave' or contains(.,'Leave')]");
				List<WebElement> leaves = waitUtils.findElementsImmediate(leaveBtnBy);
				if (!leaves.isEmpty() && leaves.get(0).isDisplayed()) {
					waitUtils.clickUsingJS(leaves.get(0));
				}
			} catch (Exception ignored) {}
			try {
				waitUtils.waitForUrlContains(adminOrSuperAdminSubpath);
			} catch (Exception ignored) {}
		}
	}

	public void clickElement(WebElement element) {
		waitUtils.clickElement(element);
	}

	public void clickElement(By locator) {
		waitUtils.clickElement(locator);
	}

	public void waitElementToAppear(WebElement element) {
		waitUtils.waitForVisibility(element);
	}

	public void waitElementToBeClickable(WebElement element) {
		waitUtils.waitForClickable(element);
	}

	public void waitElementToBeClickable(By locator) {
		waitUtils.waitForClickable(locator);
	}

	public void waitForElementToDisappear(WebElement element) {
		waitUtils.waitForInvisibility(element);
	}
	
	public WebElement waitForVisibility(By locator) {
		return waitUtils.waitForVisibility(locator);
	}

	public void waitForVisibility(WebElement element) {
		waitUtils.waitForVisibility(element);
	}

	public void waitForVisibility(List<WebElement> element) {
		waitUtils.waitForVisibility(element);
	}

	/** Wait for any floating Radix Select listbox overlay to finish its exit animation. */
	protected void waitForListboxToClose() {
		try {
			By listboxBy = By.xpath("//div[@role='listbox']");
			if (waitUtils.findElementsImmediate(listboxBy).isEmpty()) {
				return;
			}
			waitUtils.waitUntil(d -> waitUtils.findElementsImmediate(listboxBy).isEmpty());
		} catch (Exception ignored) {
		}
	}

	/**
	 * Safely clears and types text into an input element after any floating overlay closes,
	 * falling back to native React value setter if standard sendKeys fails or doesn't stick.
	 */
	protected void safeTypeInput(WebElement input, String text) {
		waitForListboxToClose();
		waitUtils.waitForVisibility(input);
		waitUtils.waitForClickable(input);
		waitUtils.scrollIntoView(input);
		try {
			input.click();
		} catch (Exception e) {
			waitUtils.clickUsingJS(input);
		}
		try {
			input.clear();
		} catch (Exception e) {
			try {
				input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
			} catch (Exception ignored) {}
		}
		String target = text == null ? "" : text;
		if (!target.isEmpty()) {
			try {
				input.sendKeys(target);
			} catch (Exception ignored) {}
		}
		String current = input.getAttribute("value");
		if (!target.equals(current)) {
			((JavascriptExecutor) driver).executeScript(
					"var el = arguments[0], val = arguments[1];"
					+ "var proto = el.tagName === 'TEXTAREA' ? window.HTMLTextAreaElement.prototype : window.HTMLInputElement.prototype;"
					+ "var setter = Object.getOwnPropertyDescriptor(proto, 'value').set;"
					+ "setter.call(el, val);"
					+ "el.dispatchEvent(new Event('input', { bubbles: true }));"
					+ "el.dispatchEvent(new Event('change', { bubbles: true }));",
					input, target);
		}
	}

	/**
	 * Waits for any open modal dialog to close, searches by name, and confirms no data row
	 * matching the exact entity title remains in the table (ignoring empty-state banner rows).
	 */
	protected boolean waitForEntityRowToDisappear(String entityName, java.util.function.Consumer<String> searchFn, WebElement searchInput) {
		try {
			try {
				By dialogBy = By.xpath("//div[@role='dialog' or @role='alertdialog']");
				if (!waitUtils.findElementsImmediate(dialogBy).isEmpty()) {
					waitUtils.waitUntil(d -> waitUtils.findElementsImmediate(dialogBy).isEmpty());
				}
			} catch (Exception ignored) {}
			searchFn.accept(entityName);
			By rowBy = By.xpath("//table//tbody//tr[.//td[normalize-space()='" + entityName + "']]");
			boolean disappeared = waitUtils.waitUntil(d -> waitUtils.findElementsImmediate(rowBy).isEmpty());
			try {
				if (searchInput != null && searchInput.isDisplayed()) {
					searchInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
				}
			} catch (Exception ignored) {}
			return disappeared;
		} catch (Exception e) {
			return false;
		}
	}

	public void dismissAnyOpenModal() {
		try {
			By cancelBtn = By.xpath("//div[@role='dialog']//button[normalize-space()='Leave' or normalize-space()='Cancel' or ./*[name()='svg']/*[name()='line']] | //div[@role='dialog']//button[contains(@class,'hover:bg-light-grey')]");
			List<WebElement> buttons = waitUtils.findElementsImmediate(cancelBtn);
			if (!buttons.isEmpty() && buttons.get(0).isDisplayed()) {
				waitUtils.clickUsingJS(buttons.get(0));
			}
			waitUtils.waitForBackdropToDisappear();
		} catch (Exception ignored) {
		}
	}
	
	// Drop Downs
	public void selectByVisibleText(WebElement element, String text) {
		new Select(element).selectByVisibleText(text);
	}

	public void selectByValue(WebElement element, String value) {
		new Select(element).selectByValue(value);
	}

	public void selectByIndex(WebElement element, int index) {
		new Select(element).selectByIndex(index);
	}

	// Alert
	public void acceptAlert() {
		waitUtils.waitForAlert();
		driver.switchTo().alert().accept();
	}

	public void dismissAlert() {
		waitUtils.waitForAlert();
		driver.switchTo().alert().dismiss();
	}

	public String getAlertText() {
		waitUtils.waitForAlert();
		return driver.switchTo().alert().getText();
	}

	// Scroll
	public void scrollToElement(WebElement element) {
		waitUtils.scrollIntoView(element);
	}

	// Window Handlers
	public void switchToWindow(String title) {
		for (String handle : driver.getWindowHandles()) {
			driver.switchTo().window(handle);
			if (driver.getTitle().contains(title)) {
				break;
			}
		}
	}
}
