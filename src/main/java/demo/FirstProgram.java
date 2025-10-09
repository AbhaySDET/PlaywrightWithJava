package demo;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

public class FirstProgram {

	public static void main(String[] args) {
		Playwright pw= Playwright.create();
		BrowserType browserType= pw.chromium();
		//BrowserType browserType= pw.firefox();
		Browser browser= browserType.launch(new BrowserType.LaunchOptions().setHeadless(false).setChannel("msedge"));
		Page page= browser.newPage();
		
		page.navigate("https://www.flipkart.com/");
	String title=	page.title();
	System.out.println(title);
	page.close();
	browser.close();
	pw.close();

	}

}
