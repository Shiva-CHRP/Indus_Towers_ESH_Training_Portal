package indus.pageobjects.admin;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import indus.abstractcomponent.AbstractComponent;

public class District extends AbstractComponent {

	public District(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//div[@id='sidebar-group-MASTER']//a[.//span[normalize-space()='District']]")
	WebElement district;

	@FindBy(xpath = "//h1[normalize-space()='Districts']")
	WebElement districtScreenName;

	@FindBy(xpath = "//button[normalize-space()='Add District']")
	WebElement districtAdd;

	@FindBy(xpath = "//h2[normalize-space()='Add District']")
	WebElement addDistrictPopup;

	@FindBy(xpath = "//label[contains(normalize-space(),'Title')]/following-sibling::input")
	WebElement title;

	@FindBy(xpath = "//label[contains(normalize-space(),'Description')]/following-sibling::textarea")
	WebElement description;

	@FindBy(xpath = "//div[@data-parent-picker='true']//button | //div[@data-parent-picker]//button")
	WebElement clusterDropdown;

	@FindBy(xpath = "//button[@type='submit' and normalize-space()='Add District']")
	WebElement submit;

	@FindBy(xpath = "//button[@type='button' and normalize-space()='Cancel']")
	WebElement cancel;
	@FindBy(xpath = "//table//tbody//tr/td[1]")
	List<WebElement> districtNames;
	
	public String districtMenu() {
		waitElementToAppear(district);
		return district.getText();
	}

	public void goToDistrict() {
		waitForBackdropToDisappear();
		clickElement(district);
		waitElementToAppear(districtScreenName);
	}

	public String districtScreenName() {
		return districtScreenName.getText();
	}

	public boolean districtAddButtonEnable() {
		waitElementToAppear(districtAdd);
		boolean isEnabled = districtAdd.isEnabled();
		return isEnabled;
	}

	public void clickAddDistrict() {
		waitForBackdropToDisappear();
		clickElement(districtAdd);
		waitElementToAppear(addDistrictPopup);
	}

	public String addDistrictModel() {
		return addDistrictPopup.getText();
	}

	public boolean districtTitle() {
		boolean isEnabled = title.isEnabled();
		return isEnabled;
	}

	public void inputDistrictTitle(String dtitle) {
		waitElementToAppear(title);
		title.clear();
		title.sendKeys(dtitle);
	}

	public void inputDistrictDescription(String desc) {
		description.clear();
		description.sendKeys(desc);
	}

	public boolean addDistrictButtonDisable() {
		boolean isDisabled = submit.isEnabled();
		return isDisabled;
	}
	
	public void selectCluster(String clusterName) {
		clickElement(clusterDropdown);
		By targetOption = By.xpath("//div[contains(@data-parent-picker,'')]//button[.//span[normalize-space()='" + clusterName + "']]");
		try {
			WebElement element = waitUtils.waitForVisibility(targetOption);
			((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
			return;
		} catch (Exception e) {
			By options = By.xpath("//div[@data-parent-picker]//button[.//span] | //div[@data-parent-picker='true']//button[.//span]");
			List<WebElement> optionList = driver.findElements(options);
			for (WebElement el : optionList) {
				if (el.getText().trim().equalsIgnoreCase(clusterName)) {
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
					((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
					return;
				}
			}
		}
		throw new RuntimeException("Cluster not found: " + clusterName);
	}

	public void createDistrict() {
		if (submit.isEnabled()) {
			clickElement(submit);
		}
	}

	public void cancelAddDistrict() {
		try {
			if (cancel.isDisplayed()) {
				clickElement(cancel);
			}
		} catch (Exception e) {
			try {
				waitUtils.clickUsingJS(cancel);
			} catch (Exception ignored) {}
		}
		try {
			waitUtils.waitForInvisibility(addDistrictPopup);
		} catch (Exception ignored) {}
		waitForBackdropToDisappear();
	}

	public int getColumnIndex(String columnName) {

		List<WebElement> headers = driver.findElements(By.xpath("//table//thead//th"));

		for (int i = 0; i < headers.size(); i++) {

			String headerText = headers.get(i).getText().trim();

			if (headerText.equalsIgnoreCase(columnName)) {
				return i + 1;
			}
		}

		return -1;
	}

	public boolean isDistrictPresent(String columnName, String districtName) {
		int columnIndex = getColumnIndex("Title");
		if (columnIndex == -1) {
			columnIndex = 1;
		}

		List<WebElement> rows = driver.findElements(By.xpath("//table//tbody//tr/td[" + columnIndex + "]"));

		boolean match = rows.stream().map(WebElement::getText).map(String::trim)
				.anyMatch(value -> value.equalsIgnoreCase(districtName));
		if (match) {
			return true;
		}

		// Fallback: check search box if entity is on another page
		try {
			List<WebElement> searchInputs = driver.findElements(By.xpath("//input[contains(@placeholder,'Search')]"));
			if (!searchInputs.isEmpty() && searchInputs.get(0).isDisplayed()) {
				WebElement search = searchInputs.get(0);
				search.clear();
				search.sendKeys(districtName);
				try { Thread.sleep(500); } catch (Exception ignored) {}
				rows = driver.findElements(By.xpath("//table//tbody//tr/td[" + columnIndex + "]"));
				match = rows.stream().map(WebElement::getText).map(String::trim)
						.anyMatch(value -> value.equalsIgnoreCase(districtName));
				search.clear();
			}
		} catch (Exception ignored) {}

		return match;
	}
}
