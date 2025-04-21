package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;

import java.io.Serializable;

/**
 * <p>
 * 插入表单对象
 * </p>
 *
 * @author vire
 * @since 2024-04-16 15:16:39
 */
@ApiModel(value = "模型日志查询对象", description = "插入表单")
public class ModuleLogForm implements Serializable {

    private static final long serialVersionUID = 1L;


    private String logType;

    private String content;


    public String getLogType() {
        return logType;
    }

    public ModuleLogForm setLogType(String logType) {
        this.logType = logType;
        return this;
    }

    public String getContent() {
        return content;
    }

    public ModuleLogForm setContent(String content) {
        this.content = content;
        return this;
    }

    @Override
    public String toString() {
        return "ModelSystemLog{" +
                ", logType = " + logType +
                ", content = " + content +
                "}";
    }

    public ModuleLogForm() {
    }

    public ModuleLogForm(String logType, String content) {
        this.logType = logType;
        this.content = content;
    }
}
