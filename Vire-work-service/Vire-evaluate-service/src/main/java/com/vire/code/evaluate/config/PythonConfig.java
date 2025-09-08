package com.vire.code.evaluate.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PythonConfig {

    private static String pythonBin;

    @Value("${python.bin}")
    public void setPythonBin(String pythonBin) {
        PythonConfig.pythonBin = pythonBin;
    }

    public static String getPythonBin() {
        return pythonBin;
    }

}
