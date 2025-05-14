package com.vire.code.scenario.scenario.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.vire.code.base.feign.BehaviorFeignClient;
import com.vire.code.base.feign.entity.vo.MAtomicActionSchemeDo;
import com.vire.code.base.utils.ResultHandleUtil;
import com.vire.code.scenario.scenario.entity.dto.BehaviorTreeWithPhaseDto;
import com.vire.code.scenario.scenario.entity.form.TaskAssignForm;
import com.vire.code.scenario.scenario.entity.form.TaskDeleteForm;
import com.vire.code.scenario.scenario.entity.form.TaskReAssignForm;
import com.vire.code.scenario.scenario.entity.vo.BehaviorTreeWithPhaseVo;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class TaskAssignService {

    @Autowired
    private BehaviorFeignClient behaviorFeignClient;

    /**
     * 获取所有的任务行为树
     *
     * @return
     */
    public Map<String, List<BehaviorTreeWithPhaseVo>> allPlatformBehaviorPhases(String scenarioEditId) {
        String result = ScenarioNativeUtil.getInstance().GetPlatsBehaviorTreeLC(ScenarioCacheUtil.getNativeId(scenarioEditId));
        List<BehaviorTreeWithPhaseDto> phaseVos = LibResultUtil.handleList(result, BehaviorTreeWithPhaseDto.class);
        phaseVos = Objects.isNull(phaseVos) ? new ArrayList<>() : phaseVos;
        Map<String, List<BehaviorTreeWithPhaseVo>> target = new HashMap<>();
        for (BehaviorTreeWithPhaseDto dto : phaseVos) {
            List<BehaviorTreeWithPhaseVo> behaviorTree = dto.getPlatBehaviorTree();
            behaviorTree = Objects.isNull(behaviorTree) ? new ArrayList<>() : behaviorTree;
            behaviorTree = behaviorTree.stream().peek(a -> {
                a.setStartTime(dealTimeSection(a.getStartTime()));
                a.setEndTime(dealTimeSection(a.getEndTime()));
            }).filter(a -> Objects.nonNull(a.getStartTime()) && Objects.nonNull(a.getEndTime())).collect(Collectors.toList());
            target.put(dto.getPlatName(), behaviorTree);
        }
        return target;
    }

    private static final Map<String, String> timeUnitMap = new HashMap<String, String>() {
        {
            put("h", "h");
            put("hour", "h");
            put("hours", "h");
            put("hr", "h");
            put("hrs", "h");
            put("min", "m");
            put("mins", "m");
            put("m", "m");
            put("minute", "m");
            put("minutes", "m");
            put("s", "s");
            put("sec", "s");
            put("secs", "s");
            put("seconds", "s");
            put("second", "s");

        }
    };

    private String dealTimeSection(String timeSec) {
        if (Objects.isNull(timeSec)) {
            return null;
        }
        String trim = timeSec.trim();
        String[] split = trim.split("\\s");
        if (split.length > 1) {
            String timeValue = split[0];
            long timeValueLong = Long.parseLong(timeValue);
            String timeUnit = split[1];
            String timeFinal = timeUnitMap.get(timeUnit);
            if ("h".equals(timeFinal)) {
                return timeValueLong * 3600 + "";
            } else if ("m".equals(timeFinal)) {
                return timeValueLong * 60 + "";
            } else {
                return timeValueLong + "";
            }
        } else if (split.length == 1) {
            return split[0];
        } else {
            return null;
        }
    }

    public void reAssign(String scenarioEditId, TaskReAssignForm taskReAssignForm) {
        JSONObject data = new JSONObject();
        data.put("startTime", taskReAssignForm.getStartTime() + " s");
        data.put("endTime", taskReAssignForm.getEndTime() + " s");
        data.put("platformName", taskReAssignForm.getPlatformName());
        data.put("processorName", taskReAssignForm.getBehaviorTreeName());
        String result = ScenarioNativeUtil.getInstance().EditPlatsBehaviorTreeLC(ScenarioCacheUtil.getNativeId(scenarioEditId), JSON.toJSONString(data));
        LibResultUtil.validate(result);
    }

    public void deleteTask(String scenarioEditId, TaskDeleteForm taskDeleteForm) {
        String result = ScenarioNativeUtil.getInstance().DeleteProcessorLC(ScenarioCacheUtil.getNativeId(scenarioEditId), taskDeleteForm.getPlatformName(), taskDeleteForm.getBehaviorTreeName());
        LibResultUtil.validate(result);
    }

    public void taskAssign(String scenarioEditId, TaskAssignForm taskAssignForm) {

        Map<String, String> a = new HashMap<>();
        a.put("actionJson", taskAssignForm.getActionJson());
        MAtomicActionSchemeDo behaviorInfo = ResultHandleUtil.handle(() -> behaviorFeignClient.bak(taskAssignForm.getBehaviorId(), a), "获取行为树信息失败");
        String behaviorRawContent = behaviorInfo.getBakContent();

        Long startTime = taskAssignForm.getStartTime();
        Long endTime = taskAssignForm.getEndTime();
        JSONObject data = new JSONObject();
        data.put("startTime", startTime + " s");
        data.put("endTime", endTime + " s");
        data.put("platformName", taskAssignForm.getPlatformName());
        data.put("procText", behaviorRawContent);
        data.put("processorName", behaviorInfo.getName());
        data.put("label", behaviorInfo.getLabel());
        String result = ScenarioNativeUtil.getInstance().AddProcessorLC(ScenarioCacheUtil.getNativeId(scenarioEditId), JSON.toJSONString(data));
        LibResultUtil.validate(result);
    }
}
