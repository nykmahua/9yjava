package com.vire.code.task.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.StopWatch;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.constants.ErrorConstants;
import com.vire.code.base.entity.form.ProjectDesignPlaybackForm;
import com.vire.code.base.entity.form.TaskMForm;
import com.vire.code.base.entity.vo.ExperimentDesignVo;
import com.vire.code.base.entity.vo.ProjectDesignPlaybackVO;
import com.vire.code.base.enums.TaskStatusEnum;
import com.vire.code.base.enums.TaskTypeEnum;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.ScenarioFeignClient;
import com.vire.code.base.feign.entity.vo.ExperimentSimpleSetVo;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.base.utils.ResultHandleUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.task.constants.Constants;
import com.vire.code.task.entity.dto.TaskMDeleteForm;
import com.vire.code.task.entity.form.ExperimentBatchQueryForm;
import com.vire.code.task.entity.form.SimpleSetTaskAddForm;
import com.vire.code.task.entity.form.TaskMessageForm;
import com.vire.code.task.entity.model.Task;
import com.vire.code.task.entity.model.TaskM;
import com.vire.code.task.entity.vo.TaskMVo;
import com.vire.code.task.mapper.TaskMMapper;
import com.vire.code.task.mapper.TaskMapper;
import com.vire.code.task.service.ITaskMService;
import com.vire.code.task.service.ITaskService;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.map.HashedMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.zip.ZipFile;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 10:54
 */
@Service
@Slf4j
public class TaskMServiceImpl extends ServiceImpl<TaskMMapper, TaskM> implements ITaskMService {

    @Autowired
    private ScenarioFeignClient scenarioFeignClient;

    @Autowired
    private ITaskService taskService;

    @Autowired
    private MinioFeignClient minioFeignClient;
    @Autowired
    private TaskMapper taskMapper;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public List<Long> runDesignTask(SimpleSetTaskAddForm simpleSetTaskAddForm) {
        Result<ExperimentSimpleSetVo> simpleSetById = scenarioFeignClient.getSimpleSetById(simpleSetTaskAddForm.getSimpleSetId());
        if (simpleSetById.isFail()) {
            log.info("查询样本信息失败：{}", simpleSetById);
            throw new ServiceException("查询样本信息失败");
        }

        String extra = JSON.toJSONString(simpleSetTaskAddForm);
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmss");
        String timestamp = format.format(new Date());
        TaskM taskM = new TaskM();
        taskM.setName(timestamp);
        taskM.setType(TaskTypeEnum.SIMULATION.getCode());
        taskM.setCreatedBy(LoginUtil.currentUserId());
        taskM.setExtra(extra);
        taskM.setDesignId(simpleSetById.getData().getDesignId());
        taskM.setBatchId(String.format("%s#%s#%s", simpleSetById.getData().getDesignId(), simpleSetTaskAddForm.getSimpleSetId(), timestamp));
        taskM.setScenarioId(simpleSetTaskAddForm.getScenarioId());
        save(taskM);

        log.info("获取大样本试验方案:{}", extra);
        ExperimentDesignVo designVo = ResultHandleUtil.handle(() -> scenarioFeignClient.getById(simpleSetById.getData().getDesignId()), "获取试验方案失败");
        String startupFile = designVo.getStartupFile();
        String uuid = UUID.fastUUID().toString(true);
        String cacheDir = Paths.get(Constants.TASK_CACHE_TMP_PATH, uuid).toAbsolutePath().toString();

        List<String> variableFiles = new ArrayList<>();
        File file = new File(cacheDir, "task.zip");
        FileInputStream fileInputStream;
        int[] simpleIndexes = simpleSetTaskAddForm.getSimpleIndexes();
        String simpleIndexesStr = "";
        if (ArrayUtil.isNotEmpty(simpleIndexes)) {
            simpleIndexesStr = ArrayUtil.join(simpleIndexes, ",");
        }
        try (Response response = scenarioFeignClient.downloadWithSimpleSet(simpleSetTaskAddForm.getScenarioId(),
                simpleSetTaskAddForm.getSimpleSetId(), simpleIndexesStr, simpleSetTaskAddForm.getFzsc())) {

            InputStream inputStream = response.body().asInputStream();
            FileUtil.writeFromStream(inputStream, file);

            // 获取变量文件
            String prefix = "_experiment_/" + FileUtil.getPrefix(startupFile);
            ZipUtil.read(new ZipFile(file), zipEntry -> {
                String name = zipEntry.getName();
                // 去掉第一列
                String[] split = name.split("/");
                if (split.length > 1) {
                    String substring = name.substring(name.indexOf("/") + 1);
                    if (substring.startsWith(prefix) && substring.endsWith(".txt")) {
                        variableFiles.add(substring);
                    }
                }
            });
            fileInputStream = new FileInputStream(file);
        } catch (Exception e) {
            log.error("获取大样本数据失败", e);
            throw new ServiceException("获取大样本数据失败");
        }

        log.info("上传试验方案文件至文件服务器, {}", extra);
        MinioFileCommonVo result = ResultHandleUtil.handle(
                () -> minioFeignClient.addFileWithFileName(Constants.TASK_BUCKET, UUID.fastUUID().toString(true), fileInputStream), "上传文件失败");
        Long fileId = result.getId();

        try {
            fileInputStream.close();
        } catch (Exception ignored) {
        }

        // 清除文件
        try {
            FileUtil.del(cacheDir);
        } catch (Exception ignore) {

        }

        List<Task> collect = variableFiles.stream().map(filename -> {
            Task task = new Task();
            task.setTaskMId(taskM.getId());
            String taskUid = UUID.fastUUID().toString(true);
            task.setStatus(TaskStatusEnum.WAITING.getCode());
            task.setName("[" + designVo.getName() + "]" + taskUid);
            task.setShowName(designVo.getName());
            task.setType(TaskTypeEnum.SIMULATION.getCode());
            task.setUuid(taskUid);
            task.setUserId(LoginUtil.currentUserId());
            task.setScenarioId(simpleSetTaskAddForm.getScenarioId());
            task.setNodeIds(simpleSetTaskAddForm.getNodeIds());
            JSONObject object = new JSONObject();
            object.put("startUp", startupFile);
            object.put("variableFile", filename);
            object.put("fileId", fileId);
            object.put("scenarioId", simpleSetTaskAddForm.getScenarioId());
            object.put("sampleSetId", simpleSetTaskAddForm.getSimpleSetId());
            task.setExtra(JSON.toJSONString(object));
            return task;
        }).collect(Collectors.toList());
        taskService.saveBatch(collect);

        List<Long> taskIds = new ArrayList<>();
        for (Task task : collect) {
            taskIds.add(task.getId());
        }
        return taskIds;
    }

