package com.vire.code.behavior.entity.req;

import lombok.Data;

@Data
public class SxdScenarioMapParam {

    //地图名称
    private String name;
    //地图类型
    private String type;
    //比例尺
    private String scale;
    //年份
    private String year;
    //范围
    private String range;

}
