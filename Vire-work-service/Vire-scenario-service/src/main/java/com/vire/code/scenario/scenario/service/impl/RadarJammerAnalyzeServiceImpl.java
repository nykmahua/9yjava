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

package com.vire.code.scenario.scenario.service.impl;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.form.RadarJammerStrengthCalRequest;
import com.vire.code.scenario.scenario.entity.form.RadarJammerStrengthCalResponse;
import com.vire.code.scenario.scenario.rmi.dto.RadarJammerStrengthCalDTO;
import com.vire.code.scenario.scenario.service.IRadarJammerAnalyzeService;
import com.vire.code.scenario.scenario.utils.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class RadarJammerAnalyzeServiceImpl implements IRadarJammerAnalyzeService {

    private static ObjectMapper MAPPER = new ObjectMapper();

    static {
        MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @Override
    public JsonNode getRadarOrJamCoverList(String scenarioEditId) {
        int nativeId = ScenarioCacheUtil.getNativeId(scenarioEditId);
        String res = ScenarioNativeUtil.getInstance().GetRadarOrJamCoverList(nativeId);
        return LibResultUtil.handleObject(res, JsonNode.class);
    }

    @Override
    public RadarJammerStrengthCalResponse calStrength(RadarJammerStrengthCalRequest request) {
        int nativeId = ScenarioCacheUtil.getNativeId(request.getScenarioEditId());

        String platformName = request.getPlatformName();
        double rcs = request.getRcs();
        double minPower = request.getMinPower();

        RadarJammerStrengthCalRequest.LatLonAlt platformPosition = request.getPlatformPosition();
        String partName = request.getPartName();
        String typeName = request.getTypeName();
        double resolution = request.getResolution();

        RadarJammerStrengthCalRequest.Type type = request.getType();
        switch (type) {
            case RECTANGLE:
                RadarJammerStrengthCalRequest.Rectangle rectangle = request.getRectangle();
                return calcStrengthInRectangle(
                        nativeId, platformName, rcs, minPower,
                        platformPosition, partName, typeName,
                        resolution, rectangle
                );
            default:
                throw new ServiceException("不支持的类型");
        }
    }

    private RadarJammerStrengthCalResponse calcStrengthInRectangle(int nativeId, String platformName,
                                                                   double rcs, double minPower,
                                                                   RadarJammerStrengthCalRequest.LatLonAlt platformPosition,
                                                                   String partName, String typeName, double resolution,
                                                                   RadarJammerStrengthCalRequest.Rectangle rectangle) {
        RadarJammerStrengthCalRequest.LatLonAlt leftTop = rectangle.getLeftTop();
        RadarJammerStrengthCalRequest.LatLonAlt rightTop = rectangle.getRightTop();
        RadarJammerStrengthCalRequest.LatLonAlt rightBottom = rectangle.getRightBottom();
        RadarJammerStrengthCalRequest.LatLonAlt leftBottom = rectangle.getLeftBottom();

        double pLat = platformPosition.getLat();
        double pLon = platformPosition.getLon();
        double pAlt = platformPosition.getAlt();

        GridGenerator.GenerateResult generateResult = GridGenerator.gridUpperLeftCorners(
                Arrays.asList(
                        new GridGenerator.LatLon(leftTop.getLat(), leftTop.getLon()),
                        new GridGenerator.LatLon(rightTop.getLat(), rightTop.getLon()),
                        new GridGenerator.LatLon(rightBottom.getLat(), rightBottom.getLon()),
                        new GridGenerator.LatLon(leftBottom.getLat(), leftBottom.getLon())
                ),
                resolution,
                GridGenerator.Align.NORTH,
                GridGenerator.Mode.INTERSECTS
        );
        List<GridGenerator.LatLon> generatedPoints = generateResult.points;
        int cols = generateResult.cols;
        int rows = generateResult.rows;

        ExecutorService executor = Executors.newFixedThreadPool(Math.min(generatedPoints.size(), 20));
        CountDownLatch latch = new CountDownLatch(generatedPoints.size());

        List<RadarJammerStrengthCalDTO.Sample> samples = new ArrayList<>();
        for (GridGenerator.LatLon gridP : generatedPoints) {
            try {
                double lat = gridP.lat;
                double lon = gridP.lon;
                double alt = leftTop.getAlt();

                double[] pos = new double[]{lat, lon, alt};
                double[] terrain = getTerrain(pLat, pLon, pAlt, lat, lon, alt);

                RadarJammerStrengthCalDTO.Sample sample = new RadarJammerStrengthCalDTO.Sample();
                sample.setPos(pos);
                sample.setTerrain(terrain);

                synchronized (this) {
                    samples.add(sample);
                }
            } finally {
                latch.countDown();
            }
        }
        try {
            latch.await();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            executor.shutdown();
        }

        RadarJammerStrengthCalDTO dto = new RadarJammerStrengthCalDTO();
        dto.setPlatformName(platformName);
        dto.setPartName(partName);
        dto.setTypeName(typeName);
        dto.setRcs(rcs);
        dto.setMinPower(minPower);
        dto.setSamples(samples);

        String json = JacksonUtil.toJsonStr(dto);
        String res = ScenarioNativeUtil.getInstance().GetPowerCoverageMap(nativeId, json);

        JsonNode result = LibResultUtil.handleObject(res, JsonNode.class);

        JsonNode minValueNode = result.get("minValue");
        Double minValue = null;
        if (minValueNode != null) {
            minValue = minValueNode.asDouble();
        }

        JsonNode maxValueNode = result.get("maxValue");
        Double maxValue = null;
        if (maxValueNode != null) {
            maxValue = maxValueNode.asDouble();
        }

        JsonNode valuesNode = result.get("values");
        List<Double> values = new ArrayList<>();
        if (valuesNode != null) {
            valuesNode.elements().forEachRemaining(e -> {
                        if (e.isNull()) {
                            values.add(null);
                        } else {
                            values.add(e.asDouble());
                        }
                    }
            );
        }

        double[][] points = new double[generatedPoints.size()][];
        for (int i = 0; i < generatedPoints.size(); i++) {
            GridGenerator.LatLon latLon = generateResult.points.get(i);
            points[i] = new double[]{latLon.lat, latLon.lon};
        }

        return new RadarJammerStrengthCalResponse(cols, rows, minValue, maxValue, values, points);
    }

    private double[] getTerrain(double pLat, double pLon, double pAlt,
                                double gLat, double gLon, double gAlt) {
        double distance = GridGenerator.getDistance(pLat, pLon, pAlt, gLat, gLon, gAlt);
        int sampleDistance = (int) (distance / 100);
        double[] terrain = new double[102 + 2];
        terrain[0] = 101;
        terrain[1] = sampleDistance;

        Double[] terrainOnLine = TerrainUtils.getTerrainOnLine(pLat, pLon, gLat, gLon);
        int idx = 2;
        for (Double v : terrainOnLine) {
            terrain[idx++] = v;
        }

        return terrain;
    }

}
