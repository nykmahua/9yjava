package com.vire.code.evaluate.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.evaluate.entity.vo.StaticAnalyzeResultVo;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import com.vire.code.evaluate.openfeign.StaticAnalyzeClient;
import com.vire.code.evaluate.entity.model.StaticAnalyzeResult;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.mapper.StaticAnalyzeResultMapper;
import com.vire.code.evaluate.service.IStaticAnalyzeResultService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Objects;

/**
 * 静态分析服务
 *
 * @author limeijin@vire.cn
 * @since 2024/8/8 16:24
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class IStaticAnalyzeResultServiceImpl extends ServiceImpl<StaticAnalyzeResultMapper, StaticAnalyzeResult> implements IStaticAnalyzeResultService {

    public static final Logger LOGGER = LoggerFactory.getLogger(IStaticAnalyzeResultServiceImpl.class);

    @Autowired
    private StaticAnalyzeClient analyzeFeignService;
//    @Autowired
//    private LoadCppClient loadCppClient;

    /**
     * 查询并保存结果
     */
    @Override
    public StaticAnalyzeResultVo analyzeAndSaveResult(Long scenarioId, Long rcs, BigDecimal interval) {
        //获取txt地址
        long t = System.currentTimeMillis();
        //TODO 替换实现
        Result<String> resultPath = Result.success("");
//        Result<String> resultPath = loadCppClient.scenarioOutput(scenarioId);
        if (!Objects.equals(resultPath.getCode(), Result.SUCCESSFUL_CODE)) {
            LOGGER.warn("转换txt失败：" + resultPath.getMsg());
            throw new EeServiceException("转换txt失败：" + resultPath.getMsg());
        }
        long t0 = System.currentTimeMillis();
        System.out.println("生成txt成功，txt路径:" + resultPath.getData());
        System.out.println("生成txt，请求耗时：" + (t0 - t));
//        Result<String> resultPath = Result.success("");
//        resultPath.setData("D:\\EWX-v3.5.0-Dev\\EWX/demos/sensor_demos/ew_radar_demo.txt");

        long t1 = System.currentTimeMillis();
        Result<JsonNode> result = analyzeFeignService.staticAnalysis(resultPath.getData(), rcs, interval);
        if (result.isFail()) {
            LOGGER.warn("调用静态分析失败：" + result.getMsg());
            throw new EeServiceException("静态分析失败：" + result.getMsg());
        }
        long t2 = System.currentTimeMillis();
        System.out.println("静态分析，请求耗时：" + (t2 - t1));
        //保存数据库
        StaticAnalyzeResult analyzeResult = new StaticAnalyzeResult();
        analyzeResult.setAnalyzeCostTime(t2 - t1);
        //TODO 执行用户
//        analyzeResult.setAnalyzeUserId();
//        analyzeResult.setAnalyzeUserName();
        analyzeResult.setCreateTime(Timestamp.from(Instant.now()));
        String dataJson = result.getData().toString();
        long t3 = System.currentTimeMillis();
        System.out.println("静态分析结果，数据字段序列化耗时：" + (t3 - t2));
        analyzeResult.setResult(dataJson);
        save(analyzeResult);
        long t4 = System.currentTimeMillis();
        System.out.println("静态分析结果，保存数据库耗时：" + (t4 - t3));

        return BeanUtil.copyProperties(analyzeResult, StaticAnalyzeResultVo.class);
    }
}
