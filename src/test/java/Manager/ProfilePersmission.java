package Manager;

import java.io.IOException;
import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import CommonUtil.ExcelUtil;
import CommonUtil.JavaUtil;
import CommonUtil.PropertyFileUtil;
import CommonUtil.WebDriverUtil;
import CommonUtil.baseClass_M;
import ObjectRepository_POM.Manager;
import ObjectRepository_POM.loginPage;
import ObjectRepository_POM.logoutPage;

public class ProfilePersmission extends baseClass_M{

	WebDriverUtil wdu=new WebDriverUtil();
	PropertyFileUtil pfu=new PropertyFileUtil();
	ExcelUtil eu=new ExcelUtil();
	JavaUtil ju = new JavaUtil();

	public WebDriver sdriver;
	
	@Test(enabled = true)
	public void sentProfilePermission() throws IOException, InterruptedException {
		
		// TODO Auto-generated constructor stub
		String USERNAME_m=pfu.getDataFromPropertyFile("not_usernameM");
		String PASSWORD_m=pfu.getDataFromPropertyFile("not_passwordM");				
		String URL_m=pfu.getDataFromPropertyFile("not_urlM");
		SoftAssert softAssert = new SoftAssert();
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
				
				
		Thread.sleep(2000);
		Manager manager=new Manager(driver);
		manager.managerPage(driver);
				
				Thread.sleep(2000);
				String LoginPageUrl=driver.getCurrentUrl();
				System.out.println(LoginPageUrl);
				
				//login
				loginPage lp = new loginPage(driver);
				lp.login(USERNAME_m, PASSWORD_m);

				//6-12-24 updated
				Thread.sleep(2000);
				String homePageUrl_m = driver.getCurrentUrl();
				System.out.println(homePageUrl_m);
				
						
				if (homePageUrl_m.equals(LoginPageUrl)) {
					System.out.println("login failed");
					WebElement error = driver.findElement(By.className("loginpage-error"));
					if (error.isDisplayed()) {
						System.out.println(error.getText());
					}
					//Assert.fail("Invalid login details");
				} else if(homePageUrl_m.equals(URL_m)) {
					System.out.println("login successfull");
					
					Manager m=new Manager(driver);
					wait.until(ExpectedConditions.visibilityOf(m.getManagerSection()));
					m.getManagerSection().click();
					m.getSentProfile().click();
					
					
					WebElement rows = driver.findElement(By.xpath("//table[@class=\"attendance-table\"]/tbody/tr[2]"));
					if (rows.isDisplayed()) {
						System.out.println("rows present");
						
						driver.findElement(By.xpath("//button[text()=\"Permission Recruiter\"]")).click();
						
						//driver.findElement(By.xpath("//div[text()=\"Send Clients Permission To Recruiter\"]"));
						wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[text()=\"Send Clients Permission To Recruiter\"]")));
						
						// Get all job rows
						List<WebElement> jobRows = driver.findElements(By.xpath("//tr[@class='attendancerows']"));
						int totalRows = jobRows.size();
						System.out.println("Number of job IDs present: " + totalRows);

						// Find all checkboxes
						List<WebElement> checkboxes = driver.findElements(By.xpath("//td[@class='tabledata']/input"));

						int selectedCount = 0;
						boolean anyEnabled = false;
						
						for (int i = 0; i < checkboxes.size() && selectedCount < 2; i++) {
						    WebElement checkbox = checkboxes.get(i);
						    
						    // Check if the checkbox is enabled and not already selected
						    if (checkbox.isEnabled()) {
						    	anyEnabled = true;
						        if (!checkbox.isSelected()) {
						            checkbox.click();
						            selectedCount++;
						            System.out.println("Selected checkbox at row " + (i + 1));
						        } else {
						            System.out.println("Row " + (i + 1) + ": Already shared (checkbox already selected)");
						        }
						    } else {
						        System.out.println("Row " + (i + 1) + ": Checkbox is disabled");
						    }
						}
						
						if (!anyEnabled) {
						    driver.findElement(By.xpath("//span[text()=\"Cancel\"][1]")).click();
						    
						    
						    System.out.println("All checkboxes are disabled. Cancel button clicked.");
						    
						    
						    
						}
						
						if(selectedCount!=0) {
							//click on give permission
							driver.findElement(By.xpath("//span[text()=\"Give Permission !\"]")).click();
							
							WebElement teamleader = driver.findElement(By.id("classforamit"));
							wait.until(ExpectedConditions.visibilityOf(teamleader));
							//if recruiter page is displayed 
							if (teamleader.isDisplayed()) {
								//select first team leader
								driver.findElement(By.xpath("//div[@id=\"classforamit\"]//ul/li[1]//*[name()='svg']")).click();
								
								//select first recruiter
								Thread.sleep(1000);
								WebElement recruiter=driver.findElement(By.xpath("//div[@id=\"classforamit\"]//ul/li[1]//input"));
								wait.until(ExpectedConditions.visibilityOf(recruiter));
								recruiter.click();
								
								//click OK
								driver.findElement(By.xpath("//span[text()=\"OK\"]")).click();
								System.out.println("click on OK");
							} else {
								System.out.println("no teamleader displayed");
								
							}
							
						}
						
						
						
					}else {
						System.out.println("No Rows are present");
					}
					
					Thread.sleep(2000);
					m.getManagerSection().click();
					
					Thread.sleep(1000);
					logoutPage lo=new logoutPage(driver);
					lo.logout(driver, "Yes");
				}
	}
}
