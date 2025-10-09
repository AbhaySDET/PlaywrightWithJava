package tests;

import java.util.Map;

import org.testng.annotations.Test;

import pages.HomePage;
import utility.BaseTest;

public class Test1 extends BaseTest{
	
	HomePage hp;
	
public void initialize()   {
	hp= new HomePage();
}
	
	@Test(dataProvider = "testData")
	public void verifySearchFunctionality(Map<String,String>testdata) {
		
		initialize();
		hp.enterTextinSearchField(testdata.get("SearchTextBox_Value"));
		//hp.clickOnSearchButton();
	}

}
