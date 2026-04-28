/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.scenario.scenario.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.exec.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class GraphvizProUtil {

    public static String GRAPHVIZ_PRO_HOME;

    @Value("${graphviz-pro}")
    public void setGRAPHVIZ_PRO(String graphvizProHome) {
        GRAPHVIZ_PRO_HOME = graphvizProHome;
    }

    public static boolean exec(String scriptPath, String... args) {
        ByteArrayOutputStream stdout = new ByteArrayOutputStream();
        ByteArrayOutputStream stderr = new ByteArrayOutputStream();

        try {
            CommandLine cmd = new CommandLine(GRAPHVIZ_PRO_HOME + "/venv/Scripts/python");
            cmd.addArgument(scriptPath);
            if (args != null) {
                for (String arg : args) {
                    cmd.addArgument(arg, false);
                }
            }

            PumpStreamHandler streamHandler = new PumpStreamHandler(stdout, stderr);
            ExecuteWatchdog watchdog = new ExecuteWatchdog(60000);

            DefaultExecutor executor = new DefaultExecutor();
            executor.setStreamHandler(streamHandler);
            executor.setWorkingDirectory(new File(GRAPHVIZ_PRO_HOME + "/venv/Scripts/"));
            executor.setWatchdog(watchdog);
            executor.setExitValue(0);

            Map<String, String> env = new HashMap<>(System.getenv());
            env.put("PATH", GRAPHVIZ_PRO_HOME + "/bin;" + env.get("PATH"));

            long start = System.currentTimeMillis();
            int exitCode = executor.execute(cmd, env);
            long cost = System.currentTimeMillis() - start;

            log.info("执行脚本{}成功, 退出码:{}, 耗时:{}ms", scriptPath, exitCode, cost);

            return true;
        } catch (ExecuteException e) {
            log.error("执行失败", e);
            log.info("stdout:{}", toString(stdout));
            log.info("stderr:{}", toString(stderr));
            return false;
        } catch (Exception e) {
            log.error("执行异常", e);
            return false;
        }
    }

    private static String toString(ByteArrayOutputStream out) {
        try {
            return out.toString("UTF-8");
        } catch (Exception e) {
            return "";
        }
    }

}
