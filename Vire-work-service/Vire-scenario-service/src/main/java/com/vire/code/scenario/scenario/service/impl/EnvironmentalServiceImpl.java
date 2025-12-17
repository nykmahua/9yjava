package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.scenario.entity.convert.IEnvironmentalConvert;
import com.vire.code.scenario.scenario.entity.form.EnvironmentalCreateRequest;
import com.vire.code.scenario.scenario.entity.form.EnvironmentalModifyRequest;
import com.vire.code.scenario.scenario.entity.form.SetEnvironmentParamReq;
import com.vire.code.scenario.scenario.entity.model.Environmental;
import com.vire.code.scenario.scenario.entity.vo.EnvironmentParamVo;
import com.vire.code.scenario.scenario.entity.vo.EnvironmentalVo;
import com.vire.code.scenario.scenario.mapper.EnvironmentalMapper;
import com.vire.code.scenario.scenario.service.IEnvironmentalService;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.utils.NumberUtils;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.StrUtils;
import com.vire.code.scenario.scenario.utils.script.ScriptBlockUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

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
    public void saveEnvironment(SetEnvironmentParamReq req) {
        String scenarioEditId = req.getScenarioEditId();
        ScenarioCacheUtil.OpenScenarioInfo cacheInfo = ScenarioCacheUtil.getCacheInfoAndValidate(scenarioEditId);
        if (ObjectUtil.isNull(cacheInfo)) {
            throw new ServiceException("缓存不存在，请刷新页面");
        }
        Environmental environmental = convertEnvironmental(req,cacheInfo.getScenarioId());
        saveOrUpdate(environmental);

        // TODO 写入脚本
        ScriptBlockUtils.writeEnvironmentalScript(environmental,cacheInfo.getLocalPath() + "/" + cacheInfo.getStartUpFile());
    }

    @Override
    public EnvironmentParamVo getEnvironmental(String scenarioEditId) {
        Long scenarioId = ScenarioCacheUtil.getScenarioId(scenarioEditId);
        Environmental environmental = getEnvironmentalByScenarioId(scenarioId);
        return convertEnvironmentalParamVO(environmental);
    }

    private EnvironmentParamVo convertEnvironmentalParamVO(Environmental environmental) {
        EnvironmentParamVo vo = new EnvironmentParamVo();
        vo.setLand_cover(environmental.getLandCover());
        vo.setLand_formation(environmental.getTerrain());
        vo.setSea_state(environmental.getSeaState());
        vo.setWind_speed(NumberUtils.processDecimalScaleFive(environmental.getWindSpeed()) + " m/s");
        vo.setWind_direction(NumberUtils.processDecimalScaleFive(environmental.getWindDirection()) + " degrees");
        vo.setCloud_altitude_limits(NumberUtils.processDecimalScaleFive(environmental.getCloudRangeMin()) + " m " + NumberUtils.processDecimalScaleFive(environmental.getCloudRangeMax()) + " m");
        vo.setCloud_water_density(NumberUtils.processDecimalScaleFive(environmental.getWaterDensity()) + " kg/m^3");
        vo.setRain_altitude_limit(NumberUtils.processDecimalScaleFive(environmental.getRainfallHeight()) + " m");
        vo.setRain_rate(NumberUtils.processDecimalScaleFive(environmental.getRainfallRate()) + " m/s");
        return vo;
    }

    private Environmental convertEnvironmental(SetEnvironmentParamReq req,Long scenarioId) {
        List<SetEnvironmentParamReq.NameValueParam> paramList = req.getParamList();
        if (CollUtil.isEmpty(paramList)) {
            throw new ServiceException("设置参数为空");
        }

        Environmental environmental = getEnvironmentalByScenarioId(scenarioId);
        for (SetEnvironmentParamReq.NameValueParam nameValueParam : paramList) {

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
                environmental.setWindSpeed(getParamValue(nameValueParam));
            }

            if (nameValueParam.getName().equals("cloud_altitude_limits")) {
                String value = nameValueParam.getValue();
                String[] split = StrUtils.splitValidate(value, " ", 4);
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

    private BigDecimal getParamValue(SetEnvironmentParamReq.NameValueParam nameValueParam) {
        String value = nameValueParam.getValue();
        String[] split = StrUtils.splitValidate(value, " ", 2);
        return new BigDecimal(split[0]);
    }

    private Environmental getEnvironmentalByScenarioId(Long scenarioId) {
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
