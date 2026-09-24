package com.vire.code.task.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.StopWatch;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.entity.form.TaskResultNotifyForm;
import com.vire.code.base.entity.vo.ExperimentDesignVo;
import com.vire.code.base.entity.vo.ResultPage;
import com.vire.code.base.enums.TaskStatusEnum;
import com.vire.code.base.enums.TaskTypeEnum;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.feign.ScenarioFeignClient;
import com.vire.code.base.feign.entity.para.ScenarioListByIdsPara;
import com.vire.code.base.feign.entity.vo.ScenarioVo;
import com.vire.code.base.utils.*;
import com.vire.code.enums.SystemErrorType;
import com.vire.code.exception.ServiceException;
import com.vire.code.task.entity.dto.ErrorLogRecord;
import com.vire.code.task.entity.form.TaskQueryForm;
import com.vire.code.task.entity.model.Node;
import com.vire.code.task.entity.model.Task;
import com.vire.code.task.entity.model.TaskM;
import com.vire.code.task.entity.vo.TaskVo;
import com.vire.code.task.enums.TaskGroupEnum;
import com.vire.code.task.init.HeartBeatTimeoutCheckInit;
import com.vire.code.task.mapper.TaskMapper;
import com.vire.code.task.provider.ITaskSessionProvider;
import com.vire.code.task.service.IErrorLogService;
import com.vire.code.task.service.INodeService;
import com.vire.code.task.service.ITaskMService;
import com.vire.code.task.service.ITaskService;
import com.vire.code.task.utils.TaskExtraUtil;
import com.vire.code.utils.StringUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.commons.util.InetUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static com.vire.code.task.constants.Constants.TASK_HEARTBEAT_TIMEOUT_MESSAGE;
import static com.vire.code.task.service.impl.NodeServiceImpl.EXPIRE_TIME;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 10:50
 */
