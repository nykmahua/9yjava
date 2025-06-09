package com.vire.code.scenario.calculate.service.impl;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.vire.code.base.feign.AnalyzeFeignClient;
import com.vire.code.base.feign.entity.form.*;
import com.vire.code.base.feign.entity.form.coverage.AreaCalcData;
import com.vire.code.base.feign.entity.form.coverage.AreaLineCalcData;
import com.vire.code.base.feign.entity.form.coverage.CalcAreaSt;
import com.vire.code.base.feign.entity.form.coverage.PlatActor;
import com.vire.code.base.feign.entity.form.point.AreaPoint;
import com.vire.code.base.feign.entity.form.prop.Actortype;
import com.vire.code.base.feign.entity.form.prop.PropModel;
import com.vire.code.base.feign.entity.form.track.Track;
import com.vire.code.base.feign.entity.vo.*;
import com.vire.code.base.feign.entity.vo.prop.ModelDataVo;
import com.vire.code.base.feign.entity.vo.through.ThroughCalVo;
import com.vire.code.base.feign.entity.vo.track.TrackVo;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.calculate.constants.CommonConstants;
import com.vire.code.scenario.calculate.entity.convert.ICoverageConvert;
import com.vire.code.scenario.calculate.entity.form.coverage.AreaLineCalcForm;
import com.vire.code.scenario.calculate.entity.form.coverage.CalcAreaStForm;
import com.vire.code.scenario.calculate.entity.form.point.AreaPointStForm;
import com.vire.code.scenario.calculate.entity.form.track.TrackDataForm;
import com.vire.code.scenario.calculate.exception.CoverageErrorType;
import com.vire.code.scenario.calculate.service.ICoverageCalculateService;
import com.vire.code.scenario.calculate.service.SaveCalculateDataTask;
import com.vire.code.scenario.calculate.service.SaveDataRedisTask;
import com.vire.code.utils.BaseUtils;
import org.ehcache.Cache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * @author vire
 * @date 2022/7/19 9:06
 */
@Service
public class CoverageCalculateServiceImpl implements ICoverageCalculateService {

    @Autowired
    private ICoverageConvert coverageConvert;
    @Autowired
    private AnalyzeFeignClient analyzeFeignClient;
    @Autowired
    private SaveDataRedisTask saveDataRedisTask;

    @Autowired
    private SaveCalculateDataTask saveCalculateDataTask;

//    @CreateCache(name = "Calculate::", cacheType = CacheType.REMOTE, localLimit = 100)
    private Cache<UUID, AreaCalcOutVo> dataCache;

//    @CreateCache(name = "calculateAreaLineCalc::", cacheType = CacheType.REMOTE, localLimit = 100)
    private Cache<UUID, AreaCalcLineOutVo> saveData;

    public Cache<UUID, AreaCalcLineOutVo> getSaveData() {
        return saveData;
    }

    public void setSaveData(Cache<UUID, AreaCalcLineOutVo> saveData) {
        this.saveData = saveData;
    }

    public Cache<UUID, AreaCalcOutVo> getDataCache() {
        return dataCache;
    }

    public void setDataCache(Cache<UUID, AreaCalcOutVo> dataCache) {
        this.dataCache = dataCache;
    }

