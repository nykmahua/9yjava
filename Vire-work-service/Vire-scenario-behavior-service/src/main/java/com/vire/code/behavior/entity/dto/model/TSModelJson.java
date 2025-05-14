package com.vire.code.behavior.entity.dto.model;

import com.alibaba.fastjson.JSONArray;
import lombok.Data;

import java.util.List;

/**
 * 给态势的模型json
 */
@Data
public class TSModelJson {

    private String name;

    private JSONArray parameters;

    private List<TSModelJson> mount;

}
