package com.vire.code.scenario.scenario.entity.vo;

import dm.jdbc.util.StringUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/7 16:02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExperimentParamListVo {
    /**
     * 作用域
     */
    @ApiModelProperty("作用域")
    private String scope;

    /**
     * 参数名称
     */
    @ApiModelProperty("参数名称")
    private String paramName;

    /**
     * 参数中文说明
     */
    @ApiModelProperty("参数中文说明")
    private String label;

    /**
     * 参数值类型
     */
    @ApiModelProperty("参数值类型")
    private String valueType;

    /**
     * 参数单位
     */
    @ApiModelProperty("参数单位")
    private String paramUnit;
    /**
     * 平台名称
     */
    @ApiModelProperty("平台名称")
    private String platformName;

    /**
     * 平台组件名称
     */
    @ApiModelProperty("平台组件名称")
    private String componentName;

    /**
     * 路径
     */
    private String pathName;

    /**
     * 中文路径
     */
    private String pathNameZh;


    public String getPathName() {
        if (pathName != null) {
            return pathName;
        }
        StringBuilder pathName = new StringBuilder();
        if (!StringUtil.isEmpty(platformName)) {
            pathName.append(platformName).append(".");
        }
        if (!StringUtil.isEmpty(componentName)) {
            pathName.append(componentName).append(".");
        }
        return pathName.append(paramName).toString();
    }

    public String getPathNameZh() {
        if (pathNameZh != null) {
            return pathNameZh;
        }
        if (StringUtils.isNotEmpty(label)) {
            StringBuilder pathName = new StringBuilder();
            if (!StringUtil.isEmpty(platformName)) {
                pathName.append(platformName).append(".");
            }
            if (!StringUtil.isEmpty(componentName)) {
                pathName.append(componentName).append(".");
            }
            return pathName.append(label).toString();
        } else {
            return "";
        }
    }

}
