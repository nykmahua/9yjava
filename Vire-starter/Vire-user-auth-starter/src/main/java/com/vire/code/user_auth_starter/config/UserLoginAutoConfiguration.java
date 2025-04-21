package com.vire.code.user_auth_starter.config;

import cn.hutool.core.collection.CollectionUtil;
import com.vire.code.base.entity.form.LicenseGenForm;
import com.vire.code.base.entity.form.SolutionVerifyForm;
import com.vire.code.base.entity.vo.UserInfoDto;
import com.vire.code.base.enums.ProductLimitEnum;
import com.vire.code.base.feign.LicenseFeign;
import com.vire.code.base.feign.entity.para.ExistPermissionReq;
import com.vire.code.entity.vo.Result;
import com.vire.code.enums.SystemErrorType;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.exception.ServiceException;
import com.vire.code.user_auth_starter.constants.CommonConstants;
import com.vire.code.user_auth_starter.service.AuthService;
import com.vire.code.user_auth_starter.utils.UserApplicationContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author liaojc
 * @date 2024/8/22 17:27
 */
@Configuration
@ConditionalOnProperty(value = "user.auth.enable", havingValue = "true", matchIfMissing = true)
public class UserLoginAutoConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(UserLoginAutoConfiguration.class);

    @Bean
    public UserApplicationContext context() {
        return new UserApplicationContext();
    }

    @Configuration
    public static class AuthServiceAutoConfig {

        /**
         * 产生一个默认的AuthService
         *
         * @return
         */
        @ConditionalOnMissingBean
        @Bean
        public AuthService authService() {
            return new DefaultAuthServiceImpl();
        }
    }

    private static class DefaultAuthServiceImpl implements AuthService {
        @Override
        public Result<Boolean> isValidUser(Long userId) {
            try {
                InnerUserFeign bean = UserApplicationContext.getBean(InnerUserFeign.class);
                return bean.isValidUser(userId);
            } catch (Exception e) {
                logger.error("校验用户异常", e);
                return Result.fail(SystemErrorType.SYSTEM_ERROR, "校验用户失败");
            }
        }

        @Override
        public UserInfoDto userInfo(Long userId) {
            InnerUserFeign bean = UserApplicationContext.getBean(InnerUserFeign.class);
            Result<UserInfoDto> result = bean.userInfo(userId);
            if (Objects.isNull(result) || result.isFail()) {
                throw new ServiceException("获取用户信息异常");
            }
            return result.getData();
        }

        @Override
        public boolean existPermissions(Long userId, List<String> permissionCodes) {
            try {
                InnerUserFeign bean = UserApplicationContext.getBean(InnerUserFeign.class);
                ExistPermissionReq req = new ExistPermissionReq();
                req.setUserId(userId);
                req.setPermissionCodes(permissionCodes);
                Result<Boolean> result = bean.existPermissions(req);
                if (Objects.isNull(result) || result.isFail()) {
                    return false;
                }
                return result.getData();
            } catch (Exception e) {
                logger.error("校验用户权限异常", e);
                return false;
            }
        }

        @Override
        public boolean containLicense(ProductLimitEnum productLimitEnum, List<Integer> permissive, List<Integer> prohibition) {
            try {
                LicenseFeign licenseFeign = UserApplicationContext.getBean(LicenseFeign.class);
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
                logger.error("License校验异常", e);
                return false;
            }
        }
    }

    @Configuration
    @Import(UserLoginAutoConfiguration.WebMvcConfig.class)
    public static class LoginInterceptorAuto {

    }

    /**
     * @author liaojc
     * @date 2024/8/22 17:28
     */
    public static class WebMvcConfig implements WebMvcConfigurer {
        @Autowired
        private AuthService authService;

        @Override
        public void addInterceptors(InterceptorRegistry registry) {
            registry.addInterceptor(new LoginInterceptor(authService))
                    .addPathPatterns("/**")
                    .excludePathPatterns(CommonConstants.EXCLUDE_URL);
        }
    }
}
