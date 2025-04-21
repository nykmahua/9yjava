package com.vire.code.user.config;

import com.vire.code.base.constants.AuthErrorType;
import com.vire.code.base.entity.form.SolutionVerifyForm;
import com.vire.code.base.entity.vo.UserInfoDto;
import com.vire.code.base.enums.ProductLimitEnum;
import com.vire.code.base.feign.LicenseFeign;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.user.service.PermissionCacheService;
import com.vire.code.user.service.UserInfoService;
import com.vire.code.user_auth_starter.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author liaojc
 * @date 2024/8/26 16:20
 */
@Component
@Slf4j
public class AuthServiceConfig implements AuthService {

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private PermissionCacheService permissionCacheService;

    @Autowired
    private LicenseFeign licenseFeign;

    @Override
    public Result<Boolean> isValidUser(Long userId) {
        try {
            boolean result = userInfoService.isValidUser(userId);
            return Result.success(result);
        } catch (ServiceException se) {
            return Result.fail(se.getErrorType().getCode(), se.getMessage());
        } catch (Exception e) {
            return Result.fail(AuthErrorType.USER_INVALID, "校验用户异常");
        }
    }

    @Override
    public UserInfoDto userInfo(Long userId) {
        return userInfoService.userInfoInner(userId);
    }

    @Override
    public boolean existPermissions(Long userId, List<String> permissionCodes) {
        return permissionCacheService.isContainAllPermissions(userId, permissionCodes);
    }

    @Override
    public boolean containLicense(ProductLimitEnum productLimitEnum, List<Integer> permissive, List<Integer> prohibition) {
        try {
            SolutionVerifyForm solutionVerifyForm = new SolutionVerifyForm();
            solutionVerifyForm.setProhibition(prohibition);
            solutionVerifyForm.setPermissive(permissive);
            solutionVerifyForm.setProductLimit(productLimitEnum.getNum());
            Result<Boolean> booleanResult = licenseFeign.verifySolution(solutionVerifyForm);
            if (Objects.isNull(booleanResult) || booleanResult.isFail()) {
                return false;
            }
            return booleanResult.getData();
        } catch (Exception e) {
            log.error("获取license服务异常, {}", e.getMessage());
            return false;
        }
    }
}
