package com.vire.code.scenario.scenario.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.form.AddMetricsToDesignPara;
import com.vire.code.scenario.scenario.entity.form.DeleteUserMetricPara;
import com.vire.code.scenario.scenario.entity.form.SaveUserMetricPara;
import com.vire.code.scenario.scenario.entity.model.MetricsInfo;
import com.vire.code.scenario.scenario.entity.model.SimulationMetrics;
import com.vire.code.scenario.scenario.entity.vo.MetricsInfoListVo;
import com.vire.code.scenario.scenario.entity.vo.MetricsInfoVo;
import com.vire.code.scenario.scenario.entity.vo.SimulationMetricsVo;
import com.vire.code.scenario.scenario.enums.SimulationMetricsType;
import com.vire.code.scenario.scenario.mapper.MetricsInfoMapper;
import com.vire.code.scenario.scenario.mapper.SimulationMetricsMapper;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.Valid;
import java.util.List;
import java.util.Objects;

/**
 * 指标采集
 *
 * @author limeijin@vire.cn
 * @since 2025/4/22 14:35
 */
@Service
public class MetricsService {

    @Autowired
    private MetricsInfoMapper metricsInfoMapper;
    @Autowired
    private SimulationMetricsMapper simulationMetricsMapper;

    public List<MetricsInfoListVo> getMetricsList() {
        Long userId = LoginUtil.currentUserId();
        LambdaQueryWrapper<MetricsInfo> queryWrapper = Wrappers.<MetricsInfo>lambdaQuery()
                .eq(MetricsInfo::getIsDelete, CommonConstants.FALSE)
                .and(e -> e
                        .eq(MetricsInfo::getSystemBuildIn, CommonConstants.TRUE)
                        .or(e2 -> e2
                                .eq(MetricsInfo::getSystemBuildIn, CommonConstants.FALSE)
                                .eq(MetricsInfo::getCreatedBy, userId))
                );
        List<MetricsInfo> metricsInfos = metricsInfoMapper.selectList(queryWrapper);
        return BeanUtil.copyToList(metricsInfos, MetricsInfoListVo.class);
    }

    public List<SimulationMetricsVo> getAddedExperimentDesignMetrics(Long designId) {
        LambdaQueryWrapper<SimulationMetrics> queryWrapper = Wrappers.<SimulationMetrics>lambdaQuery()
                .eq(SimulationMetrics::getIsDelete, CommonConstants.FALSE)
                .eq(SimulationMetrics::getDesignId, designId);
        List<SimulationMetrics> metricsInfos = simulationMetricsMapper.selectList(queryWrapper);
        return BeanUtil.copyToList(metricsInfos, SimulationMetricsVo.class);
    }

    /**
     * 给实验设计添加指标
     */
    @Transactional(rollbackFor = Exception.class)
    public void addMetricsToDesign(@Valid AddMetricsToDesignPara para) {
        String scenarioEditId = para.getScenarioEditId();
        Long scenarioId = ScenarioCacheUtil.getScenarioId(scenarioEditId);
        String startUpCache = ScenarioCacheUtil.getStartUpCache(scenarioEditId);

        List<SimulationMetrics> addedMetrics = simulationMetricsMapper.selectList(Wrappers.lambdaQuery(SimulationMetrics.class)
                .eq(SimulationMetrics::getDesignId, para.getDesignId())
                .eq(SimulationMetrics::getIsDelete, CommonConstants.FALSE));
        //需要删除的
        for (SimulationMetrics addedMetric : addedMetrics) {
            boolean contains = para.getMetricIds().contains(addedMetric.getId());
            if (!contains) {
                simulationMetricsMapper.deleteById(addedMetric.getId());
            }
        }

        for (Long metricId : para.getMetricIds()) {
            boolean contains = CollectionUtil.contains(addedMetrics, (e) -> e.getId().equals(metricId));
            if (contains) {
                //重复元素，忽略
                continue;
            }
            //需要添加
            SimulationMetrics metrics = new SimulationMetrics();
            metrics.setDesignId(para.getDesignId());
            metrics.setIsDelete(CommonConstants.FALSE);
            metrics.setScenarioId(scenarioId);
            metrics.setType(SimulationMetricsType.EXPERIMENT);
            metrics.setStartupTxt(startUpCache);
            metrics.setMetricsId(metricId);
            simulationMetricsMapper.insert(metrics);
        }
    }

    /**
     * 获取系统内建指标
     */
    public List<MetricsInfoListVo> getBuildInMetrics() {
        LambdaQueryWrapper<MetricsInfo> queryWrapper = Wrappers.<MetricsInfo>lambdaQuery()
                .eq(MetricsInfo::getIsDelete, CommonConstants.FALSE)
                .eq(MetricsInfo::getSystemBuildIn, CommonConstants.TRUE);
        List<MetricsInfo> metricsInfos = metricsInfoMapper.selectList(queryWrapper);
        return BeanUtil.copyToList(metricsInfos, MetricsInfoListVo.class);
    }

