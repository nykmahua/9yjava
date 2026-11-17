package com.vire.code.user.service;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.constants.AuthErrorType;
import com.vire.code.base.constants.LicenseConstants;
import com.vire.code.base.constants.LicenseErrorType;
import com.vire.code.base.entity.form.LicenseGenForm;
import com.vire.code.base.entity.vo.UserInfoDto;
import com.vire.code.base.enums.UserLimitEnum;
import com.vire.code.base.feign.LicenseFeign;
import com.vire.code.base.feign.ScenarioFeignClient;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.enums.SystemErrorType;
import com.vire.code.exception.ServiceException;
import com.vire.code.redis.RedisService;
import com.vire.code.user.config.UserInfoConfig;
import com.vire.code.user.config.UserTokenConfig;
import com.vire.code.user.constants.CommonConstants;
import com.vire.code.user.constants.FixedRoleConstants;
import com.vire.code.user.constants.UserErrorType;
import com.vire.code.user.constants.ValidConstant;
import com.vire.code.user.entity.convert.UserConvert;
import com.vire.code.user.entity.model.Role;
import com.vire.code.user.entity.model.User;
import com.vire.code.user.entity.model.UserRole;
import com.vire.code.user.entity.req.*;
import com.vire.code.user.entity.response.UserInfoResp;
import com.vire.code.user.entity.vo.ResourceVo;
import com.vire.code.user.mapper.RoleMapper;
import com.vire.code.user.mapper.UserMapper;
import com.vire.code.user.mapper.UserRoleMapper;
import com.vire.code.user.utils.UserUtil;
import com.vire.code.user_auth_starter.utils.PwdUtil;
import com.vire.code.utils.BaseUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liaojc
 * @date 2024/8/26 10:58
 */
@Slf4j
@Service
public class UserInfoService extends ServiceImpl<UserMapper, User> {

    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private UserConvert userConvert;

    @Autowired
    private UserInfoConfig userInfoConfig;

    @Autowired
    private UserTokenConfig userTokenConfig;

    @Autowired
    private ScenarioFeignClient scenarioFeignClient;

