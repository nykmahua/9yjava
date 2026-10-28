package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.form.scenario.scenario.SimulationEventItemAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.SimulationGeneralAddForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioSimulationParameterConfig;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.config.ScenarioSimulationParameterConfigInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.config.SimulationEventSettingVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.config.SimulationEventVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.config.SimulationGeneralSettingVO;
import com.vire.code.scenario.core.enums.EventEnum;
import com.vire.code.scenario.core.enums.GeneralSettingFieldEnum;
import com.vire.code.scenario.core.mapper.scenario.ScenarioSimulationParameterConfigMapper;
import com.vire.code.scenario.core.service.IScenarioSimulationParameterConfigService;
import com.vire.code.scenario.core.utils.NumberUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 想定仿真参数配置表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-29 12:03:25
 */
@Service
public class ScenarioSimulationParameterConfigServiceImpl extends ServiceImpl<ScenarioSimulationParameterConfigMapper, ScenarioSimulationParameterConfig> implements IScenarioSimulationParameterConfigService {

    @Resource
    private ScenarioCache scenarioCache;

    @Override
    public ScenarioSimulationParameterConfigInfoVO getSimulationParameterConfigInfo(Long scenarioId) {
        LambdaQueryWrapper<ScenarioSimulationParameterConfig> queryWrapper = buildLambdaQueryWrapper(scenarioId);
        ScenarioSimulationParameterConfig simulationParameterConfig = getOne(queryWrapper);
        return null;
    }

    @Override
    public List<SimulationEventSettingVO> getEventSetting(Long scenarioId) throws JsonProcessingException {
        ScenarioSimulationParameterConfig simulationParameterConfig = getByScenarioId(scenarioId);
        JSONObject jsonObject = initConfigMap(simulationParameterConfig);
        return buildSimulationEventSettingVO(jsonObject);
    }

