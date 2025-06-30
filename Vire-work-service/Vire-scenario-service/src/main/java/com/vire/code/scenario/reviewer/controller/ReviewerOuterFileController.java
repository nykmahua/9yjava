package com.vire.code.scenario.reviewer.controller;

import com.vire.code.base.entity.vo.PageResult;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.reviewer.entity.form.ReviewerOuterFileAddForm;
import com.vire.code.scenario.reviewer.entity.form.ReviewerSearchForm;
import com.vire.code.scenario.reviewer.entity.model.ReviewerOuterFile;
import com.vire.code.scenario.reviewer.enums.ReviewerOuterFileType;
import com.vire.code.scenario.reviewer.service.ReviewerOuterFileService;
import com.vire.code.scenario.reviewer.ws.ReviewerOuterFileWs;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "外场数据文件")
@RequestMapping("/reviewerOuterFile")
@RestController
public class ReviewerOuterFileController {

    @Autowired
    private ReviewerOuterFileService reviewerOuterFileService;

    @ApiOperation(value = "添加外场数据文件")
    @PostMapping(value = "/add")
    public Result<?> addData(@Validated ReviewerOuterFileAddForm addForm) {
        addForm.setFileType(ReviewerOuterFileType.AIR_TRACK_RADAR.name());
        reviewerOuterFileService.addReviewerOuterFile(addForm);
        return Result.success();
    }

    @ApiOperation(value = "列表")
    @PostMapping("/list")
    public Result<PageResult<ReviewerOuterFile>> list(@RequestBody ReviewerSearchForm searchForm) {
        PageResult<ReviewerOuterFile> reviewerOuterFilePageResult = reviewerOuterFileService.selectList(searchForm);
        return Result.success(reviewerOuterFilePageResult);
    }

    @ApiOperation(value = "删除")
    @DeleteMapping("/del")
    public Result<?> del(@RequestParam("id") Long id) {
        reviewerOuterFileService.delete(id);
        return Result.success();
    }

    @ApiOperation(value = "倍速")
    @GetMapping("/setRate")
    public Result<?> setRate(@RequestParam String randomPageId, @RequestParam double rate) {
        ReviewerOuterFileWs.setRate(randomPageId, rate);
        return Result.success();
    }

}
