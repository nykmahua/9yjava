package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 原始数据集批量导入请求
 * </p>
 *
 * @author hefs@vire.cn
 * @since 2025-11-11 19:26:47
 */
@Data
@ApiModel(value = "MultiOriginDataSetImportRequest", description = "原始数据集批量导入请求")
public class MultiOriginDataSetImportRequest {
    private List<Long> fileIds;
}
