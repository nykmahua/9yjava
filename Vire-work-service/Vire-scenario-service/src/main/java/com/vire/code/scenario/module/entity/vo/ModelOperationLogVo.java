package com.vire.code.scenario.module.entity.vo;

import com.vire.code.entity.vo.BaseQueryVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.time.LocalDateTime;

/**
 * <p>
 * VO 实体类
 * </p>
 *
 * @author vire
 * @since 2024-03-28 10:47:18
 */
@ApiModel(value = "模型版本对象Vo对象", description = "")
public class ModelOperationLogVo extends BaseQueryVo {

    private Long userId;


    private String uuid;

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("序号")
    private Integer number;
    @ApiModelProperty("修改时间")
    private LocalDateTime createdTime;

    @ApiModelProperty("模型id")
    private Long modelId;
    @ApiModelProperty("修改者")
    private String createdBy;
    @ApiModelProperty("操作类型")
    private String operation;
    @ApiModelProperty("修改内容")
    private String description;

    @ApiModelProperty("版本")
    private String version;

    @ApiModelProperty("是否当前正在用:1当前使用,0当前未使用")
    private Integer isCurUseVersion;

    public Long getId() {
        return id;
    }

    public ModelOperationLogVo setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getUserId() {
        return userId;
    }

    public ModelOperationLogVo setUserId(Long userId) {
        this.userId = userId;
        return this;
    }

    public Long getModelId() {
        return modelId;
    }

    public ModelOperationLogVo setModelId(Long modelId) {
        this.modelId = modelId;
        return this;
    }

    public String getOperation() {
        return operation;
    }

    public ModelOperationLogVo setOperation(String operation) {
        this.operation = operation;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public ModelOperationLogVo setDescription(String description) {
        this.description = description;
        return this;
    }

    public String getUuid() {
        return uuid;
    }

    public ModelOperationLogVo setUuid(String uuid) {
        this.uuid = uuid;
        return this;
    }

    public String getVersion() {
        return version;
    }

    public ModelOperationLogVo setVersion(String version) {
        this.version = version;
        return this;
    }

    public Integer getNumber() {
        return number;
    }

    public ModelOperationLogVo setNumber(Integer number) {
        this.number = number;
        return this;
    }

    @Override
    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    @Override
    public ModelOperationLogVo setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
        return this;
    }

    public Integer getIsCurUseVersion() {
        return isCurUseVersion;
    }

    public ModelOperationLogVo setIsCurUseVersion(Integer isCurUseVersion) {
        this.isCurUseVersion = isCurUseVersion;
        return this;
    }

    @Override
    public String getCreatedBy() {
        return createdBy;
    }

    @Override
    public ModelOperationLogVo setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }
}
