package com.vire.code.scenario.common.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.entity.form.RadarLocationSearchForm;
import com.vire.code.scenario.common.entity.vo.RadarSearchVo;
import com.vire.code.scenario.scenario.utils.OptimismSelectUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 雷达布局位置寻优
 */
@Slf4j
@RestController
@RequestMapping("/radarSearch")
public class RadarLocationSearchController {

    @PostMapping("/location")
    public Result<RadarSearchVo> radarLocationSearch(@Validated @RequestBody RadarLocationSearchForm searchData) {
        OptimismSelectUtil.RadarSearchResult radar1 = new OptimismSelectUtil.RadarSearchResult();
        OptimismSelectUtil.RadarSearchResult radar2 = new OptimismSelectUtil.RadarSearchResult();
        try {
            OptimismSelectUtil.search(searchData.getDemData(), searchData.getHeight(), searchData.getRadius(), radar1, radar2);
        } catch (Exception e) {
            log.error("获取雷达位置异常", e);
            throw new ServiceException("获取雷达位置异常");
        }
        RadarSearchVo vo = new RadarSearchVo();
        vo.setRadar1(radar1);
        vo.setRadar2(radar2);
        return Result.success(vo);
    }
}
