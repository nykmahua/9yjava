package com.vire.code.base.constants;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author liaojc
 * @date 2024/8/26 9:31
 */
public interface CommonConstants {

    // 请求类型
    String REQUEST_TYPE_HEADER = "request_type";

    String REQUEST_TYPE_OUTER = "1";
    String REQUEST_TYPE_INNER = "0";

    String SPACE = " ";

    String EQUALS = "=";

    /**
     * 已删除
     */
    Integer TRUE = 1;
    /**
     * 未删除
     */
    Integer FALSE = 0;

    /**
     * traceId-header
     */
    String TRACE_ID_KEY = "traceId";

    /**
     * 管理员用户id
     */
    Long ADMIN_USER_ID = 1L;

    Map<String, String> timeUnitMap = new HashMap<String, String>() {
        {
            put("h", "h");
            put("hour", "h");
            put("hours", "h");
            put("hr", "h");
            put("hrs", "h");
            put("min", "m");
            put("mins", "m");
            put("m", "m");
            put("minute", "m");
            put("minutes", "m");
            put("s", "s");
            put("sec", "s");
            put("secs", "s");
            put("seconds", "s");
            put("second", "s");

        }
    };

    Map<String, Integer> behaviorNodeTypeMap = new HashMap<String, Integer>() {
        {
            put("root", 0);
            put("parallel", 1);
            put("sequence", 2);
            put("selector", 3);
            put("inverter", 4);
            put("repeater", 5);
            put("negator", 6);
            put("succeeder", 7);
            put("condition_node", 8);
            put("behavior_node", 9);
            put("selector_with_memory", 10); // 记忆选择节点
            put("sequence_with_memory", 11); // 记忆顺序节点
            put("priority_selector", 12); // 优先选择节点
            put("weighted_random", 13); // 加权随机节点
        }
    };

    Map<String, String> behaviorNodeTypeMap2 = behaviorNodeTypeMap.entrySet().stream().collect(Collectors.toMap(it -> it.getValue() + "", Map.Entry::getKey));

}
