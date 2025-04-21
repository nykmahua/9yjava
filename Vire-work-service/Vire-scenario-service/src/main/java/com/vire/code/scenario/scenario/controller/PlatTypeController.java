package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.EditPlatformTypePara;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author limeijin@vire.cn
 * @since 2025/1/14 15:14
 */
@RestController
@Api(tags = "平台类型", value = "平台类型")
@RequestMapping("/platType")
public class PlatTypeController {
    /**
     * 修改平台类型参数
     */
    @ApiOperation(value = "修改平台类型参数", notes = "修改平台类型参数")
    @PostMapping("/editPlatformType")
    public Result<String> editPlatformType(@Validated @RequestBody EditPlatformTypePara para) {
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String res = ScenarioNativeUtil.getInstance().EditPlatformType(nativeId, para.getPlatTypeName(), para.getParaName(), para.getParaValue());
        LibResultUtil.validate(res);
        return Result.success("成功");
    }


}
