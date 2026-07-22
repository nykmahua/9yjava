package com.vire.code.scenario.scenario.weapon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.weapon.entity.LoadPlatformWeapon;
import com.vire.code.scenario.scenario.weapon.rep.LoadPlatformWeaponRep;
import com.vire.code.scenario.scenario.weapon.req.FindLoadDetailReq;
import com.vire.code.scenario.scenario.weapon.req.LoadPlatformWeaponReq;

public interface ILoadPlatformWeaponService extends IService<LoadPlatformWeapon> {
    void loadScenarioWeapon(LoadPlatformWeaponReq req, String scenarioEditId);

//    void updateMainWeapon(LoadPlatformWeapon dto,String scenarioEditId);

    void deleteMainWeapon(String platformName,String scenarioId);

    LoadPlatformWeaponRep findLoadDetail(FindLoadDetailReq req);
}
