package com.vire.code.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.user.entity.model.User;
import com.vire.code.user.entity.response.UserInfoResp;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/23 9:05
 */
public interface UserMapper extends BaseMapper<User> {


    List<UserInfoResp> userList(@Param("keyword") String keyword);

}
