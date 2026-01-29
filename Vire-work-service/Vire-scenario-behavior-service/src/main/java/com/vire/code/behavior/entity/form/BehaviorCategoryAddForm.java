package com.vire.code.behavior.entity.form;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.vire.code.behavior.enums.BehaviorCategoryDataTypeEnum;
import com.vire.code.behavior.enums.BehaviorCategoryNodeTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2025/3/13 9:47
 */
@Data
public class BehaviorCategoryAddForm {

    @ApiModelProperty(value = "id", required = false)
    @JsonIgnore
    private Long id;

    @ApiModelProperty(value = "节点名称", required = true)
    @Length(max = 100, message = "长度限制为100个字符")
    private String name;

    @ApiModelProperty(value = "父节点ID", notes = "当无父级节点时, 传值0", required = true)
    @NotNull(message = "父节点不能为空")
    private Long parentId = 0L;

    @ApiModelProperty(value = "行为类型, STATE:状态机/TREE:行为树")
    private String behaviorType;

    @ApiModelProperty(value = "标签, ")
    private String label;

    /**
     * 树形节点分类
     *
     * @see BehaviorCategoryNodeTypeEnum
     */
    @ApiModelProperty(value = "节点的类型, CATEGORY: 分类, DATA: 数据节点", required = true)
    @NotBlank(message = "节点的类型不能为空")
    private String nodeType;

    @ApiModelProperty(value = "节点描述")
    private String desc;

    @ApiModelProperty(value = "标签")
    private List<String> tags;

    /**
     * 数据的分类, 行为/原子行为节点/逻辑节点
     *
     * @see BehaviorCategoryDataTypeEnum
     */
    @ApiModelProperty(hidden = true)
    private String type;

    @ApiModelProperty(value = "方案类型(1.决策树 2.活动图 3.状态机 4.行为树)")
    private Integer schemeType;

    // 行为节点参数
    @ApiModelProperty(value = "添加行为树节点时传入")
    private String actionJson = "";
    @ApiModelProperty(value = "添加行为树节点时传入")
    private String schemaJson = "";

    // 原子行为节点参数
    /**
     * 名称
     */
    @ApiModelProperty(value = "原子行为节点名称, 添加原子行为节点时传入")
    private String actionName;

    /**
     * 描述
     */
    @ApiModelProperty(value = "原子行为节点描述, 添加原子行为节点时传入")
    private String actionDesc;

    /**
     * 文件名
     */
    @ApiModelProperty(value = "原子行为节点文件名, 添加原子行为节点时传入")
    private String fileName;


    /**
     * 使用条件
     */
    @ApiModelProperty(value = "原子行为节点使用条件")
    private String useCondition;

    /**
     * 每个原子行为解析后单独的json数据
     */
    @ApiModelProperty(value = "原子行为节点，每个原子行为解析后单独的json数据")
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

    @ApiModelProperty(value = "文件列表")
    private List<MultipartFile> files;

    @ApiModelProperty(value = "zip文件地址")
    private String zipPath;

    @ApiModelProperty(value = "文件Id")
    private Long fileId;

    @ApiModelProperty(value = "原子节点NODE类型")
    private Integer atomicActionNodeType;
}
