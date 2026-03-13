package com.vire.code.scenario.core.enums;

import com.vire.code.scenario.core.constans.EventConstants;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.function.Function;

/**
 * 事件枚举
 */
@Getter
@AllArgsConstructor
public enum EventEnum {

    ALL("all",EventConstants.DEFAULT,"全部"),
    ;

    private final String command;

    private final String defaultValue;

    private final String description;

    @Getter
    @AllArgsConstructor
    public enum EventOutputEnum {
        PRINT_SINGLE_LINE_PER_EVENT("print_single_line_per_event", EventConstants.FALSE,"打印单行每事件"),
        FILE("file",EventConstants.NULL,"文件"),
        PRINT_ECI_LOCATIONS("print_eci_locations",EventConstants.FALSE,"打印ECI位置"),
        FLUSH_OUTPUT("flush_output",EventConstants.FALSE,"刷新输出"),
        PRINT_FAILED_SENSOR_DETECTION_ATTEMPTS("print_failed_sensor_detection_attempts",EventConstants.TRUE,"打印失败的传感器检测尝试"),
        PRINT_CG_MISS_DISTANCE("print_cg_miss_distance",EventConstants.FALSE,"打印CG偏离距离"),
        LAT_LON_FORMAT("lat_lon_format",EventConstants.LONGITUDE_AND_LATITUDE_FORMAT,"经纬度格式"),
        PRINT_FAILED_MESSAGE_DELIVERY_ATTEMPTS("print_failed_message_delivery_attempts",EventConstants.TRUE,"打印失败的消息传递尝试"),
        PRINT_TRACK_COVARIANCE("print_track_covariance",EventConstants.FALSE,"打印轨道协方差"),
        PRINT_TRACK_IN_MESSAGE("print_track_in_message",EventConstants.FALSE,"打印轨道在消息中"),
        PRINT_TRACK_RESIDUAL_COVARIANCE("print_track_residual_covariance",EventConstants.FALSE,"打印轨道残差协方差"),
        TIME_FORMAT("time_format",EventConstants.TIME_FORMAT,"时间格式"),

        ;

        private final String command;

        private final String defaultValue;

        private final String description;
    }

    @Getter
    @AllArgsConstructor
    public enum EventParameterEnum {

        ALTERNATE_LOCATIONS_INITIALIZED("ALTERNATE_LOCATIONS_INITIALIZED",EventConstants.DEFAULT,"备用位置初始化"),
        BM_ASSIGNMENT_CREATION("BM_ASSIGNMENT_CREATION",EventConstants.DEFAULT,"任务分配创建"),
        BM_ASSIGNMENT_STATUS("BM_ASSIGNMENT_STATUS",EventConstants.DEFAULT,"任务分配状态"),
        BM_ASSIGNMENT_CANCEL("BM_ASSIGNMENT_CANCEL",EventConstants.DEFAULT,"任务分配取消"),
        BM_CANTCO_ASSIGNMENT("BM_CANTCO_ASSIGNMENT",EventConstants.DEFAULT,"无法分配任务"),
        BM_ALLOCATE("BM_ALLOCATE",EventConstants.DEFAULT,"分配资源"),
        BM_SENSOR_CUE("BM_SENSOR_CUE",EventConstants.DEFAULT,"传感器提示"),
        BM_SENSOR_DROP_CUE("BM_SENSOR_DROP_CUE",EventConstants.DEFAULT,"传感器丢弃提示"),
        BM_SENSOR_TRACKING("BM_SENSOR_TRACKING",EventConstants.DEFAULT,"传感器跟踪"),
        BM_AI_ADD_BEHAVIOR("BM_AI_ADD_BEHAVIOR",EventConstants.DEFAULT,"添加AI行为"),
        BM_AI_TAKE_ACTION("BM_AI_TAKE_ACTION",EventConstants.DEFAULT,"执行AI动作"),
        BM_AI_EGRESS("BM_AI_EGRESS",EventConstants.DEFAULT,"AI退出"),
        UCI_MESSAGE_SENT("UCI_MESSAGE_SENT",EventConstants.DEFAULT,"发送UCI消息"),
        UCI_MESSAGE_RECEIVED("UCI_MESSAGE_RECEIVED",EventConstants.DEFAULT,"接收UCI消息"),


