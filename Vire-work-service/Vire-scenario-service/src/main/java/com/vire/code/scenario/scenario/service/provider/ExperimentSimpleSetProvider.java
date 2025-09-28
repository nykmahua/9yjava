package com.vire.code.scenario.scenario.service.provider;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.entity.form.TaskMessageForm;
import com.vire.code.base.feign.TaskFeignClient;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.model.ExperimentSimpleSet;
import com.vire.code.scenario.scenario.entity.model.ReplayRecord;
import com.vire.code.scenario.scenario.mapper.ExperimentSimpleSetMapper;
import com.vire.code.scenario.scenario.mapper.ReplayRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/5 16:44
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class ExperimentSimpleSetProvider extends ServiceImpl<ExperimentSimpleSetMapper, ExperimentSimpleSet> {

    @Autowired
    private ReplayRecordMapper replayRecordMapper;
    @Autowired
    private TaskFeignClient taskFeignClient;

    /**
     * 分页获取数据集参数
     */
    public List<Map<String, Object>> getExperimentSimpleSetDataList(Long simpleSetId, Long pageNo, Long size) {
        List<String> stringList = getBaseMapper().getExperimentSimpleSetDataList(simpleSetId, size, (Math.max(pageNo - 1, 0)) * size);
        ArrayList<Map<String, Object>> mapList = new ArrayList<>(stringList.size());
        for (int i = 0; i < stringList.size(); i++) {
            Map<String, Object> map = JacksonUtil.readMapValue(stringList.get(i));
//            if (map.containsKey("replayRecordId")) {
//                Integer replayRecordId = (Integer) map.get("replayRecordId");
//                ReplayRecord replayRecord = replayRecordMapper.selectOne(new LambdaQueryWrapper<ReplayRecord>().eq(ReplayRecord::getId, replayRecordId));
//                if (Objects.nonNull(replayRecord)) {
//                    map.put("actionTime", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(replayRecord.getCreatedTime()));
//                    map.put("name", replayRecord.getName());
//                }
//            }
//            Result<List<TaskMessageForm>> taskMessageResult = taskFeignClient.getTaskMDataBySimpleSetId(simpleSetId);
//            List<TaskMessageForm> messageFormList = taskMessageResult.getData();
//            if (!CollectionUtils.isEmpty(messageFormList)) {
//                for (TaskMessageForm taskMessageForm : messageFormList) {
//                    if (i == taskMessageForm.getIndex()) {
//                        map.put("status", taskMessageForm.getStatus());
//                        map.put("message", taskMessageForm.getMessage());
//                    }
//                }
//            }
            map.put("__index__", i);
            mapList.add(map);
        }
        return mapList;
    }

    public List<Map<String, Object>> getExperimentSimpleSetDataListNew(Long simpleSetId) {
        List<String> stringList = getBaseMapper().getExperimentSimpleSetDataListNew(simpleSetId);
        ArrayList<Map<String, Object>> mapList = new ArrayList<>(stringList.size());
        for (int i = 0; i < stringList.size(); i++) {
            Map<String, Object> map = JacksonUtil.readMapValue(stringList.get(i));
            if (map.containsKey("replayRecordId")) {
                Integer replayRecordId = (Integer) map.get("replayRecordId");
                ReplayRecord replayRecord = replayRecordMapper.selectOne(new LambdaQueryWrapper<ReplayRecord>().eq(ReplayRecord::getId, replayRecordId));
                if (Objects.nonNull(replayRecord)) {
                    map.put("actionTime", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(replayRecord.getCreatedTime()));
                    map.put("name", replayRecord.getName());
                }
            }
            Result<List<TaskMessageForm>> taskMessageResult = taskFeignClient.getTaskMDataBySimpleSetId(simpleSetId);
            List<TaskMessageForm> messageFormList = taskMessageResult.getData();
            if (!CollectionUtils.isEmpty(messageFormList)) {
                for (TaskMessageForm taskMessageForm : messageFormList) {
                    if (i == taskMessageForm.getIndex()) {
                        map.put("status", taskMessageForm.getStatus());
                        //map.put("message", taskMessageForm.getMessage());
                    }
                }
            }
            map.put("__index__", i);
            mapList.add(map);
        }
        return mapList;
    }
}
