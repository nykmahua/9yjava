package com.vire.code.base.feign.entity.form.link;

/**
 * 平台经纬高 信息
 *
 * @author vire
 * @date 2022/7/16 15:04
 */
public class LinkPlat {

    /**
     * 经纬高
     */
    private Pos pos;
    /**
     * 平台ID
     */
    private String strID;
    /**
     * 类型类型
     */
    private String strPlatType;

    public Pos getPos() {
        return pos;
    }

    public void setPos(Pos pos) {
        this.pos = pos;
    }

    public String getStrID() {
        return strID;
    }

    public void setStrID(String strID) {
        this.strID = strID;
    }

    public String getStrPlatType() {
        return strPlatType;
    }

    public void setStrPlatType(String strPlatType) {
        this.strPlatType = strPlatType;
    }
}
