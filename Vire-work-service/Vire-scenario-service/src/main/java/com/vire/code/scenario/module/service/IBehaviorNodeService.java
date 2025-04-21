package com.vire.code.scenario.module.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.module.entity.model.BehaviorNode;
import com.vire.code.scenario.module.entity.model.BehaviorProcessorMap;

import java.util.Map;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/26 17:43
 */
public interface IBehaviorNodeService extends IService<BehaviorNode> {
    Map<String, BehaviorNode> infoMap(Long libraryId);
}
