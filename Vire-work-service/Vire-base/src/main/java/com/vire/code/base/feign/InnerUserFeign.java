package com.vire.code.base.feign;

import com.vire.code.base.config.FeignInterceptor;
import com.vire.code.base.entity.form.CurrentPasswordVerifyForm;
import com.vire.code.base.entity.vo.UserInfoDto;
import com.vire.code.base.feign.entity.para.ExistPermissionReq;
import com.vire.code.entity.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @author liaojc
 * @date 2024/8/23 10:34
 */
@FeignClient(value = "user-service",
        contextId = "innerUserFeign",
        configuration = FeignInterceptor.class)
public interface InnerUserFeign {

    @PostMapping("/userInfo/verifyCurrentPassword")
    Result<Boolean> verifyCurrentPassword(@RequestBody CurrentPasswordVerifyForm form);

    @GetMapping("/api/userInfo/isValidUser")
    Result<Boolean> isValidUser(@RequestParam("userId") Long userId);

    @PostMapping("/api/userInfo/existPermissions")
    Result<Boolean> existPermissions(@RequestBody ExistPermissionReq req);

    @GetMapping("/api/userInfo/userInfo")
    Result<UserInfoDto> userInfo(@RequestParam("userId") Long userId);

    @PostMapping("/api/userInfo/userNameMap")
    Result<Map<Long, String>> userNameMap(@RequestBody List<Long> userIds);

}
