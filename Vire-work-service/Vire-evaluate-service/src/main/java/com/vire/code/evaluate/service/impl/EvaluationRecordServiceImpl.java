package com.vire.code.evaluate.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.feign.entity.vo.ScenarioVo;
import com.vire.code.evaluate.entity.vo.EvaluationRecordVo;
import com.vire.code.evaluate.entity.model.DataSetInfo;
import com.vire.code.evaluate.entity.model.EvaluationRecord;
import com.vire.code.evaluate.entity.model.IndicatorSystem;
import com.vire.code.evaluate.mapper.EvaluationRecordMapper;
import com.vire.code.evaluate.service.IEvaluationRecordService;
import com.vire.code.evaluate.service.IIndicatorSystemDataSetConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 指标体系计算结果 服务实现类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class EvaluationRecordServiceImpl extends ServiceImpl<EvaluationRecordMapper, EvaluationRecord> implements IEvaluationRecordService {

    @Autowired
    private IIndicatorSystemDataSetConfigService configService;

    @Autowired
    private TrainingEvaluationAccess trainingEvaluationAccess;

    @Override
    public List<EvaluationRecordVo> listAll(String key) {
        Set<Integer> excludedConfigIds = trainingEvaluationAccess.otherTeachersConfigIds();
        //按记录时间倒序
        LambdaQueryWrapper<EvaluationRecord> wrapper = new LambdaQueryWrapper<EvaluationRecord>()
                .notIn(!excludedConfigIds.isEmpty(), EvaluationRecord::getConfigId, excludedConfigIds)
                .orderByDesc(EvaluationRecord::getRecordTime);
        //查询所有的评估结果记录
        List<EvaluationRecord> list = list(wrapper);

        List<Integer> configIds = list.stream().map(EvaluationRecord::getConfigId).collect(Collectors.toList());
        if (configIds.isEmpty()) {
            return new ArrayList<>();
        }

        //配置id-想定
        Map<Integer, ScenarioVo> scenarioMap = configService.getScenarioMapByIds(configIds);
        //配置id-数据集
        Map<Integer, DataSetInfo> dataSets = configService.getDataSetByIds(configIds);
        //配置id-指标体系
        Map<Integer, IndicatorSystem> systemMap = configService.getIndicatorSystemByIds(configIds);

        return list.stream().map(e -> buildEvaluationRecordVO(e,scenarioMap,dataSets,systemMap))
                .filter(e -> e != null && (StringUtils.isEmpty(key) || e.getRecordDataName().contains(key)))
                .collect(Collectors.toList());
    }

    private EvaluationRecordVo buildEvaluationRecordVO(EvaluationRecord e, Map<Integer, ScenarioVo> scenarioMap, Map<Integer, DataSetInfo> dataSets, Map<Integer, IndicatorSystem> systemMap) {
        EvaluationRecordVo vo = BeanUtil.copyProperties(e, EvaluationRecordVo.class);

        scenarioMap.get(e.getConfigId());
        ScenarioVo scenario = scenarioMap.get(e.getConfigId());
        if (scenario != null) {
            vo.setScenarioName(scenario.getScenarioName());
        }
        //取数据集名称
        DataSetInfo dataSetInfo = dataSets.get(e.getConfigId());
        if (dataSetInfo == null) {
            //忽略数据
            return null;
        }
        //评估结果增加时间戳
        vo.setRecordDataName(dataSetInfo.getTaskName() + "-" + DateUtil.format(e.getRecordTime(), "yyyyMMddHHmmss") + "-" + dataSetInfo.getName());
        //指标体系名称、id
        IndicatorSystem system = systemMap.get(e.getConfigId());
        if (system != null) {
            vo.setIndicatorSystemId(system.getId());
            vo.setIndicatorSystemName(system.getName());
        }
        return vo;
    }

    @Override
    public EvaluationRecordVo getRecordVOById(Integer recordId) {
        EvaluationRecord evaluationRecord = getById(recordId);
        if (ObjectUtil.isNull(evaluationRecord)) {
            return null;
        }
        Integer configId = evaluationRecord.getConfigId();
        trainingEvaluationAccess.requireConfigAccess(configId);
        List<Integer> configIds = new ArrayList<>();
        configIds.add(configId);

        //配置id-想定
        Map<Integer, ScenarioVo> scenarioMap = configService.getScenarioMapByIds(configIds);
        //配置id-数据集
        Map<Integer, DataSetInfo> dataSets = configService.getDataSetByIds(configIds);
        //配置id-指标体系
        Map<Integer, IndicatorSystem> systemMap = configService.getIndicatorSystemByIds(configIds);
        return buildEvaluationRecordVO(evaluationRecord,scenarioMap,dataSets,systemMap);
    }
}
