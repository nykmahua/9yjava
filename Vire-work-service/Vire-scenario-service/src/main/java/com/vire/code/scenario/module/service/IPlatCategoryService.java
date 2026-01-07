package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.form.PlatCategoryCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatCategoryModifyRequest;
import com.vire.code.scenario.module.entity.model.PlatCategory;
import com.vire.code.scenario.module.entity.vo.PlatCategoryTreeVo;

import java.util.List;
import java.util.Map;

public interface IPlatCategoryService extends IService<PlatCategory> {

    List<PlatCategoryTreeVo> getTree();

    long create(PlatCategoryCreateRequest request);

    void modify(long id, PlatCategoryModifyRequest request);

    void remove(long id);

    /**
     * 查询分类 Map
     * @param categoryIdList 分类 ID 集合
     * @return 分类 Map
     */
    Map<Long, PlatCategory> selectMapByIds(List<Long> categoryIdList);
}
