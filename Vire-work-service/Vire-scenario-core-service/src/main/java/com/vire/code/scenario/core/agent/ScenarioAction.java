/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.scenario.core.agent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class ScenarioAction {

    @JsonProperty("动作")
    private String action;

    @JsonProperty("目标")
    private String target;

    @JsonProperty("实体")
    private List<Entity> entities;

    @JsonProperty("部署位置")
    private List<Position> positions;

    @JsonProperty("航路信息")
    private List<Route> routes;

    @JsonProperty("行动策略")
    private List<Strategy> strategies;

    @JsonProperty("仿真配置信息")
    private Simulation simulation;

    @Data
    public static class Entity {

        @JsonProperty(value = "名称")
        private String name;

        @JsonProperty(value = "数量")
        private String count;

    }

    @Data
    public static class Position {

        @JsonProperty(value = "实体")
        private String entityName;

        @JsonProperty(value = "地点")
        private String position;

    }

    @Data
    public static class Route {

        @JsonProperty(value = "实体")
        private String entityName;

        @JsonProperty(value = "航路点")
        private List<String> waypoints;

    }

    @Data
    public static class Strategy {

        @JsonProperty(value = "实体")
        private String entityName;

        @JsonProperty(value = "策略")
        private String name;

        @JsonProperty(value = "描述")
        private String description;

    }

    @Data
    public static class Simulation {

        @JsonProperty(value = "仿真时间")
        private String endTime;

        @JsonProperty(value = "是否生成仿真记录")
        private String recordReplay;

        @JsonProperty(value = "是否采集仿真事件")
        private String collectEvents;

    }

    public boolean isAdd() {
        return action != null && action.equals("增加");
    }

    public boolean isModify() {
        return action != null && action.equals("修改");
    }

    public boolean isDelete() {
        return action != null && action.equals("删除");
    }

}
