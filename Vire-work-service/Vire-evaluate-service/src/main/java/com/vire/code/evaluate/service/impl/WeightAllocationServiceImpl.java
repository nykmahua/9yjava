package com.vire.code.evaluate.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.base.utils.ExcelUtil;
import com.vire.code.evaluate.consts.WeightAllocationType;
import com.vire.code.evaluate.entity.dto.GenerateWeightAdcDto;
import com.vire.code.evaluate.entity.dto.GenerateWeightAhpDto;
import com.vire.code.evaluate.entity.dto.WeightItemDto;
import com.vire.code.evaluate.entity.vo.WeightItemVo;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import com.vire.code.evaluate.service.impl.weightgenerate.WeightGenerator;
import com.vire.code.evaluate.utils.EeExcelUtil;
import com.vire.code.evaluate.entity.excel.NodeWeightExport;
import com.vire.code.evaluate.entity.excel.NodeWeightImport;
import com.vire.code.evaluate.entity.form.WeightAllocationSaveForm;
import com.vire.code.evaluate.entity.model.IndicatorSystemNode;
import com.vire.code.evaluate.entity.model.WeightAllocation;
import com.vire.code.evaluate.mapper.WeightAllocationMapper;
import com.vire.code.evaluate.service.IIndicatorSystemNodeService;
import com.vire.code.evaluate.service.IWeightAllocationService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 权重配置信息 服务实现类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:47
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class WeightAllocationServiceImpl extends ServiceImpl<WeightAllocationMapper, WeightAllocation> implements IWeightAllocationService {

    @Autowired
    private IIndicatorSystemNodeService nodeService;
    @Autowired
    private IWeightAllocationService weightAllocationService;


    @Override
    public void setWeightByNodeId(WeightAllocationSaveForm saveForm) {
        //校验权重和为1
        Optional<BigDecimal> sum = saveForm.getData().stream().map(WeightItemDto::getWeight).reduce(BigDecimal::add);
        if (!sum.isPresent()) {
            return;
        }
        if (sum.get().compareTo(BigDecimal.ONE) != 0) {
            throw new EeServiceException("权重和必须为1");
        }

        //校验一二级才能设置权重信息
        int nodeIndicatorLevel = nodeService.getNodeIndicatorLevel(saveForm.getIndicatorSystemNodeId());
        if (nodeIndicatorLevel == 3) {
            throw new EeServiceException("三级指标不能设置权重");
        }

        //校验节点和权重是否一致
        Set<Integer> childrenNodeIdset = nodeService.lambdaQuery()
                .eq(IndicatorSystemNode::getParentId, saveForm.getIndicatorSystemNodeId())
                .select(IndicatorSystemNode::getId)
                .list()
                .stream()
                .map(IndicatorSystemNode::getId)
                .collect(Collectors.toSet());
        boolean allMatch = saveForm.getData().stream().allMatch(e -> childrenNodeIdset.contains(e.getNodeId()));
        if (!allMatch || childrenNodeIdset.size() != saveForm.getData().size()) {
            throw new EeServiceException("权重与节点不匹配");
        }

        //如果更新，则不必修改节点关联
        IndicatorSystemNode oldNode = nodeService.getById(saveForm.getIndicatorSystemNodeId());

        WeightAllocation weight = new WeightAllocation();
        BeanUtil.copyProperties(saveForm, weight);
        //json序列化权重信息
        String dataStr = JSONUtil.toJsonStr(saveForm.getData());
        weight.setData(dataStr);
        if (oldNode.getWeightAllocationId() == null) {
            //新增权重
            boolean save = save(weight);
            if (!save) {
                throw new EeServiceException("保存失败");
            }
            //更新关联信息
            IndicatorSystemNode node = new IndicatorSystemNode();
            node.setId(oldNode.getId());
            node.setWeightAllocationId(weight.getId());
            boolean ok = nodeService.updateById(node);
            if (!ok) {
                throw new EeServiceException("保存失败");
            }
        } else {
            //更新权重
            weight.setId(oldNode.getWeightAllocationId());
            updateById(weight);
        }
    }

    @Override
    public List<WeightItemVo> generateWeightAdc(GenerateWeightAdcDto para) {
        double[] arrA = Arrays.stream(para.getArrA()).mapToDouble(BigDecimal::doubleValue).toArray();
        double[][] matrixD = Arrays.stream(para.getMatrixD())
                .map(arr -> Arrays.stream(arr).mapToDouble(BigDecimal::doubleValue).toArray())
                .toArray(double[][]::new);
        double[] arrC = Arrays.stream(para.getArrA()).mapToDouble(BigDecimal::doubleValue).toArray();
        double[] weight = WeightGenerator.useADC(arrA, arrC, matrixD);
        return getWeightItemList(weight, para.getNodeIds());
    }

    @Override
    public List<WeightItemVo> generateWeightAhp(GenerateWeightAhpDto para) {
        double[][] matrix = Arrays.stream(para.getMatrix())
                .map(arr -> Arrays.stream(arr).mapToDouble(e -> {
                    String[] split = e.split("/");
                    if (split.length == 1) {
                        return Double.parseDouble(split[0]);
                    } else if (split.length == 2) {
                        return Double.parseDouble(split[0]) / Double.parseDouble(split[1]);
                    }
                    throw new EeServiceException("格式错误：" + e);
                }).toArray())
                .toArray(double[][]::new);
        double[] weight = WeightGenerator.useAHP(matrix);
        return getWeightItemList(weight, para.getNodeIds());
    }

    @Override
    public void setWeightByExcel(Integer nodeId, MultipartFile file) throws Exception {
        if (file.isEmpty()) {
            throw new EeServiceException("上传文件不能为空");
        }
        List<NodeWeightImport> weightImportList = ExcelUtil.importExcelToObject(file.getInputStream(),0,1 ,NodeWeightImport.class);

        //校验
        for (NodeWeightImport weightImport : weightImportList) {
            if (StringUtils.isEmpty(weightImport.getParentNodeName())
                    || StringUtils.isEmpty(weightImport.getNodeName())
                    || !NumberUtil.isNumber(weightImport.getWeight())) {
                throw new EeServiceException("请检查内容");
            }
        }

        //父节点名称分组
        Map<String, List<NodeWeightImport>> parentList = weightImportList.stream()
                .collect(Collectors.groupingBy(NodeWeightImport::getParentNodeName));
        parentList.forEach((k, v) -> {
            IndicatorSystemNode node = nodeService.lambdaQuery()
                    .eq(IndicatorSystemNode::getName, k)
                    .eq(IndicatorSystemNode::getId, nodeId)
                    .one();
            if (node == null) {
                throw new EeServiceException("节点不存在");
            }
            List<IndicatorSystemNode> children = nodeService.lambdaQuery()
                    .eq(IndicatorSystemNode::getParentId, node.getId())
                    .list();
            Map<String, IndicatorSystemNode> nodeMap;
            try {
                nodeMap = children.stream()
                        .collect(Collectors.toMap(IndicatorSystemNode::getName, e -> e));
            } catch (Exception e) {
                throw new EeServiceException("节点名称重复，无法导入");
            }
            List<WeightItemDto> data = v.stream().map(e -> {
                WeightItemDto dto = new WeightItemDto();
                IndicatorSystemNode systemNode = nodeMap.get(e.getNodeName());
                if (systemNode == null) {
                    throw new EeServiceException("找不到节点：" + e.getNodeName());
                }
                dto.setNodeId(systemNode.getId());
                dto.setWeight(new BigDecimal(e.getWeight()));
                return dto;
            }).collect(Collectors.toList());

            WeightAllocationSaveForm saveForm = new WeightAllocationSaveForm();
            saveForm.setIndicatorSystemNodeId(node.getId());
            saveForm.setType(WeightAllocationType.MANUEL);
            saveForm.setData(data);
            setWeightByNodeId(saveForm);
        });


    }

    @Override
    public void exportWeightExcel(Integer nodeId, HttpServletResponse response) throws IOException {
        IndicatorSystemNode node = nodeService.getById(nodeId);
        if (node == null) {
            throw new EeServiceException("节点不存在");
        }
        if (node.getWeightAllocationId() == null) {
            throw new EeServiceException("节点没有权重");
        }
        Map<Integer, IndicatorSystemNode> nodeMap = nodeService.lambdaQuery()
                .eq(IndicatorSystemNode::getParentId, node.getId())
                .list()
                .stream()
                .collect(Collectors.toMap(IndicatorSystemNode::getId, e -> e));
        WeightAllocation weightAllocation = weightAllocationService.getById(node.getWeightAllocationId());
        List<WeightItemDto> weightItemDtos = JSONUtil.toList(weightAllocation.getData(), WeightItemDto.class);
        List<NodeWeightExport> list = weightItemDtos.stream().map(e -> {
                    NodeWeightExport export = new NodeWeightExport();
                    export.setParentNodeName(node.getName());
                    export.setNodeName(nodeMap.get(e.getNodeId()).getName());
                    export.setWeight(e.getWeight().toString());
                    return export;
                })
                .collect(Collectors.toList());
        CommonUtil.setHeaderFileName(response, "权重导出(" + node.getName() + ")" + DateUtil.date() + ".xlsx");
        String tplPath =  "templates/excel/weight_export_tpl.xlsx";
        EeExcelUtil.exportExcel(response.getOutputStream(), list, tplPath);
    }

    /**
     * 生成权重对象
     */
    private List<WeightItemVo> getWeightItemList(double[] weight, int[] nodeIds) {
        ArrayList<WeightItemVo> itemDtoList = new ArrayList<>(nodeIds.length);
        List<Integer> idsList = Arrays.stream(nodeIds).boxed().collect(Collectors.toList());
        List<IndicatorSystemNode> nodes = nodeService.listByIds(idsList);
        Map<Integer, String> map = nodes.stream()
                .collect(Collectors.toMap(IndicatorSystemNode::getId, IndicatorSystemNode::getName));
        for (int i = 0; i < nodeIds.length; i++) {
            WeightItemVo itemVo = new WeightItemVo();
            itemVo.setNodeId(nodeIds[i]);
            BigDecimal decimal = BigDecimal.valueOf(weight[i]).setScale(2, RoundingMode.HALF_UP);
            itemVo.setWeight(decimal);
            itemVo.setName(map.get(nodeIds[i]));
            itemDtoList.add(itemVo);
        }
        return itemDtoList;
    }

}
