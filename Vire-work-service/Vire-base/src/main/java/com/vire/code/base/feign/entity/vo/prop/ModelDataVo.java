package com.vire.code.base.feign.entity.vo.prop;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * 传播模型
 *
 * @author vire
 * @date 2022/8/24 11:33
 */
public class ModelDataVo {

    @JsonProperty("arrmodeldata")
    List<PropModelVo> propModelVos;

    public List<PropModelVo> getPropModelVos() {
        return propModelVos;
    }

    public void setPropModelVos(List<PropModelVo> propModelVos) {
        this.propModelVos = propModelVos;
    }
}
