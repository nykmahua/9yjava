package com.vire.code.scenario.scenario.entity.convert;

import com.vire.code.scenario.scenario.entity.model.ExperimentTaskDesign;
import com.vire.code.scenario.scenario.entity.vo.ExperimentTaskDesignVo;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskDesignCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskDesignModifyRequest;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * <p>
 * 想定实验任务-设计数据转换
 * </p>
 *
 * @author hfs@vire.cn
 * @date 2026-01-20 16:05:39
 */
@Mapper(componentModel = "spring")
public interface IExperimentTaskDesignConvert {

    ExperimentTaskDesign toEntity(ExperimentTaskDesignCreateRequest request);

    ExperimentTaskDesign toEntity(ExperimentTaskDesignModifyRequest request);

    ExperimentTaskDesignVo toVo(ExperimentTaskDesign entity);

    List<ExperimentTaskDesignVo> toVo(List<ExperimentTaskDesign> entities);

}