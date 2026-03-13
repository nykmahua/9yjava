/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.scenario.scenario.utils;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
public class TerrainUtils {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private static final OkHttpClient CLIENT = new OkHttpClient();

    static {
        OBJECT_MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public static Double[] getTerrainOnLine(double lat1, double lon1, double lat2, double lon2) {
        String resultUrl = submitAnalysisTask(lat1, lon1, lat2, lon2);
        return getAnalysisResult(resultUrl);
    }

    private static String submitAnalysisTask(double lat1, double lon1, double lat2, double lon2) {
        String url = "http://127.0.0.1:8088/freexserver/dataserver/analysis/dem/line";

        HttpUrl httpUrl = Objects.requireNonNull(HttpUrl.parse(url)).
                newBuilder().
                addQueryParameter("layer", "terrain_world").
                addQueryParameter("startpos", String.format("%f,%f", lon1, lat1)).
                addQueryParameter("endpos", String.format("%f,%f", lon2, lat2)).
                addQueryParameter("sampleType", "0").
                addQueryParameter("stride", "100").
                addQueryParameter("samplenum", "100").
                addQueryParameter("format", "application/array").
                build();

        Request request = new Request.Builder().
                url(httpUrl).
                get()
                .build();

        try (Response response = CLIENT.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new ServiceException("Unexpected code " + response.code());
            }
            assert response.body() != null;
            String bodyJson = response.body().string();
            JsonNode bodyJsonNode = OBJECT_MAPPER.readTree(bodyJson);
            JsonNode statusCodeNode = bodyJsonNode.get("statusCode");
            if (statusCodeNode != null) {
                int statusCode = statusCodeNode.asInt();
                String msg = bodyJsonNode.get("msg").asText();
                if (statusCode != 200) {
                    throw new ServiceException("提交获取高程数据任务失败，" + msg);
                }
            }
            JsonNode itemsNode = bodyJsonNode.get("items");
            if (itemsNode == null) {
                return null;
            }
            JsonNode resultUrlNode = itemsNode.get("resultUrl");
            if (resultUrlNode == null) {
                return null;
            }
            return resultUrlNode.asText();
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new ServiceException(ex);
        }
    }

    private static Double[] getAnalysisResult(String resultUrl) {
        HttpUrl httpUrl = Objects.requireNonNull(HttpUrl.parse(resultUrl)).
                newBuilder().
                addQueryParameter("format", "application/array").
                build();

        Request request = new Request.Builder().
                url(httpUrl).
                get()
                .build();

        try (Response response = CLIENT.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new ServiceException("Unexpected code " + response.code());
            }
            assert response.body() != null;
            String bodyJson = response.body().string();
            JsonNode bodyJsonNode = OBJECT_MAPPER.readTree(bodyJson);

            JsonNode statusCodeNode = bodyJsonNode.get("statusCode");
            if (statusCodeNode != null) {
                int statusCode = statusCodeNode.asInt();
                String msg = bodyJsonNode.get("msg").asText();
                if (statusCode != 200) {
                    throw new ServiceException("获取高程数据失败，" + msg);
                }
            }
            JsonNode itemsNode = bodyJsonNode.get("items");
            if (itemsNode == null) {
                return null;
            }
            if (itemsNode.isTextual()) {
                String text = itemsNode.asText();
                if (StringUtils.equals("分析进行中", text)) {
                    log.info("等待分析结果中...");
                    Thread.sleep(50);
                    return getAnalysisResult(resultUrl);
                }
            }
            JsonNode demArrayNode = itemsNode.get("demArray");
            if (demArrayNode == null) {
                return null;
            }
            List<Double> array = new ArrayList<>();
            demArrayNode.elements().forEachRemaining(dem -> {
                double elevation = dem.asDouble();
                array.add(elevation);
            });
            return array.toArray(new Double[0]);
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new ServiceException(ex);
        }
    }

}
