package com.expense.tracker.service;

import com.expense.tracker.entity.Transaction;
import com.expense.tracker.repository.TransactionRepository;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReportService {

    private final TransactionRepository transactionRepository;

    public ReportService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public byte[] generateMonthlyPdfReport(int month, int year) {
        try {
            // Get all transactions for this month
            LocalDate startDate = LocalDate.of(year, month, 1);
            LocalDate endDate = startDate.withDayOfMonth(
                    startDate.lengthOfMonth());
            List<Transaction> transactions = transactionRepository
                    .findByDateBetween(startDate, endDate);

            // Create PDF document
            Document document = new Document(PageSize.A4);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, out);
            document.open();

            // ── Title ──
            Font titleFont = new Font(Font.FontFamily.HELVETICA,
                    20, Font.BOLD, BaseColor.DARK_GRAY);
            Paragraph title = new Paragraph(
                    "Expense Report - " + getMonthName(month) + " " + year,
                    titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // ── Generated Date ──
            Font normalFont = new Font(Font.FontFamily.HELVETICA, 10);
            Paragraph genDate = new Paragraph(
                    "Generated on: " + LocalDate.now(), normalFont);
            genDate.setAlignment(Element.ALIGN_RIGHT);
            genDate.setSpacingAfter(20);
            document.add(genDate);

            // ── Summary Section ──
            Font sectionFont = new Font(Font.FontFamily.HELVETICA,
                    14, Font.BOLD, new BaseColor(41, 128, 185));
            document.add(new Paragraph("Summary", sectionFont));
            document.add(Chunk.NEWLINE);

            // Calculate totals
            BigDecimal totalIncome = transactions.stream()
                    .filter(t -> t.getType() ==
                            Transaction.TransactionType.INCOME)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal totalExpense = transactions.stream()
                    .filter(t -> t.getType() ==
                            Transaction.TransactionType.EXPENSE)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal balance = totalIncome.subtract(totalExpense);

            // Summary Table
            PdfPTable summaryTable = new PdfPTable(2);
            summaryTable.setWidthPercentage(50);
            summaryTable.setHorizontalAlignment(Element.ALIGN_LEFT);
            summaryTable.setSpacingAfter(20);

            addSummaryRow(summaryTable, "Total Income",
                    "Rs. " + totalIncome, new BaseColor(39, 174, 96));
            addSummaryRow(summaryTable, "Total Expense",
                    "Rs. " + totalExpense, new BaseColor(192, 57, 43));
            addSummaryRow(summaryTable, "Net Balance",
                    "Rs. " + balance,
                    balance.compareTo(BigDecimal.ZERO) >= 0 ?
                            new BaseColor(39, 174, 96) : new BaseColor(192, 57, 43));

            document.add(summaryTable);

            // ── Transactions Table ──
            document.add(new Paragraph("Transactions", sectionFont));
            document.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{2f, 3f, 2f, 2f, 4f});
            table.setSpacingAfter(20);

            // Table Headers
            String[] headers = {"Date", "Category",
                    "Type", "Amount", "Description"};
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header,
                        new Font(Font.FontFamily.HELVETICA, 11,
                                Font.BOLD, BaseColor.WHITE)));
                cell.setBackgroundColor(new BaseColor(41, 128, 185));
                cell.setPadding(8);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cell);
            }

            // Table Rows
            for (Transaction t : transactions) {
                BaseColor rowColor = t.getType() ==
                        Transaction.TransactionType.INCOME ?
                        new BaseColor(212, 239, 223) :
                        new BaseColor(250, 219, 216);

                addTableRow(table, t.getDate().toString(), rowColor);
                addTableRow(table, t.getCategory() != null ?
                        t.getCategory().getName() : "N/A", rowColor);
                addTableRow(table, t.getType().toString(), rowColor);
                addTableRow(table, "Rs. " + t.getAmount(), rowColor);
                addTableRow(table, t.getDescription() != null ?
                        t.getDescription() : "", rowColor);
            }

            document.add(table);

            // ── Footer ──
            Font footerFont = new Font(Font.FontFamily.HELVETICA,
                    9, Font.ITALIC, BaseColor.GRAY);
            Paragraph footer = new Paragraph(
                    "Generated by Expense Tracker App", footerFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to generate PDF: " + e.getMessage());
        }
    }

    // Helper method for summary rows
    private void addSummaryRow(PdfPTable table, String label,
                               String value, BaseColor valueColor) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label,
                new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD)));
        labelCell.setPadding(6);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value,
                new Font(Font.FontFamily.HELVETICA, 10,
                        Font.BOLD, valueColor)));
        valueCell.setPadding(6);
        table.addCell(valueCell);
    }

    // Helper method for table rows
    private void addTableRow(PdfPTable table, String value,
                             BaseColor bgColor) {
        PdfPCell cell = new PdfPCell(new Phrase(value,
                new Font(Font.FontFamily.HELVETICA, 9)));
        cell.setBackgroundColor(bgColor);
        cell.setPadding(6);
        table.addCell(cell);
    }

    // Helper to get month name
    private String getMonthName(int month) {
        String[] months = {"January", "February", "March",
                "April", "May", "June", "July", "August",
                "September", "October", "November", "December"};
        return months[month - 1];
    }

    public byte[] generateCsvReport(int month, int year) {
        try {
            LocalDate startDate = LocalDate.of(year, month, 1);
            LocalDate endDate = startDate.withDayOfMonth(
                    startDate.lengthOfMonth());
            List<Transaction> transactions = transactionRepository
                    .findByDateBetween(startDate, endDate);

            StringBuilder csv = new StringBuilder();

            // CSV Header
            csv.append("Date,Category,Type,Amount,Description\n");

            // CSV Rows
            for (Transaction t : transactions) {
                csv.append(t.getDate()).append(",");
                csv.append(t.getCategory() != null ?
                        t.getCategory().getName() : "N/A").append(",");
                csv.append(t.getType()).append(",");
                csv.append(t.getAmount()).append(",");
                csv.append(t.getDescription() != null ?
                        t.getDescription() : "").append("\n");
            }

            // Add summary at bottom
            BigDecimal totalIncome = transactions.stream()
                    .filter(t -> t.getType() ==
                            Transaction.TransactionType.INCOME)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal totalExpense = transactions.stream()
                    .filter(t -> t.getType() ==
                            Transaction.TransactionType.EXPENSE)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            csv.append("\n");
            csv.append(",,Total Income,").append(totalIncome).append(",\n");
            csv.append(",,Total Expense,").append(totalExpense).append(",\n");
            csv.append(",,Net Balance,")
                    .append(totalIncome.subtract(totalExpense)).append(",\n");

            return csv.toString().getBytes();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to generate CSV: " + e.getMessage());
        }
    }
}