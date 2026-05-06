package CommonUtil;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import ObjectRepository_POM.DataBase;


public class ExcelUtil {
		///////////////////////////////////////////////////////////////////////////////
	public WebDriver driver;
    public static WebDriver sdriver;
		    
		    // Method to get cell value as string from an Excel sheet
		    public String getDataFromExcel(String excelFilePath, String sheetName, int rowNum, int colNum) {
		        String cellData = "";

		        try (FileInputStream fis = new FileInputStream(excelFilePath);
		             Workbook workbook = new XSSFWorkbook(fis)) {

		            Sheet sheet = workbook.getSheet(sheetName);
		            if (sheet == null) {
		                throw new IllegalArgumentException("Sheet " + sheetName + " does not exist.");
		            }

		            Row row = sheet.getRow(rowNum);
		            if (row == null) {
		                throw new IllegalArgumentException("Row " + rowNum + " does not exist.");
		            }

		            Cell cell = row.getCell(colNum);
		            if (cell != null) {
		                switch (cell.getCellType()) {
		                    case STRING:
		                        cellData = cell.getStringCellValue();
		                        break;
		                    case NUMERIC:
		                    	if (DateUtil.isCellDateFormatted(cell)) {
		                            // Format the date if the cell contains a date
		                            Date date = cell.getDateCellValue();
		                           // SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		                            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		                            
		                            cellData = dateFormat.format(date);
		                        } else {
		                            // Handle as a regular numeric value
		                            cellData = String.valueOf(cell.getNumericCellValue());
		                        }
		                  
		                        break;
		                    case BOOLEAN:
		                        cellData = String.valueOf(cell.getBooleanCellValue());
		                        break;
		                    case FORMULA:
		                        cellData = cell.getCellFormula();
		                        break;
		                    
		                    default:
		                        cellData = "";
		                        break;
		                }
		            } else {
		                throw new IllegalArgumentException("Cell at row " + rowNum + " and column " + colNum + " does not exist.");
		            }

		        } catch (IOException e) {
		            e.printStackTrace();
		        }

		        return cellData;
		    }
		////////////////////////////////////////////////////////////////////////////////
		    public String writeDataInExcel(String SheetName,int rowNumber,int cellNum,String data) throws IOException {
		    	
//		    	File file=new File("src\\test\\resources\\Excel.xlsx");
//		    	FileInputStream fis=new FileInputStream(file);
//		    	XSSFWorkbook wb=new XSSFWorkbook(fis);
//		    	XSSFSheet sheet=wb.getSheet("shortlisted");
//		    	XSSFRow row=sheet.createRow(RowNumber);
//		    	row.createCell(CellNum).setCellValue(data);
//		    	
//		    	FileOutputStream fos=new FileOutputStream("src\\test\\resources\\Excel.xlsx");
//		    	wb.write(fos);
//		    	wb.close();
//		    	return data;
		    	
		    	 File file = new File("src\\test\\resources\\Excel.xlsx");
		         Workbook workbook;

		         // Try-with-resources for automatic resource management
		         try (FileInputStream fis = new FileInputStream(file)) {
		             workbook = new XSSFWorkbook(fis);
		         }

		         Sheet sheet = workbook.getSheet(SheetName);
		         if (sheet == null) {
		             sheet = workbook.createSheet(SheetName); // Create sheet if it doesn't exist
		         }

		         Row row = sheet.getRow(rowNumber);
		         if (row == null) {
		             row = sheet.createRow(rowNumber); // Create a new row if it doesn't exist
		         }

		         // Create or update the cell
		         Cell cell = row.createCell(cellNum, CellType.STRING);
		         cell.setCellValue(data);

		         // Write back to the Excel file
		         try (FileOutputStream fos = new FileOutputStream(file)) {
		             workbook.write(fos);
		         } catch (IOException e) {
		             System.err.println("Error writing to Excel file: " + e.getMessage());
		             throw e; // Rethrow the exception for higher-level handling
		         } finally {
		             workbook.close(); // Ensure the workbook is closed properly
		         }

		         return data;
		    }
		    
