package com.vire.code.evaluate.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.consts.Constants;
import com.vire.code.evaluate.entity.vo.EvaluationDataListVo;
import com.vire.code.evaluate.entity.vo.IndicatorEvaluationRecordVo;
import com.vire.code.evaluate.entity.vo.TreeNode;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import com.vire.code.evaluate.service.IIndicatorEvaluationRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 指标数据项计算结果 前端控制器
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@RestController
@Api(tags = "指标计算结果管理接口", value = "指标计算结果管理接口")
@RequestMapping("/indicator-evaluation-record")
public class IndicatorEvaluationRecordController {

    @Autowired
    private IIndicatorEvaluationRecordService recordService;

    @GetMapping("/byRecordId")
    @ApiOperation("评估记录id获取指标评估结果(树形)")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "记录id", name = "recordId", required = true),
            @ApiImplicitParam(value = "指标等级", name = "level"),
            @ApiImplicitParam(value = "结果评估等级", name = "resultLevel"),
            @ApiImplicitParam(value = "搜索关键字（指标名称）", name = "key"),
    })
    public Result<List<TreeNode<IndicatorEvaluationRecordVo>>> byRecordId(@RequestParam Integer recordId,
                                                                          @RequestParam(required = false) String level,
                                                                          @RequestParam(required = false) Integer resultLevel,
                                                                          @RequestParam(required = false) String key) {
        List<TreeNode<IndicatorEvaluationRecordVo>> root = recordService.treeByRecordId(recordId, level, resultLevel, key);
        return Result.success(root);
    }

    @GetMapping("/exportXml")
    @ApiOperation("导出结果为xml文件")
    public void byRecordId(@RequestParam Integer recordId, HttpServletResponse response) {
        recordService.exportXml(recordId, response);
    }

    @GetMapping("/listByRecordId")
    @ApiOperation("评估记录id获取指标评估结果(列表)")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "记录id", name = "recordId", required = true),
            @ApiImplicitParam(value = "指标等级", name = "level"),
            @ApiImplicitParam(value = "结果评估等级", name = "resultLevel"),
            @ApiImplicitParam(value = "搜索关键字（指标名称）", name = "key"),
    })
    public Result<List<IndicatorEvaluationRecordVo>> listByRecordId(@RequestParam Integer recordId,
                                                                    @RequestParam(required = false) String level,
                                                                    @RequestParam(required = false) Integer resultLevel,
                                                                    @RequestParam(required = false) String key) {
        List<IndicatorEvaluationRecordVo> list = recordService.listByRecordId(recordId, level, resultLevel, key);
        return Result.success(list);
    }


    @GetMapping("/getItemData")
    @ApiOperation("获取三级指标节点的来源数据（时间数据将分段合并处理）")
    public Result<EvaluationDataListVo> getItemData(@RequestParam Integer configId,
                                                    @RequestParam Integer nodeId,
                                                    @RequestParam Integer dataItemId) {
        EvaluationDataListVo records = recordService.getItemData(configId, nodeId, dataItemId);
        return Result.success(records);
    }

    @GetMapping("/dataStatistic")
    @ApiOperation("通过评估记录id获取数据统计结果")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "记录id", name = "recordId", required = true),
            @ApiImplicitParam(value = "是否只展示下一层数据", name = "oneLevel", required = true),
            @ApiImplicitParam(value = "父节点id", name = "parentNodeId"),
            @ApiImplicitParam(value = "评估目标对比", name = "evaluateAim"),
            @ApiImplicitParam(value = "评估结果等级对比 ", name = "resultLevel"),
            @ApiImplicitParam(value = "敏感度对比", name = "capabilitySensitive"),
    })
    public Result<Map<String, Object>> dataStatistic(@RequestParam Integer recordId,
                                                     @RequestParam Integer oneLevel,
                                                     @RequestParam(required = false) Integer parentNodeId,
                                                     @RequestParam(required = false) Integer evaluateAim,
                                                     @RequestParam(required = false) Integer resultLevel,
                                                     @RequestParam(required = false) Integer capabilitySensitive) {
        Map<String, Object> stringObjectMap = recordService.dataStatistic(recordId, oneLevel, parentNodeId,
                evaluateAim, resultLevel, capabilitySensitive);

        return Result.success(stringObjectMap);
    }

    @GetMapping("/contrastiveAnalysis")
    @ApiOperation("多个评估结果对比分析指标")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "记录ids，使用逗号分隔", name = "recordIds", required = true),
            @ApiImplicitParam(value = "父级指标id", name = "parentNodeId", required = false),
    })
    public Result<List<Map<String, Object>>> contrastiveAnalysis(@RequestParam String recordIds,
                                                                 @RequestParam(required = false) Integer parentNodeId) {
        List<Integer> ids;
        try {
            String[] split = recordIds.split(Constants.GLOBAL_SPLIT_CHAR);
            ids = Arrays.stream(split).map(Integer::valueOf).collect(Collectors.toList());
        } catch (NumberFormatException e) {
            throw new EeServiceException("参数格式错误, 多个记录值支持以逗号分割");
        }
        List<Map<String, Object>> res = recordService.contrastiveAnalysis(ids, parentNodeId);
        return Result.success(res);
    }

}
