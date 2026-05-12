package com.vire.code.base.feign;

import com.vire.code.base.config.FeignInterceptor;
import com.vire.code.base.feign.entity.vo.BehaviorLibraryInfoVO;
import com.vire.code.base.feign.entity.vo.MAtomicActionSchemeDo;
import com.vire.code.entity.vo.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/9 18:09
 */
@FeignClient(value = "scenario-behavior-service", configuration = FeignInterceptor.class)
public interface BehaviorFeignClient {

    @ApiOperation(value = "基础功能-根据id查询详细信息", notes = "根据id查询详细信息")
    @GetMapping("/matomicactionscheme/info/{id}")
    Result<MAtomicActionSchemeDo> info(@PathVariable("id") Long id);

    @ApiOperation(value = "基础功能-根据id生成副本内容", notes = "根据id生成副本内容")
    @PostMapping("/matomicactionscheme/bak/{id}")
    Result<MAtomicActionSchemeDo> bak(@PathVariable("id") Long id, @RequestBody Map<String, String> actionJsonMap);

    @ApiOperation(value = "获取行为库")
    @GetMapping("/behavior-library/get-info")
    Result<BehaviorLibraryInfoVO> getInfo(@RequestParam(value = "id")Long id);
}
