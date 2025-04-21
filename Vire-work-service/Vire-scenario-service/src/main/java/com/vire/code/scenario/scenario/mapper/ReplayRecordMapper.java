package com.vire.code.scenario.scenario.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.scenario.scenario.entity.dto.ReplayRecordSourceDto;
import com.vire.code.scenario.scenario.entity.form.ReplayRecordSearchForm;
import com.vire.code.scenario.scenario.entity.model.ReplayRecord;
import lombok.Data;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 9:16
 */
public interface ReplayRecordMapper extends BaseMapper<ReplayRecord> {

    /**
     * 查询包含回放文件的场景列表， 根据名称正序
     *
     * @param page
     * @return
     */
    Page<ReplayRecordSourceDto> searchSourceByPage(IPage<ReplayRecordSourceDto> page);

    Page<ReplayRecord> searchByPage(IPage<ReplayRecord> page, @Param("form") ReplayRecordSearchForm category);

    default Map<String, Integer> countReplayFile(List<String> ids) {
        List<CountTaskEntity> countTaskEntities = countReplayFileInner(ids);
        return countTaskEntities.stream().collect(Collectors.toMap(CountTaskEntity::getId, CountTaskEntity::getCount, (a1, a2) -> a2));
    }

    List<CountTaskEntity> countReplayFileInner(@Param("ids") List<String> ids);
}

@Data
class CountTaskEntity {
    private String id;
    private Integer count;
}