        ;

        private final String command;

        private final String defaultValue;

        private final String description;

    }

    @Getter
    @AllArgsConstructor
    public enum EventChildren {

        BEHAVIOR("BEHAVIOR",EventConstants.DEFAULT,"行为",0L,1L),
        BTREE_NODE_CHILDREN("BTREE_NODE_CHILDREN",EventConstants.DEFAULT,"B树节点子节点",1L,-1L),
        BTREE_NODE_EXEC("BTREE_NODE_EXEC",EventConstants.DEFAULT,"B树节点执行",1L,-1L),


        COMM("COMM",EventConstants.DEFAULT,"通讯",0L,2L),
        COMM_ADDED_TO_MANAGER("COMM_ADDED_TO_MANAGER",EventConstants.DEFAULT,"添加到管理器",2L,-1L),
        COMM_ADDED_TO_LOCAL("COMM_ADDED_TO_LOCAL",EventConstants.DEFAULT,"添加到本地",2L,-1L),
        COMM_BROKEN("COMM_BROKEN",EventConstants.DEFAULT,"损坏",2L,-1L),
        COMM_FREQUENCY_CHANGED("COMM_FREQUENCY_CHANGED",EventConstants.DEFAULT,"频率更改",2L,-1L),
        COMM_NON_OPERATIONAL("COMM_NON_OPERATIONAL",EventConstants.DEFAULT,"非操作性",2L,-1L),
        COMM_OPERATIONAL("COMM_OPERATIONAL",EventConstants.DEFAULT,"操作性",2L,-1L),
        COMM_REMOVED_FROM_MANAGER("COMM_REMOVED_FROM_MANAGER",EventConstants.DEFAULT,"从管理器移除",2L,-1L),
        COMM_REMOVED_FROM_LOCAL("COMM_REMOVED_FROM_LOCAL",EventConstants.DEFAULT,"从本地移除",2L,-1L),
        COMM_TURNED_OFF("COMM_TURNED_OFF",EventConstants.DEFAULT,"关闭",2L,-1L),
        COMM_TURNED_ON("COMM_TURNED_ON", EventConstants.DEFAULT,"开启",2L,-1L),
        LINK_ADDED_TO_MANAGER("LINK_ADDED_TO_MANAGER",EventConstants.DEFAULT,"添加到管理器",2L,-1L),
        LINK_REMOVED_FROM_MANAGER("LINK_REMOVED_FROM_MANAGER",EventConstants.DEFAULT,"从管理器移除",2L,-1L),
        LINK_ENABLED_ON_MANAGER("",EventConstants.DEFAULT,"在管理器上启用",2L,-1L),
        LINK_DISABLED_ON_MANAGER("",EventConstants.DEFAULT,"在管理器上禁用",2L,-1L),
        LINK_ADDED_TO_LOCAL("LINK_ADDED_TO_LOCAL",EventConstants.DEFAULT,"添加到本地",2L,-1L),
        LINK_REMOVED_FROM_LOCAL("LINK_REMOVED_FROM_LOCAL",EventConstants.DEFAULT,"从本地移除",2L,-1L),
        LINK_ENABLED_ON_LOCAL("LINK_ENABLED_ON_LOCAL",EventConstants.DEFAULT,"在本地启用",2L,-1L),
        LINK_DISABLED_ON_LOCAL("LINK_DISABLED_ON_LOCAL",EventConstants.DEFAULT,"在本地禁用",2L,-1L),
        MESSAGE_DELIVERY_ATTEMPT("MESSAGE_DELIVERY_ATTEMPT",EventConstants.DEFAULT,"消息传递尝试",2L,-1L),
        MESSAGE_DISCARDED("MESSAGE_DISCARDED",EventConstants.DEFAULT,"丢弃的消息",2L,-1L),
        MESSAGE_FAILED_ROUTING("MESSAGE_FAILED_ROUTING",EventConstants.DEFAULT,"路由失败的消息",2L,-1L),
        MESSAGE_HOP("MESSAGE_HOP",EventConstants.DEFAULT,"消息跳数",2L,-1L),
        MESSAGE_QUEUED("MESSAGE_QUEUED",EventConstants.DEFAULT,"排队中的消息",2L,-1L),
        MESSAGE_RECEIVED("MESSAGE_RECEIVED",EventConstants.DEFAULT,"接收到的消息",2L,-1L),
        MESSAGE_TRANSMITTED("MESSAGE_TRANSMITTED",EventConstants.DEFAULT,"传输中的消息",2L,-1L),
        MESSAGE_TRANSMIT_ENDED("MESSAGE_TRANSMIT_ENDED",EventConstants.DEFAULT,"传输结束的消息",2L,-1L),
        MESSAGE_TRANSMITTED_HEARTBEAT("MESSAGE_TRANSMITTED_HEARTBEAT",EventConstants.DEFAULT,"传输的心跳消息",2L,-1L),
        MESSAGE_UPDATED("MESSAGE_UPDATED",EventConstants.DEFAULT,"更新的消息",2L,-1L),
        NETWORK_ADDED("NETWORK_ADDED",EventConstants.DEFAULT,"添加的网络",2L,-1L),
        NETWORK_REMOVED("NETWORK_REMOVED",EventConstants.DEFAULT,"移除的网络",2L,-1L),
        ROUTER_BROKEN("ROUTER_BROKEN",EventConstants.DEFAULT,"损坏的路由器",2L,-1L),
        ROUTER_NON_OPERATIONAL("ROUTER_NON_OPERATIONAL",EventConstants.DEFAULT,"非操作性的路由器",2L,-1L),
        ROUTER_OPERATIONAL("ROUTER_OPERATIONAL",EventConstants.DEFAULT,"操作性的路由器",2L,-1L),
        ROUTER_TURNED_OFF("ROUTER_TURNED_OFF",EventConstants.DEFAULT,"关闭的路由器",2L,-1L),
        ROUTER_TURNED_ON("ROUTER_TURNED_ON",EventConstants.DEFAULT,"开启的路由器",2L,-1L),


