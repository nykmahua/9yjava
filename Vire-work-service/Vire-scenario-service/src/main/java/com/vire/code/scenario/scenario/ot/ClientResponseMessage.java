package com.vire.code.scenario.scenario.ot;

import lombok.Data;

/**
 * 返回值客户端的消息体
 * @author luohuanran@vire.cn
 * @date 2025/2/14 15:21
 */
@Data
public class ClientResponseMessage {
    /**
     * 标识一个客户端
     */
    private String userId;
    private TextOperation operation;
}
