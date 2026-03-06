package com.vire.code.scenario.core.utils.scripts;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.vire.code.base.entity.vo.ModelVO;
import com.vire.code.base.utils.CoordinateUtils;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioAreaPlanAddGridForm;
import com.vire.code.scenario.core.entity.model.scenario.*;
import com.vire.code.scenario.core.entity.vo.scenario.component.ScenarioPlatformComponentParamVO;
import com.vire.code.scenario.core.entity.vo.scenario.external.ScenarioPlatformExternalLinkInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformParamVO;
import com.vire.code.base.enums.AreaPlanTypeEnum;
import com.vire.code.scenario.core.enums.PlatformComponentClassificationEnum;
import com.vire.code.scenario.core.feign.vo.Behavior;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.MapUtils;
import com.vire.code.scenario.core.utils.NumberUtils;
import com.vire.code.base.utils.StrUtils;
import javafx.geometry.Point3D;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 脚本工具类
 */

public class ScriptBlockUtils {

    public static final String STARTUP_FILE_NAME = "startup.txt";

    public static final String COMMON_PLATFORM_TYPE = "WSF_PLATFORM";

    public static final String PLATFORM_PATH = "platforms";
    public static final String PLATFORM_FILE_NAME = "platform.txt";

    /** 路径文件 */
    public static final String ROUTE_PATH = "route";
    public static final String ROUTE_FILE_NAME = "route.txt";

    /** 区域文件 */
    public static final String ZONE_PATH = "zones";
    public static final String ZONE_FILE_NAME = "zone.txt";

    public static final String NETWORK = "network";

    public static final String NETWORK_FILE_NAME = "network.txt";

    public static final String PROCESSOR_PATH = "processor";
    public static final String PROCESSOR_FILE_NAME = "processor.txt";

    public static final String PLATFORM_TYPE_PATH = "platform_type";

    public static final String PLATFORM_TYPE_FILE_NAME = "platform_type.txt";

    public static final String COMPONENT_PATH = "components";

    /** 模型库 */
    public static final String MODEL_LIBRARY = "modelLibrary";

    public static final String BLOCK_COMPONENT = "@components";

    public static final String BLOCK_NAME = "@name";

    public static final String BLOCK_TYPE = "@type";

    public static final String SET_UP_MODEL_LIBRARY_INIT_SCRIPT = "include_once include_lib_generated.txt" + System.lineSeparator();

    public static final String START_FILE_CONTENT = "\n" +
            "event_pipe\n" +
            "   file output/review.aer\n" +
            "   use_preset full\n" +
            "end_event_pipe\n" +
            "\n";

    // ---------------------------------------------------- 环境配置脚本-开始 ----------------------------------------------------


    /**
     * 写入环境变量脚本
     * @param environmental
     * @param startUpFile
     */
    public static void writeEnvironmentalScript(ScenarioEnvironmental environmental, String startUpFile) {
        String environmentalScript = buildEnvironmentalScript(environmental);
        doWriteEnvironmentalScript(environmentalScript,startUpFile);
    }

    private static void doWriteEnvironmentalScript(String environmentalScript, String startUpFile) {
        Path path = Paths.get(startUpFile);
        replaceBlockAndWriteFile(environmentalScript, "global_environment",null, path,false);
    }

    /**
     * 构建环境模型脚本
     * @param environmental 环境参数
     * @return
     */
    public static String buildEnvironmentalScript(ScenarioEnvironmental environmental) {
        DSLBlock block = new DSLBlock();
        block.setName("global_environment");

        // 地表覆盖
        // 地表覆盖
        if (StrUtil.isNotBlank(environmental.getLandCover())) {
            block.addField("land_cover",environmental.getLandCover());
        }
        // 地形
        if (StrUtil.isNotBlank(environmental.getTerrain())) {
            block.addField("land_formation",environmental.getTerrain());
        }
        // 海况
        if (StrUtil.isNotBlank(environmental.getSeaState())) {
            block.addField("sea_state",environmental.getSeaState());
        }
        // 风速
        if (ObjectUtil.isNotNull(environmental.getWindSpeed())) {
            block.addField("wind_speed", NumberUtils.processDecimalScaleFive(environmental.getWindSpeed()) + " m/s");
        }
        // 风向
        if (ObjectUtil.isNotNull(environmental.getWindDirection())) {
            block.addField("wind_direction",NumberUtils.processDecimalScaleFive(environmental.getWindDirection()) + " degrees");
        }
        // 云层范围
        if (ObjectUtil.isNotNull(environmental.getCloudRangeMin()) || ObjectUtil.isNotNull(environmental.getCloudRangeMax())) {
            block.addField("cloud_altitude_limits",ObjectUtil.isNull(environmental.getCloudRangeMin()) ? "0" : NumberUtils.processDecimalScaleFive(environmental.getCloudRangeMin()) + " m " + (ObjectUtil.isNull(environmental.getCloudRangeMax()) ? "0" : NumberUtils.processDecimalScaleFive(environmental.getCloudRangeMax()) + " m"));
        }
        // 含水密度
        if (ObjectUtil.isNotNull(environmental.getWaterDensity())) {
            block.addField("cloud_water_density",NumberUtils.processDecimalScaleFive(environmental.getWaterDensity()) + " kg/m^3");
        }
        // 降雨高度
        if (ObjectUtil.isNotNull(environmental.getRainfallHeight())) {
            block.addField("rain_altitude_limit",NumberUtils.processDecimalScaleFive(environmental.getRainfallHeight()) + " m");
        }
        // 降雨速度
        if (ObjectUtil.isNotNull(environmental.getRainfallRate())) {
            block.addField("rain_rate",NumberUtils.processDecimalScaleFive(environmental.getRainfallRate()) + " m/s");
        }
        return block.format(0);
    }

