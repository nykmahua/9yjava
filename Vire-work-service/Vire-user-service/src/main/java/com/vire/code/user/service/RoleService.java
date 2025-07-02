package com.vire.code.user.service;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.enums.SystemErrorType;
import com.vire.code.exception.ServiceException;
import com.vire.code.user.config.UserInfoConfig;
import com.vire.code.user.entity.model.Role;
import com.vire.code.user.entity.model.RolePermission;
import com.vire.code.user.entity.model.UserRole;
import com.vire.code.user.entity.req.RoleAddReq;
import com.vire.code.user.entity.req.RoleListSearchReq;
import com.vire.code.user.entity.req.RoleUpdateReq;
import com.vire.code.user.entity.response.RoleInfoResp;
import com.vire.code.user.mapper.RoleMapper;
import com.vire.code.user.mapper.RolePermissionMapper;
import com.vire.code.user.mapper.UserRoleMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author liaojc
 * @date 2024/8/26 17:48
 */
@Service
public class RoleService extends ServiceImpl<RoleMapper, Role> {

    @Autowired
    private RolePermissionService rolePermissionService;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private UserInfoConfig userInfoConfig;

    @Transactional(rollbackFor = Exception.class)
    public void addRole(RoleAddReq req) {
        // 检查roleName是否重复
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<Role>()
                .eq(Role::getName, req.getName());
        List<Role> tmpList = list(queryWrapper);
        if (CollectionUtil.isNotEmpty(tmpList)) {
            throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "角色名重复");
        }

        Role role = new Role();
        BeanUtils.copyProperties(req, role);
        save(role);
        // 插入 用户与角色的关联
        insertRolePermission(role.getId(), req.getPermissionIds());
    }

    private void insertRolePermission(Long roleId, List<Long> permissionIds) {
        if (!CollectionUtils.isEmpty(permissionIds)) {
            List<RolePermission> tmpList = permissionIds.parallelStream().map(permissionId -> {
                RolePermission rolePermission = new RolePermission();
                rolePermission.setRoleId(roleId);
                rolePermission.setPermissionId(permissionId);
                return rolePermission;
            }).collect(Collectors.toList());
            rolePermissionService.saveBatch(tmpList);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateRole(RoleUpdateReq req) {
        Long roleId = req.getId();
        Role oldRole = getRoleWithException(roleId);
        if (userInfoConfig.isInnerRole(oldRole.getName())) {
            throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "不能修改内置角色");
        }

        // 检查roleName是否重复
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<Role>()
                .ne(Role::getId, roleId)
                .eq(Role::getName, req.getName());
        List<Role> tmpList = list(queryWrapper);
        if (CollectionUtil.isNotEmpty(tmpList)) {
            throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "角色名重复");
        }

        Role role = new Role();
        BeanUtils.copyProperties(req, role);
        role.setId(null);
        update(role, new LambdaQueryWrapper<Role>().eq(Role::getId, roleId));

        // 更新user_role表中name
        if (!Objects.equals(oldRole.getName(), role.getName())) {
            UserRole roleNameUpdate = new UserRole();
            roleNameUpdate.setRoleName(role.getName());
            userRoleMapper.update(roleNameUpdate, new LambdaQueryWrapper<UserRole>().eq(UserRole::getRoleId, roleId));
        }

        // 更新角色时，当permissionIds传null时表示不处理权限
        if (!Objects.isNull(req.getPermissionIds())) {
            // 插入 用户与角色的关联
            rolePermissionService.remove(new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, roleId));
            insertRolePermission(roleId, req.getPermissionIds());
        }
    }

    private Role getRoleWithException(Long roleId) {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<Role>()
                .eq(Role::getId, roleId);
        Role role = getOne(wrapper);
        if (Objects.isNull(role)) {
            throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "角色不存在");
        }
        return role;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long roleId) {
        Role oldRole = getRoleWithException(roleId);
        if (userInfoConfig.isInnerRole(oldRole.getName())) {
            throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "不能修改内置角色");
        }

        // 当前如果有用户拥有该角色，不允许删除
        Integer count = userRoleMapper.selectCount(new LambdaQueryWrapper<UserRole>().eq(UserRole::getRoleId, roleId));
        if(count > 0) {
            throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "当前存在用户拥有该角色, 不允许删除");
        }

        removeById(roleId);
        // 删除角色与权限的绑定关系
        rolePermissionService.remove(new LambdaQueryWrapper<RolePermission>()
                .eq(RolePermission::getRoleId, roleId));
    }

    public List<RoleInfoResp> roleList(RoleListSearchReq req) {
        String keyword = req.getKeyword();
        LambdaQueryWrapper<Role> roleQueryWrapper = new LambdaQueryWrapper<>();
        if (Objects.nonNull(keyword)) {
            roleQueryWrapper.like(Role::getName, keyword.trim());
        }
        roleQueryWrapper.orderByDesc(Role::getUpdateTime);
        List<Role> list = list(roleQueryWrapper);
        return list.stream().map(role -> {
            RoleInfoResp roleInfoResp = new RoleInfoResp();
            BeanUtils.copyProperties(role, roleInfoResp);
            roleInfoResp.setInner(userInfoConfig.isInnerRole(role.getName()));
            return roleInfoResp;
        }).collect(Collectors.toList());
    }
}
