package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.consts.Constants;
import com.vire.code.scenario.scenario.consts.FactorScope;
import com.vire.code.scenario.scenario.designgenerate.DesignGenerator;
import com.vire.code.scenario.scenario.entity.dto.MultiSimpleParamDto;
import com.vire.code.scenario.scenario.entity.form.AddExperimentFactorPara;
import com.vire.code.scenario.scenario.entity.form.EditExperimentFactorPara;
import com.vire.code.scenario.scenario.entity.form.GenerateExperimentFactorDataPara;
import com.vire.code.scenario.scenario.entity.form.ModuleParam;
import com.vire.code.scenario.scenario.entity.model.ExperimentFactor;
import com.vire.code.scenario.scenario.entity.model.ExperimentFactorDesign;
import com.vire.code.scenario.scenario.entity.vo.ExperimentFactorFullVo;
import com.vire.code.scenario.scenario.entity.vo.ExperimentParamListVo;
import com.vire.code.scenario.scenario.service.IExperimentFactorService;
import com.vire.code.scenario.scenario.service.provider.ExperimentFactorDesignProvider;
import com.vire.code.scenario.scenario.service.provider.ExperimentFactorProvider;
import com.vire.code.scenario.scenario.service.provider.ModuleParamProvider;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/6 9:58
 */
@Service
@Transactional(rollbackFor = Exception.class)
@Slf4j
public class ExperimentFactorServiceImpl implements IExperimentFactorService {

    @Autowired
    private ExperimentFactorProvider factorProvider;

    @Autowired
    private ExperimentFactorDesignProvider factorDesignProvider;

    @Autowired
    private ModuleParamProvider moduleParamProvider;

    /**
     * 添加因子到实验方案
     */
    @Override
    public void addFactorToDesign(AddExperimentFactorPara para) {
        //检查实验方案下因子名称是否重复添加
        Integer count = factorProvider.lambdaQuery()
                .eq(ExperimentFactor::getIsDelete, CommonConstants.FALSE)
                .eq(ExperimentFactor::getDesignId, para.getDesignId())
                .eq(ExperimentFactor::getName, para.getName())
                .count();
        if (count > 0) {
            throw new ServiceException("因子名称重复");
        }

        Integer count2 = factorProvider.lambdaQuery()
                .eq(ExperimentFactor::getIsDelete, CommonConstants.FALSE)
                .eq(ExperimentFactor::getDesignId, para.getDesignId())
                .eq(ExperimentFactor::getPlatformName, para.getPlatformName())
                .eq(ExperimentFactor::getParamName, para.getParamName())
                .count();
        if (count2 > 0) {
            throw new ServiceException("因子已经添加");
        }

        //默认放置在最后
        ExperimentFactor maxFactor = factorProvider.lambdaQuery()
                .eq(ExperimentFactor::getIsDelete, CommonConstants.FALSE)
                .eq(ExperimentFactor::getDesignId, para.getDesignId())
                .orderByDesc(ExperimentFactor::getOrderNum)
                .list()
                .stream()
                .findFirst()
                .orElse(null);
        int maxOrder = maxFactor == null ? 1 : maxFactor.getOrderNum() + 1;

        ExperimentFactor factor = BeanUtil.copyProperties(para, ExperimentFactor.class);
        factor.setOrderNum(maxOrder);
        factor.setIsDelete(0);
        factorProvider.save(factor);
    }

    /**
     * 编辑因子
     */
    @Override
    public void editFactorToDesign(EditExperimentFactorPara para) {
        ExperimentFactor factor = factorProvider.getById(para.getId());
        if (factor == null) {
            log.info("编辑的因子不存在,id:{}", para.getId());
            throw new ServiceException("编辑的因子不存在");
        }
        ExperimentFactor newFactor = BeanUtil.copyProperties(para, ExperimentFactor.class);
        //检查因子名称是否存在，如果已经存在，默认修改为 平台名称_属性名_factorId
        Integer count = factorProvider.lambdaQuery()
                .eq(ExperimentFactor::getIsDelete, CommonConstants.FALSE)
                .eq(ExperimentFactor::getName, newFactor.getName())
                .eq(ExperimentFactor::getDesignId, factor.getDesignId())
                .ne(ExperimentFactor::getId, factor.getId())
                .count();
        if (count > 0) {
            throw new ServiceException("因子名称重复");
        }
        factorProvider.updateById(newFactor);
    }


    /**
     * 根据设计方法及参数生成数据
     */
    @Override
    public List<Double> generateData(long factorId, String method, Map<String, Object> methodPara) {
        ExperimentFactor factor = factorProvider.getById(factorId);
        if (factor == null) {
            throw new ServiceException("因子不存在");
        }
        log.info("获取生成的参数,factorId:{},dataType:{},method：{}, para:{}", factorId, factor.getParamType(), method, methodPara);
        return DesignGenerator.generateData(factor.getParamType(), method, methodPara);
    }

