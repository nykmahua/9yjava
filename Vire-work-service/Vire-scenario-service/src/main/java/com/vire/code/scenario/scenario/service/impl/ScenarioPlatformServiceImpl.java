package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.ScenarioPlatform;
import com.vire.code.scenario.scenario.entity.model.ScenarioPlatformComponent;
import com.vire.code.scenario.scenario.entity.vo.PlatformScriptLocationVO;
import com.vire.code.scenario.scenario.entity.vo.PlatformVo;
import com.vire.code.scenario.scenario.mapper.ScenarioPlatformMapper;
import com.vire.code.scenario.scenario.service.IScenarioPlatformComponentService;
import com.vire.code.scenario.scenario.service.IScenarioPlatformService;
import com.vire.code.scenario.scenario.utils.*;
import com.vire.code.scenario.scenario.utils.script.ScriptBlockUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.File;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * 想定平台表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-17 10:02:03
 */
@Service
public class ScenarioPlatformServiceImpl extends ServiceImpl<ScenarioPlatformMapper, ScenarioPlatform> implements IScenarioPlatformService {

    @Resource
    private IScenarioPlatformComponentService scenarioPlatformComponentService;

    /** 带单位字段名映射 */
    private static final Map<String,String> EDIT_PARAMS_UNIT_MAP = new HashMap<>();

    /** 不带单位字段名映射 */
    private static final Map<String,String> EDIT_PARAMS_MAP = new HashMap<>();

