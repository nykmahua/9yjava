package com.vire.code.scenario.plugin.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.scenario.common.typehandlers.ListTypeHandler;
import lombok.Data;

import java.util.List;

@TableName(value = "PLUGIN_ARTIFACT", autoResultMap = true)
@Data
public class PluginArtifact {

    /**
     * 主键
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 插件ID
     */
    @TableField(value = "PLUGIN_ID")
    private String pluginId;

    /**
     * 名称
     */
    @TableField(value = "NAME")
    private String name;

    /**
     * 作者
     */
    @TableField(value = "AUTHOR")
    private String author;

    /**
     * 封面文件ID
     */
    @TableField(value = "COVER_FILE_ID")
    private Long coverFileId;

    /**
     * 标签
     */
    @TableField(value = "TAGS", typeHandler = ListTypeHandler.class)
    private List<String> tags;

    /**
     * 简要说明
     */
    @TableField(value = "DESCRIPTION")
    private String description;

    /**
     * 版本ID
     */
    @TableField(value = "VERSION_ID")
    private Long versionId;

    /**
     * 分组ID
     */
    @TableField(value = "GROUP_ID")
    private Long groupId;

    /**
     * 已安装版本
     */
    @TableField(value = "INSTALLED_VERSION_ID")
    private Long installedVersionId;

}