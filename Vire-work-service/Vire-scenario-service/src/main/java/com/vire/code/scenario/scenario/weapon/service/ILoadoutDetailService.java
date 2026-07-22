package com.vire.code.scenario.scenario.weapon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutDetail;

import java.util.List;

public interface ILoadoutDetailService  extends IService<LoadoutDetail> {
    void createLoadoutDetail(List<LoadoutDetail> dtos);

    void updateLoadoutDetail(LoadoutDetail dto);

    void deleteLoadoutDetail(String detailId);

    List<LoadoutDetail> findLoadoutDetail(LoadoutDetail dto);
}
