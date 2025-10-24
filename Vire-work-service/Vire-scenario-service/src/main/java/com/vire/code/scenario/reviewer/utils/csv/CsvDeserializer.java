package com.vire.code.scenario.reviewer.utils.csv;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

public class CsvDeserializer {
    private final CSVParser mParser;
    private final Map<String, Field> mFields;
    private final Map<String, Integer> mHeaders;

    public CsvDeserializer(Reader reader) throws IOException {
        mParser = new CSVParser(reader, CSVFormat.DEFAULT);
        mFields = new HashMap<>();
        mHeaders = new HashMap<>();
    }

    public <T> List<T> deserialize(Class<T> clz) {
        buildMapping(clz);
        return read(clz);
    }

    private <T> void buildMapping(Class<T> clz) {
        Field[] fields = clz.getDeclaredFields();
        for (Field field : fields) {
            String name = field.getName();
            Column columnAnno = field.getAnnotation(Column.class);
            if (columnAnno != null) {
                name = columnAnno.value();
            }
            if (!field.isAccessible()) {
                field.setAccessible(true);
            }
            mFields.put(name, field);
        }
    }

    private <T> List<T> read(Class<T> clz) {
        Iterator<CSVRecord> it = mParser.iterator();
        if (it.hasNext()) {
            CSVRecord header = it.next();
            readHeader(header);
        } else {
            return null;
        }
        List<T> objs = new ArrayList<>();
        while (it.hasNext()) {
            CSVRecord record = it.next();
            try {
                T obj = readRow(record, clz);
                objs.add(obj);
            } catch (Exception e) {
                throw new RuntimeException("Reflect row failed", e);
            }
        }
        return objs;
    }

    private void readHeader(CSVRecord record) {
        int index = 0;
        for (String column : record) {
            mHeaders.put(column, index);
            index++;
        }
    }

    private <T> T readRow(CSVRecord record, Class<T> clz) throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        T obj = clz.getDeclaredConstructor().newInstance();
        Set<String> keys = mFields.keySet();
        for (String key : keys) {
            Field field = mFields.get(key);
            Integer index = mHeaders.get(key);
            if (index != null) {
                String value = record.get(index);
                Class<?> fieldType = field.getType();
                switch (field.getType().getSimpleName()) {
                    case "String":
                        field.set(obj, value);
                        break;
                    case "Boolean":
                    case "boolean":
                        field.set(obj, Boolean.valueOf(value));
                        break;
                    case "Integer":
                    case "int":
                        field.set(obj, Integer.valueOf(value));
                        break;
                    case "Double":
                    case "double":
                        field.set(obj, Double.valueOf(value));
                        break;
                    case "Float":
                    case "float":
                        field.set(obj, Float.valueOf(value));
                        break;
                    case "Long":
                    case "long":
                        field.set(obj, Long.valueOf(value));
                        break;
                    default:
                        field.set(obj, value);
                }
            }
        }
        return obj;
    }

}
