package com.vire.code.evaluate.evaluatecalc;

import com.vire.code.evaluate.config.PythonConfig;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

class FormulaTest {

    @BeforeEach
    void setUp() {
        new PythonConfig().setPythonBin("python");
    }

    @Test
    void calcPythonListShouldUseNamedArgumentsAndReturnAllResults() {
        String script = "def main(a, b, c, d):\n" +
                "    return (a + b + c + d) / 4";

        Map<String, Object> first = new LinkedHashMap<>();
        first.put("d", 4);
        first.put("b", 2);
        first.put("a", 1);
        first.put("c", 3);

        Map<String, Object> second = new LinkedHashMap<>();
        second.put("c", 6);
        second.put("a", 2);
        second.put("d", 8);
        second.put("b", 4);

        List<Double> result = Formula.calcPythonList(script, Arrays.asList(first, second));

        Assertions.assertEquals(Arrays.asList(2.5D, 5D), result);
    }
}
