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
import org.apache.commons.lang3.StringUtils;

import java.util.List;

@Data
public class ScenarioAction {

    @JsonProperty("仿真配置信息")
    private Simulation simulation;

    @JsonProperty("实体信息")
    private List<Entity> entities;

    @Data
    public static class Entity {

        @JsonProperty(value = "操作")
        private String action;

        @JsonProperty(value = "实体名称")
        private String name;

        @JsonProperty(value = "实体类型")
        private String type;

        @JsonProperty(value = "部署位置")
        private String position;

        @JsonProperty("实体路径")
        private Route route;

        @JsonProperty("阵营")
        private String side;

        @JsonProperty("行动策略")
        private List<Strategy> strategies;

        public boolean isAdd() {
            return StringUtils.equalsAny(action, "增加", "新增");
        }

        public boolean isModify() {
            return StringUtils.equals(action, "修改");
        }

        public boolean isRemove() {
            return StringUtils.equals(action, "删除");
        }

    }

    @Data
    public static class Route {

        @JsonProperty(value = "操作")
        private String action;

        @JsonProperty(value = "路径点")
        private List<String> points;

        public boolean isAdd() {
            return StringUtils.equalsAny(action, "增加", "新增");
        }

        public boolean isModify() {
            return StringUtils.equals(action, "修改");
        }

        public boolean isRemove() {
            return StringUtils.equals(action, "删除");
        }

    }

    @Data
    public static class Strategy {

        @JsonProperty(value = "操作")
        private String action;

        @JsonProperty(value = "策略")
        private String name;

        public boolean isAdd() {
            return StringUtils.equalsAny(action, "增加", "新增");
        }

        public boolean isModify() {
            return StringUtils.equals(action, "修改");
        }

        public boolean isRemove() {
            return StringUtils.equals(action, "删除");
        }

    }

    @Data
    public static class Simulation {

        @JsonProperty(value = "仿真时间")
        private String duration;

        @JsonProperty(value = "是否生成仿真记录")
        private String recordReplay;

        @JsonProperty(value = "是否采集仿真事件")
        private String collectEvents;

    }

}
