package CommonUtil;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

public class listenerImplementation implements ITestListener {
	
	ExtentReports reports = new ExtentReports();
	JavaUtil ju=new JavaUtil();
	WebDriverUtil wdu = new WebDriverUtil();

	//	ExtentTest test;
	public static ThreadLocal<ExtentTest> test = new ThreadLocal<>();
	private String currentReportPath = null;

	@Override
	public void onTestStart(ITestResult result) {
		// TODO Auto-generated method stub
		String methodName = result.getMethod().getMethodName();
		Reporter.log(methodName + "TestScript Execution is Started :", true);
		
//		test = reports.createTest(methodName);
		test.set(reports.createTest(methodName));
	}

	@Override
	public void onTestSuccess(ITestResult result) {
		// TODO Auto-generated method stub
		String methodname = result.getMethod().getMethodName();
		
//		test.log(Status.PASS, "TestScript Execution is Passed");
		test.get().log(Status.PASS, "TestScript Execution is Passed");
		
		
	}

	@Override
	public void onTestFailure(ITestResult result) {
		// TODO Auto-generated method stub
		String message = result.getThrowable().toString();
		String methodname = result.getMethod().getMethodName();
		Reporter.log(methodname + "TestScript Execution is Failure :" + message, true);
		
//		test.log(Status.FAIL, "TestScript Execution is Failed");
		test.get().log(Status.FAIL, "TestScript Execution is Failed");
		
        System.err.println("Test failed: " + result.getName());
        System.err.println("Error: " + result.getThrowable().getMessage());

		try {
			String path=wdu.ScreenShot(baseClass.sdriver, "Recruiter_failReport");
			
//			test.addScreenCaptureFromPath(path);
			test.get().addScreenCaptureFromPath(path);
			
		} catch (Exception e) {
			
			e.printStackTrace();
		}
	}

	@Override
	public void onTestSkipped(ITestResult result) {
		// TODO Auto-generated method stub
		String methodName = result.getMethod().getMethodName();
		Reporter.log(methodName + "TestScript execution is skipped", true);
		test.get().log(Status.SKIP, "TestScript execution is skipped");
	}

	@Override
	public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
		// TODO Auto-generated method stub
		Reporter.log("TestScript execution is started", true);
	}

	@Override
	public void onTestFailedWithTimeout(ITestResult result) {
		// TODO Auto-generated method stub
		Reporter.log("TestScript execution is started", true);
		System.out.println("time out");
	}

	@Override
	public void onStart(ITestContext context) {
		// TODO Auto-generated method stub
		JavaUtil ju = new JavaUtil();
		Reporter.log(" execution is started", true);

		// use extentsparkReporter class just to configure extent report
		String reportFileName ="./extentreport/report"+ ju.getRandomNumber()+ ".html";
		currentReportPath = reportFileName;
		
		ExtentSparkReporter reporter = new ExtentSparkReporter(reportFileName);
		reporter.config().setDocumentTitle("Recruiter's Gear");
		reporter.config().setTheme(Theme.DARK);
		reporter.config().setReportName("ADD CANDIDATE");

		// use extentReporter class to generate extend report
		reports = new ExtentReports();
		reports.attachReporter(reporter);
		reports.setSystemInfo("OS", "Window 10");
		reports.setSystemInfo("Browser", "Chrome");
		reports.setSystemInfo("Chromeversion", "120");
		reports.setSystemInfo("Author", "Ameet Singh");
	}

	@Override
	public void onFinish(ITestContext context) {
		// TODO Auto-generated method stub
		if (test.get() != null) {
	        test.get().log(Status.PASS, "TestScript execution is success");
	    }
	    reports.flush();
	    
	    if (currentReportPath != null) {
	        PDFReportGenerator pdfGen = new PDFReportGenerator();
	        String pdfPath = pdfGen.convertHTMLtoPDF(currentReportPath);
	        
	        if (pdfPath != null) {
	            System.out.println("\n" + "=".repeat(60));
	            System.out.println("📄 CLIENT REPORT READY");
	            System.out.println("=".repeat(60));
	            System.out.println("HTML Report: " + currentReportPath);
	            System.out.println("PDF Report:  " + pdfPath);
	            System.out.println("=".repeat(60));
	        }
	    }
	}