        EXCHANGE("EXCHANGE",EventConstants.DEFAULT,"交换",0L,3L),
        EXCHANGE_COMPLETED("EXCHANGE_COMPLETED",EventConstants.DEFAULT,"完成的交换",3L,-1L),
        EXCHANGE_NEGOTIATED("EXCHANGE_NEGOTIATED",EventConstants.DEFAULT,"协商的交换",3L,-1L),
        EXCHANGE_QUERIED("EXCHANGE_QUERIED",EventConstants.DEFAULT,"查询的交换",3L,-1L),
        EXCHANGE_REQUEST_FAILED("EXCHANGE_REQUEST_FAILED",EventConstants.DEFAULT,"请求失败的交换",3L,-1L),


        FUEL("FUEL",EventConstants.DEFAULT,"燃料",0L,4L),
        FUEL_EVENT("FUEL_EVENT",EventConstants.DEFAULT,"燃料事件",4L,-1L),
        RAN_OUT_OF_FUEL("RAN_OUT_OF_FUEL",EventConstants.DEFAULT,"燃料耗尽",4L,-1L),
        TANKING_EVENT("TANKING_EVENT",EventConstants.DEFAULT,"加油事件",4L,-1L),


        MOVER("MOVER",EventConstants.DEFAULT,"移动者",0L,5L),
        MOVER_BROKEN("MOVER_BROKEN",EventConstants.DEFAULT,"损坏的移动者",5L,-1L),
        MOVER_BURNED_OUT("MOVER_BURNED_OUT",EventConstants.DEFAULT,"燃烧殆尽的移动者",5L,-1L),
        MOVER_NON_OPERATIONAL("MOVER_NON_OPERATIONAL",EventConstants.DEFAULT,"非操作性的移动者",5L,-1L),
        MOVER_OPERATIONAL("MOVER_OPERATIONAL",EventConstants.DEFAULT,"操作性的移动者",5L,-1L),
        MOVER_STAGED("MOVER_STAGED",EventConstants.DEFAULT,"已安排的移动者",5L,-1L),
        MOVER_TURNED_OFF("MOVER_TURNED_OFF",EventConstants.DEFAULT,"关闭的移动者",5L,-1L),
        MOVER_TURNED_ON("MOVER_TURNED_ON",EventConstants.DEFAULT,"开启的移动者",5L,-1L),


