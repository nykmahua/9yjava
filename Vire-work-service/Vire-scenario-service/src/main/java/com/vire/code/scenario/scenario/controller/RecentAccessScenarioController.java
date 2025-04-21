package com.vire.code.scenario.scenario.controller;

import com.vire.code.scenario.scenario.entity.vo.RecentAccessScenarioListInfo;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.service.IRecentAccessScenarioService;
import com.vire.code.base.utils.LoginUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/28 18:29
 */
@RestController
@RequestMapping("/scenario/recent")
@Api(tags = "最近访问想定文件", value = "最近访问想定文件")
public class RecentAccessScenarioController {
    @Autowired
    private IRecentAccessScenarioService recentAccessScenarioService;

    @ApiOperation(value = "获取当前用户的想定最近访问记录")
    @PostMapping("/list")
    public Result<List<RecentAccessScenarioListInfo>> selectRecentList() {
        List<RecentAccessScenarioListInfo> data = recentAccessScenarioService.selectRecentList(LoginUtil.currentUserId());
        return Result.success(data);
    }

    @ApiOperation(value = "清除最近记录")
    @DeleteMapping("/clear")
    public Result<?> clearRecentAccess() {
        recentAccessScenarioService.clearRecentAccess(LoginUtil.currentUserId());
        return Result.success("清除最近记录成功");
    }

}
