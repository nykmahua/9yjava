package com.vire.code.scenario.scenario.weapon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutScheme;

import java.util.List;

public interface ILoadoutWeaponSchemeService extends IService<LoadoutScheme> {
    void createLoadoutScheme( LoadoutScheme dto);

    void updateLoadoutScheme(LoadoutScheme dto);

    void deleteLoadoutScheme(String schemeId);

    List<LoadoutScheme> findScheme(LoadoutScheme dto);
}
