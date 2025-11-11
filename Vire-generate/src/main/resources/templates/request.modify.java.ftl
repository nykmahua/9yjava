package ${FormPkg};

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * ${table.comment!}修改请求
 * </p>
 *
 * @author ${author}
 * @since ${date}
 */
@Data
@ApiModel(value = "${entity}ModifyRequest", description = "${table.comment!}修改请求")
public class ${entity}ModifyRequest {
<#-- ----------  BEGIN 字段循环遍历  ---------->
<#list table.fields as field>
    <#--  忽略字段  -->
    <#if !field.keyFlag && field.propertyName != "createdTime" && field.propertyName != "updatedTime" && field.propertyName != "createdBy" && field.propertyName != "updatedBy">

    <#if field.comment!?length gt 0>
    /**
     * ${field.comment}
     */
    @ApiModelProperty(value = "${field.comment}", required = false)
    </#if>
    private ${field.propertyType} ${field.propertyName};
    </#if>
</#list>

}
