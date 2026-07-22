package com.vire.code.scenario.scenario.weapon.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.controller.ParaModuleController;
import com.vire.code.scenario.module.entity.form.ModelTreeForm;
import com.vire.code.scenario.module.entity.form.PlatformAddComponentReq;
import com.vire.code.scenario.module.entity.form.PlatformDelComponentReq;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.model.ParaModuleJson;
import com.vire.code.scenario.module.entity.vo.ModelCategoryFormTreeVo;
import com.vire.code.scenario.module.entity.vo.ParaModuleJsonVo;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleVo;
import com.vire.code.scenario.module.service.IModelCategoryFormService;
import com.vire.code.scenario.module.service.IParaModuleJsonService;
import com.vire.code.scenario.module.service.IParaModuleService;
import com.vire.code.scenario.module.service.PlatformCacheService;
import com.vire.code.scenario.scenario.weapon.entity.LoadLibraryPlatformWeapon;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutDetailSnap;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutSchemeSnap;
import com.vire.code.scenario.scenario.weapon.mapper.LoadLibraryPlatformWeaponMapper;
import com.vire.code.scenario.scenario.weapon.rep.LoadPlatformWeaponRep;
import com.vire.code.scenario.scenario.weapon.req.FindLibraryLoadWeaponReq;
import com.vire.code.scenario.scenario.weapon.req.LibraryLoadPlatformWeaponReq;
import com.vire.code.scenario.scenario.weapon.req.LoadoutDetailReq;
import com.vire.code.scenario.scenario.weapon.req.LoadoutSchemeReq;
import com.vire.code.scenario.scenario.weapon.service.ILoadLibraryPlatformWeaponService;
import com.vire.code.scenario.scenario.weapon.service.ILoadoutDetailSnapService;
import com.vire.code.scenario.scenario.weapon.service.ILoadoutSchemeSnapService;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class LoadLibraryPlatformWeaponServiceImpl extends ServiceImpl<LoadLibraryPlatformWeaponMapper, LoadLibraryPlatformWeapon> implements ILoadLibraryPlatformWeaponService {

    @Autowired
    IModelCategoryFormService modelCategoryFormService;

    @Autowired
    private ILoadoutSchemeSnapService loadoutSchemeSnapService;

    @Autowired
    private ILoadoutDetailSnapService loadoutDetailSnapService;

    @Autowired
    private IParaModuleJsonService paraModuleJsonService;

    @Autowired
    private IParaModuleService paraModuleService;



    @Autowired
    private PlatformCacheService platformCacheService;

    @Autowired
    private ParaModuleController paraModuleController;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void loadWeapon(LibraryLoadPlatformWeaponReq req) {
        String libraryName = req.getLibraryName();
        String libraryVersion = req.getLibraryVersion();
        String platformType = req.getPlatformType();
        if(StringUtils.isEmpty(libraryName)||StringUtils.isEmpty(libraryVersion)||StringUtils.isEmpty(platformType)){
            throw new ServiceException("缺失模型库名称或模型库版本或平台类型");
        }
        LoadoutSchemeReq loadoutScheme = req.getLoadoutScheme();
        List<LoadoutDetailReq> loadoutDetails = loadoutScheme.getLoadoutDetails();

        if(loadoutDetails.isEmpty()){ //如果传的挂载点是空的，则直接删除已挂载的挂载点
            LambdaQueryWrapper<LoadLibraryPlatformWeapon> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(LoadLibraryPlatformWeapon::getLibraryName,libraryName)
                    .eq(LoadLibraryPlatformWeapon::getLibraryVersion,libraryVersion)
                    .eq(LoadLibraryPlatformWeapon::getPlatformType,platformType);
            this.remove(queryWrapper);
        }

        String maxLoadNum = loadoutScheme.getMaxLoadNum();
        if(StringUtils.isEmpty(maxLoadNum)){
            throw new ServiceException("未填写最大挂载数量");
        }

        if(Integer.parseInt(loadoutScheme.getMaxLoadNum()) < loadoutDetails.size()){
            throw new ServiceException("挂载武器类型的数量大于填写的最大挂载数量");
        }

        //编号检测
        Set<Integer> loadsStationNos = loadoutDetails.stream().map(LoadoutDetailReq::getStationNo).collect(Collectors.toSet());

        //检查是否存在重复
        if(loadsStationNos.size() != loadoutDetails.size()){
            throw new ServiceException("传的loadoutScheme 方案中挂载点 编号存在重复");
        }

        //填写挂载表
        LoadLibraryPlatformWeapon loadLibraryPlatformWeapon = new LoadLibraryPlatformWeapon();
        BeanUtils.copyProperties(req,loadLibraryPlatformWeapon);
        loadLibraryPlatformWeapon.setCreateTime(new Date());
        loadLibraryPlatformWeapon.setUpdateTime(new Date());
        loadLibraryPlatformWeapon.setCurrentStations(loadoutDetails.size());

        //填写方案快照篇并保存
        LoadoutSchemeSnap loadoutSchemeSnap = new LoadoutSchemeSnap();
        BeanUtils.copyProperties(loadoutScheme,loadoutSchemeSnap);
        loadoutSchemeSnap.setCreateTime(new Date());
        loadoutSchemeSnap.setUpdateTime(new Date());
        loadoutSchemeSnap.setLoadNum(loadoutDetails.size());
        loadoutSchemeSnapService.save(loadoutSchemeSnap);
        loadLibraryPlatformWeapon.setSchemeId(String.valueOf(loadoutSchemeSnap.getId()));


        //填写挂载表，并保存
        List<LoadoutDetailSnap> loads = new ArrayList<>();
        for (LoadoutDetailReq detail : loadoutDetails) {
            LoadoutDetailSnap loadoutDetail = new LoadoutDetailSnap();
            if(StringUtils.isEmpty(detail.getWeaponName()) ||StringUtils.isEmpty(detail.getWeaponType()) ){
                throw new ServiceException("传的loadoutScheme 方案中 存在挂载点没有名称");
            }
            BeanUtils.copyProperties(detail,loadoutDetail);
            loadoutDetail.setCreateTime(new Date());
            loadoutDetail.setSchemeId(String.valueOf(loadoutSchemeSnap.getId()));
            loads.add(loadoutDetail);
        }

        loadoutDetailSnapService.saveBatch(loads);


        //先删除原来的。在新增已有的
        LambdaQueryWrapper<LoadLibraryPlatformWeapon> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(LoadLibraryPlatformWeapon::getLibraryName,libraryName)
                .eq(LoadLibraryPlatformWeapon::getLibraryVersion,libraryVersion)
                .eq(LoadLibraryPlatformWeapon::getPlatformType,platformType);
        this.remove(queryWrapper);

        this.save(loadLibraryPlatformWeapon);


        //与平台下实际挂载的武器进行联动
        //1.需要删除之前挂载的所有武器

        ParaModule paraModule = paraModuleService.checkParaModule(Long.parseLong(req.getPlatformModelId()));
        if (Objects.isNull(paraModule)) {
            throw new ServiceException("模型已删除, 请刷新页面后尝试");
        }

        // 实时数据查询
        ParaModuleJson moduleJson = paraModuleJsonService.getByModuleId(Long.parseLong(req.getPlatformModelId()));
        ParaModuleJsonVo vo = BeanUtil.copyProperties(moduleJson, ParaModuleJsonVo.class);

        // 填充基本信息
        List<ParaModule> paraModuleList = new ArrayList<>();
        paraModuleList.add(paraModule);
        List<ParaModuleVo> paraModuleVos = paraModuleService.fillInfo(paraModuleList);
        vo.setBaseInfo(paraModuleVos.get(0));

        paraModuleService.dealDisplay(vo, paraModule.getLibraryId());

        //进行删除
        String detail = vo.getDetail();
        ParaModuleVo baseInfo = vo.getBaseInfo();
        Long id = baseInfo.getId();
        String platform = baseInfo.getModule();
        if(!StringUtils.isEmpty(detail)){
            JSONObject parse = JSONObject.parse(detail);
            if(parse !=null ){
                JSONObject componentJson = (JSONObject) parse.get("component");
                JSONArray jsonArray = (JSONArray) componentJson.get("weapon");
                for (Object o : jsonArray) {
                    JSONObject jsonObject = (JSONObject) o;
                    JSONObject o1 = (JSONObject) jsonObject.get("paraModule");
                    String weaponType = o1.getString("parentType");
                    String weaponName = o1.getString("module");
                    String type = o1.getString("type");
                    PlatformDelComponentReq platformDelComponentReq = new PlatformDelComponentReq();
                    platformDelComponentReq.setLibraryId(Long.parseLong(req.getLibraryId()));
                    platformDelComponentReq.setPlatformName(platform);
                    platformDelComponentReq.setPlatformModelId(id);
                    platformDelComponentReq.setType(type);
                    platformDelComponentReq.setComponentCustomName(weaponName);
                    platformDelComponentReq.setComponentName(weaponType);
                    platformDelComponentReq.setNativeComponent(false);
                    platformCacheService.loadDelComponent(platformDelComponentReq.getPlatformModelId(), platformDelComponentReq);
                }
            }
        }


        //2.再添加新的武器
        ModelTreeForm modelTreeForm = new ModelTreeForm();
        modelTreeForm.setTopId(Long.parseLong(req.getTopId()));
        modelTreeForm.setLibraryId(Long.parseLong(req.getLibraryId()));
        List<ModelCategoryFormTreeVo> modelTree = modelCategoryFormService.modelTree(modelTreeForm);
        List<ModelCategoryFormTreeVo> result = null;
        for (ModelCategoryFormTreeVo modelCategoryFormTreeVo : modelTree) {
            if("能量投送器".equals(  modelCategoryFormTreeVo.getName())){
                ArrayList<ModelCategoryFormTreeVo> children = modelCategoryFormTreeVo.getChildren();
                if(children != null){
                    result = new ArrayList<>();
                    findModelCategory(children,loads,result);
                }

            }

        }



        PlatformAddComponentReq platformAddComponentReq = new PlatformAddComponentReq();
        platformAddComponentReq.setLibraryId(Long.parseLong(req.getLibraryId()));
        platformAddComponentReq.setPlatformModelId(Long.parseLong(req.getPlatformModelId()));
        platformAddComponentReq.setPlatformName(req.getPlatformType());

        HashMap<String,String> contain = new HashMap<>();
        if(result != null){
            for (ModelCategoryFormTreeVo modelCategoryFormTreeVo : result) {
                String name = modelCategoryFormTreeVo.getName();
                String weaponName = contain.get(name);
                platformAddComponentReq.setComponentId(modelCategoryFormTreeVo.getId());
                platformAddComponentReq.setComponentName(name);
                if(!StringUtils.isEmpty(weaponName)){
                    int num = Integer.parseInt(weaponName.split("_")[1]);
                    ++num;
                    String value =   name + "_" + num ;
                    contain.put(name, value);
                    platformAddComponentReq.setComponentCustomName(value);
                }else {
                    String value =   name + "_" + 0 ;
                    contain.put(name, value);
                    platformAddComponentReq.setComponentCustomName(value);
                }
                paraModuleController.addComponent2(platformAddComponentReq);
            }
        }
    }

    //获取到挂载中的所有武器类型
    void findModelCategory(List<ModelCategoryFormTreeVo> modelCategoryFormTreeVo ,List<LoadoutDetailSnap> loads, List<ModelCategoryFormTreeVo> result){
        for (ModelCategoryFormTreeVo categoryFormTreeVo : modelCategoryFormTreeVo) {
            if(categoryFormTreeVo.getChildren() == null || categoryFormTreeVo.getChildren().isEmpty()){
                for (LoadoutDetailSnap targetWeapon : loads) {
                    if(targetWeapon.getWeaponType().equals(categoryFormTreeVo.getName())){
                        result.add(categoryFormTreeVo);
                    }
                }
            }

            if( categoryFormTreeVo.getChildren() != null && !categoryFormTreeVo.getChildren().isEmpty()){
                findModelCategory(categoryFormTreeVo.getChildren(),loads,result);
            }
        }
    }


    @Override
    public LoadPlatformWeaponRep findLibraryLoadWeapon(FindLibraryLoadWeaponReq req) {
        String libraryName = req.getLibraryName();
        String libraryVersion = req.getLibraryVersion();
        String platformType = req.getPlatformType();
        if(StringUtils.isEmpty(libraryName)||StringUtils.isEmpty(libraryVersion)||StringUtils.isEmpty(platformType)){
            throw new ServiceException("缺失模型库名称或模型库版本或平台类型");
        }

        LambdaQueryWrapper<LoadLibraryPlatformWeapon> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(LoadLibraryPlatformWeapon::getLibraryName,libraryName)
                .eq(LoadLibraryPlatformWeapon::getLibraryVersion,libraryVersion)
                .eq(LoadLibraryPlatformWeapon::getPlatformType,platformType)
                .eq(!StringUtils.isEmpty(req.getDescription()),LoadLibraryPlatformWeapon::getDescription,req.getDescription());
        LoadLibraryPlatformWeapon weapon = this.getOne(queryWrapper);

        //返回的结果
        LoadPlatformWeaponRep loadPlatformWeaponRep = new LoadPlatformWeaponRep();
        //如果没查到就不处理了
        if(weapon == null){
            return loadPlatformWeaponRep;
        }

        BeanUtils.copyProperties(weapon,loadPlatformWeaponRep);

        //拼接返回的细节
        String schemeId = weapon.getSchemeId();
        if(!StringUtils.isEmpty(schemeId)){
            LoadoutSchemeSnap schemeSnap = loadoutSchemeSnapService.getById(schemeId);
            if(schemeSnap != null){
                LambdaQueryWrapper<LoadoutDetailSnap> loadoutDetailSnapLambdaQueryWrapper = new LambdaQueryWrapper<>();
                loadoutDetailSnapLambdaQueryWrapper.eq(LoadoutDetailSnap::getSchemeId,schemeId);
                List<LoadoutDetailSnap> list = loadoutDetailSnapService.list(loadoutDetailSnapLambdaQueryWrapper);
                schemeSnap.setLoadoutDetails(list);
            }
            loadPlatformWeaponRep.setLoadoutScheme(schemeSnap);
        }

        return loadPlatformWeaponRep;
    }

    @Override
    public LoadLibraryPlatformWeapon getLatestOrderByLibraryIdAndPlatformType(String libraryId, String platformType) {
        LambdaQueryWrapper<LoadLibraryPlatformWeapon> queryWrapper = Wrappers.lambdaQuery(LoadLibraryPlatformWeapon.class)
                .eq(LoadLibraryPlatformWeapon::getLibraryId, libraryId)
                .eq(LoadLibraryPlatformWeapon::getPlatformType, platformType)
                .orderByDesc(LoadLibraryPlatformWeapon::getCreateTime)
                .last("limit 1");
        return this.baseMapper.selectOne(queryWrapper);
    }

    @Override
    public void updateDetailByScheme(PlatformAddComponentReq req) {
        Long libraryId = req.getLibraryId();
        String platformName = req.getPlatformName();
        LambdaQueryWrapper<LoadLibraryPlatformWeapon> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(LoadLibraryPlatformWeapon::getLibraryId,libraryId)
                .eq(LoadLibraryPlatformWeapon::getPlatformType,platformName);
        LoadLibraryPlatformWeapon loadLibraryPlatformWeapon = this.getOne(queryWrapper);
        if (loadLibraryPlatformWeapon != null){
            String schemeId = loadLibraryPlatformWeapon.getSchemeId();
            String componentName = req.getComponentName();

            LambdaQueryWrapper<LoadoutDetailSnap> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(LoadoutDetailSnap::getSchemeId,schemeId);
            List<LoadoutDetailSnap> list = loadoutDetailSnapService.list(lambdaQueryWrapper);

            int i = 1;
            for (LoadoutDetailSnap loadoutDetailSnap : list) {
                String weaponType = loadoutDetailSnap.getWeaponType();
                if(weaponType.equals(componentName)){
                    i++;
                }
            }
            LoadoutDetailSnap loadoutDetailSnap = new LoadoutDetailSnap();
            loadoutDetailSnap.setStationNo(list.size()+1);
            loadoutDetailSnap.setWeaponName(componentName+"_"+i);
            loadoutDetailSnap.setSchemeId(schemeId);
            loadoutDetailSnap.setWeaponType(componentName);
            loadoutDetailSnap.setCreateTime(new Date());
            loadoutDetailSnapService.save(loadoutDetailSnap);
        }
    }
}
