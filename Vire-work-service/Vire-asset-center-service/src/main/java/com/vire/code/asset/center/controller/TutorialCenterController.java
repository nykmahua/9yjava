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

package com.vire.code.asset.center.controller;

import com.vire.code.asset.center.service.ITutorialCenterService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;

@Api(value = "教程中心")
@RestController
@RequestMapping("/tutorial-center")
public class TutorialCenterController {

    @Resource
    private ITutorialCenterService tutorialCenterService;

    @GetMapping("/preview")
    @ApiOperation(value = "预览手册")
    public void preview(@RequestParam(value = "keyword") String keyword, HttpServletResponse response) throws Exception {
        tutorialCenterService.preview(keyword, response);
    }
}
