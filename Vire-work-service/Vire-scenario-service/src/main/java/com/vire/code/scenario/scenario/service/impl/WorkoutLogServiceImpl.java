package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.feign.entity.form.EvaluationReplayImportRequest;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.base.utils.PageConvertUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.form.WorkoutLogDeleteRequest;
import com.vire.code.scenario.scenario.entity.form.WorkoutLogEditRequest;
import com.vire.code.scenario.scenario.entity.form.WorkoutLogSaveRequest;
import com.vire.code.scenario.scenario.entity.form.WorkoutLogSearchRequest;
import com.vire.code.scenario.scenario.entity.model.Group;
import com.vire.code.scenario.scenario.entity.model.ReplayRecord;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.entity.model.WorkoutLog;
import com.vire.code.scenario.scenario.entity.vo.WorkoutLogInfoVO;
import com.vire.code.scenario.scenario.entity.vo.WorkoutLogVO;
import com.vire.code.scenario.scenario.mapper.WorkoutLogMapper;
import com.vire.code.scenario.scenario.service.IGroupService;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import com.vire.code.scenario.scenario.service.IScenarioService;
import com.vire.code.scenario.scenario.service.IWorkoutLogService;
import com.vire.code.utils.BaseUtils;
import dm.jdbc.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.UUID;

/**
 * <p>
 * 训练记录服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-07-18 15:57:59
 */
@Service
public class WorkoutLogServiceImpl extends ServiceImpl<WorkoutLogMapper, WorkoutLog> implements IWorkoutLogService {

    private static final int REPLAY_NAME_MAX_LENGTH = 100;

    @Autowired
    private InnerUserFeign userFeign;

    @Autowired
    private IReplayRecordService replayRecordService;

    @Autowired
    private IScenarioService scenarioService;

    @Autowired
    private IGroupService groupService;


    private SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    @Override
    public Page<WorkoutLogVO> selectPage(Page<WorkoutLog> page,WorkoutLogSearchRequest searchRequest) {
        LambdaQueryWrapper<WorkoutLog> queryWrapper = Wrappers.<WorkoutLog>lambdaQuery();
        Page<WorkoutLog> workoutLogPage = page(page,queryWrapper);
        return PageConvertUtil.convert(workoutLogPage,WorkoutLogVO.class);
    }

    @Override
    public List<WorkoutLogVO> list(WorkoutLogSearchRequest searchRequest) {

        // 根据想定id查询回访信息
        List<ReplayRecord> list = replayRecordService.list(new QueryWrapper<ReplayRecord>().lambda().eq(BaseUtils.isNotEmpty(searchRequest.getScenarioId()), ReplayRecord::getSourceId, searchRequest.getScenarioId()));

        if(list == null || list.isEmpty() ){
            return new ArrayList<>();
        }
        // 根据 回放唯一标识查询数据
        List<String> uniqueIds = list.stream().map(ele -> StringUtil.isNotEmpty(ele.getUniqueId())?ele.getUniqueId():"").collect(Collectors.toList());
        // 提取想定id
        List<Long> scenarioIds = list.stream().map(ReplayRecord::getSourceId).collect(Collectors.toList());

        List<Scenario> scenarioList = scenarioService.list(new QueryWrapper<Scenario>().lambda().in(Scenario::getId, scenarioIds));

        // 查询所有分组信息
        List<Group> groupList = groupService.list();
        Map<Long, String> groupIdAndNameMap = groupList.stream().collect(Collectors.toMap(Group::getId, Group::getName));
        // 定义map集合
        Map<Long, Long> scenarioIdAndGroupIdMap = scenarioList.stream().collect(Collectors.toMap(Scenario::getId, Scenario::getGroupId));

        // 回放信息查询数据
        Map<String, ReplayRecord> replayInfoMap = list.stream().filter(ele -> StringUtil.isNotEmpty(ele.getUniqueId())).collect(Collectors.toMap(ReplayRecord::getUniqueId,ele -> ele));
        // 查询操作人员信息
        List<WorkoutLog> workoutLogList = this.list(new QueryWrapper<WorkoutLog>().lambda().in(WorkoutLog::getUniqueId, uniqueIds));
        List<WorkoutLogVO> resList = BeanUtil.copyToList(workoutLogList, WorkoutLogVO.class);

        // 循环处理数据
        resList.stream().forEach( item ->{
            String uniqueId = item.getUniqueId();

            ReplayRecord replayRecord = replayInfoMap.get(uniqueId);

            if(replayRecord != null){
                // 获取想定id
                Long groupId = scenarioIdAndGroupIdMap.get(replayRecord.getSourceId());
                String groupName = groupIdAndNameMap.get(groupId);
                item.setGroupName(groupName);

                // 设置名称
                item.setName(replayRecord.getName());
                item.setActionTime(format.format(replayRecord.getCreatedTime()));

                LocalDateTime endTime = replayRecord.getCreatedTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
                long abs = Math.abs(Duration.between(endTime, item.getRunnerTime()).getSeconds());
                item.setRunnerNumber(abs);
                item.setRecordId(replayRecord.getId());
            }

        });
//
//        LambdaQueryWrapper<WorkoutLog> queryWrapper = Wrappers.<WorkoutLog>lambdaQuery();
//        List<WorkoutLog> workoutLogList = list(queryWrapper);
//        List<WorkoutLogVO> resList = BeanUtil.copyToList(workoutLogList, WorkoutLogVO.class);
//
//        // 根据id查询回访数据
////        resList.stream()

        return resList;
    }

