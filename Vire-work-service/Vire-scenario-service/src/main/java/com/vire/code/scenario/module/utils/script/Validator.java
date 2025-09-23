package com.vire.code.scenario.module.utils.script;

import cn.hutool.core.date.StopWatch;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.*;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
public class Validator {

    private final String ewxBinPath;

    public Validator(String ewxBinPath) {
        if (ewxBinPath == null) {
            ewxBinPath = "";
        }
        this.ewxBinPath = ewxBinPath;
    }

    public String validate(String entryFile) {
        StopWatch watch = new StopWatch();
        watch.start("脚本校验");

        ProcessBuilder builder = new ProcessBuilder(ewxBinPath);
        Path path = Paths.get(ewxBinPath, "DASIM.Mission");

        String dir = FilenameUtils.getFullPath(entryFile);

        builder.directory(new File(dir));
        builder.command(path.toAbsolutePath().toString(), "-es", new File(entryFile).getAbsolutePath());
        builder.redirectErrorStream(true);

        try {
            log.info("starting process: command:{},workdir:{}", StringUtils.join(builder.command(), " "), dir);
            Process process = builder.start();

            InputStream input = process.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(input));

            String errorFlag = "***** ERROR:";

            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
                int i = StringUtils.indexOf(line, errorFlag);
                if (i != -1) {
                    return StringUtils.substring(line, i + errorFlag.length() + 1);
                }
            }
        } catch (IOException e) {
            log.error("脚本校验出错", e);
            throw new ServiceException("脚本校验出错");
        } finally {
            watch.stop();
            log.info("脚本校验耗时：{} ms", watch.getTotalTimeMillis());
        }

        return null;
    }

}
