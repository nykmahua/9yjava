package com.vire.code.scenario.module.entity.dto;

import lombok.Data;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2025/1/6 15:49
 */
@Data
public class ModelLibraryDto {

    private List<SimpleModelInfo> platformTypes;

    private List<SimpleModelInfo> componentTypes;
}
