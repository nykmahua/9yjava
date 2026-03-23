/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.task.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.enums.TaskStatusEnum;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.utils.XResult;
import com.vire.code.exception.ServiceException;
import com.vire.code.task.entity.model.Task;
import com.vire.code.task.entity.model.TaskSession;
import com.vire.code.task.entity.vo.TaskSessionVo;
import com.vire.code.task.mapper.TaskMapper;
import com.vire.code.task.mapper.TaskSessionMapper;
import com.vire.code.task.service.ITaskSessionService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * <p>
 * 任务会话服务实现类
 * </p>
 *
 * @author hfs@vire.cn
 * @date 2026-03-18 11:32:47
 */
@Service
public class TaskSessionServiceImpl extends ServiceImpl<TaskSessionMapper, TaskSession> implements ITaskSessionService {

    @Autowired
    private TaskMapper taskMapper;

    @Autowired
    private InnerUserFeign userFeign;

    @Override
    public List<TaskSessionVo> getList(Long scenarioId) {
        LambdaQueryWrapper<TaskSession> query = Wrappers.lambdaQuery();
        if (scenarioId != null) {
            query.eq(TaskSession::getScenarioId, scenarioId);
        } else {
            return new ArrayList<>();
        }

        List<TaskSession> taskSessionList = baseMapper.selectList(query);
        Map<String, Task> tasks = getTasks(taskSessionList);
        Map<Long, String> userNames = getUserNames(taskSessionList);

        List<TaskSessionVo> taskSessionVoList = new ArrayList<>();
        for (TaskSession taskSession : taskSessionList) {
            TaskSessionVo taskSessionVo = new TaskSessionVo();

            Task task = tasks.get(taskSession.getSessionId());
            if (task == null) {
                continue;
            }

            Integer status = task.getStatus();
            if (status == TaskStatusEnum.FAILED.getCode()
                    || status == TaskStatusEnum.SUCCESS.getCode()) {
                continue;
            }

            taskSessionVo.setPercentage(task.getPercentRate());
            taskSessionVo.setStatus(task.getStatus());
            taskSessionVo.setCreatedTime(task.getCreatedTime());
            taskSessionVo.setId(taskSession.getId());
            taskSessionVo.setSessionId(taskSession.getSessionId());

            List<Long> userIds = taskSession.getUserIds();
            List<TaskSessionVo.User> users = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(userIds)) {
                for (Long userId : userIds) {
                    String userName = userNames.get(userId);
                    TaskSessionVo.User user = new TaskSessionVo.User();
                    user.setId(userId);
                    user.setUsername(userName);
                    users.add(user);
                }
                taskSessionVo.setUsers(users);
            }

            taskSessionVoList.add(taskSessionVo);
        }

        return taskSessionVoList;
    }

    private Map<String, Task> getTasks(List<TaskSession> taskSessionList) {
        if (CollectionUtils.isEmpty(taskSessionList)) {
            return new HashMap<>();
        }

        List<String> sessionIds = new ArrayList<>();
        for (TaskSession taskSession : taskSessionList) {
            String sessionId = taskSession.getSessionId();
            if (StringUtils.isNotBlank(sessionId)) {
                sessionIds.add(sessionId);
            }
        }

        if (CollectionUtils.isEmpty(sessionIds)) {
            return new HashMap<>();
        }

        List<Task> tasks = taskMapper.selectList(
                Wrappers.<Task>lambdaQuery()
                        .select(Task::getId, Task::getType, Task::getStatus,
                                Task::getPercentRate, Task::getUuid, Task::getCreatedTime
                        )
                        .in(Task::getUuid, sessionIds)
        );

        Map<String, Task> taskMap = new HashMap<>();
        for (Task task : tasks) {
            taskMap.put(task.getUuid(), task);
        }

        return taskMap;
    }

    private Map<Long, String> getUserNames(List<TaskSession> taskSessionList) {
        if (CollectionUtils.isEmpty(taskSessionList)) {
            return new HashMap<>();
        }

        List<Long> userIds = new ArrayList<>();
        for (TaskSession taskSession : taskSessionList) {
            List<Long> tUserIds = taskSession.getUserIds();
            if (CollectionUtils.isNotEmpty(tUserIds)) {
                userIds.addAll(tUserIds);
            }
        }

        if (userIds.isEmpty()) {
            return new HashMap<>();
        }

        return XResult.unwrap(() -> userFeign.userNameMap(userIds), "获取用户名失败");
    }

    @Override
    public void join(String sessionId, Long userId) {
        LambdaQueryWrapper<TaskSession> query = Wrappers.<TaskSession>lambdaQuery()
                .eq(TaskSession::getSessionId, sessionId)
                .last("limit 1");

        TaskSession taskSession = baseMapper.selectOne(query);
        if (taskSession == null) {
            return;
        }

        List<Long> userIds = taskSession.getUserIds();
        if (userIds == null) {
            userIds = new ArrayList<>();
        }

        if (!userIds.contains(userId)) {
            userIds.add(userId);
        }

        taskSession.setUserIds(userIds);

        baseMapper.updateById(taskSession);
    }

}
