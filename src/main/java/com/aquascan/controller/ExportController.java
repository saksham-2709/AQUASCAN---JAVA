package com.aquascan.controller;

import com.aquascan.entity.Sample;
import com.aquascan.repository.SampleRepository;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;
import java.util.List;

@RestController
@RequestMapping("/export")
public class ExportController {

    @Autowired
    private SampleRepository sampleRepository;

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> exportToPdf() {
        try {
            List<Sample> samples = sampleRepository.findAll();

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, out);
            document.open();

            // Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLUE);
            Paragraph title = new Paragraph("HMPI Analysis Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20f);
            document.add(title);

            // Table
            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.addCell("Sample ID");
            table.addCell("Latitude");
            table.addCell("Longitude");
            table.addCell("HMPI");
            table.addCell("Category");

            for (Sample sample : samples) {
                table.addCell(sample.getSampleId());
                table.addCell(sample.getLatitude() != null ? sample.getLatitude().toString() : "-");
                table.addCell(sample.getLongitude() != null ? sample.getLongitude().toString() : "-");
                table.addCell(sample.getHmpiValue() != null ? sample.getHmpiValue().toString() : "-");
                table.addCell(sample.getCategory() != null ? sample.getCategory() : "-");
            }

            document.add(table);
            document.close();

            byte[] pdfBytes = out.toByteArray();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=hmpi_report.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(("Error generating PDF: " + e.getMessage()).getBytes());
        }
    }
}
