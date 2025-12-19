package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.ExperimentDesign;
import com.vire.code.scenario.scenario.entity.model.ExperimentDesignBatchScenario;
import com.vire.code.scenario.scenario.entity.model.ExperimentFactor;
import com.vire.code.scenario.scenario.entity.model.ExperimentFactorDesign;
import com.vire.code.scenario.scenario.entity.vo.ExperimentDesignBatchVoToLc;
import com.vire.code.scenario.scenario.entity.vo.ExperimentDesignVo;
import com.vire.code.scenario.scenario.entity.vo.ExperimentDesignVoToLc;
import com.vire.code.scenario.scenario.mapper.ExperimentDesignBatchScenarioMapper;
import com.vire.code.scenario.scenario.service.IExperimentDesignService;
import com.vire.code.scenario.scenario.service.provider.ExperimentDesignBatchScenarioProvider;
import com.vire.code.scenario.scenario.service.provider.ExperimentDesignProvider;
import com.vire.code.scenario.scenario.service.provider.ExperimentFactorDesignProvider;
import com.vire.code.scenario.scenario.service.provider.ExperimentFactorProvider;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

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
    private ExperimentFactorProvider factorProvider;
    @Autowired
    private ExperimentFactorDesignProvider factorDesignProvider;
    @Autowired
    private ExperimentDesignBatchScenarioProvider designBatchScenarioProvider;
    @Autowired
    private ExperimentDesignBatchScenarioMapper experimentDesignBatchScenarioMapper;

    @Override
    public List<ExperimentDesignVo> list(long scenarioId, String startupFile, String searchKey) {
        List<ExperimentDesign> list = designProvider.lambdaQuery()
                .eq(ExperimentDesign::getScenarioId, scenarioId)
                .eq(ExperimentDesign::getStartupFile, startupFile)
                .eq(ExperimentDesign::getIsDelete, CommonConstants.FALSE)
                .like(StringUtils.isNoneBlank(searchKey), ExperimentDesign::getName, searchKey)
                .orderByAsc(ExperimentDesign::getId)
                .list();
        return BeanUtil.copyToList(list, ExperimentDesignVo.class);
    }

    @Override
    public ExperimentDesign addDesign(AddExperimentDesignPara para) {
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
        return design;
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


        List<ExperimentDesignBatchScenario> designBatchScenarioList = designBatchScenarioProvider.lambdaQuery()
                .eq(ExperimentDesignBatchScenario::getDesignId, designId).list();
        if (!CollectionUtils.isEmpty(designBatchScenarioList)) {
            designBatchScenarioProvider.lambdaUpdate()
                    .set(ExperimentDesignBatchScenario::getIsDelete, CommonConstants.TRUE)
                    .eq(ExperimentDesignBatchScenario::getDesignId, designId)
                    .update();
            log.info("多想定 - 删除方案,id:{},名称：{}", designId, design.getName());
        }

    }

    @Override
    public void editDesign(EditExperimentDesignPara para) {
        designProvider.lambdaUpdate()
                .set(ExperimentDesign::getName, para.getName())
                .set(ExperimentDesign::getDescription, para.getDescription())
                .eq(ExperimentDesign::getId, para.getId())
                .update();
    }

    @Override
    public void copyDesign(CopyExperimentDesignPara para) {
        //复制方案表
        Long oldDesignId = para.getId();
        ExperimentDesign oldDesign = designProvider.getById(oldDesignId);
        if (oldDesign == null) {
            throw new ServiceException("复制的方案不存在");
        }

        AddExperimentDesignPara addDesignPara = new AddExperimentDesignPara();
        BeanUtil.copyProperties(oldDesign, addDesignPara);
        addDesignPara.setName(para.getName());
        addDesignPara.setDescription(para.getDescription());
        ExperimentDesign newDesign = addDesign(addDesignPara);
        log.info("复制方案:{}", newDesign);
        //复制因子表
        List<ExperimentFactor> factorList = factorProvider.lambdaQuery()
                .eq(ExperimentFactor::getIsDelete, CommonConstants.FALSE)
                .eq(ExperimentFactor::getDesignId, oldDesignId)
                .list();
        if (factorList.isEmpty()) {
            log.info("复制方案因子表为空，跳过后续步骤");
            //因子表为空，不需要复制因子表和因子配置表
            return;
        }
        List<ExperimentFactor> newFactorList = BeanUtil.copyToList(factorList, ExperimentFactor.class);
        for (ExperimentFactor factor : newFactorList) {
            factor.setDesignId(newDesign.getId());
            factor.setId(null);
            factor.setCreatedBy(null);
            factor.setCreatedTime(null);
            factor.setUpdatedBy(null);
            factor.setUpdatedTime(null);
        }
        boolean copyFactor = factorProvider.saveBatch(newFactorList);
        log.info("复制因子表{}个:{}", newFactorList.size(), copyFactor);
        //复制因子配置表
        List<Long> factorIds = factorList.stream().map(ExperimentFactor::getId).collect(Collectors.toList());
        List<ExperimentFactorDesign> factorDesignList = factorDesignProvider.listByIds(factorIds);
        if (factorList.isEmpty()) {
            //不需要复制
            log.info("因子配置表为空，跳过");
            return;
        }
        List<ExperimentFactorDesign> newFactorDesignList = BeanUtil.copyToList(factorDesignList, ExperimentFactorDesign.class);
        for (int i = 0; i < newFactorDesignList.size(); i++) {
            ExperimentFactorDesign factorDesign = newFactorDesignList.get(i);
            ExperimentFactor newFactor = newFactorList.get(i);
            factorDesign.setFactorId(newFactor.getId());
            factorDesign.setCreatedBy(null);
            factorDesign.setCreatedTime(null);
            factorDesign.setUpdatedBy(null);
            factorDesign.setUpdatedTime(null);
        }
        boolean copyFactorDesign = factorDesignProvider.saveBatch(newFactorDesignList);
        log.info("复制因子配置表{}个:{}", newFactorDesignList.size(), copyFactorDesign);
    }

    @Override
    public ExperimentDesign addDesignToLc(AddExperimentDesignParaToLc para) {
        log.info("新增实验方案：{}", para);
        //检查名称是否重复
        Integer count = designProvider.lambdaQuery()
                .eq(ExperimentDesign::getIsDelete, CommonConstants.FALSE)
                .eq(ExperimentDesign::getName, para.getName())
                .count();
        if (count > 0) {
            throw new ServiceException("实验方案名称重复");
        }
        ExperimentDesign design = BeanUtil.copyProperties(para, ExperimentDesign.class);
        design.setIsDelete(CommonConstants.FALSE);
        design.setUserId(LoginUtil.currentUserId());
        designProvider.save(design);
        return design;
    }

    @Override
    public void editDesignToLc(EditExperimentDesignParaToLc para) {
        designProvider.lambdaUpdate()
                .set(ExperimentDesign::getName, para.getName())
                .set(ExperimentDesign::getDescription, para.getDescription())
                .set(ExperimentDesign::getDesignScenario, para.getDesignScenario())
                .set(ExperimentDesign::getScenarioId, para.getScenarioId())
                .set(ExperimentDesign::getStartupFile, para.getStartupFile())
                .eq(ExperimentDesign::getId, para.getId())
                .update();
    }

    @Override
    public void copyDesignToLc(CopyExperimentDesignParaToLc para) {
        //复制方案表
        Long oldDesignId = para.getId();
        ExperimentDesign oldDesign = designProvider.getById(oldDesignId);
        if (oldDesign == null) {
            throw new ServiceException("复制的方案不存在");
        }

        AddExperimentDesignParaToLc addDesignPara = new AddExperimentDesignParaToLc();
        BeanUtil.copyProperties(oldDesign, addDesignPara);
        addDesignPara.setName(para.getName());
        addDesignPara.setDescription(para.getDescription());
        addDesignPara.setDesignScenario(para.getDesignScenario());
        ExperimentDesign newDesign = addDesignToLc(addDesignPara);
        log.info("复制方案:{}", newDesign);
        //复制因子表
        List<ExperimentFactor> factorList = factorProvider.lambdaQuery()
                .eq(ExperimentFactor::getIsDelete, CommonConstants.FALSE)
                .eq(ExperimentFactor::getDesignId, oldDesignId)
                .list();
        if (factorList.isEmpty()) {
            log.info("复制方案因子表为空，跳过后续步骤");
            //因子表为空，不需要复制因子表和因子配置表
            return;
        }
        List<ExperimentFactor> newFactorList = BeanUtil.copyToList(factorList, ExperimentFactor.class);
        for (ExperimentFactor factor : newFactorList) {
            factor.setDesignId(newDesign.getId());
            factor.setId(null);
            factor.setCreatedBy(null);
            factor.setCreatedTime(null);
            factor.setUpdatedBy(null);
            factor.setUpdatedTime(null);
        }
        boolean copyFactor = factorProvider.saveBatch(newFactorList);
        log.info("复制因子表{}个:{}", newFactorList.size(), copyFactor);
        //复制因子配置表
        List<Long> factorIds = factorList.stream().map(ExperimentFactor::getId).collect(Collectors.toList());
        List<ExperimentFactorDesign> factorDesignList = factorDesignProvider.listByIds(factorIds);
        if (factorList.isEmpty()) {
            //不需要复制
            log.info("因子配置表为空，跳过");
            return;
        }
        List<ExperimentFactorDesign> newFactorDesignList = BeanUtil.copyToList(factorDesignList, ExperimentFactorDesign.class);
        for (int i = 0; i < newFactorDesignList.size(); i++) {
            ExperimentFactorDesign factorDesign = newFactorDesignList.get(i);
            ExperimentFactor newFactor = newFactorList.get(i);
            factorDesign.setFactorId(newFactor.getId());
            factorDesign.setCreatedBy(null);
            factorDesign.setCreatedTime(null);
            factorDesign.setUpdatedBy(null);
            factorDesign.setUpdatedTime(null);
        }
        boolean copyFactorDesign = factorDesignProvider.saveBatch(newFactorDesignList);
        log.info("复制因子配置表{}个:{}", newFactorDesignList.size(), copyFactorDesign);
    }

    @Override
    public List<ExperimentDesignVoToLc> listToLc(Long scenarioId, String searchKey) {
        LambdaQueryChainWrapper<ExperimentDesign> query = designProvider.lambdaQuery()
                .eq(ExperimentDesign::getIsDelete, CommonConstants.FALSE)
                .eq(ExperimentDesign::getUserId, LoginUtil.currentUserId())
                .like(StringUtils.isNoneBlank(searchKey), ExperimentDesign::getName, searchKey)
                .orderByAsc(ExperimentDesign::getId);
        if (scenarioId != null) {
            query = query.eq(ExperimentDesign::getScenarioId, scenarioId).or()
                    .isNull(ExperimentDesign::getScenarioId);
        }

        List<ExperimentDesign> list = query.list();
        return BeanUtil.copyToList(list, ExperimentDesignVoToLc.class);
    }

    @Override
    public void editDesignBatchToLc(EditExperimentDesignBatchParaToLc para) {
        EditExperimentDesignParaToLc experimentDesignPara = new EditExperimentDesignParaToLc();
        BeanUtil.copyProperties(para, experimentDesignPara);
        experimentDesignPara.setId(para.getDesignId());
        editDesignToLc(experimentDesignPara);

        experimentDesignBatchScenarioMapper.delete(new LambdaQueryWrapper<ExperimentDesignBatchScenario>()
                .eq(ExperimentDesignBatchScenario::getDesignId, para.getDesignId()));

        log.info("新增实验方案：{}", para);
        if (!CollectionUtils.isEmpty(para.getScenarioBatchList())) {
            for (EditExperimentDesignBatchParaToLc.ScenarioBatch batch : para.getScenarioBatchList()) {
                ExperimentDesignBatchScenario batchScenario = new ExperimentDesignBatchScenario();
                BeanUtil.copyProperties(para, batchScenario);
                batchScenario.setIsDelete(CommonConstants.FALSE);
                batchScenario.setDesignId(para.getDesignId());
                batchScenario.setScenarioId(batch.getScenarioId());
                batchScenario.setDesignScenario(batch.getDesignScenario());
                batchScenario.setStartupFile(batch.getStartupFile());
                batchScenario.setUserId(LoginUtil.currentUserId());
                designBatchScenarioProvider.save(batchScenario);
            }
        } else {
            ExperimentDesignBatchScenario batchScenario = new ExperimentDesignBatchScenario();
            BeanUtil.copyProperties(para, batchScenario);
            batchScenario.setIsDelete(CommonConstants.FALSE);
            batchScenario.setDesignId(para.getDesignId());
            batchScenario.setUserId(LoginUtil.currentUserId());
            designBatchScenarioProvider.save(batchScenario);
        }
    }

    @Override
    public void addDesignBatchToLc(EditExperimentDesignBatchParaToLc para) {
        AddExperimentDesignParaToLc paraToLc = new AddExperimentDesignParaToLc();
        BeanUtil.copyProperties(para, paraToLc);
        ExperimentDesign entity = addDesignToLc(paraToLc);

        log.info("新增实验方案：{}", para);
//        ExperimentDesign entity = designProvider.lambdaQuery().eq(ExperimentDesign::getIsDelete, CommonConstants.FALSE)
//                .eq(ExperimentDesign::getUserId, LoginUtil.currentUserId())
//                .eq(ExperimentDesign::getName, para.getName()).one();
        if (entity == null) {
            throw new ServiceException("未查到实验数据");
        }

        if (!CollectionUtils.isEmpty(para.getScenarioBatchList())) {
            for (EditExperimentDesignBatchParaToLc.ScenarioBatch batch : para.getScenarioBatchList()) {
                //检查想定下名称是否重复
                Integer count = designBatchScenarioProvider.lambdaQuery()
                        .eq(ExperimentDesignBatchScenario::getIsDelete, CommonConstants.FALSE)
                        .eq(ExperimentDesignBatchScenario::getScenarioId, batch.getScenarioId())
                        .eq(ExperimentDesignBatchScenario::getStartupFile, batch.getStartupFile())
                        .eq(ExperimentDesignBatchScenario::getUserId, LoginUtil.currentUserId())
                        .eq(ExperimentDesignBatchScenario::getName, para.getName())
                        .count();
                if (count > 0) {
                    throw new ServiceException(String.format("实验方案名称重复：%s，当前想定ID：%s", para.getName(), batch.getScenarioId()));
                }

                ExperimentDesignBatchScenario batchScenario = new ExperimentDesignBatchScenario();
                BeanUtil.copyProperties(para, batchScenario);
                batchScenario.setIsDelete(CommonConstants.FALSE);
                batchScenario.setDesignId(entity.getId());
                batchScenario.setScenarioId(batch.getScenarioId());
                batchScenario.setDesignScenario(batch.getDesignScenario());
                batchScenario.setStartupFile(batch.getStartupFile());
                batchScenario.setUserId(LoginUtil.currentUserId());
                designBatchScenarioProvider.save(batchScenario);
            }
        } else {
            ExperimentDesignBatchScenario batchScenario = new ExperimentDesignBatchScenario();
            BeanUtil.copyProperties(para, batchScenario);
            batchScenario.setIsDelete(CommonConstants.FALSE);
            batchScenario.setDesignId(entity.getId());
            batchScenario.setUserId(LoginUtil.currentUserId());
            designBatchScenarioProvider.save(batchScenario);
        }

    }

    @Override
    public List<ExperimentDesignBatchVoToLc> listBatchToLc(Long scenarioId, String searchKey) {
        LambdaQueryChainWrapper<ExperimentDesignBatchScenario> query = designBatchScenarioProvider.lambdaQuery()
                .eq(ExperimentDesignBatchScenario::getIsDelete, CommonConstants.FALSE)
                .eq(ExperimentDesignBatchScenario::getUserId, LoginUtil.currentUserId())
                .like(StringUtils.isNoneBlank(searchKey), ExperimentDesignBatchScenario::getName, searchKey)
                .orderByAsc(ExperimentDesignBatchScenario::getDesignId);
        if (scenarioId != null) {
            query = query.eq(ExperimentDesignBatchScenario::getScenarioId, scenarioId).or()
                    .isNull(ExperimentDesignBatchScenario::getScenarioId);
        }
        List<ExperimentDesignBatchVoToLc> voToLcs = new ArrayList<>();

        List<ExperimentDesignBatchScenario> list = query.list();

        Map<String, List<ExperimentDesignBatchScenario>> map = list.stream().collect(Collectors.groupingBy(ExperimentDesignBatchScenario::getName));
        for (Map.Entry<String, List<ExperimentDesignBatchScenario>> entry : map.entrySet()) {
            String key = entry.getKey();
            ExperimentDesignBatchVoToLc vo = new ExperimentDesignBatchVoToLc();

            List<ExperimentDesignBatchScenario> batchScenarios = map.get(key);
            ExperimentDesignBatchScenario batchScenario = batchScenarios.get(0);
            BeanUtil.copyProperties(batchScenario, vo);

            List<String> designScenarioList = batchScenarios.stream().map(ExperimentDesignBatchScenario::getDesignScenario).filter(Objects::nonNull).collect(Collectors.toList());
            List<ExperimentDesignBatchVoToLc.ScenarioBatch> designScenarioNewList = new ArrayList<>();
            if (!CollectionUtils.isEmpty(designScenarioList)) {
                for (String designScenario : designScenarioList) {
                    ExperimentDesignBatchVoToLc.ScenarioBatch scenarioBatch = new ExperimentDesignBatchVoToLc.ScenarioBatch();
                    scenarioBatch.setDesignScenario(designScenario);
                    designScenarioNewList.add(scenarioBatch);
                }
                vo.setScenarioBatchList(designScenarioNewList);
            } else {
                vo.setScenarioBatchList(new ArrayList<>());
            }
            voToLcs.add(vo);
        }
        return voToLcs;
    }

}
