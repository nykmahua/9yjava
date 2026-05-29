package com.vire.code.scenario.scenario.entity.form;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/2 19:28
 */
@Data
public class ReplayRecordEmptyAddReq {

    private String name;

    /**
     * 账户ID
     */
    private Long userId;

    /**
     * 描述信息
     */
    private String described;

    /**
     * 具体的想定ID
     */
    private Long sourceId;

    /**
     * 唯一ID
     */
    private String uniqueId;

    private Integer type;

}
