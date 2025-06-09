package com.vire.code.scenario.calculate.entity.convert;


import com.vire.code.base.feign.entity.form.coverage.CalcAreaSt;
import com.vire.code.base.feign.entity.form.coverage.PlatActor;
import com.vire.code.base.feign.entity.form.coverage.PosPoint;
import com.vire.code.base.feign.entity.form.point.AreaPointSt;
import com.vire.code.base.feign.entity.form.track.TrackData;
import com.vire.code.mapstruct.ConvertMapper;
import com.vire.code.scenario.calculate.entity.form.coverage.CalcAreaStForm;
import com.vire.code.scenario.calculate.entity.form.coverage.PlatActorForm;
import com.vire.code.scenario.calculate.entity.form.coverage.PosPointForm;
import com.vire.code.scenario.calculate.entity.form.point.AreaPointStForm;
import com.vire.code.scenario.calculate.entity.form.track.TrackDataForm;

import org.mapstruct.Mapper;

import java.util.List;

/**
 * 传播模型 参数转换
 *
 * @author vire
 * @date 2022/7/15 20:24
 */
@Mapper(componentModel = "spring")
public interface ICoverageConvert extends ConvertMapper<CalcAreaStForm, CalcAreaSt> {


    /**
     * 将原始轨迹表单转换为原始计算参数
     *
     * @param dataForm
     * @return com.vire.code.provides.entity.track.TrackData
     * @author vire
     * @date 2022/7/20 11:58
     */
    TrackData formToTrackData(TrackDataForm dataForm);

    /**
     * 辐射源参数Form 转换 辐射源参数
     *
     * @param platActorForm 辐射源参数Form
     * @return com.vire.code.provides.entity.coverage.PlatActor
     * @author vire
     * @date 2022/7/20 15:29
     */
    PlatActor formToPlatActor(PlatActorForm platActorForm);

    /**
     * 辐射源参数Form 转换 辐射源参数
     *
     * @param platActorForm 辐射源参数Form
     * @return com.vire.code.provides.entity.coverage.PlatActor
     * @author vire
     * @date 2022/7/20 15:29
     */
    List<PlatActor> formToPlatActorList(List<PlatActorForm> platActorForm);

    /**
     * 平台位置 经度（度）纬度（度）高（米） 转 参数
     *
     * @param posPointForm
     * @return com.vire.code.provides.entity.coverage.PosPoint
     * @author vire
     * @date 2022/7/22 9:10
     */
    PosPoint formToPosPoint(PosPointForm posPointForm);

    /**
     * 区域采集中心点 表单转换
     *
     * @param areaPointStForm
     * @return com.vire.code.provides.entity.point.AreaPointSt
     * @author vire
     * @date 2022/8/29 16:14
     */
    AreaPointSt formAreaPointSt(AreaPointStForm areaPointStForm);


}
