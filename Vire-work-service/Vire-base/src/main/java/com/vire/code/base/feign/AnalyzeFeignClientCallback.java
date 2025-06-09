package com.vire.code.base.feign;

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
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

public class AnalyzeFeignClientCallback implements AnalyzeFeignClient{

    @Override
    public Result<DiffuseVo> propMatchCalc(PropMatchCalc propMatchCalc) {
        return Result.fail();
    }

    @Override
    public Result<TrackVo> calculateTrackCalc(Track track) {
        return Result.fail();
    }

    @Override
    public Result<PostPosVo> calculateAreaPoint(AreaPoint areaPoint) {
        return Result.fail();
    }

    @Override
    public Result<AreaCalcOutVo> calculateAreaCalc(AreaCalcData calcData) {
        return Result.fail();
    }

    @PostMapping("/v1/AreaLineCalc")
    @Override
    public Result<AreaCalcLineOutVo> calculateAreaLineCalc(AreaLineCalcData areaLineCalcData) {
        return Result.fail();
    }

    @Override
    public Result<ModelDataVo> getPropModel(PropModel propModel) {
        return Result.fail();
    }

    @Override
    public Result<LinkCalcOutResultVo> calculateLinkCalc(LinkCalc linkCalc) {
        return Result.fail();
    }

    @Override
    public Result<TomlDataVo> calculateGetToml(Toml toml) {
        return Result.fail();
    }

    @Override
    public Result<List<FrequencyPointVo>> getTransFreqPoints(TransFreqPoints transFreqPoints) {
        return Result.fail();
    }

    @Override
    public Result<List<FrequencyPointVo>> getRecvFreqPoints(RecvFreqPoints recvFreqPoints) {
        return Result.fail();
    }

    @Override
    public Result<FrequencyAnalysisVo> getFreqPlan(FrequencyAnalysis frequencyAnalysis) {
        return Result.fail();
    }

    @Override
    public Result<MatrixCalculateResultVo> getMatrix(Matrix matrix) {
        return Result.fail();
    }

    @Override
    public Result<ThroughCalVo> calculateTrackCalc(Visibility visibility) {
        return Result.fail();
    }

    @Override
    public Result<RadiusOutputVO> calculateRadius(RequestMsgRadiusInput requestMsgRadiusInput) {
        return Result.fail();
    }

    @Override
    public Result<ThroughCalVo> calculateThrough(requestMsgVisibilityCalcTypeInput requestMsgRadiusInput) {
        return Result.fail();
    }

    @Override
    public Result<ThroughCalVo> calculateThroughByAngle(requestMsgVisibilityCalcByAngleInput visibilityCalcByAngleInput) {
        return Result.fail();
    }

    @Override
    public Result<MatchOutputVO> calculateAll(RequestMsgALL requestMsgALL) {
        return Result.fail();
    }

    @Override
    public Result<MatchOutputVO> calculate(RequestMsg requestMsg) {
        return Result.fail();
    }

    /**
     * 结果返回
     * @param calculateType 天线类型
     * @param parameterJson 天线参数
     * @return
     */
    @Override
    public Result<String> calculate(String calculateType, String parameterJson) {
        return Result.fail();
    }

    @Override
    public Result<ThroughCalVo> calculateThroughMerge(requestMsgVisibilityCalcByAngleInput visibilityCalcByAngleInputs) {
        return Result.fail();
    }

    /**
     * 结果返回dipoleCalc
     * @param dipoleCalc
     * @return
     */
    @Override
    public String calculateDipoleCalc(String dipoleCalc) {
        return null;
    }

    /**
     * 结果返回 cosecantSquaredCalc
     * @param cosecantSquaredCalc
     * @return
     */
    @Override
    public String calculateCosecantSquaredCalc(String cosecantSquaredCalc) {
        return null;
    }

    /**
     * 结果返回 gaussAntennaCalc
     * @param gaussAntennaCalc
     * @return
     */
    @Override
    public String calculateGaussAntennaCalc(String gaussAntennaCalc) {
        return null;
    }

    /**
     * 结果返回 monopoleCalc
     * @param monopoleCalc
     * @return
     */
    @Override
    public String calculateMonopoleCalc(String monopoleCalc) {
        return null;
    }

    /**
     * 结果返回 omnidirectionalCalc
     * @param omnidirectionalCalc 全向天线参数
     * @return
     */
    @Override
    public String calculateOmnidirectionalCalc(String omnidirectionalCalc) {
        return null;
    }

    /**
     * 结果返回 paraboloidCalc
     * @param paraboloidCalc
     * @return
     */
    @Override
    public String calculateParaboloidCalc(String paraboloidCalc) {
        return null;
    }

    /**
     * 结果赶回 pencilBeamCalc
     * @param pencilBeamCalc
     * @return
     */
    @Override
    public String calculatePencilBeamCalc(String pencilBeamCalc) {
        return null;
    }

    /**
     * 结果返回 satelliteEIRPCalc
     * @param satelliteEIRPCalc
     * @return
     */
    @Override
    public String calculateSatelliteEIRPCalc(String satelliteEIRPCalc) {
        return null;
    }

    /**
     * 结果返回 spiralCalc
     * @param spiralCalc
     * @return
     */
    @Override
    public String calculateSpiralCalc(String spiralCalc) {
        return null;
    }

    /**
     * 结果返回 squareHornCalc
     * @param squareHornCalc
     * @return
     */
    @Override
    public String calculateSquareHornCalc(String squareHornCalc) {
        return null;
    }

    @Override
    public Result<ScoutOutputVO> calculateScout(RequestMsgScoutInput requestMsgScoutInput) {
        return Result.fail();
    }

    @Override
    public void sendAntUrl(RequestMsgAntDown requestMsgAntDown) {
    }

    @Override
    public Result<List<CommunAreaOutputVo>> communAreaCalc(RequestMsgRadiusInput requestMsgRadiusInput) {
        return Result.fail();
    }
}
