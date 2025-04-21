package com.vire.code.scenario.module.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.scenario.module.entity.model.RecentAccessParaModule;
import org.apache.ibatis.annotations.Param;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/2 17:23
 */
public interface RecentAccessModuleMapper extends BaseMapper<RecentAccessParaModule> {
    void deleteExtraAccess(@Param("userId") Long userId, @Param("limit") Integer limit);

}
