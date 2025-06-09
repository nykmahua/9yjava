package com.vire.code.base.feign;

import com.vire.code.base.config.FeignInterceptor;
import com.vire.code.base.feign.entity.form.*;
import com.vire.code.base.feign.entity.form.coverage.AreaCalcData;
import com.vire.code.base.feign.entity.form.coverage.AreaLineCalcData;
import com.vire.code.base.feign.entity.form.diff.PropMatchCalc;
import com.vire.code.base.feign.entity.form.frequency.FrequencyAnalysis;
import com.vire.code.base.feign.entity.form.link.LinkCalc;
import com.vire.code.base.feign.entity.form.matrix.Matrix;
import com.vire.code.base.feign.entity.form.point.AreaPoint;
import com.vire.code.base.feign.entity.form.prop.PropModel;
import com.vire.code.base.feign.entity.form.recv.RecvFreqPoints;
import com.vire.code.base.feign.entity.form.through.Visibility;
import com.vire.code.base.feign.entity.form.toml.Toml;
import com.vire.code.base.feign.entity.form.track.Track;
import com.vire.code.base.feign.entity.form.trans.TransFreqPoints;
import com.vire.code.base.feign.entity.vo.*;
import com.vire.code.base.feign.entity.vo.diffuse.DiffuseVo;
import com.vire.code.base.feign.entity.vo.frequency.FrequencyAnalysisVo;
import com.vire.code.base.feign.entity.vo.link.LinkCalcOutResultVo;
import com.vire.code.base.feign.entity.vo.matrix.MatrixCalculateResultVo;
import com.vire.code.base.feign.entity.vo.prop.ModelDataVo;
import com.vire.code.base.feign.entity.vo.through.ThroughCalVo;
import com.vire.code.base.feign.entity.vo.toml.TomlDataVo;
import com.vire.code.base.feign.entity.vo.track.TrackVo;
import com.vire.code.base.feign.entity.vo.trans.FrequencyPointVo;
import com.vire.code.entity.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(value = "Vire-analyze-service",
        contextId = "analyzeFeign",
        configuration = FeignInterceptor.class)
public interface AnalyzeFeignClient {

    /**
     * 平台对平台获取传播模型
     *
     * @param propMatchCalc 平台参数
     * @return com.vire.code.entity.vo.Result<java.lang.String>
     * @author vire
     * @date 2022/7/15 15:56
     */
    @PostMapping("/v1/PropMatch_Calc")
    Result<DiffuseVo> propMatchCalc(PropMatchCalc propMatchCalc);

    /**
     * 通过轨迹获取拆分轨迹点，仅支持自定义轨迹点
     *
     * @param track 计算轨迹点参数
     * @return com.vire.code.entity.vo.Result<java.lang.String>
     * @author vire
     * @date 2022/7/15 15:56
     */
    @PostMapping("/v1/TrackCalc")
    Result<TrackVo> calculateTrackCalc(Track track);


    /**
     * 获取区域采集中心点
     *
     * @param areaPoint 区域采集中心点参数
     * @return com.vire.code.entity.vo.Result<java.lang.String>
     * @author vire
     * @date 2022/7/15 15:56
     */
    @PostMapping("/v1/AreaPoint")
    Result<PostPosVo> calculateAreaPoint(AreaPoint areaPoint);

    /**
     * 覆盖范围分析 接口
     *
     * @param calcData 计算参数
     * @return com.vire.code.entity.vo.Result<com.vire.code.entity.vo.AreaCalcOutVo>
     * @author vire
     * @date 2022/7/18 19:38
     */
    @PostMapping("/v1/AreaCalc")
    Result<AreaCalcOutVo> calculateAreaCalc(AreaCalcData calcData);

    /**
     * 覆盖范围分析  新接口
     *
     * @param areaLineCalcData 计算参数
     * @return com.vire.code.entity.vo.Result<com.vire.code.entity.vo.AreaCalcLineOutVo>
     * @author vire
     * @date 2022/9/27 15:55
     */
    @PostMapping("/v1/AreaLineCalc")
    Result<AreaCalcLineOutVo> calculateAreaLineCalc(AreaLineCalcData areaLineCalcData);

    /**
     * 获取传播模型 信息
     *
     * @param propModel 传播模型参数
     * @return com.vire.code.entity.vo.Result<com.vire.code.entity.vo.prop.ModelDataVo>
     * @author vire
     * @date 2022/8/29 16:02
     */
    @PostMapping("/v1/GetPropModel")
    Result<ModelDataVo> getPropModel(PropModel propModel);

