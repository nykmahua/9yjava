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
        Long id = null;
        try {
            id = shortcutLocationService.save(dto);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail(false);
        }
        return Result.success(id);
    }

    @ApiOperation(value = "修改快捷位置")
    @PostMapping(value = "/update")
    public Result<Boolean> update(@RequestBody ShortcutLocationDTO dto) {
        try {
            shortcutLocationService.update(dto);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail(false);
        }
        return Result.success(true);
    }

    @ApiOperation(value = "删除快捷位置")
    @GetMapping(value = "/delete")
    public Result<Boolean> delete(@RequestParam("id") Long id) {
        try {
            shortcutLocationService.delete(id);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail(false);
        }
        return Result.success(true);
    }

    @ApiOperation(value = "查询快捷位置")
    @GetMapping(value = "/list")
    public Result<List<ShortcutLocationDTO>> list() {
        return Result.success(shortcutLocationService.list());
    }




}
