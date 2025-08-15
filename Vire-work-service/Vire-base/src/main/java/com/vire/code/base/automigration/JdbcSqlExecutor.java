package com.vire.code.base.automigration;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import com.vire.code.base.automigration.constant.SchemaType;
import com.vire.code.base.automigration.entity.SchemaHistory;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.Resource;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/10/18 11:09
 */
@Slf4j
public class JdbcSqlExecutor {

    private static final String userCountSql = "select count(*) from dba_users where username='${user}'";
    private static final String createSchemaSql = "create user \"${user}\" identified by \"${password}\";\n" +
            "grant \"PUBLIC\",\"SOI\",\"VTI\",\"DBA\" to \"${user}\";\n" +
            "grant \"VTI\" to \"${user}\" with admin option;";

    private final String user;
    private final String password;
    private final String schemaHistoryTable;

    private final String url;
    private final String dbaUser;
    private final String dbaPassword;

    public JdbcSqlExecutor(String url, String dbaUser, String dbaPassword, String schemaHistoryTable, String user, String password) {
        this.url = url;
        this.dbaUser = dbaUser;
        this.dbaPassword = dbaPassword;
        this.schemaHistoryTable = schemaHistoryTable;
        this.user = user;
        this.password = password;
    }

    @SneakyThrows
    public void execResourceSql(Resource resource, String version, String description, String script) {
        InputStream is = resource.getInputStream();
        String sql = IoUtil.readUtf8(is);
        SchemaHistory history = new SchemaHistory();
        history.setVersion(version);
        history.setDescription(description);
        history.setType(SchemaType.SQL.name());
        history.setInstalledAt(DateUtil.now());
        history.setInstalledBy(dbaUser);
        history.setScript(script);
        history.setSuccess(1);
        long start = System.currentTimeMillis();
        Connection connection = getConnection();
        try {
            connection.setSchema(user);
            connection.setAutoCommit(false);
            execSql(connection, sql);
            long end = System.currentTimeMillis();
            //添加记录
            history.setSuccess(1);
            history.setExecutionTime(end - start);
            addSchemaHistory(connection, history);
            connection.commit();
        } catch (Exception e) {
            connection.rollback();
            history.setSuccess(0);
            long end = System.currentTimeMillis();
            history.setExecutionTime(end - start);
            try (Connection conn = getConnection()) {
                addSchemaHistory(conn, history);
            }
            throw new RuntimeException("执行数据库迁移脚本失败：" + resource.getFilename(), e);
        } finally {
            connection.close();
        }
    }

    @SneakyThrows
    public Connection getConnection() {
        return DriverManager.getConnection(url, dbaUser, dbaPassword);
    }