    /**
     * 规定scenarioId不为空时，数量为回放文件的数量
     *
     * @param queryForm
     * @return
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<TaskMVo> experimentBatchList(ExperimentBatchQueryForm queryForm) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        Long scenarioId = queryForm.getScenarioId();
        boolean queryReplayCount = ObjectUtil.isNotNull(scenarioId);

        List<Long> scenarioIds = ResultHandleUtil.handle(() -> scenarioFeignClient.currentUserScenarioIdList(), "获取用户关联的想定列表失败");
        if (CollUtils.isEmpty(scenarioIds)) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<TaskM> queryWrapper = Wrappers.lambdaQuery(TaskM.class)
                .eq(queryReplayCount,TaskM::getScenarioId,scenarioId)
                .in(TaskM::getScenarioId,scenarioIds)
                .isNotNull(TaskM::getDesignId)
                .orderByDesc(TaskM::getCreatedTime,TaskM::getId);
        List<TaskM> records = list(queryWrapper);
        if (CollUtils.isEmpty(records)) {
            return Collections.emptyList();
        }


        List<Long> designIds = CollUtils.mapToListAndDistinct(records, TaskM::getDesignId);
        List<String> batchIds = CollUtils.mapToListAndDistinct(records, TaskM::getBatchId);

        // 调用想定服务获取数据
        ProjectDesignPlaybackForm projectDesignPlaybackForm = new ProjectDesignPlaybackForm();
        projectDesignPlaybackForm.setDesignIdList(designIds);
        projectDesignPlaybackForm.setBatchIdList(batchIds);
        ProjectDesignPlaybackVO projectDesignPlaybackVO = ResultHandleUtil.handle(() -> scenarioFeignClient.getProjectDesignAndPlayback(projectDesignPlaybackForm), ErrorConstants.SCENARIO_FEIGN_ERROR_MESSAGE);


        Map<Long, ExperimentDesignVo> experimentDesignVoMap = projectDesignPlaybackVO.getExperimentDesignMap();
        Map<String, Integer> countMap = projectDesignPlaybackVO.getReplayFileMap();


        if (!queryReplayCount) {
            List<Long> ids = CollUtils.mapToListAndDistinct(records, TaskM::getId);
            Map<Long, Integer> map = taskMapper.countTask(ids);
            map.forEach((k,v) -> countMap.put(String.valueOf(k),v));
        }

        List<TaskMVo> collect = records.stream().map(a -> {
            TaskMVo vo = BeanUtil.copyProperties(a, TaskMVo.class);
            ExperimentDesignVo experimentDesignVo = experimentDesignVoMap.get(a.getDesignId());
            if (Objects.nonNull(experimentDesignVo)) {
                vo.setExperimentName(experimentDesignVo.getName());
            }
            String key = queryReplayCount ? a.getBatchId() : String.valueOf(a.getId());
            vo.setCount(countMap.get(key));
            return vo;
        }).collect(Collectors.toList());
        stopWatch.stop();
        log.info("执行大样本仿真运行任务查询耗时:{}",stopWatch.getTotalTimeSeconds());
        return collect;
    }

    /**
     * 删除试验样本批次
     *
     * @param id 批次ID
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void removeExperimentBatch(Long id) {

        // 检查批次下是否存在未完成的任务，存在则不允许删除
        LambdaQueryWrapper<Task> taskLambdaQueryWrapper = new LambdaQueryWrapper<>();
        taskLambdaQueryWrapper.eq(Task::getTaskMId, id);
        taskLambdaQueryWrapper.in(Task::getStatus, TaskStatusEnum.noEndStatus());
        if (taskService.count(taskLambdaQueryWrapper) > 0) {
            throw new ServiceException("存在未终止的批次仿真任务，不允许删除该批次");
        }

        taskService.remove(new LambdaQueryWrapper<Task>().eq(Task::getTaskMId, id));
        this.removeById(id);
    }

    @Override
    public TaskM getTaskMDataByBatchId(String batchId) {
        return getOne(new LambdaQueryWrapper<TaskM>().eq(TaskM::getBatchId, batchId));
    }

    @Override
    public List<TaskMessageForm> getTaskMDataBySimpleSetId(Long simpleSetId) {
        List<TaskMessageForm> messageForms = new LinkedList<>();

        List<SimpleSetTaskAddForm> simpleSetTaskAddList = new LinkedList<>();
        List<Long> taskMIds = new LinkedList<>();

        List<TaskM> list = list();
        for (TaskM taskM : list) {
            String extra = taskM.getExtra();

            SimpleSetTaskAddForm simpleSetTaskAddForm = JacksonUtil.readValue(extra, SimpleSetTaskAddForm.class);
            if (simpleSetTaskAddForm.getSimpleSetId().equals(simpleSetId)) {
                simpleSetTaskAddList.add(simpleSetTaskAddForm);
                taskMIds.add(taskM.getId());
            }
        }
        List<Long> taskMIdsDis = taskMIds.stream().distinct().collect(Collectors.toList());
        List<Integer> index = new ArrayList<>();
        for (SimpleSetTaskAddForm simpleSetTaskAddForm : simpleSetTaskAddList) {
            int[] simpleIndexes = simpleSetTaskAddForm.getSimpleIndexes();
            List<Integer> indexes = IntStream.of(simpleIndexes).boxed().collect(Collectors.toList());
            index.addAll(indexes);
        }
        int i = 0;
        List<Task> taskList = new LinkedList<>();
        for (Long mid : taskMIdsDis) {
            List<Task> tasks = taskMapper.selectList(new LambdaQueryWrapper<Task>().eq(Task::getTaskMId, mid));
            taskList.addAll(tasks);
        }
        for (Integer indexResult : index) {
            Task task = taskList.get(i);
            TaskMessageForm taskMessageForm = new TaskMessageForm();
            taskMessageForm.setTaskId(task.getId());
            taskMessageForm.setIndex(indexResult);
            taskMessageForm.setStatus(task.getStatus());
            taskMessageForm.setMessage(task.getMessage());
            messageForms.add(taskMessageForm);
            i++;
        }
        return messageForms;
    }

    @Override
    public TaskMForm getTaskM(Long simpleSetId) {
        List<TaskM> list = list();

        TaskM finalTaskM = null;
        for (TaskM taskM : list) {
            String extra = taskM.getExtra();
            SimpleSetTaskAddForm simpleSetTaskAddForm = JacksonUtil.readValue(extra, SimpleSetTaskAddForm.class);
            if (simpleSetTaskAddForm.getSimpleSetId().equals(simpleSetId)) {
                finalTaskM = taskM;
                break;
            }
        }
        if (ObjectUtil.isNull(finalTaskM)) {
            throw new ServiceException("未找到任务");
        }

        return BeanUtil.toBean(finalTaskM,TaskMForm.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeBatchExperimentBatch(TaskMDeleteForm taskMDeleteForm) {
        List<Long> ids = taskMDeleteForm.getIds();
        List<TaskM> taskMS = listByIds(ids);
        if (CollUtils.isEmpty(taskMS)) {
            return;
        }

        for (Long id : ids) {
            removeExperimentBatch(id);
        }
        List<String> batchIds = CollUtils.mapToList(taskMS, TaskM::getBatchId);
        scenarioFeignClient.deleteReplayFileByExperimentBatchId(batchIds);
    }
}
