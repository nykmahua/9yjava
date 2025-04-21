package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 实体类
 * </p>
 *
 * @author vire
 * @date 2024-03-28 16:31:37
 */
@TableName("TB_STATE_DICT")
public class StateDict implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField("DICT_CODE")
    private String dictCode;

    @TableField("DICT_DESC")
    private String dictDesc;

    @TableField("CATEGORY_CODE")
    private String categoryCode;

    @TableField("CATEGORY_DESC")
    private String categoryDesc;

    @TableField("SORT_NO")
    private Long sortNo;

    @TableField("DATA_TYPE")
    private String dataType;

    @TableField("OTHER_FIELD")
    private String otherField;

    @TableField("REMARK")
    private String remark;

    @TableField("LOCATE_CODE")
    private String locateCode;

    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableField(value = "CREATED_BY", fill = FieldFill.INSERT)
    private String createdBy;

    @TableField(value = "UPDATED_BY", fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

    public Long getId() {
        return id;
    }

    public StateDict setId(Long id) {
        this.id = id;
        return this;
    }

    public String getDictCode() {
        return dictCode;
    }

    public StateDict setDictCode(String dictCode) {
        this.dictCode = dictCode;
        return this;
    }

    public String getDictDesc() {
        return dictDesc;
    }

    public StateDict setDictDesc(String dictDesc) {
        this.dictDesc = dictDesc;
        return this;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public StateDict setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
        return this;
    }

    public String getCategoryDesc() {
        return categoryDesc;
    }

    public StateDict setCategoryDesc(String categoryDesc) {
        this.categoryDesc = categoryDesc;
        return this;
    }

    public Long getSortNo() {
        return sortNo;
    }

    public StateDict setSortNo(Long sortNo) {
        this.sortNo = sortNo;
        return this;
    }

    public String getDataType() {
        return dataType;
    }

    public StateDict setDataType(String dataType) {
        this.dataType = dataType;
        return this;
    }

    public String getOtherField() {
        return otherField;
    }

    public StateDict setOtherField(String otherField) {
        this.otherField = otherField;
        return this;
    }

    public String getRemark() {
        return remark;
    }

    public StateDict setRemark(String remark) {
        this.remark = remark;
        return this;
    }

    public String getLocateCode() {
        return locateCode;
    }

    public StateDict setLocateCode(String locateCode) {
        this.locateCode = locateCode;
        return this;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public StateDict setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
        return this;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public StateDict setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public StateDict setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public StateDict setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
        return this;
    }

    @Override
    public String toString() {
        return "StateDict{" +
                "id = " + id +
                ", dictCode = " + dictCode +
                ", dictDesc = " + dictDesc +
                ", categoryCode = " + categoryCode +
                ", categoryDesc = " + categoryDesc +
                ", sortNo = " + sortNo +
                ", dataType = " + dataType +
                ", otherField = " + otherField +
                ", remark = " + remark +
                ", locateCode = " + locateCode +
                ", createdTime = " + createdTime +
                ", updatedTime = " + updatedTime +
                ", createdBy = " + createdBy +
                ", updatedBy = " + updatedBy +
                "}";
    }
}
