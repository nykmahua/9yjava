package com.vire.code.scenario.scenario.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sun.org.apache.bcel.internal.generic.NEW;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.SetEventItemReq;
import com.vire.code.scenario.scenario.entity.model.EvtParesContent;
import com.vire.code.scenario.scenario.entity.vo.EvtObjectVo;
import com.vire.code.scenario.scenario.entity.vo.EvtPlatVo;
import com.vire.code.scenario.scenario.entity.vo.ReqEvtContentVo;
import com.vire.code.scenario.scenario.service.IEvtParesContentService;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import org.apache.commons.lang.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/event")
@Api(value = "evt事件阅读器", tags = "evt事件阅读器")
public class EvtParesContentController {

    @Resource
    private IEvtParesContentService iEvtParesContentService;

    @ApiOperation("evt事件阅读器")
    @PostMapping("/getEvtContent")
    public Result<Page<EvtObjectVo>> getEvtContent(@RequestBody ReqEvtContentVo evtContentVo) {
        if (StringUtils.isEmpty(evtContentVo.getEvtId())) {
            return Result.fail("缺少evt文件列表id");
        }

        return Result.success(iEvtParesContentService.getEvtContent(evtContentVo));
    }


    @ApiOperation("查询evt平台统计")
    @PostMapping("/getEvtPlatList")
    public Result<List<EvtPlatVo>> getEvtPlatList(@RequestBody ReqEvtContentVo evtContentVo) {
        return Result.success(iEvtParesContentService.getEvtPlatList(evtContentVo));
    }
}
