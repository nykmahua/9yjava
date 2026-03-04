package ${FormPkg};

import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * <p>
 * ${table.comment!}查询请求
 * </p>
 *
 * @author ${author}
 * @since ${date}
 */
@Data
@ApiModel(value = "${entity}SearchRequest", description = "${table.comment!}查询请求")
public class ${entity}SearchRequest {

    @ApiModelProperty(value = "关键字")
    private String keyword;
}
