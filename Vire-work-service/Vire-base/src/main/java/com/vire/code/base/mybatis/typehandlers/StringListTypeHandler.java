package com.vire.code.base.mybatis.typehandlers;

import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

public class StringListTypeHandler extends BaseTypeHandler<List<String>> {

    public static final String SEPARATOR = "|";

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<String> values, JdbcType jdbcType) throws SQLException {
        for (String value : values) {
            if (StringUtils.contains(value, SEPARATOR)) {
                throw new RuntimeException("不可包含\"|\"符号");
            }
        }
        ps.setString(i, StringUtils.join(values, SEPARATOR));
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String s = rs.getString(columnName);
        return StringUtils.isBlank(s) ? null : Arrays.asList(StringUtils.split(s, SEPARATOR));
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String s = rs.getString(columnIndex);
        return StringUtils.isBlank(s) ? null : Arrays.asList(StringUtils.split(s, SEPARATOR));
    }

    @Override
    public List<String> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String s = cs.getString(columnIndex);
        return StringUtils.isBlank(s) ? null : Arrays.asList(StringUtils.split(s, SEPARATOR));
    }

}