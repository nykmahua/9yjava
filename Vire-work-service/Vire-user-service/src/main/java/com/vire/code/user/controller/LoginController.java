package com.vire.code.user.controller;

import com.vire.code.base.utils.LoginUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.interceptor.UserInterceptor;
import com.vire.code.user.entity.req.LoginRequest;
import com.vire.code.user.entity.response.UserLoginInfoResp;
import com.vire.code.user.service.LoginService;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * @author liaojc
 * @date 2024/8/23 8:47
 */
@RestController
@RequestMapping("/login")
@Api(tags = "用户登录", value = "用户登录")
public class LoginController {

    @Autowired
    private LoginService loginService;

    @PostMapping("/login")
    @NoLogin
    @ApiOperation(value = "用户登录")
    public Result<UserLoginInfoResp> login(@RequestBody @Validated LoginRequest request) {
        UserLoginInfoResp login = loginService.login(request);
        return Result.success(login);
    }

    @PostMapping("/logout")
    @ApiOperation(value = "用户退出登录")
    public Result logout(HttpServletRequest request) {
        String token = request.getHeader(UserInterceptor.X_CLIENT_TOKEN);
        loginService.logout(LoginUtil.currentUserId(), token);
        return Result.success("成功");
    }

    /**
     * 用户网关验证token是否正常
     *
     * @param token
     * @return
     */
    @ApiOperation(value = "验证授权码是否正常")
    @GetMapping(value = "/verify-token")
    @NoLogin
    public Result<Long> verifyToken(@RequestHeader(UserInterceptor.X_CLIENT_TOKEN) String token) {
        return Result.success(loginService.verifyToken(token));
    }

}
