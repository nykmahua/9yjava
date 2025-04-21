package com.vire.code.base.constants;

/**
 * @author liaojc
 * @date 2024/8/26 9:31
 */
public interface CommonConstants {

    // 请求类型
    String REQUEST_TYPE_HEADER = "request_type";

    String REQUEST_TYPE_OUTER = "1";
    String REQUEST_TYPE_INNER = "0";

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
}
