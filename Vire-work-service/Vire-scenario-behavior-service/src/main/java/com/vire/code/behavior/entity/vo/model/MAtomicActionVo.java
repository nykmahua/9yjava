package com.vire.code.behavior.entity.vo.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.vire.code.behavior.entity.model.BaseDo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;

/**
 * 原子行为表
 */
@ApiModel(value ="模型原子行为VO")
@Data
public class MAtomicActionVo extends BaseDo implements Serializable {
    /**
     * 主键
     */
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 关联id
     */
    @ApiModelProperty(value = "关联id")
    private Long relId;

    /**
     * 关联类型，模型类型/模型
     */
    @ApiModelProperty(value = "关联类型，模型类型/模型")
    private Integer relType;

    /**
     * 名称
     */
    @ApiModelProperty(value = "名称")
    private String actionName;

    /**
     * 描述
     */
    @ApiModelProperty(value = "描述")
    private String actionDesc;

    /**
     * 文件名
     */
    @ApiModelProperty(value = "文件名")
    private String fileName;


    /**
     * 使用条件
     */
    @ApiModelProperty(value = "使用条件")
    private String useCondition;

    /**
     * 每个原子行为解析后单独的json数据
     */
    @ApiModelProperty(value = "每个原子行为解析后单独的json数据")
    private String json;

    /**
     * 解析后的内容存放的minio地址
     */
    @ApiModelProperty(value = "解析后的内容存放的minio地址")
    private String minioPath;

    /**
     * 文件
     */
    @ApiModelProperty(value = "文件")
    @JsonInclude(value = JsonInclude.Include.NON_NULL)
    private MultipartFile file;

    @ApiModelProperty(value = "原子节点NODE类型")
    private Integer atomicActionNodeType;


    private static final long serialVersionUID = 1L;

}