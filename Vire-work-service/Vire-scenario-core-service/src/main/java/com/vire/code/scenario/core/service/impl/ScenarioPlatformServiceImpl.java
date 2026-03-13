package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.entity.vo.ParameterVO;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.FeignUtils;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.base.constants.ErrorConstants;
import com.vire.code.scenario.core.entity.form.common.general.GeneralBusinessNameForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.*;
import com.vire.code.scenario.core.entity.model.scenario.*;
import com.vire.code.scenario.core.entity.vo.scenario.component.ScenarioPlatformComponentParamVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.*;
import com.vire.code.scenario.core.entity.vo.scenario.route.ScenarioRoutePlanVO;
import com.vire.code.scenario.core.enums.BusinessTypeEnum;
import com.vire.code.scenario.core.enums.PlatformComponentClassificationEnum;
import com.vire.code.scenario.core.feign.PlatformTypeFeign;
import com.vire.code.scenario.core.feign.vo.PlatformTypeInfoVO;
import com.vire.code.scenario.core.feign.vo.PlatformTypeVO;
import com.vire.code.scenario.core.mapper.scenario.ScenarioPlatformMapper;
import com.vire.code.scenario.core.service.*;
import com.vire.code.scenario.core.utils.*;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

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
    private IScenarioPlatformParamService scenarioPlatformParamService;

    @Resource
    private IScenarioPlatformComponentService platformComponentService;

    @Resource
    private IScenarioRoutePlanService routePlanService;

    @Resource
    private IScenarioRouteWayPointService routeWayPointService;

    @Resource
    private ScenarioCache scenarioCache;

    @Resource
    private IGeneralBusinessNameRecordService generalBusinessNameRecordService;

    @Resource
    private PlatformTypeFeign platformTypeFeign;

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
    public Long saveScenarioPlatform(ScenarioPlatformAddForm data) {
        Long versionId = scenarioCache.getCurrentVersionId(data.getScenarioId());
        validateNameExist(data.getScenarioId(),data.getName());
        ScenarioPlatform scenarioPlatform = convertScenarioPlatform(data,data.getScenarioId());
        scenarioPlatform.setVersionId(versionId);
        save(scenarioPlatform);

        // 处理模型管理工具数据
        String model3DName = handlerPlatformType(data.getPlatformTypeId(), scenarioPlatform.getId(), data.getScenarioId(), versionId);
        if (StrUtils.isNotBlank(model3DName)) {
            scenarioPlatform.setIcon(model3DName);
            updateById(scenarioPlatform);
        }

        return scenarioPlatform.getId();
    }


    @Override
    public List<ScenarioPlatformVO> selectScenarioPlatformVOList(ScenarioPlatformSearchForm para) {
        List<ScenarioPlatform> scenarioPlatformList = selectListByScenarioId(para.getScenarioId());
        if (CollUtil.isEmpty(scenarioPlatformList)) {
            return Collections.emptyList();
        }
        // 查询平台组件
        Map<Long,List<ScenarioPlatformComponent>> platformComponentMap = platformComponentService.selectMapByScenarioId(para.getScenarioId());
        // 查询路径规划
        Map<Long,ScenarioRoutePlan> routePlanMap = routePlanService.selectPlatformRoutePlanByScenarioId(para.getScenarioId());
        // 查询航点信息
        Map<Long, List<ScenarioRouteWayPoint>> wayPonitMap = routeWayPointService.selectMapByScenarioId(para.getScenarioId());
        return convertPlatformVO(para.getScenarioId(),scenarioPlatformList,platformComponentMap,routePlanMap,wayPonitMap);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editPlatformParams(ScenarioEditPlatformParamForm editPara) throws Exception{
        Long scenarioId = editPara.getScenarioId();
        List<ScenarioEditPlatformParamForm.Param> params = editPara.getParams();
        if (CollUtil.isEmpty(params)) {
            throw new ServiceException("修改参数为空");
        }

        ScenarioPlatform scenarioPlatform = new ScenarioPlatform();
        scenarioPlatform.setId(editPara.getPlatformId());


        Class<? extends ScenarioPlatform> platformClass = scenarioPlatform.getClass();

        boolean isInner = true;
        for (ScenarioEditPlatformParamForm.Param param : params) {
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
        updateById(scenarioPlatform);
    }

    private List<ScenarioPlatformVO> convertPlatformVO(Long scenarioId,List<ScenarioPlatform> scenarioPlatformList, Map<Long,List<ScenarioPlatformComponent>> platformComponentMap,Map<Long,ScenarioRoutePlan> routePlanMap,Map<Long, List<ScenarioRouteWayPoint>> wayPonitMap) {

        List<ScenarioPlatformVO> result = new ArrayList<>();

        ScenarioPlatformVO platformVO;

        List<Long> platformIdList = CollUtils.mapToList(scenarioPlatformList, ScenarioPlatform::getId);
        Map<Long,List<ScenarioPlatformParamVO>> platformParameterMap = scenarioPlatformParamService.selectMapByScenarioIdAndPlatformId(scenarioId,platformIdList,null);

        for (ScenarioPlatform scenarioPlatform : scenarioPlatformList) {
            platformVO = new ScenarioPlatformVO();
            result.add(platformVO);
            platformVO.setId(scenarioPlatform.getId());
            platformVO.setName(scenarioPlatform.getPlatformName());
            platformVO.setAltitude(NumberUtils.processDecimalScaleFive(scenarioPlatform.getAltitude()) + " meters");
            platformVO.setAltitudeReference(scenarioPlatform.getAltitudeReference());
            platformVO.setLatitude(NumberUtils.roundToFiveDecimals(scenarioPlatform.getLatitude()));
            platformVO.setLongitude(NumberUtils.roundToFiveDecimals(scenarioPlatform.getLongitude()));
            platformVO.setPlatType(scenarioPlatform.getPlatformType());
            platformVO.setHeading(NumberUtils.processDecimalScaleFive(scenarioPlatform.getHeading()) + " " + scenarioPlatform.getHeadingUnit());
            platformVO.setRoll(NumberUtils.processDecimalScaleFive(scenarioPlatform.getRoll()) + " " + scenarioPlatform.getRollUnit());
            platformVO.setPitch(NumberUtils.processDecimalScaleFive(scenarioPlatform.getPitch()) + " " + scenarioPlatform.getPitchUnit());
            platformVO.setSide(scenarioPlatform.getCamp());
            platformVO.setIcon(scenarioPlatform.getIcon());

            if (platformParameterMap.containsKey(scenarioPlatform.getId())) {
                List<ScenarioPlatformParamVO> platformParamList = platformParameterMap.get(scenarioPlatform.getId());
                platformVO.setParameters(platformParamList);
            }

            if (platformComponentMap.containsKey(scenarioPlatform.getId())) {
                List<ScenarioPlatformVO.ComponentListVO> componentList = new ArrayList<>();
                ScenarioPlatformVO.ComponentListVO component;
                List<ScenarioPlatformComponent> platformComponentList = platformComponentMap.get(scenarioPlatform.getId());
                Map<Long,List<ScenarioPlatformComponentParamVO>> componentParamMap =  platformComponentService.selectPlatformComponentParamMap(platformComponentList,scenarioId,scenarioPlatform.getId());
                for (ScenarioPlatformComponent scenarioPlatformComponent : platformComponentList) {
                    component = new ScenarioPlatformVO.ComponentListVO();
                    componentList.add(component);
                    component.setId(scenarioPlatformComponent.getId());
                    component.setName(scenarioPlatformComponent.getComponentName());
                    component.setType(PlatformComponentClassificationEnum.getComponentType(scenarioPlatformComponent.getComponentType()));

                    if (componentParamMap.containsKey(scenarioPlatformComponent.getId())) {
                        component.setParameters(componentParamMap.get(scenarioPlatformComponent.getId()));
                    }
                }
                platformVO.setComponents(componentList);
            }

            // 路径规划
            if (routePlanMap.containsKey(scenarioPlatform.getId())) {
                ScenarioRoutePlan scenarioRoutePlan = routePlanMap.get(scenarioPlatform.getId());
                List<ScenarioRoutePlanVO> routePlanVOList = routePlanService.convertScenarioRoutePlanVO(CollUtils.convert(scenarioRoutePlan), wayPonitMap);
                if (CollUtils.isNotEmpty(routePlanVOList)) {
                    platformVO.setRoute(routePlanVOList.get(0));
                }
            }

            // TODO rollDeg、initialDamageFactor、maximumQuantity、initialQuantity、route、zoneList、spatialDomain、metaSide、state、symbol、imageResourceId、threeResourceId
        }
        return result;
    }

    private ScenarioPlatform convertScenarioPlatform(ScenarioPlatformAddForm data, Long scenarioId) {
        ScenarioPlatform scenarioPlatform = new ScenarioPlatform();
        scenarioPlatform.setScenarioId(scenarioId);
        initDefaultValue(data,scenarioPlatform);
        BeanUtil.copyProperties(data,scenarioPlatform);
        scenarioPlatform.setPlatformName(data.getName());
        scenarioPlatform.setPlatformType(data.getPlatType());
        scenarioPlatform.setCamp(data.getSide());
        scenarioPlatform.setLatitude(data.getLatitude());
        scenarioPlatform.setLongitude(data.getLongitude());
        scenarioPlatform.setAltitude(data.getAltitude());
        scenarioPlatform.setAltitudeReference(data.getAltitudeReference());
        scenarioPlatform.setPlatformTypeId(data.getPlatformTypeId());
        return scenarioPlatform;
    }

    private void initDefaultValue(ScenarioPlatformAddForm data,ScenarioPlatform scenarioPlatform) {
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
    public List<ScenarioPlatform> selectListByScenarioIdAndPlatformId(Long scenarioId,Collection<Long> platformIdList) {
        LambdaQueryWrapper<ScenarioPlatform> queryWrapper = buildLambdaQueryWrapper(scenarioId, platformIdList, null);
        return list(queryWrapper);
    }

    @Override
    public List<String> selectListNameByScenarioIdAndPlatformId(Long scenarioId,Collection<Long> platformIdList) {
        return CollUtils.mapToList(selectListByScenarioIdAndPlatformId(scenarioId,platformIdList),ScenarioPlatform::getPlatformName);
    }

    @Override
    public Map<Long, ScenarioPlatform> selectMapByScenarioIdAndPlatformId(Long scenarioId, Collection<Long> platformIdList) {
        List<ScenarioPlatform> scenarioPlatformList = selectListByScenarioIdAndPlatformId(scenarioId, platformIdList);
        return CollUtils.listToMap(scenarioPlatformList,ScenarioPlatform::getId);
    }

    @Override
    public Long getByPlatformNameAndScenarioId(String platformName, Long scenarioId) {
        LambdaQueryWrapper<ScenarioPlatform> queryWrapper = buildLambdaQueryWrapper(scenarioId, null, CollUtils.convert(platformName));
        ScenarioPlatform scenarioPlatform = getOne(queryWrapper);
        if (ObjectUtil.isNull(scenarioPlatform)) {
            throw new ServiceException("获取平台为空");
        }
        return scenarioPlatform.getId();
    }

    @Override
    public List<ScenarioPlatform> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioPlatform> queryWrapper = buildLambdaQueryWrapper(scenarioId, null, null);
        return list(queryWrapper);
    }

    @Override
    public ScenarioPlatformInfoVO getScenarioPlatformInfoVO(Long scenarioId, Long platformId) {
        // 平台信息
        ScenarioPlatform scenarioPlatform = getByScenarioIdAndPlatformId(scenarioId, platformId);
        // 平台组件信息
        List<ScenarioPlatformComponent> platformComponentList = platformComponentService.selectPlatformComponentListByPlatformIdAndScenarioId(platformId,scenarioId);
        // 路径规划信息
        ScenarioRoutePlan scenarioRoutePlan = routePlanService.getByPlatformIdAndScenarioId(platformId,scenarioId);
        // 路径规划航点信息
        List<ScenarioRouteWayPoint> scenarioRouteWayPointList = new ArrayList<>();
        if (ObjectUtil.isNotNull(scenarioRoutePlan)) {
            scenarioRouteWayPointList = routeWayPointService.selectListByScenarioIdAndRoutePlanId(scenarioId,scenarioRoutePlan.getId());
        }
        return convertScenarioPlatformInfoVO(scenarioPlatform,platformComponentList,scenarioRoutePlan,scenarioRouteWayPointList);
    }

    @Override
    public List<String> getPlatformType(ScenarioPlatformTypeForm scenarioPlatformTypeForm) {
        // TODO 逻辑不正确，需确认后修改
        if (StrUtils.isNotBlank(scenarioPlatformTypeForm.getPlatformType())) {
            return Collections.singletonList(scenarioPlatformTypeForm.getPlatformType());
        }
        if (ObjectUtil.isNull(scenarioPlatformTypeForm.getPlatformId())) {
            throw new ServiceException("平台ID不能为空");
        }
        ScenarioPlatform scenarioPlatform = getByScenarioIdAndPlatformId(scenarioPlatformTypeForm.getScenarioId(), scenarioPlatformTypeForm.getPlatformId());
        return Collections.singletonList(scenarioPlatform.getPlatformType());
    }

    @Override
    public ScenarioPlatformComponentTypeVO getComponentTypeList(Long scenarioId, Long platformId) {
        // TODO 暂时写死，逻辑不正确，需确认后修改
        ScenarioPlatformComponentTypeVO componentTypeVO = new ScenarioPlatformComponentTypeVO();
        List<String> typeList = new ArrayList<>();
        typeList.add("WSF_COMM_RCVR");
        typeList.add("WSF_COMM_TRANSCEIVER");
        typeList.add("WSF_COMM_XMTR");
        typeList.add("WSF_COMM_XMTR_RCVR");
        typeList.add("WSF_JTIDS_TERMINAL");
        typeList.add("WSF_LASER_RCVR");
        typeList.add("WSF_LASER_TRANSCEIVER");
        typeList.add("WSF_LASER_XMTR");
        typeList.add("WSF_LASER_XMTR_RCVR");
        typeList.add("WSF_RADIO_RCVR");
        typeList.add("WSF_RADIO_TRANSCEIVER");
        typeList.add("WSF_RADIO_XMTR");
        typeList.add("WSF_RADIO_XMTR_RCVR");
        typeList.add("WSF_SUBSURFACE_RADIO_RCVR");
        typeList.add("WSF_SUBSURFACE_RADIO_TRANSCEIVER");
        typeList.add("WSF_SUBSURFACE_RADIO_XMTR");
        typeList.add("WSF_SUBSURFACE_RADIO_XMTR_RCVR");
        componentTypeVO.setCommTypeList(typeList);

        typeList = new ArrayList<>();
        typeList.add("WSF_BRAWLER_FUEL");
        typeList.add("WSF_FUEL");
        typeList.add("WSF_P6DOF_FUEL");
        typeList.add("WSF_SIX_DOF_FUEL");
        typeList.add("WSF_TABULAR_RATE_FUEL");
        typeList.add("WSF_TANKED_FUEL");
        typeList.add("WSF_VARIABLE_RATE_FUEL");
        componentTypeVO.setFuelTypeList(typeList);

        typeList = new ArrayList<>();
        typeList.add("WSF_AIR_MOVER");
        typeList.add("WSF_ARGO8_MOVER");
        typeList.add("WSF_BRAWLER_MOVER");
        typeList.add("WSF_FIRES_MOVER");
        typeList.add("WSF_FORMATION_FLYER");
        typeList.add("WSF_GROUND_MOVER");
        typeList.add("WSF_GUIDED_MOVER");
        typeList.add("WSF_HYBRID_MOVER");
        typeList.add("WSF_INTEGRATING_SPACE_MOVER");
        typeList.add("WSF_KINEMATIC_MOVER");
        typeList.add("WSF_NORAD_SPACE_MOVER");
        typeList.add("WSF_OFFSET_MOVER");
        typeList.add("WSF_P6DOF_MOVER");
        typeList.add("WSF_PARABOLIC_MOVER");
        typeList.add("WSF_POINT_MASS_SIX_DOF_MOVER");
        typeList.add("WSF_RIGID_BODY_SIX_DOF_MOVER");
        typeList.add("WSF_ROAD_MOVER");
        typeList.add("WSF_ROTORCRAFT_MOVER");
        typeList.add("WSF_SIX_DOF_MOVER_BASE");
        typeList.add("WSF_SPACE_MOVER");
        typeList.add("WSF_STRAIGHT_LINE_MOVER");
        typeList.add("WSF_SUBSURFACE_MOVER");
        typeList.add("WSF_SURFACE_MOVER");
        typeList.add("WSF_TBM_MOVER");
        typeList.add("WSF_TOWED_MOVER");
        typeList.add("WSF_TSPI_MOVER");
        typeList.add("WSF_UNGUIDED_MOVER");
        componentTypeVO.setMoverTypeList(typeList);

        typeList = new ArrayList<>();
        typeList.add("COMM_RECON_PROCESSOR");
        typeList.add("RADAR_RECON_PROCESSOR");
        typeList.add("WSF_AIR_TARGET_FUSE");
        typeList.add("WSF_ASSET_MANAGER");
        typeList.add("WSF_BATTLE_MANAGER");
        typeList.add("WSF_BRAWLER_PROCESSOR");
        typeList.add("WSF_COHERENT_SENSOR_PROCESSOR");
        typeList.add("WSF_DELAY_PROCESSOR");
        typeList.add("WSF_DIRECTION_FINDER_PROCESSOR");
        typeList.add("WSF_DISSEMINATE_C2");
        typeList.add("WSF_EXCHANGE_PROCESSOR");
        typeList.add("WSF_FUSION_CENTER");
        typeList.add("WSF_GROUND_TARGET_FUSE");
        typeList.add("WSF_GUIDANCE_COMPUTER");
        typeList.add("WSF_IMAGE_PROCESSOR");
        typeList.add("WSF_INTERSECT_PROCESSOR");
        typeList.add("WSF_LINK16_COMPUTER");
        typeList.add("WSF_LINKED_PROCESSOR");
        typeList.add("WSF_LINKED_SCRIPT_PROCESSOR");
        typeList.add("WSF_MESSAGE_PROCESSOR");
        typeList.add("WSF_MOVE_PLAN_PROCESSOR");
        typeList.add("WSF_ORBITAL_CONJUNCTION_PROCESSOR");
        typeList.add("WSF_P6DOF_GUIDANCE_COMPUTER");
        typeList.add("WSF_PERCEPTION_PROCESSOR");
        typeList.add("WSF_PERFECT_TRACKER");
        typeList.add("WSF_QUANTUM_TASKER_PROCESSOR");
        typeList.add("WSF_RIPR_PROCESSOR");
        typeList.add("WSF_SA_PROCESSOR");
        typeList.add("WSF_SCRIPT_PROCESSOR");
        typeList.add("WSF_SENSORS_MANAGER");
        typeList.add("WSF_SENSORS_MANAGER_FOV");
        typeList.add("WSF_SIMPLE_SENSORS_MANAGER");
        typeList.add("WSF_SIX_DOF_GUIDANCE_COMPUTER");
        typeList.add("WSF_STATE_MACHINE");
        typeList.add("WSF_TASK_PROCESSOR");
        typeList.add("WSF_THREAT_PROCESSOR");
        typeList.add("WSF_TRACK_CLASSIFIER");
        typeList.add("WSF_TRACK_PROCESSOR");
        typeList.add("WSF_TRACK_STATE_CONTROLLER");
        typeList.add("WSF_TRIMSIM_PROCESSOR");
        typeList.add("WSF_UNCLASS_ASSET_MANAGER");
        typeList.add("WSF_UNCLASS_BM");
        typeList.add("WSF_UNCLASS_DISSEMINATE_C2");
        typeList.add("WSF_UPLINK_PROCESSOR");
        typeList.add("WSF_VIDEO_PROCESSOR");
        typeList.add("WSF_WEAPONS_MANAGER");
        typeList.add("WSF_WEAPONS_MANAGER_AI");
        typeList.add("WSF_WEAPONS_MANAGER_SAM");
        typeList.add("WSF_WEAPON_FUSE");
        typeList.add("WSF_WEAPON_SERVER_PROCESSOR");
        typeList.add("WSF_WEAPON_THREAT_PROCESSOR");
        typeList.add("WSF_WEAPON_TRACK_PROCESSOR");
        componentTypeVO.setProcessorTypeList(typeList);

        typeList = new ArrayList<>();
        typeList.add("COMM_RECON");
        typeList.add("RADAR_RECON");
        typeList.add("WSF_ACOUSTIC_SENSOR");
        typeList.add("WSF_BEAM_DIRECTOR");
        typeList.add("WSF_COMPOSITE_SENSOR");
        typeList.add("WSF_EOIR_SENSOR");
        typeList.add("WSF_ESM_SENSOR");
        typeList.add("WSF_GEOMETRIC_SENSOR");
        typeList.add("WSF_IRST_SENSOR");
        typeList.add("WSF_LADAR_SENSOR");
        typeList.add("WSF_LASER_DESIGNATOR");
        typeList.add("WSF_LASER_TRACKER");
        typeList.add("WSF_NULL_SENSOR");
        typeList.add("WSF_OPTICAL_SENSOR");
        typeList.add("WSF_OTH_RADAR_SENSOR");
        typeList.add("WSF_PASSIVE_SENSOR");
        typeList.add("WSF_RADAR_SENSOR");
        typeList.add("WSF_SAR_SENSOR");
        typeList.add("WSF_SOSM_SENSOR");
        typeList.add("WSF_SURFACE_WAVE_RADAR_SENSOR");
        componentTypeVO.setSensorTypeList(typeList);

        typeList = new ArrayList<>();
        typeList.add("COMM_JAMMER");
        typeList.add("RADAR_JAMMER");
        typeList.add("WSF_CHAFF_WEAPON");
        typeList.add("WSF_CUED_LASER_WEAPON");
        typeList.add("WSF_EXPLICIT_WEAPON");
        typeList.add("WSF_IMPLICIT_WEAPON");
        typeList.add("WSF_INFRARED_DECOY_WEAPON");
        typeList.add("WSF_LASER_WEAPON");
        typeList.add("WSF_P6DOF_EXPLICIT_WEAPON");
        typeList.add("WSF_RF_JAMMER");
        typeList.add("WSF_SIX_DOF_EXPLICIT_WEAPON");
        componentTypeVO.setWeaponTypeList(typeList);
        return componentTypeVO;
    }

    @Override
    public List<ScenarioPlatformBaseVO> getNotAllocatedRoutePlanPlatform(Long scenarioId) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        List<ScenarioPlatform> scenarioPlatformList = baseMapper.selectNotAllocatedRoutePlanPlatform(scenarioId,versionId);
        if (CollUtil.isEmpty(scenarioPlatformList)) {
            return null;
        }
        return BeanUtil.copyToList(scenarioPlatformList,ScenarioPlatformBaseVO.class);
    }

    @Override
    public void delete(ScenarioPlatformDeleteForm scenarioPlatformDeleteForm) {
        LambdaQueryWrapper<ScenarioPlatform> queryWrapper = buildLambdaQueryWrapper(scenarioPlatformDeleteForm.getScenarioId(), Collections.singletonList(scenarioPlatformDeleteForm.getPlatformId()), null);
        remove(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long copy(Long scenarioId, Long newScenarioId,Long versionId,Long platformId) {
        List<ScenarioPlatform> scenarioPlatformList = selectListByScenarioIdAndPlatformId(scenarioId,CollUtils.convert(platformId));
        Long returnPlatformId = null;
        for (ScenarioPlatform scenarioPlatform : scenarioPlatformList) {
            Long oldPlatformId = scenarioPlatform.getId();
            scenarioPlatform.reset();
            scenarioPlatform.setScenarioId(newScenarioId);
            scenarioPlatform.setVersionId(versionId);

            // 平台 ID 不为空是在一个想定内执行复制平台操作,需替换平台名称
            if (ObjectUtil.isNotNull(platformId)) {
                String platformName = generalPlatformName(scenarioId, versionId, scenarioPlatform.getPlatformName());
                scenarioPlatform.setPlatformName(platformName);
            }
            save(scenarioPlatform);
            returnPlatformId = scenarioPlatform.getId();
            // 保存平台参数
            scenarioPlatformParamService.copy(scenarioId,newScenarioId,versionId,oldPlatformId,scenarioPlatform.getId());
            // 保存平台组件
            platformComponentService.copy(scenarioId,newScenarioId,versionId,oldPlatformId,scenarioPlatform.getId());
        }
        return returnPlatformId;
    }

    @Override
    public String generalPlatformName(Long scenarioId,Long versionId, String platformName) {
        if (ObjectUtil.isNull(versionId)) {
            versionId = scenarioCache.getCurrentVersionId(scenarioId);
        }
        GeneralBusinessNameForm generalBusinessNameForm = new GeneralBusinessNameForm();
        generalBusinessNameForm.setBusinessId(scenarioId);
        generalBusinessNameForm.setBusinessName(platformName);
        generalBusinessNameForm.setVersionId(versionId);

        return generalBusinessNameRecordService.generalName(BusinessTypeEnum.SCENARIO,generalBusinessNameForm);
    }

    public String handlerPlatformType(Long platformTypeId, Long platformId,Long scenarioId,Long versionId) {
        if (ObjectUtil.isNull(platformTypeId)) {
            return null;
        }
        PlatformTypeInfoVO platformTypeInfo = FeignUtils.invokeAndGetData(() -> platformTypeFeign.getPlatformTypeInfo(platformTypeId), ErrorConstants.SCENARIO_FEIGN_ERROR_MESSAGE);
        List<ParameterVO> parameters = platformTypeInfo.getParameters();
        scenarioPlatformParamService.saveBatch(parameters,platformId,scenarioId, versionId);

        List<PlatformTypeInfoVO.ComponentInfo> components = platformTypeInfo.getComponents();
        platformComponentService.create(components,platformId,scenarioId,versionId);
        return platformTypeInfo.getModel3dName();
    }

    private ScenarioPlatformInfoVO convertScenarioPlatformInfoVO(ScenarioPlatform scenarioPlatform, List<ScenarioPlatformComponent> platformComponentList, ScenarioRoutePlan scenarioRoutePlan, List<ScenarioRouteWayPoint> scenarioRouteWayPointList) {
        if (ObjectUtil.isNull(scenarioPlatform)) {
            return null;
        }
        ScenarioPlatformInfoVO platformInfoVO = BeanUtil.toBean(scenarioPlatform, ScenarioPlatformInfoVO.class);

        // 组件
        if (CollUtil.isNotEmpty(platformComponentList)) {
            List<ScenarioPlatformInfoVO.Component> result = new ArrayList<>();
            platformInfoVO.setComponents(result);
            ScenarioPlatformInfoVO.Component component;
            for (ScenarioPlatformComponent platformComponent : platformComponentList) {
                component = new ScenarioPlatformInfoVO.Component();
                result.add(component);
                component.setId(platformComponent.getId());
                component.setName(platformComponent.getComponentName());
                component.setType(platformComponent.getComponentType());
            }
        }

        // 路径规划
        if (ObjectUtil.isNotNull(scenarioRoutePlan) && CollUtils.isNotEmpty(scenarioRouteWayPointList)) {
            Map<Long, List<ScenarioRouteWayPoint>> routeWayPointMap = CollUtils.groupBy(scenarioRouteWayPointList, ScenarioRouteWayPoint::getRoutePlanId);
            List<ScenarioRoutePlanVO> routePlanVOList = routePlanService.convertScenarioRoutePlanVO(Collections.singletonList(scenarioRoutePlan), routeWayPointMap);
            if (CollUtil.isNotEmpty(routePlanVOList)) {
                platformInfoVO.setRoute(routePlanVOList.get(0));
            }

        }
        return platformInfoVO;
    }

    private ScenarioPlatform getByScenarioIdAndPlatformId(Long scenarioId,Long platformId) {
        LambdaQueryWrapper<ScenarioPlatform> queryWrapper = buildLambdaQueryWrapper(scenarioId, ObjectUtil.isNull(platformId) ? null : Collections.singletonList(platformId),null);
        return getOne(queryWrapper);
    }


    private void validateNameExist(Long scenarioId, String platformName) {
        boolean exist = externalValidateNameExist(scenarioId, platformName);
        if (exist) {
            throw new ServiceException("该想定中平台名称已存在");
        }
    }

    @Override
    public boolean externalValidateNameExist(Long businessId,String platformName) {
        LambdaQueryWrapper<ScenarioPlatform> queryWrapper = buildLambdaQueryWrapper(businessId, null, CollUtils.convert(platformName));
        return count(queryWrapper) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveScenarioPlatform(Long scenarioId, Long versionId, String side, Long platformTypeId, List<ScenarioForceComposition> forceCompositionList) {
        List<String> platformNameList = CollUtils.mapToList(forceCompositionList, ScenarioForceComposition::getName);
        validateNameListExist(platformNameList,scenarioId);
        Result<PlatformTypeInfoVO> result = platformTypeFeign.getPlatformTypeInfo(platformTypeId);
        FeignUtils.validateSuccess(result,"调用想定服务失败");
        PlatformTypeInfoVO platformTypeInfoVO = result.getData();

        List<ScenarioPlatform> saveList = new ArrayList<>();
        ScenarioPlatform scenarioPlatform;
        for (ScenarioForceComposition scenarioForceComposition : forceCompositionList) {
            scenarioPlatform = new ScenarioPlatform();
            saveList.add(scenarioPlatform);
            scenarioPlatform.setPlatformName(scenarioForceComposition.getName());
            scenarioPlatform.setScenarioId(scenarioId);
            scenarioPlatform.setVersionId(versionId);
            scenarioPlatform.setPlatformType(platformTypeInfoVO.getName());
            scenarioPlatform.setCamp(side);
            scenarioPlatform.setLatitude(new BigDecimal(0));
            scenarioPlatform.setLongitude(new BigDecimal(0));
            scenarioPlatform.setAltitude(new BigDecimal(0));
            scenarioPlatform.setForceCompositionId(scenarioForceComposition.getId());
        }
        saveBatch(saveList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ScenarioPlatformEditForm platformEditForm) {
        ScenarioPlatform scenarioPlatform = BeanUtil.toBean(platformEditForm, ScenarioPlatform.class);
        updateById(scenarioPlatform);

        // 修改路径规划平台初始坐标
        routePlanService.updatePlatformInitialCoordinate(platformEditForm.getScenarioId(),scenarioPlatform.getId(),scenarioPlatform.getLongitude(),scenarioPlatform.getLatitude());
    }

    @Override
    public List<ScenarioPlatformBaseVO> getPlatformOrTypeParents(Long scenarioId, Long platformId) {
        List<ScenarioPlatformBaseVO> result = new ArrayList<>();
        ScenarioPlatform scenarioPlatform = validateExist(platformId);
        Long platformTypeId = scenarioPlatform.getPlatformTypeId();

        if (ObjectUtil.isNotNull(platformTypeId)) {
            List<PlatformTypeVO> platformTypeVOS = FeignUtils.invokeAndGetData(() -> platformTypeFeign.getPlatformTypeParent(platformTypeId,CommConstants.YES), ErrorConstants.SCENARIO_FEIGN_ERROR_MESSAGE);
            List<ScenarioPlatformBaseVO> platformBase = platformTypeVOS.stream().map(item -> {
                ScenarioPlatformBaseVO scenarioPlatformBaseVO = new ScenarioPlatformBaseVO();
                scenarioPlatformBaseVO.setId(item.getId());
                scenarioPlatformBaseVO.setPlatformName(item.getName());
                return scenarioPlatformBaseVO;
            }).collect(Collectors.toList());
            result.addAll(platformBase);
        } else {
            ScenarioPlatformBaseVO baseVO = new ScenarioPlatformBaseVO();
            baseVO.setPlatformName("WSF_PLATFORM");
            result.add(baseVO);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copyPlatform(ScenarioPlatformCopyForm scenarioPlatformCopyForm) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioPlatformCopyForm.getScenarioId());
        // 复制平台、平台参数、组件、组件参数
        Long newPlatformId = copy(scenarioPlatformCopyForm.getScenarioId(), scenarioPlatformCopyForm.getScenarioId(), versionId, scenarioPlatformCopyForm.getPlatformId());
        // 复制路径规划
        routePlanService.copy(scenarioPlatformCopyForm.getScenarioId(),scenarioPlatformCopyForm.getScenarioId(),versionId,scenarioPlatformCopyForm.getPlatformId(),newPlatformId);
    }

    @Override
    public void deletePlatformByForceCompositionId(Long scenarioId, Long forceCompositionId) {
        LambdaQueryWrapper<ScenarioPlatform> queryWrapper = buildLambdaQueryWrapper(scenarioId, null, null);
        queryWrapper.eq(ScenarioPlatform::getForceCompositionId,forceCompositionId);
        List<ScenarioPlatform> scenarioPlatformList = list(queryWrapper);
        if (CollUtils.isEmpty(scenarioPlatformList)) {
            return;
        }
        List<Long> platformIdList = CollUtils.mapToList(scenarioPlatformList, ScenarioPlatform::getId);
        removeByIds(platformIdList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editPlatformRoutePlan(ScenarioPlatformRoutePlanEditForm scenarioPlatformRoutePlanEditForm) {
        Long scenarioId = scenarioPlatformRoutePlanEditForm.getScenarioId();
        Long platformId = scenarioPlatformRoutePlanEditForm.getPlatformId();
        LambdaQueryWrapper<ScenarioPlatform> queryWrapper = buildLambdaQueryWrapper(scenarioId, CollUtils.convert(platformId), null);
        ScenarioPlatform scenarioPlatform = getOne(queryWrapper);

        scenarioPlatform.setLongitude(scenarioPlatformRoutePlanEditForm.getLongitude());
        scenarioPlatform.setLatitude(scenarioPlatformRoutePlanEditForm.getLatitude());
        updateById(scenarioPlatform);

        List<ScenarioRouteWayPoint> routeWayPoints = BeanUtil.copyToList(scenarioPlatformRoutePlanEditForm.getRoutePlans(), ScenarioRouteWayPoint.class);
        routeWayPointService.updateBatchById(routeWayPoints);
    }

    @Override
    public List<ScenarioPlatformVO> selectListOnlyCommByScenarioId(Long scenarioId) {
        List<ScenarioPlatform> scenarioPlatformList = selectListByScenarioId(scenarioId);

        List<Long> platformIdList = CollUtils.mapToList(scenarioPlatformList, ScenarioPlatform::getId);
        Map<Long,List<ScenarioPlatformComponent>> platformComponentMap = platformComponentService.selectMapOnlyCommByScenarioIdAndPlatformId(scenarioId,platformIdList);

        List<ScenarioPlatformVO> result = new ArrayList<>();
        for (ScenarioPlatform scenarioPlatform : scenarioPlatformList) {
            // 平台无设备,过滤掉
            if (!platformComponentMap.containsKey(scenarioPlatform.getId())) {
                continue;
            }
            ScenarioPlatformVO scenarioPlatformVO = BeanUtil.toBean(scenarioPlatform, ScenarioPlatformVO.class);
            result.add(scenarioPlatformVO);
            List<ScenarioPlatformComponent> platformComponentList = platformComponentMap.get(scenarioPlatform.getId());
            List<ScenarioPlatformVO.ComponentListVO> componentListVOList = platformComponentList.stream().map(item -> {
                ScenarioPlatformVO.ComponentListVO component = new ScenarioPlatformVO.ComponentListVO();
                component.setId(item.getId());
                component.setName(item.getComponentName());
                component.setType(item.getComponentTypeName());
                return component;
            }).collect(Collectors.toList());
            scenarioPlatformVO.setComponents(componentListVOList);
        }
        return result;
    }

    @Override
    public Map<String, ScenarioPlatform> selectMapByScenarioId(Long scenarioId) {
        List<ScenarioPlatform> scenarioPlatformList = selectListByScenarioId(scenarioId);
        return CollUtils.listToMap(scenarioPlatformList,ScenarioPlatform::getPlatformName);
    }

    private ScenarioPlatform validateExist(Long platformId) {
        ScenarioPlatform scenarioPlatform = getById(platformId);
        if (ObjectUtil.isNull(scenarioPlatform)) {
            throw new ServiceException("想定平台不存在");
        }
        return scenarioPlatform;
    }

    private void validateNameListExist(List<String> platformNameList, Long scenarioId) {
        LambdaQueryWrapper<ScenarioPlatform> queryWrapper = buildLambdaQueryWrapper(scenarioId, null, platformNameList);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("添加的平台名称已存在,请联系管理员");
        }
    }

    private LambdaQueryWrapper<ScenarioPlatform> buildLambdaQueryWrapper(Long scenarioId,Collection<Long> platformIdList,List<String> platformNameList) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioPlatform.class)
                .eq(ScenarioPlatform::getScenarioId, scenarioId)
                .eq(ScenarioPlatform::getVersionId,versionId)
                .in(CollUtils.isNotEmpty(platformIdList),ScenarioPlatform::getId, platformIdList)
                .in(CollUtils.isNotEmpty(platformNameList),ScenarioPlatform::getPlatformName,platformNameList);
    }
}
