package com.vire.code.evaluate.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.ScenarioFeignClient;
import com.vire.code.base.feign.entity.model.ReplayRecord;
import com.vire.code.base.feign.entity.model.WorkoutLog;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.base.utils.UserDataAccessUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.consts.enums.CsvItemMappingEnum;
import com.vire.code.evaluate.entity.form.*;
import com.vire.code.evaluate.entity.model.IndicatorSystem;
import com.vire.code.evaluate.entity.model.IndicatorSystemDataSetConfig;
import com.vire.code.evaluate.entity.model.IndicatorSystemTask;
import com.vire.code.evaluate.entity.vo.*;
import com.vire.code.evaluate.mapper.IndicatorSystemTaskMapper;
import com.vire.code.evaluate.service.*;
import com.vire.code.exception.ServiceException;
import com.vire.code.utils.BaseUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 教员评估任务表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-07-23 17:48:45
 */
@Slf4j
@Service
public class IndicatorSystemTaskServiceImpl extends ServiceImpl<IndicatorSystemTaskMapper, IndicatorSystemTask> implements IIndicatorSystemTaskService {

    @Autowired
    private IIndicatorSystemService indicatorSystemService;

    @Autowired
    private IIndicatorSystemDataSetConfigService configService;

    @Autowired
    private ScenarioFeignClient scenarioFeignClient;

    @Autowired
    private IIndicatorSystemNodeService nodeService;

    @Autowired
    private IIndicatorEvaluationRecordService indicatorRecordService;

    @Autowired
    private MinioFeignClient minioFeignClient;

    @Override
    public Page<IndicatorSystemTaskVO> selectPage(Page<IndicatorSystemTask> page,IndicatorSystemTaskSearchRequest searchRequest) {
        LambdaQueryWrapper<IndicatorSystemTask> queryWrapper = Wrappers.<IndicatorSystemTask>lambdaQuery()
                .eq(IndicatorSystemTask::getUserId, UserDataAccessUtil.currentUserId())
                .like(BaseUtils.isNotEmpty(searchRequest.getKeyword()), IndicatorSystemTask::getName, searchRequest.getKeyword());
        Page<IndicatorSystemTask> indicatorSystemTaskPage = page(page,queryWrapper);

        Page<IndicatorSystemTaskVO> resultPage = new Page<>();
        resultPage.setCurrent(indicatorSystemTaskPage.getCurrent());
        resultPage.setSize(indicatorSystemTaskPage.getSize());
        resultPage.setTotal(indicatorSystemTaskPage.getTotal());
        resultPage.setPages(indicatorSystemTaskPage.getPages());

        List<IndicatorSystemTaskVO> voList = new ArrayList<>();
        if (BaseUtils.isNotEmpty(indicatorSystemTaskPage.getRecords())) {
            List<IndicatorSystemTask> records = indicatorSystemTaskPage.getRecords();
            Set<Integer> systemId = records.stream().map(IndicatorSystemTask::getSystemId).collect(Collectors.toSet());
            List<IndicatorSystem> systems = indicatorSystemService.listByIds(systemId);
            Map<Integer, IndicatorSystem> systemMap = systems.stream().collect(Collectors.toMap(
                    system -> system.getId(), system -> system, (s1, s2) -> s2));

            List<ReplayRecord> replayRecords = new ArrayList<>();
            List<Long> recordIds = records.stream().map(IndicatorSystemTask::getRecordId).collect(Collectors.toList());
            Result<List<ReplayRecord>> replayRecordsResult = scenarioFeignClient.getReplayRecordByIds(recordIds);
            if (BaseUtils.isNotEmpty(replayRecordsResult) && BaseUtils.isNotEmpty(replayRecordsResult.getData())) {
                replayRecords = replayRecordsResult.getData();
            }
            Map<Long, ReplayRecord> replayRecordMap = replayRecords.stream().collect(Collectors.toMap(
                    ReplayRecord::getId, r -> r, (s1, s2) -> s2));

            List<WorkoutLog> workoutLogs = new ArrayList<>();
            List<String> uniqueIds = replayRecords.stream().map(ReplayRecord::getUniqueId).collect(Collectors.toList());
            Result<List<WorkoutLog>> workoutLogsResult = scenarioFeignClient.getWorkoutLogByUniqueIds(uniqueIds);
            if (BaseUtils.isNotEmpty(workoutLogsResult) && BaseUtils.isNotEmpty(workoutLogsResult.getData())) {
                workoutLogs = workoutLogsResult.getData();
            }
            Map<String, WorkoutLog> workoutLogMap = workoutLogs.stream().collect(
                    Collectors.toMap(WorkoutLog::getUniqueId, w -> w, (s1, s2) -> s2));

            // TODO 训练记录MAP
            records.forEach(record -> {
                IndicatorSystemTaskVO vo = new IndicatorSystemTaskVO();
                vo.setId(record.getId());
                vo.setName(record.getName());
                vo.setCreateTime(record.getCreateTime());
                vo.setState(record.getState());
                vo.setSystemId(record.getSystemId());
                vo.setRecordId(record.getRecordId());
                vo.setScore(record.getScore());
                vo.setInfoId(record.getInfoId());
                if (systemMap.containsKey(record.getSystemId())) {
                    vo.setSystemName(systemMap.get(record.getSystemId()).getName());
                }
                // TODO 查训练记录名称
                if (replayRecordMap.containsKey(record.getRecordId())) {
                    ReplayRecord replayRecord = replayRecordMap.get(record.getRecordId());
                    vo.setRecordName(replayRecord.getName());
                    if (workoutLogMap.containsKey(replayRecord.getUniqueId())) {
                        WorkoutLog workoutLog = workoutLogMap.get(replayRecord.getUniqueId());
                        vo.setWorkoutLog(workoutLog);
                        vo.setMembers(getMembersByWorkoutLog(workoutLog));
                    }
                }
                // TODO 查学员


                voList.add(vo);
            });
        }

        resultPage.setRecords(voList);

        return resultPage;
    }

