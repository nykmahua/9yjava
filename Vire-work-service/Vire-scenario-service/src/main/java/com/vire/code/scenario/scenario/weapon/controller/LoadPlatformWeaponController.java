package com.vire.code.scenario.scenario.weapon.controller;

import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.GetManagerCompntTypeListPara;
import com.vire.code.scenario.scenario.service.IPlatformService;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import com.vire.code.scenario.scenario.weapon.entity.LoadPlatformWeapon;
import com.vire.code.scenario.scenario.weapon.rep.LoadPlatformWeaponRep;
import com.vire.code.scenario.scenario.weapon.req.FindLoadDetailReq;
import com.vire.code.scenario.scenario.weapon.req.LoadPlatformWeaponReq;
import com.vire.code.scenario.scenario.weapon.service.ILoadPlatformWeaponService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 提供主武器controller
 */
@Slf4j
@RestController
@RequestMapping("/platform/weapon")
@Api(tags = "想定")
public class LoadPlatformWeaponController {


    @Autowired
    private ILoadPlatformWeaponService mainWeaponService;

    //平台服务
    @Autowired
    private IPlatformService platformService;

    // ==================== 主武器接口 ====================



    /**
     * 查询想定中的武器类型
     */
    @ApiOperation(value = "查询想定中的武器类型", notes = "查询想定中的武器类型")
    @PostMapping("/queryWeaponType")
    public Result<Object> queryWeaponType(@Valid @RequestBody GetManagerCompntTypeListPara para) {
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String res = ScenarioNativeUtil.getInstance().GetManagerCompntTypeList(nativeId, para.getPlatName());
        JSONObject parse = JSONObject.parse(res);
        Object o = parse.getJSONObject("data").get("weaponTypeList");
        return Result.success(o);
    }


    /**
     * 创建主武器
     *
     * @return 创建成功的挂载方案
     */
    @PostMapping("/load")
    @ApiOperation(value = "加载方案，为平台挂载武器", notes = "为平台挂载武器")
    public Result loadScenarioWeapon(@RequestBody LoadPlatformWeaponReq req, String scenarioEditId) {
        mainWeaponService.loadScenarioWeapon(req,scenarioEditId);
        return Result.success();
    }

//    /**
//     * 更新挂载方案
//     *
//     * @param dto      更新信息
//     * @return 更新后的挂载方案
//     */
//    @PostMapping("/update")
//    @ApiOperation(value = "更换加载方案", notes = "更新主武器挂载")
//    public Result updateMainWeapon(
//            @RequestBody  LoadPlatformWeapon dto) {
//        mainWeaponService.updateMainWeapon(dto);
//        return Result.success();
//    }

    /**
     * 删除挂载方案
     *
     * @param platformName 平台名称
     * @return 操作结果
     */
    @GetMapping("/delete")
    @ApiOperation(value = "根据平台名称和想定id删除该平台下的所有挂载点", notes = "删除主武器")
    public Result deleteMainWeapon (String platformName,String scenarioId) {
        mainWeaponService.deleteMainWeapon(platformName,scenarioId);
        return Result.success();
    }

    /**
     * 查询挂载方案
     *
     * @return 操作结果
     */
    @PostMapping("/query")
    @ApiOperation(value = "查询当前平台下的挂载信息", notes = "查询当前平台下的挂载信息")
    public Result<LoadPlatformWeaponRep> findLoadDetail(@RequestBody FindLoadDetailReq req) {
        return Result.success(mainWeaponService.findLoadDetail(req));
    }
}
