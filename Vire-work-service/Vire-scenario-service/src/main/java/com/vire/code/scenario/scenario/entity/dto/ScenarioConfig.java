package com.vire.code.scenario.scenario.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ScenarioConfig {

    @ApiModelProperty(value = "显示配置")
    private DisplayConfig display;

    @ApiModelProperty(value = "网格配置")
    private List<GridConfig> gridList;

    @ApiModelProperty(value = "脚本输出目录配置")
    private ScriptOutputDir scriptOutputDir;

    @ApiModelProperty(value = "分布式仿真配置")
    private DisSimulationConfig disSimulation;

    @ApiModelProperty(value = "作战编队/实体")
    private List<FormationAndEntity> formations;

    @ApiModelProperty(value = "部队编制/实体")
    private List<FormationAndEntity> organizations;

    @ApiModelProperty(value = "数据采集方案")
    private List<DataCollectScheme> dataCollectSchemes;

    @ApiModelProperty(value = "兵力编成")
    private List<FormationAndEntity> forceGroups;

    @Data
    public static class DisplayConfig {

        @ApiModelProperty(value = "雷达样式")
        private List<RadarStyle> radarStyles;

    }

    @Data
    public static class RadarStyle {

        @ApiModelProperty(value = "样式名称")
        private String mode;

        @ApiModelProperty(value = "面样式")
        private Style polygon;

        @ApiModelProperty(value = "线样式")
        private Style line;

        @ApiModelProperty(value = "投影样式")
        private Style projection;

        @Data
        public static class Style {

            @ApiModelProperty(value = "是否显示")
            private boolean show;

            @ApiModelProperty(value = "颜色")
            private String color;

        }
    }

    @Data
    public static class ScriptOutputDir {

        @ApiModelProperty(value = "platform输出目录")
        private String platform;

        @ApiModelProperty(value = "mover输出目录")
        private String mover;

        @ApiModelProperty(value = "sensor输出目录")
        private String sensor;

        @ApiModelProperty(value = "weapon输出目录")
        private String weapon;

        @ApiModelProperty(value = "processor输出目录")
        private String processor;

        @ApiModelProperty(value = "comm输出目录")
        private String comm;

        @ApiModelProperty(value = "route输出目录")
        private String route;

        @ApiModelProperty(value = "zone输出目录")
        private String zone;

    }

    @Data
    public static class GridConfig {

        @ApiModelProperty(value = "网格id")
        private String id;

        @ApiModelProperty(value = "网格名称")
        private String name;

        @ApiModelProperty(value = "网格类型")
        private String shape_type;

        @ApiModelProperty(value = "填充色")
        private String fill_color;

        @ApiModelProperty(value = "纬度")
        private String position_lat;

        @ApiModelProperty(value = "经度")
        private String position_lon;

        @ApiModelProperty(value = "网格长度")
        private String cellLength;

        @ApiModelProperty(value = "横轴网格数")
        private Integer xaxisCount;

        @ApiModelProperty(value = "纵轴网格数")
        private Integer yaxisCount;

        @ApiModelProperty(value = "最小高度")
        private String minimum_altitude;

        @ApiModelProperty(value = "最大高度")
        private String maximum_altitude;

        @ApiModelProperty(value = "方位角")
        private String heading;

        @ApiModelProperty(value = "边界色")
        private String line_color;

    }

    @Data
    public static class DisSimulationConfig {

        @ApiModelProperty(value = "启动文件配置")
        private List<Starter> starters;

        @Data
        public static class Starter {
            @ApiModelProperty(value = "阵营")
            private String camp;
            @ApiModelProperty(value = "启动文件路径")
            private String startupPath;
        }

    }

    @Data
    public static class FormationAndEntity {

        @ApiModelProperty("ID")
        private String id;

        @ApiModelProperty("作战编队/作战部队/实体名称")
        private String name;

        @ApiModelProperty("阵营")
        private String side;

        @ApiModelProperty(value = "节点类型", allowableValues = "FORMATION,ENTITY")
        private String type;

        @ApiModelProperty("子节点")
        private List<FormationAndEntity> children;

    }

    @Data
    public static class DataCollectScheme {

        @ApiModelProperty(value = "名称")
        private String name;

        @ApiModelProperty(value = "文件名称")
        private String fileName;

        @ApiModelProperty(value = "启动文件路径")
        private String startupFilePath;

        @ApiModelProperty(value = "启用的指标")
        private List<String> enabledIndexes;

    }

}
