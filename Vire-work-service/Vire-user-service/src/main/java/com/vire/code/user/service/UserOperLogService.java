package com.vire.code.user.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.user.entity.convert.UserConvert;
import com.vire.code.user.entity.model.UserOperLog;
import com.vire.code.user.entity.req.UserOperLogAddReq;
import com.vire.code.user.entity.req.UserOperLogQueryReq;
import com.vire.code.user.entity.response.StatisticsScenarioRecordVO;
import com.vire.code.user.entity.response.UserOperLogResp;
import com.vire.code.user.mapper.UserOperLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

    public StatisticsScenarioRecordVO statisticsScenarioRecord() {
        List<UserOperLog> userOperLogs = selectListByUserId(null);

        if (CollUtils.isEmpty(userOperLogs)) {
            return null;
        }

        List<UserOperLog> userOperLogsList = CollUtils.filter(userOperLogs, item -> StrUtils.isNotBlank(item.getScenarioName()));

        StatisticsScenarioRecordVO scenarioRecordVO = new StatisticsScenarioRecordVO();
        scenarioRecordVO.setScenarioOperationTotal(userOperLogsList.size());

        Map<String, List<UserOperLog>> scenarioNameMap = CollUtils.groupBy(userOperLogsList, UserOperLog::getScenarioName);
        List<StatisticsScenarioRecordVO.ScenarioOperationVO> result = new ArrayList<>();
        scenarioRecordVO.setScenarioOperationList(result);
        StatisticsScenarioRecordVO.ScenarioOperationVO scenarioOperationVO;
        for (Map.Entry<String, List<UserOperLog>> entry : scenarioNameMap.entrySet()) {
            String key = entry.getKey();
            int size = entry.getValue().size();

            scenarioOperationVO = new StatisticsScenarioRecordVO.ScenarioOperationVO();
            result.add(scenarioOperationVO);
            scenarioOperationVO.setScenarioName(key);
            scenarioOperationVO.setOperationNum(size);
        }
        return scenarioRecordVO;
    }

    private List<UserOperLog> selectListByUserId(Long userId) {
        LambdaQueryWrapper<UserOperLog> queryWrapper = Wrappers.lambdaQuery(UserOperLog.class)
                .eq(ObjectUtil.isNotNull(userId), UserOperLog::getUserId, userId)
                .orderByDesc(UserOperLog::getLogTime);
        return list(queryWrapper);
    }
}
