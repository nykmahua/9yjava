package com.vire.code.scenario.module.entity.form;

import com.baomidou.mybatisplus.annotation.TableField;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.enums.ResourceTypeEnum;
import com.vire.code.utils.StringUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.*;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 19:01
 */
@Data
@ApiModel(value = "资源添加信息")
public class ResourceAddForm {

    @ApiModelProperty(value = "分类, [平台模型.空中平台.攻击机]")
//    @NotBlank(message = "分类不能为空")
    private String category;

    @ApiModelProperty(value = "描述")
    private String described;

    @ApiModelProperty(value = "资源类型, 1三维模型, 2二维图片, 3文献, 4用户上传材料")
    @NotNull(message = "资源类型不能为空")
    @Min(value = 1, message = "分类值不正确")
    @Max(value = 4, message = "分类值不正确")
    private Integer type;

    @ApiModelProperty(value = "偏转角度")
    private Integer adjustAngle;

    /**
     * 资源文件
     */
    @ApiModelProperty(value = "资源文件")
    @NotEmpty(message = "资源文件不能为空")
    private MultipartFile[] file;

    @ApiModelProperty(value = "链接地址")
    private String linkAddress;

    private String randomId;
    private Long expireTime;

    @ApiModelProperty(value = "文献分级, 1,2,3,4")
    private Integer level = 1;
    @ApiModelProperty(value = "文献分类,1平台，2组件")
    private Integer classify = 1;

    private Long businessId;

    /**
     * 检查业务逻辑上是否合理
     */
    public void preCheck() {
        if (ResourceTypeEnum.TWO_DIMENSION_IMAGE.getCode().equals(this.type) ||
                ResourceTypeEnum.THREE_DIMENSION_MODEL.getCode().equals(this.type)) {
            if (StringUtils.isBlank(this.category)) {
                throw new ServiceException("分类不能为空");
            }
        }
    }

    /**
     * 简化属性
     */
    public void simply() {
        if (ResourceTypeEnum.TWO_DIMENSION_IMAGE.getCode().equals(this.type) ||
                ResourceTypeEnum.THREE_DIMENSION_MODEL.getCode().equals(this.type)) {
            this.linkAddress = null;
        } else if (ResourceTypeEnum.LITERATURE.getCode().equals(this.type)) {
            this.category = null;
        }
    }
}