    @Override
    public SimulationEventVO getEventList(Long scenarioId) throws JsonProcessingException {
        ScenarioSimulationParameterConfig simulationParameterConfig = getByScenarioId(scenarioId);
        JSONObject jsonObject = initConfigMap(simulationParameterConfig);
        return buildSimulationEventVO(jsonObject);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(SimulationEventItemAddForm simulationEventItemAddForm) {
        Long versionId = scenarioCache.getCurrentVersionId(simulationEventItemAddForm.getScenarioId());
        LambdaQueryWrapper<ScenarioSimulationParameterConfig> queryWrapper = buildLambdaQueryWrapper(simulationEventItemAddForm.getScenarioId());
        ScenarioSimulationParameterConfig simulationParameterConfig = getOne(queryWrapper);
        if (simulationParameterConfig == null) {
            simulationParameterConfig = new ScenarioSimulationParameterConfig();
        }
        simulationParameterConfig.setVersionId(versionId);
        JSONObject jsonObject = new JSONObject();
        if (ObjectUtil.isNotNull(simulationParameterConfig)) {
            if (StrUtils.isNotBlank(simulationParameterConfig.getConfig())) {
                jsonObject = JSONObject.parse(simulationParameterConfig.getConfig());
            }
        } else {
            simulationParameterConfig = new ScenarioSimulationParameterConfig();
            simulationParameterConfig.setScenarioId(simulationEventItemAddForm.getScenarioId());
        }

        List<SimulationEventItemAddForm.Event> paraList = simulationEventItemAddForm.getParaList();
        for (SimulationEventItemAddForm.Event event : paraList) {
            jsonObject.put(event.getName(), event.getValue());
        }
        String config = JSONObject.toJSONString(jsonObject);
        simulationParameterConfig.setConfig(config);
        saveOrUpdate(simulationParameterConfig);
    }

    private SimulationEventVO buildSimulationEventVO(JSONObject jsonObject) {
        SimulationEventVO event = new SimulationEventVO();
        event.setName(EventEnum.ALL.getCommand());
        event.setState(EventEnum.ALL.getDefaultValue());
        if (jsonObject.containsKey(EventEnum.ALL.getCommand())) {
            event.setState(jsonObject.get(EventEnum.ALL.getCommand()).toString());
        }

        List<SimulationEventVO.EventState> eventStateList = new ArrayList<>();
        event.setItems(eventStateList);
        SimulationEventVO.EventState eventState;
        for (EventEnum.EventParameterEnum eventParameterEnum : EventEnum.EventParameterEnum.values()) {
            eventState = new SimulationEventVO.EventState();
            eventStateList.add(eventState);
            editEventState(eventState, eventParameterEnum.getCommand(), eventParameterEnum.getDefaultValue(), jsonObject);
        }

        List<SimulationEventVO> childrenEventList = new ArrayList<>();
        event.setChildren(childrenEventList);
        SimulationEventVO eventVO;
        EventEnum.EventChildren[] eventChildren = EventEnum.EventChildren.values();
        List<EventEnum.EventChildren> rootEventList = Arrays.stream(eventChildren).filter(item -> item.getParentId().equals(0L)).collect(Collectors.toList());
        List<EventEnum.EventChildren> eventChildrenList = Arrays.stream(eventChildren).filter(item -> !item.getParentId().equals(0L)).collect(Collectors.toList());
        Map<Long, List<EventEnum.EventChildren>> eventChildMap = CollUtils.groupBy(eventChildrenList, EventEnum.EventChildren::getParentId);
        for (EventEnum.EventChildren children : rootEventList) {
            eventVO = new SimulationEventVO();
            childrenEventList.add(eventVO);
            eventVO.setName(children.getCommand());
            eventVO.setState(children.getDefaultValue());
            if (jsonObject.containsKey(children.getCommand())) {
                String state = jsonObject.get(children.getCommand()).toString();
                eventVO.setState(state);
            }

            List<SimulationEventVO.EventState> eventStateChildList = new ArrayList<>();
            eventVO.setItems(eventStateChildList);
            List<EventEnum.EventChildren> childrenList = eventChildMap.get(children.getId());
            for (EventEnum.EventChildren eventChild : childrenList) {
                eventState = new SimulationEventVO.EventState();
                eventStateChildList.add(eventState);
                editEventState(eventState, eventChild.getCommand(), eventChild.getDefaultValue(), jsonObject);
            }
        }
        return event;
    }

    private void editEventState(SimulationEventVO.EventState event, String command, String defaultValue, JSONObject jsonObject) {
        event.setName(command);
        event.setState(defaultValue);
        if (jsonObject.containsKey(command)) {
            String state = jsonObject.get(command).toString();
            event.setState(state);
        }
    }

    private JSONObject initConfigMap(ScenarioSimulationParameterConfig simulationParameterConfig) throws JsonProcessingException {
        boolean condition = ObjectUtil.isNull(simulationParameterConfig) || StrUtils.isBlank(simulationParameterConfig.getConfig());
        if (condition) {
            return new JSONObject();
        }
        return JSONObject.parse(simulationParameterConfig.getConfig());
    }

    private List<SimulationEventSettingVO> buildSimulationEventSettingVO(JSONObject jsonObject) {
        EventEnum.EventOutputEnum[] values = EventEnum.EventOutputEnum.values();
        List<SimulationEventSettingVO> result = new ArrayList<>();
        SimulationEventSettingVO eventSetting;
        for (EventEnum.EventOutputEnum eventOutputEnum : values) {
            eventSetting = new SimulationEventSettingVO();
            result.add(eventSetting);
            eventSetting.setName(eventOutputEnum.getCommand());
            eventSetting.setValue(eventOutputEnum.getDefaultValue());
            if (jsonObject.containsKey(eventOutputEnum.getCommand())) {
                String value = jsonObject.get(eventOutputEnum.getCommand()).toString();
                eventSetting.setValue(value);
                eventSetting.setIsAdd(Boolean.TRUE.toString());
            }
        }
        return result;
    }

    @Override
    public ScenarioSimulationParameterConfig getByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioSimulationParameterConfig> queryWrapper = buildLambdaQueryWrapper(scenarioId);
        return getOne(queryWrapper);
    }

    @Override
    public void copy(Long scenarioId, Long newScenarioId, Long versionId) {
        // TODO
    }

    @Override
    public SimulationGeneralSettingVO getGeneralSetting(Long scenarioId) {
        ScenarioSimulationParameterConfig simulationParameterConfig = getByScenarioId(scenarioId);
        return buildSimulationGeneralSettingVO(simulationParameterConfig);
    }

