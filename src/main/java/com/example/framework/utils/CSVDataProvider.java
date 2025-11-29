package com.example.framework.utils;

import org.testng.annotations.DataProvider;

import java.util.List;
import java.util.Map;

/**
 * TestNG DataProvider for CSV files.
 * Use system property -Dtestcases.file=path/to/file.csv
 * Default: test-data/TutorialsNinja_Test_Cases.csv
 */
public final class CSVDataProvider {
    private CSVDataProvider() {}

    @DataProvider(name = "csvRows")
    public static Object[][] readRows() throws Exception {
        String file = System.getProperty("testcases.file", "test-data/TutorialsNinja_Test_Cases.csv");
        List<Map<String, String>> rows = CSVReader.readCsv(file);
        Object[][] out = new Object[rows.size()][1];
        for (int i = 0; i < rows.size(); i++) {
            out[i][0] = rows.get(i);
        }
        return out;
    }
}