    private String getMembersByWorkoutLog(WorkoutLog workoutLog) {
        StringBuffer sb = new StringBuffer();
        if (BaseUtils.isEmpty(workoutLog)) return "";

        if (BaseUtils.isNotEmpty(workoutLog.getFlightControl())) {
            sb.append(",").append(workoutLog.getFlightControl());
        }
        if (BaseUtils.isNotEmpty(workoutLog.getPayloadOperator())) {
            sb.append(",").append(workoutLog.getPayloadOperator());
        }
        if (BaseUtils.isNotEmpty(workoutLog.getIntelligenceOperatives())) {
            sb.append(",").append(workoutLog.getIntelligenceOperatives());
        }
        if (BaseUtils.isNotEmpty(workoutLog.getObservers())) {
            sb.append(",").append(workoutLog.getObservers());
        }
        return sb.toString().replaceFirst(",", "");
    }

    @Override
    public List<IndicatorSystemTaskVO> list(IndicatorSystemTaskSearchRequest searchRequest) {
        LambdaQueryWrapper<IndicatorSystemTask> queryWrapper = Wrappers.<IndicatorSystemTask>lambdaQuery()
                .eq(IndicatorSystemTask::getUserId, UserDataAccessUtil.currentUserId());
        List<IndicatorSystemTask> indicatorSystemTaskList = list(queryWrapper);
        return BeanUtil.copyToList(indicatorSystemTaskList,IndicatorSystemTaskVO.class);
    }

