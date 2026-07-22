// MainWeaponMapper.java
package com.vire.code.scenario.scenario.weapon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.scenario.scenario.weapon.entity.LoadPlatformWeapon;
import org.apache.ibatis.annotations.Mapper;

/**
 * 主武器Mapper接口
 * 提供主武器表的基础CRUD操作
 */
@Mapper
public interface LoadPlatformWeaponMapper extends BaseMapper<LoadPlatformWeapon> {

}