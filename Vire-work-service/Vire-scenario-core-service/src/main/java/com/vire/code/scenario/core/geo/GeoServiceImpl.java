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

package com.vire.code.scenario.core.geo;

import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class GeoServiceImpl implements IGeoService {

    @Autowired
    private GeoConfig config;

    private final OkHttpClient client;

    private final Map<String, Position> CACHE = new ConcurrentHashMap<>();


    public GeoServiceImpl() {
        client = new OkHttpClient();
    }

    @Override
    public Position queryPositonByName(String name) {
        Position position = CACHE.get(name);
        if (position != null) {
            return position;
        }
        position = queryPositionByNameInternal(name);
        if (position != null) {
            CACHE.put(name, position);
        }
        return position;
    }

    private Position queryPositionByNameInternal(String name) {
        String url = config.getEndpoint() + "/freexserver/dataserver/netanalysis/geocoding";
        HttpUrl httpUrl = Objects.requireNonNull(HttpUrl.parse(url)).
                newBuilder().
                addQueryParameter("address", name).
                build();

        Request request = new Request.Builder().
                url(httpUrl).
                get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new ServiceException("Unexpected code " + response.code());
            }
            assert response.body() != null;
            String bodyJson = response.body().string();
            Map map = JacksonUtil.readValue(bodyJson, Map.class);
            Object items = map.get("items");
            if (items == null) {
                return null;
            }
            String itemsStr = (String) items;
            if (StringUtils.isBlank(itemsStr)) {
                return null;
            }
            String[] itemsArray = itemsStr.split(",");
            if (itemsArray.length != 2) {
                throw new ServiceException("invalid position");
            }
            double longitude = Double.parseDouble(itemsArray[0]);
            double latitude = Double.parseDouble(itemsArray[1]);
            return new Position(latitude, longitude);
        } catch (Exception ex) {
            log.error("获取位置{}失败", name, ex);
            throw new ServiceException("获取位置[" + name + "]失败");
        }
    }

}
