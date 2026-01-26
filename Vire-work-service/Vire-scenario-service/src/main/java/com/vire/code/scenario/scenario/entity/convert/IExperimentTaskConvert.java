package com.vire.code.scenario.scenario.entity.convert;

import com.vire.code.scenario.scenario.entity.model.ExperimentTask;
import com.vire.code.scenario.scenario.entity.vo.ExperimentTaskVo;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskModifyRequest;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * <p>
 * 想定实验任务数据转换
 * </p>
 *
 * @author hfs@vire.cn
 * @date 2026-01-20 10:59:18
 */
@Mapper(componentModel = "spring")
public interface IExperimentTaskConvert {

    ExperimentTask toEntity(ExperimentTaskCreateRequest request);

    ExperimentTask toEntity(ExperimentTaskModifyRequest request);

    ExperimentTaskVo toVo(ExperimentTask entity);

    List<ExperimentTaskVo> toVo(List<ExperimentTask> entities);

}