        PLATFORM("PLATFORM",EventConstants.DEFAULT,"平台",0L,6L),
        COMMENT("COMMENT",EventConstants.DEFAULT,"评论",6L,-1L),
        CRASHED_INTO_GROUND("CRASHED_INTO_GROUND",EventConstants.DEFAULT,"撞向地面的",6L,-1L),
        EXECUTE_CALLBACK("EXECUTE_CALLBACK",EventConstants.DEFAULT,"执行回调",6L,-1L),
        NAVIGATION_STATUS_CHANGED("NAVIGATION_STATUS_CHANGED",EventConstants.DEFAULT,"导航状态变化",6L,-1L),
        PLATFORM_ADDED("PLATFORM_ADDED",EventConstants.DEFAULT,"添加的平台",6L,-1L),
        PLATFORM_APPEARANCE_CHANGED("PLATFORM_APPEARANCE_CHANGED",EventConstants.DEFAULT,"平台外观变化",6L,-1L),
        PLATFORM_BROKEN("PLATFORM_BROKEN",EventConstants.DEFAULT,"损坏的平台",6L,-1L),
        PLATFORM_CAPABILITY_CHANGED("PLATFORM_CAPABILITY_CHANGED",EventConstants.DEFAULT,"平台能力变化",6L,-1L),
        PLATFORM_DELETED("PLATFORM_DELETED",EventConstants.DEFAULT,"删除的平台",6L,-1L),
        PLATFORM_INITIALIZED("PLATFORM_INITIALIZED",EventConstants.DEFAULT,"初始化的平台",6L,-1L),
        PLATFORM_OMITTED("PLATFORM_OMITTED",EventConstants.DEFAULT,"省略的平台",6L,-1L),
        TEAM_NAME_DEFINITION("TEAM_NAME_DEFINITION",EventConstants.DEFAULT,"团队名称定义",6L,-1L),


        PROCESSOR("PROCESSOR",EventConstants.DEFAULT,"处理器",0L,7L),
        AUTONOMY_LEVEL_CHANGED("AUTONOMY_LEVEL_CHANGED",EventConstants.DEFAULT,"自主等级变化",7L,-1L),
        OPERATING_LEVEL_CHANGED("OPERATING_LEVEL_CHANGED",EventConstants.DEFAULT,"操作等级变化",7L,-1L),
        PROCESSOR_BROKEN("PROCESSOR_BROKEN",EventConstants.DEFAULT,"损坏的处理器",7L,-1L),
        PROCESSOR_NON_OPERATIONAL("PROCESSOR_NON_OPERATIONAL",EventConstants.DEFAULT,"非操作性的处理器",7L,-1L),
        PROCESSOR_OPERATIONAL("PROCESSOR_OPERATIONAL",EventConstants.DEFAULT,"操作性的处理器",7L,-1L),
        PROCESSOR_TURNED_OFF("PROCESSOR_TURNED_OFF",EventConstants.DEFAULT,"关闭的处理器",7L,-1L),
        PROCESSOR_TURNED_ON("PROCESSOR_TURNED_ON",EventConstants.DEFAULT,"开启的处理器",7L,-1L),
        STATE_ENTRY("STATE_ENTRY",EventConstants.DEFAULT,"状态进入",7L,-1L),
        STATE_EXIT("STATE_EXIT",EventConstants.DEFAULT,"状态退出",7L,-1L),


