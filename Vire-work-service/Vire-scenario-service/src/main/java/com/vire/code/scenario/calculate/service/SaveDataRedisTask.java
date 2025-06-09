package com.vire.code.scenario.calculate.service;

import cn.hutool.log.Log;
import cn.hutool.log.LogFactory;

import com.vire.code.base.feign.entity.vo.AreaCalcOutVo;
import com.vire.code.scenario.calculate.entity.convert.ICoverageConvert;
import com.vire.code.scenario.calculate.entity.form.coverage.CalcAreaStForm;
import com.vire.code.scenario.calculate.service.impl.CoverageCalculateServiceImpl;
import com.vire.code.utils.BaseUtils;
import com.vire.code.utils.SpringContextUtils;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ForkJoinPool;

/**
 * 计算结果写入缓存异步处理
 *
 * @author vire
 * @description:
 * @date 2022/11/1 8:55
 */
@Service
public class SaveDataRedisTask {


	/**
	 * 日志
	 */
	private final Log logger = LogFactory.get();

	/**
	 * 线程池
	 *
	 * @author vire
	 * @description:
	 * @date 2021/7/17 17:44
	 */
	private ExecutorService executorService = ForkJoinPool.commonPool();


	/**
	 * 计算结果写入缓存 异步执行
	 *
	 * @param calcAreaStForm 计算结果
	 * @param uuid           计算结果
	 * @return void
	 * @author vire
	 * @description:
	 * @date 2022/2/14 17:40
	 */
	public void writeToRedis(UUID uuid, CalcAreaStForm calcAreaStForm) {
		if (BaseUtils.isEmpty(calcAreaStForm)) {
			return;
		}
		CoverageCalculateServiceImpl coverageCalculateService = SpringContextUtils.getBean(CoverageCalculateServiceImpl.class);
		ICoverageConvert coverageConvert = SpringContextUtils.getBean(ICoverageConvert.class);

		executorService.execute(() -> {
			AreaCalcOutVo areaCalcOutVo = coverageCalculateService.calculateAreaCalc(calcAreaStForm);
			coverageCalculateService.getDataCache().put(uuid, areaCalcOutVo);
			logger.info("数据写入缓存,异步执行");
		});
	}

}
