package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.func.LambdaUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.base.utils.TreeUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.consts.Constants;
import com.vire.code.scenario.scenario.consts.FactorScope;
import com.vire.code.scenario.scenario.designgenerate.DesignGenerator;
import com.vire.code.scenario.scenario.entity.dto.MultiSimpleParamDto;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.ExperimentDesign;
import com.vire.code.scenario.scenario.entity.model.ExperimentFactor;
import com.vire.code.scenario.scenario.entity.model.ExperimentFactorDesign;
import com.vire.code.scenario.scenario.entity.vo.ExperimentFactorFullVo;
import com.vire.code.scenario.scenario.entity.vo.ExperimentParamGroupVo;
import com.vire.code.scenario.scenario.entity.vo.ExperimentParamListVo;
import com.vire.code.scenario.scenario.enums.experiment.*;
import com.vire.code.scenario.scenario.service.IExperimentFactorService;
import com.vire.code.scenario.scenario.service.IPlatformService;
import com.vire.code.scenario.scenario.service.provider.ExperimentDesignProvider;
import com.vire.code.scenario.scenario.service.provider.ExperimentFactorDesignProvider;
import com.vire.code.scenario.scenario.service.provider.ExperimentFactorProvider;
import com.vire.code.scenario.scenario.service.provider.ModuleParamProvider;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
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
    private ExperimentDesignProvider designProvider;

    @Autowired
    private ModuleParamProvider moduleParamProvider;


    @Autowired
    private IPlatformService platformService;

    /**
     * 添加因子到实验方案
     */
    @Override
    public void addFactorToDesign(AddExperimentFactorPara para) {

        Integer count1 = factorProvider.lambdaQuery()
                .eq(ExperimentFactor::getIsDelete, CommonConstants.FALSE)
                .eq(ExperimentFactor::getDesignId, para.getDesignId())
                .eq(ExperimentFactor::getPlatformName, para.getPlatformName())
                .eq(ExperimentFactor::getComponentName, para.getComponentName())
                .eq(ExperimentFactor::getParamName, para.getParamName())
                .count();
        if (count1 > 0) {
            throw new ServiceException("因子已经添加");
        }

        //检查实验方案下因子名称是否重复添加
        Integer count2 = factorProvider.lambdaQuery()
                .eq(ExperimentFactor::getIsDelete, CommonConstants.FALSE)
                .eq(ExperimentFactor::getDesignId, para.getDesignId())
                .eq(ExperimentFactor::getName, para.getName())
                .count();
        if (count2 > 0) {
            throw new ServiceException("因子名称重复");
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
        if (StringUtils.isEmpty(factor.getNameZh())) {
            List<TreeUtil.Node<Object>> paramTree = getParamTree(para.getScenarioEditId());
            TreeUtil.walk(paramTree, (path, node) -> {
                Map<String, Object> map = JacksonUtil.beanToMap(node.getNodeValue());
                String pathFiledName = LambdaUtil.getFieldName(ExperimentParamListVo::getPathName);
                if (map.containsKey(pathFiledName) && Objects.equals(map.get(pathFiledName), para.getName())) {
                    //找到参数
                    ExperimentParamListVo nodeValue = (ExperimentParamListVo) node.getNodeValue();
                    factor.setNameZh(nodeValue.getPathNameZh());
                    return false;
                }
                return true;
            });
        }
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
    public double[] generateData(long factorId, ExperimentFactorMethod method, Map<String, Object> methodPara) {
        ExperimentFactor factor = factorProvider.getById(factorId);
        if (factor == null) {
            throw new ServiceException("因子不存在");
        }
        if (Objects.equals(factor.getType(), FactorType.RANDOM.name())) {
            throw new ServiceException("随机因子不能生成数据");
        }
        log.info("获取生成的参数,factorId:{},dataType:{},method：{}, para:{}", factorId, factor.getParamType(), method, methodPara);
        return DesignGenerator.generateData(DataType.fromString(factor.getParamType()), method, methodPara);
    }

    /**
     * 设置因子设计方法及参数，生成数据(随机因子不生成数据)
     */
    @Override
    public void setFactorsDesign(List<GenerateExperimentFactorDataPara> paras) {
        for (GenerateExperimentFactorDataPara para : paras) {
            ExperimentFactor factor = factorProvider.getById(para.getFactorId());
            if (factor == null) {
                throw new ServiceException("因子不存在");
            }
            ExperimentDesign experimentDesign = designProvider.getById(factor.getDesignId());
            if (experimentDesign == null) {
                log.error("找不到实验方案，factorId:{}, designId：{}", factor.getId(), factor.getDesignId());
                throw new ServiceException("找不到实验方案");
            }
            ExperimentDesignMethod designMethod = experimentDesign.getDesignMethod();
            //2K和田口 始终使用 等间隔均匀设计方法，响应曲面设计不直接生成水平值
            switch (designMethod) {
                case FULL_2K:
                    para.setMethod(ExperimentFactorMethod.UNIFORM_INTERVAL_DESIGN.name());
                    para.getMethodPara().put("count", 2);
                    break;
                case FULL_3K:
                    para.setMethod(ExperimentFactorMethod.UNIFORM_INTERVAL_DESIGN.name());
                    para.getMethodPara().put("count", 3);
                    break;
                case RESPONSE_SURFACE:
                    para.setMethod(ExperimentFactorMethod.NONE.name());
                default:
                    break;
            }

            //过滤多余的参数
            filterParams(para.getMethod(), para.getMethodPara());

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
            String methodParamsStr = JacksonUtil.toJsonStr(para.getMethodPara());
            factorDesign.setMethodParams(methodParamsStr);
            if (factor.getType().equals(FactorType.NORMAL.name())) {
                ExperimentFactorMethod method;
                try {
                    method = ExperimentFactorMethod.valueOf(para.getMethod());
                } catch (Exception e) {
                    throw new ServiceException("设计方法不支持：" + para.getMethod());
                }
                double[] data;
                if (para.getData() == null || para.getData().length == 0) {
                    data = DesignGenerator.generateData(DataType.fromString(factor.getParamType()), method, para.getMethodPara());
                } else {
                    data = para.getData();
                }
                String values = JacksonUtil.toJsonStr(data);
                factorDesign.setData(values);
            } else {
                try {
                    ExperimentFactorRandomMethod.valueOf(para.getMethod());
                } catch (Exception e) {
                    throw new ServiceException("随机方法不支持：" + para.getMethod());
                }
            }

            if (insert) {
                log.info("新增因子设计:{}", factorDesign);
                factorDesignProvider.save(factorDesign);
            } else {
                log.info("更新因子设计：{}", factorDesign);
                factorDesignProvider.updateById(factorDesign);
            }
        }

    }

    private void filterParams(String method, Map<String, Object> methodPara) {
        if (StringUtils.isEmpty(method)
                || Objects.equals(ExperimentFactorMethod.NONE.name(), method)
                || Objects.equals(ExperimentFactorRandomMethod.NORMAL_DIST.name(), method)
                || Objects.equals(ExperimentFactorRandomMethod.UNIFORM_DIST.name(), method)) {
            return;
        }
        List<String> allowKeys = Collections.emptyList();
        try {
            ExperimentFactorMethod factorMethod = ExperimentFactorMethod.valueOf(method);
            switch (factorMethod) {
                case UNIFORM_INTERVAL_DESIGN:
                    allowKeys = Arrays.asList("min", "max", "count");
                    break;
                case EQUAL_INTERVAL_DESIGN:
                    allowKeys = Arrays.asList("base", "count", "interval");
                    break;
                case FREE:
                    allowKeys = Collections.singletonList("data");
                    break;
            }
        } catch (IllegalArgumentException ignored) {
        }
        List<String> needRemoveKeys = new ArrayList<>();
        for (Map.Entry<String, Object> entry : methodPara.entrySet()) {
            if (!allowKeys.contains(entry.getKey())) {
                needRemoveKeys.add(entry.getKey());
            }
        }
        for (String needRemoveKey : needRemoveKeys) {
            methodPara.remove(needRemoveKey);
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

        for (ExperimentFactorFullVo fullVo : fullVos) {
            if (fullVo.getName().contains("azimuth")) {
                fullVo.setParamName("azimuth");
                continue;
            }
            if (fullVo.getName().contains("distance")) {
                fullVo.setParamName("distance");
            }
        }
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
    public JsonNode getMulitSampleScenarioParam(String scenarioEditId) {
        String res = ScenarioNativeUtil.getInstance().GetMulitSampleScenarioParam(ScenarioCacheUtil.getNativeId(scenarioEditId));
        return LibResultUtil.handleObject(res, JsonNode.class);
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
    public void deleteFactorFromDesign(List<Long> factorIds) {
        if (CollectionUtil.isNotEmpty(factorIds)) {
            factorProvider.lambdaUpdate()
                    .eq(ExperimentFactor::getIsDelete, CommonConstants.FALSE)
                    .in(ExperimentFactor::getId, factorIds)
                    .set(ExperimentFactor::getIsDelete, CommonConstants.TRUE)
                    .update();
        }
    }

    @Override
    public List<TreeUtil.Node<Object>> getParamTree(String scenarioEditId) {
        int nativeId = ScenarioCacheUtil.getNativeId(scenarioEditId);
        String res = ScenarioNativeUtil.getInstance().GetMulitSampleParam(nativeId);
        MultiSimpleParamDto paramDto = LibResultUtil.handleObject(res, MultiSimpleParamDto.class);

        //宏参数
        TreeUtil.Node<Object> macroRootNode = getMacroRootNode(paramDto);

        //添加环境参数
        //List<TreeUtil.Node<Object>> envRootNodeList = getEnvironmentRootNode();

        //平台
        TreeUtil.Node<Object> platformRootNode = getPlatformRootNode(scenarioEditId, paramDto);

        //添加到结果
        List<TreeUtil.Node<Object>> treeList = new ArrayList<>();
        treeList.add(macroRootNode);
        //treeList.add(envRootNode);
        treeList.add(platformRootNode);

        return treeList;
    }

    @Override
    public void addAllFactorInDesign(AddAllExperimentFactorPara para) {
        List<ExperimentFactor> allAddedFactors = factorProvider.lambdaQuery()
                .eq(ExperimentFactor::getIsDelete, CommonConstants.FALSE)
                .eq(ExperimentFactor::getDesignId, para.getDesignId())
                .list();

        //获取最大排序
        int maxOrderNum = allAddedFactors.stream().mapToInt(ExperimentFactor::getOrderNum).max().orElse(0);

        //获取参数树
        List<TreeUtil.Node<Object>> paramTree = getParamTree(para.getScenarioEditId());
        HashMap<String, ExperimentParamListVo> nameMap = new HashMap<>();
        TreeUtil.walk(paramTree, (path, node) -> {
            if (node.getNodeValue() instanceof ExperimentParamListVo) {
                ExperimentParamListVo nodeValue = (ExperimentParamListVo) node.getNodeValue();
                nameMap.put(nodeValue.getPathName(), nodeValue);
            }
            return true;
        });

        HashSet<String> needDeleteNameSet = new HashSet<>();
        for (ExperimentFactor factor : allAddedFactors) {
            boolean noneMatch = para.getFactors().stream().noneMatch(f -> Objects.equals(f.getName(), factor.getName()));
            if (noneMatch) {
                //之前添加，现在没有了，需要删除
                needDeleteNameSet.add(factor.getName());
            }
        }
        if (needDeleteNameSet.size() > 0) {
            log.info("删除字段：{}", needDeleteNameSet);
            factorProvider.lambdaUpdate()
                    .eq(ExperimentFactor::getIsDelete, CommonConstants.FALSE)
                    .eq(ExperimentFactor::getDesignId, para.getDesignId())
                    .in(ExperimentFactor::getName, needDeleteNameSet)
                    .set(ExperimentFactor::getIsDelete, CommonConstants.TRUE)
                    .update();
        }

        Set<String> addedFactorName = para.getFactors().stream()
                .map(AddAllExperimentFactorPara.Item::getName)
                .collect(Collectors.toSet());
        //检查名称重复
        if (addedFactorName.size() < para.getFactors().size()) {
            throw new ServiceException("名称重复");
        }

        for (AddAllExperimentFactorPara.Item item : para.getFactors()) {
            boolean anyMatch = allAddedFactors.stream().anyMatch(added ->
                    Objects.equals(item.getName(), added.getName()));
            if (anyMatch) {
                //重复添加
                continue;
            }

            //之前没有添加，需要添加的
            ExperimentParamListVo experimentParamListVo = nameMap.get(item.getPathName());
            if (experimentParamListVo == null) {
                log.error("找不到因子{}", item.getPathName());
                throw new ServiceException("找不到这个因子路径");
            }
            ExperimentFactor factor = BeanUtil.copyProperties(item, ExperimentFactor.class);
            BeanUtil.copyProperties(experimentParamListVo, factor, CopyOptions.create().setIgnoreNullValue(true).setOverride(false));
            factor.setParamType(experimentParamListVo.getValueType());
            factor.setDesignId(para.getDesignId());
            //默认放置在最后
            maxOrderNum += 1;
            factor.setOrderNum(maxOrderNum);

            factor.setIsDelete(0);
            if (StringUtils.isEmpty(factor.getNameZh())) {
                factor.setNameZh(experimentParamListVo.getPathNameZh());
            }
            factorProvider.save(factor);
        }

    }

    @Override
    public void addAllFactorInDesignToLc(AddAllExperimentFactorParaToLc para) {
        List<ExperimentFactor> allAddedFactors = factorProvider.lambdaQuery()
                .eq(ExperimentFactor::getIsDelete, CommonConstants.FALSE)
                .eq(ExperimentFactor::getDesignId, para.getDesignId())
                .list();

        //获取最大排序
        int maxOrderNum = allAddedFactors.stream().mapToInt(ExperimentFactor::getOrderNum).max().orElse(0);

        //获取参数树
        List<TreeUtil.Node<Object>> paramTree = getParamTreeToLc();
        HashMap<String, ExperimentParamListVo> nameMap = new HashMap<>();
        TreeUtil.walk(paramTree, (path, node) -> {
            if (node.getNodeValue() instanceof ExperimentParamListVo) {
                ExperimentParamListVo nodeValue = (ExperimentParamListVo) node.getNodeValue();
                nameMap.put(nodeValue.getPathName(), nodeValue);
            }
            return true;
        });

        HashSet<String> needDeleteNameSet = new HashSet<>();
        for (ExperimentFactor factor : allAddedFactors) {
            boolean noneMatch = para.getFactors().stream().noneMatch(f -> Objects.equals(f.getName(), factor.getName()));
            if (noneMatch) {
                //之前添加，现在没有了，需要删除
                needDeleteNameSet.add(factor.getName());
            }
        }
        if (needDeleteNameSet.size() > 0) {
            log.info("删除字段：{}", needDeleteNameSet);
            factorProvider.lambdaUpdate()
                    .eq(ExperimentFactor::getIsDelete, CommonConstants.FALSE)
                    .eq(ExperimentFactor::getDesignId, para.getDesignId())
                    .in(ExperimentFactor::getName, needDeleteNameSet)
                    .set(ExperimentFactor::getIsDelete, CommonConstants.TRUE)
                    .update();
        }

        Set<String> addedFactorName = para.getFactors().stream()
                .map(AddAllExperimentFactorParaToLc.Item::getName)
                .collect(Collectors.toSet());
        //检查名称重复
        if (addedFactorName.size() < para.getFactors().size()) {
            throw new ServiceException("名称重复");
        }

        for (AddAllExperimentFactorParaToLc.Item item : para.getFactors()) {
            boolean anyMatch = allAddedFactors.stream().anyMatch(added ->
                    Objects.equals(item.getName(), added.getName()));
            if (anyMatch) {
                //重复添加
                continue;
            }

            //之前没有添加，需要添加的
            ExperimentParamListVo experimentParamListVo = nameMap.get(item.getPathName());
            if (experimentParamListVo == null) {
                log.error("找不到因子{}", item.getPathName());
                throw new ServiceException("找不到这个因子路径");
            }
            ExperimentFactor factor = BeanUtil.copyProperties(item, ExperimentFactor.class);
            BeanUtil.copyProperties(experimentParamListVo, factor, CopyOptions.create().setIgnoreNullValue(true).setOverride(false));
            factor.setParamType(experimentParamListVo.getValueType());
            factor.setDesignId(para.getDesignId());
            //默认放置在最后
            maxOrderNum += 1;
            factor.setOrderNum(maxOrderNum);

            factor.setIsDelete(0);
            if (StringUtils.isEmpty(factor.getNameZh())) {
                factor.setNameZh(experimentParamListVo.getPathNameZh());
            }
            factorProvider.save(factor);
        }
    }

    @Override
    public List<TreeUtil.Node<Object>> getParamTreeToLc() {
        return getEnvironmentRootNode();
    }

    @Override
    public void updateFactorDesignByData(GenerateUpdateDataPara para) {
        log.info("设置因子,id:{},para:{}", para.getFactorId(), para.getData());
        ExperimentFactorDesign factorDesign = new ExperimentFactorDesign();

        String values = JacksonUtil.toJsonStr(para.getData());
        factorDesign.setData(values);
        factorDesignProvider.update(factorDesign, new LambdaQueryWrapper<ExperimentFactorDesign>().eq(ExperimentFactorDesign::getFactorId, para.getFactorId()));
    }

    @Override
    public void delete(Long id) {
        List<ExperimentFactor> experimentFactors = selectListByDesignId(id);
        if (CollUtils.isEmpty(experimentFactors)) {
            return;
        }
        LambdaQueryWrapper<ExperimentFactor> queryWrapper = Wrappers.lambdaQuery(ExperimentFactor.class)
                .eq(ExperimentFactor::getDesignId, id);
        factorProvider.remove(queryWrapper);
        List<Long> factorId = CollUtils.mapToList(experimentFactors, ExperimentFactor::getId);
        factorDesignProvider.removeByIds(factorId);
    }

    private List<ExperimentFactor> selectListByDesignId(Long designId) {
        LambdaQueryWrapper<ExperimentFactor> queryWrapper = Wrappers.lambdaQuery(ExperimentFactor.class)
                .eq(ExperimentFactor::getDesignId, designId);
        return factorProvider.list(queryWrapper);
    }


    /**
     * 宏参数
     */
    private TreeUtil.Node<Object> getMacroRootNode(MultiSimpleParamDto paramDto) {
        //宏参数
        List<MultiSimpleParamDto.MacroParam> macroParamList = paramDto.getMacroParam();
        ExperimentParamGroupVo macroGroupNode = new ExperimentParamGroupVo();
        macroGroupNode.setGroupName("宏定义");
        macroGroupNode.setGroupType("宏定义");
        TreeUtil.Node<Object> macroRootNode = new TreeUtil.Node<>();
        macroRootNode.setNodeValue(macroGroupNode);
        for (MultiSimpleParamDto.MacroParam param : macroParamList) {
            ExperimentParamListVo vo = new ExperimentParamListVo();
            vo.setParamName(param.getMacroName());
            vo.setParamUnit("");
            vo.setPlatformName("");
            vo.setScope(FactorScope.MACRO);
            vo.setValueType(Constants.MACRO_VALUE_TYPE);
            TreeUtil.Node<Object> node = new TreeUtil.Node<>();
            node.setNodeValue(vo);
            macroRootNode.getChildren().add(node);
        }
        return macroRootNode;
    }

    /**
     * 环境参数
     */
    private List<TreeUtil.Node<Object>> getEnvironmentRootNode() {
        List<TreeUtil.Node<Object>> envNodeList = new ArrayList<>();

        ExperimentParamGroupVo windEnvNode = new ExperimentParamGroupVo();
        windEnvNode.setGroupName("风");
        windEnvNode.setGroupType("风");
        TreeUtil.Node<Object> windEnvRootNode = new TreeUtil.Node<>();
        windEnvRootNode.setNodeValue(windEnvNode);

        TreeUtil.Node<Object> windSpeedNode = new TreeUtil.Node<>();
        ExperimentParamListVo windSpeedVo = ExperimentParamListVo.builder()
                .paramName("wind_speed").label("风速").paramUnit("m/s")
                .scope(FactorScope.ENV).valueType(DataType.DOUBLE.dataName()).build();
        windSpeedNode.setNodeValue(windSpeedVo);
        windEnvRootNode.getChildren().add(windSpeedNode);

        TreeUtil.Node<Object> windDirectionNode = new TreeUtil.Node<>();
        ExperimentParamListVo windDirectionVo = ExperimentParamListVo.builder()
                .paramName("wind_direction").label("风向").paramUnit("degrees")
                .scope(FactorScope.ENV).valueType(DataType.DOUBLE.dataName()).build();
        windDirectionNode.setNodeValue(windDirectionVo);
        windEnvRootNode.getChildren().add(windDirectionNode);
        envNodeList.add(windEnvRootNode);


        ExperimentParamGroupVo cloudEnvNode = new ExperimentParamGroupVo();
        cloudEnvNode.setGroupName("云");
        cloudEnvNode.setGroupType("云");
        TreeUtil.Node<Object> cloudEnvRootNode = new TreeUtil.Node<>();
        cloudEnvRootNode.setNodeValue(cloudEnvNode);

        TreeUtil.Node<Object> cloudAltitudeLimitsMinNode = new TreeUtil.Node<>();
        ExperimentParamListVo cloudAltitudeLimitsMinVo = ExperimentParamListVo.builder()
                .paramName("cloud_altitude_limits_min").label("云层范围最小值").paramUnit("m")
                .scope(FactorScope.ENV).valueType(DataType.DOUBLE.dataName()).build();
        cloudAltitudeLimitsMinNode.setNodeValue(cloudAltitudeLimitsMinVo);
        cloudEnvRootNode.getChildren().add(cloudAltitudeLimitsMinNode);

        TreeUtil.Node<Object> cloudAltitudeLimitsMaxNode = new TreeUtil.Node<>();
        ExperimentParamListVo cloudAltitudeLimitsMaxVo = ExperimentParamListVo.builder()
                .paramName("cloud_altitude_limits_max").label("云层范围最大值").paramUnit("m")
                .scope(FactorScope.ENV).valueType(DataType.DOUBLE.dataName()).build();
        cloudAltitudeLimitsMaxNode.setNodeValue(cloudAltitudeLimitsMaxVo);
        cloudEnvRootNode.getChildren().add(cloudAltitudeLimitsMaxNode);

        TreeUtil.Node<Object> cloudWaterDensityNode = new TreeUtil.Node<>();
        ExperimentParamListVo cloudWaterDensityVo = ExperimentParamListVo.builder()
                .paramName("cloud_water_density").label("云层含水密度").paramUnit("kg/m^3")
                .scope(FactorScope.ENV).valueType(DataType.DOUBLE.dataName()).build();
        cloudWaterDensityNode.setNodeValue(cloudWaterDensityVo);
        cloudEnvRootNode.getChildren().add(cloudWaterDensityNode);
        envNodeList.add(cloudEnvRootNode);

        ExperimentParamGroupVo rainEnvNode = new ExperimentParamGroupVo();
        rainEnvNode.setGroupName("雨");
        rainEnvNode.setGroupType("雨");
        TreeUtil.Node<Object> rainEnvRootNode = new TreeUtil.Node<>();
        rainEnvRootNode.setNodeValue(rainEnvNode);
        TreeUtil.Node<Object> rainAltitudeLimitNode = new TreeUtil.Node<>();
        ExperimentParamListVo rainAltitudeLimitVo = ExperimentParamListVo.builder()
                .paramName("rain_altitude_limit").label("降雨高度").paramUnit("m")
                .scope(FactorScope.ENV).valueType(DataType.DOUBLE.dataName()).build();
        rainAltitudeLimitNode.setNodeValue(rainAltitudeLimitVo);
        rainEnvRootNode.getChildren().add(rainAltitudeLimitNode);

        TreeUtil.Node<Object> rainRateNode = new TreeUtil.Node<>();
        ExperimentParamListVo rainRateVo = ExperimentParamListVo.builder()
                .paramName("rain_rate").label("降雨速度").paramUnit("m/s")
                .scope(FactorScope.ENV).valueType(DataType.DOUBLE.dataName()).build();
        rainRateNode.setNodeValue(rainRateVo);
        rainEnvRootNode.getChildren().add(rainRateNode);
        envNodeList.add(rainEnvRootNode);

        ExperimentParamGroupVo fogEnvNode = new ExperimentParamGroupVo();
        fogEnvNode.setGroupName("雾");
        fogEnvNode.setGroupType("雾");
        TreeUtil.Node<Object> fogEnvRootNode = new TreeUtil.Node<>();
        fogEnvRootNode.setNodeValue(fogEnvNode);
        TreeUtil.Node<Object> fogVisibilityNode = new TreeUtil.Node<>();
        ExperimentParamListVo fogVisibilityVo = ExperimentParamListVo.builder()
                .paramName("fog_visibility").label("能见度").paramUnit("m")
                .scope(FactorScope.ENV).valueType(DataType.DOUBLE.dataName()).build();
        fogVisibilityNode.setNodeValue(fogVisibilityVo);
        fogEnvRootNode.getChildren().add(fogVisibilityNode);

        TreeUtil.Node<Object> fogDensityNode = new TreeUtil.Node<>();
        ExperimentParamListVo fogDensityVo = ExperimentParamListVo.builder()
                .paramName("fog_density").label("浓度").paramUnit("mg/m^3")
                .scope(FactorScope.ENV).valueType(DataType.DOUBLE.dataName()).build();
        fogDensityNode.setNodeValue(fogDensityVo);
        fogEnvRootNode.getChildren().add(fogDensityNode);
        envNodeList.add(fogEnvRootNode);

        return envNodeList;
    }

    /**
     * 平台和组件参数
     */
    private TreeUtil.Node<Object> getPlatformRootNode(String scenarioEditId, MultiSimpleParamDto paramDto) {
        List<ModuleParam> paramList = moduleParamProvider.lambdaQuery()
                .eq(ModuleParam::getModule, Constants.MODULE_PARAM_PLATFORM)
                .list();
        Map<String, ModuleParam> nameLabelMap = CommonUtil.toMap(paramList, ModuleParam::getName);

        ExperimentParamGroupVo platformRootGroup = new ExperimentParamGroupVo();
        platformRootGroup.setGroupType(FactorScope.ENTITY);
        platformRootGroup.setGroupName("平台参数");
        TreeUtil.Node<Object> platformRootNode = new TreeUtil.Node<>();
        platformRootNode.setNodeValue(platformRootGroup);

        List<MultiSimpleParamDto.PlatParamObj> platParamObjList = paramDto.getPlatParam();
        for (MultiSimpleParamDto.PlatParamObj platform : platParamObjList) {
            ExperimentParamGroupVo platformGroup = new ExperimentParamGroupVo();
            platformGroup.setGroupType("平台");
            platformGroup.setGroupName(platform.getPlatName());
            TreeUtil.Node<Object> platformNode = new TreeUtil.Node<>();
            platformRootNode.getChildren().add(platformNode);
            platformNode.setNodeValue(platformGroup);

            //添加位置参数
            ExperimentParamGroupVo positionGroup = new ExperimentParamGroupVo();
            positionGroup.setGroupName("位置参数");
            positionGroup.setGroupType("平台位置");
            TreeUtil.Node<Object> postionNode = new TreeUtil.Node<>();
            platformNode.getChildren().add(postionNode);
            postionNode.setNodeValue(positionGroup);
            List<String> names = Arrays.asList("latitude", "longitude", "altitude", "heading");

            for (MultiSimpleParamDto.PlatParam param : platform.getPlatParam()) {
                if (!names.contains(param.getParaName())) {
                    //忽略其他参数
                    continue;
                }
                ExperimentParamListVo vo = new ExperimentParamListVo();
                vo.setParamName(param.getParaName());
                vo.setParamUnit(param.getParaUnit());
                vo.setPlatformName(platform.getPlatName());
                vo.setScope(FactorScope.ENTITY);
                ModuleParam moduleParam = nameLabelMap.get(vo.getParamName());
                if (moduleParam != null) {
                    vo.setValueType(moduleParam.getValueType());
                    vo.setLabel(moduleParam.getLabel());
                }
                TreeUtil.Node<Object> node = new TreeUtil.Node<>();
                postionNode.getChildren().add(node);
                node.setNodeValue(vo);
            }

            TreeUtil.Node<Object> sensorNode = getSensorNode(platform, nameLabelMap);
            platformNode.getChildren().add(sensorNode);

            TreeUtil.Node<Object> commNode = getCommNode(platform, nameLabelMap);
            platformNode.getChildren().add(commNode);
        }

        return platformRootNode;
    }

    public TreeUtil.Node<Object> getSensorNode(MultiSimpleParamDto.PlatParamObj platform, Map<String, ModuleParam> nameLabelMap) {
        TreeUtil.Node<Object> sensorsNode = createGroupNode("传感器参数", "传感器组件列表");

        for (MultiSimpleParamDto.CommParamObj sensor : platform.getSensor()) {
            TreeUtil.Node<Object> sensorNode = createGroupNode(sensor.getComponentName(), "传感器组件");
            sensorsNode.getChildren().add(sensorNode);

            TreeUtil.Node<Object> transmitterNode = createGroupNode("发射机", "接发机");
            sensorNode.getChildren().add(transmitterNode);

            TreeUtil.Node<Object> receiverNode = createGroupNode("接收机", "接发机");
            sensorNode.getChildren().add(receiverNode);

            if (sensor.getComponentParam() != null && sensor.getComponentParam().getTransmitter() != null) {
                for (MultiSimpleParamDto.PlatParam param : sensor.getComponentParam().getTransmitter()) {
                    String paramName = param.getParaName();
                    ModuleParam moduleParam = nameLabelMap.get(paramName);
                    String pathName = platform.getPlatName() + ".comm." + sensor.getComponentName() + ".transmitter." + paramName;
                    String pathNameZh = null;
                    if (moduleParam != null) {
                        pathNameZh = platform.getPlatName() + ".comm." + sensor.getComponentName() + ".transmitter." + moduleParam.getLabel();
                    }
                    appendParamNode(transmitterNode, platform.getPlatName(), sensor.getComponentName(),
                            pathName, pathNameZh, FactorScope.ENTITY, param, moduleParam);
                }
            }

            if (sensor.getComponentParam() != null && sensor.getComponentParam().getReceiver() != null) {
                for (MultiSimpleParamDto.PlatParam param : sensor.getComponentParam().getReceiver()) {
                    String paramName = param.getParaName();
                    ModuleParam moduleParam = nameLabelMap.get(paramName);
                    String pathName = platform.getPlatName() + ".sensor." + sensor.getComponentName() + ".receiver." + paramName;
                    String pathNameZh = null;
                    if (moduleParam != null) {
                        pathNameZh = platform.getPlatName() + ".sensor." + sensor.getComponentName() + ".receiver." + moduleParam.getLabel();
                    }
                    appendParamNode(receiverNode, platform.getPlatName(), sensor.getComponentName(),
                            pathName, pathNameZh, FactorScope.ENTITY, param, moduleParam
                    );
                }
            }
        }

        return sensorsNode;
    }

    public TreeUtil.Node<Object> getCommNode(MultiSimpleParamDto.PlatParamObj platform, Map<String, ModuleParam> nameLabelMap) {
        TreeUtil.Node<Object> commsNode = createGroupNode("通信参数", "通信组件列表");

        for (MultiSimpleParamDto.CommParamObj comm : platform.getComm()) {
            TreeUtil.Node<Object> commNode = createGroupNode(comm.getComponentName(), "通信组件");
            commsNode.getChildren().add(commNode);

            TreeUtil.Node<Object> transmitterNode = createGroupNode("发射机", "接发机");
            commNode.getChildren().add(transmitterNode);

            TreeUtil.Node<Object> receiverNode = createGroupNode("接收机", "接发机");
            commNode.getChildren().add(receiverNode);

            if (comm.getComponentParam() != null && comm.getComponentParam().getTransmitter() != null) {
                for (MultiSimpleParamDto.PlatParam param : comm.getComponentParam().getTransmitter()) {
                    String paramName = param.getParaName();
                    String pathName = platform.getPlatName() + ".comm." + comm.getComponentName() + ".transmitter." + paramName;
                    String pathNameZh = null;
                    ModuleParam moduleParam = nameLabelMap.get(paramName);
                    if (moduleParam != null) {
                        pathNameZh = platform.getPlatName() + ".comm." + comm.getComponentName() + ".transmitter." + moduleParam.getLabel();
                    }
                    appendParamNode(transmitterNode, platform.getPlatName(), comm.getComponentName(),
                            pathName, pathNameZh, FactorScope.ENTITY, param, moduleParam);
                }
            }

            if (comm.getComponentParam() != null && comm.getComponentParam().getReceiver() != null) {
                for (MultiSimpleParamDto.PlatParam param : comm.getComponentParam().getReceiver()) {
                    String paramName = param.getParaName();
                    String pathName = platform.getPlatName() + ".comm." + comm.getComponentName() + ".receiver." + paramName;
                    String pathNameZh = null;
                    ModuleParam moduleParam = nameLabelMap.get(paramName);
                    if (moduleParam != null) {
                        pathNameZh = platform.getPlatName() + ".comm." + comm.getComponentName() + ".receiver." + moduleParam.getLabel();
                    }
                    appendParamNode(receiverNode, platform.getPlatName(), comm.getComponentName(),
                            pathName, pathNameZh, FactorScope.ENTITY, param, moduleParam);
                }
            }
        }

        return commsNode;
    }

    private TreeUtil.Node<Object> createGroupNode(String name, String type) {
        ExperimentParamGroupVo group = new ExperimentParamGroupVo();
        group.setGroupName(name);
        group.setGroupType(type);
        TreeUtil.Node<Object> node = new TreeUtil.Node<>();
        node.setNodeValue(group);
        return node;
    }

    private void appendParamNode(TreeUtil.Node<Object> parentNode, String platName,
                                 String componentName, String pathName, String pathZhName, String scope,
                                 MultiSimpleParamDto.PlatParam param, ModuleParam paramMap) {
        ExperimentParamListVo expParam = new ExperimentParamListVo();
        expParam.setScope(scope);
        expParam.setPlatformName(platName);
        expParam.setComponentName(componentName);
        expParam.setParamName(param.getParaName());
        expParam.setParamUnit(param.getParaUnit());
        expParam.setPathName(pathName);
        expParam.setPathNameZh(pathZhName);

        if (paramMap != null) {
            expParam.setLabel(paramMap.getLabel());
            expParam.setValueType(paramMap.getValueType());
        }

        TreeUtil.Node<Object> paramNode = new TreeUtil.Node<>();
        parentNode.getChildren().add(paramNode);
        paramNode.setNodeValue(expParam);
    }

}
