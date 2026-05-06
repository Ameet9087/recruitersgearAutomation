package teamLeader;

import java.io.IOException;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import CommonUtil.ExcelUtil;
import CommonUtil.JavaUtil;
import CommonUtil.PropertyFileUtil;
import CommonUtil.WebDriverUtil;
import CommonUtil.baseClass_TL;
import ObjectRepository_POM.TeamLeader;
import ObjectRepository_POM.TeamLeaderHomePage;
import ObjectRepository_POM.loginPage;
import ObjectRepository_POM.logoutPage;

public class SharedProfile extends baseClass_TL{
	
	
	
	WebDriverUtil wdu=new WebDriverUtil();
	PropertyFileUtil pfu=new PropertyFileUtil();
	ExcelUtil eu=new ExcelUtil();
	JavaUtil ju = new JavaUtil();
	


	@Test
	public void sentProfile() throws IOException, InterruptedException {
		
		// TODO Auto-generated constructor stub
				String USERNAME=pfu.getDataFromPropertyFile("not_usernameTL");
				String PASSWORD=pfu.getDataFromPropertyFile("not_passwordTL");
				String URL=pfu.getDataFromPropertyFile("not_urlTL");
				SoftAssert softAssert = new SoftAssert();
				TeamLeaderHomePage tl_hp=new TeamLeaderHomePage(driver);
				WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
				
				//updated;3-1-25
				Thread.sleep(2000);
				TeamLeader tl=new TeamLeader(driver);
				tl.teamLeaderPage(driver);
				
				Thread.sleep(2000);
				String LoginPageUrl=driver.getCurrentUrl();
				System.out.println(LoginPageUrl);
				
				//login
				loginPage lp = new loginPage(driver);
				lp.login(USERNAME, PASSWORD);

				//6-12-24 updated
				Thread.sleep(2000);
				String teamleadPageUrl=driver.getCurrentUrl();
				System.out.println(teamleadPageUrl);
				
						
				if (teamleadPageUrl.equals(LoginPageUrl)) {
					System.out.println("login failed");
					WebElement error = driver.findElement(By.className("loginpage-error"));
					if (error.isDisplayed()) {
						System.out.println(error.getText());
					}
					//Assert.fail("Invalid login details");
				} else if(teamleadPageUrl.equals(URL)) {
					System.out.println("login successfull");
					
					TeamLeaderHomePage hp=new TeamLeaderHomePage(driver);
					wait.until(ExpectedConditions.visibilityOf(hp.getFindCandidate())).click();
					
					wait.until(ExpectedConditions.visibilityOf(hp.getCallingTracker())).click();
					
					WebElement rows = driver.findElement(By.xpath("//table[@class=\"attendance-table\"]/tbody/tr[2]"));
					if (rows.isDisplayed()) {
						System.out.println("rows present to share");
						
						//click on share 
						driver.findElement(By.xpath("//button[text()=\"Share\"]")).click();
						
						WebElement row1 = driver.findElement(By.xpath("//table[@class=\"attendance-table\"]/tbody/tr[1]/td[1]/input"));
						//select candidate
						row1.click();
						
						//click on forward
						driver.findElement(By.xpath("//button[text()=\"Forward\"]")).click();
				
						
						WebElement user = driver.findElement(By.xpath("//li[@class=\"ant-list-item\"]/input"));
						wait.until(ExpectedConditions.visibilityOf(user));
						user.click();
						
						//click on share
						WebElement share = driver.findElement(By.xpath("//button[text()=\"Share\"]"));
						share.click();
						
						wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@class=\"ant-modal-content\"]")));	
						
						//click on OK of share button
						driver.findElement(By.xpath("//div[@class=\"ant-modal-content\"]/div[3]/button[2]")).click();
						
						
						
						
					} else {
						System.out.println("rows not present");
					}
					
					//click on find candidate
					wait.until(ExpectedConditions.visibilityOf(tl_hp.getFindCandidate())).click();
					
					//logout
					Thread.sleep(1000);
					logoutPage lo=new logoutPage(driver);
					lo.logout(driver, "Yes");
				}
	}
	
	
}
