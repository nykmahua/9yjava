package com.vire.code.scenario.scenario.ot;

import lombok.Data;

import javax.websocket.Session;

/**
 * @author luohuanran@vire.cn
 * @date 2025/2/14 13:45
 */
@Data
public class ClientInfo {
    private String userId;
    private Session session;
}
