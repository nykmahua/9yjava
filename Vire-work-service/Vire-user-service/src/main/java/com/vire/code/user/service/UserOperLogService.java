package com.vire.code.user.service;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.user.entity.convert.UserConvert;
import com.vire.code.user.entity.model.UserOperLog;
import com.vire.code.user.entity.req.UserOperLogAddReq;
import com.vire.code.user.entity.req.UserOperLogQueryReq;
import com.vire.code.user.entity.response.UserOperLogResp;
import com.vire.code.user.mapper.UserOperLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liaojc
 * @date 2024/8/27 17:26
 */
@Service
public class UserOperLogService extends ServiceImpl<UserOperLogMapper, UserOperLog> {

    @Autowired
    private UserConvert convert;

    public void log(Long userId, UserOperLogAddReq req) {
        UserOperLog userOperLog = convert.toEntity(req);
        userOperLog.setUserId(userId);
        save(userOperLog);
    }

    /**
     * 查询操作记录
     *
     * @param req
     * @return
     */
    public Page<UserOperLogResp> pageList(UserOperLogQueryReq req) {
        Long userId = req.getUserId();
        LambdaQueryWrapper<UserOperLog> queryWrapper = new LambdaQueryWrapper<UserOperLog>().eq(UserOperLog::getUserId, userId)
                .orderByDesc(UserOperLog::getLogTime);
        Page page = page(req.page(), queryWrapper);
        if (CollectionUtil.isNotEmpty(page.getRecords())) {
            page.setRecords(convert.toResp(page.getRecords()));
        }
        return page;
    }

}
