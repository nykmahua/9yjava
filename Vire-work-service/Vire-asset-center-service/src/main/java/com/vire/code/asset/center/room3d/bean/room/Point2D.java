package com.vire.code.asset.center.room3d.bean.room;


import com.vire.code.asset.center.room3d.bean.Point;

/**
 * 二维点（用于几何计算）
 */
public class Point2D {
    public double x; // 经度
    public double y; // 纬度

    public Point2D(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public Point2D(Point input) {
        this.x = input.getLongitude();
        this.y = input.getLatitude();
    }


}