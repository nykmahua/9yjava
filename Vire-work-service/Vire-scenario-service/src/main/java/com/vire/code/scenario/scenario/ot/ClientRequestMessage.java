package com.vire.code.scenario.scenario.ot;

import lombok.Data;

/**
 * 客户端请求的消息体
 * @author luohuanran@vire.cn
 * @date 2025/2/14 15:22
 */
@Data
public class ClientRequestMessage extends ClientResponseMessage {
    private Integer revision;
}
