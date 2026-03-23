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

package com.vire.code.task.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.task.entity.model.TaskSession;
import com.vire.code.task.entity.vo.TaskSessionVo;

import java.util.List;

/**
 * <p>
 * 任务会话服务类
 * </p>
 *
 * @author hfs@vire.cn
 * @date 2026-03-18 11:32:47
 */
public interface ITaskSessionService extends IService<TaskSession> {

    List<TaskSessionVo> getList(Long scenarioId);

    void join(String sessionId, Long userId);

}