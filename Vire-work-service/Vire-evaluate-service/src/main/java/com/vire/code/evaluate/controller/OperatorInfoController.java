package com.vire.code.evaluate.controller;

import com.vire.code.evaluate.entity.form.OperatorInfoModifyForm;
import com.vire.code.evaluate.entity.model.OperatorInfo;
import com.vire.code.evaluate.entity.vo.OperatorInfoVo;
import com.vire.code.evaluate.entity.form.OperatorInfoAddForm;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.service.IOperatorInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 算子信息 前端控制器
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:47
 */
@RestController
@Api(tags = "算子信息管理接口", value = "算子信息管理接口")
@RequestMapping("/operator-info")
public class OperatorInfoController {
    @Autowired
    private IOperatorInfoService operatorService;

    @GetMapping("/getAll")
    @ApiOperation("根据名称搜索算子")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "key", value = "搜索关键字")
    })
    public Result<List<OperatorInfoVo>> getAll(@RequestParam(required = false) String key) {
        List<OperatorInfoVo> list = operatorService.getAll(key);
        return Result.success(list);
    }

    @PostMapping("/add")
    @ApiOperation("新增算子")
    public Result<OperatorInfo> add(@Valid @RequestBody OperatorInfoAddForm para) {
        OperatorInfo operator = operatorService.addOperator(para);
        return Result.success(operator);
    }

    @PutMapping("/{id}")
    @ApiOperation("修改算子")
    public Result<?> modify(@PathVariable int id, @Valid @RequestBody OperatorInfoModifyForm para) {
        operatorService.modifyOperator(id, para);
        return Result.success();
    }

    @PostMapping("/deleteById/{id}")
    @ApiOperation("根据id删除算子")
    public Result<?> deleteById(@PathVariable Integer id) {
        operatorService.deleteOperatorById(id);
        return Result.success();
    }

}
