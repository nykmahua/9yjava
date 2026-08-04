package com.vire.code.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.enums.SystemErrorType;
import com.vire.code.exception.ServiceException;
import com.vire.code.user.constants.FixedRoleConstants;
import com.vire.code.user.entity.model.Role;
import com.vire.code.user.entity.req.RoleAddReq;
import com.vire.code.user.entity.req.RoleListSearchReq;
import com.vire.code.user.entity.req.RoleUpdateReq;
import com.vire.code.user.entity.response.RoleInfoResp;
import com.vire.code.user.mapper.RoleMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liaojc
 * @date 2024/8/26 17:48
 */
@Service
public class RoleService extends ServiceImpl<RoleMapper, Role> {

    public void addRole(RoleAddReq req) {
        throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "系统角色已固定，不能新增角色");
    }

    public void updateRole(RoleUpdateReq req) {
        throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "系统角色及权限已固定，不能修改");
    }

    public void deleteRole(Long roleId) {
        throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "系统角色已固定，不能删除");
    }

    public List<RoleInfoResp> roleList(RoleListSearchReq req) {
        String keyword = Objects.toString(req.getKeyword(), "").trim();
        LambdaQueryWrapper<Role> roleQueryWrapper = new LambdaQueryWrapper<Role>()
                .in(Role::getId, FixedRoleConstants.ROLE_IDS)
                .orderByAsc(Role::getId);
        Map<Long, Role> roleMap = list(roleQueryWrapper).stream()
                .collect(Collectors.toMap(Role::getId, Function.identity()));
        return Arrays.asList(
                FixedRoleConstants.SUPER_ADMIN_ROLE_ID,
                FixedRoleConstants.TEACHER_ROLE_ID,
                FixedRoleConstants.STUDENT_ROLE_ID
        ).stream().map(roleId -> {
            RoleInfoResp roleInfoResp = new RoleInfoResp();
            Role role = roleMap.get(roleId);
            if (role != null) {
                BeanUtils.copyProperties(role, roleInfoResp);
            }
            roleInfoResp.setId(roleId);
            String fixedRoleName = FixedRoleConstants.getRoleName(roleId);
            roleInfoResp.setName(fixedRoleName);
            roleInfoResp.setRemark(fixedRoleName);
            roleInfoResp.setInner(true);
            return roleInfoResp;
        }).filter(role -> keyword.isEmpty() || role.getName().contains(keyword))
                .collect(Collectors.toList());
    }
}
