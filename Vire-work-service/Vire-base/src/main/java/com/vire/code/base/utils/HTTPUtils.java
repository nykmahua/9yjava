package com.vire.code.base.utils;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.vire.code.base.entity.vo.hg.HGPoiVO;
import com.vire.code.exception.ServiceException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * HTTP 请求调用工具类
 */

public class HTTPUtils {

    private static final String HG_POI_ADDRESS = "http://127.0.0.1:8088/freexserver/dataserver/poi/query/place";

    public static List<HGPoiVO> invokeHTTPHGPoi(String location) {
        Map<String,Object> params = new HashMap<>();
        params.put("page_num",1);
        params.put("page_size",10);
        params.put("query",location);
        try (HttpResponse response = HttpRequest.get(HG_POI_ADDRESS)
                .form(params)
                .execute()) {
            String body = response.body();
            return convertArrayHGHTTPResponse(body,HGPoiVO.class);
        }
    }

    public static HGPoiVO invokeHGPoiAndGetPoiVO(String location) {
        List<HGPoiVO> hgPoiVOS = invokeHTTPHGPoi(location);
        if (CollUtils.isEmpty(hgPoiVOS)) {
            return null;
        }
        return hgPoiVOS.get(0);
    }

    /**
     * 转换恒歌 HTTP 请求并把结果封装为对象
     * @param body 请求结果
     * @param clazz 对象
     * @return 类对象
     * @param <T> 泛型
     */
    private static <T> List<T> convertArrayHGHTTPResponse(String body, Class<T> clazz) {
        JSONObject jsonObject = JSONObject.parseObject(body);
        String statusCode = jsonObject.get("statusCode").toString();
        if (statusCode.equals("200")) {
            String items = jsonObject.get("items").toString();
            return JSONArray.parseArray(items, clazz);
        }
        throw new ServiceException("调用恒歌服务失败");
    }
}
