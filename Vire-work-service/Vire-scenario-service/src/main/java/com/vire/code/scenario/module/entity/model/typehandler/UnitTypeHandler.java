package com.vire.code.scenario.module.entity.model.typehandler;

import com.baomidou.mybatisplus.extension.handlers.AbstractJsonTypeHandler;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.scenario.module.entity.model.json.Unit;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.io.IOException;
import java.util.List;

@MappedTypes({List.class})
@MappedJdbcTypes({JdbcType.VARCHAR})
public class UnitTypeHandler extends AbstractJsonTypeHandler<List<Unit>> {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    protected List<Unit> parse(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<List<Unit>>() {
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    protected String toJson(List<Unit> obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

}