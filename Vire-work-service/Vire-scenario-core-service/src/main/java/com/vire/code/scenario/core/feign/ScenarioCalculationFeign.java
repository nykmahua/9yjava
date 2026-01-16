package com.vire.code.scenario.core.feign;

import com.vire.code.base.config.FeignInterceptor;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.feign.dto.EllipseCalculationFormDTO;
import com.vire.code.scenario.core.feign.vo.Point3D;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
@FeignClient(name = "scenario-service",
        path = "/calculation",
        contextId = "scenario-service-3",
        configuration = FeignInterceptor.class)
public interface ScenarioCalculationFeign {

    /**
     * 跑道生成坐标
     * @param calculationForm 参数
     * @return 坐标
     */
    @PostMapping("/ellipse")
    Result<List<Point3D>> getEllipse(@RequestBody EllipseCalculationFormDTO calculationForm);

    /**
     * 8字形生成坐标
     * @param calculationForm 参数
     * @return 坐标
     */
    @PostMapping("/eight")
    Result<List<Point3D>> getEight(@RequestBody EllipseCalculationFormDTO calculationForm);

    /**
     * 圆形生成坐标
     * @param calculationForm 参数
     * @return 坐标
     */
    @PostMapping("/round/point")
    Result<List<Point3D>> getRoundPoint(@RequestBody EllipseCalculationFormDTO calculationForm);
}
