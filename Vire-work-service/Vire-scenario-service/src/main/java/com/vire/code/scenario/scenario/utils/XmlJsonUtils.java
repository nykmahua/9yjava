package com.vire.code.scenario.scenario.utils;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Maps;
import org.apache.commons.compress.utils.Lists;
import org.json.JSONML;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * xml 和 Json 互转
 *
 * @author vire
 * @date 2021/10/18 15:48
 */
public class XmlJsonUtils {

    /**
     * 将xml 转换为 json 字符串
     *
     * @param xml 字符串内容
     * @return java.lang.String
     * @author vire
     * @date 2021/10/8 11:38
     */
    public static String xmlFileToJson(String xml) {
        if (Objects.isNull(xml)) {
            return "";
        }
        return JSONML.toJSONObject(xml).toString();
    }

    /**
     * 将json转换为 xml 字符串
     *
     * @param json
     * @return java.lang.String
     * @author vire
     * @date 2021/10/9 10:21
     */
    public static String jsonToXml(String json) {
        if (!JSONUtil.isTypeJSON(json)) {
            return null;
        }
        String xmlString = JSONML.toString(new org.json.JSONObject(json));
        return new String(xmlString.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8);
    }

    /**
     * 获取Json 数据中的Path 路径 如 “data.student.age”
     *
     * @param jsonObject Json对象
     * @return java.util.List<java.lang.String>
     * @author vire
     * @date 2022/7/1 10:41
     */
    public static List<String> getListJson(JSONObject jsonObject) {
        // 获取到所有jsonpath后，获取所有的key
        List<String> jsonPaths = JSONPath.paths(jsonObject).keySet()
                .stream()
                .collect(Collectors.toList());
        //去掉根节点key
        List<String> parentNode = new ArrayList<>();
        //根节点key
        parentNode.add("/");
        //循环获取父节点key，只保留叶子节点
        for (int i = 0; i < jsonPaths.size(); i++) {
            if (jsonPaths.get(i).lastIndexOf("/") > 0) {
                parentNode.add(jsonPaths.get(i).substring(0, jsonPaths.get(i).lastIndexOf("/")));
            }
        }
        //remove父节点key
        for (String parentNodeJsonPath : parentNode) {
            jsonPaths.remove(parentNodeJsonPath);
        }
        List<String> jsonPathList = new ArrayList<>();
        Iterator<String> jsonPath = jsonPaths.iterator();
        //将/替换为点.
        while (jsonPath.hasNext()) {
            jsonPathList.add(jsonPath.next().replaceFirst("/", "").replaceAll("/", "."));
        }
        //排序
        Collections.sort(jsonPathList);
        return jsonPathList;
    }

    /**
     * 获取Json 数据中的Path 路径 如 “data.student.age”
     *
     * @param json Json字符串
     * @return java.util.List<java.lang.String>
     * @author vire
     * @date 2022/7/1 10:41
     */
    public static List<String> getListJson(String json) {
        // 转换为Json对象
        JSONObject jsonObject = JSON.parseObject(json);
        return getListJson(jsonObject);
    }

    public static Map<String, List<String>> JsonPathTransitionMap(List<String> jsonPaths) {
        Map<String, List<String>> result = Maps.newHashMap();
        jsonPaths.stream().forEach(path -> {
            if (path.split("\\.").length < 2) {
                return;
            }
            String key = path.substring(0, path.lastIndexOf("."));
            if (!result.containsKey(key)) {
                List<String> values = Lists.newArrayList();
                result.put(key, values);
            } else {
                String value = path.substring(path.lastIndexOf(".") + 1);
                result.get(key).add(value);
            }
        });
        return result;
    }

}
