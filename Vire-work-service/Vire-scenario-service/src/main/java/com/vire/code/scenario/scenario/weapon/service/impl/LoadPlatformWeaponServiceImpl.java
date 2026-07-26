package com.vire.code.scenario.scenario.weapon.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import com.vire.code.scenario.scenario.weapon.entity.*;
import com.vire.code.scenario.scenario.weapon.mapper.LoadPlatformWeaponMapper;
import com.vire.code.scenario.scenario.weapon.rep.LoadPlatformWeaponRep;
import com.vire.code.scenario.scenario.weapon.req.FindLoadDetailReq;
import com.vire.code.scenario.scenario.weapon.req.LoadPlatformWeaponReq;
import com.vire.code.scenario.scenario.weapon.req.LoadoutDetailReq;
import com.vire.code.scenario.scenario.weapon.req.LoadoutSchemeReq;
import com.vire.code.scenario.scenario.weapon.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LoadPlatformWeaponServiceImpl extends ServiceImpl<LoadPlatformWeaponMapper, LoadPlatformWeapon> implements ILoadPlatformWeaponService {


    @Autowired
    private ILoadoutWeaponSchemeService loadoutWeaponSchemeService;

    @Autowired
    private ILoadoutSchemeSnapService loadoutSchemeSnapService;

    @Autowired
    private ILoadoutDetailService loadoutDetailService;

    @Autowired
    private ILoadoutDetailSnapService loadoutDetailSnapService;

    @Autowired
    private ILoadPlatformWeaponService iLoadPlatformWeaponService;

    @Autowired
    private ILoadLibraryPlatformWeaponService loadLibraryPlatformWeaponService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void loadScenarioWeapon(LoadPlatformWeaponReq req, String scenarioEditId) {

        //参数判断
        if(StringUtils.isEmpty(req.getScenarioId())
                ||StringUtils.isEmpty(req.getPlatformName())){
            throw new ServiceException("指定的想定id或平台名称找不到");
        }

        LoadoutSchemeReq loadoutScheme = req.getLoadoutScheme();

        if(loadoutScheme != null){ // 挂载在武器实体上

            //1.条件检查
            String maxLoadNum = loadoutScheme.getMaxLoadNum();
            List<LoadoutDetailReq> loads = loadoutScheme.getLoadoutDetails();
            if(StringUtils.isEmpty(maxLoadNum) || Integer.parseInt(maxLoadNum) < loads.size()){
                throw new ServiceException("挂载点数量为空，或挂载点数大于设置的最大挂载点数");
            }
            //编号检测
            Set<Integer> loadsStationNos = loads.stream().map(LoadoutDetailReq::getStationNo).collect(Collectors.toSet());
            //检查是否存在重复
            if(loadsStationNos.size() != loads.size()){
                throw new ServiceException("传的loadoutScheme 方案中挂载点 编号存在重复");
            }

            //2.存方案快照表
            LoadoutSchemeSnap loadoutSchemeSnap = new LoadoutSchemeSnap();
            BeanUtils.copyProperties(loadoutScheme, loadoutSchemeSnap);
            loadoutSchemeSnap.setCreateTime(new Date());
            loadoutSchemeSnap.setUpdateTime(new Date());
            loadoutSchemeSnap.setLoadNum(loadsStationNos.size());

            loadoutSchemeSnapService.save(loadoutSchemeSnap);

            //3.存挂载点快照表
            List<LoadoutDetailSnap> loadoutDetailSnaps = new ArrayList<>();
            for (LoadoutDetailReq load : loads) {
                if(StringUtils.isEmpty(load.getWeaponName()) ||StringUtils.isEmpty(load.getWeaponType()) ){
                    throw new ServiceException("传的loadoutScheme 方案中 存在挂载点没有名称");
                }
                LoadoutDetailSnap loadoutDetailSnap = new LoadoutDetailSnap();
                BeanUtils.copyProperties(load, loadoutDetailSnap);
                loadoutDetailSnap.setCreateTime(new Date());
                loadoutDetailSnap.setSchemeId(String.valueOf(loadoutSchemeSnap.getId()));
                loadoutDetailSnaps.add(loadoutDetailSnap);
            }

            //保存到挂载点快照
            loadoutDetailSnapService.saveBatch(loadoutDetailSnaps);


            //4.保存到挂载表
            LoadPlatformWeapon loadPlatformWeapon = new LoadPlatformWeapon();
            BeanUtils.copyProperties(req,loadPlatformWeapon);
            loadPlatformWeapon.setCreateTime(new Date());
            loadPlatformWeapon.setUpdateTime(new Date());
            loadPlatformWeapon.setCurrentStations(loads.size());
            loadPlatformWeapon.setSchemeId(String.valueOf(loadoutSchemeSnap.getId()));

            //删除原来的，再添加现有的
            LambdaQueryWrapper<LoadPlatformWeapon> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(LoadPlatformWeapon::getScenarioId,req.getScenarioId())
                    .eq(LoadPlatformWeapon::getPlatformName,req.getPlatformName());
            this.remove(queryWrapper);
            //保存挂载
            boolean save = this.save(loadPlatformWeapon);
            if(save){
                // TODO 07.23 武器装配接口有问题 先注释
                String platformsJson = ScenarioNativeUtil.getInstance().EditChoosePlatformWeapon(ScenarioCacheUtil.getNativeId(scenarioEditId),JSONObject.toJSONString(req));
            }

        }else {
             //传空的等于不使用方案
             LambdaQueryWrapper<LoadPlatformWeapon> queryWrapper = new LambdaQueryWrapper<>();
             queryWrapper.eq(LoadPlatformWeapon::getScenarioId,req.getScenarioId())
                     .eq(LoadPlatformWeapon::getPlatformName,req.getPlatformName());
             this.remove(queryWrapper);
        }
    }

//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public void updateMainWeapon(LoadPlatformWeapon dto,String scenarioEditId) {
//        //直接删除了再创建
//        if(dto.getId() == null){
//            throw new ServiceException("不能为空");
//        }
//
//        LoadPlatformWeapon loadPlatformWeapon = this.getById(dto.getId());
//
//        if(loadPlatformWeapon == null){
//            throw new ServiceException("未查询到挂载点，更新失败");
//        }
//
//        //删除 挂载点，不删方案
//        this.removeById(dto.getId());
//
//        //自己注册自己，防止事务失效
//        //重新绑定主武器
//        iLoadPlatformWeaponService.createMainWeapon(dto,scenarioEditId);
//    }

    @Override
    public void deleteMainWeapon(String platformName,String scenarioId) {

        LambdaQueryWrapper<LoadPlatformWeapon> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(LoadPlatformWeapon::getScenarioId, scenarioId)
                        .eq(LoadPlatformWeapon::getPlatformName,platformName);
        this.remove(queryWrapper);
    }

    @Override
    public LoadPlatformWeaponRep findLoadDetail(FindLoadDetailReq req) {
        String platformName = req.getPlatformName();
        String scenarioId = req.getScenarioId();
        String platformType = req.getPlatformType();
        String libraryName = req.getLibraryName();
        String libraryVersion = req.getLibraryVersion();

        //查询主武器
        LambdaQueryWrapper<LoadPlatformWeapon> mainWeaponLambdaQuery = new LambdaQueryWrapper<>();
        mainWeaponLambdaQuery.eq(LoadPlatformWeapon::getScenarioId, scenarioId)
                .eq(LoadPlatformWeapon::getPlatformName,platformName);

        //查询是否已有在使用武器挂载
        LoadPlatformWeapon loadPlatformWeapon = this.getOne(mainWeaponLambdaQuery);

        LoadPlatformWeaponRep loadPlatformWeaponRep =new LoadPlatformWeaponRep();;

        if(loadPlatformWeapon != null){ // 查询到了已再使用的方案。

            BeanUtils.copyProperties(loadPlatformWeapon,loadPlatformWeaponRep);
            setAttribute(loadPlatformWeapon.getSchemeId(), loadPlatformWeaponRep);
        }else { //没查询到，查询模型库的方案
            if(!StringUtils.isEmpty(platformType)||!StringUtils.isEmpty(libraryName) || !StringUtils.isEmpty(libraryVersion)){
                LambdaQueryWrapper<LoadLibraryPlatformWeapon> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(LoadLibraryPlatformWeapon::getLibraryName, libraryName)
                        .eq(LoadLibraryPlatformWeapon::getLibraryVersion, libraryVersion)
                        .eq(LoadLibraryPlatformWeapon::getPlatformType,platformType);
                LoadLibraryPlatformWeapon loadLibraryPlatformWeapon = loadLibraryPlatformWeaponService.getOne(queryWrapper);
                if(loadLibraryPlatformWeapon == null){
                    return loadPlatformWeaponRep;
                }
                BeanUtils.copyProperties(loadLibraryPlatformWeapon,loadPlatformWeaponRep);

                setAttribute(loadLibraryPlatformWeapon.getSchemeId(), loadPlatformWeaponRep);
                loadPlatformWeaponRep.setUseState("0");
            }
        }

        return loadPlatformWeaponRep;
    }


    //设置武器挂载反参的子节点
    private void setAttribute(String schemeId, LoadPlatformWeaponRep loadPlatformWeaponRep) {
        //查询挂载方案
        LoadoutSchemeSnap loadoutSchemeSnap = loadoutSchemeSnapService.getById(schemeId);

        //根据挂载方案查询挂载点
        LambdaQueryWrapper<LoadoutDetailSnap> loadoutDetailLambdaQuery = new LambdaQueryWrapper<>();
        loadoutDetailLambdaQuery.eq(LoadoutDetailSnap::getSchemeId, loadoutSchemeSnap.getId());
        List<LoadoutDetailSnap> loadoutDetails = loadoutDetailSnapService.list(loadoutDetailLambdaQuery);
        loadoutSchemeSnap.setLoadoutDetails(loadoutDetails);
        loadPlatformWeaponRep.setLoadoutScheme(loadoutSchemeSnap);
        loadPlatformWeaponRep.setUseState("1");
    }
}
