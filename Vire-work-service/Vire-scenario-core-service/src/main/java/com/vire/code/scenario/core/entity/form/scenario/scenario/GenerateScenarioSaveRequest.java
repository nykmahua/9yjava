package com.vire.code.scenario.core.entity.form.scenario.scenario;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.vire.code.scenario.core.entity.vo.scenario.Point;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value = "保存想定模型")
@JsonIgnoreProperties(ignoreUnknown = true)
public class GenerateScenarioSaveRequest {

    @ApiModelProperty(value = "想定数据")
    private ScenarioModel scenario;

    @ApiModelProperty(value = "平台数据")
    private List<PlatformModel> platformList;

    @ApiModelProperty(value = "全局路径规划")
    private List<RouteModel> routeList;

    @ApiModelProperty(value = "全局区域规划")
    private List<AreaModel> areaList;

    @ApiModelProperty(value = "指挥链")
    private List<CommandChainModel> commandChainList;

    @ApiModelProperty(value = "环境")
    private EnvironmentModel environment;

    @ApiModelProperty(value = "网络")
    private List<NetworkModel> networkCommList;

    @ApiModelProperty(value = "事件模型")
    private EventModel eventModel;

    @Data
    @ApiModel(value = "想定模型")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ScenarioModel {

        @ApiModelProperty(value = "想定名称")
        private String scenarioName;

        @ApiModelProperty(value = "所属项目")
        private Long groupId;

        @ApiModelProperty(value = "想定描述")
        private String description;
    }

    @Data
    @ApiModel(value = "平台模型")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PlatformModel {

        @ApiModelProperty(value = "平台名称")
        private String platformName;

        @ApiModelProperty(value = "平台类型")
        private String platformTypeName;

        @ApiModelProperty(value = "阵营")
        private String camp;

        @ApiModelProperty(value = "经度")
        private BigDecimal longitude;

        @ApiModelProperty(value = "经度单位")
        private String longitudeUnit;

        @ApiModelProperty(value = "纬度")
        private BigDecimal latitude;

        @ApiModelProperty(value = "纬度单位")
        private String latitudeUnit;

        @ApiModelProperty(value = "高度")
        private BigDecimal altitude;

        @ApiModelProperty(value = "高度单位")
        private String altitudeUnit;

        @ApiModelProperty(value = "高度参考")
        private String altitudeReference;

        @ApiModelProperty(value = "偏航角")
        private BigDecimal heading;

        @ApiModelProperty(value = "偏航角单位")
        private String headingUnit;

        @ApiModelProperty(value = "滚转角")
        private BigDecimal roll;

        @ApiModelProperty(value = "滚转角单位")
        private String rollUnit;

        @ApiModelProperty(value = "俯仰角")
        private BigDecimal pitch;

        @ApiModelProperty(value = "俯仰角单位")
        private String pitchUnit;

        @ApiModelProperty(value = "平台组件")
        private List<PlatformComponentModel> platformComponentList;

        @ApiModelProperty(value = "平台内部总线")
        private List<ComponentInternalLinkModel> componentInternalLinkList;

        @ApiModelProperty(value = "平台外部链接")
        private ComponentExternalLinkModel componentExternalLinkModel;

        @ApiModelProperty(value = "平台路径规划")
        private List<RouteModel> routeList;

        @ApiModelProperty(value = "行为")
        private List<Behavior> behaviorList;
    }

    @Data
    @ApiModel(value = "平台组件模型")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PlatformComponentModel {

        @ApiModelProperty(value = "组件分类")
        private String componentCategory;

        @ApiModelProperty(value = "组件类型")
        private String componentType;

        @ApiModelProperty(value = "组件名称")
        private String componentName;
    }

    @Data
    @ApiModel(value = "组件内部总线模型")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ComponentInternalLinkModel {

        @ApiModelProperty(value = "链接组件名称")
        private String componentName;

        @ApiModelProperty(value = "被链接组件名称")
        private String linkComponentName;
    }

    @Data
    @ApiModel(value = "组件外部链接模型")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ComponentExternalLinkModel {

        @ApiModelProperty(value = "发送到指挥链")
        private List<ExternalLinkCommandChainModel> externalLinkCommandChainList;

        @ApiModelProperty(value = "发送到平台")
        private List<ExternalLinkPlatformModel> externalLinkPlatformList;

        @ApiModelProperty(value = "发送到指定IP")
        private List<ExternalLinkAssignIPModel> externalLinkAssignIPList;

        @ApiModelProperty(value = "发送到组")
        private List<ExternalLinkGroupModel> externalLinkGroupList;
    }

