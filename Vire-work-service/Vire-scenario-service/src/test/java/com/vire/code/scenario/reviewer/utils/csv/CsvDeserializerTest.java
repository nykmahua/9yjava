package com.vire.code.scenario.reviewer.utils.csv;

import com.vire.code.scenario.util.TestUtil;
import lombok.Data;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

class CsvDeserializerTest {

    private static CsvDeserializer csvDeserializer;

    @BeforeAll
    static void setUp() throws IOException {
        String path = TestUtil.getPath("testData/vertcs.csv");
        csvDeserializer = new CsvDeserializer(new InputStreamReader(Files.newInputStream(Paths.get(path)), StandardCharsets.UTF_8));
    }

    @Test
    void deserialize() {
        List<TestData> data = csvDeserializer.deserialize(TestData.class);
        Assertions.assertNotNull(data);
        Assertions.assertEquals(129, data.size());
    }

    @Data
    public static class TestData {
        @Column(value = "COORD_REF_SYS_CODE")
        private String coordRefSysCode;
        private String DATUM_CODE;
    }

}