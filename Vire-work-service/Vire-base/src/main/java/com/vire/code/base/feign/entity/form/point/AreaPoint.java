package com.vire.code.base.feign.entity.form.point;

/**
 * @author vire
 * @date 2022/8/29 16:10
 */
public class AreaPoint {

    /**
     * 区域采集中心点
     */
    private AreaPointSt data;

    /**
     * terrain地图下载地址[若不使用terrain数据该参数不赋值]
     */
    private String Url;

    /**
     * 取地图数据层数[若不使用terrain数据该参数不赋值]
     */
    private Integer level;

    /**
     * 下载地图认证信息，若没有该参数不赋值[若不使用terrain数据该参数不赋值]
     */
    private String authenticationstr;

    public AreaPointSt getData() {
        return data;
    }

    public void setData(AreaPointSt data) {
        this.data = data;
    }

    public String getUrl() {
        return Url;
    }

    public void setUrl(String url) {
        Url = url;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public String getAuthenticationstr() {
        return authenticationstr;
    }

    public void setAuthenticationstr(String authenticationstr) {
        this.authenticationstr = authenticationstr;
    }
}
