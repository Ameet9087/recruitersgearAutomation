package CommonUtil;

import com.itextpdf.html2pdf.HtmlConverter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class PDFReportGenerator {

    /**
     * Convert HTML ExtentReport to PDF
     * @param htmlFilePath - Path to the HTML report
     * @return Path to the generated PDF file
     */
    public String convertHTMLtoPDF(String htmlFilePath) {
        try {
            // Generate PDF filename
            String pdfFilePath = htmlFilePath.replace(".html", ".pdf");
            
            // Convert HTML to PDF
            HtmlConverter.convertToPdf(
                new FileInputStream(htmlFilePath),
                new FileOutputStream(pdfFilePath)
            );
            
            System.out.println("✅ PDF Report generated: " + pdfFilePath);
            return pdfFilePath;
            
        } catch (IOException e) {
            System.err.println("❌ Error converting HTML to PDF: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Generate a standalone PDF report with custom styling
     * @param result - Accuracy result data
     * @param initialCount - Initial candidate count
     * @param finalCount - Final candidate count
     * @param rowsAdded - Rows added count
     * @param outputPath - Where to save the PDF
     * @return Path to generated PDF
     */
    public String generateCustomPDFReport(AccuracyResult result, 
                                           int initialCount, 
                                           int finalCount, 
                                           int rowsAdded,
                                           String outputPath) {
        try {
            // Create HTML content
            String htmlContent = buildHTMLReport(result, initialCount, finalCount, rowsAdded);
            
            // Save to temp HTML file
            String tempHtmlPath = outputPath.replace(".pdf", "_temp.html");
            FileOutputStream fos = new FileOutputStream(tempHtmlPath);
            fos.write(htmlContent.getBytes());
            fos.close();
            
            // Convert to PDF
            HtmlConverter.convertToPdf(
                new FileInputStream(tempHtmlPath),
                new FileOutputStream(outputPath)
            );
            
            // Delete temp HTML
            new File(tempHtmlPath).delete();
            
            System.out.println("✅ Custom PDF Report generated: " + outputPath);
            return outputPath;
            
        } catch (IOException e) {
            System.err.println("❌ Error generating custom PDF: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private String buildHTMLReport(AccuracyResult result, 
                                    int initialCount, 
                                    int finalCount, 
                                    int rowsAdded) {
        
        double overallAccuracy = result.hasEmailColumn()
            ? (result.getPhoneAccuracy() + result.getNameAccuracy() + result.getEmailAccuracy()) / 3
            : (result.getPhoneAccuracy() + result.getNameAccuracy()) / 2;
        
        String statusColor = overallAccuracy >= 90 ? "#1e8449" : 
                             overallAccuracy >= 70 ? "#d68910" : "#c0392b";
        
        String statusText = overallAccuracy >= 90 ? "PASSED ✅" : 
                            overallAccuracy >= 70 ? "WARNING ⚠️" : "FAILED ❌";
        
        JavaUtil ju = new JavaUtil();
        String timestamp = ju.getCurrentDateTime();
        
        return "<!DOCTYPE html>" +
            "<html>" +
            "<head>" +
            "<meta charset='UTF-8'/>" +
            "<title>Upload Accuracy Report</title>" +
            "<style>" +
            "body { font-family: Arial, sans-serif; margin: 40px; background: #f5f5f5; }" +
            ".container { background: white; padding: 30px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }" +
            ".header { text-align: center; margin-bottom: 30px; border-bottom: 3px solid #2e86c1; padding-bottom: 20px; }" +
            ".header h1 { color: #2c3e50; margin: 0 0 10px 0; }" +
            ".header p { color: #7f8c8d; margin: 5px 0; }" +
            ".status-box { text-align: center; padding: 20px; margin: 20px 0; border-radius: 5px; background: " + statusColor + "; color: white; }" +
            ".status-box h2 { margin: 0; font-size: 28px; }" +
            "table { width: 100%; border-collapse: collapse; margin: 20px 0; }" +
            "th { background: #2e86c1; color: white; padding: 12px; text-align: left; }" +
            "td { padding: 10px; border: 1px solid #ddd; }" +
            "tr:nth-child(even) { background: #f2f3f4; }" +
            ".metric-label { font-weight: bold; }" +
            ".accuracy-value { text-align: center; font-size: 18px; font-weight: bold; }" +
            ".footer { text-align: center; margin-top: 30px; padding-top: 20px; border-top: 1px solid #ddd; color: #7f8c8d; font-size: 12px; }" +
            "</style>" +
            "</head>" +
            "<body>" +
            "<div class='container'>" +
            
            // Header
            "<div class='header'>" +
            "<h1>📊 Upload Accuracy Report</h1>" +
            "<p><strong>Recruiter's Gear - Candidate Upload Validation</strong></p>" +
            "<p>Generated: " + timestamp + "</p>" +
            "</div>" +
            
            // Status Box
            "<div class='status-box'>" +
            "<h2>Overall Status: " + statusText + "</h2>" +
            "<p style='font-size: 24px; margin: 10px 0 0 0;'>" + String.format("%.2f%%", overallAccuracy) + "</p>" +
            "</div>" +
            
            // Upload Statistics Table
            "<h3 style='color: #2c3e50;'>Upload Statistics</h3>" +
            "<table>" +
            "<tr><th>Metric</th><th>Value</th></tr>" +
            "<tr><td class='metric-label'>📁 Initial Candidates</td><td>" + initialCount + "</td></tr>" +
            "<tr><td class='metric-label'>📤 After Upload</td><td>" + finalCount + "</td></tr>" +
            "<tr><td class='metric-label'>➕ Rows Added</td><td>" + rowsAdded + "</td></tr>" +
            "<tr><td class='metric-label'>📋 Total Excel Candidates</td><td>" + result.getTotal() + "</td></tr>" +
            "<tr><td class='metric-label'>✅ Found in UI</td><td>" + result.getMatchedRows() + "</td></tr>" +
            "<tr><td class='metric-label'>❌ Not Found in UI</td><td>" + result.getNotFoundCount() + "</td></tr>" +
            "</table>" +
            
            // Accuracy Results Table
            "<h3 style='color: #2c3e50;'>Accuracy Results</h3>" +
            "<table>" +
            "<tr><th>Field</th><th>Accuracy</th></tr>" +
            "<tr><td class='metric-label'>📞 Phone Accuracy</td>" +
            "<td class='accuracy-value' style='color: " + getAccuracyColor(result.getPhoneAccuracy()) + ";'>" +
            String.format("%.2f%%", result.getPhoneAccuracy()) + "</td></tr>" +
            "<tr><td class='metric-label'>👤 Name Accuracy</td>" +
            "<td class='accuracy-value' style='color: " + getAccuracyColor(result.getNameAccuracy()) + ";'>" +
            String.format("%.2f%%", result.getNameAccuracy()) + "</td></tr>" +
            (result.hasEmailColumn() ?
            "<tr><td class='metric-label'>📧 Email Accuracy</td>" +
            "<td class='accuracy-value' style='color: " + getAccuracyColor(result.getEmailAccuracy()) + ";'>" +
            String.format("%.2f%%", result.getEmailAccuracy()) + "</td></tr>" : "") +
            "</table>" +
            
            // Footer
            "<div class='footer'>" +
            "<p>This is an automated report generated by Recruiter's Gear Test Automation</p>" +
            "<p>© 2025 - All Rights Reserved</p>" +
            "</div>" +
            
            "</div>" +
            "</body>" +
            "</html>";
    }

    private String getAccuracyColor(double accuracy) {
        if (accuracy >= 90) return "#1e8449"; // Green
        if (accuracy >= 70) return "#d68910"; // Orange
        return "#c0392b";                     // Red
    }
}