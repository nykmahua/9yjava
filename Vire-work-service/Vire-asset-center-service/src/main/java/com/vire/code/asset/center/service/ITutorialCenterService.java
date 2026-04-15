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

package com.vire.code.asset.center.service;

import javax.servlet.http.HttpServletResponse;

public interface ITutorialCenterService {

    /**
     * 预览手册
     *
     * @param keyword  关键字
     * @param response 响应
     */
    void preview(String keyword, HttpServletResponse response) throws Exception;
}
