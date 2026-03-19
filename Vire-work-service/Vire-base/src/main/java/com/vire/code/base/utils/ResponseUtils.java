package com.vire.code.base.utils;

import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;

public class ResponseUtils {

    public static void downloadResponseHeader(String fileName,HttpServletResponse response) throws Exception {
        response.setContentType("application/octet-stream");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition","attachment;filename=\"" + URLEncoder.encode(fileName,"UTF-8"));
    }
}