    @Data
    @ApiModel(value = "路径规划模型")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RouteModel {

        @ApiModelProperty(value = "路径名称")
        private String routeName;

        @ApiModelProperty(value = "航点信息")
        private List<WaypointModel> waypointList;
    }

    @Data
    @ApiModel(value = "路径规划航点模型")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class WaypointModel {

        @ApiModelProperty(value = "航点名称")
        private String waypointName;

        @ApiModelProperty(value = "经度")
        private BigDecimal longitude;

        @ApiModelProperty(value = "纬度")
        private BigDecimal latitude;

        @ApiModelProperty(value = "高度")
        private BigDecimal altitude;

        @ApiModelProperty(value = "高度单位")
        private String altitudeUnit;

        @ApiModelProperty(value = "速度")
        private BigDecimal speed;

        @ApiModelProperty(value = "速度单位")
        private String speedUnit;
    }

    @Data
    @ApiModel(value = "区域模型")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AreaModel {

        @ApiModelProperty(value = "区域名称")
        private String areaName;

        @ApiModelProperty(value = "区域类型")
        private String areaType;

        @ApiModelProperty(value = "最小高度")
        private BigDecimal minAltitude;

        @ApiModelProperty(value = "最小高度单位")
        private String minAltitudeUnit;

        @ApiModelProperty(value = "最大高度")
        private BigDecimal maxAltitude;

        @ApiModelProperty(value = "最大高度单位")
        private String maxAltitudeUnit;

        @ApiModelProperty("方位角")
        private BigDecimal azimuth;

        @ApiModelProperty("方位角单位")
        private String azimuthUnit;

        @ApiModelProperty("填充颜色")
        private String fillColor;

        @ApiModelProperty("边界颜色")
        private String boundaryColor;

        @ApiModelProperty(value = "中心经度")
        private BigDecimal centerLongitude;

        @ApiModelProperty(value = "中心纬度")
        private BigDecimal centerLatitude;

        @ApiModelProperty(value = "最大半径")
        private BigDecimal maximumRadius;

        @ApiModelProperty(value = "最大半径单位")
        private String maximumRadiusUnit;

        @ApiModelProperty(value = "最小半径")
        private BigDecimal minimumRadius;

        @ApiModelProperty(value = "最小半径单位")
        private String minimumRadiusUnit;

        @ApiModelProperty(value = "横轴长度")
        private BigDecimal horizontalLength;

        @ApiModelProperty(value = "横轴长度单位")
        private String horizontalLengthUnit;

        @ApiModelProperty(value = "纵轴长度")
        private BigDecimal verticalLength;

        @ApiModelProperty(value = "纵轴长度单位")
        private String verticalLengthUnit;

        @ApiModelProperty(value = "起始角度")
        private BigDecimal startAngle;

        @ApiModelProperty(value = "起始角度单位")
        private String startAngleUnit;

        @ApiModelProperty(value = "终止角度")
        private BigDecimal endAngle;

        @ApiModelProperty(value = "终止角度单位")
        private String endAngleUnit;

        @ApiModelProperty(value = "边界点")
        private List<Point> boundaryPoint;
    }

    @Data
    @ApiModel(value = "环境模型")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EnvironmentModel {

        @ApiModelProperty("地表覆盖")
        private String landCover;

        @ApiModelProperty("地形")
        private String terrain;

        @ApiModelProperty("海况")
        private String seaState;

        @ApiModelProperty("风速")
        private BigDecimal windSpeed;

        @ApiModelProperty("风向")
        private BigDecimal windDirection;

        @ApiModelProperty("云层范围最大值")
        private BigDecimal cloudRangeMax;

        @ApiModelProperty("云层范围最小值")
        private BigDecimal cloudRangeMin;

        @ApiModelProperty("含水密度")
        private BigDecimal waterDensity;

        @ApiModelProperty("降雨高度")
        private BigDecimal rainfallHeight;

        @ApiModelProperty("降雨速度")
        private BigDecimal rainfallRate;
    }

    @Data
    @ApiModel(value = "指挥链模型")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CommandChainModel {

        @ApiModelProperty(value = "指挥链名称")
        private String commandChainName;

        @ApiModelProperty(value = "指挥链平台结构数据")
        private CommandChainPlatformModel commandChainPlatformModel;
    }

