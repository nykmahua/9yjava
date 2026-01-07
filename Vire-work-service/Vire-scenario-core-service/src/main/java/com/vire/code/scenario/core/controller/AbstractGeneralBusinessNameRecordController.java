package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.common.general.GeneralBusinessNameForm;
import com.vire.code.scenario.core.enums.BusinessTypeEnum;
import com.vire.code.scenario.core.service.IGeneralBusinessNameRecordService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 生成业务名称记录表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-30 17:07:39
 */
public abstract class AbstractGeneralBusinessNameRecordController {

    protected final IGeneralBusinessNameRecordService generalBusinessNameRecordService;

    protected AbstractGeneralBusinessNameRecordController(IGeneralBusinessNameRecordService generalBusinessNameRecordService) {
        this.generalBusinessNameRecordService = generalBusinessNameRecordService;
    }

    @GetMapping("/general-name")
    @ApiOperation(value = "生成业务名称")
    public Result<String> generalName(GeneralBusinessNameForm generalBusinessNameForm) {
        initial(generalBusinessNameForm);
        return Result.success(generalBusinessNameRecordService.generalName(getBusinessTypeEnum(),generalBusinessNameForm));
    }

    protected abstract void initial(GeneralBusinessNameForm generalBusinessNameForm);

    protected abstract BusinessTypeEnum getBusinessTypeEnum();
}
