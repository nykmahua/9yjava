package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.dto.ShortcutLocationDTO;
import com.vire.code.scenario.scenario.service.IShortcutLocationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Api(tags = "快捷位置", value = "快捷位置功能")
@RequestMapping("/shortcutLocation")
@Slf4j
public class ShortcutLocationController {

    @Autowired
    private IShortcutLocationService shortcutLocationService;

    @ApiOperation(value = "新增快捷位置")
    @PostMapping(value = "/save")
    public Result<Long> save(@RequestBody ShortcutLocationDTO dto) {
        Long id = shortcutLocationService.save(dto);
        return Result.success(id);
    }

    @ApiOperation(value = "修改快捷位置")
    @PostMapping(value = "/update")
    public Result update(@RequestBody ShortcutLocationDTO dto) {
        shortcutLocationService.update(dto);
        return Result.success();
    }

    @ApiOperation(value = "删除快捷位置")
    @GetMapping(value = "/delete")
    public Result delete(@RequestParam("id") Long id) {
        shortcutLocationService.delete(id);
        return Result.success();
    }

    @ApiOperation(value = "查询快捷位置")
    @GetMapping(value = "/list")
    public Result<List<ShortcutLocationDTO>> list() {
        return Result.success(shortcutLocationService.list());
    }

}
