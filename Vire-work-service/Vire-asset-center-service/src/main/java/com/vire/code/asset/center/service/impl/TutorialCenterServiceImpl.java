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

package com.vire.code.asset.center.service.impl;

import com.vire.code.asset.center.enums.TutorialCenterEnum;
import com.vire.code.asset.center.service.ITutorialCenterService;
import com.vire.code.base.utils.ResponseUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.io.OutputStream;

@Service
public class TutorialCenterServiceImpl implements ITutorialCenterService {

    private static final String FILE_PATH = "instruction_manual";

    @Override
    public void preview(String keyword, HttpServletResponse response) throws Exception {
        // 1. 获取文件名称
        String fileName = TutorialCenterEnum.getFileName(keyword);

        // 2. 读取资源文件流
        ClassPathResource resource = new ClassPathResource(FILE_PATH + "/" + fileName);
        InputStream inputStream = resource.getInputStream();

        // 3. 设置响应流
        ResponseUtils.downloadResponseHeader(fileName, response);

        // 4. 写出流
        OutputStream out = response.getOutputStream();
        byte[] buffer = new byte[1024];
        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            out.write(buffer, 0, len);
        }

        inputStream.close();
        out.close();
    }
}
