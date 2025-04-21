package com.vire.code.scenario.module.entity.vo;

import com.vire.code.entity.vo.BaseQueryVo;
import io.swagger.annotations.ApiModel;

/**
 * <p>
 * VO 实体类
 * </p>
 *
 * @author vire
 * @since 2024-03-28 16:31:37
 */
@ApiModel(value = "StateDictVo", description = "")
public class StateDictVo extends BaseQueryVo {

    private Long id;

    private String dictCode;

    private String dictDesc;

    private String categoryCode;

    private String categoryDesc;

    private Long sortNo;

    private String dataType;

    private String otherField;

    private String remark;

    private String locateCode;

    public Long getId() {
        return id;
    }

    public StateDictVo setId(Long id) {
        this.id = id;
        return this;
    }

    public String getDictCode() {
        return dictCode;
    }

    public StateDictVo setDictCode(String dictCode) {
        this.dictCode = dictCode;
        return this;
    }

    public String getDictDesc() {
        return dictDesc;
    }

    public StateDictVo setDictDesc(String dictDesc) {
        this.dictDesc = dictDesc;
        return this;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public StateDictVo setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
        return this;
    }

    public String getCategoryDesc() {
        return categoryDesc;
    }

    public StateDictVo setCategoryDesc(String categoryDesc) {
        this.categoryDesc = categoryDesc;
        return this;
    }

    public Long getSortNo() {
        return sortNo;
    }

    public StateDictVo setSortNo(Long sortNo) {
        this.sortNo = sortNo;
        return this;
    }

    public String getDataType() {
        return dataType;
    }

    public StateDictVo setDataType(String dataType) {
        this.dataType = dataType;
        return this;
    }

    public String getOtherField() {
        return otherField;
    }

    public StateDictVo setOtherField(String otherField) {
        this.otherField = otherField;
        return this;
    }

    public String getRemark() {
        return remark;
    }

    public StateDictVo setRemark(String remark) {
        this.remark = remark;
        return this;
    }

    public String getLocateCode() {
        return locateCode;
    }

    public StateDictVo setLocateCode(String locateCode) {
        this.locateCode = locateCode;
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
                "}";
    }
}
