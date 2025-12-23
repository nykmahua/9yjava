package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.form.scenario.environment.EnvironmentEditForm;
import com.vire.code.scenario.core.entity.model.scenario.Environmental;
import com.vire.code.scenario.core.entity.vo.scenario.environment.EnvironmentParamVO;
import com.vire.code.scenario.core.mapper.scenario.EnvironmentalMapper;
import com.vire.code.scenario.core.service.IEnvironmentalService;
import com.vire.code.scenario.core.utils.NumberUtils;
import com.vire.code.scenario.core.utils.StrUtils;
import com.vire.code.scenario.core.utils.scripts.ScriptBlockUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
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
public class EnvironmentalServiceImpl extends ServiceImpl<EnvironmentalMapper, Environmental> implements IEnvironmentalService {


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveEnvironment(EnvironmentEditForm req) {
        Environmental environmental = convertEnvironmental(req,req.getScenarioId());
        saveOrUpdate(environmental);
    }

    @Override
    public EnvironmentParamVO getEnvironmental(Long scenarioId) {
        Environmental environmental = getEnvironmentalByScenarioId(scenarioId);
        return convertEnvironmentalParamVO(environmental);
    }

    @Override
    public Environmental getEnvironmentalByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<Environmental> queryWrapper = Wrappers.lambdaQuery(Environmental.class)
                .eq(Environmental::getScenarioId, scenarioId);
        return getOne(queryWrapper);
    }

    private EnvironmentParamVO convertEnvironmentalParamVO(Environmental environmental) {
        EnvironmentParamVO vo = new EnvironmentParamVO();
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

    private Environmental convertEnvironmental(EnvironmentEditForm req,Long scenarioId) {
        List<EnvironmentEditForm.NameValueParam> paramList = req.getParamList();
        if (CollUtil.isEmpty(paramList)) {
            throw new ServiceException("设置参数为空");
        }

        Environmental environmental = getEnvironmentalOrInitByScenarioId(scenarioId);
        for (EnvironmentEditForm.NameValueParam nameValueParam : paramList) {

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

    private BigDecimal getParamValue(EnvironmentEditForm.NameValueParam nameValueParam) {
        String value = nameValueParam.getValue();
        String[] split = StrUtils.splitValidate(value, CommConstants.BLANK_SPACE, 2);
        return new BigDecimal(split[0]);
    }

    public Environmental getEnvironmentalOrInitByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<Environmental> queryWrapper = Wrappers.lambdaQuery(Environmental.class)
                .eq(Environmental::getScenarioId, scenarioId);
        Environmental environmental = getOne(queryWrapper);

        if (ObjectUtil.isNull(environmental)) {
            environmental = new Environmental();
            environmental.setScenarioId(scenarioId);
        }
        return environmental;
    }
}
