package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.service.provider.ExperimentDesignProvider;
import com.vire.code.scenario.scenario.service.provider.ExperimentSimpleSetProvider;
import com.vire.code.scenario.scenario.entity.form.AddExperimentDesignPara;
import com.vire.code.scenario.scenario.entity.model.ExperimentDesign;
import com.vire.code.scenario.scenario.entity.vo.ExperimentDesignVo;
import com.vire.code.scenario.scenario.service.IExperimentDesignService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/5 16:55
 */
@Transactional(rollbackFor = Exception.class)
@Service
@Slf4j
public class ExperimentDesignServiceImpl implements IExperimentDesignService {
    @Autowired
    private ExperimentDesignProvider designProvider;
    @Autowired
    private ExperimentSimpleSetProvider simpleSetProvider;

    @Override
    public List<ExperimentDesignVo> list(long scenarioId, String startupFile, String searchKey) {
        List<ExperimentDesign> list = designProvider.lambdaQuery()
                .eq(ExperimentDesign::getScenarioId, scenarioId)
                .eq(ExperimentDesign::getStartupFile, startupFile)
                .eq(ExperimentDesign::getIsDelete, CommonConstants.FALSE)
                .like(StringUtils.isNoneBlank(searchKey), ExperimentDesign::getName, searchKey)
                .orderByAsc(ExperimentDesign::getCreatedTime)
                .list();
        return BeanUtil.copyToList(list, ExperimentDesignVo.class);
    }

    @Override
    public void addDesign(AddExperimentDesignPara para) {
        log.info("新增实验方案：{}", para);
        //检查想定下名称是否重复
        Integer count = designProvider.lambdaQuery()
                .eq(ExperimentDesign::getIsDelete, CommonConstants.FALSE)
                .eq(ExperimentDesign::getScenarioId, para.getScenarioId())
                .eq(ExperimentDesign::getStartupFile, para.getStartupFile())
                .eq(ExperimentDesign::getName, para.getName())
                .count();
        if (count > 0) {
            throw new ServiceException("实验方案名称重复");
        }
        ExperimentDesign design = BeanUtil.copyProperties(para, ExperimentDesign.class);
        design.setIsDelete(CommonConstants.FALSE);
        designProvider.save(design);
    }

    @Override
    public void delDesignById(long designId) {
        ExperimentDesign design = designProvider.getById(designId);
        if (design == null) {
            log.info("删除方案不存在,id:{}", designId);
            throw new ServiceException("删除的方案不存在");
        }
        designProvider.lambdaUpdate()
                .set(ExperimentDesign::getIsDelete, CommonConstants.TRUE)
                .eq(ExperimentDesign::getId, designId)
                .update();
        log.info("删除方案,id:{},名称：{}", designId, design.getName());
    }

}
