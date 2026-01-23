package com.vire.code.base.utils;

import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class CsvUtils {

    private static final char SEPARATOR = ',';

    private static final char QUOTE = '"';

    public static List<String[]> parse(MultipartFile file) {

        List<String[]> result = new ArrayList<>();
        try(BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            while ((line = br.readLine()) != null) {
                result.add(parseLine(line));
            }
            return result;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static String[] parseLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean inQuote = false;
        for (char c : line.toCharArray()) {
            if (c == QUOTE) {
                inQuote = !inQuote;
            } else if (c == SEPARATOR && !inQuote) {
                fields.add(currentField.toString());
                currentField.setLength(0);
            } else {
                currentField.append(c);
            }
        }
        fields.add(currentField.toString());
        return fields.toArray(new String[0]);
    }

    public static String getValue(String[] split, int size, int index) {
        if (index > size - 1) {
            return "";
        }
        return split[index];
    }
}
