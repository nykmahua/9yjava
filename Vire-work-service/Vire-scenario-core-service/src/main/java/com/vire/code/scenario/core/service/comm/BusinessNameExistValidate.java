package com.vire.code.scenario.core.service.comm;

import com.vire.code.scenario.core.enums.BusinessTypeEnum;

/**
 * 业务名称校验接口
 */

public interface BusinessNameExistValidate {

    /**
     * 业务类型
     * @return 业务类型
     */
    BusinessTypeEnum businessType();

    /**
     * 校验是否存在
     * @param businessId 业务 ID
     * @param businessName 业务名称
     * @return 是否存在
     */
    boolean exists(Long businessId,String businessName);
}
