package com.vire.code.scenario.scenario.controller;

import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.model.EvtResource;
import com.vire.code.scenario.module.service.IEvtResourceService;
import com.vire.code.scenario.scenario.entity.form.SetEventItemReq;
import com.vire.code.scenario.scenario.entity.vo.EventListVo;
import com.vire.code.scenario.scenario.entity.vo.EventSettingVo;
import com.vire.code.scenario.scenario.entity.vo.EvtObjectVo;
import com.vire.code.scenario.scenario.service.IEventService;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/9 14:38
 */
@RestController
@RequestMapping("/event")
@Api(value = "事件输出", tags = "事件输出")
public class EventController {

    @Resource
    private IEventService iEventService;

    @Resource
    private IEvtResourceService iEvtResourceService;

    @ApiOperation("获取事件列表")
    @GetMapping("/getEventList")
    public Result<EventListVo> getEventList(@RequestParam String scenarioEditId,
                                            @RequestParam String filePath) {
        String res = ScenarioNativeUtil.getInstance().GetEventList(ScenarioCacheUtil.getNativeId(scenarioEditId), filePath);
        EventListVo vo = LibResultUtil.handleObject(res, EventListVo.class);
        return Result.success(vo);
    }

    @ApiOperation("获取事件输出设置列表")
    @GetMapping("/getEventSetting")
    public Result<List<EventSettingVo>> getEventSetting(@RequestParam String scenarioEditId,
                                                        @RequestParam String filePath) {
        String res = ScenarioNativeUtil.getInstance().GetEventSetting(ScenarioCacheUtil.getNativeId(scenarioEditId), filePath);
        List<EventSettingVo> voList = LibResultUtil.handleList(res, EventSettingVo.class);
        return Result.success(voList);
    }


    @ApiOperation("事件输出设置")
    @PostMapping("/setEventItem")
    public Result<String> setEventItem(@Validated @RequestBody SetEventItemReq req) {
        String jsonStr = JacksonUtil.toJsonStr(req);
        String res = ScenarioNativeUtil.getInstance().SetEventItem(ScenarioCacheUtil.getNativeId(req.getScenarioEditId()), jsonStr);
        LibResultUtil.validate(res);
        return Result.success("成功");
    }


    @ApiOperation("读取事件文件获得事件列表")
    @GetMapping("/readEvtFromByRecordId")
    public Result<List<EvtObjectVo>> readEvtFromByRecordId(String id) throws IOException {
        if(StringUtils.isEmpty(id)){
            return Result.fail("缺失 事件列表id");
        }
        EvtResource evtResource = iEvtResourceService.getById(id);
        if(evtResource == null){
            return Result.fail("不存在查询的文件");
        }
        return Result.success(iEventService.readEvtFromByFileId(evtResource.getFileId()));
    }
}
