package com.vire.code.scenario.module.entity.form.para;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 编辑模型
 *
 * @author vire
 * @date 2021/10/9 10:39
 */
@ApiModel("ParaModuleInfoEditForm")
@Data
public class ParaModuleInfoEditForm implements Serializable {

    /**
     * 模型方法名称
     */
    @ApiModelProperty("模型信息")
    @NotNull(message = "模型信息不能为空")
    private ParaModuleForm paraModuleForm;

    @ApiModelProperty(value = "随机ID")
    private String randomId;

    // 模型参数信息与模型的组件信息, 暂时不在Java服务端维护
    /**
     * 模型分类，用于判断当前模型所属分类
     */
//    @ApiModelProperty("模型参数信息")
//    private List<ParaModuleParametersForm> parametersForms;
//
//    @ApiModelProperty("模型组件关系")
//    private List<ModelSubmodelRelationEditForm> relationEditForms;
}