    @Data
    @ApiModel(value = "指挥链平台关系模型")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CommandChainPlatformModel {

        @ApiModelProperty(value = "指挥官(平台名称)")
        private String commander;

        @ApiModelProperty(value = "子级")
        private List<CommandChainPlatformModel> children;
    }

    @Data
    @ApiModel(value = "网络模型")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class NetworkModel {

        @ApiModelProperty(value = "网络名称")
        private String networkName;

        @ApiModelProperty(value = "网络类型")
        private String networkType;

        @ApiModelProperty(value = "网络下通信设备")
        private List<NetworkCommModel> networkCommList;

    }

    @Data
    @ApiModel(value = "网络下通信设备模型")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class NetworkCommModel {

        @ApiModelProperty(value = "平台名称")
        private String platformName;

        @ApiModelProperty(value = "设备名称")
        private String componentName;

    }

    @Data
    @ApiModel(value = "外部链接发送到指挥链模型")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ExternalLinkCommandChainModel {

        @ApiModelProperty(value = "处理器")
        private String processor;

        @ApiModelProperty(value = "发送设备")
        private String sendEquipment;

        @ApiModelProperty(value = "指挥链")
        private String commandChain;

        @ApiModelProperty(value = "指挥层级")
        private String commandLevel;

        @ApiModelProperty(value = "接收设备")
        private String receiveEquipment;
    }

    @Data
    @ApiModel(value = "外部链接发送到平台模型")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ExternalLinkPlatformModel {

        @ApiModelProperty(value = "处理器")
        private String processor;

        @ApiModelProperty(value = "发送设备")
        private String sendEquipment;

        @ApiModelProperty(value = "目的平台")
        private String purposePlatform;

        @ApiModelProperty(value = "接收设备")
        private String receiveEquipment;
    }

    @Data
    @ApiModel(value = "外部链接发送到指定IP模型")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ExternalLinkAssignIPModel {

        @ApiModelProperty(value = "处理器")
        private String processor;

        @ApiModelProperty(value = "发送设备")
        private String sendEquipment;

        @ApiModelProperty(value = "IP地址")
        private String ipAddress;
    }

    @Data
    @ApiModel(value = "发送到组模型")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ExternalLinkGroupModel {

        @ApiModelProperty(value = "处理器")
        private String processor;

        @ApiModelProperty(value = "发送设备")
        private String sendEquipment;

        @ApiModelProperty(value = "组")
        private String group;
    }

    @Data
    @ApiModel(value = "事件模型")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EventModel {

        @ApiModelProperty(value = "通用参数配置")
        private GeneralConfigModel generalConfig;

        @ApiModelProperty(value = "事件配置")
        private ConfigModel config;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GeneralConfigModel {

        @ApiModelProperty(value = "开始日期")
        private String startDate;

        @ApiModelProperty(value = "开始时间")
        private String startTime;

        @ApiModelProperty(value = "结束时间")
        private String endTime;

        @ApiModelProperty(value = "结束时间单位")
        private String endTimeUnit;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ConfigModel {

        @ApiModelProperty(value = "打印单行每事件")
        private Boolean printSingleLinePerEvent;

        @ApiModelProperty(value = "文件名称")
        private String file;

        @ApiModelProperty(value = "打印ECI位置")
        private Boolean printEciLocations;

        @ApiModelProperty(value = "刷新输出")
        private Boolean flushOutput;

        @ApiModelProperty(value = "打印失败的传感器检测尝试")
        private Boolean printFailedSensorDetectionAttempts;

        @ApiModelProperty(value = "打印CG偏离距离")
        private Boolean printCgMissDistance;

        @ApiModelProperty(value = "经纬度格式")
        private String latLonFormat;

        @ApiModelProperty(value = "打印失败的消息传递尝试")
        private Boolean printFailedMessageDeliveryAttempts;

        @ApiModelProperty(value = "打印轨道协方差")
        private Boolean printTrackCovariance;

        @ApiModelProperty(value = "打印轨道在消息中")
        private Boolean printTrackInMessage;

        @ApiModelProperty(value = "打印轨道残差协方差")
        private Boolean printTrackResidualCovariance;

        @ApiModelProperty(value = "时间格式")
        private String timeFormat;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Behavior {

        @ApiModelProperty(value = "行为树名称")
        private String behaviorType;

        @ApiModelProperty(value = "行为树类型;行为树")
        private String behaviorForm;

    }

}
