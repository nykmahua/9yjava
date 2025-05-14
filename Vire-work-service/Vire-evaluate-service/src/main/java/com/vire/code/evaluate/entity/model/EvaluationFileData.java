package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.evaluate.consts.enums.FileDataTypeEnum;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2025/4/22 18:42
 */
@Data
@TableName("EE_EVALUATION_FILE_DATA")
public class EvaluationFileData {
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 数据集ID
     */
    private Long dataSetId;
    /**
     * 文件名
     */
    private String fileName;
    /**
     * 文件类型
     */
    private FileDataTypeEnum fileType;
    /**
     * 指标对象
     */
    private String itemFor;
    /**
     * 指标项名称
     */
    private String itemName;
    /**
     * 文件内容
     */
    private String fileContent;
}
