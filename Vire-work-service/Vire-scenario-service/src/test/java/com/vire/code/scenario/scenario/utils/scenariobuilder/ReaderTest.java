package com.vire.code.scenario.scenario.utils.scenariobuilder;

import com.vire.code.scenario.util.TestUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

class ReaderTest {

    private static Reader reader;

    @BeforeAll
    static void setUp() throws IOException {
        String path = TestUtil.getPath("testData/scenario_import_template.xlsx");
        reader = new Reader(Files.newInputStream(Paths.get(path)));
        Assertions.assertNotNull(reader);
    }

    @Test
    void readScenario() {
        Scenario scenario = reader.readScenario();

        String script = Builder.build(scenario);
        System.out.println(script);
    }
}