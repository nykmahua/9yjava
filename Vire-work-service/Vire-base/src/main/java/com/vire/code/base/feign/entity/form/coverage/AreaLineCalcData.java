package com.vire.code.base.feign.entity.form.coverage;

/**
 * 区域计算结构体
 *
 * @author vire
 * @date 2022/9/27 15:21
 */
public class AreaLineCalcData {

    /**
     * 区域计算结构体
     */
    private CalcAreaSt data;

    /**
     * 高程 方位地址
     */
    private String Url;

    /**
     * 地图数据层数
     */
    private Integer level;

    private String authenticationstr;

    public CalcAreaSt getData() {
        return data;
    }

    public void setData(CalcAreaSt data) {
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
