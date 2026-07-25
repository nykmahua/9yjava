package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Range;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Map;

/**
 * <p>
 * 评估任务配置保存对象
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:47
 */
@Data
@ApiModel(value = "评估任务配置保存对象", description = "评估任务配置保存对象")
public class IndicatorSystemDataSetConfigSaveForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 配置id
     */
    @ApiModelProperty(value = "id，id为空即新增")
    private Integer id;

    /**
     * 指标体系ID
     */
    @ApiModelProperty(value = "指标体系ID", required = true)
    @NotNull
    private Integer indicatorSystemId;

    /**
     * 评估任务类型，0体系评估，1静态分析，2动态分析
     */
    @ApiModelProperty(value = "评估任务类型，0体系评估，1静态分析，2动态分析", required = true)
    private Integer configType;

//    /**
//     * 想定ID
//     */
//    @ApiModelProperty(value = "想定ID")
//    private Integer scenarioId;

    /**
     * 数据集ID
     */
    @ApiModelProperty(value = "数据集ID")
    private Integer dataSetId;

    /**
     * 数据来源,0仿真数据，1外部数据
     */
    @ApiModelProperty(value = "数据来源,0仿真数据，1外部数据")
    @NotNull
    @Range(min = 0, max = 1)
    private Integer dataSource;

    @ApiModelProperty(value = "外部数据时, 让其关联一个Excel表格")
    private MultipartFile file;

    @ApiModelProperty(value = "文件ID")
    private Long fileId;

    @ApiModelProperty(value = "excel数据项与元数据映射")
    private String itemMap;

    @ApiModelProperty(value = "任务id")
    private String taskName;

    private Integer importFlag = 0;

}
