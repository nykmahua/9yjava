package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.ScenarioHistoryEditRequest;
import com.vire.code.scenario.scenario.entity.form.ScriptFunctionLibrarySearchRequest;
import com.vire.code.scenario.scenario.entity.vo.ScriptFunctionLibraryVO;
import com.vire.code.scenario.scenario.service.IScenarioHistoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 脚本函数库服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-08 09:14:32
 */
@RestController
@Api(tags = "想定历史服务", value = "想定历史服务")
@RequestMapping("/scenario-history")
@Validated
public class ScenarioHistoryController {

    @Resource
    private IScenarioHistoryService scenarioHistoryService;

}
