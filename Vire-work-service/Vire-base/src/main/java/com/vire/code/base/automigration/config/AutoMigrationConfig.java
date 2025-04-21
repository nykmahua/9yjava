package com.vire.code.base.automigration.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author limeijin@vire.cn
 * @since 2024/10/23 18:44
 */
@Configuration
@Data
@ConfigurationProperties(prefix = "auto-migration.db")
public class AutoMigrationConfig {
    private boolean enable = false;
    private String url;
    private String user;
    private String password;

    private String sqlPath = "db/migration/dm";

    private String dbaUser = "SYSDBA";
    private String dbaPassword = "SYSDBA";
    private String schemaHistoryTable = "schema_history";

    private String versionStart = "V";
    private String splitStr = "__";
    private String versionSplitPattern = "\\.";

    private boolean taskEnable = true;
}
