package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.base.utils.XResult;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.convert.IScenarioCommentConvert;
import com.vire.code.scenario.scenario.entity.form.ScenarioCommentCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioCommentModifyRequest;
import com.vire.code.scenario.scenario.entity.model.ScenarioComment;
import com.vire.code.scenario.scenario.entity.vo.ScenarioCommentVo;
import com.vire.code.scenario.scenario.mapper.ScenarioCommentMapper;
import com.vire.code.scenario.scenario.service.IScenarioCommentService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 想定评论服务实现类
 * </p>
 *
 * @author hfs@vire.cn
 * @date 2026-03-27 09:28:56
 */
@Service
public class ScenarioCommentServiceImpl extends ServiceImpl<ScenarioCommentMapper, ScenarioComment> implements IScenarioCommentService {

    @Autowired
    private IScenarioCommentConvert scenarioCommentConvert;

    @Autowired
    private InnerUserFeign userFeign;

    @Override
    public List<ScenarioCommentVo> getList(long scenarioId) {
        LambdaQueryWrapper<ScenarioComment> query = Wrappers.<ScenarioComment>lambdaQuery()
                .eq(ScenarioComment::getScenarioId, scenarioId);

        // 获取用户名
        List<ScenarioComment> scenarioCommentList = baseMapper.selectList(query);
        List<Long> userIdList = scenarioCommentList.stream()
                .map(ScenarioComment::getUserId)
                .collect(Collectors.toList());
        Map<Long, String> userNameMap;
        if (!CollectionUtils.isEmpty(userIdList)) {
            userNameMap = XResult.unwrap(() -> userFeign.userNameMap(userIdList), "获取用户名失败");
        } else {
            userNameMap = null;
        }

        List<ScenarioCommentVo> scenarioCommentVoList = scenarioCommentList.stream()
                .map(e -> {
                    ScenarioCommentVo vo = scenarioCommentConvert.toVo(e);
                    if (userNameMap != null) {
                        vo.setUserName(userNameMap.get(e.getUserId()));
                    }
                    return vo;
                })
                .collect(Collectors.toList());

        return scenarioCommentVoList;
    }

    @Override
    public Long create(ScenarioCommentCreateRequest request) {
        ScenarioComment scenarioComment = scenarioCommentConvert.toEntity(request);
        scenarioComment.setUserId(LoginUtil.currentUserId());
        baseMapper.insert(scenarioComment);
        return scenarioComment.getId();
    }

    @Override
    public void modify(Long id, ScenarioCommentModifyRequest request) {
        requireExists(id);
        ScenarioComment originComment = baseMapper.selectById(id);
        Long userId = originComment.getUserId();
        Long currentUserId = LoginUtil.currentUserId();
        if (!Objects.equals(userId, currentUserId)) {
            throw new ServiceException("无权限修改该评论");
        }

        ScenarioComment scenarioComment = scenarioCommentConvert.toEntity(request);
        scenarioComment.setId(id);
        baseMapper.updateById(scenarioComment);
    }

    private void requireExists(Long id) {
        LambdaQueryWrapper<ScenarioComment> query = Wrappers.<ScenarioComment>lambdaQuery()
                .eq(ScenarioComment::getId, id);
        Integer count = baseMapper.selectCount(query);
        if (count == 0) {
            throw new ServiceException("想定评论不存在");
        }
    }

    @Override
    public void remove(Long id) {
        if (!LoginUtil.isAdmin()) {
            ScenarioComment comment = baseMapper.selectById(id);
            Long currentUserId = LoginUtil.currentUserId();
            Long commentUserId = comment.getUserId();
            if (!Objects.equals(currentUserId, commentUserId)) {
                throw new ServiceException("无权限删除该评论");
            }
        }
        baseMapper.deleteById(id);
    }

}