//.........................................................................................................
	
	public void logAccuracyToReport(AccuracyResult result,
            int initialCount,
            int finalCount,
            int rowsAdded) {
		
		ExtentTest extentTest = test.get();
        if (extentTest == null) {
            System.err.println("❌ ERROR: ExtentTest is null. Cannot log accuracy report.");
            return;
        }
		
// Build HTML table
String table =
"<table style='border-collapse:collapse; width:60%;"
+ "font-family:Arial; font-size:14px;'>"

// Table header
+ "<tr style='background-color:#2e86c1; color:white;'>"
+ "<th style='padding:10px; border:1px solid #ccc;'>Metric</th>"
+ "<th style='padding:10px; border:1px solid #ccc;'>Value</th>"
+ "</tr>"

// Initial count
+ "<tr style='background-color:#f2f3f4;'>"
+ "<td style='padding:8px; border:1px solid #ccc;'>📁 Initial Candidates</td>"
+ "<td style='padding:8px; border:1px solid #ccc; color=black'>" + initialCount + "</td>"
+ "</tr>"

// After upload count
+ "<tr>"
+ "<td style='padding:8px; border:1px solid #ccc;'>📤 After Upload</td>"
+ "<td style='padding:8px; border:1px solid #ccc;'>" + finalCount + "</td>"
+ "</tr>"

// Rows added
+ "<tr style='background-color:#f2f3f4;'>"
+ "<td style='padding:8px; border:1px solid #ccc;'>➕ Rows Added</td>"
+ "<td style='padding:8px; border:1px solid #ccc; color=black'>" + rowsAdded + "</td>"
+ "</tr>"

// Total in Excel
+ "<tr>"
+ "<td style='padding:8px; border:1px solid #ccc;'>📋 Total Excel Candidates</td>"
+ "<td style='padding:8px; border:1px solid #ccc;'>" + result.getTotal() + "</td>"
+ "</tr>"

// Found in UI
+ "<tr style='background-color:#f2f3f4;'>"
+ "<td style='padding:8px; border:1px solid #ccc;'>✅ Found in UI</td>"
+ "<td style='padding:8px; border:1px solid #ccc; color=black'>" + result.getMatchedRows() + "</td>"
+ "</tr>"

// Not found
+ "<tr>"
+ "<td style='padding:8px; border:1px solid #ccc;'>❌ Not Found in UI</td>"
+ "<td style='padding:8px; border:1px solid #ccc;'>" + result.getNotFoundCount() + "</td>"
+ "</tr>"

// Phone accuracy
+ "<tr style='background-color:#f2f3f4;'>"
+ "<td style='padding:8px; border:1px solid #ccc;'>📞 Phone Accuracy</td>"
+ "<td style='padding:8px; border:1px solid #ccc; font-weight:bold; color:"
+ getAccuracyColor(result.getPhoneAccuracy()) + ";'>"
+ String.format("%.2f", result.getPhoneAccuracy()) + "%</td>"
+ "</tr>"

// Name accuracy
+ "<tr>"
+ "<td style='padding:8px; border:1px solid #ccc;'>👤 Name Accuracy</td>"
+ "<td style='padding:8px; border:1px solid #ccc; font-weight:bold; color:"
+ getAccuracyColor(result.getNameAccuracy()) + ";'>"
+ String.format("%.2f", result.getNameAccuracy()) + "%</td>"
+ "</tr>"

// Email accuracy — only if column exists
+ (result.hasEmailColumn()
? "<tr style='background-color:#f2f3f4;'>"
+ "<td style='padding:8px; border:1px solid #ccc;'>📧 Email Accuracy</td>"
+ "<td style='padding:8px; border:1px solid #ccc; font-weight:bold; color:"
+ getAccuracyColor(result.getEmailAccuracy()) + ";'>"
+ String.format("%.2f", result.getEmailAccuracy()) + "%</td>"
+ "</tr>"
: "")

+ "</table>";

// Log table to report
extentTest.info("<b>📊 Upload Accuracy Report</b><br><br>" + table);

// Calculate overall accuracy
double overallAccuracy = result.hasEmailColumn()
? (result.getPhoneAccuracy() + result.getNameAccuracy() + result.getEmailAccuracy()) / 3
: (result.getPhoneAccuracy() + result.getNameAccuracy()) / 2;

// Pass or fail based on 90% threshold
if (overallAccuracy >= 90.0) {
    extentTest.pass("<b>✅ Upload Accuracy PASSED</b> — Overall: <b style='color:#1e8449; font-size:18px;'>"
        + String.format("%.2f", overallAccuracy) + "%</b>");
} else if (overallAccuracy >= 70.0) {
    extentTest.warning("<b>⚠️ Upload Accuracy WARNING</b> — Overall: <b style='color:#d68910; font-size:18px;'>"
        + String.format("%.2f", overallAccuracy) + "%</b>");
} else {
    extentTest.fail("<b>❌ Upload Accuracy FAILED</b> — Overall: <b style='color:#c0392b; font-size:18px;'>"
        + String.format("%.2f", overallAccuracy) + "%</b>");
}
}

// Color code: green / orange / red
private String getAccuracyColor(double accuracy) {
if (accuracy >= 90) return "#1e8449"; // Green
if (accuracy >= 70) return "#d68910"; // Orange
return "#c0392b";                     // Red
}

	



	
	

	

	
	

}
