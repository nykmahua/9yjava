package com.vire.code.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.user.cache.PermissionCache;
import com.vire.code.user.entity.model.Permission;
import com.vire.code.user.entity.model.RolePermission;
import com.vire.code.user.entity.response.PermissionNodeResp;
import com.vire.code.user.mapper.RolePermissionMapper;
import com.vire.code.user_auth_starter.constants.PermissionConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liaojc
 * @date 2024/8/27 9:58
 */
@Service
public class PermissionCacheService {

    @Autowired
    private PermissionCache cache;

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    public boolean isContainAllPermissions(long userId, List<String> permissionCodes) {
        List<Long> leafPermissionIds = permissionService.selectUserPermissionIds(userId);
        return cache.containAllPermissionCache(leafPermissionIds, permissionCodes);
    }

    public List<PermissionNodeResp> allPermissionTree() {
        PermissionCache.TmpCache tmpCache = cache.getRootTree();
        return tmpCache.getRootTree();
    }

    public List<PermissionNodeResp> currentUserPermissionTree(Long userId) {
        List<Long> leafPermissionIds = permissionService.selectUserPermissionIds(userId);
        List<PermissionNodeResp> certainPermissionTree = cache.getCertainPermissionTree(leafPermissionIds);
        return certainPermissionTree;
    }

    public Set<Long> rolePermissionList(Long roleId) {
        return rolePermissionMapper.selectList(new LambdaQueryWrapper<RolePermission>()
                .select(RolePermission::getPermissionId)
                .eq(RolePermission::getRoleId, roleId)).stream()
                .map(RolePermission::getPermissionId).collect(Collectors.toSet());
    }

    public List<PermissionNodeResp> rolePermissionTree(Long roleId) {
        List<Long> leafPermissionIds = rolePermissionMapper.selectList(new LambdaQueryWrapper<RolePermission>()
                        .select(RolePermission::getPermissionId)
                        .eq(RolePermission::getRoleId, roleId)).stream()
                .map(RolePermission::getPermissionId).collect(Collectors.toList());
        return cache.getCertainPermissionTree(leafPermissionIds);
    }

}
