package com.vire.code.scenario.scenario.weapon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.weapon.entity.LoadPlatformWeapon;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutDetail;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutScheme;
import com.vire.code.scenario.scenario.weapon.mapper.LoadoutWeaponSchemeMapper;
import com.vire.code.scenario.scenario.weapon.service.ILoadPlatformWeaponService;
import com.vire.code.scenario.scenario.weapon.service.ILoadoutDetailService;
import com.vire.code.scenario.scenario.weapon.service.ILoadoutWeaponSchemeService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LoadoutWeaponSchemeServiceImpl  extends ServiceImpl<LoadoutWeaponSchemeMapper, LoadoutScheme> implements ILoadoutWeaponSchemeService {


    @Autowired
    private LoadoutWeaponSchemeMapper schemeMapper;

    @Autowired
    private ILoadoutDetailService loadoutDetailService;

    @Autowired
    private ILoadPlatformWeaponService loadPlatformWeaponService;

    /**
     * 创建挂载方案
     *
     * @param dto 创建挂载方案请求参数
     * @return 创建成功的挂载方案
     * @throws ServiceException 当验证失败时抛出异常
     */
    @Transactional(rollbackFor = Exception.class)
    public void createLoadoutScheme(LoadoutScheme dto) {

        // 1. 验证主武器是否存在

        // 2. 验证方案名称是否重复

        LambdaQueryWrapper<LoadoutScheme> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(LoadoutScheme::getSchemeName,dto.getSchemeName());
        LoadoutScheme exist = this.getOne(queryWrapper);

        if (exist != null) {
            throw new ServiceException(String.format("已存在同名方案: %s", dto.getSchemeName()));
        }

        String maxLoadNum = dto.getMaxLoadNum();

        //创建挂载点表
        List<LoadoutDetail> loads = dto.getLoadoutDetails();

        if(StringUtils.isEmpty(maxLoadNum) || Integer.parseInt(maxLoadNum) < loads.size()){
            throw new ServiceException("挂载点数量大于设置的最大挂载点数");
        }

        dto.setCreateTime(new Date());
        dto.setUpdateTime(new Date());

        schemeMapper.insert(dto);

        Long schemeId = dto.getId();

        //挂载点关联挂载方案
        for (LoadoutDetail load : loads) {
            load.setSchemeId(String.valueOf(schemeId));
            load.setCreateTime(new Date());
            loadoutDetailService.save(load);
        }

    }



    /**
     * 更新挂载方案
     *
     * @param dto 更新信息
     * @throws ServiceException 当验证失败时抛出异常
     */
    public void updateLoadoutScheme(LoadoutScheme dto) {

        // 1. 检查方案是否存在
        LoadoutScheme scheme = schemeMapper.selectById(dto.getId());
        if (scheme == null) {
            throw new ServiceException("挂载方案不存在: " + dto.getId());
        }

        this.updateById(dto);
        List<LoadoutDetail> loadoutDetails = dto.getLoadoutDetails();
        loadoutDetailService.updateBatchById(loadoutDetails);

    }
    /**
     * 删除挂载方案
     *
     * @param schemeIds 方案ID
     * @throws ServiceException 当方案不存在时抛出异常
     */
    public void deleteLoadoutScheme(String schemeIds) {
        List<String> ids = Arrays.stream(schemeIds.split(",")).collect(Collectors.toList());
//        LambdaQueryWrapper<LoadoutScheme> loadoutSchemeLambdaQuery = new LambdaQueryWrapper<>();
//        loadoutSchemeLambdaQuery.in(LoadoutScheme::getId, ids);
//        List<LoadoutScheme> loadoutSchemes = list(loadoutSchemeLambdaQuery);
//        List<Long> schemesIds = loadoutSchemes.stream().map(LoadoutScheme::getId).collect(Collectors.toList());


//        LambdaQueryWrapper<LoadPlatformWeapon> loadPlatformWeaponLambdaQuery = new LambdaQueryWrapper<>();
//        loadPlatformWeaponLambdaQuery.in(LoadPlatformWeapon::getSchemeId, schemesIds);
//        List<LoadPlatformWeapon> loadPlatformWeapons = loadPlatformWeaponService.list(loadPlatformWeaponLambdaQuery);
//        if(!loadPlatformWeapons.isEmpty()){
//            throw new ServiceException("存在已在使用的挂载方案，不可删除");
//        }

        this.removeByIds(ids);
        for (String id : ids) {
            LambdaQueryWrapper<LoadoutDetail> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(LoadoutDetail::getSchemeId,id);
            loadoutDetailService.remove(queryWrapper);
        }
    }

    @Override
    public List<LoadoutScheme> findScheme(LoadoutScheme dto) {
        LambdaQueryWrapper<LoadoutScheme> queryWrapper = new LambdaQueryWrapper<>();
        if(dto.getId() != null){
            queryWrapper.eq(LoadoutScheme::getId, dto.getId());
        }

        if(!StringUtils.isEmpty(dto.getSchemeName())){
            queryWrapper.eq(  LoadoutScheme::getSchemeName, dto.getSchemeName());

        }
        if(!StringUtils.isEmpty(dto.getDescription())){
            queryWrapper.eq( LoadoutScheme::getDescription, dto.getDescription());

        }

        if(!StringUtils.isEmpty(dto.getPlatformType())){
            queryWrapper.eq( LoadoutScheme::getPlatformType, dto.getPlatformType());

        }

        List<LoadoutScheme> loadoutSchemes = this.schemeMapper.selectList(queryWrapper);

        for (LoadoutScheme loadoutScheme : loadoutSchemes) {
            LambdaQueryWrapper<LoadoutDetail> loadoutDetailLambdaQuery = new LambdaQueryWrapper<>();
            loadoutDetailLambdaQuery.eq(LoadoutDetail::getSchemeId,loadoutScheme.getId());
            List<LoadoutDetail> list = loadoutDetailService.list(loadoutDetailLambdaQuery);
            loadoutScheme.setLoadoutDetails(list);
        }

        return loadoutSchemes;
    }

}
