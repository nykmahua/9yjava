package com.vire.code.asset.center.service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public interface ITutorialCenterService {

    /**
     * 预览手册
     * @param keyword 关键字
     * @param response 响应
     */
    void preview(String keyword, HttpServletResponse response) throws Exception;
}