    /**
     * 设置因子设计方法及参数，生成数据
     */
    @Override
    public void setFactorsDesign(List<GenerateExperimentFactorDataPara> paras) {
        for (GenerateExperimentFactorDataPara para : paras) {
            log.info("设置因子,id:{},method:{},para:{}", para.getFactorId(), para.getMethod(), para.getMethodPara());
            ExperimentFactorDesign factorDesign = factorDesignProvider.lambdaQuery()
                    .eq(ExperimentFactorDesign::getIsDelete, CommonConstants.FALSE)
                    .eq(ExperimentFactorDesign::getFactorId, para.getFactorId())
                    .one();
            boolean insert = false;
            if (factorDesign == null) {
                insert = true;
                factorDesign = new ExperimentFactorDesign();
                factorDesign.setFactorId(para.getFactorId());
                factorDesign.setIsDelete(0);
            }
            factorDesign.setDesignMethod(para.getMethod());
            ExperimentFactor factor = factorProvider.getById(para.getFactorId());
            if (factor == null) {
                throw new ServiceException("因子不存在");
            }
            List<Double> data = DesignGenerator.generateData(factor.getParamType(), para.getMethod(), para.getMethodPara());
            String values = JacksonUtil.toJsonStr(data);
            factorDesign.setData(values);
            if (insert) {
                log.info("新增因子设计:{}", factorDesign);
                factorDesignProvider.save(factorDesign);
            } else {
                log.info("更新因子设计：{}", factorDesign);
                factorDesignProvider.updateById(factorDesign);
            }
        }

    }

    @Override
    public List<ExperimentFactorFullVo> getDesignFactors(Long designId) {
        List<ExperimentFactor> factorList = factorProvider.lambdaQuery()
                .eq(ExperimentFactor::getIsDelete, CommonConstants.FALSE)
                .eq(ExperimentFactor::getDesignId, designId)
                .list();
        if (factorList.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> factorIds = factorList.stream().map(ExperimentFactor::getId).collect(Collectors.toList());
        List<ExperimentFactorDesign> designList = factorDesignProvider.listByIds(factorIds);
        Map<Long, ExperimentFactorDesign> designMap = CommonUtil.toMap(designList, ExperimentFactorDesign::getFactorId);

        List<ExperimentFactorFullVo> fullVos = BeanUtil.copyToList(factorList, ExperimentFactorFullVo.class);
        for (ExperimentFactorFullVo fullVo : fullVos) {
            ExperimentFactorDesign design = designMap.get(fullVo.getId());
            if (design == null) {
                continue;
            }
            BeanUtil.copyProperties(design, fullVo, CopyOptions.create().setOverride(false));
        }
        fullVos.sort(Comparator.comparing(ExperimentFactorFullVo::getOrderNum));
        return fullVos;
    }

    @Override
    public List<ExperimentParamListVo> getParamListFromPlatform(String scenarioEditId, String startupFile, String platformName) {
        String res = ScenarioNativeUtil.getInstance().GetMulitSampleParam(ScenarioCacheUtil.getNativeId(scenarioEditId));
        MultiSimpleParamDto paramDto = LibResultUtil.handleObject(res, MultiSimpleParamDto.class);
        List<MultiSimpleParamDto.PlatParamObj> list = paramDto.getPlatParam();
        MultiSimpleParamDto.PlatParamObj findObj = null;
        for (MultiSimpleParamDto.PlatParamObj obj : list) {
            if (obj.getPlatName().equals(platformName)) {
                findObj = obj;
                break;
            }
        }
        if (findObj == null) {
            log.info("查找平台参数失败，找不到这个平台，platformName:{}", platformName);
            return new ArrayList<>();
        }
        List<ModuleParam> paramList = moduleParamProvider.lambdaQuery()
                .eq(ModuleParam::getModule, Constants.MODULE_PARAM_PLATFORM)
                .list();
        Map<String, ModuleParam> nameLabelMap = CommonUtil.toMap(paramList, ModuleParam::getName);
        ArrayList<ExperimentParamListVo> factorVos = new ArrayList<>();
        for (MultiSimpleParamDto.PlatParam param : findObj.getPlatParam()) {
            ExperimentParamListVo vo = new ExperimentParamListVo();
            vo.setParamName(param.getParaName());
            vo.setParamUnit(param.getParaUnit());
            vo.setPlatformName(platformName);
            vo.setScope(FactorScope.ENTITY);
            ModuleParam moduleParam = nameLabelMap.get(vo.getParamName());
            if (moduleParam != null) {
                vo.setValueType(moduleParam.getValueType());
                vo.setLabel(moduleParam.getLabel());
            }
            //TODO 暂无
//            vo.setPlattypeName();
            factorVos.add(vo);
        }
        return factorVos;
    }

    @Override
    public List<ExperimentParamListVo> getMacroParamList(String scenarioEditId, String startupFile) {
        String res = ScenarioNativeUtil.getInstance().GetMulitSampleParam(ScenarioCacheUtil.getNativeId(scenarioEditId));
        MultiSimpleParamDto paramDto = LibResultUtil.handleObject(res, MultiSimpleParamDto.class);
        List<MultiSimpleParamDto.MacroParam> list = paramDto.getMacroParam();
        ArrayList<ExperimentParamListVo> factorVos = new ArrayList<>();
        for (MultiSimpleParamDto.MacroParam param : list) {
            ExperimentParamListVo vo = new ExperimentParamListVo();
            vo.setParamName(param.getMacroName());
            vo.setParamUnit("");
            vo.setPlatformName("");
            vo.setScope(FactorScope.MACRO);
            vo.setValueType(Constants.MACRO_VALUE_TYPE);
            //TODO 暂无
//            vo.setPlattypeName();
            factorVos.add(vo);
        }
        return factorVos;
    }

    @Override
    public void deleteFactorFromDesign(Long factorId) {
        ExperimentFactor factor = new ExperimentFactor();
        factor.setId(factorId);
        factor.setIsDelete(CommonConstants.TRUE);
        factorProvider.updateById(factor);
    }

}
