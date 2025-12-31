package com.vire.code.scenario.core.feign;

import com.vire.code.base.config.FeignInterceptor;
import com.vire.code.entity.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

@FeignClient(value = "user-service",
        contextId = "innerUserFeign",
        configuration = FeignInterceptor.class)
public interface UserFeign {

    @PostMapping("/api/userInfo/userNameMap")
    Result<Map<Long, String>> userNameMap(@RequestBody List<Long> userIds);
}