    /**
     * 第三步链路分析结果
     *
     * @param linkCalc 链路分析计算参数
     * @return com.vire.code.entity.vo.Result<java.lang.String>
     * @author vire
     * @date 2022/7/15 15:56
     */
    @PostMapping("/v1/LinkCalc")
    Result<LinkCalcOutResultVo> calculateLinkCalc(LinkCalc linkCalc);

    /**
     * 第一步，链路获取传播模型的列表信息
     *  老版本接口地址 /v1/GetToml
     * @param toml 获取传播模型 参数
     * @return com.vire.code.entity.vo.Result<java.lang.String>
     * @author vire
     * @date 2022/7/15 15:57
     */
    @PostMapping("/v1/GetPropModelType")
    Result<TomlDataVo> calculateGetToml(Toml toml);

    /**
     * 获取发射机的频点信息
     *
     * @param transFreqPoints 获取发射机的频点信息参数
     * @return com.vire.code.entity.vo.Result<TransFreqPointsVo>
     * @author vire
     * @date 2022/7/15 15:56
     */
    @PostMapping("/v1/getTransFreqPoints")
    Result<List<FrequencyPointVo>> getTransFreqPoints(TransFreqPoints transFreqPoints);

    /**
     * 获取接收机的频点信息
     *
     * @param recvFreqPoints 获取接收机的频点信息参数
     * @return com.vire.code.entity.vo.Result<TransFreqPointsVo>
     * @author vire
     * @date 2022/7/15 15:56
     */
    @PostMapping("/v1/getRecvFreqPoints")
    Result<List<FrequencyPointVo>> getRecvFreqPoints(RecvFreqPoints recvFreqPoints);

    /**
     * 用频方案分析
     *
     * @param frequencyAnalysis 参数
     * @return com.vire.code.entity.vo.Result<com.vire.code.entity.vo.frequency.FrequencyAnalysisVo>
     * @author tangfeihong
     * @date 2022/8/31 15:21
     */
    @PostMapping("/v1/getFreqPlan")
    Result<FrequencyAnalysisVo> getFreqPlan(FrequencyAnalysis frequencyAnalysis);

    /**
     * 用频方案分析
     *
     * @param matrix 参数
     * @return com.vire.code.entity.vo.Result<com.vire.code.entity.vo.frequency.FrequencyAnalysisVo>
     * @author tangfeihong
     * @date 2022/8/31 15:21
     */
    @PostMapping("/v1/getMatrix")
    Result<MatrixCalculateResultVo> getMatrix(Matrix matrix);

    /**
     * 通视计算接口
     *
     * @param visibility 通视计算 参数
     * @return com.vire.code.entity.vo.Result<java.lang.String>
     * @author vire
     * @date 2022/7/15 15:56
     */
    @PostMapping("/v1/VisibilityCalc")
    Result<ThroughCalVo> calculateTrackCalc(Visibility visibility);

    /**
     * 最大通信范围计算
     * @author wuql
     * @description:
     * @date 2023/11/27 21:33
     * @param requestMsgRadiusInput
     * @return com.vire.code.entity.vo.Result<com.vire.code.entity.vo.RadiusOutput>
     */
    @PostMapping("/v1/RadiusCalc")
    Result<RadiusOutputVO> calculateRadius(RequestMsgRadiusInput requestMsgRadiusInput);

    /**
     * 卫星通视计算[覆盖]
     * @author wuql
     * @description:
     * @date 2023/11/27 21:33
     * @param requestMsgRadiusInput
     * @return com.vire.code.entity.vo.Result<com.vire.code.entity.vo.through.ThroughCalVo>
     */
    @PostMapping("/v1/VisibilityTypeCalc")
    Result<ThroughCalVo> calculateThrough(requestMsgVisibilityCalcTypeInput requestMsgRadiusInput);

    /**
     * 通视包络计算
     * @author wuql
     * @description:
     * @date 2023/11/27 21:32
     * @param visibilityCalcByAngleInput
     * @return com.vire.code.entity.vo.Result<com.vire.code.entity.vo.through.ThroughCalVo>
     */
    @PostMapping("/v1/VisibilityByAngleCalc")
    Result<ThroughCalVo> calculateThroughByAngle(requestMsgVisibilityCalcByAngleInput visibilityCalcByAngleInput);
    /**
     * 传播模型详细匹配(考虑频率，距离等参数)
     * @author wuql
     * @description:
     * @date 2024/1/3 17:43
     * @param requestMsgALL
     * @return com.vire.code.entity.vo.Result<com.vire.code.entity.vo.MatchOutputVO>
     */
    @PostMapping("/v1/PropMatch_ALL_Calc")
    Result<MatchOutputVO> calculateAll(RequestMsgALL requestMsgALL);
    /**
     * 传播模型匹配(只考虑平台类型)
     * @author wuql
     * @description:
     * @date 2024/1/3 17:49
     * @param requestMsg
     * @return com.vire.code.entity.vo.Result<com.vire.code.entity.vo.MatchOutputVO>
     */
    @PostMapping("/v1/PropMatch_Calc")
    Result<MatchOutputVO> calculate(RequestMsg requestMsg);


