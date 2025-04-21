package com.vire.code.scenario.common.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.common.entity.form.GitBranchQueryForm;
import com.vire.code.scenario.module.service.VcsService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2025/3/17 16:29
 */
@RestController
@RequestMapping("/git")
public class GitController {

    @Autowired
    private VcsService vcsService;

    @ApiOperation(value = "远程分支列表")
    @PostMapping("/branchList")
    public Result<List<String>> branchList(@RequestBody @Validated GitBranchQueryForm queryForm) {
        return Result.success(vcsService.getRemoteRepositoryBranch(queryForm.getRemoteUri(), queryForm.getAccessToken()));
    }

}
