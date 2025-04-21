package com.vire.code.user_auth_starter.service;

import com.vire.code.base.entity.vo.UserInfoDto;
import com.vire.code.base.enums.ProductLimitEnum;
import com.vire.code.entity.vo.Result;

import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/26 16:18
 */
public interface AuthService {

    Result<Boolean> isValidUser(Long userId);

    UserInfoDto userInfo(Long userId);

    boolean existPermissions(Long userId, List<String> permissionCodes);

    boolean containLicense(ProductLimitEnum productLimit, List<Integer> permissive, List<Integer> prohibition);

}
