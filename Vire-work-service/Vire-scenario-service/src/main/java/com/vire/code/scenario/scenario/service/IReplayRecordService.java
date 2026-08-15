package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.base.entity.vo.ResultPage;
import com.vire.code.scenario.module.entity.vo.KillChainList;
import com.vire.code.scenario.scenario.entity.dto.DetectStrikeInterval;
import com.vire.code.scenario.scenario.entity.dto.DetectStrikeSequence;
import com.vire.code.scenario.scenario.entity.dto.ReplayConfig;
import com.vire.code.scenario.scenario.entity.dto.ReplayRecordDto;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.ReplayRecord;
import com.vire.code.scenario.scenario.entity.vo.CollectDataGetResponse;
import com.vire.code.scenario.scenario.entity.vo.DetectRateData;
import com.vire.code.scenario.scenario.entity.vo.ReplayRecordSourceInfoVo;
import com.vire.code.scenario.scenario.entity.vo.ReplayRecordVo;
import com.vire.code.scenario.scenario.enums.AERConvertType;
import com.vire.code.scenario.scenario.utils.networkreplay.NetworkComm;
import com.vire.code.scenario.scenario.utils.networkreplay.NetworkData;
import com.vire.code.scenario.scenario.utils.networkreplay.NetworkTypology;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 9:10
 */
public interface IReplayRecordService extends IService<ReplayRecord> {

    List<String> checkCanAdd(ReplayRecordCheckReq req);

    /**
     * 手动添加回放文件
     *
     * @param req
     */
    void addReplayFileManual(ReplayRecordAddReq req, Long userId);

    void addReplayFileManualWithInputStream(ReplayRecordAddReq req,
                                            InputStream inputStream, Long userId);

    Long addReplayFileForScenario(ReplayRecordAddReq req, Long userId);

    Long emptyAddReplayRecord(ReplayRecordEmptyAddReq req, Long userId);

    Long addReplayFile(ReplayRecordDto replayRecordDto);

    ResultPage<ReplayRecordVo> search(ReplayRecordSearchForm form, Long userId);

    ResultPage<ReplayRecordSourceInfoVo> searchSource(ReplayRecordSourceSearchForm form);

    void deleteAll(ReplayRecordDeleteForm form, Long userId);

    /**
     * 根据想定ID批量删除回放记录及关联评估任务
     *
     * @param scenarioIds 想定ID
     * @param userId 操作用户ID
     */
    void deleteByScenarioIds(List<Long> scenarioIds, Long userId);

    /**
     * 删除指定的回放文件
     *
     * @param replayFileId
     */
    void delete(Long replayFileId, Long userId);

    void download(Long id, HttpServletResponse response) throws IOException;

    void downloadReplayFile(Long id, String fileName, HttpServletResponse response);

    void downloadReplayFiles(Long id, String fileIds, HttpServletResponse response);

    InputStream downloadEvtFile(long id);

    InputStream downloadEvtFile(long id,String evtName);

    /**
     * 获取指令操作数据 CSV 文件流
     *
     * @param id 回放记录 ID
     * @return 指令操作数据 CSV 文件流
     */
    InputStream downloadOperationDataCsv(long id);

    String getLocalOutputDir(long id);

    /**
     * 物理删除
     *
     * @param id
     */
    void clear(Long id);

    /**
     * 恢复
     *
     * @param id
     */
    void recover(Long id);

    Map<String, Integer> countReplayFile(List<String> batchIds);

    void setReplayConfig(ReplayRecordConfigSetRequest request);

    ReplayConfig getReplayConfig(long id);

    DetectStrikeSequence getDetectStrikeSequence(long id, Long round);

    List<Integer> getDetectStrikeRounds(long id);

    void genDetectStrikeSequence(List<Long> ids, String format, OutputStream out) throws Exception;

    List<DetectStrikeInterval> getDetectStrikeIntervalData(Long id, Long round);

    List<String> getCollectDataSets(Long id);

    CollectDataGetResponse getCollectData(Long id, String name, int page, int pageSize);

    List<Integer> getSimulationRounds(long id);

    List<NetworkTypology> getNetworkTypologyData(Long id, Long round) throws IOException;

    List<NetworkComm> getNetworkCommunicateData(Long id, Long round) throws IOException;

    List<DetectRateData> getDetectionRateData(Long id) throws IOException;

    List<NetworkData> getNetworkData(Long id, Long round) throws IOException;

    KillChainList getKillChainData(Long id);

    void convertAERData(long id, AERConvertType type, OutputStream out);

    /**
     * 转换文件
     * @param id 回放记录 ID
     * @param aerAnalysisScriptId 解析脚本ID
     * @param response 响应
     */
    void convertAERData0(Long id, Long aerAnalysisScriptId, HttpServletResponse response) throws Exception;

    ReplayRecordVo getReplayRecordVO(Long replayRecordId);

    /**
     * 删除回放文件
     * @param batchIds 批次 ID
     */
    void deleteReplayFileByExperimentBatchId(List<String> batchIds);

    List<ReplayRecordVo> listAll(ReplayRecordSearchForm form, Long userId);

    Long getEvaDataFileId(Long replayId);

    Long queryScenarioId(String fileName);
}
