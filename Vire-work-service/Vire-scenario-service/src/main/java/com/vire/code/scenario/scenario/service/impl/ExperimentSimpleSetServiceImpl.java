package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.func.LambdaUtil;
import cn.hutool.core.util.TypeUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.vire.code.base.common.ResultPage;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.designgenerate.SimpleSetGenerator;
import com.vire.code.scenario.scenario.entity.dto.EnvironmentParamDTO;
import com.vire.code.scenario.scenario.entity.dto.ExperimentDesignFactorFullDto;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.ExperimentFactor;
import com.vire.code.scenario.scenario.entity.model.ExperimentFactorDesign;
import com.vire.code.scenario.scenario.entity.model.ExperimentSimpleSet;
import com.vire.code.scenario.scenario.entity.vo.ExperimentSimpleSetVo;
import com.vire.code.scenario.scenario.enums.experiment.DataType;
import com.vire.code.scenario.scenario.enums.experiment.ExperimentDesignMethod;
import com.vire.code.scenario.scenario.service.IExperimentSimpleSetService;
import com.vire.code.scenario.scenario.service.provider.ExperimentFactorDesignProvider;
import com.vire.code.scenario.scenario.service.provider.ExperimentFactorProvider;
import com.vire.code.scenario.scenario.service.provider.ExperimentSimpleSetProvider;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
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

    @Override
    public List<ExperimentSimpleSetVo> getSimpleSetInfoListByDesignId(Long designId) {
        List<ExperimentSimpleSet> list = simpleSetProvider.lambdaQuery()
                .select(ExperimentSimpleSet.class, info ->
                        !info.getColumn().equals(LambdaUtil.getFieldName(ExperimentSimpleSet::getData)))
                .eq(ExperimentSimpleSet::getDesignId, designId)
                .list();
        return BeanUtil.copyToList(list, ExperimentSimpleSetVo.class);
    }

    /**
     * 样本集id分页查询所有样本
     */
    @Override
    public ResultPage<Map<String, Object>> getPagedSimpleSetById(Long simpleSetId, Long pageNo, Long size) {
        List<Map<String, Object>> list = simpleSetProvider.getExperimentSimpleSetDataList(simpleSetId, pageNo, size);
        ExperimentSimpleSet simpleSet = simpleSetProvider.lambdaQuery()
                .select(ExperimentSimpleSet::getDataSize)
                .eq(ExperimentSimpleSet::getId, simpleSetId)
                .one();
        return ResultPage.fromPageData(pageNo, size, simpleSet.getDataSize(), list);
    }

    @Override
    public ExperimentSimpleSetVo createSimpleSetRandomMultiSimple(SimpleSetRandomMultiSimplePara para) {
        List<ExperimentDesignFactorFullDto> factorList = getDesignFactor(para.getDesignId());
        //全面设计生成样本
        List<Map<String, Double>> valueList = SimpleSetGenerator.randomGenerate(factorList, para.getDataSize());
        HashMap<String, Object> methodParams = new HashMap<>();
        methodParams.put("dataSize", para.getDataSize());
        ExperimentSimpleSet simpleSet = createSimpleSet(para.getDesignId(), ExperimentDesignMethod.RANDOM_MULTI_SIMPLE,
                JacksonUtil.toJsonStr(methodParams), valueList, para.getDataSetName(), false);
        return BeanUtil.copyProperties(simpleSet, ExperimentSimpleSetVo.class);
    }

    @Override
    public ExperimentSimpleSetVo createSimpleSetRandomMultiSimpleNew(SimpleSetRandomMultiSimplePara para) {
        List<ExperimentDesignFactorFullDto> factorList = getDesignFactor(para.getDesignId());
        //全面设计生成样本
        List<Map<String, Double>> valueList = SimpleSetGenerator.full(factorList);
        HashMap<String, Object> methodParams = new HashMap<>();
        methodParams.put("dataSize", valueList.size());

        for (Map<String, Double> stringDoubleMap : valueList) {
            stringDoubleMap.put("mrtkfzcs", Double.valueOf(para.getMrtkfzcs()));
        }

        ExperimentSimpleSet simpleSet = createSimpleSet(para.getDesignId(), ExperimentDesignMethod.RANDOM_MULTI_SIMPLE,
                JacksonUtil.toJsonStr(methodParams), valueList, para.getDataSetName(), false);
        return BeanUtil.copyProperties(simpleSet, ExperimentSimpleSetVo.class);
    }

    @SneakyThrows
    @Override
    public void deleteDesign(Long simpleSetId, Integer index) {
        ExperimentSimpleSet experimentSimpleSet = simpleSetProvider.lambdaQuery().eq(ExperimentSimpleSet::getId, simpleSetId).one();
        String data = experimentSimpleSet.getData();
        List<EnvironmentParamDTO> list = JacksonUtil.readListValue(data, EnvironmentParamDTO.class);
        list.remove((int) index);
        ExperimentSimpleSet updateData = new ExperimentSimpleSet();
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        String updateJson = objectMapper.writeValueAsString(list);
        updateData.setData(updateJson);
        HashMap<String, Object> methodParams = new HashMap<>();
        methodParams.put("dataSize", list.size());
        updateData.setMethodParams(JacksonUtil.toJsonStr(methodParams));
        Integer size = list.size();
        updateData.setDataSize(size.longValue());
        simpleSetProvider.update(updateData, new LambdaQueryWrapper<ExperimentSimpleSet>().eq(ExperimentSimpleSet::getId, simpleSetId));
    }

    @Override
    public void updateDesign(Long simpleSetId) {
        try {
            List<Map<String, Object>> experimentSimpleSetDataListNew = simpleSetProvider.getExperimentSimpleSetDataListNew(simpleSetId);
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
            objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
            String updateData = objectMapper.writeValueAsString(experimentSimpleSetDataListNew);
            ExperimentSimpleSet updateDataNew = new ExperimentSimpleSet();
            updateDataNew.setData(updateData);
            simpleSetProvider.update(updateDataNew, new LambdaQueryWrapper<ExperimentSimpleSet>().eq(ExperimentSimpleSet::getId, simpleSetId));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public ResultPage<Map<String, Object>> getPagedSimpleSetByIdAndScenario(SimpleSetScenarioPara para) {
        List<Map<String, Object>> resultMap = new ArrayList<>();

        List<Map<String, Object>> list = simpleSetProvider.getExperimentSimpleSetDataList(para.getSimpleSetId(), para.getCurrent(), para.getSize());
        List<SimpleSetScenarioPara.ScenarioArray> scenarioList = para.getScenarioList();
        for (SimpleSetScenarioPara.ScenarioArray scenario : scenarioList) {
            for (Map<String, Object> map : list) {
                Map<String, Object> newMap = new HashMap<>(map);
                newMap.put("scenarioId", scenario.getId());
                newMap.put("scenarioName", scenario.getScenarioName());
                resultMap.add(newMap);
            }
        }

        ExperimentSimpleSet simpleSet = simpleSetProvider.lambdaQuery()
                .select(ExperimentSimpleSet::getDataSize)
                .eq(ExperimentSimpleSet::getId, para.getSimpleSetId())
                .one();
        return ResultPage.fromPageData(para.getCurrent(), para.getSize(), simpleSet.getDataSize(), resultMap);
    }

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

        ExperimentSimpleSet simpleSet = createSimpleSet(para.getDesignId(), ExperimentDesignMethod.FULL, "{}",
                valueList, para.getDataSetName(), para.isPreview());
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
        ExperimentSimpleSet simpleSet = createSimpleSet(para.getDesignId(), ExperimentDesignMethod.FREE, methodPara,
                valueList, para.getDataSetName(), para.isPreview());
        return BeanUtil.copyProperties(simpleSet, ExperimentSimpleSetVo.class);
    }

    @Override
    public ExperimentSimpleSetVo createSimpleSetResponseSurface(SimpleSetResponseSurfacePara para) {
        List<ExperimentDesignFactorFullDto> factorList = getDesignFactor(para.getDesignId());
        //生成样本
        Map<String, Object> params;
        if (para.getCcdParams() != null) {
            params = JacksonUtil.beanToMap(para.getCcdParams());
        } else if (para.getBoxParams() != null) {
            params = JacksonUtil.beanToMap(para.getBoxParams());
        } else {
            throw new ServiceException("设计参数不能同时为空");
        }
        List<Map<String, Double>> valueList = SimpleSetGenerator.responseSurface(factorList, params);

        ExperimentSimpleSet simpleSet = createSimpleSet(para.getDesignId(), ExperimentDesignMethod.FULL, "{}",
                valueList, para.getDataSetName(), para.isPreview());
        return BeanUtil.copyProperties(simpleSet, ExperimentSimpleSetVo.class);
    }

    @Override
    public ExperimentSimpleSetVo createSimpleSetLatinHyperCubeDesign(SimpleSetCreateLatinHyperCubePara para) {
        List<ExperimentDesignFactorFullDto> factorList = getDesignFactor(para.getDesignId());
        //全面设计生成样本
        List<Map<String, Double>> valueList = SimpleSetGenerator.latinHyperCube(factorList, para.getDataSize());
        HashMap<String, Object> methodParams = new HashMap<>();
        methodParams.put("dataSize", para.getDataSize());
        ExperimentSimpleSet simpleSet = createSimpleSet(para.getDesignId(), ExperimentDesignMethod.LATIN_HYPER_CUBE,
                JacksonUtil.toJsonStr(methodParams), valueList, para.getDataSetName(), false);
        return BeanUtil.copyProperties(simpleSet, ExperimentSimpleSetVo.class);
    }

    @Override
    public ExperimentSimpleSetVo createSimpleSetGridDesign(SimpleSetCreateGridPara para) {
        List<ExperimentDesignFactorFullDto> factorList = getDesignFactor(para.getDesignId());
        List<Map<String, Double>> valueList = SimpleSetGenerator.grid(factorList, para.getFactorValueCount());
        HashMap<String, Object> methodParams = new HashMap<>();
        methodParams.put("factorValueCount", para.getFactorValueCount());
        ExperimentSimpleSet simpleSet = createSimpleSet(para.getDesignId(), ExperimentDesignMethod.GRID,
                JacksonUtil.toJsonStr(methodParams), valueList, para.getDataSetName(), false);
        return BeanUtil.copyProperties(simpleSet, ExperimentSimpleSetVo.class);
    }

    private ExperimentSimpleSet createSimpleSet(Long designId, ExperimentDesignMethod method, String methodPara,
                                                List<?> valueList, String dataSetName, boolean preview) {
        Integer count = simpleSetProvider.lambdaQuery()
                .eq(ExperimentSimpleSet::getDesignId, designId)
                .eq(ExperimentSimpleSet::getDataSetName, dataSetName)
                .count();
        if (count > 0) {
            throw new ServiceException("名称重复");
        }
        String values = JacksonUtil.toJsonStr(valueList);
        ExperimentSimpleSet simpleSet = new ExperimentSimpleSet();
        simpleSet.setDesignId(designId);
        simpleSet.setDesignMethod(method.name());
        simpleSet.setMethodParams(methodPara);
        simpleSet.setDataSetName(dataSetName);
        simpleSet.setDataSize((long) valueList.size());
        simpleSet.setData(values);
        if (preview) {
            return simpleSet;
        }
        simpleSet.setIsDelete(CommonConstants.FALSE);
        simpleSetProvider.save(simpleSet);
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

        List<ExperimentDesignFactorFullDto> list = BeanUtil.copyToList(factorList, ExperimentDesignFactorFullDto.class,
                CopyOptions.create().setIgnoreError(true));
        for (int i = 0; i < list.size(); i++) {
            String paramType = factorList.get(i).getParamType();
            if (StringUtils.isEmpty(paramType)) {
                paramType = DataType.DOUBLE.dataName();
            }
            list.get(i).setParamType(DataType.fromString(paramType.toUpperCase()));
        }
        for (ExperimentDesignFactorFullDto full : list) {
            ExperimentFactorDesign design = designMap.get(full.getId());
            if (design == null) {
                continue;
            }
            BeanUtil.copyProperties(design, full, CopyOptions.create()
                    .setOverride(false)
                    .setConverter((targetType, value) -> {
                        if (value instanceof String && Map.class.isAssignableFrom(TypeUtil.getClass(targetType))) {
                            return JacksonUtil.readMapValue(value.toString());
                        }
                        return Convert.convert(targetType, value);
                    }));
            if (JSONUtil.isTypeJSONArray(design.getData())) {
                double[] values = JacksonUtil.readValue(design.getData(), double[].class);
                full.setValues(values);
            }
        }
        list.sort(Comparator.comparing(ExperimentDesignFactorFullDto::getOrderNum));
        return list;
    }


}
