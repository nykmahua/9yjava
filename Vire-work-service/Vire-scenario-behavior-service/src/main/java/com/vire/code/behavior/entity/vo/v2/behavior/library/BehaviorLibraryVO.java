package com.vire.code.behavior.entity.vo.v2.behavior.library;
import com.vire.code.base.entity.WSFScript;
import com.vire.code.base.feign.entity.vo.BehaviorParamInfoVO;
import com.vire.code.base.feign.entity.vo.BehaviorNodeLinkInfoVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 行为库VO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-09 17:19:47
 */
@Data
@ApiModel(value = "BehaviorLibraryVO", description = "行为库VO类")
public class BehaviorLibraryVO {

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("行为名称")
    private String behaviorName;

    @ApiModelProperty("行为类型")
    private String behaviorType;

    @ApiModelProperty("标签")
    private List<String> tags;

    @ApiModelProperty("行为组ID")
    private Long groupId;

    @ApiModelProperty(value = "行为JSON")
    private String behaviorJSON;

    @ApiModelProperty(value = "脚本")
    private List<WSFScript> script;

    @ApiModelProperty(value = "唯一ID")
    private String uniqueId;

    @ApiModelProperty(value = "变量")
    private List<BehaviorParamInfoVO> variables;

    List<BehaviorNodeLinkInfoVO> behaviorNodeLinkList;
}
