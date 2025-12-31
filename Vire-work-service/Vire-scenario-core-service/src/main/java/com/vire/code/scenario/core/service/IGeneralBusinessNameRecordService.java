package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.common.general.GeneralBusinessNameForm;
import com.vire.code.scenario.core.entity.model.scenario.GeneralBusinessNameRecord;
import com.vire.code.scenario.core.enums.BusinessTypeEnum;

/**
 * <p>
 * 生成业务名称记录表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-30 17:07:39
 */
public interface IGeneralBusinessNameRecordService extends IService<GeneralBusinessNameRecord> {

    /**
     * 生成名称
     * @param businessTypeEnum 业务枚举
     * @param generalBusinessNameForm 数据
     * @return 业务名称
     */
    String generalName(BusinessTypeEnum businessTypeEnum,GeneralBusinessNameForm generalBusinessNameForm);
}