    public void execSql(Connection connection, String allSql) throws SQLException {
        StringBuilder sqlBuilder = new StringBuilder();
        String[] lines = allSql.split("\n");

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (line.startsWith("--")) {
                continue;
            }
            sqlBuilder.append(line).append("\n");
            if (!line.trim().endsWith(";")) {
                continue;
            }
            //单条sql结束
            String sql = sqlBuilder.toString();

            //执行
            try (Statement stmt = connection.createStatement()) {
                stmt.execute(sql);
            } catch (SQLException e) {
                log.error("执行SQL出错，行数：{},执行SQL: \n{},错误：{}", i, sql, e.getMessage());
                throw e;
            }
            sqlBuilder = new StringBuilder();
        }
    }


    @SneakyThrows
    public void addSchemaHistory(Connection connection, SchemaHistory history) {
        List<Field> fields = Arrays.stream(ReflectUtil.getFields(history.getClass()))
                .filter(f -> !f.getName().equalsIgnoreCase("id"))
                .collect(Collectors.toList());
        List<String> collect = fields.stream()
                .map(Field::getName)
                .map(StrUtil::toUnderlineCase)
                .collect(Collectors.toList());
        String valuesPlaceholder = StrUtil.repeat("?,", collect.size());
        valuesPlaceholder = valuesPlaceholder.substring(0, valuesPlaceholder.length() - 1);
        String insertSqlTpl = "insert into ${tableName}(${fields}) values(${values})";
        String insertSql = insertSqlTpl.replace("${tableName}", schemaHistoryTable)
                .replace("${fields}", String.join(",", collect))
                .replace("${values}", valuesPlaceholder);
        connection.setSchema(user);
        PreparedStatement statement = connection.prepareStatement(insertSql);
        for (int i = 0; i < fields.size(); i++) {
            Field f = fields.get(i);
            f.setAccessible(true);
            Object o = f.get(history);
            statement.setObject(i + 1, o);
        }
        statement.execute();
    }


    @SneakyThrows
    public void createSchemaIfNotExist() {
        Assert.isTrue(StringUtils.isNoneBlank(user));
        Assert.isTrue(StringUtils.isNoneBlank(password));
        Connection connection = getConnection();
        try {
            String replace = userCountSql.replace("${user}", user);
            Statement statement = connection.createStatement();
            statement.execute(replace);
            ResultSet resultSet = statement.getResultSet();
            resultSet.next();
            long count = resultSet.getLong(1);
            if (count > 0) {
                return;
            }
            execSql(connection, createSchemaSql.replace("${user}", user).replace("${password}", password));
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw new RuntimeException(e);
        } finally {
            connection.close();
        }
    }

    @SneakyThrows
    public List<SchemaHistory> getSchemaHistory(String schema) {
        String sql = "select * from ${table}";
        Connection connection = getConnection();
        try {
            connection.setSchema(schema);
            String replace = sql.replace("${table}", schemaHistoryTable);
            Statement statement = connection.createStatement();
            statement.execute(replace);
            ResultSet resultSet = statement.getResultSet();
            ArrayList<SchemaHistory> list = new ArrayList<>();
            while (resultSet.next()) {
                SchemaHistory history = getSchemaHistoryFromResultSet(resultSet);
                list.add(history);
            }
            connection.commit();
            return list;
        } catch (SQLException e) {
            connection.rollback();
            throw new RuntimeException(e);
        } finally {
            connection.close();
        }
    }

    private static SchemaHistory getSchemaHistoryFromResultSet(ResultSet resultSet) throws SQLException {
        SchemaHistory history = new SchemaHistory();
        history.setId(resultSet.getInt("id"));
        history.setDescription(resultSet.getString("description"));
        history.setType(resultSet.getString("type"));
        history.setVersion(resultSet.getString("version"));
        history.setVersion(resultSet.getString("version"));
        history.setVersion(resultSet.getString("version"));
        history.setSuccess(resultSet.getInt("success"));
        history.setExecutionTime(resultSet.getLong("execution_time"));
        history.setInstalledAt(resultSet.getString("installed_at"));
        history.setInstalledBy(resultSet.getString("installed_by"));
        history.setScript(resultSet.getString("script"));
        return history;
    }

    @SneakyThrows
    public void createHistoryTableIfNotExist() {
        Connection connection = getConnection();
        try {
            connection.setSchema(user);
            Statement statement = connection.createStatement();
            String createHistoryTableSql = "create table if not exists ${table}\n" +
                    "(\n" +
                    "\t\"ID\" INT identity(1, 1) not null ,\n" +
                    "\t\"VERSION\" VARCHAR(50) not null ,\n" +
                    "\t\"DESCRIPTION\" VARCHAR(100),\n" +
                    "\t\"TYPE\" VARCHAR(50) not null ,\n" +
                    "\t\"SCRIPT\" VARCHAR(150) not null ,\n" +
                    "\t\"INSTALLED_BY\" VARCHAR(50) not null ,\n" +
                    "\t\"INSTALLED_AT\" VARCHAR(50) not null ,\n" +
                    "\t\"EXECUTION_TIME\" BIGINT not null ,\n" +
                    "\t\"SUCCESS\" INTEGER not null ,\n" +
                    "\tprimary key(\"ID\")\n" +
                    ")\n" +
                    "storage(initial 1, next 1, minextents 1, fillfactor 0)\n" +
                    ";";
            statement.execute(createHistoryTableSql.replace("${table}", schemaHistoryTable));
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw new RuntimeException(e);
        } finally {
            connection.close();
        }

    }

    /**
     * 监测地理空间SYSGEO模式存不存在，进行执行操作
     */
    @SneakyThrows
    public void monitorSYSGEO() {
        Connection conn = getConnection();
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