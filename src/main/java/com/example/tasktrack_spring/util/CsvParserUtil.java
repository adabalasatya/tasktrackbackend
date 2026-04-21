package com.example.tasktrack_spring.util;

import com.example.tasktrack_spring.dto.CsvUserRowDto;
import com.example.tasktrack_spring.exception.CustomException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class CsvParserUtil {

    public List<CsvUserRowDto> parse(MultipartFile file) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)
        )) {
            String headerLine = reader.readLine();
            if (headerLine == null || headerLine.isBlank()) {
                throw new CustomException(HttpStatus.BAD_REQUEST, "CSV file is empty");
            }

            Map<String, Integer> headerIndexes = buildHeaderIndexes(parseLine(headerLine));
            if (!headerIndexes.containsKey("name") || !headerIndexes.containsKey("email")) {
                throw new CustomException(
                        HttpStatus.BAD_REQUEST,
                        "CSV header must contain at least name and email columns"
                );
            }

            List<CsvUserRowDto> rows = new ArrayList<>();
            String line;
            int rowNumber = 1;
            while ((line = reader.readLine()) != null) {
                rowNumber++;
                if (line.isBlank()) {
                    continue;
                }

                List<String> values = parseLine(line);
                CsvUserRowDto row = new CsvUserRowDto();
                row.setRowNumber(rowNumber);
                row.setName(getValue(values, headerIndexes, "name"));
                row.setEmail(getValue(values, headerIndexes, "email"));
                row.setPasswordHash(getValue(values, headerIndexes, "passwordhash"));
                row.setStatus(getValue(values, headerIndexes, "status"));
                rows.add(row);
            }
            return rows;
        } catch (IOException exception) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "Unable to read CSV file");
        }
    }

    private Map<String, Integer> buildHeaderIndexes(List<String> headers) {
        Map<String, Integer> headerIndexes = new HashMap<>();
        for (int index = 0; index < headers.size(); index++) {
            headerIndexes.put(normalize(headers.get(index)), index);
        }
        return headerIndexes;
    }

    private String getValue(List<String> values, Map<String, Integer> headerIndexes, String column) {
        Integer index = headerIndexes.get(column);
        if (index == null || index >= values.size()) {
            return null;
        }
        return values.get(index).trim();
    }

    private List<String> parseLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int index = 0; index < line.length(); index++) {
            char character = line.charAt(index);
            if (character == '"') {
                boolean escapedQuote = inQuotes && index + 1 < line.length() && line.charAt(index + 1) == '"';
                if (escapedQuote) {
                    current.append('"');
                    index++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (character == ',' && !inQuotes) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(character);
            }
        }
        values.add(current.toString());
        return values;
    }

    private String normalize(String header) {
        return header == null ? "" : header.replaceAll("[^A-Za-z0-9]", "").toLowerCase();
    }
}
