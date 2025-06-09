package com.vire.code.scenario.calculate.entity.form.coverage;

/**
 * 姿态信息
 *
 * @author vire
 * @date 2022/7/18 19:09
 */
public class Altitude {
    /**
     * 俯仰角   °
     */
    private double x;
    /**
     * 滚转角   °
     */
    private double y;
    /**
     * 方位角   °
     */
    private double z;

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getZ() {
        return z;
    }

    public void setZ(double z) {
        this.z = z;
    }
}
