package com.vire.code.task.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.vire.code.base.entity.form.NodeHeartBeatForm;
import com.vire.code.base.entity.form.TaskResultNotifyForm;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/26 11:39
 */
public class TaskExtraUtil {

    public static String updateExtra(TaskResultNotifyForm form, String extra) {
        JSONObject jsonObject;
        if (StringUtils.isBlank(extra)) {
            jsonObject = new JSONObject();
        } else {
            jsonObject = JSON.parseObject(extra);
        }
        if (Objects.nonNull(form.getClockRate())) {
            jsonObject.put("clockRate", form.getClockRate());
        }
        if (Objects.nonNull(form.getScenarioName())) {
            jsonObject.put("scenarioName", form.getScenarioName());
        }
        if (Objects.nonNull(form.getStartupFileName())) {
            jsonObject.put("startupFile", form.getStartupFileName());
        }
        if (Objects.nonNull(form.getScenarioId())) {
            jsonObject.put("scenarioId", form.getScenarioId());
        }
        if (Objects.nonNull(form.getReason())) {
            jsonObject.put("reason", form.getReason());
        }
        return jsonObject.toJSONString();
    }

    public static String updateExtra(NodeHeartBeatForm.TaskHeartBeatInfo form, String extra) {
        JSONObject jsonObject;
        if (StringUtils.isBlank(extra)) {
            jsonObject = new JSONObject();
        } else {
            jsonObject = JSON.parseObject(extra);
        }
        if (Objects.nonNull(form.getScenarioName())) {
            jsonObject.put("scenarioName", form.getScenarioName());
        }
        if (Objects.nonNull(form.getStartupFileName())) {
            jsonObject.put("startupFile", form.getStartupFileName());
        }
        if (Objects.nonNull(form.getScenarioId())) {
            jsonObject.put("scenarioId", form.getScenarioId());
        }
        return jsonObject.toJSONString();
    }

    public static String getTaskName(TaskResultNotifyForm form) {
        if (StringUtils.isNotBlank(form.getScenarioName())) {
            return "[" + form.getScenarioName() + "]" + form.getTaskId();
        } else {
            return "Task" + form.getTaskId();
        }
    }

    public static String getTaskShowName(TaskResultNotifyForm form) {
        if (StringUtils.isNotBlank(form.getScenarioName())) {
            return form.getScenarioName();
        } else {
            return "Task";
        }
    }
}
