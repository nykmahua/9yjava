package com.vire.code.base.utils;

import cn.hutool.core.collection.CollectionUtil;
import com.vire.code.exception.ServiceException;
import org.hibernate.validator.HibernateValidator;
import org.hibernate.validator.HibernateValidatorFactory;
import org.hibernate.validator.internal.engine.validationcontext.ValidationContextBuilder;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.Set;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 19:26
 */
public class ValidationUtil {

    private static final Validator validator;

    static {
        validator = Validation.byProvider(HibernateValidator.class)
                .configure()
                .failFast(true)
                .messageInterpolator(new ParameterMessageInterpolator())
                .buildValidatorFactory().getValidator();
    }

    public static Validator getValidator() {
        return validator;
    }

    public static void check(Object object) {
        Validator validator = ValidationUtil.getValidator();
        Set<ConstraintViolation<Object>> validate = validator.validate(object);
        if (CollectionUtil.isNotEmpty(validate)) {
            ConstraintViolation<Object> one = validate.iterator().next();
            String errorMessage = one.getMessage();
            throw new ServiceException(errorMessage);
        }
    }
}
