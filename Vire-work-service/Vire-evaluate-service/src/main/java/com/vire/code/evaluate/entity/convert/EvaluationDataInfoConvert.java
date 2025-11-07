package com.vire.code.evaluate.entity.convert;

import com.vire.code.evaluate.entity.model.EvaluationDataInfo;
import com.vire.code.evaluate.entity.vo.EvaluationDataInfoVo;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EvaluationDataInfoConvert {

    EvaluationDataInfoVo toVo(EvaluationDataInfo evaluationDataInfo);

    List<EvaluationDataInfoVo> toVo(List<EvaluationDataInfo> evaluationDataInfos);

}
