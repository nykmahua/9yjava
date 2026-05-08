package com.vire.code.user.entity.convert;

import com.vire.code.user.constants.CommonConstants;
import com.vire.code.user.entity.model.User;
import com.vire.code.user.entity.model.UserOperLog;
import com.vire.code.user.entity.req.UserAddReq;
import com.vire.code.user.entity.req.UserOperLogAddReq;
import com.vire.code.user.entity.req.UserRegisterReq;
import com.vire.code.user.entity.response.UserOperLogResp;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/27 17:40
 */
@Mapper(componentModel = "spring")
public interface UserConvert {

    UserConvert INSTANCE = Mappers.getMapper(UserConvert.class);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "userId", ignore = true),
            @Mapping(target = "logTime", ignore = true),
    })
    UserOperLog toEntity(UserOperLogAddReq req);

    List<UserOperLogResp> toResp(List<UserOperLog> logs);

    @Mappings(value = {
            @Mapping(target = "showName", source = "userName"),
            @Mapping(target = "initPassword", source = "password"),
            @Mapping(target = "gender", ignore = true),
            @Mapping(target = "birthDate", ignore = true),
            @Mapping(target = "phoneNumber", ignore = true),
            @Mapping(target = "email", ignore = true),
            @Mapping(target = "remark", ignore = true),
            @Mapping(target = "roleId", ignore = true),
    })
    UserAddReq registerToUserAddReq(UserRegisterReq req);
}
