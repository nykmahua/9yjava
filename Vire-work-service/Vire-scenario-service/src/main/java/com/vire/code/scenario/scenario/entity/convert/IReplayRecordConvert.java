package com.vire.code.scenario.scenario.entity.convert;

import com.vire.code.scenario.scenario.entity.dto.ReplayRecordDto;
import com.vire.code.scenario.scenario.entity.dto.ReplayRecordSourceDto;
import com.vire.code.scenario.scenario.entity.model.ReplayRecord;
import com.vire.code.scenario.scenario.entity.vo.ReplayRecordSourceInfoVo;
import com.vire.code.scenario.scenario.entity.vo.ReplayRecordVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 9:14
 */
@Mapper(componentModel = "spring")
public interface IReplayRecordConvert {

    @Mappings(value = {
            @Mapping(target = "fileList", ignore = true)
    })
    ReplayRecord toEntity(ReplayRecordDto replayRecordDto);

    @Mappings(value = {
            @Mapping(target = "actionTime", source = "createdTime"),
            @Mapping(target = "fileList", ignore = true)
    })
    ReplayRecordVo toVo(ReplayRecord replayRecord);

    ReplayRecordSourceInfoVo toVo(ReplayRecordSourceDto replayRecordSourceDto);
}
