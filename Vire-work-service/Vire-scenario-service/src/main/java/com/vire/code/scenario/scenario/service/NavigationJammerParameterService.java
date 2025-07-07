package com.vire.code.scenario.scenario.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.scenario.entity.form.NavigationJammerParameterReqForm;
import com.vire.code.scenario.scenario.entity.form.NavigationJammerParameterSaveForm;
import com.vire.code.scenario.scenario.entity.model.NavigationJammerParameter;
import com.vire.code.scenario.scenario.entity.vo.NavigationJammerParameterVo;
import com.vire.code.scenario.scenario.mapper.NavigationJammerParameterMapper;
import com.vire.code.utils.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NavigationJammerParameterService extends ServiceImpl<NavigationJammerParameterMapper, NavigationJammerParameter> {

    public NavigationJammerParameterVo info(NavigationJammerParameterReqForm req) {
        String scenarioEditId = req.getScenarioEditId();
        LambdaQueryWrapper<NavigationJammerParameter> navigationJammerParameterLambdaQueryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotEmpty(scenarioEditId)) {
            navigationJammerParameterLambdaQueryWrapper.eq(NavigationJammerParameter::getScenarioEditId, scenarioEditId);
        } else {
            navigationJammerParameterLambdaQueryWrapper
                    .eq(NavigationJammerParameter::getScenarioId, req.getScenarioId())
                    .isNull(NavigationJammerParameter::getScenarioEditId);
        }
        navigationJammerParameterLambdaQueryWrapper.eq(NavigationJammerParameter::getPlatformName, req.getPlatformName());

        List<NavigationJammerParameter> resultList = this.baseMapper.selectList(navigationJammerParameterLambdaQueryWrapper);
        if (CollectionUtil.isNotEmpty(resultList)) {
            return BeanUtil.copyProperties(resultList.get(0), NavigationJammerParameterVo.class);
        } else {
            return null;
        }
    }

    public void save(NavigationJammerParameterSaveForm saveForm) {
        String scenarioEditId = saveForm.getScenarioEditId();
        LambdaQueryWrapper<NavigationJammerParameter> navigationJammerParameterLambdaQueryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotEmpty(scenarioEditId)) {
            navigationJammerParameterLambdaQueryWrapper.eq(NavigationJammerParameter::getScenarioEditId, scenarioEditId);
        } else {
            navigationJammerParameterLambdaQueryWrapper
                    .eq(NavigationJammerParameter::getScenarioId, saveForm.getScenarioId())
                    .isNull(NavigationJammerParameter::getScenarioEditId);
        }
        navigationJammerParameterLambdaQueryWrapper.eq(NavigationJammerParameter::getPlatformName, saveForm.getPlatformName());

        List<NavigationJammerParameter> navigationJammerParameters = this.baseMapper.selectList(navigationJammerParameterLambdaQueryWrapper);
        if (CollectionUtil.isNotEmpty(navigationJammerParameters)) {
            NavigationJammerParameter update = new NavigationJammerParameter();
            update.setData(saveForm.getData());
            this.baseMapper.update(update, navigationJammerParameterLambdaQueryWrapper);
        } else {
            this.baseMapper.insert(BeanUtil.copyProperties(saveForm, NavigationJammerParameter.class));
        }
    }

    /**
     * 将当前缓存信息归档
     *
     * @param scenarioEditId
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveCache(String scenarioEditId) {
        this.baseMapper.delete(new LambdaQueryWrapper<NavigationJammerParameter>().isNull(NavigationJammerParameter::getScenarioEditId));

        List<NavigationJammerParameter> navigationJammerParameters = this.baseMapper.selectList(new LambdaQueryWrapper<NavigationJammerParameter>()
                .eq(NavigationJammerParameter::getScenarioEditId, scenarioEditId));
        navigationJammerParameters.forEach(a -> {
            a.setScenarioEditId(null);
            a.setId(null);
        });
        saveBatch(navigationJammerParameters);
    }

    /**
     * 删除缓存具体的一个平台数据
     *
     * @param scenarioEditId
     * @param platformName
     */
    public void removePlatform(String scenarioEditId, String platformName) {
        this.baseMapper.delete(new LambdaQueryWrapper<NavigationJammerParameter>()
                .eq(NavigationJammerParameter::getScenarioEditId, scenarioEditId)
                .eq(NavigationJammerParameter::getPlatformName, platformName));

    }

    public void cancelCache(String scenarioEditId) {
        this.baseMapper.delete(new LambdaQueryWrapper<NavigationJammerParameter>().eq(NavigationJammerParameter::getScenarioEditId, scenarioEditId));
    }

    public void copyData(String scenarioEditId) {
        List<NavigationJammerParameter> navigationJammerParameters = this.baseMapper.selectList(new LambdaQueryWrapper<NavigationJammerParameter>().isNull(NavigationJammerParameter::getScenarioEditId));
        navigationJammerParameters.forEach(a -> {
            a.setScenarioEditId(scenarioEditId);
            a.setId(null);
        });
        saveBatch(navigationJammerParameters);
    }

}