		    //read data from external excel sheet 
		    public static int countRowsInExcel(String filePath, String sheetName) {
		        int rowCount = 0;

		        try (FileInputStream fis = new FileInputStream(new File(filePath))) {
		            // Create a workbook instance from the Excel file
		            Workbook workbook = new XSSFWorkbook(fis);
		            
		            // Get the sheet by its name
		            Sheet sheet = workbook.getSheet(sheetName);
		            
		            if (sheet != null) {
		                // Get the number of rows (this counts the rows with content)
		                rowCount = sheet.getPhysicalNumberOfRows();
		                
		                // Optionally, you can also count rows even if they're blank
		                // rowCount = sheet.getLastRowNum() + 1;
		            }

		            workbook.close();
		        } catch (IOException e) {
		            e.printStackTrace();
		        }

		        return rowCount;
		    }
		    
		    
		    //........................................................................................

		    public String createUniqueExcelCopy(String originalPath) throws IOException {

		        File original = new File(originalPath);

		        String newPath = original.getParent()
		                + File.separator
		                + "Calling_Tracker_"
		                + System.currentTimeMillis()
		                + ".xlsx";

		        Files.copy(original.toPath(), Paths.get(newPath),
		                StandardCopyOption.REPLACE_EXISTING);

		        return newPath;
		    }

		    
		    private String getCellValue(Row row, int cellIndex) {

		        if (row == null) return "";

		        Cell cell = row.getCell(cellIndex, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);

		        if (cell == null) return "";

		        switch (cell.getCellType()) {

		            case STRING:
		                return cell.getStringCellValue().trim();

		            case NUMERIC:
		                return String.valueOf((long) cell.getNumericCellValue()); 

		            case BOOLEAN:
		                return String.valueOf(cell.getBooleanCellValue());

		            case FORMULA:
		                return cell.getCellFormula();

		            default:
		                return "";
		        }
		    }

//		    public int getRowCount(String excelFilePath, String sheetName) throws IOException {
//		        FileInputStream fis = new FileInputStream(excelFilePath);
//		        Workbook wb = new XSSFWorkbook(fis);
//		        int rows = wb.getSheet(sheetName).getLastRowNum();
//		        wb.close();
//		        return rows;	
//		    }
		    
		    private int resolveHeaderIndex(Map<String, Integer> headerMap, String... aliases) {

		        for (String alias : aliases) {
		            String key = alias.toLowerCase();
		            if (headerMap.containsKey(key)) {
		                return headerMap.get(key);
		            }
		        }
		        throw new IllegalArgumentException(
		        	    "None of the headers found: " + String.join(", ", aliases)

		        	);
		    }

