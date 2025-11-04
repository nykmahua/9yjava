package com.vire.code.scenario.scenario.utils;

import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.form.EquivalentPlatformCreateRequest;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EquivalentPlatformHelper {

    private static final Pattern VAR_PATTERN = Pattern.
            compile("@var\\(\\s*([\\u4e00-\\u9fa5\\w]+)\\s*\\)");

    private static final String E_PLATFORM_PATH = "platforms/v_probability_detection.txt";


    private static final String TEMPLATE = "" +
            "platform_type PRO_DETECTION_MODE WSF_PLATFORM\n" +
            "   icon elr_sam_ttr_radar_icon\n" +
            "   side red\n" +
            "\n" +
            "   script_variables\n" +
            "      double detection_rate = @var(detection_rate);\n" +
            "      double identify_rate = @var(identify_rate);\n" +
            "      Map<string, int> detection = Map<string, int>();\n" +
            "   end_script_variables\n" +
            "   \n" +
            "   sensor radar WSF_GEOMETRIC_SENSOR\n" +
            "      on\n" +
            "      ignore_same_side\n" +
            "      frame_time @var(frame_time) @var(frame_time_unit)\n" +
            "      maximum_range @var(detect_range) @var(detect_range_unit)\n" +
            "      internal_link proc\n" +
            "      check_terrain_masking false\n" +
            "      script bool OnSensorDetectionAttempt(WsfPlatform aTarget, WsfSensorInteraction aInteraction)\n" +
            "         double time = TIME_NOW;\n" +
            "         string name = aTarget.Name();\n" +
            "         double detection_num = WsfRandom.Uniform();\n" +
            "         double identify_num = WsfRandom.Uniform();\n" +
            "         if(detection_num <= detection_rate) \n" +
            "         {\n" +
            "            if(detection.Exists(aTarget.Name()) && detection[aTarget.Name()] == 2)\n" +
            "            {\n" +
            "               if(identify_num <= identify_rate) return true;\n" +
            "               return false;\n" +
            "            }\n" +
            "            else if(!detection.Exists(aTarget.Name()))\n" +
            "            {\n" +
            "               detection.Set(aTarget.Name(), 1);\n" +
            "               return false;\n" +
            "            }\n" +
            "            else\n" +
            "            {\n" +
            "               detection[aTarget.Name()] = detection[aTarget.Name()] + 1;\n" +
            "               return false;\n" +
            "            }\n" +
            "         }\n" +
            "         else\n" +
            "         {\n" +
            "            detection.Erase(aTarget.Name());\n" +
            "            return false;\n" +
            "         }           \n" +
            "      end_script\n" +
            "      reports_location\n" +
            "      reports_velocity\n" +
            "      reports_iff\n" +
            "      reports_side\n" +
            "      reports_range\n" +
            "      reports_bearing\n" +
            "   end_sensor\n" +
            "   \n" +
            "   add processor proc WSF_TRACK_PROCESSOR\n" +
            "      \n" +
            "   end_processor\n" +
            "end_platform_type\n" +
            "\n" +
            "platform @var(name) PRO_DETECTION_MODE\n" +
            "   side @var(side)\n" +
            "   position @var(latitude) @var(longitude)\n" +
            "   altitude @var(altitude) @var(altitude_unit)\n" +
            "end_platform\n";

    public static void create(
            String scenarioPath,
            String startupFilePath,
            EquivalentPlatformCreateRequest request) throws IOException {
        String platformScript = createPlatformScript(request);
        writePlatform(platformScript, scenarioPath, startupFilePath);
    }

    public static void remove(
            String scenarioPath,
            String startupFilePath) throws IOException {

        // 删除模型文件
        File platformFile = Paths.get(scenarioPath, E_PLATFORM_PATH).toFile();
        if (platformFile.exists()) {
            FileUtils.deleteQuietly(platformFile);
        }

        // 删除include_once
        File startupFile = Paths.get(scenarioPath, startupFilePath).toFile();
        if (!startupFile.exists()) {
            throw new ServiceException("启动文件" + startupFilePath + "不存在");
        }

        String startupScript = FileUtils.readFileToString(startupFile, StandardCharsets.UTF_8);
        startupScript = removeInclude(startupScript);
        FileUtils.writeStringToFile(startupFile, startupScript, StandardCharsets.UTF_8);
    }

    public static String createPlatformScript(EquivalentPlatformCreateRequest request) {
        Matcher matcher = VAR_PATTERN.matcher(TEMPLATE);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String name = null;
            if (matcher.groupCount() > 0) {
                name = StringUtils.trim(matcher.group(1));
            }
            if (name == null) {
                continue;
            }
            String value = null;
            switch (name) {
                case "detection_rate":
                    value = String.valueOf(request.getDetectProbability());
                    break;
                case "detect_range":
                    value = String.valueOf(request.getDetectRange());
                    break;
                case "detect_range_unit":
                    value = request.getDetectRangeUnit();
                    break;
                case "name":
                    value = request.getName();
                    break;
                case "side":
                    value = request.getSide();
                    break;
                case "latitude":
                    value = convertDegrees(request.getLatitude(), true);
                    break;
                case "longitude":
                    value = convertDegrees(request.getLongitude(), false);
                    break;
                case "altitude":
                    value = String.valueOf(request.getAltitude());
                    break;
                case "altitude_unit":
                    value = request.getAltitudeUnit();
                    break;
                case "identify_rate":
                    value = String.valueOf(request.getRecognitionProbability());
                    break;
                case "frame_time":
                    value = String.valueOf(request.getDetectFrequency());
                    break;
                case "frame_time_unit":
                    value = request.getFrameTimeUnit();
                    break;
            }
            matcher.appendReplacement(sb, value == null ? "" : value);
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private static String convertDegrees(double decimalDegree, boolean isLatitude) {
        String degree = String.valueOf(Math.abs(decimalDegree));
        if (isLatitude) {
            degree += (decimalDegree >= 0) ? "n" : "s";
        } else {
            degree += (decimalDegree >= 0) ? "e" : "w";
        }
        return degree;
    }

    private static void writePlatform(String platformScript, String scenarioPath, String startupFilePath) throws IOException {
        File startupFile = Paths.get(scenarioPath, startupFilePath).toFile();
        if (!startupFile.exists()) {
            throw new ServiceException("启动文件" + startupFilePath + "不存在");
        }
        File platformFile = Paths.get(scenarioPath, E_PLATFORM_PATH).toFile();

        // 写入脚本
        FileUtils.writeStringToFile(platformFile, platformScript, StandardCharsets.UTF_8);

        // 写入include_once
        String startupScript = FileUtils.readFileToString(startupFile, StandardCharsets.UTF_8);
        startupScript = removeInclude(startupScript);
        startupScript = addInclude(startupScript);
        FileUtils.writeStringToFile(startupFile, startupScript, StandardCharsets.UTF_8);
    }

    private static String removeInclude(String startupScript) {
        String[] lines = startupScript.split("\\R");
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            String includeStr = "include_once " + EquivalentPlatformHelper.E_PLATFORM_PATH;
            if (StringUtils.startsWith(line, includeStr)) {
                line = StringUtils.replace(line, includeStr, "", -1);
            }
            if (StringUtils.isBlank(line)) {
                continue;
            }
            sb.append(line).append("\n");
        }
        return sb.toString();
    }

    private static String addInclude(String startupScript) {
        if (startupScript.charAt(startupScript.length() - 1) != '\n') {
            startupScript += '\n';
        }
        return startupScript + "include_once " + EquivalentPlatformHelper.E_PLATFORM_PATH + "\n";
    }

}