        SENSOR("SENSOR",EventConstants.DEFAULT,"传感器",0L,8L),
        IMAGE_CREATED("IMAGE_CREATED",EventConstants.DEFAULT,"创建的图像",8L,-1L),
        SENSOR_BROKEN("SENSOR_BROKEN",EventConstants.DEFAULT,"损坏的传感器",8L,-1L),
        SENSOR_DETECTION_ATTEMPT("SENSOR_DETECTION_ATTEMPT",EventConstants.DEFAULT,"检测尝试",8L,-1L),
        SENSOR_DETECTION_CHANGED("SENSOR_DETECTION_CHANGED",EventConstants.DEFAULT,"检测变化",8L,-1L),
        SENSOR_FREQUENCY_CHANGED("SENSOR_FREQUENCY_CHANGED",EventConstants.DEFAULT,"频率变化",8L,-1L),
        SENSOR_MODE_ACTIVATED("SENSOR_MODE_ACTIVATED",EventConstants.DEFAULT,"模式激活",8L,-1L),
        SENSOR_MODE_DEACTIVATED("SENSOR_MODE_DEACTIVATED",EventConstants.DEFAULT,"模式停用",8L,-1L),
        SENSOR_NON_OPERATIONAL("SENSOR_NON_OPERATIONAL",EventConstants.DEFAULT,"非操作性的传感器",8L,-1L),
        SENSOR_OPERATIONAL("SENSOR_OPERATIONAL",EventConstants.DEFAULT,"传感器操作中",8L,-1L),
        SENSOR_REQUEST_CANCELED("SENSOR_REQUEST_CANCELED",EventConstants.DEFAULT,"传感器请求取消",8L,-1L),
        SENSOR_REQUEST_INITIATED("SENSOR_REQUEST_INITIATED",EventConstants.DEFAULT,"传感器请求启动",8L,-1L),
        SENSOR_REQUEST_UPDATED("SENSOR_REQUEST_UPDATED",EventConstants.DEFAULT,"传感器请求更新",8L,-1L),
        SENSOR_TURNED_OFF("SENSOR_TURNED_OFF",EventConstants.DEFAULT,"传感器关闭",8L,-1L),
        SENSOR_TURNED_ON("SENSOR_TURNED_ON",EventConstants.DEFAULT,"传感器开启",8L,-1L),


        SIMULATION("SIMULATION",EventConstants.DEFAULT,"模拟",0L,9L),
        SIMULATION_STARTING("SIMULATION_STARTING",EventConstants.DEFAULT,"模拟开始",9L,-1L),
        SIMULATION_COMPLETE("SIMULATION_COMPLETE",EventConstants.DEFAULT,"模拟完成",9L,-1L),


        TASK("TASK",EventConstants.DEFAULT,"任务",0L,10L),
        TASK_ASSIGNED("TASK_ASSIGNED",EventConstants.DEFAULT,"任务分配",10L,-1L),
        TASK_CANCELED("TASK_CANCELED",EventConstants.DEFAULT,"任务取消",10L,-1L),
        TASK_COMPLETED("TASK_COMPLETED",EventConstants.DEFAULT,"任务完成",10L,-1L),


        TRACK("TRACK",EventConstants.DEFAULT,"跟踪",0L,11L),
        LOCAL_TRACK_CORRELATION("LOCAL_TRACK_CORRELATION",EventConstants.DEFAULT,"本地跟踪相关性",11L,-1L),
        LOCAL_TRACK_DECORRELATION("LOCAL_TRACK_DECORRELATION",EventConstants.DEFAULT,"本地跟踪去相关性",11L,-1L),
        LOCAL_TRACK_DROPPED("LOCAL_TRACK_DROPPED",EventConstants.DEFAULT,"本地跟踪丢弃",11L,-1L),
        LOCAL_TRACK_INITIATED("LOCAL_TRACK_INITIATED",EventConstants.DEFAULT,"本地跟踪启动",11L,-1L),
        LOCAL_TRACK_UPDATED("LOCAL_TRACK_UPDATED",EventConstants.DEFAULT,"本地跟踪更新",11L,-1L),
        SENSOR_TRACK_COASTED("SENSOR_TRACK_COASTED",EventConstants.DEFAULT,"传感器跟踪停止",11L,-1L),
        SENSOR_TRACK_DROPPED("SENSOR_TRACK_DROPPED",EventConstants.DEFAULT,"传感器跟踪丢弃",11L,-1L),
        SENSOR_TRACK_INITIATED("SENSOR_TRACK_INITIATED",EventConstants.DEFAULT,"传感器跟踪启动",11L,-1L),
        SENSOR_TRACK_UPDATED("SENSOR_TRACK_UPDATED",EventConstants.DEFAULT,"传感器跟踪更新",11L,-1L),


        XIO("XIO",EventConstants.DEFAULT,"XIO",0L,12L),
        XIO_CONNECT("XIO_CONNECT",EventConstants.DEFAULT,"XIO连接",12L,-1L),
        XIO_DISCONNECT("XIO_DISCONNECT",EventConstants.DEFAULT,"XIO断开",12L,-1L),
        XIO_BANDWIDTH("XIO_BANDWIDTH",EventConstants.DEFAULT,"XIO带宽",12L,-1L),