@Service
@Slf4j
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements ITaskService {

    public static final String TASK_UPDATE_RESULT_SYNC_PREFIX = "TASK_SYNC_PREFIX";

    @Autowired
    @Lazy
    private INodeService nodeService;

    @Autowired
    private InetUtils inetUtils;

    @Autowired
    private InnerUserFeign userFeign;

    @Autowired
    @Lazy
    private ITaskMService taskMService;

    @Autowired
    private ITaskSessionProvider taskSessionProvider;

    @Autowired
    private ScenarioFeignClient scenarioFeignClient;

    @Autowired
    private IErrorLogService errorLogService;

    @Override
    public ResultPage<TaskVo> list(TaskQueryForm queryForm) {
        LambdaQueryWrapper<Task> taskLambdaQueryWrapper = new LambdaQueryWrapper<>();
        taskLambdaQueryWrapper.select(Task::getId, Task::getTaskMId, Task::getNodeId, Task::getName,
                Task::getType, Task::getStatus, Task::getPercentRate,
                Task::getExtra,
                Task::getStartTime, Task::getEndTime, Task::getCreatedTime, Task::getUpdatedTime, Task::getUserId,
                Task::getNodeIds,
                Task::getScenarioId,
                Task::getShowName);
        taskLambdaQueryWrapper.orderByDesc(Task::getCreatedTime, Task::getId);
        String keyword = queryForm.getKeyword();
        if (StringUtils.isNotBlank(keyword)) {
            keyword = keyword.trim();
            LambdaQueryWrapperUtil.likeIgnoreCase(taskLambdaQueryWrapper, "show_name", keyword);
        }

        boolean filterByIds = queryForm.isFilterByIds();
        if (filterByIds) {
            List<Long> ids = queryForm.getIds();
            if (CollectionUtils.isNotEmpty(ids)) {
                taskLambdaQueryWrapper.in(Task::getId, ids);
            } else {
                return ResultPage.fromPage(new Page<>(0, 0, 0));
            }
        }

        Integer type = queryForm.getType();
        if (Objects.nonNull(type)) {
            List<Integer> typeList = TaskGroupEnum.getList(type);
            if (CollectionUtil.isNotEmpty(typeList)) {
                taskLambdaQueryWrapper.in(Task::getType, typeList);
            }

            Long taskMId = queryForm.getTaskMId();
            if (Objects.nonNull(taskMId)) {
                taskLambdaQueryWrapper.eq(Task::getTaskMId, taskMId);
            }

            // 如果查询的是非仿真运行的任务, 在项目组的成员可以看见该项目组的所有想定
            List<Long> scenarioIds = ResultHandleUtil.handle(() -> {
                return scenarioFeignClient.currentUserScenarioIdList();
            }, "获取用户关联的想定列表失败");
            if (CollectionUtil.isEmpty(scenarioIds)) {
                // 构造一个永远为假的sql
                taskLambdaQueryWrapper.eq(Task::getUserId, -1L);
            } else {
                taskLambdaQueryWrapper.in(Task::getScenarioId, scenarioIds);
            }
        } else {
            // 该分支暂时不会走到
            // 区分用户
            taskLambdaQueryWrapper.eq(Task::getUserId, LoginUtil.currentUserId());
        }

        Page<Task> page = queryForm.page(Task.class);
        Page<Task> resultPage = page(page, taskLambdaQueryWrapper);
        List<Task> records = resultPage.getRecords();
        ResultPage<TaskVo> taskResultPage = ResultPage.fromPage(resultPage, TaskVo.class);
        if (CollectionUtil.isEmpty(records)) {
            return taskResultPage;
        }
        List<Long> nodeIds = records.stream().map(Task::getNodeId).distinct().collect(Collectors.toList());
        Map<Long, Node> nodeMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(nodeIds)) {
            nodeMap.putAll(nodeService.listByIds(nodeIds)
                    .stream().collect(Collectors.toMap(Node::getId, a -> a, (a1, a2) -> a2)));
        }

        List<Long> taskMIds = records.stream().map(Task::getTaskMId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, String> experimentNameMap = new HashMap<>();
        Map<Long, String> experimentMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(taskMIds)) {
            List<TaskM> taskMs = taskMService.listByIds(taskMIds).stream().filter(a -> Objects.nonNull(a.getDesignId())).collect(Collectors.toList());
            Map<Long, TaskM> taskMMap = taskMs.stream().collect(Collectors.toMap(TaskM::getId, a -> a));
            List<Long> designIds = taskMMap.values().stream().map(TaskM::getDesignId).distinct().collect(Collectors.toList());
            Map<Long, ExperimentDesignVo> idMap = new HashMap<>();
            if (CollectionUtil.isNotEmpty(designIds)) {
                String designIdStr = designIds.stream().map(String::valueOf).collect(Collectors.joining(","));
                idMap = ResultHandleUtil.handle(() -> scenarioFeignClient.infoMap(designIdStr), "获取试验方案信息失败");
            }
            for (TaskM taskM : taskMs) {
                Long id = taskM.getId();
                Long designId = taskM.getDesignId();
                ExperimentDesignVo experimentDesignVo = idMap.get(designId);
                if (Objects.nonNull(experimentDesignVo)) {
                    experimentNameMap.put(id, experimentDesignVo.getName());
                    experimentMap.put(id, taskM.getBatchId());
                }
            }
        }

        List<Long> scenarioIds = resultPage.getRecords().stream().map(Task::getScenarioId).distinct().collect(Collectors.toList());
        Map<Long, String> scenarioNameMap = getScenarioNameMap(scenarioIds);

        List<Long> userIds = records.stream().map(Task::getUserId).filter(Objects::nonNull)
                .distinct().collect(Collectors.toList());
        Map<Long, String> userInfoMap = ResultHandleUtil.handle(() -> userFeign.userNameMap(userIds), "获取用户信息失败");

        List<TaskVo> collect = records.stream().map(a -> {
            TaskVo taskVo = new TaskVo();
            BeanUtils.copyProperties(a, taskVo);
            Long nodeId = taskVo.getNodeId();
            if (Objects.nonNull(nodeId)) {
                Node node = nodeMap.get(nodeId);
                if (Objects.nonNull(node)) {
                    taskVo.setNodeName(node.getName());
                    taskVo.setNodeUid(node.getUid());
                    taskVo.setNodeHttpEndPoint(node.getHttpEndpoint());
                }
            }

            Long taskMId = taskVo.getTaskMId();
            String experimentBatchId = experimentMap.get(taskMId);
            if (StringUtils.isNotBlank(experimentBatchId)) {
                taskVo.setExperimentBatchId(experimentBatchId);
            }
            String experimentName = experimentNameMap.get(taskMId);
            if (StringUtils.isNotBlank(experimentName)) {
                taskVo.setExperimentName(experimentName);
            }

            Long userId = taskVo.getUserId();
            String userName = userInfoMap.get(userId);
            if (StringUtils.isNotBlank(userName)) {
                taskVo.setUserName(userName);
            }

            taskVo.setScenarioName(scenarioNameMap.get(a.getScenarioId()));

            return taskVo;
        }).collect(Collectors.toList());
        taskResultPage.setData(collect);
        return taskResultPage;
    }

    private Map<Long, String> getScenarioNameMap(List<Long> scenarioIds) {
        if (CollectionUtil.isEmpty(scenarioIds)) {
            return Collections.emptyMap();
        }

        ScenarioListByIdsPara scenarioListByIdsPara = new ScenarioListByIdsPara();
        scenarioListByIdsPara.setIds(scenarioIds);
        List<ScenarioVo> scenarios = XResult.unwrap(() -> scenarioFeignClient.listByIds(scenarioListByIdsPara),
                "获取想定信息失败");

        if (CollectionUtil.isEmpty(scenarios)) {
            return Collections.emptyMap();
        }

        Map<Long, String> nameMap = new HashMap<>();
        for (ScenarioVo scenario : scenarios) {
            nameMap.put(scenario.getId(), scenario.getScenarioName());
        }

        return nameMap;
    }

    /**
     * 简单移除任务, 不考虑任务是否在运行中
     *
     * @param ids
     */
    @Override
    public void deleteBatch(List<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return;
        }
        removeByIds(ids);
    }

    @Override
    public void notify(TaskResultNotifyForm notifyForm) {
        LockUtils.sync(TASK_UPDATE_RESULT_SYNC_PREFIX + notifyForm.getTaskId(), () -> {
            log.info("任务通知, {}", JSON.toJSONString(notifyForm));
            String uuid = notifyForm.getTaskId();
            Task one = getOne(new LambdaQueryWrapper<Task>().eq(Task::getUuid, uuid));
            if (Objects.nonNull(one)) {
                Task task = new Task();
                BeanUtils.copyProperties(notifyForm, task);
                task.setId(one.getId());
                task.setPercentRate(notifyForm.getPercent());
                task.setScenarioId(notifyForm.getScenarioId());
                task.setExtra(TaskExtraUtil.updateExtra(notifyForm, one.getExtra()));
                task.setExpireTime(System.currentTimeMillis() + EXPIRE_TIME);
                task.setUserId(notifyForm.getUserId());
                if (TaskStatusEnum.endStatus().contains(task.getStatus())) {
                    // 终止状态再更新结束时间
                    task.setEndTime(new Date());
                    // 兼容当大样本试验样本的时候，不会传type
                    Integer type = TaskTypeEnum.noType(one.getType()) ? one.getType() : task.getType();
                    // 特殊任务无法实时获取到百分比，需要在任务结束时手动加上百分比
                    if (TaskTypeEnum.needAutoFillPercent(type)) {
                        if (Objects.equals(TaskStatusEnum.FAILED.getCode(), task.getStatus())) {
                            task.setPercentRate(0d);
                        } else {
                            task.setPercentRate(1d);
                        }
                    }
                }
                updateById(task);
                log.debug("任务通知, 更新任务, {}", JSON.toJSONString(task));

                if (TaskTypeEnum.WAR_LOCK.getCode() == task.getType()
                        && TaskStatusEnum.endStatus().contains(task.getStatus())) {
                    task.setUuid(notifyForm.getTaskId());
                    taskSessionProvider.remove(task);
                }
            } else {
                // 新增任务, 任务运行的节点可以为空
                Long nodeId = null;
                Node node = nodeService.getOne(new LambdaQueryWrapper<Node>().eq(Node::getUid, notifyForm.getNodeId()));
                if (Objects.nonNull(node)) {
                    nodeId = node.getId();
                }
                Task task = new Task();
                String uid = notifyForm.getTaskId();

                BeanUtils.copyProperties(notifyForm, task);
                task.setPercentRate(notifyForm.getPercent());
                task.setScenarioId(notifyForm.getScenarioId());
                task.setUserId(notifyForm.getUserId());
                task.setExtra(TaskExtraUtil.updateExtra(notifyForm, task.getExtra()));
                Date date = new Date();
                task.setStartTime(date);
                if (TaskStatusEnum.endStatus().contains(task.getStatus())) {
                    // 终止状态再更新结束时间
                    task.setEndTime(date);
                }
                task.setName(TaskExtraUtil.getTaskName(notifyForm));
                task.setShowName(TaskExtraUtil.getTaskShowName(notifyForm));
                task.setUuid(uid);
                task.setExpireTime(System.currentTimeMillis() + EXPIRE_TIME);
                task.setNodeId(nodeId);
                save(task);
                log.debug("任务通知, 添加任务, {}", JSON.toJSONString(task));

                Integer type = task.getType();
                if (TaskTypeEnum.WAR_LOCK.getCode() == type) {
                    taskSessionProvider.create(task);
                }
            }
        });
    }

    @Override
    public void pause(Long id) {
        Task task = getById(id);
        if (Objects.isNull(task)) {
            throw new ServiceException("当前任务不存在");
        }
        LockUtils.sync(TASK_UPDATE_RESULT_SYNC_PREFIX + task.getUuid(), () -> {
            if (!Objects.equals(TaskStatusEnum.RUNNING.getCode(), task.getStatus())) {
                throw new ServiceException("当前任务不在执行中, 不允许暂停");
            }

            String uuid = task.getUuid();
            Node node = nodeService.getById(task.getNodeId());
            if (Objects.isNull(node)) {
                throw new ServiceException("节点不存在");
            }
            String httpEndpoint = node.getHttpEndpoint();
            httpEndpoint += "/simulationPause/?client_id=" + uuid;
            log.info("任务暂停, httpEndpoint:{}", httpEndpoint);
            String resultStr = HttpUtil.get(httpEndpoint, null, 10000);
            log.debug("任务暂停, httpEndpoint:{}, 返回结果:{}", httpEndpoint, resultStr);
            InvokeInfo invokeInfo = dealInvokeResult(resultStr);
            if (SystemErrorType.SYSTEM_ERROR.getCode().equals(invokeInfo.getCode())) {
                throw new ServiceException("任务暂停失败");
            }
        });
    }

    @Override
    public void resume(Long id) {
        Task task = getById(id);
        if (Objects.isNull(task)) {
            throw new ServiceException("当前任务不存在");
        }
        LockUtils.sync(TASK_UPDATE_RESULT_SYNC_PREFIX + task.getUuid(), () -> {
            if (!Objects.equals(TaskStatusEnum.PAUSE.getCode(), task.getStatus())) {
                throw new ServiceException("当前任务不在暂停中, 不允许恢复");
            }

            String uuid = task.getUuid();
            Node node = nodeService.getById(task.getNodeId());
            if (Objects.isNull(node)) {
                throw new ServiceException("节点不存在");
            }
            String httpEndpoint = node.getHttpEndpoint();
            httpEndpoint += "/simulationResume/?client_id=" + uuid;
            log.info("任务恢复, httpEndpoint:{}", httpEndpoint);
            String resultStr = HttpUtil.get(httpEndpoint, null, 10000);
            log.debug("任务恢复, httpEndpoint:{}, 返回结果:{}", httpEndpoint, resultStr);
            InvokeInfo invokeInfo = dealInvokeResult(resultStr);
            if (SystemErrorType.SYSTEM_ERROR.getCode().equals(invokeInfo.getCode())) {
                throw new ServiceException("任务恢复失败");
            }
        });
    }

    @Override
    public void terminate(Long id) {
        Task task = getById(id);
        if (Objects.isNull(task)) {
            throw new ServiceException("当前任务不存在");
        }
        LockUtils.sync(TASK_UPDATE_RESULT_SYNC_PREFIX + task.getUuid(), () -> {
            if (!TaskStatusEnum.availableStatus().contains(task.getStatus())) {
                throw new ServiceException("当前任务不在运行中, 不允许终止");
            }

            String uuid = task.getUuid();
            Node node = nodeService.getById(task.getNodeId());
            if (Objects.isNull(node)) {
                throw new ServiceException("节点不存在");
            }

            Integer type = task.getType();
            String httpEndpoint = node.getHttpEndpoint();
            if (Objects.equals(TaskTypeEnum.WAR_LOCK.getCode(), type)) {
                httpEndpoint += "/simulationTerminate/?client_id=" + uuid;
            } else if (Objects.equals(TaskTypeEnum.SIMULATION.getCode(), type)) {
                httpEndpoint += "/batchSimulation/terminate?taskId=" + uuid;
            } else {
                throw new ServiceException("当前任务不支持终止");
            }

            log.info("任务终止, httpEndpoint:{}", httpEndpoint);
            String resultStr = null;
            if (Objects.equals(TaskTypeEnum.WAR_LOCK.getCode(), type)) {
                resultStr = HttpUtil.post(httpEndpoint, new HashMap<>(), 10000);
            } else if (Objects.equals(TaskTypeEnum.SIMULATION.getCode(), type)) {
                resultStr = HttpUtil.get(httpEndpoint, new HashMap<>(), 10000);
            } else {
                throw new ServiceException("当前任务不支持终止");
            }
            log.debug("任务终止, httpEndpoint:{}, 返回结果:{}", httpEndpoint, resultStr);
            InvokeInfo invokeInfo = null;
            if (Objects.equals(TaskTypeEnum.WAR_LOCK.getCode(), type)) {
                invokeInfo = dealInvokeResult(resultStr);
            } else if (Objects.equals(TaskTypeEnum.SIMULATION.getCode(), type)) {
                invokeInfo = dealInvokeResult(resultStr, 0);
            } else {
                throw new ServiceException("当前任务不支持终止");
            }
            if (SystemErrorType.SYSTEM_ERROR.getCode().equals(invokeInfo.getCode())) {
                throw new ServiceException("任务终止失败");
            }
        });
    }

    @Override
    public void reset(Long id) {
        Task task = getById(id);
        if (Objects.isNull(task)) {
            throw new ServiceException("当前任务不存在");
        }
        LockUtils.sync(TASK_UPDATE_RESULT_SYNC_PREFIX + task.getUuid(), () -> {
            if (!TaskStatusEnum.availableStatus().contains(task.getStatus())) {
                throw new ServiceException("当前任务不在运行中, 不允许重置");
            }

            String uuid = task.getUuid();
            Node node = nodeService.getById(task.getNodeId());
            if (Objects.isNull(node)) {
                throw new ServiceException("节点不存在");
            }

            Integer type = task.getType();
            String httpEndpoint = node.getHttpEndpoint();
            if (Objects.equals(TaskTypeEnum.WAR_LOCK.getCode(), type)) {
                httpEndpoint += "/simulationTerminate/?client_id=" + uuid;
            } else {
                throw new ServiceException("当前任务不支持重置");
            }

            log.info("任务重置, httpEndpoint:{}", httpEndpoint);
            String resultStr = null;
            if (Objects.equals(TaskTypeEnum.WAR_LOCK.getCode(), type)) {
                resultStr = HttpUtil.post(httpEndpoint, new HashMap<>(), 10000);
            } else if (Objects.equals(TaskTypeEnum.SIMULATION.getCode(), type)) {
                resultStr = HttpUtil.get(httpEndpoint, new HashMap<>(), 10000);
            } else {
                throw new ServiceException("当前任务不支持重置");
            }
            log.debug("任务重置, httpEndpoint:{}, 返回结果:{}", httpEndpoint, resultStr);
            InvokeInfo invokeInfo = null;
            if (Objects.equals(TaskTypeEnum.WAR_LOCK.getCode(), type)) {
                invokeInfo = dealInvokeResult(resultStr);
            } else {
                throw new ServiceException("当前任务不支持重置");
            }
            if (SystemErrorType.SYSTEM_ERROR.getCode().equals(invokeInfo.getCode())) {
                throw new ServiceException("任务重置失败");
            }
        });
    }


    @Override
    public void setClockRate(Long id, Double rate) {
        Task task = getById(id);
        if (Objects.isNull(task)) {
            throw new ServiceException("当前任务不存在");
        }
        LockUtils.sync(TASK_UPDATE_RESULT_SYNC_PREFIX + task.getUuid(), () -> {
            if (!TaskStatusEnum.availableStatus().contains(task.getStatus())) {
                throw new ServiceException("当前任务不在运行中, 不允许设置倍率");
            }

            String uuid = task.getUuid();
            Node node = nodeService.getById(task.getNodeId());
            if (Objects.isNull(node)) {
                throw new ServiceException("节点不存在");
            }
            String httpEndpoint = node.getHttpEndpoint();
            httpEndpoint += "/simulationClockRate/?client_id=" + uuid + "&clock_rate=" + rate;
            log.info("任务设置倍率, httpEndpoint:{}", httpEndpoint);
            String resultStr = HttpUtil.get(httpEndpoint, new HashMap<>(), 10000);
            log.debug("任务设置倍率, httpEndpoint:{}, 返回结果:{}", httpEndpoint, resultStr);
            InvokeInfo invokeInfo = dealInvokeResult(resultStr);
            if (SystemErrorType.SYSTEM_ERROR.getCode().equals(invokeInfo.getCode())) {
                throw new ServiceException("任务设置倍率失败");
            }
        });
    }

    @Override
    public void removeHeartBeatTimeoutTask(Long time) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        log.debug("移除心跳超时任务开始，{}", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(time)));
        int pageSize = 100;
        Long lastId = 0L;
        List<Task> tmpList;
        do {
            LambdaQueryWrapper<Task> nodeLambdaQueryWrapper = new LambdaQueryWrapper<Task>()
                    .in(Task::getStatus, TaskStatusEnum.availableStatus())
                    .lt(Task::getExpireTime, time)
                    .gt(Task::getId, lastId)
                    .orderByAsc(Task::getUuid);
            Page<Task> page = page(new Page<>(0, pageSize), nodeLambdaQueryWrapper);
            tmpList = page.getRecords();
            if (CollectionUtil.isNotEmpty(tmpList)) {
                lastId = tmpList.get(tmpList.size() - 1).getId();

                // 将任务的状态置为FAILED
                // 该节点上运行的任务不在这里移除
                tmpList.forEach(tmp -> {
                    LockUtils.sync(TASK_UPDATE_RESULT_SYNC_PREFIX + tmp.getUuid(), () -> {
                        Task byId = getById(tmp.getId());
                        if (Objects.nonNull(byId) && TaskStatusEnum.availableStatus().contains(byId.getStatus()) && byId.getExpireTime() < time) {
                            log.info("移除心跳超时任务ID:{}, 当前服务IP:{}", JSON.toJSONString(byId), inetUtils.findFirstNonLoopbackHostInfo().getIpAddress());
                            byId.setStatus(TaskStatusEnum.FAILED.getCode());
                            byId.setMessage(TASK_HEARTBEAT_TIMEOUT_MESSAGE);
                            byId.setEndTime(new Date());
                            if (TaskTypeEnum.needAutoFillPercent(byId.getType())) {
                                byId.setPercentRate(0d);
                            }
                            byId.setUpdatedTime(null);
                            updateById(byId);
                        }
                    });
                });
            }
        } while (tmpList.size() > 0);
        log.debug("移除心跳超时任务结束，{}", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(time)));
        stopWatch.stop();
        log.debug("移除心跳超时任务耗时{}ms", stopWatch.getTotalTimeMillis());
    }

    @Override
    public void removeProcessTimeoutTask(Long time) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        log.debug("移除执行超时任务开始，{}", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(time)));
        int pageSize = 100;
        long lastId = 0;
        List<Task> tmpList;
        do {
            LambdaQueryWrapper<Task> nodeLambdaQueryWrapper = new LambdaQueryWrapper<Task>()
                    .in(Task::getStatus, TaskStatusEnum.availableStatus())
                    .lt(Task::getStartTime, new Date(time))
                    .gt(Task::getId, lastId)
                    .orderByAsc(Task::getId);
            Page<Task> page = page(new Page<>(0, pageSize), nodeLambdaQueryWrapper);
            tmpList = page.getRecords();
            if (CollectionUtil.isNotEmpty(tmpList)) {
                Optional<Long> max = tmpList.stream().map(Task::getId).max(Long::compare);
                //noinspection OptionalGetWithoutIsPresent
                lastId = max.get();

                List<Long> taskIds = tmpList.stream().map(Task::getId).collect(Collectors.toList());
                // 将任务的状态置为FAILED
                log.info("移除执行超时任务ID:{}, 当前服务IP:{}", JSON.toJSONString(taskIds), inetUtils.findFirstNonLoopbackHostInfo().getIpAddress());
                // 该节点上运行的任务不在这里移除
                tmpList.forEach(tmp -> {
                    tmp.setStatus(TaskStatusEnum.FAILED.getCode());
                    tmp.setMessage(TASK_HEARTBEAT_TIMEOUT_MESSAGE);
                    if (tmp.getType() != TaskTypeEnum.WAR_LOCK.getCode()) {
                        tmp.setPercentRate(0d);
                    }
                    tmp.setUpdatedTime(null);
                });
                updateBatchById(tmpList);
            }
        } while (!tmpList.isEmpty());
        log.debug("移除执行超时任务结束，{}", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(time)));
        stopWatch.stop();
        log.debug("移除执行超时任务耗时{}ms", stopWatch.getTotalTimeMillis());
    }

    @Override
    public void dispatchTask() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        log.debug("分发任务开始，{}", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        int pageSize = 10;
        List<Task> tmpList;
        do {
            // 查询等待执行的任务
            LambdaQueryWrapper<Task> nodeLambdaQueryWrapper = new LambdaQueryWrapper<Task>()
                    .in(Task::getStatus, TaskStatusEnum.WAITING.getCode())
                    .orderByAsc(Task::getId);
            Page<Task> page = page(new Page<>(0, pageSize), nodeLambdaQueryWrapper);
            tmpList = page.getRecords();
            if (CollectionUtil.isNotEmpty(tmpList)) {
                for (Task waitTask : tmpList) {
                    List<Node> availableNodes = nodeService.getAvailableNodes(waitTask.getType());
                    if (CollectionUtil.isEmpty(availableNodes)) {
                        continue;
                    }

                    // 指定节点
                    List<Long> nodeIds = waitTask.getNodeIds();
                    if (CollectionUtil.isNotEmpty(nodeIds)) {
                        availableNodes.removeIf(node -> !nodeIds.contains(node.getId()));
                    }

                    if (CollectionUtil.isEmpty(availableNodes)) {
                        continue;
                    }

                    Node choose = choose(availableNodes);
                    LockUtils.sync(TASK_UPDATE_RESULT_SYNC_PREFIX + waitTask.getUuid(), () -> {
                        Long taskMId = waitTask.getTaskMId();
                        if (Objects.isNull(taskMId)) {
                            return;
                        }
                        TaskM taskM = taskMService.getById(taskMId);
                        if (Objects.isNull(taskM)) {
                            return;
                        }
                        InvokeInfo invokeInfo = dispatchTask(choose, waitTask, taskM);
                        if (SystemErrorType.SYSTEM_SUCCESS.getCode().equals(invokeInfo.getCode())) {
                            // 成功
                            long currentTimeMillis = System.currentTimeMillis();
                            waitTask.setStartTime(new Date(currentTimeMillis));
                            waitTask.setStatus(TaskStatusEnum.RUNNING.getCode());
                            waitTask.setNodeId(choose.getId());
                            waitTask.setExpireTime(currentTimeMillis + HeartBeatTimeoutCheckInit.TIMEOUT);
                            waitTask.setUpdatedTime(null);
                            log.info("分发任务, 任务:{}, 分发给节点:{}, 时间:{}", waitTask.getId(), choose.getId(), new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(waitTask.getExpireTime()));
                            updateById(waitTask);
                        }
                    });
                }
            }
        } while (tmpList.size() > 0);
        stopWatch.stop();
        log.debug("分发任务结束{}, 耗时{}ms", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()), stopWatch.getTotalTimeMillis());
    }

    private Node choose(List<Node> nodes) {
        int size = nodes.size();
        int i = new SecureRandom().nextInt(size);
        return nodes.get(i);
    }

    /**
     * 向node发送一个任务
     *
     * @param node
     * @return
     */
    private InvokeInfo dispatchTask(Node node, Task task, TaskM taskM) {
        String httpEndpoint = node.getHttpEndpoint();
        httpEndpoint += "/batchSimulation/init";

        InvokeInfo invokeInfo = new InvokeInfo();
        Integer type = task.getType();
        if (TaskTypeEnum.SIMULATION.getCode() == type) {
            Map<String, Object> params = new HashMap<>();
            String extra = task.getExtra();
            JSONObject jsonObject = JSON.parseObject(extra);
            params.put("scenarioId", jsonObject.get("scenarioId"));
            params.put("startUpFile", jsonObject.get("startUp"));
            params.put("minioFileId", jsonObject.get("fileId"));
            params.put("variableFileName", jsonObject.get("variableFile"));
            params.put("userId", task.getUserId());
            params.put("taskId", task.getUuid());
            // 增加一个试验批次ID，用于回放文件上传时使用
            params.put("experimentBatchId", taskM.getBatchId());
            try {
                log.debug("分发任务, httpEndpoint:{}, params:{}", httpEndpoint, JSON.toJSONString(params));
                String resultStr = HttpUtil.get(httpEndpoint, params, 10000);
                log.debug("分发任务, httpEndpoint:{}, params:{}, 返回结果:{}", httpEndpoint, JSON.toJSONString(params), resultStr);

                if (StringUtils.isNotBlank(resultStr)) {
                    JSONObject result = JSON.parseObject(resultStr);
                    if (result.getInteger("code").equals(0)) {
                        invokeInfo.setCode(SystemErrorType.SYSTEM_SUCCESS.getCode());
                    } else {
                        log.error("分发任务, 调用分发任务失败, 调用失败, httpEndpoint:{}, params:{}, result:{}", httpEndpoint, JSON.toJSONString(params), resultStr);
                        invokeInfo.setCode(SystemErrorType.SYSTEM_ERROR.getCode());
                    }
                    invokeInfo.setMessage(result.getString("message"));
                } else {
                    log.error("分发任务, 调用分发任务失败, 调用失败, httpEndpoint:{}, params:{}", httpEndpoint, JSON.toJSONString(params));
                    invokeInfo.setCode(SystemErrorType.SYSTEM_ERROR.getCode());
                }
            } catch (Exception e) {
                log.error("分发任务, 调用节点分发任务失败, httpEndpoint:{}, params:{}", httpEndpoint, JSON.toJSONString(params), e);
                Map<String, Object> errorContext = new LinkedHashMap<>();
                errorContext.put("nodeId", node.getId());
                errorContext.put("httpEndpoint", httpEndpoint);
                errorLogService.record(ErrorLogRecord.builder()
                        .level("ERROR")
                        .errorCode(String.valueOf(SystemErrorType.SYSTEM_ERROR.getCode()))
                        .title("任务分发失败")
                        .taskId(task.getUuid())
                        .scenarioId(task.getScenarioId() == null ? null : String.valueOf(task.getScenarioId()))
                        .context(errorContext)
                        .throwable(e)
                        .build());
                invokeInfo.setCode(SystemErrorType.SYSTEM_ERROR.getCode());
                invokeInfo.setMessage(e.getMessage());
            }
        } else {
            invokeInfo.setCode(SystemErrorType.SYSTEM_ERROR.getCode());
            invokeInfo.setMessage("暂不支持");
        }
        return invokeInfo;
    }

    private InvokeInfo dealInvokeResult(String resultStr) {
        return dealInvokeResult(resultStr, 1);
    }

    /**
     * 处理暂停、恢复、终止的接口
     *
     * @param resultStr
     * @return
     */
    private InvokeInfo dealInvokeResult(String resultStr, Integer successCode) {
        InvokeInfo invokeInfo = new InvokeInfo();
        if (StringUtils.isNotBlank(resultStr)) {
            JSONObject result = JSON.parseObject(resultStr);
            if (result.getInteger("code").equals(successCode)) {
                invokeInfo.setCode(SystemErrorType.SYSTEM_SUCCESS.getCode());
            } else {
                invokeInfo.setCode(SystemErrorType.SYSTEM_ERROR.getCode());
            }
            invokeInfo.setMessage(result.getString("message"));
        } else {
            invokeInfo.setCode(SystemErrorType.SYSTEM_ERROR.getCode());
        }
        return invokeInfo;
    }

    @Data
    public static class InvokeInfo {
        private Integer code;
        private String message;
    }

}
