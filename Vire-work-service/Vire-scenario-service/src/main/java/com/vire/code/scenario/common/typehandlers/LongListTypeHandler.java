package com.vire.code.scenario.common.typehandlers;


import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class LongListTypeHandler extends BaseTypeHandler<List<Long>> {
    public static final String SEPARATOR = "|";

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<Long> values, JdbcType jdbcType) throws SQLException {
        ps.setString(i, StringUtils.join(values, SEPARATOR));
    }

    @Override
    public List<Long> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String s = rs.getString(columnName);
        return StringUtils.isBlank(s) ? null :
                Arrays.stream(StringUtils.split(s, SEPARATOR)).map(Long::parseLong).collect(Collectors.toList());
    }

    @Override
    public List<Long> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String s = rs.getString(columnIndex);
        return StringUtils.isBlank(s) ? null :
                Arrays.stream(StringUtils.split(s, SEPARATOR)).map(Long::parseLong).collect(Collectors.toList());
    }

    @Override
    public List<Long> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String s = cs.getString(columnIndex);
        return StringUtils.isBlank(s) ? null :
                Arrays.stream(StringUtils.split(s, SEPARATOR)).map(Long::parseLong).collect(Collectors.toList());
    }

}
