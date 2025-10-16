package com.vire.code.scenario.scenario.utils;

import com.vire.code.scenario.util.TestUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

class PageableCsvReaderTest {
    private static PageableCsvReader reader;

    @BeforeAll
    static void setUp() throws IOException {
        String path = TestUtil.getPath("testData/vertcs.csv");
        reader = new PageableCsvReader(new InputStreamReader(Files.newInputStream(Paths.get(path)), StandardCharsets.UTF_8));
    }

    @Test
    void getHeaders() {
        List<String> headers = reader.getHeaders();
        Assertions.assertNotNull(headers);
        Assertions.assertEquals(10, headers.size());
    }

    @Test
    void readData() {
        int dataSize = reader.getDataSize();
        Assertions.assertEquals(129, dataSize);

        int dataPages = reader.getDataPages(11);
        Assertions.assertEquals(12, dataPages);

        List<List<String>> data = reader.getData(10, 11);
        Assertions.assertNotNull(data);
        Assertions.assertEquals(11, data.size());
    }

}