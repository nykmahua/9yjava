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

package com.vire.code.scenario.common.license;

import com.vire.code.base.utils.ExecUtil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.StringTokenizer;
import java.util.stream.Stream;

public class SerialNumberUtil {

    public static String getSerialNumber(long id) {
        String machineId = getMachineId();
        machineId = machineId + id;
        byte[] digest = md5(machineId.getBytes());
        byte[] five = Arrays.copyOfRange(digest, 9, 12);
        return group3(toHexUpper(five));
    }

    public static String getMachineId() {
        String osName = System.getProperty("os.name").toLowerCase();
        boolean isWindows = osName.contains("win");

        String deviceId;
        if (isWindows) {
            String wmicPath = Stream.of("C:\\Windows\\System32\\wbem\\WMIC.exe", "C:\\Windows\\SysWOW64\\wbem\\WMIC.exe").filter((e) -> Files.exists(Paths.get(e), new LinkOption[0])).findFirst().orElse("wmic");
            String uuid = execute(wmicPath + " csproduct get uuid");
            String cpuId = execute(wmicPath + " cpu get ProcessorId");
            deviceId = uuid + cpuId;
        } else {
            String machineId = execute(new String[]{"cat", "/etc/machine-id"});
            String cpuId = execute(new String[]{"/bin/sh", "-c", "cat /proc/cpuinfo | grep -E \"processor|vendor_id|cpu family|model|model name\""});
            deviceId = machineId + cpuId;
        }

        return deviceId;
    }

    private static byte[] md5(byte[] data) {
        try {
            return MessageDigest.getInstance("MD5").digest(data);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("MD5 not supported");
        }
    }

    private static String toHexUpper(byte[] data) {
        StringBuilder sb = new StringBuilder(data.length * 2);
        for (byte b : data) sb.append(String.format("%02X", b));
        return sb.toString();
    }

    private static String group3(String text) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i += 3) {
            if (i > 0) sb.append('-');
            sb.append(text.toUpperCase(), i, i + 3);
        }
        return sb.toString();
    }

    private static String execute(String command) {
        StringTokenizer tokenizer = new StringTokenizer(command);
        String[] commandArray = new String[tokenizer.countTokens()];
        for (int i = 0; tokenizer.hasMoreTokens(); ++i) {
            commandArray[i] = tokenizer.nextToken();
        }
        return execute(commandArray);
    }

    private static String execute(String[] commandArray) {
        StringBuilder builder = new StringBuilder();
        try {
            int i = ExecUtil.exec(commandArray, null, null, 10, "获取设备码", builder);
            if (i != 0) {
                throw new RuntimeException("指令调用失败");
            } else {
                return builder.toString();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
