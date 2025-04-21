package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.consts.ExperimentDesignMethod;
import com.vire.code.scenario.scenario.designgenerate.SimpleSetGenerator;
import com.vire.code.scenario.scenario.entity.dto.ExperimentDesignFactorFullDto;
import com.vire.code.scenario.scenario.entity.model.ExperimentFactor;
import com.vire.code.scenario.scenario.entity.model.ExperimentFactorDesign;
import com.vire.code.scenario.scenario.entity.model.ExperimentSimpleSet;
import com.vire.code.scenario.scenario.entity.vo.ExperimentSimpleSetVo;
import com.vire.code.scenario.scenario.service.provider.ExperimentFactorDesignProvider;
import com.vire.code.scenario.scenario.service.provider.ExperimentFactorProvider;
import com.vire.code.scenario.scenario.service.provider.ExperimentSimpleSetProvider;
import com.vire.code.scenario.scenario.entity.form.SimpleSetCreateFreePara;
import com.vire.code.scenario.scenario.entity.form.SimpleSetCreateFullDesignPara;
import com.vire.code.scenario.scenario.service.IExperimentSimpleSetService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/6 17:03
 */
@Service
@Transactional(rollbackFor = Exception.class)
@Slf4j
public class ExperimentSimpleSetServiceImpl implements IExperimentSimpleSetService {

    @Autowired
    private ExperimentSimpleSetProvider simpleSetProvider;

    @Autowired
    private ExperimentFactorProvider factorProvider;

    @Autowired
    private ExperimentFactorDesignProvider factorDesignProvider;

    /**
     * 方案id查询样本集
     *
     * @param designId 方案id
     */
    @Override
    public ExperimentSimpleSetVo getSimpleSetByDesignId(Long designId) {
        ExperimentSimpleSet simpleSet = simpleSetProvider.lambdaQuery()
                .eq(ExperimentSimpleSet::getIsDelete, CommonConstants.FALSE)
                .eq(ExperimentSimpleSet::getDesignId, designId)
                .one();
        if (simpleSet == null) {
            return new ExperimentSimpleSetVo();
        }
        return BeanUtil.copyProperties(simpleSet, ExperimentSimpleSetVo.class);
    }


    @Override
    public ExperimentSimpleSetVo createSimpleSetFullDesign(SimpleSetCreateFullDesignPara para) {
        List<ExperimentDesignFactorFullDto> factorList = getDesignFactor(para.getDesignId());
        //全面设计生成样本
        List<Map<String, Double>> valueList = SimpleSetGenerator.full(factorList);
        String values = JacksonUtil.toJsonStr(valueList);
        ExperimentSimpleSet simpleSet = createSimpleSet(para.getDesignId(), ExperimentDesignMethod.FULL, "{}", values, para.isPreview());
        return BeanUtil.copyProperties(simpleSet, ExperimentSimpleSetVo.class);
    }


    @Override
    public ExperimentSimpleSetVo createSimpleSetFreeDesign(SimpleSetCreateFreePara para) {
        if (para.getCount() != para.getValues().size()) {
            throw new ServiceException("水平值与样本集大小不一致");
        }
        HashMap<String, Object> methodParaMap = new HashMap<>();
        methodParaMap.put("count", para.getCount());
        String methodPara = JacksonUtil.toJsonStr(methodParaMap);
        List<Map<String, Object>> valueList = para.getValues();
        String values = JacksonUtil.toJsonStr(valueList);
        ExperimentSimpleSet simpleSet = createSimpleSet(para.getDesignId(), ExperimentDesignMethod.FREE, methodPara, values, para.isPreview());
        return BeanUtil.copyProperties(simpleSet, ExperimentSimpleSetVo.class);
    }

    private ExperimentSimpleSet createSimpleSet(Long designId, String method, String methodPara, String values, boolean preview) {
        //查询校验是否已经存在样本集
        ExperimentSimpleSet simpleSet = simpleSetProvider.lambdaQuery()
                .eq(ExperimentSimpleSet::getIsDelete, CommonConstants.FALSE)
                .eq(ExperimentSimpleSet::getDesignId, designId)
                .one();
        boolean insert = false;
        if (simpleSet == null) {
            insert = true;
            simpleSet = new ExperimentSimpleSet();
            simpleSet.setDesignId(designId);
        }
        simpleSet.setDesignMethod(method);
        simpleSet.setMethodParams(methodPara);
        simpleSet.setData(values);
        if (preview) {
            return simpleSet;
        }
        if (insert) {
            simpleSet.setIsDelete(CommonConstants.FALSE);
            simpleSetProvider.save(simpleSet);
        } else {
            simpleSetProvider.updateById(simpleSet);
        }
        return simpleSet;
    }

    private List<ExperimentDesignFactorFullDto> getDesignFactor(Long designId) {
        List<ExperimentFactor> factorList = factorProvider.lambdaQuery()
                .eq(ExperimentFactor::getIsDelete, CommonConstants.FALSE)
                .eq(ExperimentFactor::getDesignId, designId)
                .list();
        if (factorList.isEmpty()) {
            log.info("设计方案查询因子为空");
            return new ArrayList<>();
        }
        List<Long> factorIds = factorList.stream().map(ExperimentFactor::getId).collect(Collectors.toList());
        List<ExperimentFactorDesign> designList = factorDesignProvider.listByIds(factorIds);
        Map<Long, ExperimentFactorDesign> designMap = CommonUtil.toMap(designList, ExperimentFactorDesign::getFactorId);

        List<ExperimentDesignFactorFullDto> list = BeanUtil.copyToList(factorList, ExperimentDesignFactorFullDto.class);
        for (ExperimentDesignFactorFullDto full : list) {
            ExperimentFactorDesign design = designMap.get(full.getId());
            if (design == null) {
                continue;
            }
            BeanUtil.copyProperties(full, design, CopyOptions.create().setOverride(false));
            double[] values = JacksonUtil.readValue(design.getData(), double[].class);
            full.setValues(values);
        }
        list.sort(Comparator.comparing(ExperimentDesignFactorFullDto::getOrderNum));
        return list;
    }


}
