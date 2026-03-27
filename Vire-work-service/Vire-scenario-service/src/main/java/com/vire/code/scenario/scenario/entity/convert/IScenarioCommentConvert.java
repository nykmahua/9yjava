package com.vire.code.scenario.scenario.entity.convert;

import com.vire.code.scenario.scenario.entity.model.ScenarioComment;
import com.vire.code.scenario.scenario.entity.vo.ScenarioCommentVo;
import com.vire.code.scenario.scenario.entity.form.ScenarioCommentCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioCommentModifyRequest;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * <p>
 * 想定评论数据转换
 * </p>
 *
 * @author hfs@vire.cn
 * @date 2026-03-27 09:28:56
 */
@Mapper(componentModel = "spring")
public interface IScenarioCommentConvert {

    ScenarioComment toEntity(ScenarioCommentCreateRequest request);

    ScenarioComment toEntity(ScenarioCommentModifyRequest request);

    ScenarioCommentVo toVo(ScenarioComment entity);

    List<ScenarioCommentVo> toVo(List<ScenarioComment> entities);

}