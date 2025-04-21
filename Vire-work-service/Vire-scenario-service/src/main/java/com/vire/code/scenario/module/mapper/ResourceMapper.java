package com.vire.code.scenario.module.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.scenario.module.entity.form.ParaModuleListForm;
import com.vire.code.scenario.module.entity.form.ResourceSearchForm;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.model.Resource;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 18:58
 */
public interface ResourceMapper extends BaseMapper<Resource> {

    Page<Resource> searchByPage(IPage<Resource> page, @Param("form") ResourceSearchForm category);
}
