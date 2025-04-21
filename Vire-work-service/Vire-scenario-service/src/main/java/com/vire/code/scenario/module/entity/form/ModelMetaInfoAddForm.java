package com.vire.code.scenario.module.entity.form;

import com.vire.code.scenario.module.entity.form.para.ParaModuleForm;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleVo;
import com.vire.code.utils.StringUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/10 11:00
 */
@Data
@ApiModel(value = "模型元数据实体")
public class ModelMetaInfoAddForm {
    /**
     * 模型名称
     */
    @ApiModelProperty(value = "模型名称")
    @NotBlank(message = "模型名称不能为空")
    private String module;

    /**
     * 军标
     */
    @ApiModelProperty(value = "军标")
    private String symbol;

    @ApiModelProperty(value = "阵营")
    private String side;

    @ApiModelProperty(value = "国别")
    private String state;

    @ApiModelProperty("组成相似性")
    private String similarityComp;
    @ApiModelProperty("性能相似性")
    private String similarityPerform;
    @ApiModelProperty("过程相似性")
    private String similarityProc;
    @ApiModelProperty("作战使用相似性")
    private String similarityWar;
    @ApiModelProperty("总可信度")
    private String similarityTotal;

    /**
     * 三维模型ID
     */
    @ApiModelProperty(value = "三维模型ID")
    private Long threeResourceId;

    /**
     * 偏转角度
     */
    @ApiModelProperty(value = "偏转角度")
    private Integer adjustAngle;

    /**
     * 图片资源
     */
    @ApiModelProperty(value = "图片资源ID")
    private Long imageResourceId;

    /**
     * 描述
     */
    @ApiModelProperty(value = "描述")
    private String described;

    private String modelClassification;
    private String modelTypeFir;
    private String modelTypeSec;
    private String classification;

    public ResourceUpdateForm toResourceUpdate() {
        ResourceUpdateForm resourceUpdateForm = new ResourceUpdateForm();
        resourceUpdateForm.setResourceId(this.getThreeResourceId());
        resourceUpdateForm.setAdjustAngle(this.getAdjustAngle());
        return resourceUpdateForm;
    }

    public void read(ParaModuleForm paraModuleForm) {
        this.setModule(paraModuleForm.getModule());
        this.setDescribed(paraModuleForm.getDescribed());
        this.setSymbol(paraModuleForm.getSymbol());
        this.setState(paraModuleForm.getState());
        this.setSide(paraModuleForm.getSide());
        String imageResourceId = paraModuleForm.getImage();
        if (StringUtils.isNotBlank(imageResourceId)) {
            this.setImageResourceId(Long.parseLong(imageResourceId));
        }
        String threeResourcesId = paraModuleForm.getResources3d();
        if (StringUtils.isNotBlank(threeResourcesId)) {
            this.setThreeResourceId(Long.parseLong(threeResourcesId));
        }
        this.setSimilarityComp(paraModuleForm.getSimilarityComp());
        this.setSimilarityWar(paraModuleForm.getSimilarityWar());
        this.setSimilarityProc(paraModuleForm.getSimilarityProc());
        this.setSimilarityPerform(paraModuleForm.getSimilarityPerform());
        this.setSimilarityTotal(paraModuleForm.getSimilarityTotal());
    }
}
