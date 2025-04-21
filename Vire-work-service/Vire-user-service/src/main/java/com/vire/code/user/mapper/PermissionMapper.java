package com.vire.code.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.user.entity.model.Permission;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/27 8:57
 */
public interface PermissionMapper extends BaseMapper<Permission> {

    List<Long> selectUserPermissionIds(@Param("userId") Long userId);

    List<String> selectUserPermissionCodes(@Param("userId") Long userId);
}
