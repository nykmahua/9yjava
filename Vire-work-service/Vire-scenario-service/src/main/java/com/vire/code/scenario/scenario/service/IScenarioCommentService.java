package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.ScenarioCommentCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioCommentModifyRequest;
import com.vire.code.scenario.scenario.entity.model.ScenarioComment;
import com.vire.code.scenario.scenario.entity.vo.ScenarioCommentVo;

import java.util.List;

/**
 * <p>
 * 想定评论服务类
 * </p>
 *
 * @author hfs@vire.cn
 * @date 2026-03-27 09:28:56
 */
public interface IScenarioCommentService extends IService<ScenarioComment> {

    List<ScenarioCommentVo> getList(long scenarioId);

    Long create(ScenarioCommentCreateRequest request);

    void modify(Long id, ScenarioCommentModifyRequest request);

    void remove(Long id);

}