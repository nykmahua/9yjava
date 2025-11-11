package com.vire.generator.v2;

import com.baomidou.mybatisplus.generator.config.GlobalConfig;
import com.baomidou.mybatisplus.generator.config.po.TableField;
import com.baomidou.mybatisplus.generator.config.rules.DbColumnType;
import com.baomidou.mybatisplus.generator.config.rules.IColumnType;
import com.baomidou.mybatisplus.generator.type.TypeRegistry;

import java.sql.Types;

public class XTypeRegistry extends TypeRegistry {

    public XTypeRegistry(GlobalConfig globalConfig) {
        super(globalConfig);
    }

    @Override
    public IColumnType getColumnType(TableField.MetaInfo metaInfo) {
        int typeCode = metaInfo.getJdbcType().TYPE_CODE;
        if (Types.DOUBLE == typeCode) {
            return DbColumnType.DOUBLE;
        } else {
            return super.getColumnType(metaInfo);
        }
    }

}
