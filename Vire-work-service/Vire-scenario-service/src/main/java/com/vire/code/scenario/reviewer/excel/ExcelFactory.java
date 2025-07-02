package com.vire.code.scenario.reviewer.excel;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.vire.code.exception.ServiceException;
import lombok.Data;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class ExcelFactory {

    public static String getDataFromAirTrackRadarFile(String filePath) {
        Set<String> platforms = new HashSet<>();
        ExcelListener excelListener = new ExcelListener(((airTrackRadar, index) -> {
            platforms.add(airTrackRadar.getTrackId());
        }));
        EasyExcel.read(filePath, AirTrackRadar.class, excelListener).sheet(0).doRead();
        AirTrackRadar firstData = excelListener.getFirstData();
        AirTrackRadar lastData = excelListener.getLastData();
        if (Objects.isNull(firstData) || Objects.isNull(lastData)) {
            throw new ServiceException("CSV文件格式不对");
        }
        AirTrackRadarData airTrackRadarData = new AirTrackRadarData();
        airTrackRadarData.setFirstTime(firstData.time());
        airTrackRadarData.setEndTime(lastData.time());
        airTrackRadarData.setNumberInGroup(excelListener.getNumberInGroup());
        airTrackRadarData.setPlatforms(platforms);
        return JSON.toJSONString(airTrackRadarData);
    }

    @Data
    public static class ReviewerExcelData {
        private double firstTime;
        private double endTime;
        private int numberInGroup;
    }

    @Data
    public static class AirTrackRadarData extends ReviewerExcelData {
        private Set<String> platforms;
    }
}
