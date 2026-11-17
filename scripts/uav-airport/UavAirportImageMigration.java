import com.fasterxml.jackson.databind.ObjectMapper;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.errors.ErrorResponseException;
import org.yaml.snakeyaml.Yaml;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.*;
import java.security.MessageDigest;
import java.sql.*;
import java.time.Instant;
import java.util.*;

/**
 * 独立部署迁移工具，不注册为服务组件，不提供图片HTTP接口。
 * 参数：scenario配置YAML、图片输入目录、快照输出目录、可选--apply。
 * 不带--apply时只保存快照；连接配置可用UAV_MIGRATION_*环境变量覆盖。
 */
public class UavAirportImageMigration {
    private static final String BUCKET = "scenario-image";
    private static final String OLD_PREFIX = "/scenario-service/uav-airport/images/airport-";
    private static final ObjectMapper JSON = new ObjectMapper();

    public static void main(String[] args) throws Exception {
        if (args.length < 3 || args.length > 4 || (args.length == 4 && !"--apply".equals(args[3]))) {
            throw new IllegalArgumentException("参数：<scenario配置.yml> <图片目录> <快照输出目录> [--apply]");
        }
        Map<String, Object> config;
        try (InputStream in = Files.newInputStream(Paths.get(args[0]))) {
            config = new Yaml().load(in);
        }
        String url = setting(config, "JDBC_URL", "spring", "datasource", "url");
        String user = setting(config, "JDBC_USER", "spring", "datasource", "username");
        String password = setting(config, "JDBC_PASSWORD", "spring", "datasource", "password");
        Path backup = Paths.get(args[2]).toAbsolutePath();
        Files.createDirectories(backup);
        String run = Instant.now().toString().replace(':', '-') + "-" + UUID.randomUUID();
        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            Map<String, Object> before = snapshot(connection);
            write(backup.resolve(run + "-before.json"), before);
            String beforeHash = hash(JSON.writeValueAsBytes(before.get("points")));
            List<Map<String, String>> candidates = candidates(before);
            System.out.println("迁移前快照已保存：机场=" + rows(before, "airports").size()
                    + "，点位=" + rows(before, "points").size() + "，待迁移图片=" + candidates.size());
            System.out.println("点位完整快照SHA256=" + beforeHash);
            if (args.length == 3) {
                System.out.println("仅保存快照；追加--apply才会上传和条件更新IMAGE。");
                return;
            }
            Map<String, String> replacements = new LinkedHashMap<>();
            List<Map<String, String>> objects = new ArrayList<>();
            if (!candidates.isEmpty()) {
                String endpoint = setting(config, "MINIO_ENDPOINT", "minio", "endpoint");
                MinioClient minio = MinioClient.builder().endpoint(endpoint)
                        .credentials(setting(config, "MINIO_ACCESS_KEY", "minio", "access-key"),
                                setting(config, "MINIO_SECRET_KEY", "minio", "secret-key")).build();
                for (Map<String, String> airport : candidates) {
                    String id = airport.get("ID");
                    Path input = Paths.get(args[1]).resolve("airport-" + id + ".png");
                    byte[] bytes = Files.readAllBytes(input);
                    String digest = hash(bytes);
                    if ("4".equals(id) && !digest.equals("b06068f3ea4f19271b6da6ddad4ac529798f130bf61fd98b3bb026a814256dab")) {
                        throw new IllegalStateException("珠海迁移输入不是确认过的干净底图，停止迁移");
                    }
                    String object = "uav-airport/airport-" + id + "/" + digest + ".png";
                    boolean exists = true;
                    try {
                        minio.statObject(StatObjectArgs.builder().bucket(BUCKET).object(object).build());
                    } catch (ErrorResponseException e) {
                        if (!"NoSuchKey".equals(e.errorResponse().code()) && !"NoSuchObject".equals(e.errorResponse().code())) {
                            throw e;
                        }
                        exists = false;
                    }
                    if (!exists) {
                        try (InputStream in = new ByteArrayInputStream(bytes)) {
                            minio.putObject(PutObjectArgs.builder().bucket(BUCKET).object(object)
                                    .stream(in, bytes.length, -1).contentType("image/png").build());
                        }
                    }
                    try (InputStream in = minio.getObject(GetObjectArgs.builder().bucket(BUCKET).object(object).build())) {
                        require(digest.equals(hash(read(in))), "MinIO对象内容校验失败，数据库未更新");
                    }
                    // 与已有scenario-image公开读策略保持一致，确认浏览器无需签名即可读取。
                    HttpURLConnection http = (HttpURLConnection) new URL(endpoint.replaceAll("/+$", "")
                            + "/" + BUCKET + "/" + object).openConnection();
                    http.setConnectTimeout(10000);
                    http.setReadTimeout(15000);
                    try {
                        require(http.getResponseCode() == 200, "MinIO匿名图片读取失败，数据库未更新");
                        try (InputStream in = http.getInputStream()) {
                            require(digest.equals(hash(read(in))), "公开图片内容校验失败，数据库未更新");
                        }
                    } finally {
                        http.disconnect();
                    }
                    String path = BUCKET + "/" + object;
                    replacements.put(id, path);
                    Map<String, String> info = new LinkedHashMap<>();
                    info.put("airportId", id);
                    info.put("objectPath", path);
                    info.put("image", "/minioFile/" + path);
                    info.put("sha256", digest);
                    objects.add(info);
                    System.out.println("已验证永久对象：" + path + "，SHA256=" + digest);
                }
            }
            // 两张图都上传且验证成功后，才进入数据库事务；不调用任何点位保存或种子逻辑。
            connection.setAutoCommit(false);
            Map<String, Object> after;
            try {
                for (Map<String, String> airport : candidates) {
                    try (PreparedStatement lock = connection.prepareStatement(
                            "SELECT ID FROM SXD_UAV_AIRPORT WHERE ID=? FOR UPDATE")) {
                        lock.setString(1, airport.get("ID"));
                        try (ResultSet result = lock.executeQuery()) {
                            require(result.next(), "机场已被并发删除，保留原数据库并停止迁移");
                        }
                    }
                }
                require(before.equals(snapshot(connection)), "数据库在上传期间发生变化，保留并发编辑并停止迁移，请重试");
                for (Map<String, String> airport : candidates) {
                    try (PreparedStatement update = connection.prepareStatement(
                            "UPDATE SXD_UAV_AIRPORT SET IMAGE=? WHERE ID=? AND IMAGE=?")) {
                        update.setString(1, replacements.get(airport.get("ID")));
                        update.setString(2, airport.get("ID"));
                        update.setString(3, airport.get("IMAGE"));
                        require(update.executeUpdate() == 1, "图片已被并发编辑，回滚本次更新");
                    }
                }
                after = snapshot(connection);
                require(rows(before, "points").equals(rows(after, "points")), "点位快照不一致，回滚");
                List<Map<String, String>> expected = new ArrayList<>();
                for (Map<String, String> airport : rows(before, "airports")) {
                    Map<String, String> row = new LinkedHashMap<>(airport);
                    if (replacements.containsKey(row.get("ID"))) {
                        row.put("IMAGE", replacements.get(row.get("ID")));
                    }
                    expected.add(row);
                }
                require(expected.equals(rows(after, "airports")), "机场除授权IMAGE外出现变化，回滚");
                connection.commit();
            } catch (Exception e) {
                connection.rollback();
                throw e;
            }
            write(backup.resolve(run + "-after.json"), after);
            Map<String, Object> report = new LinkedHashMap<>();
            report.put("updatedImages", objects);
            report.put("pointsBeforeSha256", beforeHash);
            report.put("pointsAfterSha256", hash(JSON.writeValueAsBytes(after.get("points"))));
            report.put("allPointRowsIdentical", true);
            report.put("allOtherAirportFieldsIdentical", true);
            write(backup.resolve(run + "-report.json"), report);
            System.out.println("迁移完成：条件更新IMAGE=" + replacements.size()
                    + "；所有点位及机场其他字段逐项完全一致。快照目录=" + backup);
        }
    }

    static List<Map<String, String>> candidates(Map<String, Object> snapshot) {
        List<Map<String, String>> result = new ArrayList<>();
        for (Map<String, String> airport : rows(snapshot, "airports")) {
            String id = airport.get("ID");
            if (("4".equals(id) || "5".equals(id)) && (OLD_PREFIX + id + ".png").equals(airport.get("IMAGE"))) {
                result.add(airport);
            }
        }
        return result;
    }

    static Map<String, Object> snapshot(Connection connection) throws SQLException {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("airports", table(connection, "SXD_UAV_AIRPORT"));
        result.put("points", table(connection, "SXD_UAV_AIRPORT_POINT"));
        return result;
    }

    private static List<Map<String, String>> table(Connection connection, String table) throws SQLException {
        List<Map<String, String>> rows = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT * FROM " + table + " ORDER BY ID")) {
            ResultSetMetaData metadata = result.getMetaData();
            while (result.next()) {
                Map<String, String> row = new LinkedHashMap<>();
                for (int i = 1; i <= metadata.getColumnCount(); i++) {
                    row.put(metadata.getColumnLabel(i).toUpperCase(Locale.ROOT), result.getString(i));
                }
                rows.add(row);
            }
        }
        return rows;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, String>> rows(Map<String, Object> snapshot, String key) {
        return (List<Map<String, String>>) snapshot.get(key);
    }

    @SuppressWarnings("unchecked")
    private static String setting(Map<String, Object> config, String name, String... keys) {
        String override = System.getenv("UAV_MIGRATION_" + name);
        if (override != null && !override.trim().isEmpty()) {
            return override;
        }
        Object value = config;
        for (String key : keys) {
            value = value instanceof Map ? ((Map<String, Object>) value).get(key) : null;
        }
        if (value == null || value.toString().contains("${")) {
            throw new IllegalArgumentException("请在配置文件或UAV_MIGRATION_" + name + "环境变量中提供连接参数");
        }
        return value.toString();
    }

    private static byte[] read(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int count;
        while ((count = in.read(buffer)) != -1) {
            out.write(buffer, 0, count);
        }
        return out.toByteArray();
    }

    static String hash(byte[] bytes) throws Exception {
        StringBuilder result = new StringBuilder();
        for (byte value : MessageDigest.getInstance("SHA-256").digest(bytes)) {
            result.append(String.format("%02x", value & 0xff));
        }
        return result.toString();
    }

    private static void write(Path path, Object value) throws IOException {
        Files.write(path, JSON.writerWithDefaultPrettyPrinter().writeValueAsBytes(value), StandardOpenOption.CREATE_NEW);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
