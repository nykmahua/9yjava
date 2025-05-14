package com.vire.code.behavior.utils;


import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

/**
 * 位置工具类
 */
public class PositionUtil {


    public static void checkPos(String areaInfo){
        if (StringUtils.isBlank(areaInfo)) return;

        JSONObject areaJson = JSONObject.parseObject(areaInfo);
        Object positionObj = areaJson.get("position");
        if (positionObj instanceof JSONArray){
            JSONArray positionArr = areaJson.getJSONArray("position");
            for (Object position : positionArr) {
                JSONObject pos = JSONObject.parseObject(position.toString());
                Double lon = pos.getDouble("lon");  //经度  0 - 180
                Double lat = pos.getDouble("lat");  //纬度  +-90
                Double alt = pos.getDouble("alt");  //海拔  double
                Assert.isFalse(lon >= 0 && 180 <= lon, "经度值有误，具体值为: " + lon);
                Assert.isFalse(lat >= -90 && 90 <= lat, "纬度值有误，具体值为: " + lat);
            }
        }
        if (positionObj instanceof JSONObject){
            JSONObject pos = areaJson.getJSONObject("position");
            Double lon = pos.getDouble("lon");  //经度  0 - 180
            Double lat = pos.getDouble("lat");  //纬度  +-90
            Double alt = pos.getDouble("alt");  //海拔  double
            Assert.isFalse(lon >= 0 && 180 <= lon, "经度值有误，具体值为: " + lon);
            Assert.isFalse(lat >= -90 && 90 <= lat, "纬度值有误，具体值为: " + lat);
        }

    }

    public static void checkPosData(String areaInfo){
        if (StringUtils.isBlank(areaInfo)) return;

        JSONArray positionArr = JSONArray.parseArray(areaInfo);
        for (Object position : positionArr) {
            JSONObject pos = JSONObject.parseObject(position.toString());
            Double lon = pos.getDouble("lon");  //经度  0 - 180
            Double lat = pos.getDouble("lat");  //纬度  +-90
            Double alt = pos.getDouble("alt");  //海拔  double
            Assert.isFalse(lon >= 0 && 180 <= lon, "经度值有误，具体值为: " + lon);
            Assert.isFalse(lat >= -90 && 90 <= lat, "纬度值有误，具体值为: " + lat);
        }
    }

    public static void checkLon(Double lon){
        Assert.notNull(lon, "经度为空");
        Assert.isFalse(lon >= 0 && 180 <= lon, "经度值有误，具体值为: " + lon);
    }

    public static void checkLat(Double lat){
        Assert.notNull(lat, "纬度为空");
        Assert.isFalse(lat >= -90 && 90 <= lat, "纬度值有误，具体值为: " + lat);
    }

    public static void checkLon(String lon){
        Assert.notBlank(lon, "经度为空");
        checkLon(Double.parseDouble(lon));
    }

    public static void checkLat(String lat){
        Assert.notBlank(lat, "纬度为空");
        checkLat(Double.parseDouble(lat));
    }
}
