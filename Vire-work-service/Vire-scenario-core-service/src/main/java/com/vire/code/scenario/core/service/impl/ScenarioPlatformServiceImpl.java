package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.aspect.ScenarioSync;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.form.scenario.GoToPlatformPara;
import com.vire.code.scenario.core.entity.form.scenario.platform.*;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatform;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponent;
import com.vire.code.scenario.core.entity.vo.PlatformScriptLocationVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.PlatformVO;
import com.vire.code.scenario.core.mapper.scenario.ScenarioPlatformMapper;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentService;
import com.vire.code.scenario.core.service.IScenarioPlatformService;
import com.vire.code.scenario.core.service.IScenarioSyncMinioService;
import com.vire.code.scenario.core.utils.*;
import com.vire.code.scenario.core.utils.scripts.ScriptBlockUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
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

    @Resource
    private IScenarioSyncMinioService scenarioSyncMinioService;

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
    @ScenarioSync
    public void saveScenarioPlatform(PlatformAddForm data) {

        validateNameExist(data.getScenarioId(),data.getName());
        ScenarioPlatform scenarioPlatform = convertScenarioPlatform(data,data.getScenarioId());
        save(scenarioPlatform);

        ScriptBlockUtils.writeScenarioPlatformScript(scenarioPlatform,data.getLocalPath());
    }



    @Override
    public List<PlatformVO> selectScenarioPlatformVOList(PlatformSearchForm para) {

        List<ScenarioPlatform> scenarioPlatformList = selectListByScenarioId(para.getScenarioId());
        if (CollUtil.isEmpty(scenarioPlatformList)) {
            return Collections.emptyList();
        }
        // 查询平台组件
        Map<Long,List<ScenarioPlatformComponent>> platformComponentMap = scenarioPlatformComponentService.selectMapByScenarioId(para.getScenarioId());
        return convertPlatformVO(scenarioPlatformList,platformComponentMap);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editPlatformParams(EditPlatformParamForm editPara) throws Exception{
        Long scenarioId = editPara.getScenarioId();
        List<EditPlatformParamForm.Param> params = editPara.getParams();
        if (CollUtil.isEmpty(params)) {
            throw new ServiceException("修改参数为空");
        }
        scenarioSyncMinioService.editSync(scenarioId, CommConstants.NO_SYNC);

        LambdaUpdateWrapper<ScenarioPlatform> updateWrapper = Wrappers.lambdaUpdate(ScenarioPlatform.class);
        updateWrapper.eq(ScenarioPlatform::getScenarioId,scenarioId)
                .eq(ScenarioPlatform::getPlatformName,editPara.getPlatName());

        ScenarioPlatform scenarioPlatform = new ScenarioPlatform();
        Class<? extends ScenarioPlatform> platformClass = scenarioPlatform.getClass();

        boolean isInner = true;
        for (EditPlatformParamForm.Param param : params) {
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
    public PlatformScriptLocationVO goToPlatformScript(GoToPlatformPara para) {
        Long scenarioId = para.getScenarioId();

        Long platformId = getByPlatformNameAndScenarioId(para.getPlatformName(), scenarioId);
        ScenarioPlatformComponent platformComponent = scenarioPlatformComponentService.getByPlatformComponentNameAndPlatformIdAndScenarioId(para.getComponentName(),platformId,scenarioId);

        return ScriptBlockUtils.getPlatformScriptLocation(para,platformComponent,para.getLocalPath());
//        LibResultUtil.LibResult libResult = new LibResultUtil.LibResult();
//        libResult.setData(JSONObject.toJSONString(platformScriptLocationVO));
//        return LibResultUtil.handleObject(JSONObject.toJSONString(libResult),JsonNode.class);

    }

    @Override
    public JsonNode getPlatformComponent(PlatformComponentInfoForm para) {

        return null;
    }

    private List<PlatformVO> convertPlatformVO(List<ScenarioPlatform> scenarioPlatformList,Map<Long,List<ScenarioPlatformComponent>> platformComponentMap) {
        List<PlatformVO> result = new ArrayList<>();

        PlatformVO platformVo;
        for (ScenarioPlatform scenarioPlatform : scenarioPlatformList) {
            platformVo = new PlatformVO();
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
                List<PlatformVO.ComponentListVo> componentList = new ArrayList<>();
                PlatformVO.ComponentListVo component;
                List<ScenarioPlatformComponent> platformComponentList = platformComponentMap.get(scenarioPlatform.getId());
                for (ScenarioPlatformComponent scenarioPlatformComponent : platformComponentList) {
                    component = new PlatformVO.ComponentListVo();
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
    public List<String> selectScenarioPlatformNameByScenarioId(Long scenarioId) {
        List<ScenarioPlatform> scenarioPlatforms = selectListByScenarioId(scenarioId);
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
    public void addPlatformComponent(PlatformComponentAddForm para) {
        scenarioPlatformComponentService.addPlatformComponent(para);
    }

    @Override
    public List<ScenarioPlatform> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioPlatform> queryWrapper = Wrappers.lambdaQuery(ScenarioPlatform.class)
                .eq(ScenarioPlatform::getScenarioId, scenarioId);
        return list(queryWrapper);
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
