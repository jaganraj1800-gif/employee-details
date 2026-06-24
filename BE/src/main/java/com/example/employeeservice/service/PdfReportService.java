package com.example.employeeservice.service;

import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.repository.EmployeeRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PdfReportService {

    private final EmployeeRepository employeeRepository;

    public byte[] generateEmployeeReport(UUID employeeId) throws Exception {
        log.info("Generating high-quality hybrid English/Tamil PDF report for employee ID: {}", employeeId);

        // 1. Fetch Employee
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + employeeId));

        // 2. Load TTF Fonts from Classpath for Tamil script
        Font regFont;
        Font boldFont;
        try (InputStream is = new ClassPathResource("fonts/NotoSansTamil-Regular.ttf").getInputStream()) {
            regFont = Font.createFont(Font.TRUETYPE_FONT, is);
        }
        try (InputStream is = new ClassPathResource("fonts/NotoSansTamil-Bold.ttf").getInputStream()) {
            boldFont = Font.createFont(Font.TRUETYPE_FONT, is);
        }

        // 3. Create BufferedImage (A4 at 150 DPI: 1240 x 1754 pixels)
        int width = 1240;
        int height = 1754;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();

        // Enable Antialiasing & Quality Rendering Hints
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

        // Fill background with White
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);

        // Draw outer aesthetic border (Navy)
        g2d.setColor(Color.decode("#0369a1")); // Navy
        g2d.setStroke(new BasicStroke(4f));
        g2d.drawRect(20, 20, width - 40, height - 40);

        // Draw inner thin accent border
        g2d.setColor(Color.decode("#e2e8f0"));
        g2d.setStroke(new BasicStroke(1f));
        g2d.drawRect(26, 26, width - 52, height - 52);

        // 4. Draw Header Titles
        g2d.setColor(Color.decode("#0f172a")); // Dark Slate
        
        // English Title (using system SansSerif)
        g2d.setFont(new Font("SansSerif", Font.BOLD, 34));
        FontMetrics fmEn = g2d.getFontMetrics();
        String titleEnText = "Employee Service Record Report";
        int titleEnX = (width - fmEn.stringWidth(titleEnText)) / 2;
        g2d.drawString(titleEnText, titleEnX, 100);

        // Tamil Title (using NotoSansTamil)
        g2d.setFont(boldFont.deriveFont(Font.BOLD, 28f));
        FontMetrics fmTa = g2d.getFontMetrics();
        String titleTaText = "பணியாளர் சேவை விவர அறிக்கை";
        int titleTaX = (width - fmTa.stringWidth(titleTaText)) / 2;
        g2d.drawString(titleTaText, titleTaX, 150);

        // Draw Sky Blue Divider line
        g2d.setColor(Color.decode("#0284c7"));
        g2d.fillRect(80, 185, width - 160, 6);

        // 5. Draw Details Grid Table
        Font labelFontTa = boldFont.deriveFont(Font.BOLD, 17f);
        Font labelFontEn = new Font("SansSerif", Font.BOLD, 14);
        
        Font valFontTa = regFont.deriveFont(Font.PLAIN, 19f);
        Font valFontEn = new Font("SansSerif", Font.PLAIN, 19);

        int startY = 240;
        int rowHeight = 96;
        int tableLeft = 80;
        int colSplit = 480;
        int tableRight = 1160;

        String[][] labels = {
            {"பணியாளர் குறியீடு", "Employee Code"},
            {"பெயர் (ஆங்கிலம்)", "Name (English)"},
            {"பெயர் (தமிழ்)", "Name (Tamil)"},
            {"பதவி", "Designation"},
            {"துறை", "Department"},
            {"பணியில் சேர்ந்த நாள்", "Date of Joining"},
            {"அலைபேசி எண்", "Mobile Number"},
            {"மின்னஞ்சல் முகவரி", "Email Address"},
            {"குறிப்புகள்", "Remarks"}
        };

        String formattedDoj = employee.getDateOfJoining() != null 
                ? employee.getDateOfJoining().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) 
                : "-";

        String[] values = {
            employee.getEmployeeCode(),
            employee.getEmployeeNameEnglish(),
            employee.getEmployeeNameTamil(),
            employee.getDesignation(),
            employee.getDepartment(),
            formattedDoj,
            employee.getMobileNumber() != null ? employee.getMobileNumber() : "-",
            employee.getEmail() != null ? employee.getEmail() : "-",
            employee.getRemarks() != null ? employee.getRemarks() : "-"
        };

        for (int i = 0; i < labels.length; i++) {
            int rowY = startY + (i * rowHeight);
            int currentHeight = (i == labels.length - 1) ? 144 : rowHeight; // Extra space for Remarks row

            // Label background color (light grey)
            g2d.setColor(Color.decode("#f8fafc"));
            g2d.fillRect(tableLeft, rowY, colSplit - tableLeft, currentHeight);

            // Row outer borders
            g2d.setColor(Color.decode("#cbd5e1"));
            g2d.setStroke(new BasicStroke(1.2f));
            g2d.drawRect(tableLeft, rowY, tableRight - tableLeft, currentHeight);
            
            // Vertical split divider line
            g2d.drawLine(colSplit, rowY, colSplit, rowY + currentHeight);

            // Draw Labels (Tamil and English stacked)
            g2d.setColor(Color.decode("#334155"));
            g2d.setFont(labelFontTa);
            g2d.drawString(labels[i][0], tableLeft + 20, rowY + 36);

            g2d.setColor(Color.decode("#64748b"));
            g2d.setFont(labelFontEn);
            g2d.drawString(labels[i][1], tableLeft + 20, rowY + 68);

            // Draw Values (supporting mixed text)
            g2d.setColor(Color.decode("#0f172a"));
            if (i == labels.length - 1) {
                // Wrap text for remarks field
                drawWrappedMixedString(g2d, values[i], colSplit + 20, rowY + 36, tableRight - colSplit - 40, 28, valFontEn, valFontTa);
            } else {
                drawMixedLine(g2d, values[i], colSplit + 20, rowY + 54, valFontEn, valFontTa);
            }
        }

        // 6. Draw Footer Stamp Details
        int footerY = startY + (labels.length - 1) * rowHeight + 250;
        
        g2d.setColor(Color.decode("#334155"));
        String dateText = "தேதி / Date: " + java.time.LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        drawMixedLine(g2d, dateText, 80, footerY, valFontEn, valFontTa);

        // Draw Signature Line
        g2d.setColor(Color.decode("#cbd5e1"));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawLine(800, footerY - 10, 1160, footerY - 10);

        // Draw Signature Text
        g2d.setColor(Color.decode("#334155"));
        drawMixedLine(g2d, "Signature of Authority / அதிகாரியின் கையொப்பம்", 740, footerY + 24, valFontEn, valFontTa);

        // System bottom tag
        g2d.setColor(Color.decode("#94a3b8"));
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 14));
        String bottomText = "EMS Portal Generated Document";
        int bottomX = (width - g2d.getFontMetrics().stringWidth(bottomText)) / 2;
        g2d.drawString(bottomText, bottomX, height - 50);

        g2d.dispose();

        // 7. Insert Rendered Image into PDF Document
        Document document = new Document(PageSize.A4, 0, 0, 0, 0); // No margins, exact fit
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);

        document.open();
        
        // Add AWT image directly as PDF layout
        Image pdfImage = Image.getInstance(image, null);
        pdfImage.scaleToFit(PageSize.A4.getWidth(), PageSize.A4.getHeight());
        pdfImage.setAbsolutePosition(0, 0);
        
        document.add(pdfImage);
        document.close();

        log.info("PDF generation complete using high-quality AWT layout engine.");
        return out.toByteArray();
    }

    private boolean isTamil(String text) {
        if (text == null) return false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= 0x0B80 && c <= 0x0BFF) {
                return true;
            }
        }
        return false;
    }

    private void drawMixedLine(Graphics2D g2d, String text, int x, int y, Font fontEn, Font fontTa) {
        if (text == null || text.trim().isEmpty()) {
            g2d.setFont(fontEn);
            g2d.drawString("-", x, y);
            return;
        }
        String[] words = text.split(" ");
        int currentX = x;
        
        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            if (isTamil(word)) {
                g2d.setFont(fontTa);
            } else {
                g2d.setFont(fontEn);
            }
            g2d.drawString(word, currentX, y);
            currentX += g2d.getFontMetrics().stringWidth(word);
            
            if (i < words.length - 1) {
                g2d.setFont(fontEn);
                g2d.drawString(" ", currentX, y);
                currentX += g2d.getFontMetrics().stringWidth(" ");
            }
        }
    }

    private void drawWrappedMixedString(Graphics2D g2d, String text, int x, int y, int maxWidth, int lineHeight, Font fontEn, Font fontTa) {
        if (text == null || text.trim().isEmpty()) {
            g2d.setFont(fontEn);
            g2d.drawString("-", x, y);
            return;
        }
        String[] words = text.split("\\s+");
        int currentX = x;
        int currentY = y;
        
        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            
            // Determine font and metrics
            if (isTamil(word)) {
                g2d.setFont(fontTa);
            } else {
                g2d.setFont(fontEn);
            }
            int wordWidth = g2d.getFontMetrics().stringWidth(word);
            
            // Check wrap
            if (currentX + wordWidth > x + maxWidth) {
                currentX = x;
                currentY += lineHeight;
            }
            
            g2d.drawString(word, currentX, currentY);
            currentX += wordWidth;
            
            // Draw space
            if (i < words.length - 1) {
                g2d.setFont(fontEn);
                g2d.drawString(" ", currentX, currentY);
                currentX += g2d.getFontMetrics().stringWidth(" ");
            }
        }
    }
}
