package com.vire.code.task.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.task.entity.model.ErrorLog;
import org.apache.ibatis.annotations.Param;

public interface ErrorLogMapper extends BaseMapper<ErrorLog> {

    int upsert(@Param("errorLog") ErrorLog errorLog);

    int updateExisting(@Param("errorLog") ErrorLog errorLog);
}
