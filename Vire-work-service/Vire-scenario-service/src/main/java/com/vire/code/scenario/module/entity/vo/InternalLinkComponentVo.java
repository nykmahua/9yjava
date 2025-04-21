package com.vire.code.scenario.module.entity.vo;

import cn.hutool.core.util.HexUtil;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author liaojc
 * @date 2024/4/8 10:06
 */
@ApiModel(value = "内部链接组件")
public class InternalLinkComponentVo {

    @ApiModelProperty("传感器集合")
    private List<ParaModuleVo> sensorList;
    @ApiModelProperty("处理器集合")
    private List<ParaModuleVo> processorList;
    @ApiModelProperty("武器组件集合")
    private List<ParaModuleVo> weaponList;
    @ApiModelProperty("通信组件集合")
    private List<ParaModuleVo> commList;

    @ApiModelProperty(value = "内部链接")
    private String modelInternalLinkBlob;

    @ApiModelProperty(value = "内部链接")
    private String modelInternalLinkJson;

    public List<ParaModuleVo> getSensorList() {
        return sensorList;
    }

    public InternalLinkComponentVo setSensorList(List<ParaModuleVo> sensorList) {
        this.sensorList = sensorList;
        return this;
    }

    public List<ParaModuleVo> getProcessorList() {
        return processorList;
    }

    public InternalLinkComponentVo setProcessorList(List<ParaModuleVo> processorList) {
        this.processorList = processorList;
        return this;
    }

    public List<ParaModuleVo> getWeaponList() {
        return weaponList;
    }

    public InternalLinkComponentVo setWeaponList(List<ParaModuleVo> weaponList) {
        this.weaponList = weaponList;
        return this;
    }

    public List<ParaModuleVo> getCommList() {
        return commList;
    }

    public InternalLinkComponentVo setCommList(List<ParaModuleVo> commList) {
        this.commList = commList;
        return this;
    }

    public String getModelInternalLinkBlob() {
        return modelInternalLinkBlob;
    }

    public InternalLinkComponentVo setModelInternalLinkBlob(String modelInternalLinkBlob) {
        this.modelInternalLinkBlob = modelInternalLinkBlob;
        this.modelInternalLinkJson = HexUtil.decodeHexStr(modelInternalLinkBlob);
        return this;
    }

    public String getModelInternalLinkJson() {
        return modelInternalLinkJson;
    }

}
