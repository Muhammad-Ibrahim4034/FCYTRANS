
package org.acme.services;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.acme.dto.ReportRequestDTO;
import org.acme.dto.ReportResponseDTO;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ReportFileGenerator {

    private static final String BLUE = "1F4E78";
    private static final String LIGHT_BLUE = "D9EAF7";
    private static final String LIGHT_GREY = "F2F2F2";
    private static final String WHITE = "FFFFFF";
    private static final String BORDER = "B7C9D6";

    private static final String[] HEADERS = {
        "FTR ID",
        "Branch Code",
        "Branch Name",
        "Account Title",
        "Account Number",
        "Currency",
        "Amount",
        "Poster Name",
        "Poster ID",
        "Authorizer Name",
        "Authorizer ID"
    };

    private static final DecimalFormat AMOUNT_FORMAT =
            new DecimalFormat("#,##0.00");

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    // Keep compatibility with existing calls

    public byte[] generateExcel(List<ReportResponseDTO> reports)
            throws Exception {
        return generateExcel(reports, null);
    }

    public byte[] generatePdf(List<ReportResponseDTO> reports)
            throws IOException {
        return generatePdf(reports, null);
    }

    // ================= EXCEL =================

    public byte[] generateExcel(
            List<ReportResponseDTO> reports,
            ReportRequestDTO request) throws Exception {

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Transaction Report");

            // Colors
            IndexedColors blue = IndexedColors.BLACK;
            IndexedColors lightBlue = IndexedColors.GREY_25_PERCENT;

            // Title style
            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 18);
            titleFont.setColor(blue.getIndex());
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);
            titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            // Subtitle style
            CellStyle subtitleStyle = workbook.createCellStyle();
            Font subtitleFont = workbook.createFont();
            subtitleFont.setFontHeightInPoints((short) 10);
            subtitleFont.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
            subtitleStyle.setFont(subtitleFont);
            subtitleStyle.setAlignment(HorizontalAlignment.CENTER);

            // Summary label style
            CellStyle labelStyle = workbook.createCellStyle();
            Font labelFont = workbook.createFont();
            labelFont.setBold(true);
            labelFont.setColor(blue.getIndex());
            labelStyle.setFont(labelFont);
            labelStyle.setFillForegroundColor(lightBlue.getIndex());
            labelStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            labelStyle.setBorderBottom(BorderStyle.THIN);
            labelStyle.setBorderTop(BorderStyle.THIN);
            labelStyle.setBorderLeft(BorderStyle.THIN);
            labelStyle.setBorderRight(BorderStyle.THIN);

            // Summary value style
            CellStyle valueStyle = workbook.createCellStyle();
            valueStyle.setBorderBottom(BorderStyle.THIN);
            valueStyle.setBorderTop(BorderStyle.THIN);
            valueStyle.setBorderLeft(BorderStyle.THIN);
            valueStyle.setBorderRight(BorderStyle.THIN);

            // Table header style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerFont.setFontHeightInPoints((short) 10);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(blue.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            headerStyle.setWrapText(true);
            setBorders(headerStyle);

            // Data styles
            CellStyle evenStyle = workbook.createCellStyle();
            evenStyle.setFillForegroundColor(
                    IndexedColors.WHITE.getIndex());
            evenStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            evenStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            evenStyle.setWrapText(true);
            setBorders(evenStyle);

            CellStyle oddStyle = workbook.createCellStyle();
            oddStyle.setFillForegroundColor(
                    IndexedColors.GREY_25_PERCENT.getIndex());
            oddStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            oddStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            oddStyle.setWrapText(true);
            setBorders(oddStyle);

            // Amount style
            CellStyle evenAmountStyle = workbook.createCellStyle();
            evenAmountStyle.cloneStyleFrom(evenStyle);
            evenAmountStyle.setAlignment(HorizontalAlignment.RIGHT);
            evenAmountStyle.setDataFormat(
                    workbook.createDataFormat().getFormat("#,##0.00"));

            CellStyle oddAmountStyle = workbook.createCellStyle();
            oddAmountStyle.cloneStyleFrom(oddStyle);
            oddAmountStyle.setAlignment(HorizontalAlignment.RIGHT);
            oddAmountStyle.setDataFormat(
                    workbook.createDataFormat().getFormat("#,##0.00"));

            // Total style
            CellStyle totalStyle = workbook.createCellStyle();
            Font totalFont = workbook.createFont();
            totalFont.setBold(true);
            totalFont.setColor(blue.getIndex());
            totalStyle.setFont(totalFont);
            totalStyle.setFillForegroundColor(lightBlue.getIndex());
            totalStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            totalStyle.setAlignment(HorizontalAlignment.RIGHT);
            setBorders(totalStyle);
            totalStyle.setDataFormat(
                    workbook.createDataFormat().getFormat("#,##0.00"));

            // Title
            Row titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(30);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("TRANSACTION REPORT");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 10));

            // Subtitle
            Row subtitleRow = sheet.createRow(1);
            Cell subtitleCell = subtitleRow.createCell(0);
            subtitleCell.setCellValue("FOREIGN CURRENCY TRANSACTION SYSTEM");
            subtitleCell.setCellStyle(subtitleStyle);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 10));

            // Summary
            Row branchRow = sheet.createRow(3);
            createSummaryCell(branchRow, 0, "Branch Code", labelStyle);
            createSummaryCell(branchRow, 1,
                    request == null ? "All" :
                    safe(request.getLoggedInBranchCD()), valueStyle);

            createSummaryCell(branchRow, 3, "Date From", labelStyle);
            createSummaryCell(branchRow, 4,
                    request == null ? "N/A" :
                    formatDate(request.getDateFrom()), valueStyle);

            createSummaryCell(branchRow, 6, "Date To", labelStyle);
            createSummaryCell(branchRow, 7,
                    request == null ? "N/A" :
                    formatDate(request.getDateTo()), valueStyle);

            Row countRow = sheet.createRow(4);
            createSummaryCell(countRow, 0,
                    "Total Transactions", labelStyle);
            createSummaryCell(countRow, 1,
                    String.valueOf(reports.size()), valueStyle);

            // Table headers
            int headerRowNumber = 6;
            Row headerRow = sheet.createRow(headerRowNumber);
            headerRow.setHeightInPoints(32);

            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(HEADERS[i]);
                cell.setCellStyle(headerStyle);
            }

            // Data rows
            int rowNum = headerRowNumber + 1;
            Map<String, BigDecimal> totals = calculateTotals(reports);

            for (ReportResponseDTO report : reports) {

                Row row = sheet.createRow(rowNum);
                row.setHeightInPoints(25);

                CellStyle rowStyle =
                        (rowNum % 2 == 0) ? evenStyle : oddStyle;

                CellStyle amountStyle =
                        (rowNum % 2 == 0)
                        ? evenAmountStyle : oddAmountStyle;

                String[] values = {
                    safe(report.getFtrID()),
                    safe(report.getBranchCode()),
                    safe(report.getBranchName()),
                    safe(report.getAccountTitle()),
                    safe(report.getAccountNumber()),
                    safe(report.getCurrencyCode()),
                    "",
                    safe(report.getPosterName()),
                    safe(report.getPosterID()),
                    safe(report.getAuthorizerName()),
                    safe(report.getAuthorizerID())
                };

                for (int i = 0; i < values.length; i++) {
                    Cell cell = row.createCell(i);

                    if (i == 6) {
                        if (report.getAmount() != null) {
                            cell.setCellValue(
                                    report.getAmount().doubleValue());
                        }
                        cell.setCellStyle(amountStyle);
                    } else {
                        cell.setCellValue(values[i]);
                        cell.setCellStyle(rowStyle);
                    }
                }

                rowNum++;
            }

            // Currency-wise totals
            rowNum++;

            for (Map.Entry<String, BigDecimal> entry :
                    totals.entrySet()) {

                Row totalRow = sheet.createRow(rowNum++);

                Cell labelCell = totalRow.createCell(0);
                labelCell.setCellValue(
                        "TOTAL - " + entry.getKey());
                labelCell.setCellStyle(totalStyle);

                for (int i = 1; i < 6; i++) {
                    totalRow.createCell(i).setCellStyle(totalStyle);
                }

                Cell amountCell = totalRow.createCell(6);
                amountCell.setCellValue(entry.getValue().doubleValue());
                amountCell.setCellStyle(totalStyle);

                for (int i = 7; i < HEADERS.length; i++) {
                    totalRow.createCell(i).setCellStyle(totalStyle);
                }

                sheet.addMergedRegion(
                        new CellRangeAddress(
                                rowNum - 1, rowNum - 1, 0, 5));
            }

            // Column widths
            int[] widths = {
                14, 14, 22, 25, 27, 12,
                17, 22, 15, 22, 15
            };

            for (int i = 0; i < widths.length; i++) {
                sheet.setColumnWidth(i, widths[i] * 256);
            }

            sheet.createFreezePane(0, headerRowNumber + 1);
            sheet.setAutoFilter(new CellRangeAddress(
                    headerRowNumber,
                    headerRowNumber + reports.size(),
                    0,
                    HEADERS.length - 1));

            // Print settings
            sheet.setRepeatingRows(
                    new CellRangeAddress(headerRowNumber,
                            headerRowNumber, 0, 10));

            sheet.setFitToPage(true);
            sheet.getPrintSetup().setLandscape(true);
            sheet.getPrintSetup().setFitWidth((short) 1);
            sheet.getPrintSetup().setFitHeight((short) 0);
            sheet.setHorizontallyCenter(true);

            sheet.setMargin(Sheet.LeftMargin, 0.25);
            sheet.setMargin(Sheet.RightMargin, 0.25);
            sheet.setMargin(Sheet.TopMargin, 0.5);
            sheet.setMargin(Sheet.BottomMargin, 0.5);

            workbook.write(output);
            return output.toByteArray();
        }
    }

    // ================= PDF =================

    public byte[] generatePdf(
            List<ReportResponseDTO> reports,
            ReportRequestDTO request) throws IOException {

        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            float pageWidth = PDRectangle.A3.getHeight();
            float pageHeight = PDRectangle.A3.getWidth();

            float margin = 30;
            float tableWidth = pageWidth - (margin * 2);

            float[] widths = {
                55, 65, 85, 120, 145, 65,
                85, 105, 75, 105, 75
            };

            // Scale column widths to available page width
            float originalWidth = 0;
            for (float width : widths) {
                originalWidth += width;
            }

            for (int i = 0; i < widths.length; i++) {
                widths[i] = widths[i] * tableWidth / originalWidth;
            }

            Map<String, BigDecimal> totals = calculateTotals(reports);

            int rowsPerPage = 18;
            int totalPages = Math.max(
                    1, (int) Math.ceil(reports.size() /
                    (double) rowsPerPage));

            for (int pageNumber = 0;
                 pageNumber < totalPages;
                 pageNumber++) {

                PDPage page = new PDPage(
                        new PDRectangle(pageWidth, pageHeight));

                document.addPage(page);

                try (PDPageContentStream content =
                        new PDPageContentStream(document, page)) {

                    float y = pageHeight - 35;

                    // Title
                    drawText(content,
                            "TRANSACTION REPORT",
                            margin, y,
                            20, PDType1Font.HELVETICA_BOLD,
                            color(45, 45, 45));

                    y -= 20;

                    drawText(content,
                            "FOREIGN CURRENCY TRANSACTION SYSTEM",
                            margin, y,
                            9, PDType1Font.HELVETICA,
                            color(100, 100, 100));

                    y -= 22;

                    // Summary box
                    y = drawSummary(content, request,
                            reports.size(), margin,
                            tableWidth, y);

                    y -= 15;

                    // Section title
                    drawText(content,
                            "TRANSACTION DETAILS",
                            margin, y,
                            11, PDType1Font.HELVETICA_BOLD,
                            color(45, 45, 45));

                    y -= 12;

                    // Table header
                    float rowHeight = 30;

                    drawTableRow(content, margin, y,
                            widths, rowHeight, HEADERS,
                            true, false);

                    y -= rowHeight;

                    int start = pageNumber * rowsPerPage;
                    int end = Math.min(
                            start + rowsPerPage, reports.size());

                    for (int i = start; i < end; i++) {

                        ReportResponseDTO report = reports.get(i);

                        String[] values = {
                            safe(report.getFtrID()),
                            safe(report.getBranchCode()),
                            safe(report.getBranchName()),
                            safe(report.getAccountTitle()),
                            safe(report.getAccountNumber()),
                            safe(report.getCurrencyCode()),
                            report.getAmount() == null ? "" :
                                    AMOUNT_FORMAT.format(
                                            report.getAmount()),
                            safe(report.getPosterName()),
                            safe(report.getPosterID()),
                            safe(report.getAuthorizerName()),
                            safe(report.getAuthorizerID())
                        };

                        drawTableRow(content, margin, y,
                                widths, rowHeight, values,
                                false, i % 2 != 0);

                        y -= rowHeight;
                    }

                    // Totals on final page
                    if (pageNumber == totalPages - 1) {

                        y -= 20;

                        drawText(content,
                                "TOTAL TRANSACTIONS: " + reports.size(),
                                margin, y,
                                10, PDType1Font.HELVETICA_BOLD,
                                color(45, 45, 45));

                        y -= 18;

                        for (Map.Entry<String, BigDecimal> entry :
                                totals.entrySet()) {

                            drawText(content,
                                    "TOTAL " + entry.getKey() + ": " +
                                    AMOUNT_FORMAT.format(entry.getValue()),
                                    margin, y,
                                    10, PDType1Font.HELVETICA_BOLD,
                                    color(45, 45, 45));

                            y -= 15;
                        }
                    }

                    // Page number
                    drawLine(content,
                            margin, 25,
                            pageWidth - margin, 25,
                            color(180, 180, 180));

                    drawText(content,
                            "Page " + (pageNumber + 1) +
                            " of " + totalPages,
                            pageWidth - margin - 75,
                            12, 8, PDType1Font.HELVETICA,
                            color(100, 100, 100));
                }
            }

            document.save(output);
            return output.toByteArray();
        }
    }

    // ================= HELPERS =================

    private void setBorders(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        style.setTopBorderColor(
                IndexedColors.GREY_50_PERCENT.getIndex());
        style.setBottomBorderColor(
                IndexedColors.GREY_50_PERCENT.getIndex());
        style.setLeftBorderColor(
                IndexedColors.GREY_50_PERCENT.getIndex());
        style.setRightBorderColor(
                IndexedColors.GREY_50_PERCENT.getIndex());
    }

    private void createSummaryCell(
            Row row, int column, String value, CellStyle style) {

        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private Map<String, BigDecimal> calculateTotals(
            List<ReportResponseDTO> reports) {

        Map<String, BigDecimal> totals = new LinkedHashMap<>();

        for (ReportResponseDTO report : reports) {

            String currency = safe(report.getCurrencyCode());

            if (currency.isEmpty()) {
                currency = "UNKNOWN";
            }

            BigDecimal amount = report.getAmount() == null
                    ? BigDecimal.ZERO : report.getAmount();

            totals.merge(currency, amount, BigDecimal::add);
        }

        return totals;
    }

    private float drawSummary(
            PDPageContentStream content,
            ReportRequestDTO request,
            int count,
            float x,
            float width,
            float y) throws IOException {

        float height = 48;

        content.setNonStrokingColor(color(235, 235, 235));
        content.addRect(x, y - height, width, height);
        content.fill();

        content.setStrokingColor(color(160, 160, 160));
        content.addRect(x, y - height, width, height);
        content.stroke();

        String branch = request == null ? "All" :
                safe(request.getLoggedInBranchCD());

        String from = request == null ? "N/A" :
                formatDate(request.getDateFrom());

        String to = request == null ? "N/A" :
                formatDate(request.getDateTo());

        drawText(content, "BRANCH: " + branch,
                x + 10, y - 17, 9,
                PDType1Font.HELVETICA_BOLD,
                color(45, 45, 45));

        drawText(content, "DATE FROM: " + from,
                x + width * 0.32f, y - 17, 9,
                PDType1Font.HELVETICA_BOLD,
                color(45, 45, 45));

        drawText(content, "DATE TO: " + to,
                x + width * 0.62f, y - 17, 9,
                PDType1Font.HELVETICA_BOLD,
                color(45, 45, 45));

        drawText(content, "TOTAL TRANSACTIONS: " + count,
                x + 10, y - 36, 9,
                PDType1Font.HELVETICA_BOLD,
                color(45, 45, 45));

        return y - height;
    }

    private void drawTableRow(
            PDPageContentStream content,
            float x,
            float y,
            float[] widths,
            float height,
            String[] values,
            boolean header,
            boolean alternate) throws IOException {

        float tableWidth = 0;

        for (float width : widths) {
            tableWidth += width;
        }

        // Row background
        if (header) {
            content.setNonStrokingColor(color(45, 45, 45));
        } else if (alternate) {
            content.setNonStrokingColor(color(245, 245, 245));
        } else {
            content.setNonStrokingColor(color(255, 255, 255));
        }

        content.addRect(x, y - height, tableWidth, height);
        content.fill();

        // Borders and vertical separators
        content.setStrokingColor(color(160, 160, 160));
        content.setLineWidth(0.5f);

        content.addRect(x, y - height, tableWidth, height);
        content.stroke();

        float currentX = x;

        for (int i = 0; i < widths.length - 1; i++) {
            currentX += widths[i];

            content.moveTo(currentX, y);
            content.lineTo(currentX, y - height);
            content.stroke();
        }

        // Cell text
        currentX = x;

        for (int i = 0; i < values.length; i++) {

            float fontSize = header ? 7 : 6.5f;

            String value = safe(values[i]);

            float padding = 4;
            float availableWidth = widths[i] - padding * 2;

            value = fitText(value,
                    header ? PDType1Font.HELVETICA_BOLD :
                            PDType1Font.HELVETICA,
                    fontSize, availableWidth);

            content.beginText();

            if (header) {
                content.setNonStrokingColor(
                        color(255, 255, 255));
                content.setFont(
                        PDType1Font.HELVETICA_BOLD, fontSize);
            } else {
                content.setNonStrokingColor(
                        color(40, 40, 40));
                content.setFont(
                        PDType1Font.HELVETICA, fontSize);
            }

            float textX = currentX + padding;

            // Right align amount
            if (!header && i == 6) {
                float textWidth =
                        PDType1Font.HELVETICA.getStringWidth(value)
                                / 1000 * fontSize;

                textX = currentX + widths[i] -
                        padding - textWidth;
            }

            content.newLineAtOffset(
                    textX, y - height / 2 - fontSize / 3);

            content.showText(value);
            content.endText();

            currentX += widths[i];
        }
    }

    private void drawText(
            PDPageContentStream content,
            String text,
            float x,
            float y,
            float size,
            PDType1Font font,
            java.awt.Color color) throws IOException {

        content.beginText();
        content.setFont(font, size);
        content.setNonStrokingColor(color);
        content.newLineAtOffset(x, y);
        content.showText(safe(text));
        content.endText();
    }

    private void drawLine(
            PDPageContentStream content,
            float x1, float y1,
            float x2, float y2,
            java.awt.Color color) throws IOException {

        content.setStrokingColor(color);
        content.setLineWidth(0.5f);
        content.moveTo(x1, y1);
        content.lineTo(x2, y2);
        content.stroke();
    }

    private String fitText(
            String value,
            PDType1Font font,
            float fontSize,
            float maxWidth) throws IOException {

        if (font.getStringWidth(value) / 1000 * fontSize
                <= maxWidth) {
            return value;
        }

        String result = value;

        while (!result.isEmpty() &&
                font.getStringWidth(result + "...") /
                        1000 * fontSize > maxWidth) {
            result = result.substring(0, result.length() - 1);
        }

        return result.isEmpty() ? "" : result + "...";
    }

    private String safe(String value) {
        return value == null ? "" :
                value.replaceAll("[^\\x20-\\x7E]", "?");
    }

    private String formatDate(String value) {
        if (value == null || value.isBlank()) {
            return "N/A";
        }

        try {
            return LocalDate.parse(value).format(DATE_FORMAT);
        } catch (Exception e) {
            return value;
        }
    }

    private java.awt.Color color(int r, int g, int b) {
        return new java.awt.Color(r, g, b);
    }
}
