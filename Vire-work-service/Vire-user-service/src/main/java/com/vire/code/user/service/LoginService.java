package com.vire.code.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.constants.AuthErrorType;
import com.vire.code.base.constants.LicenseErrorType;
import com.vire.code.base.feign.LicenseFeign;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.user.config.UserTokenConfig;
import com.vire.code.user.constants.FixedRoleConstants;
import com.vire.code.user.constants.ValidConstant;
import com.vire.code.user.entity.model.User;
import com.vire.code.user.entity.model.UserRole;
import com.vire.code.user.entity.req.LoginRequest;
import com.vire.code.user.entity.response.UserLoginInfoResp;
import com.vire.code.user.mapper.UserMapper;
import com.vire.code.user.mapper.UserRoleMapper;
import com.vire.code.user.utils.UserUtil;
import com.vire.code.user_auth_starter.utils.PwdUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Objects;

/**
 * @author liaojc
 * @date 2024/8/23 9:48
 */
@Service
public class LoginService extends ServiceImpl<UserMapper, User> {

    @Autowired
    private UserTokenConfig userTokenConfig;

    @Autowired
    private LicenseFeign licenseFeign;

    @Autowired
    private UserSessionLogService userSessionLogService;

    @Autowired
    private UserRoleMapper userRoleMapper;

    /**
     * 登录请求
     *
     * @param request
     * @return com.vire.code.user.entity.response.UserLoginInfoResp
     * @author tangfh
     * @date 2024/8/23 9:50
     */
    @Transactional(rollbackFor = Exception.class)
    public UserLoginInfoResp login(LoginRequest request) {
        String username = request.getUsername();
        String md5Password = PwdUtil.md5Password(request.getPassword());

        // admin账户不校验license
        if (!UserUtil.isAdmin(username)) {
            // 验证license
            try {
                Result<?> result = licenseFeign.verifyLicense();
                if (Objects.isNull(result) || result.isFail()) {
                    // 如果是管理员用户，默认是可以登录到系统的
                    throw new ServiceException(LicenseErrorType.NO_LICENSE, LicenseErrorType.NO_LICENSE.getMsg());
                }
            } catch (ServiceException se) {
                throw se;
            } catch (Exception e) {
                throw new ServiceException("License服务异常");
            }
        }

        // 从数据库中查询该记录是否存在, 存在则签发token, 不存在则登录失败
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(User::getUserName, username);
        User user = getOne(wrapper);
        if (Objects.isNull(user)) {
            throw new ServiceException("用户不存在");
        }

        if (!Objects.equals(user.getPassword(), md5Password)) {
            throw new ServiceException("密码错误");
        }

        if (!Objects.equals(user.getValid(), ValidConstant.VALID)) {
            throw new ServiceException("用户无效");
        }

        String roleName = "";
        UserRole userRole = userRoleMapper.selectOne(Wrappers.<UserRole>lambdaQuery().eq(UserRole::getUserId, user.getId()));
        if (userRole != null) {
            roleName = FixedRoleConstants.getRoleName(userRole.getRoleId());
        }

        Long userId = user.getId();

        String token = PwdUtil.creteJwtToken(userId);
        // 记录日志
        userSessionLogService.saveUserSessionLog(userId, token);
        // 刷新时间
        refreshExpireTime(userId);

        UserLoginInfoResp userLoginInfoResp = new UserLoginInfoResp();
        userLoginInfoResp.setShowName(user.getUserName());
        userLoginInfoResp.setRoleName(roleName);
        userLoginInfoResp.setToken(token);
        userLoginInfoResp.setId(userId);
        userLoginInfoResp.setIsStudent(user.getIsStudent());

        return userLoginInfoResp;
    }

    /**
     * 指定用户退出登录
     * 修改expireTime过期
     *
     * @param userId
     */
    @Transactional(rollbackFor = Exception.class)
    public void logout(Long userId, String token) {
        User user = new User();
        user.setId(userId);
        user.setExpireTime(userTokenConfig.getOneExpiredTime());
        updateById(user);

        userSessionLogService.updateLogout(userId, token);
    }

    /**
     * 校验用户的token是否有效
     *
     * @param token
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public Long verifyToken(String token) {
        Date currentDate = new Date();
        if (!PwdUtil.verityToken(token)) {
            // token验证失败
            throw new ServiceException(AuthErrorType.INVALID_TOKEN, "令牌校验失败");
        }
        Long userId = PwdUtil.getUserId(token);
        // 判断用户是否过期
        User user = getById(userId);
        if (Objects.isNull(user)) {
            throw new ServiceException(AuthErrorType.USER_NOT_EXIST, "用户不存在");
        }
        if (!Objects.equals(user.getValid(), ValidConstant.VALID)) {
            throw new ServiceException(AuthErrorType.USER_INVALID, "用户无效");
        }
        Date expireTime = user.getExpireTime();
        if (expireTime != null && expireTime.compareTo(currentDate) < 0) {
            userSessionLogService.updateLogout(userId, token);
            throw new ServiceException(AuthErrorType.TOKEN_EXPIRE, "登录过期");
        }

        // 更新
        userSessionLogService.saveUserSessionLog(userId, token);
        // 进行续期
        refreshExpireTime(userId);

        return userId;
    }

    private void refreshExpireTime(Long userId) {
        Date now = new Date();
        User userUpdate = new User();
        long expireTimeMilliseconds = now.getTime() + userTokenConfig.getExpireTime();
        userUpdate.setExpireTime(new Date(expireTimeMilliseconds));
        userUpdate.setId(userId);
        updateById(userUpdate);
    }

}
