package com.vire.code.scenario.scenario.weapon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.form.PlatformAddComponentReq;
import com.vire.code.scenario.scenario.weapon.entity.LoadLibraryPlatformWeapon;
import com.vire.code.scenario.scenario.weapon.rep.LoadPlatformWeaponRep;
import com.vire.code.scenario.scenario.weapon.req.FindLibraryLoadWeaponReq;
import com.vire.code.scenario.scenario.weapon.req.LibraryLoadPlatformWeaponReq;

public interface ILoadLibraryPlatformWeaponService extends IService<LoadLibraryPlatformWeapon> {
    void loadWeapon(LibraryLoadPlatformWeaponReq req);

    LoadPlatformWeaponRep findLibraryLoadWeapon(FindLibraryLoadWeaponReq req);

     LoadLibraryPlatformWeapon getLatestOrderByLibraryIdAndPlatformType(String libraryId, String platformType);

    void updateDetailByScheme(PlatformAddComponentReq req);
}
