package com.vire.code.scenario.scenario.utils;

import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

class ReviewReportGeneratorTest {

    @Test
    void generateReport() throws Exception {
        InputStream is = new FileInputStream("C:\\Users\\vire\\Workdir\\Temp\\timeline_demo.evt");
        OutputStream os = new FileOutputStream("output.docx");

        WordsUtil wordsUtil = new WordsUtil();
        wordsUtil.setLicense();

        ReviewReportGenerator.generateReport(is, os, "测试报告", "docx", ReviewReportGenerator.REPORT_TYPE_EVENT);
    }

}