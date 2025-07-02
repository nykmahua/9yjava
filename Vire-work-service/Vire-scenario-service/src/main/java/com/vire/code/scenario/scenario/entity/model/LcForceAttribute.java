package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName(value = "LC_FORCE_ATTRIBUTE")
public class LcForceAttribute {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "FORCE_ID")
    private Long forceId;

    @TableField(value = "ATTRIBUTE_KEY")
    private String attributeKey;

    @TableField(value = "ATTRIBUTE_VALUE")
    private String attributeValue;

    @TableField(value = "KEY_TYPE")
    private String keyType;

    @TableField(value = "TYPE_VALUE")
    private String typeValue;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getForceId() {
        return forceId;
    }

    public void setForceId(Long forceId) {
        this.forceId = forceId;
    }

    public String getAttributeKey() {
        return attributeKey;
    }

    public void setAttributeKey(String attributeKey) {
        this.attributeKey = attributeKey;
    }

    public String getAttributeValue() {
        return attributeValue;
    }

    public void setAttributeValue(String attributeValue) {
        this.attributeValue = attributeValue;
    }

    public String getKeyType() {
        return keyType;
    }

    public void setKeyType(String keyType) {
        this.keyType = keyType;
    }

    public String getTypeValue() {
        return typeValue;
    }

    public void setTypeValue(String typeValue) {
        this.typeValue = typeValue;
    }
}
