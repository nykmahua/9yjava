package com.vire.code.scenario.scenario.controller;

import com.vire.code.base.utils.LoginUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.consts.Constants;
import com.vire.code.scenario.scenario.entity.vo.ScenarioVo;
import com.vire.code.scenario.scenario.service.IScenarioService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 案例库
 * </p>
 *
 * @author vire
 * @date 2024-06-13 18:07:46
 */
@RestController
@Api(tags = "案例库", value = "案例库")
@RequestMapping("/case")
public class CaseController {

    @Autowired
    private IScenarioService scenarioService;

    /**
     * 通过文件新增案例
     */
    @ApiOperation(value = "通过文件新增案例", notes = "通过文件新增案例")
    @PostMapping("/addCaseByFile")
    public Result<ScenarioVo> addByFile(@RequestParam Long groupId,
                                        MultipartFile file,
                                        @RequestParam(required = false, defaultValue = "txt") String type) throws IOException {
        if (Objects.isNull(file)) {
            throw new ServiceException("文件不能为空");
        }
        ScenarioVo result = scenarioService.addByFile(groupId, "", file, Constants.IS_CASE_YES, type);
        return Result.success(result);
    }

    /**
     * 删除案例库
     */
    @ApiOperation(value = "根据ID删除案例库", notes = "根据ID删除案例库")
    @ApiImplicitParam(required = true, name = "ids", value = "主键数组", dataType = "Long")
    @PostMapping("/delete")
    public Result<Boolean> deleteByIds(@RequestBody List<Long> ids) {
        Boolean result = scenarioService.deleteByIds(ids, LoginUtil.currentUserId(), false);
        return Result.success(result);
    }
}