        CYBER("CYBER",EventConstants.DEFAULT,"网络战",0L,13L),
        CYBER_ATTACK_INITIATED("CYBER_ATTACK_INITIATED",EventConstants.DEFAULT,"网络攻击启动",13L,-1L),
        CYBER_ATTACK_SUCCEEDED("CYBER_ATTACK_SUCCEEDED",EventConstants.DEFAULT,"网络攻击成功",13L,-1L),
        CYBER_ATTACK_FAILED("CYBER_ATTACK_FAILED",EventConstants.DEFAULT,"网络攻击失败",13L,-1L),
        CYBER_ATTACK_DETECTED("CYBER_ATTACK_DETECTED",EventConstants.DEFAULT,"网络攻击检测到",13L,-1L),
        CYBER_ATTACK_ATTRIBUTED("CYBER_ATTACK_ATTRIBUTED",EventConstants.DEFAULT,"网络攻击归因",13L,-1L),
        CYBER_ATTACK_RECOVERY("CYBER_ATTACK_RECOVERY",EventConstants.DEFAULT,"网络攻击恢复",13L,-1L),
        CYBER_SCAN_INITIATED("CYBER_SCAN_INITIATED",EventConstants.DEFAULT,"网络扫描启动",13L,-1L),
        CYBER_SCAN_SUCCEEDED("CYBER_SCAN_SUCCEEDED",EventConstants.DEFAULT,"网络扫描成功",13L,-1L),
        CYBER_SCAN_FAILED("CYBER_SCAN_FAILED",EventConstants.DEFAULT,"网络扫描失败",13L,-1L),
        CYBER_SCAN_DETECTED("CYBER_SCAN_DETECTED",EventConstants.DEFAULT,"网络扫描检测到",13L,-1L),
        CYBER_SCAN_ATTRIBUTED("CYBER_SCAN_ATTRIBUTED",EventConstants.DEFAULT,"网络扫描归因",13L,-1L),
        CYBER_TRIGGER_EVALUATION("CYBER_TRIGGER_EVALUATION",EventConstants.DEFAULT,"触发评估",13L,-1L),
        CYBER_TRIGGER_EXECUTION("CYBER_TRIGGER_EXECUTION",EventConstants.DEFAULT,"触发执行",13L,-1L),


