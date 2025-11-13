package com.vire.code.evaluate.utils;

import cn.hutool.core.io.FileUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.base.utils.ExecUtil;
import com.vire.code.evaluate.config.PythonConfig;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Collections;
import java.util.List;

@Slf4j
public class PythonUtil {
    private static final String template = "" +
            "# -*- coding: utf-8 -*-\n" +
            "import json\n" +
            "\n" +
            "${USER_DEFINED_SCRIPT}" +
            "\n" +
            "def __readInput():\n" +
            "    inputPath = \"${INPUT_PATH}\"\n" +
            "    with open(inputPath, \"r\", encoding=\"utf-8\") as f:\n" +
            "        data = json.load(f)\n" +
            "    return data\n" +
            "    \n" +
            "def __writeOutput(output):\n" +
            "    outputPath = \"${OUTPUT_PATH}\"\n" +
            "    with open(outputPath, \"w\", encoding=\"utf-8\") as f:\n" +
            "        json.dump(output, f, ensure_ascii=False, indent=4)\n" +
            "\n" +
            "__input = __readInput()\n" +
            "__output = main(__input)\n" +
            "__writeOutput(__output)";

    public static List<JsonNode> execute(String userDefinedScript, Object... args) {
        String inputPath = writeInput(args);
        String outputPath = FileUtil.createTempFile().getAbsolutePath();
        String executeScriptPath = makeScript(userDefinedScript, inputPath, outputPath);
        try {
            StringBuilder result = new StringBuilder();
            String pythonBin = PythonConfig.getPythonBin();
            String command = pythonBin + " " + executeScriptPath;
            ExecUtil.exec(command, null, null, 60, "python", result);
            return readOutput(outputPath);
        } catch (Exception e) {
            log.error("执行错误", e);
            throw new ServiceException("执行错误");
        } finally {
            FileUtils.deleteQuietly(new File(executeScriptPath));
            FileUtils.deleteQuietly(new File(outputPath));
            FileUtils.deleteQuietly(new File(inputPath));
        }
    }

    private static String makeScript(String userDefinedScript, String inputPath, String outputPath) {
        inputPath = StringUtils.replace(inputPath, "\\", "/");
        outputPath = StringUtils.replace(outputPath, "\\", "/");

        String executeScript = StringUtils.replaceEachRepeatedly(template, new String[]{
                "${USER_DEFINED_SCRIPT}", "${INPUT_PATH}", "${OUTPUT_PATH}"
        }, new String[]{userDefinedScript, inputPath, outputPath});

        File file = FileUtil.createTempFile(".py", true);
        try {
            FileUtils.writeStringToFile(file, executeScript, "UTF-8");
        } catch (IOException e) {
            log.error("脚本文件写入失败", e);
            throw new ServiceException("脚本文件写入失败");
        }

        return file.getAbsolutePath();
    }

    private static String writeInput(Object... args) {
        File file = FileUtil.createTempFile(".json", false);
        ObjectMapper mapper = new ObjectMapper();
        try {
            mapper.writeValue(file, args);
        } catch (IOException e) {
            log.error("输入文件写入失败", e);
        }
        return file.getAbsolutePath();
    }

    private static List<JsonNode> readOutput(String outputPath) {
        File file = new File(outputPath);
        if (!file.exists()) {
            return Collections.emptyList();
        }
        try (InputStream is = Files.newInputStream(file.toPath())) {
            if (is.available() == 0) {
                return Collections.emptyList();
            }
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(is, new TypeReference<List<JsonNode>>() {
            });
        } catch (Exception e) {
            log.error("输出文件读取失败", e);
            throw new ServiceException("输出文件读取失败");
        }
    }

}
