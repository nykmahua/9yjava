package com.vire.code.scenario.module.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.scenario.module.entity.model.ParaModuleJson;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/7 10:58
 */

public interface ParaModuleJsonMapper extends BaseMapper<ParaModuleJson> {

    void updateId(@Param("oldId") Long oldId,
                  @Param("newId") Long newId,
                  @Param("updatedBy") Long userId,
                  @Param("updatedTime") Date updateTime);

    String selectByComponentName(@Param("libraryId") Long libraryId,
                                 @Param("componentName") String componentName,
                                 @Param("componentType") String componentType);

    List<Long> selectAllByLibraryId(@Param("libraryId") Long libraryId);

    List<Long> selectAllModelsByLibraryId(@Param("libraryId") Long libraryId);

}
