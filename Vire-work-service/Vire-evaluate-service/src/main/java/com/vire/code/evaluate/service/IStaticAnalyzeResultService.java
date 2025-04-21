package com.vire.code.evaluate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.evaluate.entity.vo.StaticAnalyzeResultVo;
import com.vire.code.evaluate.entity.model.StaticAnalyzeResult;

import java.math.BigDecimal;

/**
 * @author limeijin@vire.cn
 * @since 2024/8/8 16:23
 */
public interface IStaticAnalyzeResultService extends IService<StaticAnalyzeResult> {

    /**
     * 查询并保存结果
     *
     */
    StaticAnalyzeResultVo analyzeAndSaveResult(Long scenarioId, Long rcs, BigDecimal interval);

}
