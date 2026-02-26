package Practise.AppiumFramework;
import java.io.File;
import java.io.FileInputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.Properties;

import org.openqa.selenium.remote.DesiredCapabilities;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;


public class Base
{
//	public static void main(String[] args) throws Exception
	public static AndroidDriver Capabilities() throws Exception
	{
//		File fs = new File("C:\\Users\\rizwa\\eclipse-workspace\\AppiumProject\\target\\ApiDemos-debug.apk");
//		File fs1 = new File("C:\\Users\\rizwa\\eclipse-workspace\\AppiumProject\\target\\General-Store.apk");
//
//        UiAutomator2Options options = new UiAutomator2Options();
////        options.setDeviceName("33061JEGR15998");
//        options.setDeviceName("RahulEmulator");
//        options.setPlatformName("Android");
//        options.setAutomationName("UiAutomator2");
//        options.setApp(fs.getAbsolutePath());
//        options.setCapability("uiautomator2ServerLaunchTimeout", 60000);
//        options.setCapability("adbExecTimeout", 60000);
//     // ✅ Browser capability (Appium 3)
////        options.setCapability("browserName", "Chrome");
////        options.setCapability("appium:chromedriverAutodownload", true);
//       
//        
//        // 🔑 CRITICAL FIX
////        options.setAppPackage("com.google.android.apps.nexuslauncher");
////        options.setAppActivity("com.google.android.apps.nexuslauncher.NexusLauncherActivity");
////        
////        options.setNewCommandTimeout(Duration.ofSeconds(3600));
//
//     // Create AndroidDriver
//        AndroidDriver driver =
//                new AndroidDriver(new URL("http://127.0.0.1:4723"), options);
//        
//        ScrollingDemo sd = new ScrollingDemo(driver);
//
//        return driver;
		
		   // Load properties file
	    Properties prop = new Properties();
	    String projectPath = System.getProperty("user.dir");

	    FileInputStream fis = new FileInputStream(
	            projectPath + File.separator + "src"
	            + File.separator + "main"
	            + File.separator + "resources"
	            + File.separator + "Global.properties");


	    prop.load(fis);

	    // Read values from properties
	    String deviceName = prop.getProperty("deviceName");
	    String apkName = prop.getProperty("apk");

	    // Build APK path dynamically
	    File apkFile = new File(projectPath
	            + File.separator + "target"
	            + File.separator + apkName);

	    // Set Appium options
	    UiAutomator2Options options = new UiAutomator2Options();
	    options.setDeviceName(deviceName);
	    options.setApp(apkFile.getAbsolutePath());

	    AndroidDriver driver = new AndroidDriver(options);

	    return driver;
	}
}