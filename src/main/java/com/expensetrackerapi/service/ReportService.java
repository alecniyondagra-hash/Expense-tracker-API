// Author: David
// Registration: 22773/2023

package com.expensetrackerapi.service;

import com.expensetrackerapi.exception.ResourceNotFoundException;
import com.expensetrackerapi.model.Transaction;
import com.expensetrackerapi.model.User;
import com.expensetrackerapi.repository.TransactionRepository;
import com.expensetrackerapi.repository.UserRepository;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    // Get monthly transactions for a user
    public List<Transaction> getMonthlyReport(String email, int month, int year) {
        User user = getUser(email);
        return transactionRepository.findByUserAndMonth(user, month, year);
    }

    // Export monthly report as PDF bytes
    public byte[] exportToPdf(String email, int month, int year) {
        List<Transaction> transactions = getMonthlyReport(email, month, year);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();

            // Title
            com.itextpdf.text.Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            document.add(new Paragraph("Monthly Report - " + month + "/" + year, titleFont));
            document.add(new Paragraph(" "));

            // Table headers
            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            String[] headers = {"Type", "Category", "Amount", "Date", "Description"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h,
                        FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
                cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                table.addCell(cell);
            }

            // Table rows
            for (Transaction t : transactions) {
                table.addCell(t.getType());
                table.addCell(t.getCategory());
                table.addCell(String.valueOf(t.getAmount()));
                table.addCell(t.getDate().toLocalDate().toString());
                table.addCell(t.getDescription() != null ? t.getDescription() : "");
            }

            document.add(table);
            document.close();
        } catch (DocumentException e) {
            throw new RuntimeException("Error generating PDF: " + e.getMessage());
        }

        return out.toByteArray();
    }

    // Export monthly report as Excel bytes
    public byte[] exportToExcel(String email, int month, int year) {
        List<Transaction> transactions = getMonthlyReport(email, month, year);

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Report " + month + "-" + year);

            // Header row style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // Header row
            Row headerRow = sheet.createRow(0);
            String[] columns = {"ID", "Type", "Category", "Amount", "Date", "Description"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // Data rows
            int rowNum = 1;
            for (Transaction t : transactions) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(t.getId());
                row.createCell(1).setCellValue(t.getType());
                row.createCell(2).setCellValue(t.getCategory());
                row.createCell(3).setCellValue(t.getAmount());
                row.createCell(4).setCellValue(t.getDate().toLocalDate().toString());
                row.createCell(5).setCellValue(t.getDescription() != null ? t.getDescription() : "");
            }

            // Auto-size columns
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException("Error generating Excel: " + e.getMessage());
        }
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
