package com.vire.code.behavior.entity.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value ="返回时间类")
public class ServerTimeResp {

    @ApiModelProperty("当前服务器时间")
    private String serverTime;

    @ApiModelProperty("作战时间")
    private String trainTime;
}
