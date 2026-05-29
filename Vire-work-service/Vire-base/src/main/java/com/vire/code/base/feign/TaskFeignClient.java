package com.vire.code.base.feign;

import com.vire.code.base.config.FeignInterceptor;
import com.vire.code.base.entity.form.*;
import com.vire.code.base.feign.entity.para.SimpleSetTaskAddForm;
import com.vire.code.entity.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/4 9:39
 */
@FeignClient(value = "task-service", configuration = FeignInterceptor.class)
public interface TaskFeignClient {

    @PostMapping("/node/heartbeat")
    Result<?> heartbeat(@RequestBody NodeHeartBeatForm nodeHeartBeatForm);

    @PostMapping("/task/notify")
    Result<?> notify(@RequestBody TaskResultNotifyForm taskResultNotifyForm);

    @PostMapping("/service/startAll")
    Result<String> startAll();

    @PostMapping("/service/stopAll")
    Result<String> stopAll();

    @GetMapping("/task/detail")
    Result<TaskVo> getDetail(@RequestParam(value = "id", required = false) Long id,
                             @RequestParam(value = "uuid", required = false) String uuid);

    @GetMapping("/task/getTaskMDataByBatchId")
    Result<TaskMForm> getTaskMDataByBatchId(@RequestParam String batchId);

    @GetMapping("/task/getTaskMDataBySimpleSetId")
    Result<List<TaskMessageForm>> getTaskMDataBySimpleSetId(@RequestParam Long simpleSetId);

    @PostMapping("/task/runDesignTask")
    Result<List<Long>> runDesignTask(@RequestBody SimpleSetTaskAddForm simpleSetTaskAddForm);

    @GetMapping("/get-task-m")
    TaskMForm getTaskMBySimpleSetId(Long simpleSetId);
}
