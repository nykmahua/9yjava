package com.vire.code.behavior.entity.model.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.behavior.constant.VireConstant;
import com.vire.code.behavior.entity.model.BaseDo;
import lombok.Data;

import java.io.Serializable;

/**
 * 原子行为表
 * @TableName m_atomic_action
 */
@TableName(value ="m_atomic_action")
@Data
public class MAtomicActionDo extends BaseDo implements Serializable {
    /**
     * 主键
     */
    @TableId(value = "BEHAVIOR_ID")
    private Long id;

//    /**
//     * 关联id
//     */
//    @TableField(value = "rel_id")
//    private Long relId;
//
//    /**
//     * 关联类型。1：模型类型，2：模型
//     */
//    @TableField(value = "rel_type")
//    private Integer relType;

    /**
     * 资源id，是复制的哪个原子行为数据
     */
    @TableField(value = "source_id")
    private Integer sourceId;

    /**
     * 名称
     */
    @TableField(value = "action_name")
    private String actionName;

    /**
     * 描述
     */
    @TableField(value = "action_desc")
    private String actionDesc;

    /**
     * 文件名
     */
    @TableField(value = "file_name")
    private String fileName;

    /**
     * 解析后的内容存放的minio地址
     */
    @TableField(value = "minio_path")
    private String minioPath;

    /**
     * 使用条件
     */
    @TableField(value = "use_condition")
    private String useCondition;

    /**
     * 每个原子行为解析后单独的json数据
     */
    @TableField(value = "json")
    private String json;

    /**
     * 节点类型
     */
    @TableField(value = "NODE_TYPE")
    private Integer nodeType;

    /**
     * 是否可被编辑
     */
    @TableField(exist = false)
    private Integer isEdit = VireConstant.YES;


    @TableField(exist = false)
    private static final long serialVersionUID = 1L;


}