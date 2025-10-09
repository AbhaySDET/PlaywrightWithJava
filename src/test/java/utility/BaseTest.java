package utility;

import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

public class BaseTest {
	public static ThreadLocal<Playwright> playwrightSet= new ThreadLocal<>();
	public static ThreadLocal<Browser> browserSet= new ThreadLocal<>();
	public static ThreadLocal<Page> Pageset= new ThreadLocal<>();
	ReadConfig readConfig= new ReadConfig();
	String dateName= new SimpleDateFormat("dd_MMM_yyyy").format(new Date());
	public String strBrowser="null";
	
	@BeforeSuite
	public void setUpExtentReports() {
		ExtentManager.getReporter();
	}
	
	public void setUp() {
		if(readConfig.getPropData("MULTI_SESSION").equalsIgnoreCase("true") && Pageset.get() !=null){
			return;
		}
		try {
			if(strBrowser.equalsIgnoreCase("chrome")) {
				
				 playwrightSet.set(Playwright.create());
				 Browser browser =  playwrightSet.get().chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
				 browserSet.set(browser);
				 Page page = browserSet.get().newPage();
//				ChromeOptions options= new ChromeOptions();
//				HashMap<String, Object> chromePref= new HashMap<String,Object>();
//				chromePref.put("profile.default_content_setting.popups", 0);
//				chromePref.put("profile.content_setting.exception.automatic_downloads.*.setting", 1);
//				chromePref.put("download.prompt_for_download", false);
//				options.setExperimentalOption("prefs", chromePref);
//				options.setExperimentalOption("userAutomationExtension", false);
//				options.addArguments("--ignore-certification-errors");
//				options.addArguments("--remote-allow-origins=*");
				Pageset.set(page);
//				driverset.get().manage().window().maximize();
//				driverset.get().manage().deleteAllCookies();
//				driverset.get().manage().timeouts().implicitlyWait(15,TimeUnit.SECONDS);
				ExtentManager.registerDriver(Pageset.get());
			}else if (strBrowser.equalsIgnoreCase("edge")) {
//				EdgeOptions options= new EdgeOptions();
//				HashMap<String,Object> edgepref= new HashMap<String, Object>();
//				//edgepref.put("profile.default_content_setting.popups", 0);
//			//	edgepref.put("profile.content_setting.exception.automatic_downloads.*.setting", 1);
//				edgepref.put("download.prompt_for_download", false);
//				//options.setExperimentalOption("prefs", edgepref);
//			//	options.setExperimentalOption("userAutomationExtension", false);
//				driverset.set(new EdgeDriver(options));
//				driverset.get().manage().window().maximize();
//				driverset.get().manage().deleteAllCookies();
//				driverset.get().manage().timeouts().implicitlyWait(15,TimeUnit.SECONDS);
//				ExtentManager.registerDriver(driverset.get());
			} else {
				throw new RuntimeException("please provide correct browser name!");
			}
				
			
		}catch(Exception e) {
			e.printStackTrace();
		}
	}

	@BeforeMethod(alwaysRun= true)
	@Parameters("browser")
	public void startTest(@Optional("notdefined") String xmlBrowser,Method method) {
		strBrowser= !xmlBrowser.equals("notdefined")? xmlBrowser: readConfig.getPropData("browser");
		String testName= method.getName();
		System.out.println("\n "+ testName+ " : Started");
		ExtentManager.startTest(testName);
		
		try {
			setUp();
			switch(readConfig.getPropData("environment")) {
			
			case "QA":{
				Pageset.get().navigate(readConfig.getPropData("QAURL"));
				reportLog(Status.INFO,"QA environment URL { "+Pageset.get().url()+" } lauch and displayed in "+strBrowser+" browser", true);
			break;
			}
			case "DEV":{
				Pageset.get().navigate(readConfig.getPropData("DEVURL"));
				reportLog(Status.INFO,"DEV environment URL { "+Pageset.get().url()+" } lauch and displayed in "+strBrowser+" browser", false);
			break;
			}
			case "UAT":{
				Pageset.get().navigate(readConfig.getPropData("UATURL"));
				reportLog(Status.INFO,"UAT environment URL { "+Pageset.get().url()+" } lauch and displayed in "+strBrowser+" browser", false);
			break;
			}
			default:{
				reportLog(Status.FAIL,"environment url not defined",true);
			}
			
			
			
			}
		}catch(Exception e) {
			e.printStackTrace();
		}
		
	}
	
	@AfterMethod(alwaysRun= true)
	public void getResult(ITestResult result) {
		try {
			
			
			if(result.getStatus()==ITestResult.SUCCESS) {
				ExtentManager.getTest().pass(MarkupHelper.createLabel(result.getName()+" PASSED", ExtentColor.GREEN));
			}
			else if(result.getStatus()==ITestResult.FAILURE) {
				ExtentManager.getTest().fail(MarkupHelper.createLabel(result.getName()+ " FAILED", ExtentColor.RED));
				ExtentManager.getTest().log(Status.FAIL, result.getThrowable(), MediaEntityBuilder.createScreenCaptureFromBase64String(Common.getBase64imgSrcShot(Pageset.get())).build());
			System.out.println(result.getName() +" : FAILED");
			}
			else if(result.getStatus()==ITestResult.SKIP) {
				ExtentManager.getTest().skip(MarkupHelper.createLabel(result.getTestName()+" SKIPPED", ExtentColor.BLUE));
				System.out.println(result.getName() +" : SKIPPED");
			}
			
			ExtentManager.endTest();
			
			if(readConfig.getPropData("MULTI_SESSION").equals("true")) {
				System.out.println("Multi Session true...");
			}else {
				Pageset.get().close();
				browserSet.get().close();
				playwrightSet.get().close();
				
				Pageset.remove();
				browserSet.remove();
				playwrightSet.remove();
			}
			
			
			
		}catch(Exception e) {
			
		}
		
	}
	
	
	protected void reportLog(Status status, String message, boolean captureScreenshot) {
		
		if(captureScreenshot) {
			try {
				if(status == Status.FAIL) {
					Assert.fail(message);
				}else {
					ExtentManager.getTest().log(status, message, MediaEntityBuilder.createScreenCaptureFromBase64String(Common.getBase64imgSrcShot(Pageset.get())).build());
					
				}
				
				
			}catch(Exception e) {
				e.printStackTrace();
			}
			
		}else {
			ExtentManager.getTest().log(status, message);
		}
		
	}
	
	@DataProvider(name="testData")
	public Object[][] getTestCaseData(Method method){
		
		String testClassName= method.getDeclaringClass().getSimpleName();
		String filePath= System.getProperty("user.dir")+ "//testData//"+ testClassName+".xlsx";
		String sheetName= testClassName;
		String testCaseName= method.getName();
		Map<String,String> dataMap= Common.getExcelDataByTestCase(filePath, sheetName, testCaseName);
		
		return new Object[][] {{dataMap}};
		
	}
	
	
	
}