    /**
     * 天线计算调用
     *
     * @param calculateType 天线类型
     * @param parameterJson 天线参数
     * @return com.vire.code.entity.vo.Result<java.lang.String>
     * @author vire
     * @date 2022/6/23 11:44
     */
    @PostMapping("/calculate/model/{calculateType}")
    Result<String> calculate(@PathVariable("calculateType") String calculateType, String parameterJson);

    /**
     * 通视包络计算 --- 融合
     * @author wuql
     * @description:
     * @date 2023/11/27 21:32
     * @param visibilityCalcByAngleInputs
     * @return com.vire.code.entity.vo.Result<com.vire.code.entity.vo.through.ThroughCalVo>
     */
    @PostMapping("/v1/VisibilityByAngleCalcs")
    Result<ThroughCalVo> calculateThroughMerge(requestMsgVisibilityCalcByAngleInput visibilityCalcByAngleInputs);

    @PostMapping("/v1/Dipole_Calc")
    String calculateDipoleCalc(@RequestBody String dipoleCalc);

    @PostMapping("/v1/CosecantSquared_Calc")
    String calculateCosecantSquaredCalc(@RequestBody String cosecantSquaredCalc);


    @PostMapping("/v1/GaussAntenna_Calc")
    String calculateGaussAntennaCalc(@RequestBody String gaussAntennaCalc);

    /**
     * 单极子天线
     *
     * @param monopoleCalc
     * @return java.lang.String
     * @author vire
     * @date 2022/11/1 11:12
     */
    @PostMapping("/v1/Monopole_Calc")
    String calculateMonopoleCalc(@RequestBody String monopoleCalc);

    /**
     * 全向天线类
     *
     * @param omnidirectionalCalc 全向天线参数
     * @return java.lang.String
     * @author vire
     * @date 2022/10/24 10:40
     */
    @PostMapping("/v1/Omnidirectional_Calc")
    String calculateOmnidirectionalCalc(@RequestBody String omnidirectionalCalc);

    /**
     * 天线类型参数
     * @param paraboloidCalc
     * @return
     */
    @PostMapping("/v1/Paraboloid_Calc")
    String calculateParaboloidCalc(@RequestBody String paraboloidCalc);

    /**
     * 天线类型参数
     * @param pencilBeamCalc
     * @return
     */
    @PostMapping("/v1/PencilBeam_Calc")
    String calculatePencilBeamCalc(@RequestBody String pencilBeamCalc);

    /**
     * 天线类型及参数
     * @param satelliteEIRPCalc
     * @return
     */
    @PostMapping("/v1/SatelliteEIRP_Calc")
    String calculateSatelliteEIRPCalc(@RequestBody String satelliteEIRPCalc);

    /**
     * 天线类型及参数
     * @param spiralCalc
     * @return
     */
    @PostMapping("/v1/Spiral_Calc")
    String calculateSpiralCalc(@RequestBody String spiralCalc);

    /**
     * 天线类型及参数
     * @param squareHornCalc
     * @return
     */
    @PostMapping("/v1/SquareHorn_Calc")
    String calculateSquareHornCalc(@RequestBody String squareHornCalc);

    /**
     * 侦察计算
     * @author wuql
     * @description:
     * @date 2024/2/17 14:14
     * @param requestMsgScoutInput
     * @return com.vire.code.entity.vo.Result<com.vire.code.entity.vo.ScoutOutputVO>
     */
    @PostMapping("/v1/Scout_Calc")
    Result<ScoutOutputVO> calculateScout(RequestMsgScoutInput requestMsgScoutInput);

    /**
     * 天线下载地址
     * @author wuql
     * @description:
     * @date 2024/3/22 16:05
     * @param requestMsgAntDown
     * @return void
     */
    @PostMapping("/v1/AntFileDownload")
    void sendAntUrl(RequestMsgAntDown requestMsgAntDown);

    @PostMapping("/v1/CommunAreaCalc")
    Result<List<CommunAreaOutputVo>> communAreaCalc(RequestMsgRadiusInput requestMsgRadiusInput);
}
