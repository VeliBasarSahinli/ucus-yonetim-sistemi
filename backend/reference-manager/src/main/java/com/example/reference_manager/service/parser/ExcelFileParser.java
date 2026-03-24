package com.example.reference_manager.service.parser;

import com.opencsv.bean.CsvBindByName;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.*;

@Component
public class ExcelFileParser implements FileParser {

    @Override
    public <T> List<T> parse(InputStream inputStream, Class<T> type) {
        List<T> results = new ArrayList<>();
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rows = sheet.iterator();

            if (!rows.hasNext())
                return results;

            // Map headers to fields using @CsvBindByName annotation
            Row headerRow = rows.next();
            Map<Integer, Field> columnMapping = mapHeadersToFields(headerRow, type);

            while (rows.hasNext()) {
                Row currentRow = rows.next();
                T instance = type.getDeclaredConstructor().newInstance();
                boolean emptyRow = true;

                for (Map.Entry<Integer, Field> entry : columnMapping.entrySet()) {
                    Cell cell = currentRow.getCell(entry.getKey());
                    if (cell != null) {
                        String value = getCellValueAsString(cell);
                        if (value != null && !value.trim().isEmpty()) {
                            emptyRow = false;
                            Field field = entry.getValue();
                            field.setAccessible(true);
                            field.set(instance, value);
                        }
                    }
                }
                if (!emptyRow) {
                    results.add(instance);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Excel file: " + e.getMessage(), e);
        }
        return results;
    }

    private <T> Map<Integer, Field> mapHeadersToFields(Row headerRow, Class<T> type) {
        Map<Integer, Field> mapping = new HashMap<>();
        Map<String, Integer> headerIndexMap = new HashMap<>();

        for (Cell cell : headerRow) {
            headerIndexMap.put(getCellValueAsString(cell).trim(), cell.getColumnIndex());
        }

        for (Field field : type.getDeclaredFields()) {
            if (field.isAnnotationPresent(CsvBindByName.class)) {
                String columnName = field.getAnnotation(CsvBindByName.class).column();
                if (headerIndexMap.containsKey(columnName)) {
                    mapping.put(headerIndexMap.get(columnName), field);
                }
            }
        }
        return mapping;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null)
            return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getDateCellValue().toString();
                } else {
                    yield String.valueOf((long) cell.getNumericCellValue()); // Assuming integer for simplicity or ID
                }
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }
}
