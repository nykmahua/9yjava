package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.form.scenario.environment.ScenarioEnvironmentEditForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioEnvironmental;
import com.vire.code.scenario.core.entity.vo.scenario.environment.ScenarioEnvironmentInfoVO;
import com.vire.code.scenario.core.enums.EnvironmentEnum;
import com.vire.code.scenario.core.mapper.scenario.ScenarioEnvironmentalMapper;
import com.vire.code.scenario.core.service.IScenarioEnvironmentalService;
import com.vire.code.scenario.core.utils.NumberUtils;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 想定环境模型表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:55:54
 */
@Service
public class ScenarioEnvironmentalServiceImpl extends ServiceImpl<ScenarioEnvironmentalMapper, ScenarioEnvironmental> implements IScenarioEnvironmentalService {

    @Resource
    private ScenarioCache scenarioCache;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveEnvironment(ScenarioEnvironmentEditForm req) {
        Long versionId = scenarioCache.getCurrentVersionId(req.getScenarioId());
        ScenarioEnvironmental environmental = convertEnvironmental(req,req.getScenarioId());
        environmental.setVersionId(versionId);
        saveOrUpdate(environmental);
    }

    @Override
    public ScenarioEnvironmentInfoVO getEnvironmental(Long scenarioId) {
        ScenarioEnvironmental environmental = getByScenarioId(scenarioId);
        return convertEnvironmentalParamVO(environmental);
    }

