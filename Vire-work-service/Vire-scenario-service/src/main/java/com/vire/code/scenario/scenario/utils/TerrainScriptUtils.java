package com.vire.code.scenario.scenario.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 启动脚本中的地形配置处理工具。
 */
public final class TerrainScriptUtils {

    private static final Pattern TERRAIN_BLOCK_PATTERN = Pattern.compile(
            "(?m)^[\\t ]*terrain[\\t ]*(?:\\r\\n|\\n|\\r)[\\s\\S]*?^[\\t ]*end_terrain[\\t ]*(?=\\r?$)");

    private static final Pattern GEOTIFF_LINE_PATTERN = Pattern.compile(
            "(?m)^([\\t ]*geotiff)(?:[\\t ]+[^\\r\\n]*)?[\\t ]*(?=\\r?$)");

    private static final Pattern GEOTIFF_PATH_PATTERN = Pattern.compile(
            "(?m)^[\\t ]*geotiff(?:[\\t ]+([^\\r\\n]*))?[\\t ]*(?=\\r?$)");

    private static final Pattern GEOTIFF_REMOVE_PATTERN = Pattern.compile(
            "(?m)^[\\t ]*geotiff(?:[\\t ]+[^\\r\\n]*)?[\\t ]*(?:\\r\\n|\\n|\\r)?");

    private static final Pattern TERRAIN_START_LINE_PATTERN = Pattern.compile(
            "(?m)^[\\t ]*terrain[\\t ]*(?:\\r\\n|\\n|\\r)?");

    private static final Pattern TERRAIN_END_LINE_PATTERN = Pattern.compile(
            "(?m)^[\\t ]*end_terrain[\\t ]*(?=\\r?$)");

    private TerrainScriptUtils() {
    }

    /**
     * 新增或更新地形块中的高程文件路径。
     */
    public static String setGeotiffPath(String script, String geotiffPath) {
        String content = script == null ? "" : script;
        String path = geotiffPath.trim();
        Matcher terrainMatcher = TERRAIN_BLOCK_PATTERN.matcher(content);

        if (!terrainMatcher.find()) {
            return appendTerrainBlock(content, path);
        }

        String terrainBlock = terrainMatcher.group();
        Matcher geotiffMatcher = GEOTIFF_LINE_PATTERN.matcher(terrainBlock);
        String updatedTerrainBlock;
        if (geotiffMatcher.find()) {
            String replacement = geotiffMatcher.group(1) + " " + path;
            updatedTerrainBlock = geotiffMatcher.replaceFirst(Matcher.quoteReplacement(replacement));
        } else {
            updatedTerrainBlock = insertGeotiffLine(terrainBlock, path);
        }

        return content.substring(0, terrainMatcher.start())
                + updatedTerrainBlock
                + content.substring(terrainMatcher.end());
    }

    /**
     * 获取地形块中的高程文件路径，未配置时返回空字符串。
     */
    public static String getGeotiffPath(String script) {
        if (script == null || script.isEmpty()) {
            return "";
        }

        Matcher terrainMatcher = TERRAIN_BLOCK_PATTERN.matcher(script);
        if (!terrainMatcher.find()) {
            return "";
        }

        Matcher geotiffMatcher = GEOTIFF_PATH_PATTERN.matcher(terrainMatcher.group());
        if (!geotiffMatcher.find() || geotiffMatcher.group(1) == null) {
            return "";
        }
        return geotiffMatcher.group(1).trim();
    }

    /**
     * 删除地形块中的高程文件路径。地形块没有其他配置时一并删除空地形块。
     */
    public static String removeGeotiffPath(String script) {
        if (script == null || script.isEmpty()) {
            return script == null ? "" : script;
        }

        Matcher terrainMatcher = TERRAIN_BLOCK_PATTERN.matcher(script);
        if (!terrainMatcher.find()) {
            return script;
        }

        String terrainBlock = terrainMatcher.group();
        Matcher geotiffMatcher = GEOTIFF_REMOVE_PATTERN.matcher(terrainBlock);
        if (!geotiffMatcher.find()) {
            return script;
        }

        String updatedTerrainBlock = geotiffMatcher.replaceFirst("");
        String remainingSettings = TERRAIN_START_LINE_PATTERN.matcher(updatedTerrainBlock).replaceFirst("");
        remainingSettings = TERRAIN_END_LINE_PATTERN.matcher(remainingSettings).replaceFirst("");
        if (!remainingSettings.trim().isEmpty()) {
            return script.substring(0, terrainMatcher.start())
                    + updatedTerrainBlock
                    + script.substring(terrainMatcher.end());
        }

        String before = script.substring(0, terrainMatcher.start());
        String after = script.substring(terrainMatcher.end());
        String lineSeparator = detectLineSeparator(script);
        if (after.startsWith(lineSeparator)) {
            after = after.substring(lineSeparator.length());
        }
        if (after.isEmpty() && before.endsWith(lineSeparator + lineSeparator)) {
            before = before.substring(0, before.length() - lineSeparator.length());
        }
        return before + after;
    }

    private static String appendTerrainBlock(String script, String path) {
        String lineSeparator = detectLineSeparator(script);
        String terrainBlock = "terrain" + lineSeparator
                + "   geotiff " + path + lineSeparator
                + "end_terrain";

        if (script.isEmpty()) {
            return terrainBlock;
        }

        String separator = endsWithLineSeparator(script)
                ? lineSeparator
                : lineSeparator + lineSeparator;
        return script + separator + terrainBlock;
    }

    private static String insertGeotiffLine(String terrainBlock, String path) {
        String lineSeparator = detectLineSeparator(terrainBlock);
        int firstLineEnd = terrainBlock.indexOf(lineSeparator);
        if (firstLineEnd < 0) {
            return terrainBlock;
        }

        String terrainLine = terrainBlock.substring(0, firstLineEnd);
        int indentationLength = 0;
        while (indentationLength < terrainLine.length()) {
            char character = terrainLine.charAt(indentationLength);
            if (character != ' ' && character != '\t') {
                break;
            }
            indentationLength++;
        }
        String indentation = terrainLine.substring(0, indentationLength);
        String geotiffLine = indentation + "   geotiff " + path + lineSeparator;
        return terrainBlock.substring(0, firstLineEnd + lineSeparator.length())
                + geotiffLine
                + terrainBlock.substring(firstLineEnd + lineSeparator.length());
    }

    private static String detectLineSeparator(String content) {
        if (content.contains("\r\n")) {
            return "\r\n";
        }
        if (content.contains("\r")) {
            return "\r";
        }
        return "\n";
    }

    private static boolean endsWithLineSeparator(String content) {
        return content.endsWith("\n") || content.endsWith("\r");
    }
}
