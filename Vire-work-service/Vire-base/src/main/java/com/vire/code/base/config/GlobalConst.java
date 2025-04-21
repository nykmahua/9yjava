package com.vire.code.base.config;

import java.util.Arrays;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2025/2/11 9:21
 */
public interface GlobalConst {
    //    String ROUTE_RANDOM_ID_QUERY = "routeRandomId";
    List<String> ROUTE_RANDOM_ID_QUERYS = Arrays.asList("routeRandomId", "scenarioEditId", "editorServerInstanceId", "client_id");
    String ROUTE_RANDOM_ID = "Route-Random-Id";
    String RANDOM_KEY = "randomId";
}
