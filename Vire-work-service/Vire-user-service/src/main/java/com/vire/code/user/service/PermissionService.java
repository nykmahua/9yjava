package com.vire.code.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.user.entity.model.Permission;
import com.vire.code.user.entity.response.PermissionNodeResp;
import com.vire.code.user.mapper.PermissionMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liaojc
 * @date 2024/8/27 8:57
 */
@Service
public class PermissionService extends ServiceImpl<PermissionMapper, Permission> {

    public List<PermissionNodeResp> allPermissionList() {
        LambdaQueryWrapper<Permission> queryWrapper = new LambdaQueryWrapper<>();
        return list(queryWrapper).parallelStream().map(permission -> {
                    PermissionNodeResp permissionNodeResp = new PermissionNodeResp();
                    BeanUtils.copyProperties(permission, permissionNodeResp);
                    return permissionNodeResp;
                }).sorted(Comparator.comparing(PermissionNodeResp::getUpdateTime))
                .collect(Collectors.toList());
    }

    public List<Long> selectUserPermissionIds(Long userId) {
        return baseMapper.selectUserPermissionIds(userId);
    }

    public List<String> selectUserPermissionCodes(Long userId) {
        return baseMapper.selectUserPermissionCodes(userId);
    }

}
