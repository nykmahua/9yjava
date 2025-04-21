package com.vire.code.scenario.module.entity.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/24 15:53
 */
@Data
public class PlatformInfo extends ComponentInfo {

    /**
     * 组件信息
     */
    private Map<String, List<ComponentInfo>> component;

    /**
     * 平台的本地缓存目录
     */
    private String localPath;
}
