package com.vire.code.scenario.common.controller;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.common.entity.vo.MapSettingVO;
import com.vire.code.scenario.config.ResourceConfig;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.nio.charset.StandardCharsets;

@Api(tags = "地图设置")
@RestController
@RequestMapping("/mapSetting")
public class MapSettingController {

    @Autowired
    private ResourceConfig resourceConfig;

    /**
     * 地图设置文件
     */
    private static final String MAP_SETTING_FILE = "mapSetting.json";

    /**
     * 获取地图设置
     *
     * @return
     */
    @GetMapping("/info")
    public Result<MapSettingVO> getMapSetting() {
        String settingFile = resourceConfig.genLocalResourceDataFile(MAP_SETTING_FILE);
        if (FileUtil.exist(settingFile)) {
            return Result.success(JSON.parseObject(FileUtil.readString(new File(settingFile), StandardCharsets.UTF_8), MapSettingVO.class));
        } else {
            // 暂时返回null标识设置不存在
            return Result.success(null);
        }
    }

    /**
     * 保存地图设置
     *
     * @param mapSettingVO
     * @return
     */
    @PostMapping(value = "/save")
    public Result<?> save(@RequestBody @Validated MapSettingVO mapSettingVO) {
        String settingFile = resourceConfig.genLocalResourceDataFile(MAP_SETTING_FILE);
        FileUtil.mkParentDirs(settingFile);
        FileUtil.writeString(JSON.toJSONString(mapSettingVO), new File(settingFile), StandardCharsets.UTF_8);
        return Result.success();
    }

}
