package com.vire.code.behavior.entity.resp;


import lombok.Data;

import java.io.Serializable;

@Data
public class HttpResp<E> implements Serializable {
    private static final long serialVersionUID = 1L;


    private Boolean success;

    private String message;

    private Integer code;

    private E result;

    private Long timestamp;




}
