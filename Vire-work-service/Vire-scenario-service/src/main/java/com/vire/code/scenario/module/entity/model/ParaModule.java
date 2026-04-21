package com.vire.code.scenario.module.entity.model;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.module.entity.excel.LibraryModelInfoImport;
import com.vire.code.scenario.module.entity.vo.ModelMetaInfoVo;
import com.vire.code.scenario.module.utils.ModelLibraryUtil;
import com.vire.code.scenario.scenario.consts.Constants;
import com.vire.code.utils.StringUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 实体类
 * </p>
 *
 * @author vire
 * @date 2024-03-20 13:46:01
 */
@Slf4j
@Data
@TableName("EP_PARA_MODULE")
public class ParaModule implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 模型名称
     */
    @TableField("MODULE")
    private String module;

    @TableField("MODULE_CUSTOM_NAME")
    private String moduleCustomName;

    @TableField("PACKAGE_MODULE")
    private String packageModule;

    @TableField("EXTENDS_MODULE")
    private String extendsModule;

    @TableField("TYPE")
    private String type;

    @TableField("PARENT_MODEL")
    private String parentType;

    @TableField("CLASSIFICATION")
    private String classification;

    @TableField("MODULE_TYPE")
    private String moduleType;

    @TableField("AUTHOR")
    private String author;

    @TableField("VERSION")
    private String version;

    @TableField("UNIQUE_CODE")
    private Integer uniqueCode;

    @TableField("PARENT")
    private Integer parent;

    @TableField("DESCRIBED")
    private String described;

    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private String createdTime;

    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private String updatedTime;

    @TableField(value = "CREATED_BY", fill = FieldFill.INSERT)
    private String createdBy;

    @TableField(value = "UPDATED_BY", fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

    @TableField("IS_DELETED")
    private Integer isDeleted;

    @TableField("STATE")
    private String state;

    @TableField("IS_CUR_USE_VERSION")
    private Integer isCurUseVersion;

    @TableField("MODEL_INTERNAL_LINK_BLOB")
    private String modelInternalLinkBlob;

    @TableField("ICON")
    private String icon;

    @TableField("UUID")
    private String uuid;

    @TableField("SOURCE_VERSION_UUID")
    private String sourceVersionUuid;

    @TableField("TEMPLATE_ID")
    private Long templateId;

    @TableField("SIDE")
    private String side;

    @TableField("'REF'")
    private String ref;

    @TableField("SIMILARITY_COMP")
    private String similarityComp;

    @TableField("SIMILARITY_PERFORM")
    private String similarityPerform;

    @TableField("SIMILARITY_PROC")
    private String similarityProc;

    @TableField("SIMILARITY_WAR")
    private String similarityWar;

    @TableField("SIMILARITY_TOTAL")
    private String similarityTotal;

    @TableField("IMAGE")
    private String image;

    @TableField("\"2D\"")
    private String resources2d;

    @TableField("\"3D\"")
    private String resources3d;

    @TableField("LIBRARY_ID")
    private Long libraryId;

    @TableField(value = "IS_INTEGRATION")
    private Integer isIntegration;

    /**
     * 军标
     */
    @TableField(value = "SYMBOL")
    private String symbol;

    @TableField(value = "LIBRARY_UNIQUE_ID")
    private String libraryUniqueId;
    @TableField(value = "UNIQUE_ID")
    private String uniqueId;

    @TableField(value = "RESOURCE_EXTRA_2D")
    private String resourceExtra2d;

    public void read(ModelMetaInfoVo modelMetaInfoVo) {
        if (!ModelLibraryUtil.isPlat(getType())) {
            return;
        }
        setClassification("");
        setModuleCustomName("");
        setDescribed("");
        setState("");
        setSymbol("");
        setSimilarityTotal(null);
        setSimilarityComp(null);
        setSimilarityPerform(null);
        setSimilarityProc(null);
        setSimilarityWar(null);
        setImage(null);
        // 模型的阵营和三维模型不从模型配置表中获取，直接使用脚本中的值
//        setSide(null);
//        setResources3d(null);
        if (Objects.isNull(modelMetaInfoVo)) {
            return;
        }

        // 平台类型的模型才考虑使用模型配置信息的分类
        String showClassification = modelMetaInfoVo.getClassification();
        if (StringUtils.isNotBlank(showClassification)) {
            setClassification(showClassification);
        }

        String moduleCustomName = modelMetaInfoVo.getModuleCustomName();
        if (StringUtils.isNotBlank(moduleCustomName)) {
            setModuleCustomName(moduleCustomName);
        }

        String described = modelMetaInfoVo.getDescribed();
        if (StringUtils.isNotBlank(described)) {
            setDescribed(described);
        }
        // 国别
        String state = modelMetaInfoVo.getState();
        if (StringUtils.isNotBlank(state)) {
            setState(state);
        }
        // 军标
        String symbol = modelMetaInfoVo.getSymbol();
        if (StringUtils.isNotBlank(symbol)) {
            setSymbol(symbol);
        }
        String similarityTotal = modelMetaInfoVo.getSimilarityTotal();
        if (StringUtils.isNotBlank(similarityTotal)) {
            setSimilarityTotal(similarityTotal);
        }
        String similarityComp = modelMetaInfoVo.getSimilarityComp();
        if (StringUtils.isNotBlank(similarityComp)) {
            setSimilarityComp(similarityComp);
        }
        String similarityPerform = modelMetaInfoVo.getSimilarityPerform();
        if (StringUtils.isNotBlank(similarityPerform)) {
            setSimilarityPerform(similarityPerform);
        }
        String similarityProc = modelMetaInfoVo.getSimilarityProc();
        if (StringUtils.isNotBlank(similarityProc)) {
            setSimilarityProc(similarityProc);
        }
        String similarityWar = modelMetaInfoVo.getSimilarityWar();
        if (StringUtils.isNotBlank(similarityWar)) {
            setSimilarityWar(similarityWar);
        }
//        Integer adjustAngle = modelMetaInfoVo.getAdjustAngle();
//        if (Objects.nonNull(adjustAngle)) {
//            setAdjustAngle(adjustAngle);
//        }
        // 阵营的处理
//        String side = modelMetaInfoVo.getSide();
//        if (StringUtils.isNotBlank(side)) {
//            setSide(side);
//        }

        // 封面资源
        String imageResource = modelMetaInfoVo.getImageResource();
        if (StringUtils.isNotBlank(imageResource)) {
            setResources2d(imageResource);
        }
//        String threeResource = modelMetaInfoVo.getThreeResource();
//        if (StringUtils.isNotBlank(threeResource)) {
//            setResources3d(threeResource);
//        }
    }

    public void read(LibraryModelInfoImport libraryModelInfoImport) {
        if (!ModelLibraryUtil.isPlat(getType())) {
            return;
        }
        setClassification("");
        setModuleCustomName("");
        setDescribed("");
        setState("");
        setSymbol("");
        setSimilarityTotal(null);
        setSimilarityComp(null);
        setSimilarityPerform(null);
        setSimilarityProc(null);
        setSimilarityWar(null);
        setImage(null);
        if (Objects.isNull(libraryModelInfoImport)) {
            return;
        }

        // 平台类型的模型才考虑使用模型配置信息的分类
        String showClassification = libraryModelInfoImport.getClassification();
        if (StringUtils.isNotBlank(showClassification)) {
            setClassification(showClassification);
        }

        String moduleCustomName = libraryModelInfoImport.getModuleCustomName();
        if (StringUtils.isNotBlank(moduleCustomName)) {
            setModuleCustomName(moduleCustomName);
        }

        String described = libraryModelInfoImport.getDescribed();
        if (StringUtils.isNotBlank(described)) {
            setDescribed(described);
        }
        // 国别
        String state = libraryModelInfoImport.getState();
        if (StringUtils.isNotBlank(state)) {
            setState(state);
        }
        // 军标
        String symbol = libraryModelInfoImport.getSymbol();
        if (StringUtils.isNotBlank(symbol)) {
            setSymbol(symbol);
        }
        String similarityTotal = libraryModelInfoImport.getSimilarityTotal();
        if (StringUtils.isNotBlank(similarityTotal)) {
            setSimilarityTotal(similarityTotal);
        }
        String similarityComp = libraryModelInfoImport.getSimilarityComp();
        if (StringUtils.isNotBlank(similarityComp)) {
            setSimilarityComp(similarityComp);
        }
        String similarityPerform = libraryModelInfoImport.getSimilarityPerform();
        if (StringUtils.isNotBlank(similarityPerform)) {
            setSimilarityPerform(similarityPerform);
        }
        String similarityProc = libraryModelInfoImport.getSimilarityProc();
        if (StringUtils.isNotBlank(similarityProc)) {
            setSimilarityProc(similarityProc);
        }
        String similarityWar = libraryModelInfoImport.getSimilarityWar();
        if (StringUtils.isNotBlank(similarityWar)) {
            setSimilarityWar(similarityWar);
        }

        // 封面资源
        String imageResource = libraryModelInfoImport.getImage();
        if (StringUtils.isNotBlank(imageResource)) {
            String[] images = imageResource.split(Constants.SCENARIO_RST_TAG_SPLIT);

            List<String> resourceExtraList = new ArrayList<>();
            for (int i = 0; i < images.length; i++) {
                String image = images[i];
                if (i == 0) {
                    setResources2d(images[i]);
                } else {
                    resourceExtraList.add(images[i]);
                }
            }
            setResourceExtra2d(JSON.toJSONString(resourceExtraList));
        }
    }
}
