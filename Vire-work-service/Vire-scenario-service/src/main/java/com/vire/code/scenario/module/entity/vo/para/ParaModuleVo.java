package com.vire.code.scenario.module.entity.vo.para;

import com.alibaba.fastjson.JSONObject;
import com.vire.code.scenario.module.entity.vo.ModelMetaInfoVo;
import com.vire.code.utils.StringUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Objects;

/**
 * <p>
 * VO 实体类
 * </p>
 *
 * @author vire
 * @since 2024-03-20 13:46:01
 */
@Data
@ApiModel(value = "模型vo", description = "")
public class ParaModuleVo {

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private String createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private String updatedTime;

    /**
     * 创建人员
     */
    @ApiModelProperty("创建人员")
    private String createdBy;

    /**
     * 更新人员
     */
    @ApiModelProperty("更新人员")
    private String updatedBy;

    private Long id;

    @ApiModelProperty("模板名称")
    private String module;

    private String moduleCustomName;

    private String modelTypeFir;

    private String modelTypeSec;

    private String modelClassification;

    @ApiModelProperty("实例组件或模版组件")
    private String packageModule;

    private String extendsModule;

    @ApiModelProperty("类型")
    private String type;


    private String parentType;

    @ApiModelProperty("父类路径")
    private String classification;

    @ApiModelProperty("类别")
    private String classificationCategory;

    @ApiModelProperty("类型")
    private String classificationType;

    @ApiModelProperty("种类")
    private String classificationKind;

    @ApiModelProperty("引擎用类别")
    private String engineClassificationCategory;

    @ApiModelProperty("引擎用类型")
    private String engineClassificationType;

    private String moduleType;

    @ApiModelProperty(value = "作者")
    private String author;

    @ApiModelProperty("版本")
    private String version;

    private Integer uniqueCode;

    private Integer parent;

    @ApiModelProperty("描述")
    private String described;

    private Byte isDeleted;

    @ApiModelProperty("国别")
    private String state;

    @ApiModelProperty("军标")
    private String symbol;

    @ApiModelProperty("是否是当前版本")
    private Byte isCurUseVersion;

    private String icon;

    private String uuid;

    private String sourceVersionUuid;
    @ApiModelProperty("原始模版id")
    private Long templateId;

    @ApiModelProperty("阵营")
    private String side;

    private String ref;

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

    @ApiModelProperty("偏转角度")
    private Integer adjustAngle;

    private String resources2d;
    private String resources2dUrl;

    @ApiModelProperty(value = "封面资源文件ID")
    private String image;
    @ApiModelProperty(value = "三维模型资源文件ID")
    private String resources3d;
    @ApiModelProperty(value = "三维模型资源名称")
    private String resource3dName;
    @ApiModelProperty(value = "三维模型缩略图文件ID")
    private String thumbnailBase64;

    @Deprecated
    private String imageUrl;
    @Deprecated
    private String resources3dUrl;

    private List<JSONObject> trees;

    private String resourceExtra2d;

    private List<String> resourceExtra2dPath;

    public void initModelMetaValue() {
        setClassification("");
        setModuleCustomName("");
        setModelClassification("");
        setModelTypeFir("");
        setModelTypeSec("");
        setDescribed("");
        setState("");
        setSymbol("");
        setSimilarityTotal(null);
        setSimilarityComp(null);
        setSimilarityPerform(null);
        setSimilarityProc(null);
        setSimilarityWar(null);
        setAdjustAngle(null);
        setSide(null);
        setImage(null);
        setResources3d(null);
        setThumbnailBase64(null);
        setResource3dName(null);
    }

    public void dealResourceInfo(ModelMetaInfoVo modelMetaInfoVo) {
        if (Objects.isNull(modelMetaInfoVo)) {
            return;
        }

        setImage(null);
        // 封面资源
        Long imageResourceFileId = modelMetaInfoVo.getImageResourceFileId();
        if (Objects.nonNull(imageResourceFileId)) {
            setImage(imageResourceFileId + "");
        }

        setResources3d(null);
        setThumbnailBase64(null);
        setResource3dName(null);
        // 三维模型资源
        Long threeResourceFileId = modelMetaInfoVo.getThreeResourceFileId();
        if (Objects.nonNull(threeResourceFileId)) {
            // 不存在三维模型的时候，不赋值
            setResources3d(threeResourceFileId + "");
            String thumbnailFileId = modelMetaInfoVo.getThumbnailFileId();
            if (StringUtils.isNotBlank(thumbnailFileId)) {
                setThumbnailBase64(thumbnailFileId);
            }
            String threeResourceName = modelMetaInfoVo.getThreeResource();
            if (StringUtils.isNotBlank(threeResourceName)) {
                setResource3dName(threeResourceName);
            }
        }
    }

    public void dealSimilarity() {
        String similarityComp = this.getSimilarityComp();
        if (Objects.nonNull(similarityComp) && similarityComp.equals("ignore")) {
            this.setSimilarityComp(null);
        }
        String similarityProc = this.getSimilarityProc();
        if (Objects.nonNull(similarityProc) && similarityProc.equals("ignore")) {
            this.setSimilarityProc(null);
        }
        String similarityWar = this.getSimilarityWar();
        if (Objects.nonNull(similarityWar) && similarityWar.equals("ignore")) {
            this.setSimilarityWar(null);
        }
        String similarityPerform = this.getSimilarityPerform();
        if (Objects.nonNull(similarityPerform) && similarityPerform.equals("ignore")) {
            this.setSimilarityPerform(null);
        }
        String similarityTotal = this.getSimilarityTotal();
        if (Objects.nonNull(similarityTotal) && similarityTotal.equals("ignore")) {
            this.setSimilarityTotal(null);
        }
    }
}
