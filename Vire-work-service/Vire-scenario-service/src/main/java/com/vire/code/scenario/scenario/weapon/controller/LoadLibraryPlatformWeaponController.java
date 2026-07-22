package com.vire.code.scenario.scenario.weapon.controller;


import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.weapon.entity.LoadPlatformWeapon;
import com.vire.code.scenario.scenario.weapon.rep.LoadPlatformWeaponRep;
import com.vire.code.scenario.scenario.weapon.req.FindLibraryLoadWeaponReq;
import com.vire.code.scenario.scenario.weapon.req.LibraryLoadPlatformWeaponReq;
import com.vire.code.scenario.scenario.weapon.service.ILoadLibraryPlatformWeaponService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 模型库，武器类型挂载
 */
@Slf4j
@RestController
@RequestMapping("library/platform/weapon")
@Api(tags = "模型库")
public class LoadLibraryPlatformWeaponController {


    //挂载
    @Autowired
    private ILoadLibraryPlatformWeaponService loadLibraryPlatformWeaponService;


    /**
     * 创建主武器
     *
     * @return 创建成功的挂载方案
     */
    @PostMapping("/load")
    @ApiOperation(value = "挂载方案，为平台类型挂载武器", notes = "为平台类型挂载武器")
    public Result loadWeapon(@RequestBody LibraryLoadPlatformWeaponReq req) {
        loadLibraryPlatformWeaponService.loadWeapon(req);
        return Result.success();
    }

    /**
     *
     * 模型库中查询武器类型已挂载的方案
     */
    @PostMapping("/findLibraryLoadWeapon")
    @ApiOperation(value = "模型库中查询武器类型已挂载的方案", notes = "模型库中查询武器类型已挂载的方案")
    public Result<LoadPlatformWeaponRep> findLibraryLoadWeapon(@RequestBody FindLibraryLoadWeaponReq req) {
        return Result.success(loadLibraryPlatformWeaponService.findLibraryLoadWeapon(req));
    }


}