		    private Map<String, Integer> getHeaderIndexMap(Sheet sheet) {

		        Map<String, Integer> headerMap = new HashMap<>();

		        Row headerRow = sheet.getRow(0);
		        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
		            Cell cell = headerRow.getCell(i);
		            if (cell != null) {
		                headerMap.put(cell.getStringCellValue().trim().toLowerCase(), i);
		            }
		        }
		        return headerMap;
		    }
		    private String normalizePhone(String phone) {
		        if (phone == null) return "";
		        return phone.replaceAll("[^0-9]", "");
		    }

		    
		    public AccuracyResult calculateUploadAccuracyPercentage(WebDriver driver, String excelPath)
		            throws IOException, InterruptedException {

		    	DataBase db=new DataBase(driver);
		        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		     // ===== WAIT FOR UPLOAD TO COMPLETE FIRST =====
		        wait.until(ExpectedConditions.visibilityOfElementLocated(
		            By.cssSelector("table.attendance-table")
		        ));
		        
		        // Add a small wait to ensure data is fully loaded
		        try {
		            Thread.sleep(2000);
		        } catch (InterruptedException e) {
		            e.printStackTrace();
		        }
		        
		        Map<String, ExcelCandidate> excelData = new HashMap<>();

		        FileInputStream fis = new FileInputStream(excelPath);
		        Workbook wb = WorkbookFactory.create(fis);
		        Sheet sheet = wb.getSheetAt(0);

		        Map<String, Integer> headerMap = getHeaderIndexMap(sheet);

		        int nameCol;
		        int phoneCol;
		        Integer emailCol = null;
		        boolean hasEmailColumn = false;

		        try {
		            nameCol = resolveHeaderIndex(
		                headerMap,
		                "name", "candidate name", "candidate's name", "full name"
		            );
		        } catch (IllegalArgumentException e) {
		            Assert.fail("❌ Name column not found in Excel", e);
		            return null;
		        }

		        try {
		            phoneCol = resolveHeaderIndex(
		                headerMap,
		                "phone", "mobile", "mobile number", "contact", "contact no", "contact number"
		            );
		        } catch (IllegalArgumentException e) {
		            Assert.fail("❌ Phone column not found in Excel", e);
		            return null;
		        }
		      
		        try {
		            emailCol = resolveHeaderIndex(
		                headerMap,
		                "email", "email id", "mail","Candidate Email"
		            );
		            hasEmailColumn = true; 
		            System.out.println("✅ Email column found in Excel");
		        } catch (IllegalArgumentException e) {
		            System.out.println("⚠ Email column not found – skipping email accuracy");
		        }


		        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
		            Row row = sheet.getRow(i);

		            String name  = getCellValue(row, nameCol);
		            String phone = normalizePhone(getCellValue(row, phoneCol));
//		            String email = getCellValue(row, emailCol);
		            String email = hasEmailColumn ? getCellValue(row, emailCol) : "";
		            
		            System.out.println(
		            	    "ROW " + i +
		            	    " | Name=" + name +
		            	    " | Phone=" + phone +
		            	    (hasEmailColumn ? " | Email=" + email : "")
		            	);

		            if (phone.isEmpty()) continue;

		            excelData.put(phone, new ExcelCandidate(name, phone, email));
		        }
		        System.out.println("📋 Total candidates in Excel: " + excelData.size());
		        wb.close();
		        
		      //click on view 
				Thread.sleep(2000);
				db.dbDropdown2(driver);
		        
		        By searchFieldLocator = By.xpath("//input[@class=\"search-input\"]");
		        
		        WebElement searchField;
		        try {
		            searchField = wait.until(ExpectedConditions.presenceOfElementLocated(searchFieldLocator));
		            System.out.println("✅ Search field found");
		        }catch (Exception e) {
		        	System.out.println("❌ Search field not found. Please update the locator.");
		            Assert.fail("Search field not found", e);
		            return null;
				}
		        