    private SimulationGeneralSettingVO buildSimulationGeneralSettingVO(ScenarioSimulationParameterConfig simulationParameterConfig) {
        SimulationGeneralSettingVO generalSetting = new SimulationGeneralSettingVO();
        JSONObject jsonObject = new JSONObject();
        if (ObjectUtil.isNotNull(simulationParameterConfig) && StrUtils.isNotBlank(simulationParameterConfig.getGeneralConfig())) {
            jsonObject = JSONObject.parse(simulationParameterConfig.getGeneralConfig());
        }
        LocalDateTime currentDateTime = LocalDateTime.now();

        // 开始时间
        String defaultValue = getGeneralSettingDefaultValue(jsonObject, GeneralSettingFieldEnum.START_DATE, currentDateTime);
        String[] date = StrUtils.splitValidate(defaultValue, "-", 3);
        generalSetting.setStartYear(Integer.valueOf(date[0]));
        generalSetting.setStartEpochYear(Integer.valueOf(date[0]));
        generalSetting.setStartMonth(Integer.valueOf(date[1]));
        generalSetting.setStartEpochMonth(Integer.valueOf(date[1]));
        generalSetting.setStartDay(Integer.valueOf(date[2]));
        generalSetting.setStartEpochDay(Integer.valueOf(date[2]));

        defaultValue = getGeneralSettingDefaultValue(jsonObject, GeneralSettingFieldEnum.START_TIME, currentDateTime);
        if (defaultValue.contains("T")) {
            defaultValue = defaultValue.replace("T", "");
        }
        generalSetting.setStartTime(defaultValue);

        // 仿真步长
        defaultValue = getGeneralSettingDefaultValue(jsonObject, GeneralSettingFieldEnum.FRAME_TIME);
        generalSetting.setFrameTime(defaultValue);

        // 仿真时长
        defaultValue = getGeneralSettingDefaultValue(jsonObject, GeneralSettingFieldEnum.END_TIME);
        generalSetting.setEndTime(defaultValue);

        // 是否启用仿真线程
        defaultValue = getGeneralSettingDefaultValue(jsonObject, GeneralSettingFieldEnum.MULTI_THREAD);
        generalSetting.setMultiThread(Boolean.valueOf(defaultValue));

        // 线程数量
        defaultValue = getGeneralSettingDefaultValue(jsonObject, GeneralSettingFieldEnum.NUMBER_OF_THREADS);
        generalSetting.setNumberOfThreads(Integer.valueOf(defaultValue));

        // 多线程更新时间
        defaultValue = getGeneralSettingDefaultValue(jsonObject, GeneralSettingFieldEnum.MULTI_THREAD_UPDATE_INTERVAL);
        generalSetting.setMultiThreadUpdateInterval(defaultValue);

        // 平台更新间隔
        defaultValue = getGeneralSettingDefaultValue(jsonObject, GeneralSettingFieldEnum.PLATFORM_UPDATE_MULTIPLIER);
        generalSetting.setPlatformUpdateMultiplier(NumberUtils.roundDecimals(new BigDecimal(defaultValue), 5));

        // 传感器更新间隔
        defaultValue = getGeneralSettingDefaultValue(jsonObject, GeneralSettingFieldEnum.SENSOR_UPDATE_MULTIPLIER);
        generalSetting.setSensorUpdateMultiplier(NumberUtils.roundDecimals(new BigDecimal(defaultValue), 5));

        // 传感器更新超时时间
        defaultValue = getGeneralSettingDefaultValue(jsonObject, GeneralSettingFieldEnum.SENSOR_UPDATE_BREAK_TIME);
        generalSetting.setSensorUpdateBreakTime(defaultValue);

        // 进程优先级
        defaultValue = getGeneralSettingDefaultValue(jsonObject, GeneralSettingFieldEnum.PROCESS_PRIORITY);
        generalSetting.setSensorUpdateBreakTime(defaultValue);
        return generalSetting;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGeneralSetting(SimulationGeneralAddForm simulationGeneralAddForm) {
        Long versionId = scenarioCache.getCurrentVersionId(simulationGeneralAddForm.getScenarioId());
        LambdaQueryWrapper<ScenarioSimulationParameterConfig> queryWrapper = buildLambdaQueryWrapper(simulationGeneralAddForm.getScenarioId());
        ScenarioSimulationParameterConfig simulationParameterConfig = getOne(queryWrapper);


        JSONObject jsonObject = new JSONObject();
        if (ObjectUtil.isNotNull(simulationParameterConfig)) {
            if (StrUtils.isNotBlank(simulationParameterConfig.getGeneralConfig())) {
                jsonObject = JSONObject.parse(simulationParameterConfig.getGeneralConfig());
            }
        } else {
            simulationParameterConfig = new ScenarioSimulationParameterConfig();
            simulationParameterConfig.setScenarioId(simulationGeneralAddForm.getScenarioId());
        }
        simulationParameterConfig.setVersionId(versionId);

        List<SimulationGeneralAddForm.Event> paramList = simulationGeneralAddForm.getParamList();
        for (SimulationGeneralAddForm.Event event : paramList) {
            jsonObject.put(event.getName(), event.getValue());
        }
        String config = JSONObject.toJSONString(jsonObject);
        simulationParameterConfig.setGeneralConfig(config);
        saveOrUpdate(simulationParameterConfig);
    }

    @Override
    public void saveSimulationConfig(GenerateScenarioSaveRequest.EventModel eventModel, Long scenarioId, Long versionId) {
        if (ObjectUtil.isNull(eventModel)) {
            return;
        }
        GenerateScenarioSaveRequest.GeneralConfigModel generalConfig = eventModel.getGeneralConfig();
        String generalConfigJSON = JSONObject.toJSONString(generalConfig);


        GenerateScenarioSaveRequest.ConfigModel config = eventModel.getConfig();
        String configJSON = buildConfig(config);

        ScenarioSimulationParameterConfig simulationParameterConfig = new ScenarioSimulationParameterConfig();
        simulationParameterConfig.setGeneralConfig(generalConfigJSON);
        simulationParameterConfig.setConfig(configJSON);
        simulationParameterConfig.setScenarioId(scenarioId);
        simulationParameterConfig.setVersionId(versionId);
        save(simulationParameterConfig);
    }

    private String buildConfig(GenerateScenarioSaveRequest.ConfigModel config) {
        if (ObjectUtil.isNull(config)) {
            return null;
        }
        JSONObject jsonObject = new JSONObject();

        for (EventEnum.ConfigFieldEnum field : EventEnum.ConfigFieldEnum.values()) {
            Boolean value = field.getValue(config);
            if (Boolean.TRUE.equals(value)) {
                jsonObject.put(field.getCommand(), true);
            }
        }
        if (StrUtils.isNotBlank(config.getFile()) && !"NULL".equals(config.getFile())) {
            jsonObject.put(EventEnum.EventOutputEnum.FILE.getCommand(), "output/review.evt");
        }
        if (StrUtils.isNotBlank(config.getLatLonFormat())) {
            jsonObject.put(EventEnum.EventOutputEnum.LAT_LON_FORMAT.getCommand(), config.getLatLonFormat());
        }
        if (StrUtils.isNotBlank(config.getTimeFormat())) {
            jsonObject.put(EventEnum.EventOutputEnum.TIME_FORMAT.getCommand(), config.getTimeFormat());
        }
        return JSONObject.toJSONString(jsonObject);
    }

    private String getGeneralSettingDefaultValue(JSONObject jsonObject, GeneralSettingFieldEnum generalSettingFieldEnum) {
        return getGeneralSettingDefaultValue(jsonObject, generalSettingFieldEnum, LocalDateTime.now());
    }

    private String getGeneralSettingDefaultValue(JSONObject jsonObject, GeneralSettingFieldEnum generalSettingFieldEnum, LocalDateTime currentDateTime) {
        return generalSettingFieldEnum.getValueOrDefault(jsonObject, currentDateTime).toString();
    }

    private LambdaQueryWrapper<ScenarioSimulationParameterConfig> buildLambdaQueryWrapper(Long scenarioId) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioSimulationParameterConfig.class)
                .eq(ScenarioSimulationParameterConfig::getScenarioId, scenarioId)
                .eq(ScenarioSimulationParameterConfig::getVersionId, versionId);
    }
}
