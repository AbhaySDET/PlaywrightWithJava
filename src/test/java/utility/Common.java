package utility;

import java.io.File;
import java.io.FileInputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import com.microsoft.playwright.Page;

public class Common {

	public static String getBase64imgSrcShot(Page page) {
	byte[] screenshotBytes=	page.screenshot();
		String base64ScreenShot = Base64.getEncoder().encodeToString(screenshotBytes);
		return base64ScreenShot;
	}

	public static Map<String, String> getExcelDataByTestCase(String filePath, String sheetName, String testCaseName) {

		try {
			FileInputStream fis = new FileInputStream(new File(filePath));
			Workbook wb = null;
			wb = WorkbookFactory.create(fis);
			Sheet sheet = wb.getSheet(sheetName);
			Map<String, String> dataMap = new HashMap<>();
			// first row header
			Row headerRow = sheet.getRow(0);
			boolean isTestCaseFound = false;
			// iterate through the row to find the test case name
			for (int i = 1; i <= sheet.getLastRowNum(); i++) {
				Row row = sheet.getRow(i);
				String currentTestCaseName = row.getCell(0).toString();// testCase name should be in the first column
																		// name

				if (currentTestCaseName.equals(testCaseName)) {
					isTestCaseFound = true;
					for (int j = 0; j < row.getLastCellNum(); j++) {
						String key = headerRow.getCell(j).toString();
						String value = row.getCell(j).toString();

						dataMap.put(key, value);

					}
					break;
				} else {
					continue;
				}
			}
			if (isTestCaseFound == false) {
				throw new RuntimeException("test case not found");
			}
			fis.close();
			wb.close();
			return dataMap;

		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;

	}

}
