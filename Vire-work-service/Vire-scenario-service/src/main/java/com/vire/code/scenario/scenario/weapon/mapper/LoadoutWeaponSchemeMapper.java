// LoadoutSchemeMapper.java
package com.vire.code.scenario.scenario.weapon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutScheme;
import org.apache.ibatis.annotations.Mapper;

/**
 * 挂载方案Mapper接口
 * 提供挂载方案表的基础CRUD操作
 */
@Mapper
public interface LoadoutWeaponSchemeMapper extends BaseMapper<LoadoutScheme> {


}