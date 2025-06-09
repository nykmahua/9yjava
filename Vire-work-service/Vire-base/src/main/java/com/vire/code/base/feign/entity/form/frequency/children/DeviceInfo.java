package com.vire.code.base.feign.entity.form.frequency.children;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * 场景设备参数
 *
 * @author tangfeihong
 * @date 2022/8/30 19:02
 */
public class DeviceInfo {

    /**
     * 设备唯一标识
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_uuidDevice")
    private String uuidDevice;

    /**
     * 所属平台唯一标识
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_uuidPlatform")
    private String uuidPlatform;

    /**
     * 设备类型:接收机、发射机
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_type")
    private Integer type;

    /**
     * 是否可移动
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_movalbe")
    private Boolean movalbe;

    /**
     * 平台类型
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_platform")
    private PlatPro platform;

    /**
     * 平台姿态
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_altitude")
    private List<Double> altitude;

    /**
     * 设备频率
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_freq")
    private Double freq;

    /**
     * 设备功率
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_power")
    private Double power;

    /**
     * 带宽
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_band")
    private Double band;

    /**
     * 接收机灵敏度
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_sensitivity")
    private Double sensitivity;

    /**
     * 噪声温度
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_noiseTemperature")
    private Double noiseTemperature;

    /**
     * 噪声系数
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_noiseFactor")
    private Double noiseFactor;


    /**
     * 位置信息
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_position")
    private List<Double> position;


    /**
     * 天线信息
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_antennae")
    private AntennaParameters antennae;

    /**
     * 平台类型
     *
     * @author tangfeihong
     * @date 2022/8/31 10:57
     */
    public static class PlatPro {

        /**
         * 平台类型
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("plat_type")
        private Integer platType;

        /**
         * 平台高度(m)
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("dHeight")
        private double height;

        public Integer getPlatType() {
            return platType;
        }

        public void setPlatType(Integer platType) {
            this.platType = platType;
        }

        public double getHeight() {
            return height;
        }

        public void setHeight(double height) {
            this.height = height;
        }
    }

    /**
     * 天线信息
     *
     * @author tangfeihong
     * @date 2022/8/31 9:46
     */
    public static class AntennaParameters {

        /**
         * 天线增益
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("_gain")
        private Double gain;

        /**
         * 架设高度
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("_height")
        private Double height;

        /**
         * 极化方式
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("_type")
        private Integer type;

        public Double getGain() {
            return gain;
        }

        public void setGain(Double gain) {
            this.gain = gain;
        }

        public Double getHeight() {
            return height;
        }

        public void setHeight(Double height) {
            this.height = height;
        }

        public Integer getType() {
            return type;
        }

        public void setType(Integer type) {
            this.type = type;
        }
    }

    public String getUuidDevice() {
        return uuidDevice;
    }

    public void setUuidDevice(String uuidDevice) {
        this.uuidDevice = uuidDevice;
    }

    public String getUuidPlatform() {
        return uuidPlatform;
    }

    public void setUuidPlatform(String uuidPlatform) {
        this.uuidPlatform = uuidPlatform;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Boolean getMovalbe() {
        return movalbe;
    }

    public void setMovalbe(Boolean movalbe) {
        this.movalbe = movalbe;
    }

    public PlatPro getPlatform() {
        return platform;
    }

    public void setPlatform(PlatPro platform) {
        this.platform = platform;
    }

    public List<Double> getAltitude() {
        return altitude;
    }

    public void setAltitude(List<Double> altitude) {
        this.altitude = altitude;
    }

    public Double getFreq() {
        return freq;
    }

    public void setFreq(Double freq) {
        this.freq = freq;
    }

    public Double getPower() {
        return power;
    }

    public void setPower(Double power) {
        this.power = power;
    }

    public Double getBand() {
        return band;
    }

    public void setBand(Double band) {
        this.band = band;
    }

    public Double getSensitivity() {
        return sensitivity;
    }

    public void setSensitivity(Double sensitivity) {
        this.sensitivity = sensitivity;
    }

    public Double getNoiseTemperature() {
        return noiseTemperature;
    }

    public void setNoiseTemperature(Double noiseTemperature) {
        this.noiseTemperature = noiseTemperature;
    }

    public Double getNoiseFactor() {
        return noiseFactor;
    }

    public void setNoiseFactor(Double noiseFactor) {
        this.noiseFactor = noiseFactor;
    }


    public List<Double> getPosition() {
        return position;
    }

    public void setPosition(List<Double> position) {
        this.position = position;
    }


    public AntennaParameters getAntennae() {
        return antennae;
    }

    public void setAntennae(AntennaParameters antennae) {
        this.antennae = antennae;
    }

}
