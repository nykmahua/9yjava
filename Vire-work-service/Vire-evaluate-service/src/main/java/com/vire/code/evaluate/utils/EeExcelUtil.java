package com.vire.code.evaluate.utils;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.builder.ExcelWriterBuilder;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.fill.FillConfig;
import lombok.SneakyThrows;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EeExcelUtil {
    /**
     * 导出数据到模板
     */
    @SneakyThrows
    public static void exportExcel(OutputStream os, Map<String, Object> map, List<?> data, String tplPath) {
        try (InputStream inputStream = new ClassPathResource(tplPath).getInputStream()) {
            ExcelWriterBuilder writerBuilder = EasyExcel.write(os).withTemplate(inputStream);
            ExcelWriter writer = writerBuilder.build();
            WriteSheet sheet = EasyExcel.writerSheet().build();
            FillConfig fillConfig = FillConfig.builder().forceNewRow(true).autoStyle(true).build();
            writer.fill(map, fillConfig, sheet);
            writer.fill(data, fillConfig, sheet);
            writer.close();
            try {
                os.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * 导出数据到模板
     */
    public static void exportExcel(OutputStream os, List<?> data, String tplPath) {
        exportExcel(os, new HashMap<>(), data, tplPath);
    }
}