    /**
     * 获取用户自定义指标
     */
    public List<MetricsInfoListVo> getUserMetrics() {
        Long userId = LoginUtil.currentUserId();
        LambdaQueryWrapper<MetricsInfo> queryWrapper = Wrappers.<MetricsInfo>lambdaQuery()
                .eq(MetricsInfo::getIsDelete, CommonConstants.FALSE)
                .eq(MetricsInfo::getSystemBuildIn, CommonConstants.FALSE)
                .eq(MetricsInfo::getCreatedBy, userId);
        List<MetricsInfo> metricsInfos = metricsInfoMapper.selectList(queryWrapper);
        return BeanUtil.copyToList(metricsInfos, MetricsInfoListVo.class);
    }

    /**
     * 通过id查询指标信息
     */
    public MetricsInfoVo getMetricsInfoById(Long id) {
        MetricsInfo metricsInfo = metricsInfoMapper.selectById(id);
        if (metricsInfo == null) {
            throw new ServiceException("指标不存在");
        }
        Long userId = LoginUtil.currentUserId();
        if (Objects.equals(metricsInfo.getSystemBuildIn(), CommonConstants.FALSE) && !metricsInfo.getCreatedBy().equals(userId)) {
            throw new ServiceException("无权限，不能查询该指标");
        }
        return BeanUtil.copyProperties(metricsInfo, MetricsInfoVo.class);
    }

    /**
     * 保存指标，存在id更新，无id新建
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveUserMetric(SaveUserMetricPara para) {
        Integer count = metricsInfoMapper.selectCount(Wrappers.<MetricsInfo>lambdaQuery()
                .eq(MetricsInfo::getIsDelete, CommonConstants.FALSE)
                .eq(MetricsInfo::getSystemBuildIn, CommonConstants.TRUE)
                .eq(MetricsInfo::getMetricsName, para.getMetricsName()));
        if (count > 0) {
            throw new ServiceException("指标名称与系统指标重复");
        }
        Long userId = LoginUtil.currentUserId();
        count = metricsInfoMapper.selectCount(Wrappers.<MetricsInfo>lambdaQuery()
                .eq(MetricsInfo::getIsDelete, CommonConstants.FALSE)
                .eq(MetricsInfo::getSystemBuildIn, CommonConstants.FALSE)
                .eq(MetricsInfo::getCreatedBy, userId)
                .ne(para.getId() != null, MetricsInfo::getId, para.getId())//不与自己重名
                .eq(MetricsInfo::getMetricsName, para.getMetricsName()));
        if (count > 0) {
            throw new ServiceException("指标名称重复");
        }
        count = metricsInfoMapper.selectCount(Wrappers.<MetricsInfo>lambdaQuery()
                .eq(MetricsInfo::getIsDelete, CommonConstants.FALSE)
                .eq(MetricsInfo::getSystemBuildIn, CommonConstants.TRUE)
                .eq(MetricsInfo::getTxtFileName, para.getTxtFileName()));
        if (count > 0) {
            throw new ServiceException("文件名称与系统指标重复");
        }
        count = metricsInfoMapper.selectCount(Wrappers.<MetricsInfo>lambdaQuery()
                .eq(MetricsInfo::getIsDelete, CommonConstants.FALSE)
                .eq(MetricsInfo::getSystemBuildIn, CommonConstants.FALSE)
                .eq(MetricsInfo::getCreatedBy, userId)
                .ne(para.getId() != null, MetricsInfo::getId, para.getId())//不与自己重名
                .eq(MetricsInfo::getTxtFileName, para.getTxtFileName()));
        if (count > 0) {
            throw new ServiceException("文件名称重复");
        }
        MetricsInfo metricsInfo = new MetricsInfo();
        BeanUtil.copyProperties(para, metricsInfo);
        metricsInfo.setSystemBuildIn(CommonConstants.FALSE);
        metricsInfo.setIsDelete(CommonConstants.FALSE);
        if (metricsInfo.getId() == null) {
            metricsInfoMapper.insert(metricsInfo);
        } else {
            metricsInfoMapper.updateById(metricsInfo);
        }
    }

    /**
     * 删除指标
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteUserMetric(DeleteUserMetricPara para) {
        Long userId = LoginUtil.currentUserId();
        //检查是否为系统指标或其他用户指标
        Integer count = metricsInfoMapper.selectCount(Wrappers.<MetricsInfo>lambdaQuery()
                .eq(MetricsInfo::getIsDelete, CommonConstants.FALSE)
                .ne(MetricsInfo::getCreatedBy, userId)//非用户自己的指标
                .in(MetricsInfo::getId, para.getIds())
        );
        if (count > 0) {
            throw new ServiceException("只能删除自定义指标");
        }
        //删除
        for (Long id : para.getIds()) {
            MetricsInfo info = new MetricsInfo();
            info.setId(id);
            info.setIsDelete(CommonConstants.TRUE);
            metricsInfoMapper.updateById(info);
        }
    }
}
