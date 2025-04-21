package com.vire.code.scenario.module.utils;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/11 10:05
 */
@Data
public class ResultJson {
    private Integer errCode;
    private String msg;
    private JSONObject data;

    public boolean isSuccess() {
        return Integer.valueOf(0).equals(errCode);
    }
}
