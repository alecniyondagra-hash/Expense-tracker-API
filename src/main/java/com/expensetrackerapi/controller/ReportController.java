// Author: David
// Registration: 22773/2023

package com.expensetrackerapi.controller;

import com.expensetrackerapi.dto.response.ApiResponse;
import com.expensetrackerapi.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    // GET /reports/monthly?month=3&year=2025
    @GetMapping("/monthly")
    public ResponseEntity<ApiResponse> getMonthlyReport(
            @RequestParam int month,
            @RequestParam int year,
            Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                reportService.getMonthlyReport(auth.getName(), month, year)));
    }

    // GET /reports/export/pdf?month=3&year=2025
    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportPdf(
            @RequestParam int month,
            @RequestParam int year,
            Authentication auth) {
        byte[] pdf = reportService.exportToPdf(auth.getName(), month, year);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=report-" + month + "-" + year + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    // GET /reports/export/excel?month=3&year=2025
    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportExcel(
            @RequestParam int month,
            @RequestParam int year,
            Authentication auth) {
        byte[] excel = reportService.exportToExcel(auth.getName(), month, year);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=report-" + month + "-" + year + ".xlsx")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excel);
    }
}
