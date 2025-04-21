package com.vire.code.scenario.module.entity.dto;

import lombok.Data;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/24 16:03
 */
@Data
public class ModelLibraryInfo extends SimpleComponentInfo {
    private List<PlatformInfo> platformTypes;
}
