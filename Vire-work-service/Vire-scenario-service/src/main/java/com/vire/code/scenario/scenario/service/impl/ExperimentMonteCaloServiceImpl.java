package com.vire.code.scenario.scenario.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.scenario.entity.form.ExperimentMonteCaloSaveRequest;
import com.vire.code.scenario.scenario.entity.model.ExperimentMonteCalo;
import com.vire.code.scenario.scenario.entity.vo.ExperimentMonteCaloInfoVO;
import com.vire.code.scenario.scenario.mapper.ExperimentMonteCaloMapper;
import com.vire.code.scenario.scenario.service.IExperimentMonteCaloService;
import com.vire.code.scenario.scenario.service.IScenarioService;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import org.springframework.stereotype.Service;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * <p>
 * 实验设计蒙特卡洛参数服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-28 10:21:06
 */
@Service
public class ExperimentMonteCaloServiceImpl extends ServiceImpl<ExperimentMonteCaloMapper, ExperimentMonteCalo> implements IExperimentMonteCaloService {

    @Resource
    private IScenarioService scenarioService;


    @Override
    public ExperimentMonteCaloInfoVO getInfo(Long designId,Long scenarioId) {
        ExperimentMonteCalo experimentMonteCalo = getExperimentMonteCalo(designId, scenarioId);
        return BeanUtil.toBean(experimentMonteCalo,ExperimentMonteCaloInfoVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdate(ExperimentMonteCaloSaveRequest request) {
        ExperimentMonteCalo experimentMonteCaloInfo = getExperimentMonteCalo(request.getDesignId(), request.getScenarioId());
        ExperimentMonteCalo experimentMonteCalo = BeanUtil.toBean(request,ExperimentMonteCalo.class);

        if (ObjectUtil.isNotNull(experimentMonteCaloInfo)) {
            experimentMonteCalo.setId(experimentMonteCaloInfo.getId());
        }

        saveOrUpdate(experimentMonteCalo);

        // 调用 C++ 写入文件
        int nativeId = ScenarioCacheUtil.getNativeId(request.getScenarioEditId());
        String dataJSON = JSON.toJSONString(request);
        ScenarioNativeUtil.getInstance().SetMonteCarloParams(nativeId,dataJSON);
        scenarioService.saveToFile(request.getScenarioEditId());

    }


    private ExperimentMonteCalo getExperimentMonteCalo(Long designId,Long scenarioId) {
        LambdaQueryWrapper<ExperimentMonteCalo> queryWrapper = buildLambdaQueryWrapper(designId, scenarioId);
        return getOne(queryWrapper);
    }

    private LambdaQueryWrapper<ExperimentMonteCalo> buildLambdaQueryWrapper(Long designId,Long scenarioId) {
        return Wrappers.lambdaQuery(ExperimentMonteCalo.class)
                .eq(ExperimentMonteCalo::getDesignId, designId)
                .eq(ExperimentMonteCalo::getScenarioId, scenarioId);
    }
}
