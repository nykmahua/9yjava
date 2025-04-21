package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleVo;
import com.vire.code.scenario.module.service.IRecentAccessModuleService;
import com.vire.code.base.utils.LoginUtil;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/28 18:29
 */
@RestController
@RequestMapping("/recent")
//@Api(tags = "最近访问记录", value = "最近访问记录", hidden = true)
@ApiIgnore
public class RecentAccessModuleController {
    @Autowired
    private IRecentAccessModuleService recentAccessModuleService;

    @ApiOperation(value = "获取当前用户的想定最近访问记录")
    @PostMapping("/list")
    public Result<List<ParaModuleVo>> selectRecentList() {
        List<ParaModuleVo> data = recentAccessModuleService.selectRecentList(LoginUtil.currentUserId());
        return Result.success(data);
    }

    @ApiOperation(value = "清除最近记录")
    @DeleteMapping("/clear")
    public Result<?> clearRecentAccess() {
        recentAccessModuleService.clearRecentAccess(LoginUtil.currentUserId());
        return Result.success("清除最近记录成功");
    }

}
