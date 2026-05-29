package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/2 19:28
 */
@Data
public class ReplayRecordAddReq {

    private String name;

    /**
     * 描述信息
     */
    private String described;

    /**
     * 具体的想定ID
     */
    private Long sourceId;

    private List<MultipartFile> file;
    /**
     * 仿真运行/快速仿真/大样本仿真的本地目录
     * 当前假定服务都运行在同一个节点
     */
    @ApiModelProperty(value = "本地目录", notes = "仿真运行/快速仿真/大样本仿真的本地目录(当前假定服务都运行在同一个节点)，该模式下file参数无效")
    private String localOutputDir;

    /**
     * 账户ID
     */
    private Long userId;

    private String uniqueId;

    @ApiModelProperty(value = "回放记录分组ID")
    private Long groupId;

    private String uuid;

    private String originalFilename;
    private Long fileSize;

    @ApiModelProperty(value = "试验样本批次ID，标识同一批次的回放文件")
    private String experimentBatchId;

    @ApiModelProperty(value = "本地output输出路径")
    private String outputLocalPath;

    private Integer type;
}
