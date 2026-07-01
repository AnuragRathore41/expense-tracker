package com.expense.tracker.controller;

import com.expense.tracker.service.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // Download PDF Report
    // URL: http://localhost:8080/api/reports/pdf?month=7&year=2026
    @GetMapping("/pdf")
    public ResponseEntity<byte[]> downloadPdfReport(
            @RequestParam int month,
            @RequestParam int year) {

        byte[] pdf = reportService.generateMonthlyPdfReport(month, year);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment",
                "expense-report-" + month + "-" + year + ".pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdf);
    }

    // Download CSV Report
    // URL: http://localhost:8080/api/reports/csv?month=7&year=2026
    @GetMapping("/csv")
    public ResponseEntity<byte[]> downloadCsvReport(
            @RequestParam int month,
            @RequestParam int year) {

        byte[] csv = reportService.generateCsvReport(month, year);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDispositionFormData("attachment",
                "expense-report-" + month + "-" + year + ".csv");

        return ResponseEntity.ok()
                .headers(headers)
                .body(csv);
    }
}