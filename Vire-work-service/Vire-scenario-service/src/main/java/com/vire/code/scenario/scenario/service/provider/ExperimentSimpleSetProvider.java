package com.vire.code.scenario.scenario.service.provider;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.scenario.scenario.entity.model.ExperimentSimpleSet;
import com.vire.code.scenario.scenario.mapper.ExperimentSimpleSetMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/5 16:44
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class ExperimentSimpleSetProvider extends ServiceImpl<ExperimentSimpleSetMapper, ExperimentSimpleSet> {
    /**
     * 分页获取数据集参数
     */
    public List<Map<String, Object>> getExperimentSimpleSetDataList(Long simpleSetId, Long pageNo, Long size) {
        List<String> stringList = getBaseMapper().getExperimentSimpleSetDataList(simpleSetId, size, (Math.max(pageNo - 1, 0)) * size);
        ArrayList<Map<String, Object>> mapList = new ArrayList<>(stringList.size());
        for (int i = 0; i < stringList.size(); i++) {
            Map<String, Object> map = JacksonUtil.readMapValue(stringList.get(i));
            map.put("__index__", i);
            mapList.add(map);
        }
        return mapList;
    }
}