        WEAPON("WEAPON",EventConstants.DEFAULT,"武器",0L,14L),
        DIRECTED_ENERGY_WEAPON_ABORT_SHOT("DIRECTED_ENERGY_WEAPON_ABORT_SHOT",EventConstants.DEFAULT,"定向能武器中止射击",14L,-1L),
        DIRECTED_ENERGY_WEAPON_BEGIN_SHOT("DIRECTED_ENERGY_WEAPON_BEGIN_SHOT",EventConstants.DEFAULT,"定向能武器开始射击",14L,-1L),
        DIRECTED_ENERGY_WEAPON_COOLDOWN_COMPLETE("DIRECTED_ENERGY_WEAPON_COOLDOWN_COMPLETE",EventConstants.DEFAULT,"定向能武器冷却完成",14L,-1L),
        DIRECTED_ENERGY_WEAPON_UPDATE_SHOT("DIRECTED_ENERGY_WEAPON_UPDATE_SHOT",EventConstants.DEFAULT,"定向能武器更新射击",14L,-1L),
        DIRECTED_ENERGY_WEAPON_END_SHOT("DIRECTED_ENERGY_WEAPON_END_SHOT",EventConstants.DEFAULT,"定向能武器结束射击",14L,-1L),
        IMPLICIT_WEAPON_BEGIN_ENGAGEMENT("IMPLICIT_WEAPON_BEGIN_ENGAGEMENT",EventConstants.DEFAULT,"隐性武器开始交战",14L,-1L),
        IMPLICIT_WEAPON_END_ENGAGEMENT("IMPLICIT_WEAPON_END_ENGAGEMENT",EventConstants.DEFAULT,"隐性武器结束交战",14L,-1L),
        JAMMING_ATTEMPT("JAMMING_ATTEMPT",EventConstants.DEFAULT,"干扰尝试",14L,-1L),
        JAMMING_REQUEST_CANCELED("JAMMING_REQUEST_CANCELED",EventConstants.DEFAULT,"干扰请求取消",14L,-1L),
        JAMMING_REQUEST_INITIATED("JAMMING_REQUEST_INITIATED",EventConstants.DEFAULT,"干扰请求启动",14L,-1L),
        JAMMING_REQUEST_UPDATED("JAMMING_REQUEST_UPDATED",EventConstants.DEFAULT,"干扰请求更新",14L,-1L),
        MOVER_GUIDANCE_PHASE_CHANGED("MOVER_GUIDANCE_PHASE_CHANGED",EventConstants.DEFAULT,"移动器引导阶段改变",14L,-1L),
        WEAPON_FIRE_ABORTED("WEAPON_FIRE_ABORTED",EventConstants.DEFAULT,"武器射击中止",14L,-1L),
        WEAPON_FIRE_REQUESTED("WEAPON_FIRE_REQUESTED",EventConstants.DEFAULT,"请求武器射击",14L,-1L),
        WEAPON_FIRED("WEAPON_FIRED",EventConstants.DEFAULT,"武器发射",14L,-1L),
        WEAPON_HIT("WEAPON_HIT",EventConstants.DEFAULT,"武器命中",14L,-1L),
        WEAPON_KILLED("WEAPON_KILLED",EventConstants.DEFAULT,"武器摧毁",14L,-1L),
        WEAPON_LAUNCHED("WEAPON_LAUNCHED",EventConstants.DEFAULT,"武器发射",14L,-1L),
        WEAPON_MISSED("WEAPON_MISSED",EventConstants.DEFAULT,"武器未击中",14L,-1L),
        WEAPON_MODE_ACTIVATED("WEAPON_MODE_ACTIVATED",EventConstants.DEFAULT,"武器模式激活",14L,-1L),
        WEAPON_MODE_DEACTIVATED("WEAPON_MODE_DEACTIVATED",EventConstants.DEFAULT,"武器模式停用",14L,-1L),
        WEAPON_NON_OPERATIONAL("WEAPON_NON_OPERATIONAL",EventConstants.DEFAULT,"武器非工作状态",14L,-1L),
        WEAPON_OPERATIONAL("WEAPON_OPERATIONAL",EventConstants.DEFAULT,"武器正常工作",14L,-1L),
        WEAPON_RELOAD_ENDED("WEAPON_RELOAD_ENDED",EventConstants.DEFAULT,"武器重新装填结束",14L,-1L),
        WEAPON_RELOAD_STARTED("WEAPON_RELOAD_STARTED",EventConstants.DEFAULT,"请求武器重新装填开始",14L,-1L),
        WEAPON_SELECTED("WEAPON_SELECTED",EventConstants.DEFAULT,"选择武器",14L,-1L),
        WEAPON_TERMINATED("WEAPON_TERMINATED",EventConstants.DEFAULT,"武器终止",14L,-1L),
        WEAPON_TURNED_OFF("WEAPON_TURNED_OFF",EventConstants.DEFAULT,"关闭武器",14L,-1L),
        WEAPON_TURNED_ON("WEAPON_TURNED_ON",EventConstants.DEFAULT,"开启武器",14L,-1L),


        MTT("MTT",EventConstants.DEFAULT,"多传感器跟踪任务",0L,15L),
        MTT_ACTIVE_TRACK_INITIATED("MTT_ACTIVE_TRACK_INITIATED",EventConstants.DEFAULT,"活动跟踪开始",15L,-1L),
        MTT_ACTIVE_TRACK_DROPPED("MTT_ACTIVE_TRACK_DROPPED",EventConstants.DEFAULT,"活动跟踪丢弃",15L,-1L),
        MTT_CANDIDATE_TRACK_INITIATED("MTT_CANDIDATE_TRACK_INITIATED",EventConstants.DEFAULT,"候选跟踪开始",15L,-1L),
        MTT_CANDIDATE_TRACK_DROPPED("MTT_CANDIDATE_TRACK_DROPPED",EventConstants.DEFAULT,"候选跟踪丢弃",15L,-1L),
        MTT_EMBRYONIC_TRACK_INITIATED("MTT_EMBRYONIC_TRACK_INITIATED",EventConstants.DEFAULT,"胚胎跟踪开始",15L,-1L),
        MTT_EMBRYONIC_TRACK_DROPPED("MTT_EMBRYONIC_TRACK_DROPPED",EventConstants.DEFAULT,"胚胎跟踪丢弃",15L,-1L),