    // ---------------------------------------------------- 环境配置脚本-结束 ----------------------------------------------------


    /**
     * 替换原脚本内容并写入文件
     * @param script 需添加进脚本内容
     * @param blockName 脚本块名称
     * @param name 名称
     * @param path 文件内容
     * @return
     */
    private static void replaceBlockAndWriteFile(String script, String blockName,String name, Path path,boolean existName) {
        try {
            String content = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);

            Pattern pattern;

            // 比如 route Route0
            if (existName) {
                pattern = Pattern.compile("(?sm)^\\s*" + blockName + Pattern.quote(name) + "\\b[^\\r\\n]*[\\s\\S]*?^\\s*end_" + blockName + "\\b");
            } else {
                // 示例 global_environmental
                pattern = Pattern.compile("(?sm)^\\s*" + blockName + "\\b[\\s\\S]*?^\\s*end_" + blockName + "\\b");
            }

            Matcher matcher = pattern.matcher(content);
            String replaced;
            if (matcher.find()) {
                replaced = matcher.replaceAll(script);
            } else {
                replaced = content + System.lineSeparator() +
                        script.trim() +
                        System.lineSeparator();
            }
            Files.write(path,replaced.getBytes(StandardCharsets.UTF_8),StandardOpenOption.TRUNCATE_EXISTING,StandardOpenOption.CREATE);
        } catch (IOException e) {
            e.printStackTrace();
            throw new ServiceException("读取文件失败");
        }
    }

    public static void validatePathExist(Path path) {
        if (!FileUtil.exist(path.toAbsolutePath().toString())) {
            FileUtil.touch(path.toAbsolutePath().toString());
        }
    }



    // ---------------------------------------------------- 路径规划脚本-开始 ----------------------------------------------------

    public static Path getRoutePlanPath(String rootPath) {
        Path routePath = Paths.get(rootPath,ROUTE_PATH,ROUTE_FILE_NAME);
        validatePathExist(routePath);
        return routePath;
    }

    public static void writeRoutePlanScript(List<ScenarioRoutePlan> routePlans, String rootPath) {
        if (CollUtil.isEmpty(routePlans)) {
            return;
        }
        String routeName = routePlans.get(0).getRouteName();
//        String routeScript = buildGlobalRoutePlanScript(routePlans);
//        doWriteRoutePlanScript(routeScript,routeName,rootPath);
    }

    private static void doWriteRoutePlanScript(String routeScript,String routeName, String rootPath) {
        Path routePath = getRoutePlanPath(rootPath);
        replaceBlockAndWriteFile(routeScript,"route",routeName,routePath,true);
    }

    public static String buildGlobalRoutePlanScript(List<ScenarioRoutePlan> routePlans, Map<Long, List<ScenarioRouteWayPoint>> routeWayPointMap) {
        StringBuilder sb = new StringBuilder();
        for (ScenarioRoutePlan routePlan : routePlans) {
            DSLBlock routeBlock = new DSLBlock();
            routeBlock.setName("route " + routePlan.getRouteName());
            if (routeWayPointMap.containsKey(routePlan.getId())) {
                List<ScenarioRouteWayPoint> routeWayPointList = routeWayPointMap.get(routePlan.getId());
                buildRouteWayPointScript(routeBlock,routeWayPointList);
            }
            sb.append(System.lineSeparator()).append(routeBlock.format(0)).append(System.lineSeparator());
        }
        return sb.toString();
    }

    private static void buildRouteWayPointScript(DSLBlock routeBlock, List<ScenarioRouteWayPoint> routeWayPointList) {
        for (ScenarioRouteWayPoint wayPoint : routeWayPointList) {
            routeBlock.addField("label",wayPoint.getWaypointName());

            String[] coordinate = CoordinateUtils.getCoordinate(wayPoint.getLatitude(), wayPoint.getLongitude());

            routeBlock.addField("position",coordinate[0] +
                            coordinate[1] +
                    (ObjectUtil.isNotNull(wayPoint.getAltitude()) ? "altitude " + CommConstants.BLANK_SPACE + NumberUtils.processDecimalScaleFive(wayPoint.getAltitude()) + CommConstants.BLANK_SPACE + wayPoint.getAltitudeUnit() : "") +
                    (ObjectUtil.isNotNull(wayPoint.getAltitudeReference()) ? CommConstants.BLANK_SPACE + wayPoint.getAltitudeReference() : "") +
                    (ObjectUtil.isNotNull(wayPoint.getSpeed()) ? " speed " + NumberUtils.processDecimalScaleFive(wayPoint.getSpeed()) : "") + CommConstants.BLANK_SPACE +
                    (ObjectUtil.isNotNull(wayPoint.getSpeedUnit()) ? wayPoint.getSpeedUnit() : "") +
                    (ObjectUtil.isNotNull(wayPoint.getClimbRate()) ? " climb_rate " + NumberUtils.processDecimalScaleFive(wayPoint.getClimbRate()) + CommConstants.BLANK_SPACE + wayPoint.getClimbRateUnit() : "") +
                    (ObjectUtil.isNotNull(wayPoint.getLinearAcceleration()) ? " linear_acceleration " + NumberUtils.processDecimalScaleFive(wayPoint.getLinearAcceleration()) + CommConstants.BLANK_SPACE + wayPoint.getLinearAccelerationUnit() : "") +
                    (ObjectUtil.isNotNull(wayPoint.getRadialAcceleration()) ? " radial_acceleration " + NumberUtils.processDecimalScaleFive(wayPoint.getRadialAcceleration()) + CommConstants.BLANK_SPACE + wayPoint.getRadialAccelerationUnit() : "") +
                    (ObjectUtil.isNotNull(wayPoint.getTurnDirection()) ? " turn " + wayPoint.getTurnDirection() + CommConstants.BLANK_SPACE : CommConstants.BLANK_SPACE) +
                    (ObjectUtil.isNotNull(wayPoint.getRouteEnd()) ? wayPoint.getRouteEnd() + CommConstants.BLANK_SPACE : CommConstants.BLANK_SPACE) +
                    (ObjectUtil.isNotNull(wayPoint.getWaypointMode()) ? wayPoint.getWaypointMode() + CommConstants.BLANK_SPACE : CommConstants.BLANK_SPACE)
//                    (ObjectUtil.isNotNull(wayPoint.getAltitudeReference()) ? " ft " + wayPoint.getAltitudeReference() : "")
            );
            if (StrUtil.isNotBlank(wayPoint.getSkip())) {
                routeBlock.addField("goto",wayPoint.getSkip());
            }
        }
    }


    // ---------------------------------------------------- 路径规划脚本-结束 ----------------------------------------------------


    // ---------------------------------------------------- 区域规划脚本-开始 ----------------------------------------------------

    public static Path getAreaPlanPath(String rootPath) {
        Path areaPath = Paths.get(rootPath,ZONE_PATH,ZONE_FILE_NAME);
        validatePathExist(areaPath);
        return areaPath;
    }

    public static void writeAreaPlanScript(ScenarioAreaPlan areaPlan, List<ScenarioAreaBoundaryPoint> areaBoundaryPointList, String rootPath) {
        String areaScript = buildAreaPlanScript(areaPlan,areaBoundaryPointList);
        doWriteAreaPlanScript(areaScript,areaPlan.getAreaName(),rootPath);
    }

    private static void doWriteAreaPlanScript(String areaScript, String areaName, String rootPath) {
        Path areaPath = getAreaPlanPath(rootPath);
        replaceBlockAndWriteFile(areaScript,"zone",areaName,areaPath,true);
    }

    private static String buildAreaPlanScript(ScenarioAreaPlan areaPlan, List<ScenarioAreaBoundaryPoint> areaBoundaryPointList) {
        DSLBlock areaBlock = new DSLBlock();
        areaBlock.setName("zone " + areaPlan.getAreaName());

        if (StrUtil.isNotBlank(areaPlan.getAreaType())) {
            areaBlock.addField(AreaPlanTypeEnum.getScriptByCode(areaPlan.getAreaType()),"");
        }

        if (StrUtil.isNotBlank(areaPlan.getFillColor())) {
            areaBlock.addField("fill_color",areaPlan.getFillColor());
        }

        if (StrUtil.isNotBlank(areaPlan.getBoundaryColor())) {
            areaBlock.addField("line_color",areaPlan.getBoundaryColor());
        }

        if (ObjectUtil.isNotNull(areaPlan.getMinAltitude())) {
            areaBlock.addField("minimum_altitude",NumberUtils.processDecimalScaleFive(areaPlan.getMinAltitude()) + CommConstants.BLANK_SPACE + areaPlan.getMinAltitudeUnit());
        }

        if (ObjectUtil.isNotNull(areaPlan.getMaxAltitude())) {
            areaBlock.addField("maximum_altitude",NumberUtils.processDecimalScaleFive(areaPlan.getMaxAltitude()) + CommConstants.BLANK_SPACE + areaPlan.getMaxAltitudeUnit());
        }

        if (ObjectUtil.isNotNull(areaPlan.getAzimuth())) {
            areaBlock.addField("heading",NumberUtils.processDecimalScaleFive(areaPlan.getAzimuth()) + CommConstants.BLANK_SPACE + areaPlan.getAzimuthUnit());
        }

        if (CollUtil.isEmpty(areaBoundaryPointList)) {
            return areaBlock.format(0);
        }

        areaBlock.addField("lat_lon","");
        for (ScenarioAreaBoundaryPoint areaBoundaryPoint : areaBoundaryPointList) {
            String[] coordinate = CoordinateUtils.getCoordinate(areaBoundaryPoint.getLatitude(), areaBoundaryPoint.getLongitude());
            areaBlock.addField("point",coordinate[0] + coordinate[1]);
        }
        return areaBlock.format(0);
    }

    public static String buildAreaPlanScript(List<ScenarioAreaPlan> areaPlanList, Map<Long,List<ScenarioAreaBoundaryPoint>> pointMap) {
        StringBuilder sb = new StringBuilder();
        for (ScenarioAreaPlan areaPlan : areaPlanList) {
            List<ScenarioAreaBoundaryPoint> boundaryPointList = pointMap.getOrDefault(areaPlan.getId(), new ArrayList<>());
            String areaPlanScript = buildAreaPlanScript(areaPlan, boundaryPointList);
            sb.append(System.lineSeparator()).append(areaPlanScript).append(System.lineSeparator());
        }
        return sb.toString();
    }


    public static void writeAreaPlanGridScript(ScenarioAreaPlanAddGridForm zoneAddGridForm, List<List<Point3D>> lists) {
        String areaPlanGridScript = buildAreaPlanGridScript(zoneAddGridForm,lists);
//        doWriteAreaPlanGridScript(areaPlanGridScript,zoneAddGridForm.getLocalPath());
    }

    private static void doWriteAreaPlanGridScript(String areaPlanGridScript, String rootPath) {
        Path areaPath = getAreaPlanPath(rootPath);
        try {
            // 追加写入文件
            Files.write(areaPath,areaPlanGridScript.getBytes(StandardCharsets.UTF_8),StandardOpenOption.APPEND,StandardOpenOption.CREATE);
        } catch (IOException e) {
            e.printStackTrace();
            throw new ServiceException("读取文件失败");
        }
    }

    private static String buildAreaPlanGridScript(ScenarioAreaPlanAddGridForm zoneAddGridForm, List<List<Point3D>> lists) {
        StringBuilder sb = new StringBuilder(System.lineSeparator());
        DSLBlock areaBlock;
        for (int i = 0; i < lists.size(); i++) {
            areaBlock = new DSLBlock();
            areaBlock.setName("zone " + zoneAddGridForm.getZoneNamePrefix() + "_" + (i + 1));
            areaBlock.addField("polygonal");
            areaBlock.addField("fill_color",zoneAddGridForm.getFillColor());
            areaBlock.addField("line_color",zoneAddGridForm.getLineColor());
            if (StrUtils.isNotBlank(zoneAddGridForm.getMinimumAltitude())) {
                String[] split = StrUtils.splitValidate(zoneAddGridForm.getMinimumAltitude(),CommConstants.BLANK_SPACE,2);
                areaBlock.addField("minimum_altitude",NumberUtils.processDecimalScaleFive(new BigDecimal(split[0])) + CommConstants.BLANK_SPACE + split[1]);
            }
            if (StrUtils.isNotBlank(zoneAddGridForm.getMaximumAltitude())) {
                String[] split = StrUtils.splitValidate(zoneAddGridForm.getMaximumAltitude(),CommConstants.BLANK_SPACE,2);
                areaBlock.addField("maximum_altitude",NumberUtils.processDecimalScaleFive(new BigDecimal(split[0])) + CommConstants.BLANK_SPACE + split[1]);
            }
            if (StrUtils.isNotBlank(zoneAddGridForm.getHeading())) {
                String[] split = StrUtils.splitValidate(zoneAddGridForm.getHeading(),CommConstants.BLANK_SPACE,2);
                areaBlock.addField("heading",NumberUtils.processDecimalScaleFive(new BigDecimal(split[0])) + CommConstants.BLANK_SPACE + split[1]);
            }

            List<Point3D> area = lists.get(i);
            if  (CollUtil.isNotEmpty(area)) {
                areaBlock.addField("lat_lon");
                for (Point3D point3D : area) {
                    areaBlock.addField("point",NumberUtils.processDecimalScaleFive(new BigDecimal(point3D.getX())) + "N " + NumberUtils.processDecimalScaleFive(new BigDecimal(point3D.getY())) + "E");
                }
            }
            sb.append(areaBlock.format(0)).append(System.lineSeparator());
        }
        return sb.toString();
    }


    // ---------------------------------------------------- 区域规划脚本-结束 ----------------------------------------------------


    // ---------------------------------------------------- 平台脚本-开始 ----------------------------------------------------

    public static Path getPlatformPath(String rootPath) {
        Path platformPath = Paths.get(rootPath,PLATFORM_PATH,PLATFORM_FILE_NAME);
        validatePathExist(platformPath);
        return platformPath;
    }

    public static void writeScenarioPlatformScript(ScenarioPlatform scenarioPlatform, String rootPath) {
        String platformScript = buildScenarioPlatformScript(scenarioPlatform);
        doWriteScenarioPlatformScript(platformScript,scenarioPlatform.getPlatformName(),rootPath);
    }

    private static void doWriteScenarioPlatformScript(String platformScript, String platformName, String rootPath) {
        // 如需一个平台一个文件把 PLATFORM_FILE_NAME 换成 platformName 即可
        Path platformPath = getPlatformPath(rootPath);
        replaceBlockAndWriteFile(platformScript,"platform",platformName,platformPath,true);
    }

    private static String buildScenarioPlatformScript(ScenarioPlatform scenarioPlatform) {
        DSLBlock platformBlock = buildBasicPlatformBlock(scenarioPlatform);
        return platformBlock.format(0);
    }

    public static String buildScenarioPlatformScript(List<ScenarioPlatform> scenarioPlatformList,
                                                     Map<Long, List<ScenarioPlatformParamVO>> platformParamMap,
                                                     Map<Long,List<ScenarioPlatformComponent>> platformComponentMap,
                                                     Map<Long, Map<Long, List<ScenarioPlatformComponentParamVO>>> platformComponentParamMap,
                                                     Map<Long, ScenarioRoutePlan> routePlanMap,
                                                     Map<Long, List<ScenarioRouteWayPoint>> routeWayPointMap,
                                                     Map<Long, ScenarioCommandChain> chainMap,
                                                     Map<Long, ScenarioCommandChainPlatform> chainPlatformMap,
                                                     Map<Long, ScenarioTaskAllocation> platformAllocationMap,
                                                     Map<Long, Behavior> behaviorMap,
                                                     Map<Long,Map<Long,String>> networkConfigMap,
                                                     Map<Long,Map<Long,String>> internalLinkMap,
                                                     Map<Long, ScenarioPlatformExternalLinkInfoVO> externalLinkMap) {
        StringBuilder sb = new StringBuilder();
        Map<Long, String> platformNameMap = CollUtils.listToMap(scenarioPlatformList, ScenarioPlatform::getId, ScenarioPlatform::getPlatformName);
        for (ScenarioPlatform scenarioPlatform : scenarioPlatformList) {
            DSLBlock platformBlock = buildBasicPlatformBlock(scenarioPlatform);
            buildBehaviorBlock(platformBlock,scenarioPlatform.getId(),platformAllocationMap,behaviorMap);
            handlerPlatformParam(platformBlock,scenarioPlatform.getId(),platformParamMap);

            Map<Long, List<ScenarioPlatformComponentParamVO>> componentParamMap = platformComponentParamMap.get(scenarioPlatform.getId());

            // 网络配置
            Map<Long, String> networkComponentMap = networkConfigMap.getOrDefault(scenarioPlatform.getId(), Collections.emptyMap());
            // 内部总线
            Map<Long, String> internalMap = internalLinkMap.getOrDefault(scenarioPlatform.getId(), Collections.emptyMap());
            // 外部链接
            ScenarioPlatformExternalLinkInfoVO externalLinkInfoVO = externalLinkMap.getOrDefault(scenarioPlatform.getId(), null);

            // 处理组件
            if (platformComponentMap.containsKey(scenarioPlatform.getId())) {
                List<ScenarioPlatformComponent> platformComponentList = platformComponentMap.get(scenarioPlatform.getId());
                for (ScenarioPlatformComponent platformComponent : platformComponentList) {
                    String networkName = networkComponentMap.getOrDefault(platformComponent.getId(), null);
                    String internalComponentName = internalMap.getOrDefault(platformComponent.getId(), null);
                    DSLBlock componentBlock = buildScenarioPlatformComponentBlock(platformComponent,componentParamMap,networkName,internalComponentName,externalLinkInfoVO);
                    if (ObjectUtil.isNotNull(componentBlock)) {
                        platformBlock.addSubBlock(componentBlock);
                    }
                }
            }

            // 处理指挥链
            if (chainPlatformMap.containsKey(scenarioPlatform.getId())) {
                ScenarioCommandChainPlatform chainCommandPlatform = chainPlatformMap.get(scenarioPlatform.getId());
                if (!chainMap.containsKey(chainCommandPlatform.getCommandChainId())) {
                    throw new ServiceException("构建脚本失败,生成指挥链失败");
                }
                String self = platformNameMap.getOrDefault(chainCommandPlatform.getCommander(), "SELF");
                ScenarioCommandChain chainCommand = chainMap.get(chainCommandPlatform.getCommandChainId());
                platformBlock.addField("command_chain",chainCommand.getCommandChainName() + CommConstants.BLANK_SPACE + self);
            }

            buildPlatformRoutePlanScript(platformBlock,routePlanMap,routeWayPointMap,scenarioPlatform.getId());
            sb.append(System.lineSeparator()).append(platformBlock.format(0)).append(System.lineSeparator());
        }
        return sb.toString();
    }

    private static void handlerPlatformParam(DSLBlock platformBlock, Long id, Map<Long, List<ScenarioPlatformParamVO>> platformParamMap) {
        if (!platformParamMap.containsKey(id)) {
            return;
        }
        List<ScenarioPlatformParamVO> platformParamList = platformParamMap.get(id);
        for (ScenarioPlatformParamVO scenarioPlatformParamVO : platformParamList) {
            Object value = convertBlockValue(scenarioPlatformParamVO.getValue(),scenarioPlatformParamVO.getUnit());
            platformBlock.addField(scenarioPlatformParamVO.getName(),value.toString());
        }
    }

    private static void buildBehaviorBlock(DSLBlock platformBlock,Long platformId, Map<Long, ScenarioTaskAllocation> platformAllocationMap, Map<Long, Behavior> behaviorMap) {
        if (!platformAllocationMap.containsKey(platformId)) {
            return;
        }
        ScenarioTaskAllocation scenarioTaskAllocation = platformAllocationMap.get(platformId);
        if (!behaviorMap.containsKey(scenarioTaskAllocation.getBehaviorId())) {
            return;
        }
        Behavior behavior = behaviorMap.get(scenarioTaskAllocation.getBehaviorId());
        DSLBlock processorBlock = new DSLBlock();
        processorBlock.setAddPrefix(true);
        processorBlock.setName("processor " + behavior.getName() + " " + behavior.getProcessorName());
        platformBlock.addSubBlock(processorBlock);

        // 开始时间不为空,结束时间一定不为空
        if (ObjectUtil.isNotNull(scenarioTaskAllocation.getStartTime())) {
            DSLBlock executeBlock = new DSLBlock();
            executeBlock.setName("execute at_time " + NumberUtils.processDecimalScaleFive(scenarioTaskAllocation.getStartTime()) + " s absolute");
            executeBlock.addField("PLATFORM.Processor(\"" + behavior.getName() + "\").TurnOn();");
            platformBlock.addSubBlock(executeBlock);

            executeBlock = new DSLBlock();
            executeBlock.setName("execute at_time " + NumberUtils.processDecimalScaleFive(scenarioTaskAllocation.getEndTime()) + " s absolute");
            executeBlock.addField("PLATFORM.Processor(\"" + behavior.getName() + "\").TurnOff();");
            platformBlock.addSubBlock(executeBlock);
        }

        if (ObjectUtil.isNotNull(scenarioTaskAllocation.getExtraScript())) {
            processorBlock.addField(scenarioTaskAllocation.getExtraScript());
        }
    }

    private static void buildPlatformRoutePlanScript(DSLBlock platformBlock, Map<Long, ScenarioRoutePlan> routePlanMap, Map<Long, List<ScenarioRouteWayPoint>> routeWayPointMap, Long platformId) {
        if (!routePlanMap.containsKey(platformId)) {
            return;
        }
        ScenarioRoutePlan routePlan = routePlanMap.get(platformId);
        if (!routeWayPointMap.containsKey(routePlan.getId())) {
            return;
        }
        List<ScenarioRouteWayPoint> routeWayPointList = routeWayPointMap.get(routePlan.getId());
        DSLBlock routeBlock = new DSLBlock();
        platformBlock.addSubBlock(routeBlock);
        routeBlock.setName("route");
        buildRouteWayPointScript(routeBlock,routeWayPointList);

    }

    private static DSLBlock buildBasicPlatformBlock(ScenarioPlatform scenarioPlatform) {
        DSLBlock platformBlock = new DSLBlock();
        String[] coordinate = CoordinateUtils.getCoordinate(scenarioPlatform.getLatitude(), scenarioPlatform.getLongitude());
        platformBlock.setName("platform " + scenarioPlatform.getPlatformName() + CommConstants.BLANK_SPACE + scenarioPlatform.getPlatformType());
        if (StrUtil.isNotBlank(scenarioPlatform.getCamp())) {
            platformBlock.addField("side",scenarioPlatform.getCamp());
        }

        if (ObjectUtil.isNotNull(scenarioPlatform.getHeading())) {
            platformBlock.addField("heading",scenarioPlatform.getHeading() + CommConstants.BLANK_SPACE + scenarioPlatform.getHeadingUnit());
        }

        platformBlock.addField("position",coordinate[0] +
                coordinate[1] +"altitude " +
                NumberUtils.processDecimalScaleFive(scenarioPlatform.getAltitude()) + " meters " + (StrUtil.isNotBlank(scenarioPlatform.getAltitudeReference()) ? scenarioPlatform.getAltitudeReference() : ""));

        return platformBlock;
    }



    // ---------------------------------------------------- 平台脚本-结束 ----------------------------------------------------


    // ---------------------------------------------------- 平台组件脚本-开始 ----------------------------------------------------

    public static void writeScenarioPlatformComponent(ScenarioPlatformComponent platformComponent,String platformName, String rootPath) {
        String platformComponentScript = buildScenarioPlatformComponentScript(platformComponent);
        doWriteScenarioPlatformComponent(platformComponentScript,platformName,rootPath);
    }

    private static void doWriteScenarioPlatformComponent(String platformComponentScript,String platformName, String rootPath) {
        Path platformPath = Paths.get(rootPath, PLATFORM_PATH, PLATFORM_FILE_NAME);
        if (!FileUtil.exist(platformPath.toAbsolutePath().toString())) {
            throw new ServiceException("平台脚本文件未找到");
        }
        appendPlatformEnd(platformPath,platformName,platformComponentScript);
    }

    private static String buildScenarioPlatformComponentScript(ScenarioPlatformComponent platformComponent) {
        DSLBlock componentBlock = buildScenarioPlatformComponentBlock(platformComponent,null,null,null,null);
        if (ObjectUtil.isNull(componentBlock)) {
            return "";
        }
        return componentBlock.format(0);
    }

    private static DSLBlock buildScenarioPlatformComponentBlock(ScenarioPlatformComponent platformComponent,Map<Long, List<ScenarioPlatformComponentParamVO>> componentParamMap,String networkName,String internalComponentName,ScenarioPlatformExternalLinkInfoVO externalLinkInfoVO) {
        // 属于平台类型的组件，并且参数未修改，则跳过
        if (CommConstants.YES.equals(platformComponent.getIsPlatformTypeComponent()) &&
                (MapUtils.isEmpty(componentParamMap) || !componentParamMap.containsKey(platformComponent.getId())) &&
                StrUtils.isBlank(networkName) &&
                StrUtils.isBlank(internalComponentName) &&
                ObjectUtil.isNull(externalLinkInfoVO)) {
            return null;
        }
        DSLBlock componentBlock = new DSLBlock();
        // 平台类型组件
        boolean platformTypeComponent = CommConstants.YES.equals(platformComponent.getIsPlatformTypeComponent());
        if (validateComponentIsEdit(platformTypeComponent,networkName,internalComponentName,externalLinkInfoVO)) {
            componentBlock.setEditPrefix(true);
        } else {
            componentBlock.setAddPrefix(true);
        }
        String componentScriptName = PlatformComponentClassificationEnum.getComponentScriptName(platformComponent.getComponentType());

        if (PlatformComponentClassificationEnum.MOVEMENT.getComponentClassificationName().equals(platformComponent.getComponentType())) {
            // 编辑时不拼接组件名称
            componentBlock.setName(componentScriptName +
                    CommConstants.BLANK_SPACE +
                    (platformTypeComponent ? "" : platformComponent.getComponentTypeName()));
        } else {
            componentBlock.setName(componentScriptName +
                    CommConstants.BLANK_SPACE +
                    (platformTypeComponent ? "" : platformComponent.getComponentName()) +
                    CommConstants.BLANK_SPACE +
                    (platformTypeComponent ? platformComponent.getComponentName() : platformComponent.getComponentOriginalName()));
        }

        // 网络配置
        if (StrUtil.isNotBlank(networkName)) {
            componentBlock.addField("network_name",networkName);
        }

        // 内部总线
        if (StrUtils.isNotBlank(internalComponentName)) {
            componentBlock.addField("internal_link",internalComponentName);
        }

        // 外部链接
        handlerExternalLink(platformComponent,componentBlock,externalLinkInfoVO);

        if (StrUtils.isNotBlank(platformComponent.getExtraScript())) {
            String extraScript = platformComponent.getExtraScript();
            componentBlock.addField(extraScript);
        }
        // 添加数据
        if (MapUtils.isEmpty(componentParamMap)) {
            return componentBlock;
        }
        List<ScenarioPlatformComponentParamVO> componentParamList = componentParamMap.get(platformComponent.getId());
        if (CollUtils.isNotEmpty(componentParamList)) {
            for (ScenarioPlatformComponentParamVO scenarioPlatformComponentParamVO : componentParamList) {
                Object value = convertBlockValue(scenarioPlatformComponentParamVO.getValue(),scenarioPlatformComponentParamVO.getUnit());
                componentBlock.addField(scenarioPlatformComponentParamVO.getName(),value.toString());
            }
        }

        return componentBlock;
    }

    private static void handlerExternalLink(ScenarioPlatformComponent platformComponent, DSLBlock componentBlock, ScenarioPlatformExternalLinkInfoVO externalLinkInfoVO) {
        // 组件非处理器 || 外部链接为空 || 外部链接中无该处理器组件 return
        if (!PlatformComponentClassificationEnum.PROCESSOR.getComponentClassificationName().equals(platformComponent.getComponentType()) ||
                ObjectUtil.isNull(externalLinkInfoVO) ||
                CollUtils.isEmpty(externalLinkInfoVO.getProcessorIdSet()) ||
                !externalLinkInfoVO.getProcessorIdSet().contains(platformComponent.getId())) {
            return;
        }
        // 发送到指挥链
        List<ScenarioPlatformExternalLinkInfoVO.ScenarioPlatformExternalLinkInfo> commandChain = externalLinkInfoVO.getCommandChain();
        handlerExternalLinkCommandChain(commandChain,componentBlock);

        // 发送到平台
        List<ScenarioPlatformExternalLinkInfoVO.ScenarioPlatformExternalLinkInfo> platform = externalLinkInfoVO.getPlatform();
        handlerExternalLinkToPlatform(platform,componentBlock);

        // 发送到指定IP
        List<ScenarioPlatformExternalLinkInfoVO.ScenarioPlatformExternalLinkInfo> assignIP = externalLinkInfoVO.getAssignIP();
        handlerExternalLinkAssignIP(assignIP,componentBlock);

        // 发送到组
        List<ScenarioPlatformExternalLinkInfoVO.ScenarioPlatformExternalLinkInfo> group = externalLinkInfoVO.getGroup();
        handlerExternalLinkGroup(group,componentBlock);
    }

    private static void handlerExternalLinkGroup(List<ScenarioPlatformExternalLinkInfoVO.ScenarioPlatformExternalLinkInfo> group, DSLBlock componentBlock) {
        if (CollUtils.isEmpty(group)) {
            return;
        }
        for (ScenarioPlatformExternalLinkInfoVO.ScenarioPlatformExternalLinkInfo externalLinkInfo : group) {
            componentBlock.addField("report_to_group","WSF_GROUP" +
                    " via " +
                    externalLinkInfo.getTransmittingEquipmentName());
        }
    }

    private static void handlerExternalLinkCommandChain(List<ScenarioPlatformExternalLinkInfoVO.ScenarioPlatformExternalLinkInfo> commandChain, DSLBlock componentBlock) {
        if (CollUtils.isEmpty(commandChain)) {
            return;
        }
        for (ScenarioPlatformExternalLinkInfoVO.ScenarioPlatformExternalLinkInfo externalLinkInfo : commandChain) {
            componentBlock.addField("report_to"," command_chain " +
                    externalLinkInfo.getCommandChainName() +
                    CommConstants.BLANK_SPACE +
                    externalLinkInfo.getCommandLevel() +
                    " via " +
                    externalLinkInfo.getTransmittingEquipmentName()); // TODO 待确认,让前端直接把值给到这个字段
        }
    }

    private static void handlerExternalLinkAssignIP(List<ScenarioPlatformExternalLinkInfoVO.ScenarioPlatformExternalLinkInfo> assignIP, DSLBlock componentBlock) {
        if (CollUtils.isEmpty(assignIP)) {
            return;
        }
        for (ScenarioPlatformExternalLinkInfoVO.ScenarioPlatformExternalLinkInfo externalLinkInfo : assignIP) {
            componentBlock.addField("report_to"," address " +
                    externalLinkInfo.getIpAddress() +
                    " via " +
                    externalLinkInfo.getTransmittingEquipmentName());
        }
    }

    private static void handlerExternalLinkToPlatform(List<ScenarioPlatformExternalLinkInfoVO.ScenarioPlatformExternalLinkInfo> platform,DSLBlock componentBlock) {
        if (CollUtils.isEmpty(platform)) {
            return;
        }
        for (ScenarioPlatformExternalLinkInfoVO.ScenarioPlatformExternalLinkInfo externalLinkInfo : platform) {
            componentBlock.addField("report_to"," platform " +
                    externalLinkInfo.getPurposePlatformName() +
                    " comm " +
                    externalLinkInfo.getReceivingEquipmentName() +
                    " via " +
                    externalLinkInfo.getTransmittingEquipmentName());
        }
    }

    private static boolean validateComponentIsEdit(boolean platformTypeComponent,String networkName,String internalComponentName,ScenarioPlatformExternalLinkInfoVO externalLinkInfoVO) {
        return platformTypeComponent || StrUtils.isNotBlank(networkName) || StrUtils.isNotBlank(internalComponentName) || ObjectUtil.isNotNull(externalLinkInfoVO);
    }


    private static void appendPlatformEnd(Path platformPath,String platformName,String script) {
        try {
            List<String> lines = Files.readAllLines(platformPath, StandardCharsets.UTF_8);
            List<String> result = new ArrayList<>();
            boolean inTargetPlatform = false;
            for (String line : lines) {
                line = line.trim();

                if (line.startsWith("platform ") && line.contains(platformName)) {
                    inTargetPlatform = true;
                }

                if (inTargetPlatform && "end_platform".equals(line)) {
                    result.add("\t"+ script);
                    inTargetPlatform = false;
                }
                result.add(line);
            }
            String finalScript = StrUtils.join("\n", result);
            Files.write(platformPath,finalScript.getBytes(StandardCharsets.UTF_8),StandardOpenOption.TRUNCATE_EXISTING,StandardOpenOption.CREATE);
        } catch (IOException e) {
            e.printStackTrace();
            throw new ServiceException("读取文件异常");
        }
    }

    // ---------------------------------------------------- 平台组件脚本-结束 ----------------------------------------------------

    // ---------------------------------------------------- 指挥链脚本-开始 ----------------------------------------------------

    public static void writeChainCommandScript(String chainName,String platformName, String rootPath,String operator) {
        // 获取平台脚本
        Path platformPath = Paths.get(rootPath, PLATFORM_PATH, PLATFORM_FILE_NAME);
        if (!FileUtil.exist(platformPath.toAbsolutePath().toString())) {
            throw new ServiceException("平台脚本文件未找到");
        }
        String chainCommandScript = buildChainCommandScript(chainName,platformName,platformPath,operator);
        try {
            Files.write(platformPath,chainCommandScript.getBytes(StandardCharsets.UTF_8),StandardOpenOption.TRUNCATE_EXISTING,StandardOpenOption.CREATE);
        } catch (IOException e) {
            e.printStackTrace();
            throw new ServiceException("写入文件失败");
        }
    }

    private static String buildChainCommandScript(String chainName,String platformName,Path platformPath,String operator) {
        try {
            List<String> lines = Files.readAllLines(platformPath, StandardCharsets.UTF_8);
            List<String> result = doBuildChainCommandScript(chainName,platformName, lines,operator);
            return StrUtils.join("\n",result);
        } catch (IOException e) {
            e.printStackTrace();
            throw new ServiceException("读取文件异常");
        }
    }

    private static List<String> doBuildChainCommandScript(String chainName,String platformName, List<String> lines,String operator) {
        List<String> result = new ArrayList<>();

        String script = "command_chain " + chainName + " SELF";
        boolean inTargetPlatform = false;
        for (String line : lines) {
            String trim = line.trim();

            if (trim.startsWith("platform ") && trim.contains(platformName)) {
                inTargetPlatform = true;
            }

            if ("delete".equals(operator) && inTargetPlatform && trim.equals(script)) {
                inTargetPlatform = false;
                continue;
            }

            if ("add".equals(operator) && inTargetPlatform && "end_platform".equals(trim)) {
                result.add("\t"+ script);
                inTargetPlatform = false;
            }

            result.add(line);
        }
        return result;
    }




    // ---------------------------------------------------- 指挥链脚本-结束 ----------------------------------------------------

    public static String convertValue(String value,String param) {
        if (StrUtils.isBlank(value)) {
            return "";
        }
        if (value.equals("false")) {
            value = "";
        } else if (value.equals("true")) {
            value = param;
        }
        return value;
    }

    public static Object convertBlockValue(Object value,String unit) {
        if (Objects.isNull(value)) {
            return "";
        }
        if (value.toString().equals("true") || value.toString().equals("false")) {
            return "";
        }
        if (StrUtil.isNotBlank(unit)) {
            value = value + CommConstants.BLANK_SPACE + unit;
        }
        return value;
    }

    public static String insertOtherParam(String script, ModelVO.PlatformType platformType) {
        if (StrUtils.isBlank(platformType.getIcon())) {
            return script;
        }
        List<String> lineList = new ArrayList<>(Arrays.asList(script.split("\n",-1)));
        List<String> newLine = new ArrayList<>();
        for (String line : lineList) {
            newLine.add(line);
            if (line.startsWith("platform_type")) {
                newLine.add("    icon " + platformType.getIcon());
            }
        }
        return StrUtils.join("\n",newLine);
    }


