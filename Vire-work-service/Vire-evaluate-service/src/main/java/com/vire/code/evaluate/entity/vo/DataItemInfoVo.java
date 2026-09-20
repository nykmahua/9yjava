package com.vire.code.evaluate.entity.vo;

import com.vire.code.evaluate.consts.enums.DataItemTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <p>
 * 评估数据项信息 VO 实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@ApiModel(value = "评估数据项信息Vo对象", description = "评估数据项信息")
public class DataItemInfoVo {

    private Integer id;

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    private String name;

    /**
     * 英文名称，对应训练结果文件中的字段名
     */
    @ApiModelProperty("英文名称")
    private String englishName;

    /**
     * 数据类型，如double、int、string等，具体值统一标准即可
     */
    @ApiModelProperty("数据类型，如double、int、string等，具体值统一标准即可")
    private String type;

    /**
     * 单位
     */
    @ApiModelProperty("单位")
    private String unit;

    @ApiModelProperty(value = "数据项类型")
    private DataItemTypeEnum itemType;

    @ApiModelProperty(value = "表头名称")
    private String headerName;

    public String getHeaderName() {
        return headerName;
    }

    public void setHeaderName(String headerName) {
        this.headerName = headerName;
    }

    public Integer getId() {
        return id;
    }

    public DataItemInfoVo setId(Integer id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public DataItemInfoVo setName(String name) {
        this.name = name;
        return this;
    }

    public String getEnglishName() {
        return englishName;
    }

    public DataItemInfoVo setEnglishName(String englishName) {
        this.englishName = englishName;
        return this;
    }

    public String getType() {
        return type;
    }

    public DataItemInfoVo setType(String type) {
        this.type = type;
        return this;
    }

    public String getUnit() {
        return unit;
    }

    public DataItemInfoVo setUnit(String unit) {
        this.unit = unit;
        return this;
    }

    public DataItemTypeEnum getItemType() {
        return itemType;
    }

    public void setItemType(DataItemTypeEnum itemType) {
        this.itemType = itemType;
    }

    @Override
    public String toString() {
        return "DataItemInfo{" +
            "id = " + id +
            ", name = " + name +
            ", englishName = " + englishName +
            ", type = " + type +
            ", unit = " + unit +
        "}";
    }
}
