package com.vire.code.base.feign.entity.form.prop;

/**
 * @author vire
 * @date 2022/8/24 11:39
 */
public class Actortype {

    /**
     * 参数类型
     * satellite :   卫星类
     * basestation : 基站类
     * microwave :   微波类
     * move :        移动类
     * radar :       雷达类
     */
    private String actortype;

    public String getActortype() {
        return actortype;
    }

    public void setActortype(String actortype) {
        this.actortype = actortype;
    }
}
