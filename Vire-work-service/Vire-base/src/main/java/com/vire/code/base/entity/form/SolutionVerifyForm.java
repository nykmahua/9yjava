package com.vire.code.base.entity.form;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2025/2/17 17:52
 */
@Data
public class SolutionVerifyForm {
    @NotNull(message = "产品不能为空")
    private Integer productLimit;
    private List<Integer> permissive;
    private List<Integer> prohibition;
}
