package com.vire.code.base.feign.entity.vo.prop;

/**
 * 传播模型信息
 *
 * @author vire
 * @date 2022/8/24 11:30
 */
public class PropModelVo {

    /**
     * 名称
     */
    private String name;
    /**
     * 描述信息
     */
    private String des;
    /**
     * 编号
     */
    private String index;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDes() {
        return des;
    }

    public void setDes(String des) {
        this.des = des;
    }

    public String getIndex() {
        return index;
    }

    public void setIndex(String index) {
        this.index = index;
    }
}
