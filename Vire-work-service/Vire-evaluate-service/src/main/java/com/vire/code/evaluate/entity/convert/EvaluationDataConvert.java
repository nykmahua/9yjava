package com.vire.code.evaluate.entity.convert;

import com.vire.code.evaluate.entity.model.EvaluationData;
import com.vire.code.evaluate.entity.vo.EvaluationDataVo;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EvaluationDataConvert {

    EvaluationDataVo toVo(EvaluationData evaluationDatum);

    List<EvaluationDataVo> toVo(List<EvaluationData> evaluationData);

}