    @Override
    public IndicatorSystemTaskInfoVO getInfo(Long id) {
        IndicatorSystemTask indicatorSystemTask = validateExist(id);
        return BeanUtil.toBean(indicatorSystemTask,IndicatorSystemTaskInfoVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(IndicatorSystemTaskSaveRequest request) {
        IndicatorSystemTask indicatorSystemTask = BeanUtil.toBean(request,IndicatorSystemTask.class);
        indicatorSystemTask.setUserId(LoginUtil.currentUserId());

        // TODO 创建评估任务
        IndicatorSystemDataSetConfig config = new IndicatorSystemDataSetConfig();
        config.setConfigType(0);
        config.setIndicatorSystemId(indicatorSystemTask.getSystemId());
        config.setTaskName(indicatorSystemTask.getName());
        config.setId(request.getInfoId());
        // TODO 上传文件
        Long fileId = getEvaluationDataFileId(request.getRecordId());

        List<DataItemInfoVo> dataItems = nodeService.getSystemDataItems(indicatorSystemTask.getSystemId());

        IndicatorSystemDataSetConfigSaveForm saveForm = new IndicatorSystemDataSetConfigSaveForm();
        saveForm.setImportFlag(1);
        saveForm.setFileId(fileId);
        saveForm.setIndicatorSystemId(indicatorSystemTask.getSystemId());
        saveForm.setDataSource(1);
        saveForm.setConfigType(0);
        saveForm.setTaskName(indicatorSystemTask.getName());

        JSONObject jsonObject = buildItemMap(dataItems);
        saveForm.setItemMap(JSONObject.toJSONString(jsonObject));

        Integer configId = configService.saveConfig(saveForm);

        indicatorSystemTask.setInfoId(configId);
        save(indicatorSystemTask);
        return indicatorSystemTask.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(IndicatorSystemTaskEditRequest request) {
        IndicatorSystemTask currentTask = validateExist(request.getId());
        Integer effectiveConfigId = request.getInfoId() == null ? currentTask.getInfoId() : request.getInfoId();
        boolean calculationSourceChanged = !Objects.equals(currentTask.getSystemId(), request.getSystemId())
                || !Objects.equals(currentTask.getRecordId(), request.getRecordId())
                || !Objects.equals(currentTask.getInfoId(), effectiveConfigId);

        // TODO 上传文件
        Long fileId = getEvaluationDataFileId(request.getRecordId());

        List<DataItemInfoVo> dataItems = nodeService.getSystemDataItems(request.getSystemId());

        IndicatorSystemDataSetConfigSaveForm saveForm = new IndicatorSystemDataSetConfigSaveForm();
        saveForm.setImportFlag(1);
        saveForm.setFileId(fileId);
        saveForm.setIndicatorSystemId(request.getSystemId());
        saveForm.setDataSource(1);
        saveForm.setConfigType(0);
        saveForm.setTaskName(request.getName());
        saveForm.setId(effectiveConfigId);
        JSONObject jsonObject = buildItemMap(dataItems);
        saveForm.setItemMap(JSONObject.toJSONString(jsonObject));
        Integer configId = configService.saveConfig(saveForm);

        IndicatorSystemTask indicatorSystemTask = BeanUtil.toBean(request,IndicatorSystemTask.class);
        indicatorSystemTask.setUserId(LoginUtil.currentUserId());
        indicatorSystemTask.setInfoId(configId);
        if (calculationSourceChanged) {
            indicatorSystemTask.setState(0);
            indicatorSystemTask.setScore(null);
        } else {
            indicatorSystemTask.setState(currentTask.getState());
            indicatorSystemTask.setScore(currentTask.getScore());
        }
        updateById(indicatorSystemTask);
    }

    private JSONObject buildItemMap(List<DataItemInfoVo> dataItems) {
        JSONObject itemMap = new JSONObject();
        Map<String, String> standardHeaderMap = CsvItemMappingEnum.getHeaderItemMap();
        dataItems.forEach(dataItem -> {
            String itemName = dataItem.getName();
            String normalizedItemName = BaseUtils.isEmpty(itemName) ? itemName : itemName.trim();
            String standardHeaderName = standardHeaderMap.get(normalizedItemName);
            String headerName = dataItem.getEnglishName();
            if (BaseUtils.isNotEmpty(standardHeaderName)) {
                if (BaseUtils.isNotEmpty(headerName) && !standardHeaderName.equalsIgnoreCase(headerName.trim())) {
                    log.warn("评估数据项字段映射不一致，数据项id：{}，名称：{}，数据库字段：{}，使用标准字段：{}",
                            dataItem.getId(), itemName, headerName, standardHeaderName);
                }
                headerName = standardHeaderName;
            }
            if (BaseUtils.isEmpty(headerName)) {
                if (BaseUtils.isNotEmpty(itemName) && itemName.contains("发现目标数量")) {
                    headerName = "findTargetNum";
                } else if (BaseUtils.isNotEmpty(itemName) && itemName.contains("目标总数量")) {
                    headerName = "targetCount";
                }
            }
            if (BaseUtils.isNotEmpty(headerName)) {
                itemMap.put(CsvItemMappingEnum.getCanonicalKey(headerName), dataItem.getId());
            }
        });
        return itemMap;
    }

    private Long getEvaluationDataFileId(Long recordId) {
        if (BaseUtils.isEmpty(recordId)) {
            throw new ServiceException("请选择训练记录");
        }

        Result<Long> fileIdResult = scenarioFeignClient.getEvaDataFileId(recordId);
        if (BaseUtils.isEmpty(fileIdResult) || BaseUtils.isEmpty(fileIdResult.getData())) {
            throw new ServiceException("该训练记录未生成评估数据CSV文件，请检查回放数据是否完整");
        }
        return fileIdResult.getData();
    }

    private void validateNameExist(String name,Long id) {
        LambdaQueryWrapper<IndicatorSystemTask> queryWrapper = Wrappers.lambdaQuery(IndicatorSystemTask.class);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("教员评估任务表名称已存在");
        }
    }

    private IndicatorSystemTask validateExist(Long id) {
        IndicatorSystemTask indicatorSystemTask = getById(id);
        if (ObjectUtil.isNull(indicatorSystemTask)) {
            throw new ServiceException("教员评估任务表不存在");
        }
        UserDataAccessUtil.requireOwner(indicatorSystemTask.getUserId(), "评估任务");
        return indicatorSystemTask;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        IndicatorSystemTask systemTask = getById(id);
        deleteTasks(systemTask == null ? Collections.emptyList() : Collections.singletonList(systemTask));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(IndicatorSystemTaskDeleteRequest request) {
        List<Long> idList = request.getIdList();
        List<IndicatorSystemTask> systemTasks = listByIds(idList);
        deleteTasks(systemTasks);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByRecordIds(List<Long> recordIds) {
        if (BaseUtils.isEmpty(recordIds)) {
            return;
        }
        List<IndicatorSystemTask> systemTasks = list(
                Wrappers.<IndicatorSystemTask>lambdaQuery()
                        .in(IndicatorSystemTask::getRecordId, recordIds));
        deleteTasks(systemTasks);
    }

    private void deleteTasks(List<IndicatorSystemTask> systemTasks) {
        if (BaseUtils.isEmpty(systemTasks)) {
            return;
        }
        // 整批校验完成后才删除配置和任务，避免混入其他教员数据时部分删除。
        systemTasks.forEach(task -> UserDataAccessUtil.requireOwner(task.getUserId(), "评估任务"));
        systemTasks.stream()
                .map(IndicatorSystemTask::getInfoId)
                .filter(ObjectUtil::isNotNull)
                .distinct()
                .forEach(infoId -> {
                    int count = configService.count(
                            new QueryWrapper<IndicatorSystemDataSetConfig>().lambda()
                                    .eq(IndicatorSystemDataSetConfig::getId, infoId));
                    if (count > 0) {
                        configService.del(infoId);
                    }
                });
        List<Long> taskIds = systemTasks.stream()
                .map(IndicatorSystemTask::getId)
                .collect(Collectors.toList());
        removeByIds(taskIds);
    }

    @Override
    public void runEvaluate(Integer taskId) {
        IndicatorSystemTask systemTask = validateExist(taskId.longValue());
        // 执行评估任务
        Integer recordId = configService.runConfigTaskAfter(systemTask.getInfoId());

        // 查询评估结果
        List<TreeNode<IndicatorEvaluationRecordVo>> treeNodes = indicatorRecordService.treeByRecordId(recordId, null, null, null);
        if (BaseUtils.isEmpty(treeNodes)) return;

        // 设置评估分数
        Double sensitive = treeNodes.get(0).getNodeValue().getSensitive();
        update(new UpdateWrapper<IndicatorSystemTask>().lambda()
                .eq(IndicatorSystemTask::getId, taskId)
                .set(IndicatorSystemTask::getScore, sensitive)
                .set(IndicatorSystemTask::getState, 1));
    }
}
