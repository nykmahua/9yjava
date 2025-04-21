package com.vire.code.evaluate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.evaluate.entity.dto.GenerateWeightAdcDto;
import com.vire.code.evaluate.entity.dto.GenerateWeightAhpDto;
import com.vire.code.evaluate.entity.vo.WeightItemVo;
import com.vire.code.evaluate.entity.form.WeightAllocationSaveForm;
import com.vire.code.evaluate.entity.model.WeightAllocation;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * <p>
 * 权重配置信息 服务类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:47
 */
public interface IWeightAllocationService extends IService<WeightAllocation> {

    /**
     * 给指定一级节点设置权重信息
     *
     * @param saveForm 权重
     */
    void setWeightByNodeId(WeightAllocationSaveForm saveForm);

    /**
     * ADC生成权重
     *
     * @param para 生成参数
     * @return 权重信息
     */
    List<WeightItemVo> generateWeightAdc(GenerateWeightAdcDto para);
    /**
     * AHP生成权重
     *
     * @param para 生成参数
     * @return 权重信息
     */
    List<WeightItemVo> generateWeightAhp(GenerateWeightAhpDto para);


    /**
     * 通过excel给节点设置权重
     * @param file 权重文件
     */
    void setWeightByExcel(Integer nodeId, MultipartFile file) throws Exception;

    /**
     * 导出某节点的权重
     * @param nodeId 节点
     * @param response 响应
     */
    void exportWeightExcel(Integer nodeId, HttpServletResponse response) throws IOException;
}