    @Override
    public TrackVo calculatePlatActorCalc(TrackDataForm trackDataForm) {
        // 获取第一步数据，用于原始轨迹
        Track track = new Track();
        track.setData(coverageConvert.formToTrackData(trackDataForm));
        // 通过原始轨迹获取计算轨迹点
        Result<TrackVo> trackVoResult;
        try {
            trackVoResult = analyzeFeignClient.calculateTrackCalc(track);
            if (trackVoResult.isFail()) {
                throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR, trackVoResult.getMsg());
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR);
        }
        return trackVoResult.getData();
    }

    @Override
    public AreaCalcOutVo calculateAreaCalc(CalcAreaStForm calcAreaStForm) {
        // 计算采集点
        AreaPointStForm areaPointSt = calcAreaStForm.getAreaPointSt();
        AreaPoint areaPoint = new AreaPoint();
        areaPoint.setData(coverageConvert.formAreaPointSt(areaPointSt));
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            String value = objectMapper.writeValueAsString(areaPoint);
            System.out.println(value);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        Result<PostPosVo> posPointVoResult;
        try {
            posPointVoResult = analyzeFeignClient.calculateAreaPoint(areaPoint);
            if (posPointVoResult.isFail()) {
                throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR, posPointVoResult.getMsg());
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR);
        }
        PostPosVo postPosVo = posPointVoResult.getData();
        // 计算覆盖区域
        AreaCalcData areaCalcData = new AreaCalcData();
        CalcAreaSt calcAreaSt = coverageConvert.sourceToTarget(calcAreaStForm);
        // 更新扇形中心经纬度
        if (Objects.nonNull(calcAreaSt.getCircleArea()) && Objects.nonNull(postPosVo.getPosPointVo())) {
            calcAreaSt.getCircleArea().setCenter_lat(postPosVo.getPosPointVo().getLat());
            calcAreaSt.getCircleArea().setCenter_lon(postPosVo.getPosPointVo().getLon());
        }
        // 更新圆形中心经纬度
        if (Objects.nonNull(calcAreaSt.getSectorArea()) && Objects.nonNull(postPosVo.getPosPointVo())) {
            calcAreaSt.getSectorArea().setCenter_lat(postPosVo.getPosPointVo().getLat());
            calcAreaSt.getSectorArea().setCenter_lon(postPosVo.getPosPointVo().getLon());
        }
        // 添加辐射源信息
        ArrayList<PlatActor> actorsList = Lists.newArrayList();
        PlatActor platActor = coverageConvert.formToPlatActor(calcAreaStForm.getPlatActor());
        platActor.setActorPos(coverageConvert.formToPosPoint(calcAreaStForm.getPlatActor().getPosPoint()));
        actorsList.add(platActor);

        calcAreaSt.setActorsList(actorsList);
        areaCalcData.setData(calcAreaSt);

        try {
            String value = objectMapper.writeValueAsString(areaCalcData);
            System.out.println(value);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        Result<AreaCalcOutVo> areaCalcOutVoResult;
        try {
            areaCalcOutVoResult = analyzeFeignClient.calculateAreaCalc(areaCalcData);
            if (areaCalcOutVoResult.isFail()) {
                throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR, areaCalcOutVoResult.getMsg());
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR);
        }
        return areaCalcOutVoResult.getData();
    }

    @Override
    public AreaCalcLineOutVo calculateAreaLineCalc(AreaLineCalcForm calcAreaStForm) {
        // 判断层级 不能大于12（引擎那边最大只能支持到12）
        if(calcAreaStForm.getLevel() > CommonConstants.ENGINE_MAX_LEVEL){
            calcAreaStForm.setLevel(CommonConstants.ENGINE_MAX_LEVEL);
        }
        // 计算采集点
        AreaPointStForm areaPointSt = calcAreaStForm.getCalcAreaSt().getAreaPointSt();
        AreaPoint areaPoint = new AreaPoint();
        areaPoint.setData(coverageConvert.formAreaPointSt(areaPointSt));
        areaPoint.setUrl(calcAreaStForm.getUrl());
        areaPoint.setLevel(calcAreaStForm.getLevel());
        areaPoint.setAuthenticationstr("");
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            String value = objectMapper.writeValueAsString(areaPoint);
            System.out.println(value);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        Result<PostPosVo> posPointVoResult;
        try {
            posPointVoResult = analyzeFeignClient.calculateAreaPoint(areaPoint);
            if (!posPointVoResult.isFail()) {
                throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR, posPointVoResult.getMsg());
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR);
        }
        PostPosVo postPosVo = posPointVoResult.getData();
        // 计算覆盖区域
        AreaLineCalcData areaLineCalcData = new AreaLineCalcData();
        CalcAreaSt calcAreaSt = coverageConvert.sourceToTarget(calcAreaStForm.getCalcAreaSt());
        // 更新扇圆形中心经纬度
        if (Objects.nonNull(calcAreaSt.getCircleArea()) && Objects.nonNull(postPosVo.getPosPointVo())) {
            calcAreaSt.getCircleArea().setCenter_lat(postPosVo.getPosPointVo().getLat());
            calcAreaSt.getCircleArea().setCenter_lon(postPosVo.getPosPointVo().getLon());
        }
        // 更新扇形中心经纬度
        if (Objects.nonNull(calcAreaSt.getSectorArea()) && Objects.nonNull(postPosVo.getPosPointVo())) {
            calcAreaSt.getSectorArea().setCenter_lat(postPosVo.getPosPointVo().getLat());
            calcAreaSt.getSectorArea().setCenter_lon(postPosVo.getPosPointVo().getLon());
        }
        // 添加辐射源信息
        ArrayList<PlatActor> actorsList = Lists.newArrayList();
        PlatActor platActor = coverageConvert.formToPlatActor(calcAreaStForm.getCalcAreaSt().getPlatActor());
        platActor.setActorPos(coverageConvert.formToPosPoint(calcAreaStForm.getCalcAreaSt().getPlatActor().getPosPoint()));
        actorsList.add(platActor);

        calcAreaSt.setActorsList(actorsList);
        areaLineCalcData.setData(calcAreaSt);
        areaLineCalcData.setLevel(calcAreaStForm.getLevel());
        areaLineCalcData.setUrl(calcAreaStForm.getUrl());

        try {
            String value = objectMapper.writeValueAsString(areaLineCalcData);
            System.out.println(value);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        Result<AreaCalcLineOutVo> areaCalcLineOutVoResult;
        try {
            // 计算结果
            areaCalcLineOutVoResult = analyzeFeignClient.calculateAreaLineCalc(areaLineCalcData);
            if (!areaCalcLineOutVoResult.isFail()) {
                throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR, areaCalcLineOutVoResult.getMsg());
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR);
        }
        return areaCalcLineOutVoResult.getData();
    }

    @Override
    public AreaCalcLineOutVo areaCalculateAreaLineCalc(AreaLineCalcData areaLineCalcData) {
        Result<AreaCalcLineOutVo> areaCalcLineOutVoResult;
        try {
            // 计算结果
            areaCalcLineOutVoResult = analyzeFeignClient.calculateAreaLineCalc(areaLineCalcData);
            if (!areaCalcLineOutVoResult.isFail()) {
                throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR, areaCalcLineOutVoResult.getMsg());
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR);
        }
        return areaCalcLineOutVoResult.getData();
    }

    @Override
    public ModelDataVo getPropModel(String actorType) {
        PropModel propModel = new PropModel();
        Actortype actortype = new Actortype();
        actortype.setActortype(actorType);
        propModel.setData(actortype);
        Result<ModelDataVo> dataVoResult;
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            String value = objectMapper.writeValueAsString(propModel);
            System.out.println(value);
            dataVoResult = analyzeFeignClient.getPropModel(propModel);
            if (!dataVoResult.isFail()) {
                throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR, dataVoResult.getMsg());
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR);
        }
        return dataVoResult.getData();
    }

    public UUID saveCalculateData(CalcAreaStForm calcAreaStForm) {
        //创建UUID
        UUID uuid = UUID.randomUUID();
        //任务ID存入缓存
        dataCache.put(uuid, null);
        //计算
        AreaCalcOutVo areaCalcOutVo = calculateAreaCalc(calcAreaStForm);
        //计算结果写入缓存
        saveDataRedisTask.writeToRedis(uuid, calcAreaStForm);
        return uuid;
    }

    public AreaCalcOutVo getByUUID(UUID uuid) {
        if (BaseUtils.isEmpty(uuid)) {
            return null;
        }
        AreaCalcOutVo areaCalcOutVo = dataCache.get(uuid);
        return areaCalcOutVo;
    }

    public UUID saveCalculateLineData(AreaLineCalcForm areaLineCalcForm) {
        //创建UUID
        UUID uuid = UUID.randomUUID();
        //任务ID存入缓存
        dataCache.put(uuid, null);
        //计算
        AreaCalcLineOutVo areaCalcLineOutVo = calculateAreaLineCalc(areaLineCalcForm);
        //计算结果写入缓存
        saveCalculateDataTask.calculateDataToRedis(uuid, areaLineCalcForm);
        return uuid;
    }

    public AreaCalcLineOutVo getDataByUUID(UUID uuid) {
        if (BaseUtils.isEmpty(uuid)) {
            return null;
        }
        AreaCalcLineOutVo areaCalcLineOutVo = saveData.get(uuid);
        return areaCalcLineOutVo;
    }

    @Override
    public RadiusOutputVO radiusCalc(RequestMsgRadiusInput requestMsgRadiusInput) {
        System.out.println(JSON.toJSONString(requestMsgRadiusInput));
        Result<RadiusOutputVO> result = analyzeFeignClient.calculateRadius(requestMsgRadiusInput);
        if (!result.isFail()){
            throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR, result.getMsg());
        }
        return result.getData();
    }

    @Override
    public ThroughCalVo calculateThrough(requestMsgVisibilityCalcTypeInput visibilityCalcTypeInput) {
        System.out.println(JSON.toJSONString(visibilityCalcTypeInput));
        Result<ThroughCalVo> throughCalVoResult = analyzeFeignClient.calculateThrough(visibilityCalcTypeInput);
        if (!throughCalVoResult.isFail()) {
            throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR, throughCalVoResult.getMsg());
        }
        return throughCalVoResult.getData();
    }

    @Override
    public ThroughCalVo calculateThroughByAngle(requestMsgVisibilityCalcByAngleInput visibilityCalcByAngleInput) {
        System.out.println(JSON.toJSONString(visibilityCalcByAngleInput));
        Result<ThroughCalVo> throughCalVoResult = analyzeFeignClient.calculateThroughByAngle(visibilityCalcByAngleInput);
        if (!throughCalVoResult.isFail()) {
            throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR, throughCalVoResult.getMsg());
        }
        return throughCalVoResult.getData();
    }

    @Override
    public MatchOutputVO calculateAll(RequestMsgALL requestMsgALL) {
        System.out.println(JSON.toJSONString(requestMsgALL));
        Result<MatchOutputVO> throughCalVoResult = analyzeFeignClient.calculateAll(requestMsgALL);
        if (!throughCalVoResult.isFail()) {
            throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR, throughCalVoResult.getMsg());
        }
        return throughCalVoResult.getData();
    }

    @Override
    public MatchOutputVO calculate(RequestMsg requestMsg) {
        System.out.println(JSON.toJSONString(requestMsg));
        Result<MatchOutputVO> throughCalVoResult = analyzeFeignClient.calculate(requestMsg);
        if (!throughCalVoResult.isFail()) {
            throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR, throughCalVoResult.getMsg());
        }
        return throughCalVoResult.getData();
    }

    @Override
    public ThroughCalVo calculateThroughMerge(requestMsgVisibilityCalcByAngleInput visibilityCalcByAngleInputs) {
        System.out.println(JSON.toJSONString(visibilityCalcByAngleInputs));
        Result<ThroughCalVo> throughCalVoResult = analyzeFeignClient.calculateThroughMerge(visibilityCalcByAngleInputs);
        if (!throughCalVoResult.isFail()) {
            throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR, throughCalVoResult.getMsg());
        }
        return throughCalVoResult.getData();
    }

    @Override
    public ScoutOutputVO calculateScout(RequestMsgScoutInput requestMsgScoutInput) {
        System.out.println(JSON.toJSONString(requestMsgScoutInput));
        Result<ScoutOutputVO> throughCalVoResult = analyzeFeignClient.calculateScout(requestMsgScoutInput);
        if (!throughCalVoResult.isFail()) {
            throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR, throughCalVoResult.getMsg());
        }
        return throughCalVoResult.getData();
    }

    @Override
    public void sendAntUrl(RequestMsgAntDown requestMsgAntDown) {
        System.out.println(JSON.toJSONString(requestMsgAntDown));
        analyzeFeignClient.sendAntUrl(requestMsgAntDown);
    }

    @Override
    public List<CommunAreaOutputVo> communAreaCalc(RequestMsgRadiusInput requestMsgRadiusInput) {
        System.out.println(JSON.toJSONString(requestMsgRadiusInput));
        Result<List<CommunAreaOutputVo>> result = analyzeFeignClient.communAreaCalc(requestMsgRadiusInput);
        if (!result.isFail()){
            throw new ServiceException(CoverageErrorType.COVERAGE_CALCULATE_ERROR, result.getMsg());
        }
        return result.getData();
    }

}
