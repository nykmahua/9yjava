package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/17 10:07
 */
@Data
@ApiModel(value = "模型库版本历史")
public class ModelLibraryVersionVo {

    private Long id;

    private String name;

    private String createdName;

}
