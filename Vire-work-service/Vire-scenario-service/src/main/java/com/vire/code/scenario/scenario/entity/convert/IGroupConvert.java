package com.vire.code.scenario.scenario.entity.convert;

import com.vire.code.scenario.scenario.entity.form.GroupAddForm;
import com.vire.code.scenario.scenario.entity.model.Group;
import com.vire.code.scenario.scenario.entity.vo.GroupListInfoVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/28 17:40
 */
@Mapper(componentModel = "spring")
public interface IGroupConvert {

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "createTime", ignore = true),
            @Mapping(target = "updateTime", ignore = true),
            @Mapping(target = "createBy", source = "userId"),
            @Mapping(target = "updateBy", source = "userId"),
            @Mapping(target = "isDelete", ignore = true)
    })
    Group addToEntity(GroupAddForm add, Long userId);

    @Mappings(value = {
            @Mapping(target = "count", ignore = true),
            @Mapping(target = "userId", source = "createBy")
    })
    GroupListInfoVo entityToListInfo(Group group);

    List<GroupListInfoVo> entityToListInfoList(List<Group> groups);
}
