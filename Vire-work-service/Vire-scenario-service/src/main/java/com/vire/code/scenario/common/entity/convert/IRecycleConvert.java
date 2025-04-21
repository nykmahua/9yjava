package com.vire.code.scenario.common.entity.convert;

import com.vire.code.base.entity.req.RecycleAddForm;
import com.vire.code.scenario.common.entity.model.Recycle;
import com.vire.code.scenario.common.entity.vo.RecycleVo;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/10/10 11:19
 */
@Mapper(componentModel = "spring")
public interface IRecycleConvert {

    List<RecycleVo> toList(List<Recycle> recycles);

    RecycleVo toVo(Recycle recycle);

    Recycle toEntity(RecycleAddForm form);

    List<Recycle> toEntities(List<RecycleAddForm> forms);

}
