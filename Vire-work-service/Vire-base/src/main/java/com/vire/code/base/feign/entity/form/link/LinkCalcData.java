package com.vire.code.base.feign.entity.form.link;

/**
 * @author vire
 * @date 2022/7/16 15:05
 */
public class LinkCalcData {

    /**
     * 平台经纬高
     */
    private LinkPlat srcPlat;

    /**
     * 平台经纬高
     */
    private LinkPlat dstPlat;

    /**
     * 链路配置
     */
    private CalcParam calcParam;

    public LinkPlat getSrcPlat() {
        return srcPlat;
    }

    public void setSrcPlat(LinkPlat srcPlat) {
        this.srcPlat = srcPlat;
    }

    public LinkPlat getDstPlat() {
        return dstPlat;
    }

    public void setDstPlat(LinkPlat dstPlat) {
        this.dstPlat = dstPlat;
    }

    public CalcParam getCalcParam() {
        return calcParam;
    }

    public void setCalcParam(CalcParam calcParam) {
        this.calcParam = calcParam;
    }
}
