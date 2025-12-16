package com.vire.code.scenario.scenario.utils.script;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.model.Environmental;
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
        replaceBlockAndWriteFile(environmentalScript, "global_environment", path);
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
            block.addField("wind_speed", NumberUtils.formatDecimal(environmental.getWindSpeed()) + " m/s");
        }
        // 风向
        if (ObjectUtil.isNotNull(environmental.getWindDirection())) {
            block.addField("wind_direction",NumberUtils.formatDecimal(environmental.getWindDirection()) + " degrees");
        }
        // 云层范围
        if (ObjectUtil.isNotNull(environmental.getCloudRangeMin()) || ObjectUtil.isNotNull(environmental.getCloudRangeMax())) {
            block.addField("cloud_altitude_limits",ObjectUtil.isNull(environmental.getCloudRangeMin()) ? "0" : NumberUtils.formatDecimal(environmental.getCloudRangeMin()) + " m " + (ObjectUtil.isNull(environmental.getCloudRangeMax()) ? "0" : NumberUtils.formatDecimal(environmental.getCloudRangeMax()) + " m"));
        }
        // 含水密度
        if (ObjectUtil.isNotNull(environmental.getWaterDensity())) {
            block.addField("cloud_water_density",NumberUtils.formatDecimal(environmental.getWaterDensity()) + " kg/m^3");
        }
        // 降雨高度
        if (ObjectUtil.isNotNull(environmental.getRainfallHeight())) {
            block.addField("rain_altitude_limit",NumberUtils.formatDecimal(environmental.getRainfallHeight()) + " m");
        }
        // 降雨速度
        if (ObjectUtil.isNotNull(environmental.getRainfallRate())) {
            block.addField("rain_rate",NumberUtils.formatDecimal(environmental.getRainfallRate()) + " m/s");
        }
        return block.format(0);
    }


    /**
     * 替换原脚本内容并写入文件
     * @param script 需添加进脚本内容
     * @param blockName 脚本块名称
     * @param path 文件内容
     * @return
     */
    private static void replaceBlockAndWriteFile(String script,String blockName,Path path) {
        try {
            String content = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);

            Pattern pattern = Pattern.compile("(?sm)^\\s*" + blockName + "\\b[\\s\\S]*?^\\s*end_" + blockName + "\\b");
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
}
