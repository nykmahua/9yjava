package com.vire.code.scenario.common.entity.form;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class StartProcessForm {

    @NotBlank(message = "执行程序不能为空")
    private String execPath;
}
