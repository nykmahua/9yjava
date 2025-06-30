package com.vire.code.user.service;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.base.constants.AuthErrorType;
import com.vire.code.exception.ServiceException;
import com.vire.code.user.constants.TokenStatusConstant;
import com.vire.code.user.entity.model.UserSessionLog;
import com.vire.code.user.entity.req.UserRegisterReq;
import com.vire.code.user.mapper.UserSessionLogMapper;
import com.vire.code.user_auth_starter.utils.PwdUtil;
import jdk.nashorn.internal.parser.Token;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/10 18:01
 */
@Service
public class UserSessionLogService {

    @Autowired
    private UserSessionLogMapper userSessionLogMapper;

    /**
     * 保存用户的session日志
     *
     * @param userId
     * @param token
     */
    public void saveUserSessionLog(Long userId, String token) {
        synchronized (UserSessionLogService.class) {
            String hashToken = PwdUtil.md5Password(token);
            List<UserSessionLog> userSessionLogs = userSessionLogMapper.selectList(new LambdaQueryWrapper<UserSessionLog>()
                    .eq(UserSessionLog::getUserId, userId)
                    .eq(UserSessionLog::getHashToken, hashToken));
            if (CollectionUtil.isEmpty(userSessionLogs)) {
                // 不存在，需要进行新增
                addUserSessionLog(userId, hashToken);
            } else {
                UserSessionLog userSessionLog = userSessionLogs.get(0);
                if (TokenStatusConstant.COMMON.equals(userSessionLog.getStatus())) {
                    UserSessionLog update = new UserSessionLog();
                    update.setId(userSessionLog.getId());
                    userSessionLogMapper.updateById(update);
                } else if (TokenStatusConstant.LOGOUT_BY_OTHER.equals(userSessionLog.getStatus())) {
                    throw new ServiceException(AuthErrorType.OTHER_LANDING_LOGOUT, AuthErrorType.OTHER_LANDING_LOGOUT.getMsg());
                }
            }
        }
    }

    public void updateLogout(Long userId, String token) {
        synchronized (UserSessionLogService.class) {
            UserSessionLog update = new UserSessionLog();
            update.setStatus(TokenStatusConstant.LOGOUT_COMMON);
            userSessionLogMapper.update(update, new LambdaQueryWrapper<UserSessionLog>()
                    .eq(UserSessionLog::getUserId, userId)
                    .eq(UserSessionLog::getHashToken, PwdUtil.md5Password(token)));
        }
    }

    private void addUserSessionLog(Long userId, String hashToken) {
        UserSessionLog update = new UserSessionLog();
        update.setStatus(TokenStatusConstant.LOGOUT_BY_OTHER);
        // 将当前账户，处于正常使用状态的进行退出
        userSessionLogMapper.update(update, new LambdaQueryWrapper<UserSessionLog>()
                .eq(UserSessionLog::getUserId, userId)
                .eq(UserSessionLog::getStatus, TokenStatusConstant.COMMON));

        // 当前账户无正常使用的token
        UserSessionLog userSessionLog = new UserSessionLog();
        userSessionLog.setUserId(userId);
        userSessionLog.setStatus(TokenStatusConstant.COMMON);
        userSessionLog.setHashToken(hashToken);
        userSessionLogMapper.insert(userSessionLog);
    }
}
