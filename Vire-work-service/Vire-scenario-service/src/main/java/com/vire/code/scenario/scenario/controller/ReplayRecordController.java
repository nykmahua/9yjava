package com.vire.code.scenario.scenario.controller;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.StopWatch;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.base.entity.vo.ResultPage;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.base.utils.UserDataAccessUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.vo.KillChainList;
import com.vire.code.scenario.scenario.entity.dto.DetectStrikeInterval;
import com.vire.code.scenario.scenario.entity.dto.DetectStrikeSequence;
import com.vire.code.scenario.scenario.entity.dto.ReplayConfig;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.ReplayRecord;
import com.vire.code.scenario.scenario.entity.vo.CollectDataGetResponse;
import com.vire.code.scenario.scenario.entity.vo.ReplayRecordSourceInfoVo;
import com.vire.code.scenario.scenario.entity.vo.ReplayRecordVo;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import com.vire.code.scenario.scenario.service.impl.ReplayDurationService;
import com.vire.code.scenario.scenario.utils.networkreplay.NetworkComm;
import com.vire.code.scenario.scenario.utils.networkreplay.NetworkTypology;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import com.vire.code.utils.StringUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okio.BufferedSink;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Nullable;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/2 19:37
 */
@RestController
@RequestMapping("/replayFile")
@Api(value = "回放文件", tags = "回放文件")
@Slf4j
public class ReplayRecordController {

    @Autowired
    private IReplayRecordService replayRecordService;

    @Autowired
    private ReplayDurationService replayDurationService;

    @ApiOperation(value = "保存本次仿真的设定时长和实际时长")
    @PostMapping("/duration")
    public Result<?> saveDuration(@RequestBody @Validated ReplayDurationSaveForm form) {
        replayDurationService.save(form);
        return Result.success();
    }

    @ApiOperation(value = "查询回放对应的仿真时长")
    @GetMapping("/duration")
    public Result<ReplayDurationService.Duration> getDuration(@RequestParam Long replayId) {
        return Result.success(replayDurationService.findByReplayId(replayId));
    }

