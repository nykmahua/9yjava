package ${FormPkg};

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
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * ${table.comment!}创建请求
 * </p>
 *
 * @author ${author}
 * @since ${date}
 */
@Data
@ApiModel(value = "${entity}SaveRequest", description = "${table.comment!}创建请求")
public class ${entity}SaveRequest {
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