        SPACE("SPACE",EventConstants.DEFAULT,"空间",0L,16L),
        ECLIPSE_ENTRY("ECLIPSE_ENTRY",EventConstants.DEFAULT,"日食进入",16L,-1L),
        ECLIPSE_EXIT("ECLIPSE_EXIT",EventConstants.DEFAULT,"日食退出",16L,-1L),
        ORBIT_DETERMINATION_INITIATED("ORBIT_DETERMINATION_INITIATED",EventConstants.DEFAULT,"轨道确定开始",16L,-1L),
        ORBIT_DETERMINATION_UPDATED("ORBIT_DETERMINATION_UPDATED",EventConstants.DEFAULT,"轨道更新",16L,-1L),
        ORBITAL_MANEUVER_INITIATED("ORBITAL_MANEUVER_INITIATED",EventConstants.DEFAULT,"轨道机动开始",16L,-1L),
        ORBITAL_MANEUVER_UPDATED("ORBITAL_MANEUVER_UPDATED",EventConstants.DEFAULT,"轨道机动更新",16L,-1L),
        ORBITAL_MANEUVER_CANCELED("ORBITAL_MANEUVER_CANCELED",EventConstants.DEFAULT,"轨道机动取消",16L,-1L),
        ORBITAL_MANEUVER_COMPLETED("ORBITAL_MANEUVER_COMPLETED",EventConstants.DEFAULT,"轨道机动完成",16L,-1L),
        ;

        private final String command;

        private final String defaultValue;

        private final String description;

        private final Long parentId;

        private final Long id;



    }

    @Getter
    @AllArgsConstructor
    public enum ConfigFieldEnum {

        PRINT_SINGLE_LINE_PER_EVENT(EventOutputEnum.PRINT_SINGLE_LINE_PER_EVENT.getCommand(), GenerateScenarioSaveRequest.ConfigModel::getPrintSingleLinePerEvent),
        PRINT_ECI_LOCATIONS(EventOutputEnum.PRINT_ECI_LOCATIONS.getCommand(),GenerateScenarioSaveRequest.ConfigModel::getPrintEciLocations),
        FLUSH_OUTPUT(EventOutputEnum.FLUSH_OUTPUT.getCommand(),GenerateScenarioSaveRequest.ConfigModel::getFlushOutput),
        PRINT_FAILED_SENSOR_DETECTION_ATTEMPTS(EventOutputEnum.PRINT_FAILED_SENSOR_DETECTION_ATTEMPTS.getCommand(),GenerateScenarioSaveRequest.ConfigModel::getPrintFailedSensorDetectionAttempts),
        PRINT_CG_MISS_DISTANCE(EventOutputEnum.PRINT_CG_MISS_DISTANCE.getCommand(),GenerateScenarioSaveRequest.ConfigModel::getPrintCgMissDistance),
        PRINT_FAILED_MESSAGE_DELIVERY_ATTEMPTS(EventOutputEnum.PRINT_FAILED_MESSAGE_DELIVERY_ATTEMPTS.getCommand(),GenerateScenarioSaveRequest.ConfigModel::getPrintFailedMessageDeliveryAttempts),
        PRINT_TRACK_COVARIANCE(EventOutputEnum.PRINT_TRACK_COVARIANCE.getCommand(), GenerateScenarioSaveRequest.ConfigModel::getPrintTrackCovariance),
        PRINT_TRACK_IN_MESSAGE(EventOutputEnum.PRINT_TRACK_IN_MESSAGE.getCommand(),GenerateScenarioSaveRequest.ConfigModel::getPrintTrackInMessage),
        PRINT_TRACK_RESIDUAL_COVARIANCE(EventOutputEnum.PRINT_TRACK_RESIDUAL_COVARIANCE.getCommand(),GenerateScenarioSaveRequest.ConfigModel::getPrintTrackResidualCovariance)
        ;

        private final String command;
        private final Function<GenerateScenarioSaveRequest.ConfigModel,Boolean> getter;

        public Boolean getValue(GenerateScenarioSaveRequest.ConfigModel config) {
            return getter.apply(config);
        }
    }
}
