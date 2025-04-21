package com.vire.code.base.feign;

import com.vire.code.base.config.FeignInterceptor;
import com.vire.code.base.entity.form.LicenseGenForm;
import com.vire.code.base.entity.form.SolutionVerifyForm;
import com.vire.code.entity.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author liaojc
 * @date 2024/8/23 10:34
 */
@FeignClient(value = "license-service",
        contextId = "licenseFeign",
        configuration = FeignInterceptor.class)
public interface LicenseFeign {

//    default Result<?> verifyLicense() {
//        return Result.success();
//    }
//
//    default Result<LicenseGenForm> getLicenseInfo() {
//        LicenseGenForm form = new LicenseGenForm();
//        form.setUserLimit(0);
//        form.setDateLimit(0);
//        form.setProductLimit(0);
//        form.setVersion(1);
//        form.setDeployEnv(0);
//        // 设定为最后一天
//        form.setExpireDate("2099-12-31");
//        return Result.success(form);
//    }

    @GetMapping("/license/verifyLicense")
    Result<?> verifyLicense();

    @GetMapping("/license/getLicense")
    Result<LicenseGenForm> getLicenseInfo();

    @PostMapping("/verifySolution")
    Result<Boolean> verifySolution(@RequestBody @Validated SolutionVerifyForm form);
}