    static {
        EDIT_PARAMS_UNIT_MAP.put("heading","heading");
        EDIT_PARAMS_UNIT_MAP.put("roll","roll");
        EDIT_PARAMS_UNIT_MAP.put("pitch","pitch");
        EDIT_PARAMS_UNIT_MAP.put("latitude","latitude");
        EDIT_PARAMS_UNIT_MAP.put("longitude","longitude");

        EDIT_PARAMS_MAP.put("icon","icon");
        EDIT_PARAMS_MAP.put("name","platformName");
        EDIT_PARAMS_MAP.put("platType","platformType");
        EDIT_PARAMS_MAP.put("side","camp");
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveScenarioPlatform(PlatformAddForm data) {
        String scenarioEditId = data.getScenarioEditId();
        ScenarioCacheUtil.OpenScenarioInfo openScenarioInfo = ScenarioCacheUtil.getCacheInfoAndValidate(scenarioEditId);

        validateNameExist(openScenarioInfo.getScenarioId(),data.getName());
        ScenarioPlatform scenarioPlatform = convertScenarioPlatform(data,openScenarioInfo.getScenarioId());
        save(scenarioPlatform);

        ScriptBlockUtils.writeScenarioPlatformScript(scenarioPlatform,openScenarioInfo.getLocalPath());
    }



    @Override
    public List<PlatformVo> selectScenarioPlatformVO(String scenarioEditId, PlatformListPara para) {
        Long scenarioId = ScenarioCacheUtil.getScenarioId(scenarioEditId);

        List<ScenarioPlatform> scenarioPlatformList = selectScenarioPlatformByScenarioId(scenarioId);
        if (CollUtil.isEmpty(scenarioPlatformList)) {
            return Collections.emptyList();
        }
        // 查询平台组件
        Map<Long,List<ScenarioPlatformComponent>> platformComponentMap = scenarioPlatformComponentService.selectMapByScenarioId(scenarioId);
        return convertPlatformVO(scenarioPlatformList,platformComponentMap);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editPlatformParams(EditPlatformParamPara editPara) throws Exception{
        Long scenarioId = editPara.getScenarioId();
        List<EditPlatformParamPara.Param> params = editPara.getParams();
        if (CollUtil.isEmpty(params)) {
            throw new ServiceException("修改参数为空");
        }

        LambdaUpdateWrapper<ScenarioPlatform> updateWrapper = Wrappers.lambdaUpdate(ScenarioPlatform.class);
        updateWrapper.eq(ScenarioPlatform::getScenarioId,scenarioId)
                .eq(ScenarioPlatform::getPlatformName,editPara.getPlatName());

        ScenarioPlatform scenarioPlatform = new ScenarioPlatform();
        Class<? extends ScenarioPlatform> platformClass = scenarioPlatform.getClass();

        boolean isInner = true;
        for (EditPlatformParamPara.Param param : params) {
            String value = param.getValue();
            if (StrUtils.isBlank(value)) {
                continue;
            }

            // 高度单独处理
            if ("altitude".equals(param.getParamName())) {
                isInner = false;
                String[] split = StrUtils.splitValidate(value, " ", 3);

                // 高度
                Field field = platformClass.getDeclaredField("altitude");
                field.setAccessible(true);
                field.set(scenarioPlatform, Convert.convert(field.getType(),split[0]));

                // 高度单位
                String unit = UnitConvertUtils.AltitudeEnum.getValue(split[1]);
                Field altitudeUnit = platformClass.getDeclaredField("altitudeUnit");
                altitudeUnit.setAccessible(true);
                altitudeUnit.set(scenarioPlatform, Convert.convert(altitudeUnit.getType(),unit));

                // 高度参考
                Field altitudeReference = platformClass.getDeclaredField("altitudeReference");
                altitudeReference.setAccessible(true);
                altitudeReference.set(scenarioPlatform, Convert.convert(altitudeReference.getType(),split[2]));
            } else if (EDIT_PARAMS_UNIT_MAP.containsKey(param.getParamName())) {
                isInner = false;

                String[] split = StrUtils.splitValidate(value, " ", 2);
                String filedName = EDIT_PARAMS_UNIT_MAP.get(param.getParamName());
                Field field = platformClass.getDeclaredField(filedName);
                field.setAccessible(true);
                field.set(scenarioPlatform, Convert.convert(field.getType(),split[0]));

                Field fieldUnit = platformClass.getDeclaredField(filedName + "Unit");
                fieldUnit.setAccessible(true);
                fieldUnit.set(scenarioPlatform,Convert.convert(fieldUnit.getType(),split[1]));
            } else if (EDIT_PARAMS_MAP.containsKey(param.getParamName())) {
                if ("name".equals(param.getParamName())) {
                    validateNameExist(scenarioId,value);
                }
                isInner = false;
                String filedName = EDIT_PARAMS_MAP.get(param.getParamName());
                Field field = platformClass.getDeclaredField(filedName);
                field.setAccessible(true);
                field.set(scenarioPlatform,Convert.convert(field.getType(),value));
            }
        }

        if (isInner) {
            throw new ServiceException("修改当前属性暂未实现,请联系管理员进行添加");
        }
        update(scenarioPlatform,updateWrapper);
    }

    @Override
    public JsonNode goToPlatformScript(GoToPlatformPara para) {
        String scenarioEditId = para.getScenarioEditId();
        ScenarioCacheUtil.OpenScenarioInfo openScenarioInfo = ScenarioCacheUtil.getCacheInfoAndValidate(scenarioEditId);

        Long platformId = getByPlatformNameAndScenarioId(para.getPlatformName(), openScenarioInfo.getScenarioId());
        ScenarioPlatformComponent platformComponent = scenarioPlatformComponentService.getByPlatformComponentNameAndPlatformIdAndScenarioId(para.getComponentName(),platformId,openScenarioInfo.getScenarioId());
        PlatformScriptLocationVO platformScriptLocationVO = ScriptBlockUtils.getPlatformScriptLocation(para,platformComponent,openScenarioInfo.getLocalPath());

        LibResultUtil.LibResult libResult = new LibResultUtil.LibResult();
        libResult.setData(JSONObject.toJSONString(platformScriptLocationVO));
        return LibResultUtil.handleObject(JSONObject.toJSONString(libResult),JsonNode.class);

    }

    @Override
    public JsonNode getPlatformComponent(GetPlatComponentManagerInfoPara para) {

        return null;
    }

    private List<PlatformVo> convertPlatformVO(List<ScenarioPlatform> scenarioPlatformList,Map<Long,List<ScenarioPlatformComponent>> platformComponentMap) {
        List<PlatformVo> result = new ArrayList<>();

        PlatformVo platformVo;
        for (ScenarioPlatform scenarioPlatform : scenarioPlatformList) {
            platformVo = new PlatformVo();
            result.add(platformVo);
            platformVo.setName(scenarioPlatform.getPlatformName());
            platformVo.setAltitude(NumberUtils.processDecimalScaleFive(scenarioPlatform.getAltitude()) + " meters");
            platformVo.setAltitudeReference(scenarioPlatform.getAltitudeReference());
            platformVo.setLatitude(NumberUtils.roundToFiveDecimals(scenarioPlatform.getLatitude()));
            platformVo.setLongitude(NumberUtils.roundToFiveDecimals(scenarioPlatform.getLongitude()));
            platformVo.setPlatType(scenarioPlatform.getPlatformType());
            platformVo.setHeading(NumberUtils.processDecimalScaleFive(scenarioPlatform.getHeading()) + " " + scenarioPlatform.getHeadingUnit());
            platformVo.setRoll(NumberUtils.processDecimalScaleFive(scenarioPlatform.getRoll()) + " " + scenarioPlatform.getRollUnit());
            platformVo.setPitch(NumberUtils.processDecimalScaleFive(scenarioPlatform.getPitch()) + " " + scenarioPlatform.getPitchUnit());
            platformVo.setSide(scenarioPlatform.getCamp());
            platformVo.setIcon(scenarioPlatform.getIcon());

            if (platformComponentMap.containsKey(scenarioPlatform.getId())) {
                List<PlatformVo.ComponentListVo> componentList = new ArrayList<>();
                PlatformVo.ComponentListVo component;
                List<ScenarioPlatformComponent> platformComponentList = platformComponentMap.get(scenarioPlatform.getId());
                for (ScenarioPlatformComponent scenarioPlatformComponent : platformComponentList) {
                    component = new PlatformVo.ComponentListVo();
                    componentList.add(component);
                    component.setName(scenarioPlatformComponent.getComponentName());
                    component.setType(scenarioPlatformComponent.getComponentType());
                }
                platformVo.setComponents(componentList);
            }
            // TODO rollDeg、initialDamageFactor、maximumQuantity、initialQuantity、route、zoneList、spatialDomain、metaSide、state、symbol、imageResourceId、threeResourceId
        }
        return result;
    }

    private ScenarioPlatform convertScenarioPlatform(PlatformAddForm data,Long scenarioId) {
        ScenarioPlatform scenarioPlatform = new ScenarioPlatform();
        scenarioPlatform.setScenarioId(scenarioId);
        initDefaultValue(scenarioPlatform);
        scenarioPlatform.setPlatformName(data.getName());
        scenarioPlatform.setPlatformType(data.getPlatType());
        scenarioPlatform.setCamp(data.getSide());
        scenarioPlatform.setLatitude(data.getLatitude());
        scenarioPlatform.setLongitude(data.getLongitude());
        scenarioPlatform.setAltitude(data.getAltitude());
        scenarioPlatform.setAltitudeReference(data.getAltitudeReference());
        return scenarioPlatform;
    }

    private void initDefaultValue(ScenarioPlatform scenarioPlatform) {
        // 初始化偏航角、滚转角、俯仰角以及经纬单位
        scenarioPlatform.setHeading(new BigDecimal("0"));
        scenarioPlatform.setHeadingUnit("degrees");
        scenarioPlatform.setRoll(new BigDecimal("0"));
        scenarioPlatform.setRollUnit("degrees");
        scenarioPlatform.setPitch(new BigDecimal("0"));
        scenarioPlatform.setPitchUnit("degrees");
        scenarioPlatform.setLatitudeUnit("degrees");
        scenarioPlatform.setLongitudeUnit("degrees");
    }

    @Override
    public List<ScenarioPlatform> selectScenarioPlatformByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioPlatform> queryWrapper = Wrappers.lambdaQuery(ScenarioPlatform.class)
                .eq(ScenarioPlatform::getScenarioId, scenarioId);
        return list(queryWrapper);
    }

    @Override
    public List<String> selectScenarioPlatformNameByScenarioId(Long scenarioId) {
        List<ScenarioPlatform> scenarioPlatforms = selectScenarioPlatformByScenarioId(scenarioId);
        return CollUtils.mapToList(scenarioPlatforms,ScenarioPlatform::getPlatformName);
    }

    @Override
    public List<ScenarioPlatform> selectScenarioPlatformByPlatformId(List<Long> platformIdList, Long scenarioId) {
        LambdaQueryWrapper<ScenarioPlatform> queryWrapper = Wrappers.lambdaQuery(ScenarioPlatform.class)
                .eq(ScenarioPlatform::getScenarioId, scenarioId)
                .in(ScenarioPlatform::getId, platformIdList);
        return list(queryWrapper);
    }

    @Override
    public List<String> selectScenarioPlatformNameByPlatformIdAndScenarioId(List<Long> platformIdList, Long scenarioId) {
        return CollUtils.mapToList(selectScenarioPlatformByPlatformId(platformIdList,scenarioId),ScenarioPlatform::getPlatformName);
    }

    @Override
    public Long getByPlatformNameAndScenarioId(String platformName, Long scenarioId) {
        LambdaQueryWrapper<ScenarioPlatform> queryWrapper = Wrappers.lambdaQuery(ScenarioPlatform.class)
                .eq(ScenarioPlatform::getScenarioId, scenarioId)
                .eq(ScenarioPlatform::getPlatformName, platformName);
        ScenarioPlatform scenarioPlatform = getOne(queryWrapper);
        if (ObjectUtil.isNull(scenarioPlatform)) {
            throw new ServiceException("获取平台为空");
        }
        return scenarioPlatform.getId();
    }

    @Override
    public void addPlatformComponent(AddPlatOrTypeComponentPara para) {
        ScenarioCacheUtil.OpenScenarioInfo openScenarioInfo = ScenarioCacheUtil.getCacheInfoAndValidate(para.getScenarioEditId());
        Long platformId = getByPlatformNameAndScenarioId(para.getPlatName(), openScenarioInfo.getScenarioId());
        scenarioPlatformComponentService.addPlatformComponent(para,platformId,openScenarioInfo);
    }

    private void validateNameExist(Long scenarioId, String name) {
        LambdaQueryWrapper<ScenarioPlatform> queryWrapper = Wrappers.lambdaQuery(ScenarioPlatform.class)
                .eq(ScenarioPlatform::getScenarioId,scenarioId)
                .eq(ScenarioPlatform::getPlatformName, name);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("该想定中平台名称已存在");
        }
    }
}
