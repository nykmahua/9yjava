package com.vire.code.scenario.scenario.utils;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/17 16:34
 */
public class GisUtil {
    /**
     * 地球半径，单位m
     */
    private static final double EARTH_RADIUS = 6371000;


    /**
     * 经纬度偏移量计算
     */
    public static double[] lonLatOffset(double lon, double lat, double xOffsetMeters, double yOffsetMeters) {
        double latRad = Math.toRadians(lat);
        double lonRad = Math.toRadians(lon);

        //纬度每一度对应的米数
        double latDegreeToMeters = Math.PI * EARTH_RADIUS / 180;
        //经度每一度对应的米数,取决于当前纬度
        double lonDegreeToMeters = latDegreeToMeters * Math.cos(latRad);

        //计算偏移量
        double latOffsetDegree = yOffsetMeters / latDegreeToMeters;
        double lonOffsetDegree = xOffsetMeters / lonDegreeToMeters;

        //新的经纬度
        double newLat = Math.toDegrees(latRad + Math.toRadians(latOffsetDegree));
        double newLon = Math.toDegrees(lonRad + Math.toRadians(lonOffsetDegree));

        return new double[]{newLon, newLat};
    }

    public static double[] lonLatToXyz(double lon, double lat) {
        double lonRad = Math.toRadians(lon);
        double latRad = Math.toRadians(lat);

        double x = EARTH_RADIUS * Math.cos(latRad) * Math.cos(lonRad);
        double y = EARTH_RADIUS * Math.cos(latRad) * Math.sin(lonRad);
        double z = EARTH_RADIUS * Math.sin(latRad);

        return new double[]{x, y, z};
    }

    public static double[] xyzToLonLat(double x, double y, double z) {
        double hpy = Math.sqrt(x * x + y * y);
        double latRad = Math.atan2(z, hpy);
        double lonRad = Math.atan2(y, x);

        double lon = Math.toDegrees(lonRad);
        double lat = Math.toDegrees(latRad);

        if (lon < -180) {
            lon += 360;
        } else if (lon > 180) {
            lon -= 360;
        }
        return new double[]{lon, lat};
    }

    public static double[] rotatePoint(double[] origin, double[] newPoint, double angleDegrees) {
        //将要旋转的点和旋转中心点转换为XYZ坐标
        double[] originXYZ = lonLatToXyz(origin[0], origin[1]);
        double[] pointXYZ = lonLatToXyz(newPoint[0], newPoint[1]);
        //归一化旋转轴向量
        double originNorm = Math.sqrt(originXYZ[0] * originXYZ[0] + originXYZ[1] * originXYZ[1] + originXYZ[2] * originXYZ[2]);
        double ux = originXYZ[0] / originNorm;
        double uy = originXYZ[1] / originNorm;
        double uz = originXYZ[2] / originNorm;
        // 旋转角度转换为弧度，顺时针为正
        double theta = Math.toRadians(angleDegrees);
        double cosTheta = Math.cos(theta);
        double sinTheta = Math.sin(theta);
        // 使用Rodrigues旋转公式构建旋转矩阵
        double[][] rotationMatrix = new double[3][3];
        rotationMatrix[0][0] = cosTheta + ux * ux * (1 - cosTheta);
        rotationMatrix[0][1] = ux * uy * (1 - cosTheta) - uz * sinTheta;
        rotationMatrix[0][2] = ux * uz * (1 - cosTheta) + uy * sinTheta;

        rotationMatrix[1][0] = uy * ux * (1 - cosTheta) + uz * sinTheta;
        rotationMatrix[1][1] = cosTheta + uy * uy * (1 - cosTheta);
        rotationMatrix[1][2] = uy * uz * (1 - cosTheta) - ux * sinTheta;

        rotationMatrix[2][0] = uz * ux * (1 - cosTheta) - uy * sinTheta;
        rotationMatrix[2][1] = uz * uy * (1 - cosTheta) + ux * sinTheta;
        rotationMatrix[2][2] = cosTheta + uz * uz * (1 - cosTheta);
        //应用旋转矩阵
        double x = rotationMatrix[0][0] * pointXYZ[0] + rotationMatrix[0][1] * pointXYZ[1] + rotationMatrix[0][2] * pointXYZ[2];
        double y = rotationMatrix[1][0] * pointXYZ[0] + rotationMatrix[1][1] * pointXYZ[1] + rotationMatrix[1][2] * pointXYZ[2];
        double z = rotationMatrix[2][0] * pointXYZ[0] + rotationMatrix[2][1] * pointXYZ[1] + rotationMatrix[2][2] * pointXYZ[2];
        //转换回经纬度
        return xyzToLonLat(x, y, z);
    }

}
