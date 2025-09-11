package com.vire.code.scenario.scenario.service.provider;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.scenario.scenario.entity.model.ExperimentSimpleSet;
import com.vire.code.scenario.scenario.entity.model.ReplayRecord;
import com.vire.code.scenario.scenario.mapper.ExperimentSimpleSetMapper;
import com.vire.code.scenario.scenario.mapper.ReplayRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/5 16:44
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class ExperimentSimpleSetProvider extends ServiceImpl<ExperimentSimpleSetMapper, ExperimentSimpleSet> {

    @Autowired
    private ReplayRecordMapper replayRecordMapper;

    /**
     * 分页获取数据集参数
     */
    public List<Map<String, Object>> getExperimentSimpleSetDataList(Long simpleSetId, Long pageNo, Long size) {
        List<String> stringList = getBaseMapper().getExperimentSimpleSetDataList(simpleSetId, size, (Math.max(pageNo - 1, 0)) * size);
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
            map.put("__index__", i);
            mapList.add(map);
        }
        return mapList;
    }
}
