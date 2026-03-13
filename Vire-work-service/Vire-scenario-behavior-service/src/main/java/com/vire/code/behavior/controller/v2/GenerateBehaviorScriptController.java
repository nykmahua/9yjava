package com.vire.code.behavior.controller.v2;

import com.vire.code.behavior.service.v2.IGenerateBehaviorScriptService;
import com.vire.code.entity.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * <p>
 * 生成脚本服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-12 16:35
 */
@RestController
@Api(tags = "生成脚本服务", value = "生成脚本服务")
@RequestMapping("/behavior-script")
@Validated
public class GenerateBehaviorScriptController {

    @Resource
    private IGenerateBehaviorScriptService generateBehaviorScriptService;

    @GetMapping("preview")
    @ApiOperation(value = "预览脚本")
    public Result<String> previewScript(@RequestParam(value = "behaviorId") Long behaviorId) {
        return Result.success(generateBehaviorScriptService.previewScript(behaviorId));
    }
}
