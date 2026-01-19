package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.model.PlatComponentInternalLink;
import com.vire.code.scenario.module.entity.model.PlatComponentInternalLinkAddForm;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 组件内部总线表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-19 17:29:21
 */
public interface IPlatComponentInternalLinkService extends IService<PlatComponentInternalLink> {

    /**
     * 保存内部总线数据
     * @param platComponentInternalLinkAddForm 内部总线数据
     */
    void create(PlatComponentInternalLinkAddForm platComponentInternalLinkAddForm);

    /**
     * 删除内部总线数据
     * @param platComponentInternalLinkAddForm 内部总线数据
     */
    void delete(PlatComponentInternalLinkAddForm platComponentInternalLinkAddForm);

    /**
     * 根据平台类型查询内部总线数据
     * @param platTypeId 平台类型 ID
     * @return 内部总线数据
     */
    Map<Long, List<PlatComponentInternalLink>> selectMapByPlatTypeId(List<Long> platTypeId);

    /**
     * 根据平台类型 ID 查询内部总线数据
     * @param platTypeId 平台类型 ID
     * @return 内部总线数据
     */
    List<PlatComponentInternalLink> selectListByPlatTypeId(Long platTypeId);

    /**
     * 根据平台类型 ID 与 组件 ID 集合查询组件内链数据
     * @param platTypeId 平台类型 ID
     * @param componentIdList 组件 ID 集合
     * @return 内链数据
     */
    Map<Long, List<String>> selectMapByPlatTypeIdAndComponentId(Long platTypeId, List<Long> componentIdList);
}