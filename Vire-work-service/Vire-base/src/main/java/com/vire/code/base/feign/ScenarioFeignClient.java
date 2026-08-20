package com.vire.code.base.feign;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.config.FeignInterceptor;
import com.vire.code.base.entity.form.ProjectDesignPlaybackForm;
import com.vire.code.base.entity.req.RecycleAddForm;
import com.vire.code.base.entity.vo.ExperimentDesignVo;
import com.vire.code.base.entity.vo.ProjectDesignPlaybackVO;
import com.vire.code.base.feign.entity.model.ReplayRecord;
import com.vire.code.base.feign.entity.model.WorkoutLog;
import com.vire.code.base.feign.entity.form.EvaluationReplayImportRequest;
import com.vire.code.base.feign.entity.para.ScenarioListByIdsPara;
import com.vire.code.base.feign.entity.para.SetPluginAutoLoadReq;
import com.vire.code.base.feign.entity.vo.ExperimentSimpleSetVo;
import com.vire.code.base.feign.entity.vo.PluginResourceListVo;
import com.vire.code.base.feign.entity.vo.ScenarioVo;
import com.vire.code.entity.vo.Result;
import feign.Response;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/9 18:09
 */
@FeignClient(value = "scenario-service", configuration = FeignInterceptor.class)
public interface ScenarioFeignClient {


    /**
     * id查询想定
     */
    @ApiOperation(value = "id查询想定", notes = "id查询想定")
    @GetMapping("/scenario/listByIds")
    Result<List<ScenarioVo>> listByIds(@RequestBody ScenarioListByIdsPara para);

    /**
     * 查询想定信息
     */
    @ApiOperation(value = "查询想定信息", notes = "查询想定信息")
    @GetMapping("/scenario/info-inner")
    Result<JsonNode> info(@RequestParam Long scenarioId);

    /**
     * 添加默认想定项目分组 我的项目
     */
    @PostMapping("/scenario/group/addDefault")
    Result<String> addDefaultGroup(@RequestParam Long userId);

    /**
     * 添加回收站记录
     */
    @PostMapping("/recycle/add")
    Result<?> addRecycle(@RequestBody RecycleAddForm form);

    @GetMapping("/scenario/downloadWithSimpleSet")
    Response downloadWithSimpleSet(@RequestParam Long scenarioId,
                                   @RequestParam Long simpleSetId,
                                   @RequestParam(required = false) String simpleIndexes,
                                   @RequestParam(required = false) String fzsc);

    @GetMapping("/experimentDesign/getById")
    Result<ExperimentDesignVo> getById(@RequestParam Long designId);

    @GetMapping("/experimentSimpleSet/getById")
    Result<ExperimentSimpleSetVo> getSimpleSetById(@RequestParam Long simpleSetId);

    @GetMapping("/experimentDesign/getByIds")
    Result<Map<Long, ExperimentDesignVo>> infoMap(@RequestParam String designIds);

    @ApiOperation(value = "查询自己的子进程状态(ServiceInstance返回)")
    @PostMapping("/editorServer/listSelfEditorsWithInstance")
    Result<List<ServiceInstance>> listSelfEditorsWithInstance();

    @ApiOperation(value = "重启启动默认编辑器进程")
    @PostMapping("/editorServer/restartDefaultEditorProcess")
    Result<String> restartDefaultEditorProcess();


    @ApiOperation(value = "停止运行默认编辑器进程")
    @PostMapping("/editorServer/stopDefaultEditorProcess")
    Result<String> stopDefaultEditorProcess();

    @ApiOperation(value = "获取当前用户可见的想定列表")
    @GetMapping("/scenario/currentUserScenarioIdList")
    Result<List<Long>> currentUserScenarioIdList();


    //----------------插件接口---------------

    @ApiOperation(value = "使用ids获取插件资源列表", notes = "使用ids获取插件资源列表")
    @GetMapping("/pluginResource/listByIds")
    Result<List<PluginResourceListVo>> listByIds(@RequestParam String ids);

    @ApiOperation(value = "获取默认加载的插件资源列表")
    @GetMapping("/pluginResource/enabledList")
    Result<List<PluginResourceListVo>> enabledPluginList();

    @ApiOperation(value = "设置插件自动加载")
    @PostMapping("/pluginResource/setPluginAutoLoad")
    Result<String> setPluginAutoLoad(@RequestBody SetPluginAutoLoadReq req);


    // ----------------回放文件接口---------------
    @PostMapping("/replayFile/countReplayFile")
    Result<Map<String, Integer>> countReplayFile(@RequestBody List<String> ids);

    @PostMapping("/inner-feign/get-project-design-playback")
    Result<ProjectDesignPlaybackVO> getProjectDesignAndPlayback(@RequestBody ProjectDesignPlaybackForm projectDesignPlaybackForm);

    @PostMapping("/replayFile/deleteReplayFileByExperimentBatchId")
    void deleteReplayFileByExperimentBatchId(@RequestBody List<String> batchIds);

    @PostMapping("/replayFile/getEvaDataFileId")
    Result<Long> getEvaDataFileId(@RequestParam Long replayId);

    @PostMapping("/replayFile/getReplayRecordByIds")
    Result<List<ReplayRecord>> getReplayRecordByIds(@RequestBody List<Long> replayIds);

    @PostMapping("/workout-log/getWorkoutLogByUniqueIds")
    Result<List<WorkoutLog>> getWorkoutLogByUniqueIds(@RequestBody List<String> uniqueIds);

    @PostMapping("/workout-log/import-evaluation-replay")
    Result<Long> importEvaluationReplay(@RequestBody EvaluationReplayImportRequest request);

    @PostMapping("/workout-log/delete-evaluation-replay")
    Result<Void> deleteEvaluationReplay(@RequestParam Long replayId);
}
