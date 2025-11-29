package com.example.framework.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.InputStream;
import java.io.FileInputStream;
import java.nio.file.Path;
import java.util.*;

/**
 * Simple XLSX reader to return rows as maps keyed by header name.
 * Usage:
 *   List<Map<String,String>> rows = ExcelReader.readSheet("test-data/testcases.xlsx", "Sheet1");
 * Each map contains columnHeader -> cellValue (as String).
 */
public final class ExcelReader {
    private ExcelReader() {}

    public static List<Map<String, String>> readSheet(String filePath, String sheetName) throws Exception {
        try (InputStream fis = new FileInputStream(Path.of(filePath).toFile());
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("Sheet '" + sheetName + "' not found in " + filePath);
            }

            Iterator<Row> rowIt = sheet.iterator();
            if (!rowIt.hasNext()) {
                return Collections.emptyList();
            }

            // Read header
            Row headerRow = rowIt.next();
            List<String> headers = new ArrayList<>();
            for (Cell c : headerRow) {
                headers.add(getCellValueAsString(c).trim());
            }

            List<Map<String, String>> rows = new ArrayList<>();
            while (rowIt.hasNext()) {
                Row r = rowIt.next();
                Map<String, String> map = new LinkedHashMap<>();
                for (int i = 0; i < headers.size(); i++) {
                    Cell c = r.getCell(i, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    map.put(headers.get(i), getCellValueAsString(c));
                }
                rows.add(map);
            }
            return rows;
        }
    }

    private static String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toString();
                } else {
                    double d = cell.getNumericCellValue();
                    if (d == (long) d) {
                        return String.valueOf((long) d);
                    } else {
                        return String.valueOf(d);
                    }
                }
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try { return cell.getStringCellValue(); } catch (Exception e) { return String.valueOf(cell.getNumericCellValue()); }
            case BLANK:
            case _NONE:
            case ERROR:
            default: return "";
        }
    }
}