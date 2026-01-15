package com.vire.code.scenario.core.entity.vo.scenario.scenario;

import com.vire.code.scenario.core.entity.vo.scenario.Point;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ScenarioExcelVO {

    private String scenarioName;

    private String startTime;

    /**
     * 持续时间
     */
    private String timeDuration;

    /**
     * 兵力实体
     */
    private List<Platform> platformList;

    /**
     * 路径
     */
    private List<Route> routeList;

    @Data
    public static class Platform {

        /**
         * 名称
         */
        private String name;

        /**
         * 阵营
         */
        private String side;

        /**
         * 类型
         */
        private String type;

        /**
         * 纬度
         */
        private String longitude;

        /**
         * 经度
         */
        private String latuate;

        /**
         * 高度
         */
        private String alitude;

        /**
         * 方位角
         */
        private String heading;
    }

    @Data
    public static class Route {

        private String name;

        private String platformName;

        private List<RouteWayPoint> routeWayPoints;

    }

    public static class RouteWayPoint {


    }

    public static class Area {

        private String areaName;

        private String platformName;

        private String areaType;

        private String minimumAltitude;

        private String maximumAltitude;

        private String lineColor;

        private String fillColor;

        private List<Point> point;

        private String centerLocation;

        private String heading;

        private String maximumRadius;

        private String minimumRadius;
    }

}
