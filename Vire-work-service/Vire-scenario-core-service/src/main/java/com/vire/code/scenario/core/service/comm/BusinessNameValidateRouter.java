package com.vire.code.scenario.core.service.comm;

import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.enums.BusinessTypeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class BusinessNameValidateRouter {

    private final Map<BusinessTypeEnum,BusinessNameExistValidate> VALIDATE_MAP = new EnumMap<>(BusinessTypeEnum.class);

    @Autowired
    public BusinessNameValidateRouter(List<BusinessNameExistValidate> validateList) {
        for (BusinessNameExistValidate businessNameExistValidate : validateList) {
            VALIDATE_MAP.put(businessNameExistValidate.businessType(),businessNameExistValidate);
        }
    }

    public BusinessNameExistValidate getValidateService(BusinessTypeEnum businessTypeEnum) {
        BusinessNameExistValidate businessNameExistValidate = VALIDATE_MAP.get(businessTypeEnum);
        if (businessNameExistValidate == null) {
            throw new ServiceException("服务未找到");
        }
        return businessNameExistValidate;
    }
}