//		        wait.until(ExpectedConditions.visibilityOfElementLocated(
//		            By.cssSelector("table.attendance-table")
//		        ));
//
//		        List<WebElement> rows = driver.findElements(
//		            By.xpath("//table[@class='attendance-table']/tbody/tr")
//		        );

		        int nameCorrect = 0, phoneCorrect = 0, emailCorrect = 0;
		        int total = excelData.size();
		        int matchedRows = 0;
		        int notFoundCount = 0;
		        
		        System.out.println("Starting individual searches...");
		        
		        for (Map.Entry<String, ExcelCandidate> entry : excelData.entrySet()) {
		        	 ExcelCandidate excel = entry.getValue();
		             String searchTerm = excel.getEmail(); // Search by phone
		             
		             System.out.println("Searching for: " + excel.getEmail() + " searchTerm " + searchTerm);
		             
		             try {
		                 // Clear search field
		                 searchField.clear();
		                 Thread.sleep(300);
		                 
		                 // Enter search term
		                 searchField.sendKeys(searchTerm);
		                 Thread.sleep(1000); // Wait for search results to filter
		                 
		                 // Try to find the row in the table
		                 List<WebElement> rows = driver.findElements(
		                 By.xpath("//table[@class='attendance-table']/tbody/tr"));
		                 
		                 if (rows.isEmpty() || rows.get(0).getText().contains("No data available")) {
		                     System.out.println("❌ Not found in UI");
		                     notFoundCount++;
		                     continue;
		                 }
		                 
		                 System.out.println("HELLO AT STAGE 1");
		                 //Assuming search returns only one result or we take the first match
		                 WebElement row = rows.get(0);
		                 
		        	String uiName  = row.findElement(By.xpath("./td[3]")).getText().trim();
		        	String uiEmail = hasEmailColumn ? row.findElement(By.xpath("./td[4]")).getText().trim():"";
		        	String uiPhone = normalizePhone(row.findElement(By.xpath("./td[5]")).getText().trim());
		        	
		            
		            System.out.println("UI ROW | Name=" + uiName + " | Phone=" + uiPhone + 
	                          (hasEmailColumn ? " | Email=" + uiEmail : ""));
		        	
		            matchedRows++;
		            System.out.println("EXCEL DATA:"+excel.getPhone()+"......."+excel.getName()+"......."+excel.getEmail());
		            
		            // Validate Phone
		            if (excel.getPhone().equals(uiPhone)) {
		                phoneCorrect++;
		                System.out.println("  ✅ Phone match");
		            } else {
		                System.out.println("  ❌ Phone mismatch: Excel=" + excel.getPhone() + " UI=" + uiPhone);
		            }
		            
		            // Validate Name
		            if (excel.getName().equalsIgnoreCase(uiName)) {
		                nameCorrect++;
		                System.out.println("  ✅ Name match");
		            } else {
		                System.out.println("  ❌ Name mismatch: Excel='" + excel.getName() + "' UI='" + uiName + "'");
		            }
		            
		            // Validate Email (if column exists)
		            if (hasEmailColumn) {
		                if (excel.getEmail().equalsIgnoreCase(uiEmail)) {
		                	System.out.println("email found"+emailCorrect);
		                    emailCorrect++;
		                    System.out.println("  ✅ Email match");
		                } else {
		                    System.out.println("  ❌ Email mismatch: Excel='" + excel.getEmail() + "' UI='" + uiEmail + "'");
		                }
		            }
		            
		            System.out.println(); // Blank line for readability
		            
		        } catch (Exception e) {
		            System.out.println("  ⚠ Error searching for " + excel.getEmail() + ": " + e.getMessage());
		        	}

		        }
		        
		        // Clear search field at the end
		        try {
		            searchField.clear();
		        } catch (Exception e) {
		            // Ignore
		        }

		        System.out.println("\n" + "=".repeat(50));
		        System.out.println("📊 ACCURACY REPORT");
		        System.out.println("=".repeat(50));
		        System.out.println("Total Excel candidates    : " + total);
		        System.out.println("Found in UI               : " + matchedRows);
		        System.out.println("Not found in UI           : " + notFoundCount);
		        System.out.println("-".repeat(50));
		        System.out.println("Phone Accuracy (%)        : " + String.format("%.2f", phoneCorrect * 100.0 / total));
		        System.out.println("Name Accuracy (%)         : " + String.format("%.2f", nameCorrect * 100.0 / total));
		        
		        if (hasEmailColumn) {
		            System.out.println("Email Accuracy (%)        : " + String.format("%.2f", emailCorrect * 100.0 / total));
		        }
		        System.out.println("=".repeat(50));
		        
		        
		        return new AccuracyResult(
		        	    total,
		        	    matchedRows,
		        	    notFoundCount,
		        	    total > 0 ? phoneCorrect  * 100.0 / total : 0,
		        	    total > 0 ? nameCorrect   * 100.0 / total : 0,
		        	    total > 0 ? emailCorrect  * 100.0 / total : 0,
		        	    hasEmailColumn
		        	);
		    }



			

	}

