package com.vire.code.evaluate.entity.dto;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.enums.SystemErrorType;

/**
 * 接收其他接口的数据，并保留data部分为json字符串
 *
 * @author limeijin@vire.cn
 * @since 2024/8/14 14:29
 */
public class ResultJsonDto {
    public static final Integer SUCCESSFUL_CODE = SystemErrorType.SYSTEM_SUCCESS.getCode();

    /**
     * 响应编码
     */
    private Integer code;

    /**
     * 响应消息
     */
    private String msg;

    /**
     * 响应数据，返回数据信息
     */
    private JsonNode data;

    /**
     * 判断是否成功，用于内部处理
     *
     * @return true:处理成功，false：处理失败
     */
    @JsonIgnore
    @JSONField(serialize = false, deserialize = false)
    public boolean isSuccess() {
        return SUCCESSFUL_CODE.equals(this.code);
    }

    /**
     * 判断是否失败，用于内部处理
     *
     * @return true:处理失败，false：处理成功
     */
    @JsonIgnore
    @JSONField(serialize = false, deserialize = false)
    public boolean isFail() {
        return !this.isSuccess();
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public JsonNode getData() {
        return data;
    }

    public ResultJsonDto setData(JsonNode data) {
        this.data = data;
        return this;
    }
}
