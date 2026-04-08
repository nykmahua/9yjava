package com.vire.code.base.utils;

import com.vire.code.exception.ServiceException;

import java.math.BigDecimal;

public class CoordinateUtils {

    /**
     * 坐标转换 dms 格式 转换为 bigDecimal
     * @return 坐标
     */
    public static BigDecimal dmsConvertBigDecimal(String dms) {
        if (dms == null || dms.isEmpty()) {
            return null;
        }
        dms = dms.trim().toLowerCase();

        char direction = dms.charAt(dms.length() - 1);
        boolean negative = direction == 's' || direction == 'w';

        dms = dms.substring(0,dms.length() - 1);

        String[] parts = dms.split(":");
        if (parts.length != 3) {
           return new BigDecimal(dms).abs();
        }
        double degree = Double.parseDouble(parts[0]);
        double minute = Double.parseDouble(parts[1]);
        double second = Double.parseDouble(parts[2]);

        double decimal = degree + minute / 60 + second / 3600;
        return negative ? new BigDecimal(-decimal) : new BigDecimal(decimal);
    }

    public static String[] getCoordinate(BigDecimal latitude,BigDecimal longitude) {
        if (latitude == null) {
            latitude = new BigDecimal(0);
        }
        if (longitude == null) {
            longitude = new BigDecimal(0);
        }
        String latitudeUnit = "N ";
        String longitudeUnit = "E ";
        if (!NumberUtils.compareToZero(latitude)) {
            latitudeUnit = "S ";
        }
        if (!NumberUtils.compareToZero(longitude)) {
            longitudeUnit = "W ";
        }

        return new String[]{NumberUtils.processDecimalScaleFive(latitude.abs()) + latitudeUnit,NumberUtils.processDecimalScaleFive(longitude.abs()) + longitudeUnit};
    }

}
