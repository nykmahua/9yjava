package com.vire.code.base.feign.entity.form.frequency.children.capital;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.vire.code.base.feign.entity.form.trans.AdvancedParameters;
import com.vire.code.base.feign.entity.form.trans.ParameterConfiguration;

import java.util.List;

/**
 * 场景组网参数
 *
 * @author tangfeihong
 * @date 2022/8/30 19:02
 */
public class NetworkInfoCapital {

    /**
     * 网络名称
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_name")
    private String name;

    /**
     * 网络类型
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_type")
    private Integer type;

    /**
     * 发射机配置
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_transmitter")
    private TransmitterConfig transmitter;

    /**
     * 接收机配置
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_receiver")
    private ReceiverConfig receiver;

    /**
     * 网内设备（设备唯一标识）
     *
     * @author tangfeihong
     * @date 2022/8/31 9:01
     */
    @JsonProperty("_devices")
    private List<String> devices;

    /**
     * 发射机配置
     *
     * @author tangfeihong
     * @date 2022/8/31 9:03
     */
    public static class TransmitterConfig {

        /**
         * 发射机功率
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("_power")
        private double power;

        /**
         * 配置信息
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("_config")
        private ParameterConfiguration config;

        /**
         * 高级参数
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("_advanced")
        private AdvancedParameters advanced;

        /**
         * 频点信息
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("_points")
        private List<FrequencyPointCapital> points;

        public double getPower() {
            return power;
        }

        public void setPower(double power) {
            this.power = power;
        }

        public ParameterConfiguration getConfig() {
            return config;
        }

        public void setConfig(ParameterConfiguration config) {
            this.config = config;
        }

        public AdvancedParameters getAdvanced() {
            return advanced;
        }

        public void setAdvanced(AdvancedParameters advanced) {
            this.advanced = advanced;
        }

        public List<FrequencyPointCapital> getPoints() {
            return points;
        }

        public void setPoints(List<FrequencyPointCapital> points) {
            this.points = points;
        }
    }

    /**
     * 接收机配置
     *
     * @author tangfeihong
     * @date 2022/8/31 9:03
     */
    public static class ReceiverConfig {

        /**
         * 接收机灵敏度
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("_sensitivity")
        private double sensitivity;

        /**
         * 噪声系数
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("_noiseFactor")
        private double noiseFactor;

        /**
         * 噪声温度
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("_noiseTemperature")
        private double noiseTemperature;

        /**
         * 配置信息
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("_config")
        private ParameterConfiguration config;

        /**
         * 高级参数
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("_advanced")
        private AdvancedParameters advanced;

        /**
         * 频点信息
         *
         * @author tangfeihong
         * @date 2022/8/31 9:01
         */
        @JsonProperty("_points")
        private List<FrequencyPointCapital> points;

        public double getSensitivity() {
            return sensitivity;
        }

        public void setSensitivity(double sensitivity) {
            this.sensitivity = sensitivity;
        }

        public double getNoiseFactor() {
            return noiseFactor;
        }

        public void setNoiseFactor(double noiseFactor) {
            this.noiseFactor = noiseFactor;
        }

        public double getNoiseTemperature() {
            return noiseTemperature;
        }

        public void setNoiseTemperature(double noiseTemperature) {
            this.noiseTemperature = noiseTemperature;
        }

        public ParameterConfiguration getConfig() {
            return config;
        }

        public void setConfig(ParameterConfiguration config) {
            this.config = config;
        }

        public AdvancedParameters getAdvanced() {
            return advanced;
        }

        public void setAdvanced(AdvancedParameters advanced) {
            this.advanced = advanced;
        }

        public List<FrequencyPointCapital> getPoints() {
            return points;
        }

        public void setPoints(List<FrequencyPointCapital> points) {
            this.points = points;
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public TransmitterConfig getTransmitter() {
        return transmitter;
    }

    public void setTransmitter(TransmitterConfig transmitter) {
        this.transmitter = transmitter;
    }

    public ReceiverConfig getReceiver() {
        return receiver;
    }

    public void setReceiver(ReceiverConfig receiver) {
        this.receiver = receiver;
    }

    public List<String> getDevices() {
        return devices;
    }

    public void setDevices(List<String> devices) {
        this.devices = devices;
    }

}
