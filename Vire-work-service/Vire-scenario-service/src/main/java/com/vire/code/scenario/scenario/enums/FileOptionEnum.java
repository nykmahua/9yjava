package com.vire.code.scenario.scenario.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author limeijin@vire.cn
 * @since 2024/10/9 11:12
 */
public enum FileOptionEnum {
    @ApiModelProperty("新建目录")
    CreateDir, //0
    @ApiModelProperty("新建文件")
    CreateFile, //1
    @ApiModelProperty("重命名目录")
    ReNameDir, //2
    @ApiModelProperty("重命名文件")
    ReNameFile, //3
    @ApiModelProperty("删除目录")
    DeleteDir,//4
    @ApiModelProperty("删除文件")
    DeleteFile,//5
}
