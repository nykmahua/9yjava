package com.vire.code.scenario.module.entity.form.para;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.vire.code.scenario.module.entity.form.ModelMetaInfoAddForm;
import com.vire.code.utils.StringUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import java.util.HashSet;
import java.util.Set;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/7 9:40
 */
@Data
@ApiModel(value = "添加模型")
public class ParaModuleAddForm {

    @ApiModelProperty(value = "模型库ID")
    private Long libraryId;

    @ApiModelProperty("模型名称")
    @NotBlank
    @Length(max = 15, message = "名称最长为15个字符")
    private String module;

    @ApiModelProperty(value = "模型分类类型, 平台：1，组件：2")
    private Integer type;

    /**
     * 平台模型参数
     */
    @ApiModelProperty(value = "一级分类")
    private String modelClassification;
    @ApiModelProperty(value = "二级分类")
    private String modelTypeFir;
    @ApiModelProperty(value = "三级分类")
    private String modelTypeSec;

    @ApiModelProperty(value = "国别")
    private String state;
    /**
     * 组件模型参数
     */
    private String classification;

    private Long classificationId;

    /**
     * 模型文件路径
     */
    @JsonIgnore
    private String moduleFilePath;

    @JsonIgnore
    private String showClassification;

    public ModelMetaInfoAddForm toModelMetaInfo(String baseShowClassification) {
        ModelMetaInfoAddForm modelMetaInfoAddForm = new ModelMetaInfoAddForm();
        modelMetaInfoAddForm.setModule(module);
        modelMetaInfoAddForm.setDescribed("");
        String modelClassification = getModelClassification();
        String modelTypeFir = StringUtils.isNotBlank(getModelTypeFir()) ? getModelTypeFir() : modelClassification;
        String modelTypeSec = StringUtils.isNotBlank(getModelTypeSec()) ? getModelTypeSec() : modelTypeFir;
        modelMetaInfoAddForm.setModelClassification(modelClassification);
        modelMetaInfoAddForm.setModelTypeFir(modelTypeFir);
        modelMetaInfoAddForm.setModelTypeSec(modelTypeSec);
        Set<String> modelSet = new HashSet<>();
        StringBuilder builder = new StringBuilder();
        builder.append(baseShowClassification);
        builder.append(".").append(modelClassification);
        modelSet.add(modelClassification);
        if (!modelSet.contains(modelTypeFir)) {
            builder.append(".").append(modelTypeFir);
            modelSet.add(modelTypeFir);
        }
        if (!modelSet.contains(modelTypeSec)) {
            builder.append(".").append(modelTypeSec);
            modelSet.add(modelTypeSec);
        }
        modelMetaInfoAddForm.setClassification(builder.toString());
        return modelMetaInfoAddForm;
    }

}
