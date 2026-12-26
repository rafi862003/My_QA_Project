package com.automation.framework.utils;

import com.automation.framework.exceptions.InvalidTestDataException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads {@code .xlsx} test data into a list of header-keyed rows.
 *
 * <p>Excel remains the exchange format business analysts actually use, so the framework
 * treats it as a first-class data source alongside JSON. Every cell is read through a
 * {@link DataFormatter}, which returns the value exactly as displayed &mdash; this is what
 * stops an account number such as {@code 1000123} arriving as {@code "1000123.0"}.</p>
 */
public final class ExcelUtils {

    private static final Logger LOG = LogManager.getLogger(ExcelUtils.class);
    private static final DataFormatter FORMATTER = new DataFormatter();

    private ExcelUtils() {
        throw new AssertionError("ExcelUtils must not be instantiated");
    }

    /**
     * Reads a worksheet, treating row 0 as the header.
     *
     * @param filePath absolute path to the workbook
     * @param sheetName worksheet name
     * @return one map per data row, keyed by column header and preserving column order
     * @throws InvalidTestDataException when the file or sheet cannot be read
     */
    public static List<Map<String, String>> readSheet(final String filePath, final String sheetName) {
        final List<Map<String, String>> rows = new ArrayList<>();

        try (InputStream inputStream = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(inputStream)) {

            final Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new InvalidTestDataException(
                        "Worksheet [" + sheetName + "] not found in " + filePath);
            }

            final Row headerRow = sheet.getRow(sheet.getFirstRowNum());
            if (headerRow == null) {
                throw new InvalidTestDataException("Worksheet [" + sheetName + "] has no header row");
            }

            final List<String> headers = new ArrayList<>();
            for (int column = 0; column < headerRow.getLastCellNum(); column++) {
                headers.add(readCell(headerRow.getCell(column)));
            }

            for (int rowIndex = sheet.getFirstRowNum() + 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                final Row row = sheet.getRow(rowIndex);
                if (row == null || isBlank(row, headers.size())) {
                    continue;
                }
                final Map<String, String> record = new LinkedHashMap<>();
                for (int column = 0; column < headers.size(); column++) {
                    record.put(headers.get(column), readCell(row.getCell(column)));
                }
                rows.add(record);
            }

            LOG.debug("Read {} data rows from {}[{}]", rows.size(), filePath, sheetName);
            return rows;

        } catch (final IOException ex) {
            throw new InvalidTestDataException("Unable to read workbook at " + filePath, ex);
        }
    }

    /**
     * Reads a worksheet and keeps only the rows whose {@code Execute} column is {@code yes},
     * so a tester can disable a data row without editing code.
     *
     * @param filePath absolute path to the workbook
     * @param sheetName worksheet name
     * @return the rows flagged for execution
     */
    public static List<Map<String, String>> readExecutableRows(final String filePath, final String sheetName) {
        return readSheet(filePath, sheetName).stream()
                .filter(row -> !"no".equalsIgnoreCase(row.getOrDefault("Execute", "yes").trim()))
                .toList();
    }

    private static String readCell(final Cell cell) {
        return cell == null ? "" : FORMATTER.formatCellValue(cell).trim();
    }

    private static boolean isBlank(final Row row, final int columnCount) {
        for (int column = 0; column < columnCount; column++) {
            if (!readCell(row.getCell(column)).isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
