package ${VoPkg};

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

<#assign hasBigDecimal = false>
<#list table.fields as field>
    <#if field.propertyType == "BigDecimal">
        <#assign hasBigDecimal = true>
        <#break >
    </#if>
</#list>

<#if hasBigDecimal>
import java.math.BigDecimal;
</#if>

<#if entityLombokModel>
import lombok.Data;
</#if>

/**
 * <p>
 * ${table.comment!}InfoVO类
 * </p>
 *
 * @author ${author}
 * @since ${date}
 */
@Data
@ApiModel(value = "${entity}InfoVO", description = "${table.comment!}InfoVO")
public class ${entity}InfoVO {
<#-- ----------  BEGIN 字段循环遍历  ---------->
<#list table.fields as field>
    <#--  忽略字段  -->
    <#if field.propertyName != "createdTime" && field.propertyName != "updatedTime" && field.propertyName != "createdBy" && field.propertyName != "updatedBy">
    <#if field.keyFlag>
        <#assign keyPropertyName="${field.propertyName}"/>
    </#if>

    <#if field.comment!?length gt 0>
    /**
     * ${field.comment}
     */
    @ApiModelProperty("${field.comment}")
    </#if>
    private ${field.propertyType} ${field.propertyName};
    </#if>
</#list>

}
