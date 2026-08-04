package com.vire.code.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.user.constants.FixedRoleConstants;
import com.vire.code.user.entity.model.Permission;
import com.vire.code.user.entity.model.User;
import com.vire.code.user.entity.response.PermissionNodeResp;
import com.vire.code.user.mapper.PermissionMapper;
import com.vire.code.user.mapper.UserMapper;
import com.vire.code.user.utils.UserUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liaojc
 * @date 2024/8/27 8:57
 */
@Service
public class PermissionService extends ServiceImpl<PermissionMapper, Permission> {

    @Autowired
    private UserMapper userMapper;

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
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Collections.emptyList();
        }
        if (UserUtil.isAdmin(user.getUserName())) {
            return selectRolePermissionIds(FixedRoleConstants.SUPER_ADMIN_ROLE_ID);
        }
        Long logicalRoleId = FixedRoleConstants.getRoleIdByAccountType(user.getIsStudent());
        return logicalRoleId == null
                ? Collections.emptyList()
                : selectRolePermissionIds(logicalRoleId);
    }

    public List<String> selectUserPermissionCodes(Long userId) {
        Set<Long> permissionIds = selectUserPermissionIds(userId).stream().collect(Collectors.toSet());
        if (permissionIds.isEmpty()) {
            return Collections.emptyList();
        }
        return listByIds(permissionIds).stream()
                .map(Permission::getCode)
                .collect(Collectors.toList());
    }

    public List<Long> selectRolePermissionIds(Long roleId) {
        if (!FixedRoleConstants.isFixedRole(roleId)) {
            return Collections.emptyList();
        }

        List<Permission> permissions = list();
        if (FixedRoleConstants.SUPER_ADMIN_ROLE_ID.equals(roleId)) {
            return permissions.stream()
                    .filter(permission -> Integer.valueOf(2).equals(permission.getType()))
                    .map(Permission::getId)
                    .collect(Collectors.toList());
        }

        Set<String> permissionRootCodes = FixedRoleConstants.getPermissionRootCodes(roleId);
        Map<Long, Permission> permissionMap = permissions.stream()
                .collect(Collectors.toMap(Permission::getId, Function.identity()));
        return permissions.stream()
                .filter(permission -> Integer.valueOf(2).equals(permission.getType()))
                .filter(permission -> permissionRootCodes.contains(resolveRootCode(permission, permissionMap)))
                .map(Permission::getId)
                .collect(Collectors.toList());
    }

    private String resolveRootCode(Permission permission, Map<Long, Permission> permissionMap) {
        Permission current = permission;
        while (current != null && current.getParentId() != null && !Long.valueOf(0L).equals(current.getParentId())) {
            current = permissionMap.get(current.getParentId());
        }
        return current == null ? "" : current.getCode();
    }
}
