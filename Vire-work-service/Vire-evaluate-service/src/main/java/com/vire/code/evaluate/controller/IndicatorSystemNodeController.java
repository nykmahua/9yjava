package com.vire.code.evaluate.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.consts.Constants;
import com.vire.code.evaluate.entity.dto.SystemNodePropertiesDto;
import com.vire.code.evaluate.entity.form.IndicatorSystemNodeSaveForm;
import com.vire.code.evaluate.entity.form.IndicatorSystemNodeUpdateRequest;
import com.vire.code.evaluate.entity.vo.DataItemInfoVo;
import com.vire.code.evaluate.entity.vo.IndicatorSystemNodeVo;
import com.vire.code.evaluate.service.IIndicatorSystemNodeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 指标体系节点 前端控制器
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:47
 */
@RestController
@Api(tags = "指标体系节点管理接口", value = "指标体系节点管理接口")
@RequestMapping("/indicator-system-node")
public class IndicatorSystemNodeController {

    @Autowired
    private IIndicatorSystemNodeService nodeService;

    @GetMapping("/nodesBySystemId/{id}")
    @ApiOperation("根据指标体系ID获取指标体系所有树节点")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "指标体系id", required = true),
            @ApiImplicitParam(name = "levelFilter", value = "指标等级过滤,逗号分隔 1,2", required = false),
    })
    public Result<List<IndicatorSystemNodeVo>> nodesBySystemId(@PathVariable Integer id,
                                                               @RequestParam(required = false) String levelFilter) {
        if (StringUtils.isEmpty(levelFilter)) {
            levelFilter = Constants.DEFAULT_LEVEL_FILTER;
        }
        List<Integer> levels = Arrays.stream(levelFilter.split(Constants.GLOBAL_SPLIT_CHAR))
                .map(Integer::parseInt)
                .collect(Collectors.toList());
        List<IndicatorSystemNodeVo> list = nodeService.nodeVosBySystemId(id, levels);
        for (IndicatorSystemNodeVo indicatorSystemNodeVo : list) {

            String name = nodeService.etDataItemNameById(indicatorSystemNodeVo.getOperatorId());
            indicatorSystemNodeVo.setOperatorName(name);
        }
        return Result.success(list);
    }


    @PostMapping("/removeNodesBySystemId/{id}")
    @ApiOperation("根据指标体系节点ID删除所有子节点")
    public Result<?> deleteNodesById(@PathVariable Integer id) {
        boolean ok = nodeService.removeNodesByNodeId(id);
        if (ok) {
            return Result.success("ok");
        }
        return Result.fail("删除失败");
    }

    @PostMapping("/addTreeNode")
    @ApiOperation("添加节点，设置树形结构")
    public Result<String> addTreeNode(@RequestBody @Valid IndicatorSystemNodeSaveForm form) {
        nodeService.saveTreeNode(form);
        return Result.success("ok");
    }

    @ApiOperation("给指定三级节点设置节点信息")
    @PostMapping("/setNodeProperties/{nodeId}")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "节点id", name = "nodeId"),
    })
    public Result<?> setNodeProperties(@PathVariable Integer nodeId,
                                       @RequestBody @Valid SystemNodePropertiesDto para) {
        boolean ok = nodeService.setNodePropertiesByMap(nodeId, para);
        if (ok) {
            return Result.success("ok");
        }
        return Result.fail("修改失败");
    }

    @ApiOperation("获取三级节点数据项信息")
    @GetMapping("/getDataItems")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "节点id", name = "nodeId"),
    })
    public Result<List<DataItemInfoVo>> getDataItems(@RequestParam Integer nodeId) {
        List<DataItemInfoVo> dataItems = nodeService.getOperatorDataItems(nodeId);
        return Result.success(dataItems);
    }

    @PostMapping("/parseExcel/{systemId}")
    @ApiOperation("从excel中解析指标体系")
    public Result<String> parseExcel(@PathVariable Integer systemId, MultipartFile file) throws Exception {
        nodeService.parseExcel(systemId, file);
        return Result.success("ok");
    }

    @ApiOperation("获取指标体系元数据")
    @GetMapping("/getSystemDataItems")
    public Result<List<DataItemInfoVo>> getSystemDataItems(@RequestParam Integer systemId) {
        List<DataItemInfoVo> dataItems = nodeService.getSystemDataItems(systemId);
        return Result.success(dataItems);
    }

    @PostMapping("/update-aim-value")
    @ApiOperation(value = "修改目标值")
    public Result<?> updateAimValue(@Validated @RequestBody IndicatorSystemNodeUpdateRequest request) {
        nodeService.updateAimValue(request);
        return Result.success();
    }

}
