package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import utility.BaseTest;

public class HomePage extends BaseTest {

	private Locator searchTxtBox;

	private Locator LoginBtn;

	public HomePage() {
		Page page = Pageset.get();
		searchTxtBox = page.locator("//input[contains(@placeholder,'Search for')]");

		LoginBtn = page.locator("//span[text()='Login']");

	}

	public void enterTextinSearchField(String value) {
		searchTxtBox.fill(value);
	}

	public void clickOnLoginButton() {
		 LoginBtn.click();

	}

}
