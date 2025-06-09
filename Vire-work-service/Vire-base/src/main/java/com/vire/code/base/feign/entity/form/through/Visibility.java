package com.vire.code.base.feign.entity.form.through;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author vire
 * @date 2022/7/29 14:27
 */
public class Visibility {

    private VisibilityCalc data;

    /**
     * terrain地图下载地址
     */
    @JsonProperty("Url")
    private String url;

    /**
     * 取地图数据层数
     */
    private int level;

    public VisibilityCalc getData() {
        return data;
    }

    public void setData(VisibilityCalc data) {
        this.data = data;
    }

    public String getUrl() {
        return url;
    }

    public Visibility setUrl(String url) {
        this.url = url;
        return this;
    }

    public int getLevel() {
        return level;
    }

    public Visibility setLevel(int level) {
        this.level = level;
        return this;
    }
}
