package com.vire.code.behavior.controller.v2;

import com.vire.code.base.entity.WSFScript;
import com.vire.code.behavior.service.v2.IGenerateBehaviorScriptService;
import com.vire.code.entity.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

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

    @GetMapping("/preview-behavior")
    @ApiOperation(value = "预览行为库脚本")
    public Result<List<WSFScript>> previewScript(@RequestParam(value = "behaviorId") Long behaviorId) {
        return Result.success(generateBehaviorScriptService.previewScript(behaviorId));
    }

    @GetMapping("/preview-node")
    @ApiOperation(value = "预览节点脚本")
    public Result<WSFScript> previewNodeScript(@RequestParam(value = "nodeId") Long nodeId) {
        return Result.success(generateBehaviorScriptService.previewNodeScript(nodeId));
    }


    @PostMapping("/download-behavior")
    @ApiOperation(value = "下载")
    public void downloadBehavior(@RequestParam(value = "behaviorId") Long behaviorId, HttpServletResponse response) throws Exception{
        generateBehaviorScriptService.downloadBehavior(behaviorId,response);
    }
}
