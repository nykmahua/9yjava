package com.vire.code.scenario.module.entity.form.para;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;

/**
 * @author limeijin@vire.cn
 * @since 2024/8/28 18:20
 */
@Data
@ApiModel("添加模型库参数")
public class ParaSaveModelLibrary {

    @ApiModelProperty("模型库id")
    private Long id;

    @ApiModelProperty(value = "模型库名称", required = true)
    @Length(max = 50, message = "名称最长为50个字符")
    private String name;

    @ApiModelProperty(value = "模型库名称", required = true)
    @NotBlank(message = "模型库名称不能为空")
    @Length(max = 50, message = "名称最长为50个字符")
    private String nameEn;

    @ApiModelProperty("描述")
    @Length(max = 300, message = "描述最长为300个字符")
    private String description;

    @ApiModelProperty(value = "是否公共")
    private Integer common = 0;

    @ApiModelProperty(value = "是否远程模型库")
    private Integer isRemote = 0;
    @ApiModelProperty(value = "远程模型库地址")
    private String remoteUri;
    @ApiModelProperty(value = "模型库的访问令牌")
    private String accessToken;
    @ApiModelProperty(value = "模型库的分支")
    private String branch;
    @ApiModelProperty(value = "模型库子目录")
    private String subDir;


}
