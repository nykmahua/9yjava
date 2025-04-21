package com.vire.code.scenario.module.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/25 17:59
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ComponentLinkInfo {

    /**
     * 接收
     */
    private String reciver;

    /**
     * 发送
     */
    private String trans;
}
