package com.example.framework.utils;

import org.testng.annotations.DataProvider;

import java.util.List;
import java.util.Map;

/**
 * TestNG DataProvider that reads a given sheet and returns rows as Object[].
 * Configure file path and sheet name via system properties:
 * - -Dtestcases.file=test-data/testcases.xlsx
 * - -Dtestcases.sheet=Sheet1
 *
 * Each yielded Object[] contains a Map<String,String> representing a single row.
 */
public final class ExcelDataProvider {
    private ExcelDataProvider() {}

    @DataProvider(name = "excelRows")
    public static Object[][] readRows() throws Exception {
        String file = System.getProperty("testcases.file", "test-data/testcases.xlsx");
        String sheet = System.getProperty("testcases.sheet", "Sheet1");
        List<Map<String, String>> rows = ExcelReader.readSheet(file, sheet);
        Object[][] out = new Object[rows.size()][1];
        for (int i = 0; i < rows.size(); i++) {
            out[i][0] = rows.get(i);
        }
        return out;
    }
}