    @Override
    public WorkoutLogInfoVO getInfo(Long id) {
        WorkoutLog workoutLog = validateExist(id);
        return BeanUtil.toBean(workoutLog,WorkoutLogInfoVO.class);
    }

    @Override
    public Long create(WorkoutLogSaveRequest request) {
        WorkoutLog workoutLog = BeanUtil.toBean(request,WorkoutLog.class);
        // 获取用户id
        Long userId = LoginUtil.currentUserId();
        // 对用户id进行判断
        if(userId != null && userId != 0){
            // 获取用户名称
            Map<Long, String> data = userFeign.userNameMap(Arrays.asList(userId)).getData();
            workoutLog.setTeacher(data.get(userId));
        }

        save(workoutLog);
        return workoutLog.getId();
    }

    @Override
    public void update(WorkoutLogEditRequest request) {
        validateExist(request.getId());
        WorkoutLog workoutLog = BeanUtil.toBean(request,WorkoutLog.class);
        updateById(workoutLog);
    }

    private void validateNameExist(String name,Long id) {
        LambdaQueryWrapper<WorkoutLog> queryWrapper = Wrappers.lambdaQuery(WorkoutLog.class);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("训练记录名称已存在");
        }
    }

    private WorkoutLog validateExist(Long id) {
        WorkoutLog workoutLog = getById(id);
        if (ObjectUtil.isNull(workoutLog)) {
            throw new ServiceException("训练记录不存在");
        }
        return workoutLog;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        WorkoutLog byId = this.getById(id);

        replayRecordService.remove(new QueryWrapper<ReplayRecord>().lambda().eq(ReplayRecord::getUniqueId,byId.getUniqueId()));
        removeById(id);
    }

    @Override
    public void deleteBatch(WorkoutLogDeleteRequest request) {
        List<Long> idList = request.getIdList();
        removeByIds(idList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long importEvaluationReplay(EvaluationReplayImportRequest request, Long userId) {
        if (request == null || request.getReplayRecord() == null) {
            throw new ServiceException("导入包中缺少回放记录信息");
        }

        com.vire.code.base.feign.entity.model.ReplayRecord sourceReplay = request.getReplayRecord();
        Long sourceId = sourceReplay.getSourceId();
        Scenario scenario = sourceId == null ? null : scenarioService.getById(sourceId);
        if (scenario == null || !Integer.valueOf(0).equals(scenario.getIsDelete())) {
            throw new ServiceException("导入的训练评估关联场景不存在，当前导入不会自动创建新场景");
        }
        ReplayRecord replayRecord = BeanUtil.copyProperties(sourceReplay, ReplayRecord.class);
        String uniqueId = UUID.randomUUID().toString().replace("-", "");
        replayRecord.setId(null);
        replayRecord.setSourceId(sourceId);
        replayRecord.setName(buildImportedReplayName(sourceReplay.getName(), uniqueId));
        replayRecord.setGroupId(null);
        replayRecord.setExperimentBatchId(null);
        replayRecord.setLocalOutputDir(null);
        replayRecord.setUniqueId(uniqueId);
        replayRecord.setUserId(userId);
        replayRecord.setCreatedBy(userId);
        replayRecord.setUpdatedBy(userId);
        replayRecord.setIsDelete(0);
        replayRecord.setIsCommon(0);
        replayRecord.setState(1);
        replayRecordService.save(replayRecord);

        if (request.getWorkoutLog() != null) {
            WorkoutLog workoutLog = BeanUtil.copyProperties(request.getWorkoutLog(), WorkoutLog.class);
            workoutLog.setId(null);
            workoutLog.setAssessmentId(null);
            workoutLog.setUniqueId(uniqueId);
            save(workoutLog);
        }
        return replayRecord.getId();
    }

    private String buildImportedReplayName(String sourceName, String uniqueId) {
        String baseName = sourceName == null || sourceName.trim().isEmpty() ? "训练评估回放" : sourceName.trim();
        String suffix = "_导入_" + uniqueId.substring(0, 8);
        int baseNameMaxLength = REPLAY_NAME_MAX_LENGTH - suffix.length();
        if (baseName.length() > baseNameMaxLength) {
            baseName = baseName.substring(0, baseNameMaxLength);
        }
        return baseName + suffix;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteEvaluationReplay(Long replayId) {
        ReplayRecord replayRecord = replayRecordService.getById(replayId);
        if (replayRecord == null) {
            return;
        }
        remove(new QueryWrapper<WorkoutLog>().lambda()
                .eq(WorkoutLog::getUniqueId, replayRecord.getUniqueId()));
        replayRecordService.removeById(replayId);
    }

}