    @Override
    public ScenarioEnvironmental getByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioEnvironmental> queryWrapper = buildLambdaQueryWrapper(scenarioId);
        return getOne(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copy(Long scenarioId, Long newScenarioId, Long versionId) {
        ScenarioEnvironmental scenarioEnvironmental = getByScenarioId(scenarioId);
        scenarioEnvironmental.reset();
        scenarioEnvironmental.setScenarioId(newScenarioId);
        scenarioEnvironmental.setVersionId(versionId);
        save(scenarioEnvironmental);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveEnvironment(GenerateScenarioSaveRequest.EnvironmentModel environment, Long scenarioId, Long versionId) {
        if (ObjectUtil.isNull(environment)) {
            return;
        }
        ScenarioEnvironmental environmental = BeanUtil.toBean(environment, ScenarioEnvironmental.class);

        String landCover = EnvironmentEnum.LandCoverEnum.getScript(environment.getLandCover());
        String terrain = EnvironmentEnum.LandFormation.getScript(environment.getTerrain());
        String seaState = EnvironmentEnum.SeaStateEnum.getScript(environment.getSeaState());
        environmental.setLandCover(landCover);
        environmental.setTerrain(terrain);
        environmental.setSeaState(seaState);
        environmental.setScenarioId(scenarioId);
        environmental.setVersionId(versionId);
        save(environmental);
    }

    private ScenarioEnvironmentInfoVO convertEnvironmentalParamVO(ScenarioEnvironmental environmental) {
        ScenarioEnvironmentInfoVO vo = new ScenarioEnvironmentInfoVO();
        if (ObjectUtil.isNull(environmental)) {
            return vo;
        }
        if (StrUtils.isNotBlank(environmental.getLandCover())) {
            vo.setLandCover(environmental.getLandCover());
        }

        if (StrUtils.isNotBlank(environmental.getTerrain())) {
            vo.setLandFormation(environmental.getTerrain());
        }

        if (StrUtils.isNotBlank(environmental.getSeaState())) {
            vo.setSeaState(environmental.getSeaState());
        }

        if (ObjectUtil.isNotNull(environmental.getWindSpeed())) {
            vo.setWindSpeed(NumberUtils.processDecimalScaleFive(environmental.getWindSpeed()) + " m/s");
        }

        if (ObjectUtil.isNotNull(environmental.getWindDirection())) {
            vo.setWindDirection(NumberUtils.processDecimalScaleFive(environmental.getWindDirection()) + " degrees");
        }

        if (ObjectUtil.isNotNull(environmental.getCloudRangeMin()) || ObjectUtil.isNotNull(environmental.getCloudRangeMax())) {
            vo.setCloudAltitudeLimits(NumberUtils.processDecimalScaleFive(environmental.getCloudRangeMin()) + " m " + NumberUtils.processDecimalScaleFive(environmental.getCloudRangeMax()) + " m");
        }

        if (ObjectUtil.isNotNull(environmental.getWaterDensity())) {
            vo.setCloudWaterDensity(NumberUtils.processDecimalScaleFive(environmental.getWaterDensity()) + " kg/m^3");
        }

        if (ObjectUtil.isNotNull(environmental.getRainfallHeight())) {
            vo.setRainAltitudeLimit(NumberUtils.processDecimalScaleFive(environmental.getRainfallHeight()) + " m");
        }

        if (ObjectUtil.isNotNull(environmental.getRainfallRate())) {
            vo.setRainRate(NumberUtils.processDecimalScaleFive(environmental.getRainfallRate()) + " m/s");
        }
        return vo;
    }

    private ScenarioEnvironmental convertEnvironmental(ScenarioEnvironmentEditForm req, Long scenarioId) {
        List<ScenarioEnvironmentEditForm.NameValueParam> paramList = req.getParamList();
        if (CollUtil.isEmpty(paramList)) {
            throw new ServiceException("设置参数为空");
        }

        ScenarioEnvironmental environmental = getEnvironmentalOrInitByScenarioId(scenarioId);
        for (ScenarioEnvironmentEditForm.NameValueParam nameValueParam : paramList) {

            if (nameValueParam.getName().equals("land_cover")) {
                environmental.setLandCover(nameValueParam.getValue());
            }

            if (nameValueParam.getName().equals("land_formation")) {
                environmental.setTerrain(nameValueParam.getValue());
            }

            if (nameValueParam.getName().equals("sea_state")) {
                environmental.setSeaState(nameValueParam.getValue());
            }

            if (nameValueParam.getName().equals("wind_speed")) {
                environmental.setWindSpeed(getParamValue(nameValueParam));
            }

            if (nameValueParam.getName().equals("wind_direction")) {
                environmental.setWindDirection(getParamValue(nameValueParam));
            }

            if (nameValueParam.getName().equals("cloud_altitude_limits")) {
                String value = nameValueParam.getValue();
                String[] split = StrUtils.splitValidate(value, CommConstants.BLANK_SPACE, 4);
                environmental.setCloudRangeMin(new BigDecimal(split[0]));
                environmental.setCloudRangeMax(new BigDecimal(split[2]));
            }

            if (nameValueParam.getName().equals("cloud_water_density")) {
                environmental.setWaterDensity(getParamValue(nameValueParam));
            }

            if (nameValueParam.getName().equals("rain_altitude_limit")) {
                environmental.setRainfallHeight(getParamValue(nameValueParam));
            }

            if (nameValueParam.getName().equals("rain_rate")) {
                environmental.setRainfallRate(getParamValue(nameValueParam));
            }
        }
        return environmental;
    }

    private BigDecimal getParamValue(ScenarioEnvironmentEditForm.NameValueParam nameValueParam) {
        String value = nameValueParam.getValue();
        String[] split = StrUtils.splitValidate(value, CommConstants.BLANK_SPACE, 2);
        return new BigDecimal(split[0]);
    }

    public ScenarioEnvironmental getEnvironmentalOrInitByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioEnvironmental> queryWrapper = buildLambdaQueryWrapper(scenarioId);
        ScenarioEnvironmental environmental = getOne(queryWrapper);

        if (ObjectUtil.isNull(environmental)) {
            environmental = new ScenarioEnvironmental();
            environmental.setScenarioId(scenarioId);
        }
        return environmental;
    }

    public LambdaQueryWrapper<ScenarioEnvironmental> buildLambdaQueryWrapper(Long scenarioId) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioEnvironmental.class)
                .eq(ScenarioEnvironmental::getScenarioId, scenarioId)
                .eq(ScenarioEnvironmental::getVersionId,versionId);

    }
}
