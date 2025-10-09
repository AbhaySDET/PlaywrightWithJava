package utility;

import java.io.FileInputStream;
import java.util.Properties;

public class ReadConfig {
	Properties properties;

	String path = ".//src//test//resources//config.properties";

	public ReadConfig() {
		try {
			properties = new Properties();
			FileInputStream fis = new FileInputStream(path);
			properties.load(fis);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	
	public String getPropData(String key) {
		
		String value= properties.getProperty(key);
		
		if(value!=null) {
		return value;
		}
		else {
			throw new RuntimeException(key+" not found in property file Path:-"+path);
		}
	}
}
