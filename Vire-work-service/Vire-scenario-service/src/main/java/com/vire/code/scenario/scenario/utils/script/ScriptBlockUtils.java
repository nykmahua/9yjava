package com.vire.code.scenario.scenario.utils.script;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.PathUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.model.*;
import com.vire.code.scenario.scenario.utils.NumberUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 脚本工具类
 */

public class ScriptBlockUtils {

    private static final String PLATFORM_PATH = "platforms";
    private static final String PLATFORM_FILE_NAME = "platform.txt";

    /** 路径文件 */
    private static final String ROUTE_PATH = "route";
    private static final String ROUTE_FILE_NAME = "route.txt";

    /** 区域文件 */
    private static final String ZONE_PATH = "zones";
    private static final String ZONE_FILE_NAME = "zone.txt";

    // ---------------------------------------------------- 环境配置脚本-开始 ----------------------------------------------------

    /**
     * 写入环境变量脚本
     * @param environmental
     * @param startUpFile
     */
    public static void writeEnvironmentalScript(Environmental environmental, String startUpFile) {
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
    private static String buildEnvironmentalScript(Environmental environmental) {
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



    // ---------------------------------------------------- 路径规划脚本-开始 ----------------------------------------------------

    public static void writeRoutePlanScript(List<RoutePlan> routePlans, String rootPath) {
        if (CollUtil.isEmpty(routePlans)) {
            return;
        }
        String routeName = routePlans.get(0).getRouteName();
        String routeScript = buildRoutePlanScript(routePlans);
        doWriteRoutePlanScript(routeScript,routeName,rootPath);
    }

    private static void doWriteRoutePlanScript(String routeScript,String routeName, String rootPath) {
        Path routePath = Paths.get(rootPath,ROUTE_PATH,ROUTE_FILE_NAME);
        if (!FileUtil.exist(routePath.toAbsolutePath().toString())) {
            FileUtil.touch(routePath.toAbsolutePath().toString());
        }
        replaceBlockAndWriteFile(routeScript,"route",routeName,routePath,true);
    }

    private static String buildRoutePlanScript(List<RoutePlan> routePlans) {
        DSLBlock routeBlock = new DSLBlock();
        routeBlock.setName("route " + routePlans.get(0).getRouteName());
        for (RoutePlan routePlan : routePlans) {
            routeBlock.addField("label",routePlan.getWaypointName());
            routeBlock.addField("position",NumberUtils.processDecimalScaleFive(routePlan.getLatitude()) + "n " +
                    NumberUtils.processDecimalScaleFive(routePlan.getLongitude()) + "w altitude " +
                    NumberUtils.processDecimalScaleFive(routePlan.getAltitude()) + " " + routePlan.getAltitudeUnit() +
                    (ObjectUtil.isNotNull(routePlan.getAltitudeReference()) ? " " + routePlan.getAltitudeReference() : "") +
                    (ObjectUtil.isNotNull(routePlan.getSpeed()) ? " speed " + NumberUtils.processDecimalScaleFive(routePlan.getSpeed()) : "") + " " +
                    (ObjectUtil.isNotNull(routePlan.getSpeedUnit()) ? routePlan.getSpeedUnit() : "") +
                    (ObjectUtil.isNotNull(routePlan.getClimbRate()) ? " climb_rate " + NumberUtils.processDecimalScaleFive(routePlan.getClimbRate()) + " " + routePlan.getClimbRateUnit() : "") +
                    (ObjectUtil.isNotNull(routePlan.getLinearAcceleration()) ? " linear_acceleration " + NumberUtils.processDecimalScaleFive(routePlan.getLinearAcceleration()) + " " + routePlan.getLinearAccelerationUnit() : "") +
                    (ObjectUtil.isNotNull(routePlan.getRadialAcceleration()) ? " radial_acceleration " + NumberUtils.processDecimalScaleFive(routePlan.getRadialAcceleration()) + " " + routePlan.getRadialAccelerationUnit() : "") +
                    (ObjectUtil.isNotNull(routePlan.getTurnDirection()) ? " turn " + routePlan.getTurnDirection() : "") +
                    (ObjectUtil.isNotNull(routePlan.getRouteEnd()) ? routePlan.getRouteEnd() : "") +
                    (ObjectUtil.isNotNull(routePlan.getWaypointMode()) ? routePlan.getWaypointMode() : "") +
                    (ObjectUtil.isNotNull(routePlan.getAltitudeReference()) ? " ft " + routePlan.getAltitudeReference() : "")
                    );
            if (StrUtil.isNotBlank(routePlan.getSkip())) {
                routeBlock.addField("goto",routePlan.getSkip());
            }
        }
        return routeBlock.format(0);
    }



    // ---------------------------------------------------- 路径规划脚本-结束 ----------------------------------------------------


    // ---------------------------------------------------- 区域规划脚本-开始 ----------------------------------------------------

    public static void writeAreaPlanScript(AreaPlan areaPlan,List<AreaBoundaryPoint> areaBoundaryPointList, String rootPath) {
        String areaScript = buildAreaPlanScript(areaPlan,areaBoundaryPointList);
        doWriteAreaPlanScript(areaScript,areaPlan.getAreaName(),rootPath);
    }

    private static void doWriteAreaPlanScript(String areaScript, String areaName, String rootPath) {
        Path areaPath = Paths.get(rootPath,ZONE_PATH,ZONE_FILE_NAME);
        if (!FileUtil.exist(areaPath.toAbsolutePath().toString())) {
            FileUtil.touch(areaPath.toAbsolutePath().toString());
        }
        replaceBlockAndWriteFile(areaScript,"zone",areaName,areaPath,true);
    }

    private static String buildAreaPlanScript(AreaPlan areaPlan,List<AreaBoundaryPoint> areaBoundaryPointList) {
        DSLBlock areaBlock = new DSLBlock();
        areaBlock.setName("zone " + areaPlan.getAreaName());

        if (StrUtil.isNotBlank(areaPlan.getAreaType())) {
            areaBlock.addField(areaPlan.getAreaType(),"");
        }

        if (StrUtil.isNotBlank(areaPlan.getFillColor())) {
            areaBlock.addField("fill_color",areaPlan.getFillColor());
        }

        if (StrUtil.isNotBlank(areaPlan.getBoundaryColor())) {
            areaBlock.addField("line_color",areaPlan.getBoundaryColor());
        }

        if (ObjectUtil.isNotNull(areaPlan.getMinAltitude())) {
            areaBlock.addField("minimum_altitude",NumberUtils.processDecimalScaleFive(areaPlan.getMinAltitude()) + " " + areaPlan.getMinAltitudeUnit());
        }

        if (ObjectUtil.isNotNull(areaPlan.getMaxAltitude())) {
            areaBlock.addField("maximum_altitude",NumberUtils.processDecimalScaleFive(areaPlan.getMaxAltitude()) + " " + areaPlan.getMaxAltitudeUnit());
        }

        if (ObjectUtil.isNotNull(areaPlan.getAzimuth())) {
            areaBlock.addField("heading",NumberUtils.processDecimalScaleFive(areaPlan.getAzimuth()) + " " + areaPlan.getAzimuthUnit());
        }

        if (CollUtil.isEmpty(areaBoundaryPointList)) {
            return areaBlock.format(0);
        }

        areaBlock.addField("lat_lon","");
        for (AreaBoundaryPoint areaBoundaryPoint : areaBoundaryPointList) {
            areaBlock.addField("point",NumberUtils.processDecimalScaleFive(areaBoundaryPoint.getLatitude()) + "N " + NumberUtils.processDecimalScaleFive(areaBoundaryPoint.getLongitude()) + "E");
        }
        return areaBlock.format(0);
    }



    // ---------------------------------------------------- 区域规划脚本-结束 ----------------------------------------------------


    // ---------------------------------------------------- 平台脚本-开始 ----------------------------------------------------

    public static void writeScenarioPlatformScript(ScenarioPlatform scenarioPlatform, String rootPath) {
        String platformScript = buildScenarioPlatformScript(scenarioPlatform);
        doWriteScenarioPlatformScript(platformScript,scenarioPlatform.getPlatformName(),rootPath);
    }

    private static void doWriteScenarioPlatformScript(String platformScript, String platformName, String rootPath) {
        // 如需一个平台一个文件把 PLATFORM_FILE_NAME 换成 platformName 即可
        Path platformPath = Paths.get(rootPath,PLATFORM_PATH,PLATFORM_FILE_NAME);
        if (!FileUtil.exist(platformPath.toAbsolutePath().toString())) {
            FileUtil.touch(platformPath.toAbsolutePath().toString());
        }
        replaceBlockAndWriteFile(platformScript,"platform",platformName,platformPath,true);
    }

    private static String buildScenarioPlatformScript(ScenarioPlatform scenarioPlatform) {
        DSLBlock platformBlock = new DSLBlock();
        platformBlock.setName("platform " + scenarioPlatform.getPlatformName() + " " + scenarioPlatform.getPlatformType());
        if (StrUtil.isNotBlank(scenarioPlatform.getCamp())) {
            platformBlock.addField("side",scenarioPlatform.getCamp());
        }
        platformBlock.addField("heading",scenarioPlatform.getHeading() + " " + scenarioPlatform.getHeadingUnit());
        platformBlock.addField("position",NumberUtils.processDecimalScaleFive(scenarioPlatform.getLatitude()) + "n " +
                NumberUtils.processDecimalScaleFive(scenarioPlatform.getLongitude()) + "e altitude " +
                NumberUtils.processDecimalScaleFive(scenarioPlatform.getAltitude()) + " meters " + scenarioPlatform.getAltitudeReference());
        return platformBlock.format(0);
    }

    // ---------------------------------------------------- 平台脚本-结束 ----------------------------------------------------
}
