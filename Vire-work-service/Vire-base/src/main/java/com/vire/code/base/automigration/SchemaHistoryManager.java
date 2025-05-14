package com.vire.code.base.automigration;

import cn.hutool.core.date.DateUtil;
import com.vire.code.base.automigration.config.AutoMigrationConfig;
import com.vire.code.base.automigration.constant.SchemaType;
import com.vire.code.base.automigration.entity.SchemaHistory;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/28 14:38
 */
@Component
@Slf4j
public class SchemaHistoryManager {
    @Autowired
    private AutoMigrationConfig config;

    private JdbcSqlExecutor executor;

    @PostConstruct
    public void init() {
        executor = new JdbcSqlExecutor(config.getUrl(), config.getDbaUser(), config.getDbaPassword(),
                config.getSchemaHistoryTable(), config.getUser(), config.getPassword());
    }

    public List<SchemaHistory> getAllSuccessByType(SchemaType type) {
        return executor.getSchemaHistory(config.getUser())
                .stream()
                .filter(e -> Objects.equals(e.getSuccess(), 1))
                .filter(e -> StringUtils.equalsIgnoreCase(e.getType(), type.name()))
                .collect(Collectors.toList());
    }

    /**
     * 检查任务是否已经执行，如果没有执行，则执行，并写历史记录
     * 是否已经执行，使用script字段判断
     */
    public void checkScriptThenRunAndSaveHistory(SchemaHistory history, Runnable runnable) {
        if (!config.isEnable() || !config.isTaskEnable()) {
            log.info("任务自动执行已关闭，忽略任务：{}", history.getScript());
            return;
        }
        if (StringUtils.isEmpty(history.getScript())) {
            throw new ServiceException("script字段不能为空");
        }
        List<SchemaHistory> taskHistory = getAllSuccessByType(SchemaType.TASK);
        boolean match = taskHistory.stream().anyMatch(e -> Objects.equals(e.getScript(), history.getScript()));
        if (match) {
            log.info("任务已经执行:{}", history.getScript());
            return;
        }
        log.info("执行任务：{}", history);
        long start = System.currentTimeMillis();
        Exception exception = null;
        try {
            history.setInstalledAt(DateUtil.now());
            history.setType(SchemaType.TASK.name());

            runnable.run();
            history.setSuccess(1);
        } catch (Exception e) {
            log.error("任务执行失败，{}：", history.getScript(), e);
            history.setSuccess(0);
            exception = e;
        } finally {
            long end = System.currentTimeMillis();
            history.setExecutionTime(end - start);
        }
        executor.addSchemaHistory(executor.getConnection(), history);
        if (exception != null) {
            throw new RuntimeException(exception);
        }
    }


}
