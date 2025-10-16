package com.vire.code.scenario.scenario.utils;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;


//TODO: 伪分页实现
public class PageableCsvReader {
    private final CSVParser mParser;
    private final List<String> mHeaders;
    private final List<List<String>> mRows;

    public PageableCsvReader(Reader reader) throws IOException {
        mParser = new CSVParser(reader, CSVFormat.DEFAULT);
        mHeaders = new ArrayList<>();
        mRows = new ArrayList<>();
        readData();
    }

    public List<String> getHeaders() {
        return mHeaders;
    }

    public List<List<String>> getData(int page, int pageSize) {
        assert page > 0 && pageSize >= 0;
        int fromIndex = (page - 1) * pageSize;
        if (fromIndex > mRows.size() - 1) {
            return null;
        }
        int toIndex = Math.min(fromIndex + pageSize, mRows.size()); // exclusive
        return mRows.size() > 1 ? mRows.subList(fromIndex, toIndex) : null;
    }

    public int getDataSize() {
        return mRows.size();
    }

    public int getDataPages(int pageSize) {
        int dataSize = getDataSize();
        return (int) Math.ceil((double) dataSize / (double) pageSize);
    }

    private void readData() {
        int i = 0;
        for (CSVRecord record : mParser) {
            List<String> row = new ArrayList<>();
            record.forEach(row::add);
            if (i == 0) {
                mHeaders.addAll(row);
            } else {
                mRows.add(row);
            }
            i++;
        }
    }

}
