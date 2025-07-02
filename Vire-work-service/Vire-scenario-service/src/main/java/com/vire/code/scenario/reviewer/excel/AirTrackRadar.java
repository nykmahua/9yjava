package com.vire.code.scenario.reviewer.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.vire.code.exception.ServiceException;
import lombok.Data;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;

@Data
public class AirTrackRadar {
    @ExcelProperty(index = 0, value = "Time")
    private String time;
    @ExcelProperty(index = 1, value = "Latitude")
    private String latitude;
    @ExcelProperty(index = 2, value = "Longitude")
    private String longitude;
    @ExcelProperty(index = 3, value = "Altitude")
    private String altitude;
    @ExcelProperty(index = 11, value = "Track ID")
    private String trackId;
    @ExcelProperty(index = 12, value = "Sensor ID")
    private String sensorId;

    public double time() {
        String[] ts = time.split("T");
        if (ts.length > 1) {
            String t = ts[1];
            LocalTime localTime = LocalTime.parse(t);
            double v = BigDecimal.valueOf(localTime.toNanoOfDay()).divide(BigDecimal.valueOf(1000000000), 9, RoundingMode.HALF_UP).doubleValue();
            return v;
        } else {
            throw new ServiceException("CSV解析失败, 时间格式不正确");
        }
    }
}
