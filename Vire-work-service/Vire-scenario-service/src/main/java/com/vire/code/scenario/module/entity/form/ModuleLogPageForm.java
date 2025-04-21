package com.vire.code.scenario.module.entity.form;

import com.vire.code.entity.form.BaseQueryForm;
import io.swagger.annotations.ApiModel;

import java.io.Serializable;

/**
 * <p>
 * 编辑表单对象
 * </p>
 *
 * @author vire
 * @since 2024-04-16 15:16:39
 */
@ApiModel(value = "模型日志分页查询对象", description = "编辑表单")
public class ModuleLogPageForm extends BaseQueryForm implements Serializable {

    private static final long serialVersionUID = 1L;

    private String logType;

    private String content;


    public String getLogType() {
        return logType;
    }

    public ModuleLogPageForm setLogType(String logType) {
        this.logType = logType;
        return this;
    }

    public String getContent() {
        return content;
    }

    public ModuleLogPageForm setContent(String content) {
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
}