    public static void main(String[] args) throws IOException {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        OkHttpClient okHttpClient = new OkHttpClient.Builder().writeTimeout(3600, TimeUnit.SECONDS).build();
        InputStream inputStream = Files.newInputStream(Paths.get("C:\\Users\\zhangqi\\Desktop\\Test.aer"));
        okhttp3.RequestBody requestBody = new okhttp3.RequestBody() {
            @Nullable
            @Override
            public okhttp3.MediaType contentType() {
                return okhttp3.MediaType.parse(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            }

            @Override
            public void writeTo(BufferedSink bufferedSink) throws IOException {
                byte[] buffer = new byte[8192];
                int readBytes;
                while ((readBytes = inputStream.read(buffer)) != -1) {
                    bufferedSink.write(buffer, 0, readBytes);
                }
            }
        };
        HttpUrl url = new HttpUrl.Builder()
                .scheme("http")
                .host("192.168.1.102")
                .port(40001)
                .addPathSegments("scenario-service/replayFile/import/inputStream")
                .addQueryParameter("name", "回放文件xxxxxx")
                .addQueryParameter("described", "描述")
                .addQueryParameter("groupId", 1 + "")
                .addQueryParameter("originalFilename", "Testxxxxx.aer")
                .addQueryParameter("fileSize", 2513582080L + "")
                .build();
        Request build = new Request.Builder()
                .url(url)
                .post(requestBody)
                .build();

        try (okhttp3.Response response = okHttpClient.newCall(build).execute()) {
            if (!response.isSuccessful()) {
                throw new ServiceException("文件上传异常");
            }
            assert response.body() != null;
            String body = response.body().string();
            System.out.println(body);
        } catch (ServiceException se) {
            throw se;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        stopWatch.stop();
        System.out.println("耗时:" + stopWatch.getTotalTimeSeconds());
    }

    @ApiOperation(value = "回放文件导入")
    @PostMapping("/import")
    public Result<?> importReplayFile(ReplayRecordAddReq req) {
        if (StringUtils.isBlank(req.getName())) {
            throw new ServiceException("回放文件名称不能为空");
        }
        if (CollectionUtil.isEmpty(req.getFile())) {
            throw new ServiceException("文件不能为空");
        }
        if (Objects.isNull(req.getGroupId())) {
            throw new ServiceException("回放记录分组不能为空");
        }
        replayRecordService.addReplayFileManual(req, LoginUtil.currentUserId());
        return Result.success("成功");
    }

    @ApiOperation(value = "检查是否需要覆盖上传")
    @PostMapping("/importCheck")
    public Result<List<String>> importCheck(@Validated @RequestBody ReplayRecordCheckReq req) {
        return Result.success(replayRecordService.checkCanAdd(req));
    }

    @ApiOperation(value = "回放文件导入")
    @PostMapping("/import/inputStream")
    public Result<?> importReplayFile(ReplayRecordAddReq req, HttpServletRequest request) throws IOException {
        String fileSize = request.getHeader("Content-Length");
        req.setFileSize(Long.parseLong(fileSize));
        if (StringUtils.isBlank(req.getName())) {
            throw new ServiceException("回放文件名称不能为空");
        }
        if (Objects.isNull(req.getGroupId())) {
            throw new ServiceException("回放记录分组不能为空");
        }
        replayRecordService.addReplayFileManualWithInputStream(req, request.getInputStream(), LoginUtil.currentUserId());
        return Result.success("成功");
    }

    /**
     * 用于内部系统(仿真运行服务...)上传具体想定的回放记录
     *
     * @param req
     * @return
     */
    @ApiOperation(value = "想定运行后的回放文件保存")
    @PostMapping("/save")
    @NoLogin
    public Result<?> saveReplayFile(ReplayRecordAddReq req) {
        if (StringUtils.isBlank(req.getName())) {
            throw new ServiceException("回放文件名称不能为空");
        }
        if (Objects.isNull(req.getSourceId())) {
            throw new ServiceException("想定ID不能为空");
        }
        if (Objects.isNull(req.getUserId())) {
            throw new ServiceException("用户ID不能为空");
        }
        log.info("上传回放文件, sourceId:{}, userId:{}, uniqueId:{}, experimentBatchId:{}, 回放文件名称:{}",
                req.getSourceId(), req.getUserId(), req.getUniqueId(), req.getExperimentBatchId(), req.getName());
        Long replayRecordId = replayRecordService.addReplayFileForScenario(req, LoginUtil.currentUserId());
        return Result.success(replayRecordId);
    }


    @ApiOperation(value = "生成空回放文件, 后续进行更新")
    @PostMapping("/emptySave")
    @NoLogin
    public Result<?> genEmptyReplayRecord(@RequestBody @Validated ReplayRecordEmptyAddReq req) {
        if (StringUtils.isBlank(req.getName())) {
            throw new ServiceException("回放文件名称不能为空");
        }
        if (Objects.isNull(req.getSourceId())) {
            throw new ServiceException("想定ID不能为空");
        }
        if (Objects.isNull(req.getUserId())) {
            throw new ServiceException("用户ID不能为空");
        }
        if (StringUtils.isBlank(req.getUniqueId())) {
            throw new ServiceException("唯一ID不能为空");
        }
        log.debug("上传回放文件, sourceId:{}, userId:{}, uniqueId:{}, 回放文件名称:{}",
                req.getSourceId(), req.getUserId(), req.getUniqueId(), req.getName());
        Long replayRecordId = replayRecordService.emptyAddReplayRecord(req, req.getUserId());
        return Result.success(replayRecordId);
    }

    /**
     * 回放文件列表搜索
     *
     * @param form
     * @return
     */
    @ApiOperation(value = "回放文件列表搜索")
    @PostMapping("/search")
    public Result<ResultPage<ReplayRecordVo>> search(@RequestBody @Validated ReplayRecordSearchForm form) {
        ResultPage<ReplayRecordVo> search = replayRecordService.search(form, LoginUtil.currentUserId());
        return Result.success(search);
    }

    /**
     * 回放文件列表搜索
     *
     * @return
     */
    @ApiOperation(value = "查询用户下全部回放文件")
    @PostMapping("/listAll")
    public Result<List<ReplayRecordVo>> listAll() {
        List<ReplayRecordVo> search = replayRecordService.listAll(new ReplayRecordSearchForm(), LoginUtil.currentUserId());
        return Result.success(search);
    }

    /**
     * 回放库的想定列表
     *
     * @param form
     * @return
     */
    @ApiOperation(value = "回放文件来源列表搜索")
    @PostMapping("/searchSource")
    public Result<ResultPage<ReplayRecordSourceInfoVo>> searchSource(@RequestBody ReplayRecordSourceSearchForm form) {
        ResultPage<ReplayRecordSourceInfoVo> replayFileSourceInfoVos = replayRecordService.searchSource(form);
        return Result.success(replayFileSourceInfoVos);
    }

    @ApiOperation(value = "删除搜索回放文件")
    @DeleteMapping("/deleteAll")
    public Result<?> deleteAll(@RequestBody ReplayRecordDeleteForm form) {
        replayRecordService.deleteAll(form, LoginUtil.currentUserId());
        return Result.success("成功");
    }

    @ApiOperation(value = "删除指定回放文件")
    @DeleteMapping("/delete")
    public Result<?> delete(@RequestParam("id") Long id) {
        replayRecordService.delete(id, LoginUtil.currentUserId());
        return Result.success("成功");
    }

    @ApiOperation(value = "批量删除回放文件")
    @DeleteMapping("/deleteBatch")
    public Result<?> deleteBatch(@RequestBody ReplayRecordBatchDeleteRequest request) {
        List<Long> ids = request.getIds();
        if (CollectionUtils.isNotEmpty(ids)) {
            for (Long id : request.getIds()) {
                replayRecordService.delete(id, LoginUtil.currentUserId());
            }
        }
        return Result.success("成功");
    }

    @ApiOperation(value = "导出指定回放记录")
    @GetMapping("/download")
    @NoLogin
    public void download(@RequestParam("id") Long id) throws IOException {
        ServletRequestAttributes servletRequest = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (Objects.isNull(servletRequest)) {
            throw new ServiceException("未获取到当前请求");
        }
        replayRecordService.download(id, servletRequest.getResponse());
    }

    @ApiOperation(value = "获取本地输出目录")
    @GetMapping("/local-output-dir")
    @NoLogin
    public Result<String> getLocalOutputDir(@RequestParam("id") Long id) {
        String localOutputDir = replayRecordService.getLocalOutputDir(id);
        return Result.success(localOutputDir);
    }

    @ApiOperation("下载指定的回放文件")
    @GetMapping("/downloadReplayFile")
    @NoLogin
    public void downloadReplayFile(@RequestParam("id") Long id, @RequestParam("fileName") String fileName) {
        ServletRequestAttributes servletRequest = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (Objects.isNull(servletRequest)) {
            throw new ServiceException("未获取到当前请求");
        }
        replayRecordService.downloadReplayFile(id, fileName, servletRequest.getResponse());
    }

    @ApiOperation("下载多个回放文件")
    @GetMapping("/downloadReplayFiles")
    @NoLogin
    public void downloadReplayFiles(@RequestParam("id") Long id, @RequestParam("fileIds") String fileIds) {
        ServletRequestAttributes servletRequest = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (Objects.isNull(servletRequest)) {
            throw new ServiceException("未获取到当前请求");
        }
        replayRecordService.downloadReplayFiles(id, fileIds, servletRequest.getResponse());
    }

    @ApiOperation(value = "获取指定批次的回放文件数量")
    @PostMapping("/countReplayFile")
    public Result<Map<String, Integer>> countReplayFile(@RequestBody List<String> ids) {
        return Result.success(replayRecordService.countReplayFile(ids));
    }

    @ApiOperation(value = "设置回放配置")
    @PostMapping("/replay-config")
    public Result<Void> setReplayConfig(@RequestBody ReplayRecordConfigSetRequest request) {
        replayRecordService.setReplayConfig(request);
        return Result.success();
    }

    @ApiOperation(value = "获取回放配置")
    @GetMapping("/replay-config")
    public Result<ReplayConfig> getReplayConfig(@ApiParam(name = "id", value = "回放记录ID") @RequestParam Long id) {
        ReplayConfig replayConfig = replayRecordService.getReplayConfig(id);
        return Result.success(replayConfig);
    }

    @ApiOperation(value = "获取探测打击数据")
    @GetMapping("/detect-strike-sequences")
    public Result<DetectStrikeSequence> getDetectStrikeData(@ApiParam("回放记录ID") @RequestParam Long id,
                                                            @ApiParam(value = "轮次号") @RequestParam(required = true) Long round) {
        DetectStrikeSequence detectStrikeSequence = new DetectStrikeSequence();
        String target = "机动雷达2";
        detectStrikeSequence.addSequence(target, "卫星侦察", "发现", 0, 5);
        detectStrikeSequence.addSequence(target, "卫星侦察", "定位", 5, 8);
        detectStrikeSequence.addSequence(target, "无人侦察机 WZ10", "发现", 2, 7);
        detectStrikeSequence.addSequence(target, "无人侦察机 WZ10", "定位", 7, 8);
        detectStrikeSequence.addSequence(target, "无人侦察机 WZ10", "识别", 8, 15);
        detectStrikeSequence.addSequence(target, "指挥/任务分配中心", "决策", 10, 13);
        detectStrikeSequence.addSequence(target, "攻击无人机 GJ2", "打击", 13, 17);
        detectStrikeSequence.addSequence(target, "评估无人机", "评估", 17, 22);
        detectStrikeSequence.sortSources();

        return Result.success(detectStrikeSequence);
    }

    @ApiOperation(value = "获取探测打击间隔数据")
    @GetMapping("/detect-strike-interval")
    public Result<List<DetectStrikeInterval>> getDetectStrikeIntervalData(@ApiParam("回放记录ID") @RequestParam Long id,
                                                                          @ApiParam(value = "轮次号") @RequestParam(required = true) Long round) {
        List<DetectStrikeInterval> intervals = replayRecordService.getDetectStrikeIntervalData(id, round);
        return Result.success(intervals);
    }

    @ApiOperation(value = "获取探测打击轮次")
    @GetMapping("/detect-strike-rounds")
    public Result<List<Integer>> getDetectStrikeRounds(@ApiParam("回放记录ID") @RequestParam Long id) {
        List<Integer> detectStrikeRounds = replayRecordService.getDetectStrikeRounds(id);
        return Result.success(detectStrikeRounds);
    }

    @ApiOperation(value = "生成探测打击报告")
    @PostMapping("/detect-strike-report")
    public void generateDetectStrikeReport(
            @RequestBody @Validated GenDetectStrikeReportRequest request,
            HttpServletResponse response) throws Exception {
        String format = request.getFormat();
        if (StringUtils.isBlank(format)) {
            format = "pdf";
        }

        ServletOutputStream out = response.getOutputStream();
        String name = "侦察打击事件报告-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + "." + format;
        response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(name, "UTF-8"));
        response.setHeader("Content-Type", "application/octet-stream");

        replayRecordService.genDetectStrikeSequence(request.getIds(), format, out);
    }

    @ApiOperation(value = "获取采集数据集")
    @GetMapping("/collect-data-sets")
    public Result<List<String>> getCollectDataSets(
            @ApiParam("回放记录ID") @RequestParam Long id
    ) {
        List<String> dataSets = replayRecordService.getCollectDataSets(id);
        return Result.success(dataSets);
    }

    @ApiOperation(value = "获取采集数据")
    @GetMapping("/collect-data")
    public Result<CollectDataGetResponse> getCollectData(
            @ApiParam("回放记录ID") @RequestParam Long id,
            @ApiParam("数据集名称") @RequestParam String dataSet,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer page,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        CollectDataGetResponse response = replayRecordService.getCollectData(id, dataSet, page, pageSize);
        return Result.success(response);
    }

    @ApiOperation(value = "获取仿真轮次")
    @GetMapping("/simulation-rounds")
    public Result<List<Integer>> getSimulationRounds(@ApiParam("回放记录ID") @RequestParam Long id) {
        List<Integer> rounds = replayRecordService.getSimulationRounds(id);
        return Result.success(rounds);
    }

    @ApiOperation(value = "获取网络拓扑数据")
    @GetMapping("/network-typology-data")
    public Result<List<NetworkTypology>> getNetworkTypologyData(
            @ApiParam("回放记录ID") @RequestParam Long id,
            @ApiParam(value = "轮次号") @RequestParam(required = true) Long round
    ) throws IOException {
        List<NetworkTypology> typologies = replayRecordService.getNetworkTypologyData(id, round);
        return Result.success(typologies);
    }

    @ApiOperation(value = "获取网络通信数据")
    @GetMapping("/network-communication-data")
    public Result<List<NetworkComm>> getNetworkCommunicationData(
            @ApiParam("回放记录ID") @RequestParam Long id,
            @ApiParam(value = "轮次号") @RequestParam(required = true) Long round
    ) throws IOException {
        List<NetworkComm> comms = replayRecordService.getNetworkCommunicateData(id, round);
        return Result.success(comms);
    }

    @ApiOperation(value = "获取杀伤链数据")
    @GetMapping("/kill-chain-data")
    public Result<KillChainList> getKillChainData(@ApiParam("回放记录ID") @RequestParam Long id) {
        KillChainList killChainList = replayRecordService.getKillChainData(id);
        return Result.success(killChainList);
    }

//    @ApiOperation(value = "转换aer数据")
//    @GetMapping("/convert-aer")
//    @NoLogin
//    public void convertAER(@ApiParam("回放记录ID") @RequestParam Long id,
//                           @ApiParam("转换类型") @RequestParam AERConvertType type,
//                           HttpServletResponse response) throws IOException {
//        String contentType = "application/octet-stream";
//        String name = "converted";
//        switch (type) {
//            case COMMAND_CHAIN:
//                contentType = "application/pdf";
//                name += ".pdf";
//                break;
//            default:
//                name += ".txt";
//        }
//        response.setContentType(contentType);
//        response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(name, "UTF-8"));
//
//        replayRecordService.convertAERData(id, type, response.getOutputStream());
//    }

    @ApiOperation(value = "转换aer数据")
    @GetMapping("/convert-aer")
    @NoLogin
    public void convertAER0(@ApiParam("回放记录ID") @RequestParam Long id,
                           @ApiParam("AER解析脚本ID") @RequestParam Long aerAnalysisScriptId,
                           HttpServletResponse response) throws Exception {
        replayRecordService.convertAERData0(id, aerAnalysisScriptId, response);
    }

    @PostMapping("/deleteReplayFileByExperimentBatchId")
    public void deleteReplayFileByExperimentBatchId(@RequestBody List<String> batchIds) {
        replayRecordService.deleteReplayFileByExperimentBatchId(batchIds);
    }

    @PostMapping("/getEvaDataFileId")
    Result<Long> getEvaDataFileId(@RequestParam Long replayId) {
        return Result.success(replayRecordService.getEvaDataFileId(replayId));
    }

    @PostMapping("/getReplayRecordByIds")
    Result<List<ReplayRecord>> getReplayRecordByIds(@RequestBody List<Long> replayIds) {
        if (replayIds.isEmpty()) {
            return Result.success(Collections.emptyList());
        }
        return Result.success(replayRecordService.list(Wrappers.<ReplayRecord>lambdaQuery()
                .in(ReplayRecord::getId, replayIds)
                .eq(ReplayRecord::getUserId, UserDataAccessUtil.currentUserId())
                .eq(ReplayRecord::getIsDelete, 0)));
    }


    @ApiOperation(value = "根据想定回放文件查询想定Id")
    @GetMapping("/queryScenarioId")
    @NoLogin
    public Result<Long> queryScenarioId(@RequestParam String fileName)  {
        return Result.success( replayRecordService.queryScenarioId(fileName));
    }
}
