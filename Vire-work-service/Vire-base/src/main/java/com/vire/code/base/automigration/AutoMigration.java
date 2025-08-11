package com.vire.code.base.automigration;

import com.vire.code.base.automigration.config.AutoMigrationConfig;
import com.vire.code.base.automigration.constant.SchemaType;
import com.vire.code.base.automigration.entity.SchemaHistory;
import com.vire.code.base.project.ProjectManager;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.springframework.util.ClassUtils;

import javax.annotation.PostConstruct;
import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/10/18 11:28
 */
@Component
@Slf4j
@Order(1)
public class AutoMigration {

    @Autowired
    private AutoMigrationConfig config;

    @Autowired
    private SchemaHistoryManager historyManager;

    @Autowired
    private ProjectManager projectManager;

    @SneakyThrows
    @PostConstruct
    public void init() {
        if (!config.isEnable()) {
            log.info("数据库自动迁移已关闭");
            return;
        }
        log.info("自动迁移：user:{},url:{},schemaHistoryTable:{}", config.getUser(), config.getUrl(), config.getSchemaHistoryTable());

        JdbcSqlExecutor executor = new JdbcSqlExecutor(config.getUrl(), config.getDbaUser(), config.getDbaPassword(),
                config.getSchemaHistoryTable(), config.getUser(), config.getPassword());

        executor.createSchemaIfNotExist();
        executor.createHistoryTableIfNotExist();

        // 监测SYSGEO模式是否存在
        monitorSYSGEO();

        //查询所有schemaHistory信息
        List<SchemaHistory> schemaHistorySuccessList = historyManager.getAllSuccessByType(SchemaType.SQL);
        schemaHistorySuccessList.sort((a, b) -> versionCompare(a.getVersion(), b.getVersion()));
        List<String> installedFileNameList = schemaHistorySuccessList.stream()
                .map(SchemaHistory::getScript)
                .collect(Collectors.toList());

        SchemaHistory latestSql;
        if (installedFileNameList.size() == 0) {
            latestSql = null;
        } else {
            latestSql = schemaHistorySuccessList.get(schemaHistorySuccessList.size() - 1);
        }

        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        URL dirURL = Objects.requireNonNull(ClassUtils.getDefaultClassLoader()).getResource(config.getSqlPath());
        if (Objects.isNull(dirURL)) {
            log.info("数据库脚本目录为空，不执行脚本");
            return;
        }

        Resource[] resources = resolver.getResources("classpath:" + config.getSqlPath() + "/**/*.sql");
        List<Resource> resourceList = Arrays.stream(resources)
                .filter(Resource::isReadable)
                .filter(r -> r.getFilename() != null)
                .filter(r -> r.getFilename().startsWith(config.getVersionStart()))
                .sorted((a, b) -> {
                    Map<String, String> map = getMetaInfoFromFileName(Objects.requireNonNull(a.getFilename()));
                    String version = map.get("version");
                    Map<String, String> map2 = getMetaInfoFromFileName(Objects.requireNonNull(b.getFilename()));
                    String version2 = map2.get("version");
                    int compare = versionCompare(version, version2);
                    if (compare != 0) {
                        return compare;
                    }
                    return map.get("description").compareTo(map2.get("description"));
                })
                .collect(Collectors.toList());

        //检查脚本名称是否重复
        Map<String, Long> collect = new HashMap<>();
        for (Resource resource : resourceList) {
            collect.merge(resource.getFilename(), 1L, Long::sum);
        }
        collect.forEach((filename, count) -> {
            if (count > 1) {
                log.error("数据库脚本名称重复：{}", filename);
                throw new RuntimeException("数据库脚本名称重复：" + filename);
            }
        });

        int count = 0;
        for (Resource resource : resourceList) {
            String filename = resource.getFilename();
            assert filename != null;
            Map<String, String> metaInfo = getMetaInfoFromFileName(filename);
            String version = metaInfo.get("version");
            String description = metaInfo.get("description");
            String project = metaInfo.get("project");
            //判断是否需要执行sql
            if (notNeedExec(installedFileNameList, filename, latestSql, version, project)) {
                //已经执行，或者版本号更小，不需要执行
                continue;
            }
            log.info("执行数据库自动迁移:{}", resource.getFilename());
            executor.execResourceSql(resource, version, description, filename);
            count++;
        }
        log.info("执行数据库自动迁移完成，执行{}个脚本", count);
    }

    private boolean notNeedExec(List<String> installedFileNameList, String filename,
                                SchemaHistory latestSql, String version, String project) {
        boolean matchProject = StringUtils.isBlank(project) || projectManager.matchCurrentProject(project);
        if (!matchProject) {
            log.info("{}: Only for {} project, skipped.", filename, project);
            return true;
        }

        if (latestSql == null) {
            return false;
        }

        boolean contains = installedFileNameList.contains(filename);
        boolean ltVersion = versionCompare(version, latestSql.getVersion()) < 0;
        return contains || ltVersion;
    }

    private int versionCompare(String v1, String v2) {
        String[] split1 = v1.split(config.getVersionSplitPattern());
        String[] split2 = v2.split(config.getVersionSplitPattern());
        int n = Math.min(split1.length, split2.length);
        int i;
        for (i = 0; i < n; i++) {
            int compare = Integer.parseInt(split1[i]) - Integer.parseInt(split2[i]);
            if (compare != 0) {
                return compare;
            }
        }
        if (n == i) {
            return split1.length - split2.length;
        }
        return 0;
    }

    private Map<String, String> getMetaInfoFromFileName(String filename) {
        String name = filename.substring(0, filename.lastIndexOf("."));
        String[] split = name.split(config.getSplitStr(), 2);
        String v = split[0];
        String versionPart = v.replaceFirst(config.getVersionStart(), "");

        String[] versionSplits = StringUtils.split(versionPart, "@");

        String version = versionSplits[0];
        String project = "";
        if (versionSplits.length == 2) {
            project = versionSplits[1];
        }

        String description = "";
        if (split.length == 2) {
            description = split[1];
        }

        HashMap<String, String> map = new HashMap<>();
        map.put("project", project);
        map.put("version", version);
        map.put("description", description);
        map.put("filename", filename);
        map.put("name", name);
        return map;
    }

    /**
     * 监测地理空间SYSGEO模式存不存在，进行执行操作
     */
    @SneakyThrows
    private void monitorSYSGEO() {
        Connection conn = DriverManager.getConnection(config.getUrl(), config.getDbaUser(), config.getDbaPassword());
        Statement statement = conn.createStatement();
        ResultSet rs = statement.executeQuery("SELECT DISTINCT OWNER FROM ALL_OBJECTS WHERE OWNER = 'SYSGEO'");
        String sysgeoSql = "SP_INIT_GEO_SYS(1);";
        if (rs.next()) {
            log.info("SYSGEO模式已存在，不执行脚本：{}", sysgeoSql);
        } else {
            statement.executeUpdate(sysgeoSql);
            log.info("SYSGEO模式不存在，执行脚本：{}", sysgeoSql);
        }
    }

}
