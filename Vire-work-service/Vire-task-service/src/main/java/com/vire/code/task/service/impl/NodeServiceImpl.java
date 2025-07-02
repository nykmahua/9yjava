package com.vire.code.task.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.StopWatch;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.entity.form.NodeHeartBeatForm;
import com.vire.code.base.enums.TaskStatusEnum;
import com.vire.code.base.enums.TaskTypeEnum;
import com.vire.code.base.utils.LockUtils;
import com.vire.code.task.entity.model.Node;
import com.vire.code.task.entity.model.Task;
import com.vire.code.task.enums.NodeStatusEnum;
import com.vire.code.task.mapper.NodeMapper;
import com.vire.code.task.service.INodeService;
import com.vire.code.task.service.ITaskService;
import com.vire.code.task.utils.TaskExtraUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.vire.code.task.service.impl.TaskServiceImpl.TASK_UPDATE_RESULT_SYNC_PREFIX;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 10:51
 */
@Service
@Slf4j
public class NodeServiceImpl extends ServiceImpl<NodeMapper, Node> implements INodeService {

    // 20 s
    public static final int EXPIRE_TIME = 20 * 1000;

    @Autowired
    private ITaskService taskService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void heartbeat(NodeHeartBeatForm heartBeatForm) {
        log.info("心跳请求, 信息:{}", JSON.toJSONString(heartBeatForm));
        String nodeUid = heartBeatForm.getId();
        Node oldNode = getOne(new LambdaQueryWrapper<Node>().eq(Node::getUid, nodeUid));
        if (Objects.isNull(oldNode)) {
            Node node = new Node();
            BeanUtils.copyProperties(heartBeatForm, node);

            node.setUid(nodeUid);
            // 随便取的名称
            node.setName(UUID.fastUUID().toString(true));
            Integer type = heartBeatForm.getType();
            if (Objects.isNull(type)) {
                // 当type无值时, 默认为执行大样本试验仿真任务的节点
                node.setType(TaskTypeEnum.SIMULATION.getCode());
            } else {
                node.setType(type);
            }

            node.setExpireTime(System.currentTimeMillis() + EXPIRE_TIME);
            node.setCreatedBy(0L);
            save(node);
        } else {
            Node node = new Node();
            BeanUtils.copyProperties(heartBeatForm, node);
            node.setId(oldNode.getId());
            node.setExpireTime(System.currentTimeMillis() + EXPIRE_TIME);
            updateById(node);
        }

        List<NodeHeartBeatForm.TaskHeartBeatInfo> taskInfos = heartBeatForm.getTaskInfos();
        if (CollectionUtil.isNotEmpty(taskInfos)) {
            List<String> uids = taskInfos.stream().map(NodeHeartBeatForm.TaskHeartBeatInfo::getId)
                    .collect(Collectors.toList());
            if (CollectionUtil.isEmpty(uids)) {
                return;
            }
            for (NodeHeartBeatForm.TaskHeartBeatInfo taskInfo : taskInfos) {
                String taskUid = taskInfo.getId();
                LockUtils.sync(TASK_UPDATE_RESULT_SYNC_PREFIX + taskUid, () -> {
                    LambdaQueryWrapper<Task> query = new LambdaQueryWrapper<Task>()
                            .select(Task::getStatus, Task::getId, Task::getExtra)
                            .eq(Task::getUuid, taskUid);
                    Task one = taskService.getOne(query);
                    if (one == null || !TaskStatusEnum.availableStatus().contains(one.getStatus())) {
                        return;
                    }

                    Task task = new Task();
                    BeanUtils.copyProperties(taskInfo, task);
                    task.setPercentRate(taskInfo.getPercent());
                    task.setExpireTime(System.currentTimeMillis() + EXPIRE_TIME);
                    task.setId(one.getId());
                    task.setScenarioId(taskInfo.getScenarioId());
                    task.setExtra(TaskExtraUtil.updateExtra(taskInfo, one.getExtra()));
                    taskService.updateById(task);
                    log.debug("心跳请求, 更新任务信息, {}", JSON.toJSONString(task));
                    // 心跳请求不新增任务
                });
            }
        }

    }

    @Override
    public void removeTimeoutNode(Long time) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        log.debug("移除心跳超时的节点开始，{}", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(time)));
        int pageSize = 100;
        long lastId = 0;
        List<Node> tmpList;
        do {
            LambdaQueryWrapper<Node> nodeLambdaQueryWrapper = new LambdaQueryWrapper<Node>()
                    .in(Node::getStatus, NodeStatusEnum.commonStatus())
                    .lt(Node::getExpireTime, time)
                    .gt(Node::getId, lastId)
                    .orderByAsc(Node::getId);
            Page<Node> page = page(new Page<>(0, pageSize), nodeLambdaQueryWrapper);
            tmpList = page.getRecords();
            if (CollectionUtil.isNotEmpty(tmpList)) {
                Optional<Long> max = tmpList.stream().map(Node::getId).max(Long::compare);
                //noinspection OptionalGetWithoutIsPresent
                lastId = max.get();

                List<Long> nodeIds = tmpList.stream().map(Node::getId).collect(Collectors.toList());
                // 将节点的状态置为CLOSE
                log.info("移除的过期节点ID:{}", JSON.toJSONString(nodeIds));
                // 该节点上运行的任务不在这里移除
                tmpList.forEach(tmp -> {
                    tmp.setStatus(NodeStatusEnum.CLOSE.getCode());
                    tmp.setUpdatedTime(null);
                });
                updateBatchById(tmpList);
            }
        } while (tmpList.size() > 0);
        log.debug("移除心跳超时的节点开始，{}", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(time)));
        stopWatch.stop();
        log.debug("移除心跳超时的节点耗时{}ms", stopWatch.getTotalTimeMillis());
    }

    /**
     * 获取可执行指定类型任务的节点
     */
    @Override
    public List<Node> getAvailableNodes(Integer type) {
        LambdaQueryWrapper<Node> in = new LambdaQueryWrapper<Node>()
                .in(Node::getStatus, NodeStatusEnum.canExeStatus())
                .eq(Node::getType, type);
        return list(in);
    }
}
