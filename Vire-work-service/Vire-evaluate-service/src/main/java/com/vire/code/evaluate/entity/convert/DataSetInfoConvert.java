package com.vire.code.evaluate.entity.convert;

import com.vire.code.evaluate.entity.form.DataSetInfoCreateRequest;
import com.vire.code.evaluate.entity.form.DataSetInfoModifyRequest;
import com.vire.code.evaluate.entity.model.DataSetInfo;
import com.vire.code.evaluate.entity.vo.DataSetInfoVo;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DataSetInfoConvert {

    DataSetInfo toEntity(DataSetInfoCreateRequest request);

    DataSetInfo toEntity(DataSetInfoModifyRequest request);

    DataSetInfoVo toVo(DataSetInfo dataSetInfo);

    List<DataSetInfoVo> toVo(List<DataSetInfo> dataSetInfos);

}
