package com.vire.code.scenario.common.core.type.service;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.constants.RecycleEnum;
import com.vire.code.base.utils.LambdaQueryWrapperUtil;
import com.vire.code.scenario.scenario.entity.model.ReplayRecord;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import com.vire.code.base.feign.InnerUserFeign;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author luohuanran@vire.cn
 * @date 2024/10/10 17:46
 */
@Component
public class ReplayFileRecycleTypeService extends AbstractRecycleTypeService {

    @Autowired
    private InnerUserFeign userFeign;

    @Autowired
    private IReplayRecordService replayRecordService;

    private static final int TYPE = RecycleEnum.REPLAY_FILE_LOG.getCode();

    @Override
    public int getType() {
        return TYPE;
    }

    @Override
    public Map<Long, String> searchSourceName(String keyword) {
        LambdaQueryWrapper<ReplayRecord> queryWrapper = new LambdaQueryWrapper<ReplayRecord>()
                .select(ReplayRecord::getId, ReplayRecord::getName)
                .eq(ReplayRecord::getIsDelete, CommonConstants.TRUE);
        LambdaQueryWrapperUtil.likeIgnoreCase(queryWrapper,"name",keyword);
        return replayRecordService.list(queryWrapper).stream()
                .collect(Collectors.toMap(ReplayRecord::getId, ReplayRecord::getName, (a1, a2) -> a2));
    }

    @Override
    public Map<Long, String> getSourceName(List<Long> sourceIdList) {
        if (CollectionUtil.isEmpty(sourceIdList)) {
            return Collections.emptyMap();
        }
        LambdaQueryWrapper<ReplayRecord> queryWrapper = new LambdaQueryWrapper<ReplayRecord>()
                .select(ReplayRecord::getId, ReplayRecord::getName)
                .eq(ReplayRecord::getIsDelete, CommonConstants.TRUE)
                .in(ReplayRecord::getId, sourceIdList);
        return replayRecordService.list(queryWrapper).stream()
                .collect(Collectors.toMap(ReplayRecord::getId, ReplayRecord::getName, (a1, a2) -> a2));
    }

    @Override
    public void clear(Long sourceId) {
        replayRecordService.clear(sourceId);
    }

    @Override
    public void recover(Long sourceId) {
        replayRecordService.recover(sourceId);
    }

    @Override
    public InnerUserFeign getUserFeign() {
        return userFeign;
    }
}
