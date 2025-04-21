package com.vire.code.evaluate.entity.dto;

import com.vire.code.evaluate.entity.model.EvaluationData;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * <p>
 *     仿真数据项dto
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/18 11:18
 */
@Data
public class EvaluationDataInfoDto implements Serializable {

    private static final long serialVersionUID = 1L;
    private Integer id;


    /**
     * 数据集ID
     */
    private Integer dataSetId;

    /**
     * 平台/组件ID(外部数据为定值-1)
     */
    private Long moduleId;


    /**
     * 0平台 1组件 2外部
     */
    private Integer sourceType;

    /**
     * 名称
     */
    private String name;

    /**
     * 数据项ID
     */
    private Integer dataItemId;

    List<EvaluationData> dataList;

}