//    /**
//     * 获取脚本位置
//     * @param para 参数
//     * @return
//     */
//    public static PlatformScriptLocationVO getPlatformScriptLocation(GoToPlatformPara para, ScenarioPlatformComponent platformComponent, String rootPath) {
//        Path platformPath = Paths.get(rootPath, PLATFORM_PATH, PLATFORM_FILE_NAME);
//
//        try {
//            String startScript = "";
//            String endScript = "";
//            // 组件名称为空，定位整个脚本位置
//            if (StrUtils.isBlank(para.getComponentName())) {
//                startScript = "platform " + para.getPlatformName();
//                endScript = "end_platform";
//            } else {
//                String componentScriptName = PlatformComponentClassificationEnum.getComponentScriptName(platformComponent.getComponentType());
//                startScript = "add " + componentScriptName + platformComponent.getComponentTypeName();
//                endScript = "end_" + componentScriptName;
//            }
//            List<String> lines = Files.readAllLines(platformPath);
//            int beginLine = -1;
//            int endLine = -1;
//            int beginCharacter = -1;
//            int endCharacter = -1;
//            boolean inTargetPlatform = false;
//            for (int i = 0; i < lines.size(); i++) {
//                String line = lines.get(i);
//                if (line.startsWith(startScript)) {
//                    beginLine = i;
//                    beginCharacter = StrUtils.firstValidCharIndex(line);
//                    inTargetPlatform = true;
//                }
//
//                if (inTargetPlatform && line.equals(endScript)) {
//                    endLine = i;
//                    endCharacter = StrUtils.lastValidCharIndex(line);
//                    inTargetPlatform = false;
//                }
//            }
//            PlatformScriptLocationVO locationVO = new PlatformScriptLocationVO();
//            PlatformScriptLocationVO.Range range = new PlatformScriptLocationVO.Range();
//            locationVO.setRange(range);
//            locationVO.setUri(PLATFORM_PATH + "/" + PLATFORM_FILE_NAME);
//            PlatformScriptLocationVO.Location begin = new PlatformScriptLocationVO.Location();
//            begin.setCharacter(String.valueOf(beginCharacter));
//            begin.setLine(String.valueOf(beginLine));
//            range.setBegin(begin);
//
//            PlatformScriptLocationVO.Location end = new PlatformScriptLocationVO.Location();
//            end.setCharacter(String.valueOf(endCharacter));
//            end.setLine(String.valueOf(endLine));
//            range.setEnd(end);
//            return locationVO;
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//    }
}
