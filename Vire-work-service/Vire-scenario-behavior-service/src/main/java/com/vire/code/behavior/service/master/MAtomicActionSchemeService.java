package com.vire.code.behavior.service.master;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.behavior.entity.model.model.MAtomicActionSchemeDo;
import com.vire.code.behavior.entity.resp.KVPair;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 原子行为树方案表
 *
 * @author vire
 * @email vire
 * @date 2024-12-05 16:43:42
 */
public interface MAtomicActionSchemeService extends IService<MAtomicActionSchemeDo> {

    void deleteActionScheme(Long id);

    void removeInfo(List<Long> asList);

    /**
     * 根据行为 ID 查询行为树
     * @param behaviorIdList 行为 ID
     * @return
     */
    Map<Long, MAtomicActionSchemeDo> selectMapByBehaviorIdList(List<Long> behaviorIdList);

    /**
     * 校验是否存在
     * @param id ID
     */
    MAtomicActionSchemeDo validateExist(Long id);

    /**
     * 修改方案表
     * @param id 行为 ID
     * @param name 行为名称
     * @return 方案实体
     */
    MAtomicActionSchemeDo update(Long id, String name);
}

