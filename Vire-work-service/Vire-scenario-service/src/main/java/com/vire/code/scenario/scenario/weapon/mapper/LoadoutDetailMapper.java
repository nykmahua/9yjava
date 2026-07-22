// LoadoutDetailMapper.java
package com.vire.code.scenario.scenario.weapon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutDetail;
import org.apache.ibatis.annotations.Mapper;

/**
 * 挂载明细Mapper接口
 * 提供挂载明细表的基础CRUD操作
 */
@Mapper
public interface LoadoutDetailMapper extends BaseMapper<LoadoutDetail> {


}