package com.vire.code.scenario.core.enums;

import com.vire.code.exception.ServiceException;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 网络类型枚举
 */

@Getter
@AllArgsConstructor
public enum NetworkTypeEnum {

    WSF_COMM_NETWORK_STAR("星型网络模型","WSF_COMM_NETWORK_STAR"),
    WSF_COMM_NETWORK_MESH("网格型网络模型","WSF_COMM_NETWORK_MESH"),
    WSF_COMM_NETWORK_MESH_LEGACY("网格型网络模型(旧)","WSF_COMM_NETWORK_MESH_LEGACY"),
    WSF_COMM_NETWORK_RING("双向环网络模型","WSF_COMM_NETWORK_RING"),
    WSF_COMM_NETWORK_DIRECTED_RING("单向环网络模型","WSF_COMM_NETWORK_DIRECTED_RING"),
    WSF_COMM_NETWORK_P2P("点对点对等网络模型","WSF_COMM_NETWORK_P2P"),
    WSF_COMM_NETWORK_GENERIC("通用网络模型","WSF_COMM_NETWORK_GENERIC"),
    WSF_COMM_NETWORK_AD_HOC("动态网络模型","WSF_COMM_NETWORK_AD_HOC"),
    ;

    private final String description;

    private final String script;

    public static String getScript(String description) {
        for (NetworkTypeEnum value : values()) {
            if (value.getDescription().equals(description)) {
                return value.getScript();
            }
        }
        throw new ServiceException("不存在该网络类型");
    }
}
