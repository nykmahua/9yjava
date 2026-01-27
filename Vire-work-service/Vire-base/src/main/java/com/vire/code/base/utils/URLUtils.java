package com.vire.code.base.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import com.vire.code.exception.ServiceException;

import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.Charset;

public class URLUtils {

    public static String getFileContent(String path) {
        URL url = null;
        try {
            url = new URL(path);
        } catch (MalformedURLException e) {
            e.printStackTrace();
        }
        if (ObjectUtil.isNull(url)) {
            throw new ServiceException("获取文件失败");
        }
        return FileUtil.readString(url, Charset.defaultCharset());
    }
}
