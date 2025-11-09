package com.aquascan.service;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.*;

@Service
public class FileProcessingService {
    
    private final HmpiCalculationService hmpiCalculationService;
    
    public FileProcessingService(HmpiCalculationService hmpiCalculationService) {
        this.hmpiCalculationService = hmpiCalculationService;
    }
    
    public ProcessedData processFile(MultipartFile file) throws IOException, CsvValidationException {
        String fileName = file.getOriginalFilename();
        String extension = getFileExtension(fileName);
        
        List<Map<String, Object>> data;
        
        switch (extension.toLowerCase()) {
            case "csv":
                data = processCsvFile(file);
                break;
            case "xlsx":
            case "xls":
                data = processExcelFile(file);
                break;
            default:
                throw new IllegalArgumentException("Unsupported file format: " + extension);
        }
        
        return processData(data);
    }
    
    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            throw new IllegalArgumentException("File must have an extension");
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }
    
    private List<Map<String, Object>> processCsvFile(MultipartFile file) throws IOException {
        List<Map<String, Object>> data = new ArrayList<>();

        // Log for debugging
        System.out.println("📥 Processing CSV: " + file.getOriginalFilename());
        System.out.println("📄 Content type: " + file.getContentType());

        try (
            InputStreamReader isr = new InputStreamReader(file.getInputStream(), java.nio.charset.StandardCharsets.UTF_8);
            CSVReader reader = new CSVReader(isr)
        ) {
            String[] headers = reader.readNext();
            if (headers == null) {
                throw new IllegalArgumentException("CSV file has no header row or is empty");
            }

            // Normalize headers (trim + remove BOM)
            for (int i = 0; i < headers.length; i++) {
                headers[i] = headers[i].replace("\uFEFF", "").trim();
            }

            String[] row;
            
            while ((row = reader.readNext()) != null) {
                
                if (row.length == 0 || (row.length == 1 && row[0].trim().isEmpty())) {
                    continue; // skip blank lines
                }

                Map<String, Object> rowData = new LinkedHashMap<>();
                for (int i = 0; i < headers.length && i < row.length; i++) {
                    String value = row[i].trim();
                    rowData.put(headers[i], parseValue(value));
                }
                data.add(rowData);
            }

            System.out.println("✅ CSV parsed successfully: " + data.size() + " rows");
            return data;

        } catch (Exception e) {
            e.printStackTrace();
            throw new IOException("Failed to parse CSV file: " + e.getMessage(), e);
        }
    }

    
    private List<Map<String, Object>> processExcelFile(MultipartFile file) throws IOException {
        List<Map<String, Object>> data = new ArrayList<>();
        
        try (Workbook workbook = createWorkbook(file)) {
            Sheet sheet = workbook.getSheetAt(0);
            
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new IllegalArgumentException("Excel file is empty");
            }
            
            List<String> headers = new ArrayList<>();
            for (Cell cell : headerRow) {
                headers.add(getCellValueAsString(cell));
            }
            
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                Map<String, Object> rowData = new HashMap<>();
                for (int j = 0; j < headers.size(); j++) {
                    Cell cell = row.getCell(j);
                    rowData.put(headers.get(j), getCellValueAsObject(cell));
                }
                data.add(rowData);
            }
        }
        
        return data;
    }
    
    private Workbook createWorkbook(MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            throw new IllegalArgumentException("File name cannot be null");
        }
        if (fileName.endsWith(".xlsx")) {
            return new XSSFWorkbook(file.getInputStream());
        } else if (fileName.endsWith(".xls")) {
            return new HSSFWorkbook(file.getInputStream());
        } else {
            throw new IllegalArgumentException("Unsupported Excel format");
        }
    }
    
    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf(cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }
    
    private Object getCellValueAsObject(Cell cell) {
        if (cell == null) return null;
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue();
                } else {
                    return cell.getNumericCellValue();
                }
            case BOOLEAN:
                return cell.getBooleanCellValue();
            case FORMULA:
                return cell.getCellFormula();
            default:
                return null;
        }
    }
    
    private Object parseValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        
        value = value.trim();
        
        // Try to parse as number
        try {
            if (value.contains(".")) {
                return Double.parseDouble(value);
            } else {
                return Long.parseLong(value);
            }
        } catch (NumberFormatException e) {
            // Return as string if not a number
            return value;
        }
    }
    
    private ProcessedData processData(List<Map<String, Object>> rawData) {
        // Detect metal columns
        Map<String, String> metalColumns = detectMetalColumns(rawData);
        
        // Process each row
        List<ProcessedSample> samples = new ArrayList<>();
        
        for (int i = 0; i < rawData.size(); i++) {
            Map<String, Object> row = rawData.get(i);
            ProcessedSample sample = processSample(row, metalColumns, i + 1);
            samples.add(sample);
        }
        
        return new ProcessedData(samples, metalColumns);
    }
    
    private Map<String, String> detectMetalColumns(List<Map<String, Object>> data) {
        if (data.isEmpty()) return new HashMap<>();
        
        Map<String, String> metalColumns = new HashMap<>();
        Map<String, String[]> keywords = hmpiCalculationService.getMetalKeywords();
        
        // Get all column names from first row
        Set<String> columns = data.get(0).keySet();
        
        for (String metal : keywords.keySet()) {
            String[] metalKeywords = keywords.get(metal);
            
            for (String column : columns) {
                String columnLower = column.toLowerCase().replaceAll("[^a-z0-9]", "");
                
                for (String keyword : metalKeywords) {
                    String keywordClean = keyword.toLowerCase().replaceAll("[^a-z0-9]", "");
                    if (columnLower.contains(keywordClean)) {
                        metalColumns.put(metal, column);
                        break;
                    }
                }
                if (metalColumns.containsKey(metal)) break;
            }
        }
        
        return metalColumns;
    }
    
    private ProcessedSample processSample(Map<String, Object> row, Map<String, String> metalColumns, int sampleNumber) {
        // Extract sample ID
        String sampleId = getStringValue(row, "Sample_ID");
        if (sampleId == null || sampleId.trim().isEmpty()) {
            sampleId = "S" + sampleNumber;
        }
        
        // Extract coordinates
        Double latitude = getDoubleValue(row, "Latitude");
        Double longitude = getDoubleValue(row, "Longitude");
        
        // Extract metal concentrations
        Map<String, BigDecimal> metalConcentrations = new HashMap<>();
        for (Map.Entry<String, String> entry : metalColumns.entrySet()) {
            String metal = entry.getKey();
            String column = entry.getValue();
            BigDecimal concentration = getBigDecimalValue(row, column);
            
            if (concentration != null && concentration.compareTo(BigDecimal.ZERO) > 0) {
                metalConcentrations.put(metal, concentration);
            }
        }
        
        // Calculate HMPI
        HmpiCalculationService.HmpiResult hmpiResult = hmpiCalculationService.calculateHmpi(metalConcentrations);
        
        return new ProcessedSample(
            sampleId,
            latitude,
            longitude,
            hmpiResult.getHmpi(),
            hmpiResult.getCategory(),
            metalConcentrations.size(),
            metalConcentrations,
            hmpiResult.getMetalIndices()
        );
    }
    
    private String getStringValue(Map<String, Object> row, String key) {
        Object value = row.get(key);
        return value != null ? value.toString() : null;
    }
    
    private Double getDoubleValue(Map<String, Object> row, String key) {
        Object value = row.get(key);
        if (value == null) return null;
        
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    private BigDecimal getBigDecimalValue(Map<String, Object> row, String key) {
        Object value = row.get(key);
        if (value == null) return null;
        
        if (value instanceof Number) {
            return BigDecimal.valueOf(((Number) value).doubleValue());
        }
        
        try {
            return new BigDecimal(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    // Inner classes for data structure
    public static class ProcessedData {
        private final List<ProcessedSample> samples;
        private final Map<String, String> metalColumns;
        
        public ProcessedData(List<ProcessedSample> samples, Map<String, String> metalColumns) {
            this.samples = samples;
            this.metalColumns = metalColumns;
        }
        
        public List<ProcessedSample> getSamples() { return samples; }
        public Map<String, String> getMetalColumns() { return metalColumns; }
    }
    
    public static class ProcessedSample {
        private final String sampleId;
        private final Double latitude;
        private final Double longitude;
        private final BigDecimal hmpiValue;
        private final String category;
        private final Integer noOfMetals;
        private final Map<String, BigDecimal> metalConcentrations;
        private final Map<String, HmpiCalculationService.MetalIndex> metalIndices;
        
        public ProcessedSample(String sampleId, Double latitude, Double longitude, 
                             BigDecimal hmpiValue, String category, Integer noOfMetals,
                             Map<String, BigDecimal> metalConcentrations,
                             Map<String, HmpiCalculationService.MetalIndex> metalIndices) {
            this.sampleId = sampleId;
            this.latitude = latitude;
            this.longitude = longitude;
            this.hmpiValue = hmpiValue;
            this.category = category;
            this.noOfMetals = noOfMetals;
            this.metalConcentrations = metalConcentrations;
            this.metalIndices = metalIndices;
        }
        
        // Getters
        public String getSampleId() { return sampleId; }
        public Double getLatitude() { return latitude; }
        public Double getLongitude() { return longitude; }
        public BigDecimal getHmpiValue() { return hmpiValue; }
        public String getCategory() { return category; }
        public Integer getNoOfMetals() { return noOfMetals; }
        public Map<String, BigDecimal> getMetalConcentrations() { return metalConcentrations; }
        public Map<String, HmpiCalculationService.MetalIndex> getMetalIndices() { return metalIndices; }
    }
}
