package com.vire.code.scenario.module.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.scenario.module.entity.model.*;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/8/28 18:23
 */
public interface ModelLibraryMapper  extends BaseMapper<ModelLibrary> {

    ModelLibrary findLibrary(@Param("uniqueId") String libraryUniqueId);

    List<ParaModule> findModel(@Param("libraryUniqueId") String libraryUniqueId);

    List<ParaModuleJson> findModelJson(@Param("libraryUniqueId") String libraryUniqueId);

    List<BehaviorProcessorMap> findBehaviorProcessorMap(@Param("libraryUniqueId") String libraryUniqueId);

    List<BehaviorNode> findBehaviorNode(@Param("libraryUniqueId") String libraryUniqueId);

    List<ModelCategoryForm> findModelCategoryForm(@Param("libraryUniqueId") String libraryUniqueId);

    List<ModelLiteratureMap> findModelLiteratureMap(@Param("libraryUniqueId") String libraryUniqueId);

}
