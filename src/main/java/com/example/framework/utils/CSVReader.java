package com.example.framework.utils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.nio.file.Path;
import java.util.*;

/**
 * Very small CSV reader returning rows as List<Map<String,String>> keyed by header.
 * Note: This is a simple CSV implementation (does not fully support quoted commas).
 * For complex CSVs use OpenCSV or Apache Commons CSV.
 */
public final class CSVReader {
    private CSVReader() {}

    public static List<Map<String, String>> readCsv(String filePath) throws Exception {
        List<Map<String, String>> rows = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(Path.of(filePath).toFile()))) {
            String headerLine = null;
            while ((headerLine = br.readLine()) != null && headerLine.trim().isEmpty()) {
                // skip leading empty lines
            }
            if (headerLine == null) {
                return rows;
            }
            String[] headers = splitCsvLine(headerLine);
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] cols = splitCsvLine(line);
                Map<String, String> map = new LinkedHashMap<>();
                for (int i = 0; i < headers.length; i++) {
                    String key = headers[i].trim();
                    String val = i < cols.length ? cols[i].trim() : "";
                    map.put(key, val);
                }
                rows.add(map);
            }
        }
        return rows;
    }

    private static String[] splitCsvLine(String line) {
        // Simple split on comma. If your CSV uses quoted fields with commas, replace this
        // with a robust parser (OpenCSV / commons-csv). For common simple CSVs this is fine.
        return line.split(",", -1);
    }
}