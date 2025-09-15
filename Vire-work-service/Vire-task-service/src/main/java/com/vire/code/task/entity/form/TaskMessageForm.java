package com.vire.code.task.entity.form;

import lombok.Data;

@Data
public class TaskMessageForm {

    private Long taskId;

    private Integer index;

    private Integer status;

    private String message;

}
