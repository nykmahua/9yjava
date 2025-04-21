package com.vire.code.base.automigration.entity;

import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2024/10/21 8:55
 */
@Data
public class SchemaHistory {
    private Integer id;
    private String version;
    private String description;
    private String type;
    private String script;
    private String installedBy;
    private String installedAt;
    private Long executionTime;
    private Integer success;
}
