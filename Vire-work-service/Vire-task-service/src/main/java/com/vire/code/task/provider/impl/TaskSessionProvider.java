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

package com.vire.code.task.provider.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.task.entity.model.Task;
import com.vire.code.task.entity.model.TaskSession;
import com.vire.code.task.mapper.TaskSessionMapper;
import com.vire.code.task.provider.ITaskSessionProvider;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
public class TaskSessionProvider implements ITaskSessionProvider {

    @Autowired
    private TaskSessionMapper taskSessionMapper;

    @Override
    public Long create(Task task) {
        Long scenarioId = task.getScenarioId();
        String sessionId = task.getUuid();
        Long userId = task.getUserId();

        TaskSession taskSession = new TaskSession();
        taskSession.setUserIds(Collections.singletonList(userId));
        taskSession.setScenarioId(scenarioId);
        taskSession.setSessionId(sessionId);

        taskSessionMapper.insert(taskSession);
        return taskSession.getId();
    }

    @Override
    public void remove(Task task) {
        String sessionId = task.getUuid();
        if (StringUtils.isBlank(sessionId)) {
            return;
        }
        taskSessionMapper.delete(Wrappers.<TaskSession>lambdaQuery().eq(TaskSession::getSessionId, sessionId));
    }

}
