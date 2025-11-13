package com.vire.code.evaluate.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.evaluate.config.PythonConfig;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

class PythonUtilTest {

    @Test
    void execute() {
        PythonConfig config = new PythonConfig();
        config.setPythonBin("python");

        String script = "def main(args): " +
                "return args";

        Assertions.assertDoesNotThrow(() -> {
            List<JsonNode> nodes = PythonUtil.execute(script, 1);
            Assertions.assertNotNull(nodes);
            Assertions.assertEquals(1, nodes.size());
            Assertions.assertEquals(1, nodes.get(0).asInt());
        });
    }

}