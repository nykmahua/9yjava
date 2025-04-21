package com.vire.code.task.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.task.entity.model.Task;
import lombok.Data;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 10:49
 */
public interface TaskMapper extends BaseMapper<Task> {
    default Map<Long, Integer> countTask(List<Long> taskMIds) {
        List<CountTaskEntity> countTaskEntities = countTaskInner(taskMIds);
        return countTaskEntities.stream().collect(Collectors.toMap(CountTaskEntity::getId, CountTaskEntity::getCount, (a1, a2) -> a2));
    }

    List<CountTaskEntity> countTaskInner(@Param("ids") List<Long> taskMIds);
}

@Data
class CountTaskEntity {
    private Long id;
    private Integer count;
}
