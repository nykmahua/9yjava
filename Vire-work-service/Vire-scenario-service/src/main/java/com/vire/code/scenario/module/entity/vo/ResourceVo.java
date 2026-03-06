package com.vire.code.scenario.module.entity.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.StringSerializer;
import com.vire.code.scenario.config.BigDecimalSerializer;
import com.vire.code.scenario.module.entity.vo.literature.LiteratureRelevanceVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 19:07
 */
@Data
@ApiModel(value = "资源信息")
public class ResourceVo {

    @ApiModelProperty(value = "资源ID")
    private Long id;

    @ApiModelProperty(value = "资源名称")
    private String name;

    @ApiModelProperty(value = "分类, [平台模型.空中平台.攻击机]")
    private String category;

    @ApiModelProperty(value = "类型")
    private Integer type;

    @ApiModelProperty(value = "描述")
    private String described;

    @ApiModelProperty(value = "偏转角度")
    private Integer adjustAngle;

    @ApiModelProperty(value = "缩放比例, 两位小数")
    private BigDecimal scale;

    @ApiModelProperty(value = "偏航角")
    private Number azi;

    @ApiModelProperty(value = "俯仰角")
    private Number pitch;

    @ApiModelProperty(value = "滚转角")
    private Number roll;

    @ApiModelProperty(value = "X, 两位小数")
    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal x;

    @ApiModelProperty(value = "Y, 两位小数")
    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal y;

    @ApiModelProperty(value = "Z, 两位小数")
    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal z;

    @ApiModelProperty(value = "资源文件ID")
    private Long fileId;

    @ApiModelProperty(value = "资源文件URL")
    private String fileUrl;

    @ApiModelProperty(value = "上传日期")
    @JsonFormat(pattern = "yyyy/MM/dd", timezone = "GMT+8")
    private Date createdTime;

    @ApiModelProperty(value = "作者ID")
    private Long authorId;

    @ApiModelProperty(value = "作者名称")
    private String authorName;

    @ApiModelProperty(value = "文件后缀, 格式")
    private String suffix;

    @ApiModelProperty(value = "缩略图ID")
    private String thumbnailBase64;

    @ApiModelProperty(value = "链接地址")
    private String linkAddress;

    @ApiModelProperty(value = "分级")
    private Integer level;

    @ApiModelProperty(value = "分类")
    private Integer classify;

    @ApiModelProperty(value = "文献引用")
    private List<LiteratureRelevanceVO> literatureRelevanceList;

}
