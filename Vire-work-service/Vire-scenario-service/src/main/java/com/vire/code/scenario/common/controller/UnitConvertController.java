package com.vire.code.scenario.common.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.common.entity.form.BatchConvertOneTypePara;
import com.vire.code.scenario.common.utils.UnitUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2025/1/6 15:13
 */
@Api(tags = "单位转换")
@RestController
@RequestMapping("/unitConvert")
public class UnitConvertController {

    @ApiOperation("批量单位转换")
    @PostMapping("/batchConvertOneType")
    public Result<Map<String, String>> batchConvertOneType(@Validated @RequestBody BatchConvertOneTypePara para) {
        List<String> tgtUnitList = para.getTgtUnitList();
        Map<String, String> data = new HashMap<>();
        for (String unit : tgtUnitList) {
            try {
                String s = UnitUtil.unitConvert(para.getSrcUnitValue(), unit, para.getUnitType());
                data.put(unit, s);
            } catch (Exception e) {
                data.put(unit, "0 " + unit);
            }
        }
        return Result.success(data);
    }

    @ApiOperation("获取类型下所有单位")
    @GetMapping("/getUnitOptsOfType")
    public Result<List<String>> getUnitOptsOfType(@RequestParam String unitType) {
        List<String> list = UnitUtil.getUnitOptsOfType(unitType);
        return Result.success(list);
    }

    @ApiOperation("获取所有单位类型")
    @GetMapping("/getUnitTypeOpts")
    public Result<List<String>> getUnitTypeOpts() {
        List<String> list = UnitUtil.getUnitTypeOpts();
        return Result.success(list);
    }

}
