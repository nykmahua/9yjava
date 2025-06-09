package com.vire.code.scenario.calculate.utils;

import java.io.File;

/**
 * @author vire
 * @description:
 * @date : 2022/7/6
 * @Company: vire
 */
public class ResourcePath {

    public static String getCurrentPath(Class<?> cls) {
        //获取jar包所在绝对路径
        String path = cls.getProtectionDomain().getCodeSource().getLocation().getPath();
        path = path.replaceFirst("file:/", "");
        path = path.replaceAll("!/", "");
        if (path.lastIndexOf(File.separator) >= 0) {
            path = path.substring(0, path.lastIndexOf(File.separator));
        }

        if (path.substring(0, 1).equalsIgnoreCase("/")) {
            String osName = System.getProperty("os.name").toLowerCase();
            if (osName.indexOf("window") >= 0) {
                path = path.substring(1);
            }
        }

        return path;
    }
}
