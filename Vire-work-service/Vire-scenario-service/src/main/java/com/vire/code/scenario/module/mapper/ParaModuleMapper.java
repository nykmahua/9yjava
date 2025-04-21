package com.vire.code.scenario.module.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.scenario.module.entity.form.ParaModuleListForm;
import com.vire.code.scenario.module.entity.model.BehaviorProcessorMap;
import com.vire.code.scenario.module.entity.model.ParaModule;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author
 * @create 2021-10-09 09:30:08
 * @describe 参数模型信息mapper类
 */
public interface ParaModuleMapper extends BaseMapper<ParaModule> {

    List<ParaModule> selectSimpleList(@Param("side") String side, @Param("libraryId") Long libraryId);

    /**
     *
     * @param page
     * @param category
     * @return
     */
    Page<ParaModule> searchByPage(IPage<ParaModule> page, @Param("form") ParaModuleListForm category);

    Page<BehaviorProcessorMap> searchBehaviorMapByPage(IPage<BehaviorProcessorMap> page, @Param("form") ParaModuleListForm category);


}
