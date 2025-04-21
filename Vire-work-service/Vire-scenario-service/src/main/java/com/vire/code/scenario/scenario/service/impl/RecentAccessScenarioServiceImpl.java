package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.entity.vo.Result;
import com.vire.code.enums.SystemErrorType;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.config.ScenarioConfig;
import com.vire.code.scenario.scenario.entity.convert.IRecentAccessScenarioConvert;
import com.vire.code.scenario.scenario.entity.form.RecentAccessAddReq;
import com.vire.code.scenario.scenario.entity.model.RecentAccessScenario;
import com.vire.code.scenario.scenario.entity.vo.RecentAccessScenarioListInfo;
import com.vire.code.scenario.scenario.mapper.RecentAccessScenarioMapper;
import com.vire.code.scenario.scenario.service.IRecentAccessScenarioService;
import com.vire.code.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author liaojc
 * @date 2024/8/28 18:28
 */
@Service
public class RecentAccessScenarioServiceImpl extends ServiceImpl<RecentAccessScenarioMapper, RecentAccessScenario> implements IRecentAccessScenarioService {

    private static final Logger log = LoggerFactory.getLogger(RecentAccessScenarioServiceImpl.class);

    @Autowired
    private InnerUserFeign userFeign;

    @Autowired
    private IRecentAccessScenarioConvert recentAccessScenarioConvert;

    @Autowired
    private ScenarioConfig scenarioConfig;

    @Autowired
    private MinioFeignClient minioFeignClient;

    /**
     * 对系统内部的接口
     *
     * @param req
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addAccess(RecentAccessAddReq req) {
        Long scenarioId = req.getScenarioId();
        List<RecentAccessScenario> tmpData = list(new LambdaQueryWrapper<RecentAccessScenario>()
                .eq(RecentAccessScenario::getScenarioId, scenarioId));
        // 如果表中存在该场景记录, 则更新访问时间, 否则新增
        if (CollectionUtil.isNotEmpty(tmpData)) {
            RecentAccessScenario one = tmpData.get(0);
            RecentAccessScenario update = new RecentAccessScenario();
            update.setId(one.getId());
            updateById(update);
        } else {
            RecentAccessScenario recentAccessScenario = recentAccessScenarioConvert.toEntity(req);
            save(recentAccessScenario);
        }

        // 删除多余的记录
        baseMapper.deleteExtraAccess(req.getUserId(), scenarioConfig.getRecent().getRetainCount());
    }

    @Override
    public List<RecentAccessScenarioListInfo> selectRecentList(Long userId) {
        List<RecentAccessScenarioListInfo> recentList = baseMapper.selectRecentList(userId, scenarioConfig.getRecent().getRetainCount());
        List<Long> userIds = recentList.parallelStream()
                .map(RecentAccessScenarioListInfo::getAuthorId)
                .distinct()
                .collect(Collectors.toList());
        // 从user-service获取用户名
        Map<Long, String> userNameMap = getUserNameMap(userIds);
        String proxyUrl = minioFeignClient.getProxyUrl("/").getData();

        recentList.forEach(info -> {
            String coverUrl = info.getCoverUrl();
            if (StringUtils.isNotBlank(coverUrl)) {
                info.setCoverUrl(proxyUrl + coverUrl);
            }
            Long authorId = info.getAuthorId();
            info.setAuthorName(Objects.isNull(authorId) ? "" : userNameMap.get(authorId));
        });
        return recentList;
    }

    /**
     * 删除想定获取记录
     * @param userId
     * @param scenarioIds
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteScenarioAccess(Long userId, List<Long> scenarioIds) {
        if (CollectionUtil.isEmpty(scenarioIds)) {
            return;
        }
        LambdaQueryWrapper<RecentAccessScenario> delete = new LambdaQueryWrapper<RecentAccessScenario>()
                .eq(RecentAccessScenario::getAccessBy, userId)
                .in(RecentAccessScenario::getScenarioId, scenarioIds);
        remove(delete);
    }

    @Override
    public void clearRecentAccess(Long userId) {
        LambdaQueryWrapper<RecentAccessScenario> clearQuery = new LambdaQueryWrapper<RecentAccessScenario>()
                .eq(RecentAccessScenario::getAccessBy, userId);
        remove(clearQuery);
    }

    private Map<Long, String> getUserNameMap(List<Long> userIds) {
        try {
            Result<Map<Long, String>> resp = userFeign.userNameMap(userIds);
            if (resp.isFail()) {
                log.error("调用用户服务获取用户信息返回异常:{}", JSON.toJSONString(resp));
                throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "调用用户服务获取用户信息返回异常");
            }
            return resp.getData();
        } catch (Exception e) {
            log.error("调用用户服务获取用户信息异常", e);
//            throw new ServiceException(SystemErrorType.SYSTEM_ERROR, e.getMessage());
        }
        return Collections.emptyMap();
    }
}
