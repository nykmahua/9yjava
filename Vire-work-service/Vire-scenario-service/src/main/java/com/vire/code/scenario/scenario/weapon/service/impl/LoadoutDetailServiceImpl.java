package com.vire.code.scenario.scenario.weapon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutDetail;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutScheme;
import com.vire.code.scenario.scenario.weapon.mapper.LoadoutDetailMapper;
import com.vire.code.scenario.scenario.weapon.service.ILoadoutDetailService;
import com.vire.code.scenario.scenario.weapon.service.ILoadoutWeaponSchemeService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LoadoutDetailServiceImpl extends ServiceImpl<LoadoutDetailMapper, LoadoutDetail> implements ILoadoutDetailService {

    @Autowired
    private ILoadoutDetailService iLoadoutDetailService;

    @Autowired
    private ILoadoutWeaponSchemeService loadoutWeaponSchemeService;

    @Override
    public void createLoadoutDetail(List<LoadoutDetail> dtos) {
        //同编号更新，不同编号覆盖
        for (LoadoutDetail dto : dtos) {
            this.updateLoadoutDetail(dto);
        }

    }

    @Override
    public void updateLoadoutDetail(LoadoutDetail dto) {
        //需要判断是否会超过最大的挂载点
        LoadoutScheme loadoutScheme = loadoutWeaponSchemeService.getById(dto.getSchemeId());
        if(loadoutScheme==null){
            throw new ServiceException("找不到当前需要挂载点的方案");
        }

        //查询方案表，查看当前的最大挂载点数
        String maxLoadNum = loadoutScheme.getMaxLoadNum();

        //查询挂载点表，查询当前的挂载点信息
        LambdaQueryWrapper<LoadoutDetail> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(LoadoutDetail::getSchemeId,dto.getSchemeId())
                        .orderByDesc(LoadoutDetail::getStationNo);
        List<LoadoutDetail> list = iLoadoutDetailService.list(queryWrapper);
        int size = list.size();
        //拿现在的挂载点和表里的挂载点进行过滤，进行条件判断
        //size是 1- size的编号，如果在这个编号内进行更新，在这个编号外进行新增
        Integer stationNo = dto.getStationNo();
        if(stationNo == null){
            throw new ServiceException("未设置挂载点编号");
        }

        //todo  修改判断if(!StringUtils.isEmpty(maxLoadNum) && Integer.parseInt(maxLoadNum) >= size + 1 && stationNo == size +1){
        if(!StringUtils.isEmpty(maxLoadNum) && Integer.parseInt(maxLoadNum) >= size + 1 ){
            //新增挂载点
            dto.setCreateTime(new Date());
            iLoadoutDetailService.save(dto);
        } else if(stationNo < size ){
            iLoadoutDetailService.updateById(dto);
        }else {
            throw new ServiceException("挂载点设置错误");
        }

    }

    @Override
    public void deleteLoadoutDetail(String detailId) {
        List<String> ids = Arrays.stream(detailId.split(",")).collect(Collectors.toList());
        this.removeByIds(ids);
    }

    @Override
    public List<LoadoutDetail> findLoadoutDetail(LoadoutDetail dto) {
        LambdaQueryWrapper<LoadoutDetail> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq( dto.getStationNo() != null ,LoadoutDetail::getStationNo, dto.getStationNo())
                .like(!StringUtils.isEmpty(dto.getDescription()),LoadoutDetail::getDescription, dto.getDescription())
                .eq(dto.getId() != null,LoadoutDetail::getId, dto.getId());
        return this.list(queryWrapper);
    }
}
