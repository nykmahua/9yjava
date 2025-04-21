package com.vire.code.evaluate.openfeign;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.entity.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

/**
 * @author limeijin@vire.cn
 * @since 2024/8/8 16:06
 */
@FeignClient(name = "static-analyze-service", url = "${static-analyze.url:}")
public interface StaticAnalyzeClient {
    /**
     * 静态分析接口
     *
     * @param path     txt文件路径
     * @param rcs      探测距离
     * @param interval 角度间隔
     */
    @GetMapping("${static-analyze.static-analysis-path:/StaticAnalysis/}")
    Result<JsonNode> staticAnalysis(@RequestParam("scenario") String path, @RequestParam("rcs") Long rcs, @RequestParam("interval") BigDecimal interval);
}
