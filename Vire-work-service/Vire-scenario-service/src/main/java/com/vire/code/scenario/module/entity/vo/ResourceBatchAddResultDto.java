package com.vire.code.scenario.module.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/24 10:26
 */
@Data
public class ResourceBatchAddResultDto {

    private String duplicateMessage;
    private Set<Long> duplicateIds;

    private List<ResourceAddResultInfoVo> addList;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResourceAddResultInfoVo {
        /**
         * 资源ID
         */
        private Long id;

        /**
         * 文件ID
         */
        private Long fileId;
    }

}