    @Autowired
    private LicenseFeign licenseFeign;

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 用户自己进行注册
     *
     * @param req
     */
    @Transactional(rollbackFor = Exception.class)
    public void register(UserRegisterReq req) {
        UserAddReq addReq = userConvert.registerToUserAddReq(req);
        // 获取默认角色
        Role defaultRole = roleMapper.selectOne(new LambdaQueryWrapper<Role>()
                .select(Role::getId)
                .eq(Role::getName, userInfoConfig.getDefaultRole()));
        if (Objects.isNull(defaultRole)) {
            throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "默认角色不存在");
        }
        addReq.setRoleId(defaultRole.getId());
        addUser(addReq);
    }

    /**
     * 判断用户是否有效, 供鉴权逻辑调用, 其他业务谨慎使用
     *
     * @param userId
     * @return boolean
     * @author tangfh
     * @date 2024/8/26 13:49
     */
    public boolean isValidUser(long userId) {
        Date currentDate = new Date();
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(User::getId, userId);
        User user = getOne(wrapper);
        if (Objects.isNull(user)) {
            throw new ServiceException(AuthErrorType.USER_NOT_EXIST, "用户不存在");
        }
        if (!Objects.equals(user.getValid(), ValidConstant.VALID)) {
            throw new ServiceException(AuthErrorType.USER_INVALID, "用户无效");
        }
        Date expireTime = user.getExpireTime();
        if (expireTime != null && expireTime.compareTo(currentDate) < 0) {
            throw new ServiceException(AuthErrorType.TOKEN_EXPIRE, "登录过期");
        }
        return true;
    }

    public UserInfoDto userInfoInner(Long userId) {
        UserInfoDto userInfoDto = new UserInfoDto();
        if (Long.valueOf(0L).equals(userId)) {
            userInfoDto.setAdmin(false);
            return userInfoDto;
        }

        User userInfo = getById(userId);
        userInfoDto.setAdmin(userInfo != null
                && (UserUtil.isAdmin(userInfo.getUserName())
                || FixedRoleConstants.SUPER_ADMIN_ACCOUNT_TYPE.equals(userInfo.getIsStudent())));

        return userInfoDto;
    }

    /**
     * 获取当前用户信息
     *
     * @param userId
     * @return com.vire.code.user.entity.response.UserInfoResp
     * @author tangfh
     * @date 2024/8/26 13:49
     */
    public UserInfoResp userInfo(Long userId) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(User::getId, userId)
                .eq(User::getValid, ValidConstant.VALID);
        User userInfo = getOne(wrapper);
        UserInfoResp userInfoResp = new UserInfoResp();
        BeanUtils.copyProperties(userInfo, userInfoResp);
        userInfoResp.setRegisterDate(userInfo.getCreateTime());
        UserRole userRole = userRoleMapper.selectOne(Wrappers.<UserRole>lambdaQuery().eq(UserRole::getUserId, userId));
        Long logicalRoleId = FixedRoleConstants.getRoleIdByAccountType(userInfo.getIsStudent());
        if (logicalRoleId != null) {
            userInfoResp.setRoleId(logicalRoleId);
            userInfoResp.setRoleName(FixedRoleConstants.getRoleName(logicalRoleId));
        } else if (userRole != null) {
            userInfoResp.setRoleId(userRole.getRoleId());
            userInfoResp.setRoleName(FixedRoleConstants.getRoleName(userRole.getRoleId()));
        }
        return userInfoResp;
    }

    public boolean verifyCurrentPassword(String password) {
        Long userId = LoginUtil.currentUserId();
        if (userId == null || userId <= 0) {
            throw new ServiceException(AuthErrorType.USER_INVALID, "用户未登录");
        }
        if (!StringUtils.hasText(password)) {
            throw new ServiceException("请输入当前登录用户密码");
        }
        isValidUser(userId);
        User user = getUserWithException(userId);
        // 登录接口直接对Base64编码后的密码计算摘要，此处保持一致，不重新登录或刷新会话。
        return Objects.equals(PwdUtil.md5Password(password), user.getPassword());
    }

    public void updateUserPassword(Long userId, UserPasswordUpdateReq req) {
        User user = getUserWithException(userId);
        // 新旧密码判断
        String newPasswordMd5 = PwdUtil.md5Password(req.getOriginPassword());
        if (!Objects.equals(newPasswordMd5, user.getPassword())) {
            throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "新旧密码不匹配");
        }

        // 密码更新
        LambdaQueryWrapper<User> updateWrapper = new LambdaQueryWrapper<User>().eq(User::getId, userId);
        User updateEntity = new User();
        updateEntity.setPassword(PwdUtil.md5Password(req.getNewPassword()));
        update(updateEntity, updateWrapper);

        expireUser(userId);
    }

    private User getUserWithException(Long userId) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(User::getId, userId);
        User user = getOne(wrapper);
        if (Objects.isNull(user)) {
            // 当前用户不存在
            throw new ServiceException(UserErrorType.USER_NOT_EXIST);
        }
        return user;
    }

    /**
     * 获取账户列表
     *
     * @param req
     * @return java.util.List<com.vire.code.user.entity.response.UserInfoResp>
     * @author tangfh
     * @date 2024/8/26 13:49
     */
    public List<UserInfoResp> userList(UserListSearchReq req) {
        String keyword = req.getKeyword();
        if (Objects.nonNull(keyword)) {
            keyword = keyword.trim().toLowerCase();
        }
        List<UserInfoResp> list = this.baseMapper.userList(keyword);
        list.forEach(info -> {
            info.setInner(userInfoConfig.isInnerUser(info.getUserName()));
            Long logicalRoleId = FixedRoleConstants.getRoleIdByAccountType(info.getIsStudent());
            if (logicalRoleId != null) {
                info.setRoleId(logicalRoleId);
                info.setRoleName(FixedRoleConstants.getRoleName(logicalRoleId));
            } else if (FixedRoleConstants.isFixedRole(info.getRoleId())) {
                info.setRoleName(FixedRoleConstants.getRoleName(info.getRoleId()));
            }
        });
        return list;
    }

    @Transactional(rollbackFor = Exception.class)
    public void addUser(UserAddReq req) {

        // 检查用户数量
        checkUserNumber();

        judgeUserExist(null, req.getUserName());

        Integer accountType = req.getIsStudent() == null
                ? FixedRoleConstants.getAccountTypeByRoleId(req.getRoleId())
                : req.getIsStudent();
        Role role = resolvePersistentRole(req.getRoleId());
        User user = new User();
        BeanUtils.copyProperties(req, user);
        user.setIsStudent(accountType);
        user.setPassword(PwdUtil.md5Password(req.getInitPassword()));
        user.setExpireTime(userTokenConfig.getOneExpiredTime());
        // 判断数据库是否存在userName
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>()
                .eq(User::getUserName, user.getUserName());
        if (!CollectionUtils.isEmpty(list(queryWrapper))) {
            throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "当前账户名称已存在");
        }

        save(user);

        //创建默认项目
        try {
            Result<String> result = scenarioFeignClient.addDefaultGroup(user.getId());
            log.info("创建默认项目: {}", result);
        } catch (Exception ignored) {
            log.warn("创建用户默认想定分组失败");
        }

        // 插入 用户与角色的关联
        insertUserRole(user.getId(), role.getId(), role.getName());
    }

    private void judgeUserExist(Long userId, String name) {
        // 账户名不能重复
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>()
                .select(User::getId)
                .eq(User::getUserName, name);
        if (Objects.nonNull(userId)) {
            queryWrapper.ne(User::getId, userId);
        }
        List<User> tmpList = list(queryWrapper);
        if (CollectionUtil.isNotEmpty(tmpList)) {
            throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "账户名重复");
        }
    }

    private void insertUserRole(Long userId, Long roleId, String roleName) {
        UserRole userRole = new UserRole();
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        userRole.setRoleName(roleName);
        userRoleMapper.insert(userRole);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateUser(UserUpdateReq req) {
        Long userId = req.getId();
        User userInDb = getUserWithException(userId);
        if (userInfoConfig.isInnerUser(userInDb.getUserName())) {
            throw new ServiceException("不能修改内置账户");
        }

        // 默认的管理员账户不能改账户名称
        if (userInfoConfig.isInnerUser(userInDb.getUserName())
                && !Objects.equals(userInDb.getUserName(), req.getUserName())) {
            throw new ServiceException("不能修改内置账户");
        }

        judgeUserExist(userId, req.getUserName());

        User user = new User();
        BeanUtils.copyProperties(req, user);
        if (user.getIsStudent() == null) {
            user.setIsStudent(FixedRoleConstants.getAccountTypeByRoleId(req.getRoleId()));
        }
        user.setId(null);
        update(user, new LambdaQueryWrapper<User>().eq(User::getId, userId));
    }

    private Role resolvePersistentRole(Long requestedRoleId) {
        Role role = requestedRoleId == null ? null : roleMapper.selectById(requestedRoleId);
        if (role == null) {
            role = roleMapper.selectById(FixedRoleConstants.SUPER_ADMIN_ROLE_ID);
        }
        if (role == null) {
            role = roleMapper.selectList(new LambdaQueryWrapper<Role>().orderByAsc(Role::getId))
                    .stream()
                    .findFirst()
                    .orElse(null);
        }
        if (role == null) {
            throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "没有可用的数据库角色记录");
        }
        return role;
    }

    private void expireUser(Long userId) {
        // 强制登出
        User user = new User();
        user.setId(userId);
        user.setExpireTime(userTokenConfig.getOneExpiredTime());
        updateById(user);
    }

    /**
     * 冻结用户
     *
     * @param userId
     * @return void
     * @author tangfh
     * @date 2024/8/26 14:39
     */
    public void frozenUser(Long userId) {
        User userInDb = getUserWithException(userId);
        if (userInfoConfig.isInnerUser(userInDb.getUserName())) {
            throw new ServiceException("不能冻结内置账户");
        }
        User user = new User();
        user.setValid(ValidConstant.NOT_VALID);
        update(user, new LambdaQueryWrapper<User>().eq(User::getId, userId));
    }

    public void unFrozenUser(Long userId) {
        getUserWithException(userId);
        User user = new User();
        user.setValid(ValidConstant.VALID);
        update(user, new LambdaQueryWrapper<User>().eq(User::getId, userId));
    }

    public void resetPassword(Long userId) {
        User userInDb = getUserWithException(userId);
        if (userInfoConfig.isInnerUser(userInDb.getUserName())) {
            throw new ServiceException("不能重置内置账户名称");
        }

        User user = new User();
        user.setPassword(PwdUtil.md5Password(CommonConstants.DEFAULT_PASSWORD));
        update(user, new LambdaQueryWrapper<User>().eq(User::getId, userId));

        expireUser(userId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long userId) {
        User userInDb = getUserWithException(userId);
        if (userInfoConfig.isInnerUser(userInDb.getUserName())) {
            throw new ServiceException("不能删除内置账户");
        }

        removeById(userId);
        // 删除用户与角色的绑定关系
        userRoleMapper.delete(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, userId));
    }

    /**
     * 获取用户姓名映射
     *
     * @param userIds
     * @return
     */
    public Map<Long, String> userNameInfoMap(List<Long> userIds) {
        if (CollectionUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        LambdaQueryWrapper<User> query = new LambdaQueryWrapper<User>().select(User::getId, User::getShowName)
                .in(User::getId, userIds);
        Map<Long, String> data = list(query).stream().collect(Collectors.toMap(User::getId, User::getShowName));
        return data;
    }

    /**
     * 获取当前用户的可访问资源定义
     *
     * @return
     */
    public ResourceVo getResource() {
        ResourceVo resourceVo = new ResourceVo();
        Long userId = LoginUtil.currentUserId();
        User user = getById(userId);
        if (Objects.isNull(user)) {
            throw new ServiceException("用户不存在");
        }
        try {
            LicenseGenForm license = getLicense();
            // 当 license为空的时候，只有admin能通过
            if (Objects.isNull(license)) {
                if (UserUtil.isAdmin(user.getUserName())) {
                    // 是管理员
                    resourceVo.setLicense(null);
                } else {
                    throw new ServiceException(LicenseErrorType.NO_LICENSE, LicenseErrorType.NO_LICENSE.getMsg());
                }
            }
            resourceVo.setLicense(license);
        } catch (ServiceException se) {
            throw se;
        } catch (Exception e) {
            log.error("License服务异常", e);
            throw new ServiceException("License服务异常");
        }
        // 获取当前用户的权限
        List<String> codes = permissionService.selectUserPermissionCodes(userId);
        resourceVo.setResources(codes);
        return resourceVo;

    }

    public void verifyLicense(Long userId) {
        User user = getById(userId);
        if (Objects.isNull(user)) {
            throw new ServiceException("用户不存在");
        }
        try {
            LicenseGenForm license = getLicense();
            // 当 license为空的时候，只有admin能通过
            if (Objects.isNull(license)) {
                throw new ServiceException(LicenseErrorType.NO_LICENSE, LicenseErrorType.NO_LICENSE.getMsg());
            }
        } catch (ServiceException se) {
            if (UserUtil.isAdmin(user.getUserName())) {
                // 是管理员，抛正常的报错
                throw new ServiceException(se.getMessage());
            } else {
                throw se;
            }
        } catch (Exception e) {
            log.error("License服务异常", e);
            throw new ServiceException("License服务异常");
        }
    }

    private void checkUserNumber() {
        // 判断license数量是够足够
        LicenseGenForm license = getLicense();
        if (Objects.isNull(license)) {
            throw new ServiceException(LicenseErrorType.NO_LICENSE, LicenseErrorType.NO_LICENSE.getMsg());
        }
        String code = UserLimitEnum.getCode(license.getUserLimit());
        if (StringUtils.isEmpty(code)) {
            throw new ServiceException("License用户限制异常");
        }
        if (UserLimitEnum.NO_LIMIT.getCode().equals(code)) {
            return;
        }
        // 获取当前用户数量
        int userCount = Integer.parseInt(code);
        int count = count(new LambdaQueryWrapper<User>());
        if (count >= userCount) {
            throw new ServiceException(LicenseErrorType.LICENSE_USER_MAX.getMsg());
        }
    }

    public LicenseGenForm getLicense() {
        Result<LicenseGenForm> licenseInfo = licenseFeign.getLicenseInfo();
        if (Objects.isNull(licenseInfo) || licenseInfo.isFail()) {
            Integer code = licenseInfo.getCode();
            // license不存在或过期，需要报401
            if (LicenseConstants.NO_LICENSE.equals(code)) {
                throw new ServiceException(LicenseErrorType.NO_LICENSE, LicenseErrorType.NO_LICENSE.getMsg());
            } else if (LicenseConstants.LICENSE_EXPIRED.equals(code)) {
                throw new ServiceException(LicenseErrorType.LICENSE_EXPIRED, LicenseErrorType.LICENSE_EXPIRED.getMsg());
            } else {
                throw new ServiceException(licenseInfo.getMsg());
            }
        }
        return licenseInfo.getData();
    }

    public void setSimState(Long userId, Integer simState) {
        if (simState == 1) {
            redisTemplate.opsForValue().set("simUserId", userId.toString(), Duration.ofSeconds(2));
        } else {
            String simUserIdStr = redisTemplate.opsForValue().get("simUserId");
            if (BaseUtils.isNotEmpty(simUserIdStr) && simUserIdStr.equals(userId.toString())) {
                redisTemplate.delete("simUserId");
            }
        }
    }

    public Long getSimState() {
        String userId = redisTemplate.opsForValue().get("simUserId");
        if (BaseUtils.isNotEmpty(userId)) {
            return Long.parseLong(userId);
        } else {
            return null;
        }
    }
}
