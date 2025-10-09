package utility;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.microsoft.playwright.Page;

public class ExtentManager {
	
private static ExtentReports extent;
public static ThreadLocal<ExtentTest> test= new ThreadLocal<>();
private static Map<Long,Page> PageMap= new HashMap<>();


//initialize the extent report

public static ExtentReports getReporter() {
	if(extent==null) {
		ReadConfig readConfig= new ReadConfig();
		String exeTime= new SimpleDateFormat("yyyyMMMdd_HH_MM_SS").format(new Date());
		String dateName= new SimpleDateFormat("dd_MMM_yyyy").format(new Date());
		String reportPath= System.getProperty("user.dir")+"//test-Result//"+dateName+"_Report"+"//ExtentReport_"+exeTime+".html";
		ExtentSparkReporter spark= new ExtentSparkReporter(reportPath);
		spark.config().setReportName("Automation Test Report");
		spark.config().setDocumentTitle("My app Test Report");
		spark.config().setTheme(Theme.DARK);
		extent= new ExtentReports();
		extent.attachReporter(spark);
		// adding system information
		extent.setSystemInfo("OS", System.getProperty("os.name"));
		extent.setSystemInfo("user name", System.getProperty("user.name"));
		extent.setSystemInfo("environment", readConfig.getPropData("environment"));
	}
	
	return extent;
}

//start the test

public static ExtentTest startTest(String testName) {
	ExtentTest extentTest= getReporter().createTest(testName);
	test.set(extentTest);
	return extentTest;
}
//end a test
public static void endTest() {
	getReporter().flush();
}
//get current thread test
public static ExtentTest getTest() {
	return test.get();
}
//method to the get the name of current test
public static String getTestName() {
	ExtentTest currentTest= getTest();
	if(currentTest!=null) {
		return currentTest.getModel().getName();
	}else {
		return "currently no test active for this thread";
	}
}
//log a step
public static void logStep() {
	
	
}
//register webdriver for current thread
public static void registerDriver(Page page) {
	PageMap.put(Thread.currentThread().getId(),page);
}

}
