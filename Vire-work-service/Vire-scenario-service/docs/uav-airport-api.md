# 无人机机场和手动点位接口

原机场数据由前端写死，无法保存新增机场与点位。本次在 scenario-service 中增加独立数据库表，不使用通用 `AIRPORT_LIBRARY`。

## 接口

经过网关时前缀为 `/scenario-service/uav-airport`，直连 scenario-service 时为 `/uav-airport`。沿用现有登录鉴权与 `Result` 返回结构。

| 方法 | 相对路径 | 请求 | 返回 data |
| --- | --- | --- | --- |
| GET | 空路径 | 无 | `Airport[]`，每个机场包含 points |
| GET | `/{id}` | 无 | 完整 Airport |
| POST | 空路径 | name、nameEn、image 必填；iataCode、terrainDirectory 可选 | 新建 Airport，points 为 `[]` |
| PUT | `/{id}/points` | `{ "points": Point[] }` | 保存后的完整 Airport |

列表不分页。所有 ID 均为字符串；旧机场保留 `"4"`、`"5"`，旧点位改为全局唯一的 `"4-1"`、`"4-2"`、`"5-1"`、`"5-2"`。新机场和新点位使用 UUID 字符串。

```json
{
  "id": "4",
  "name": "珠海机场",
  "nameEn": "Zhuhai Jinwan Airport",
  "image": "/minioFile/scenario-image/uav-airport/airport-4/b06068f3ea4f19271b6da6ddad4ac529798f130bf61fd98b3bb026a814256dab.png",
  "iataCode": "ZUH",
  "terrainDirectory": "zuh",
  "points": [{
    "id": "4-1",
    "pointNo": 1,
    "name": "点位1",
    "longitude": 113.3652034,
    "latitude": 21.9958839,
    "altitude": 5,
    "altitudeReference": "msl",
    "heading": 44,
    "imagePosition": { "x": 40.9048, "y": 72.2821 },
    "groundStation": {
      "longitude": 113.3645057,
      "latitude": 21.9965086,
      "altitude": 5,
      "altitudeReference": "msl",
      "heading": 44
    }
  }]
}
```

`groundStation` 可以省略或传 `null`，返回时为 `null`。一旦填写，五个位置字段都必须提供；后端不会复制无人机坐标。新机场可以没有地形目录，前端应跳过地形切换。部署需要地面站时，由前端阻止缺少地面站配置的部署。

## 保存规则

- 点位整组保存：已有点位必须提交原 ID，新增点位不传 ID 或传 `null`，遗漏的旧点位删除。`points: []` 清空该机场点位，缺少 points 会报参数错误。
- pointNo 必须从 1 开始连续且不重复，按 pointNo 排序返回。重复 ID、不属于当前机场或不存在的点位 ID 都拒绝。
- 中文名、英文名、点位名必填，最多 200 字符；image 最多 2000 字符，IATA 最多 20 字符，地形目录最多 200 字符。
- 经纬度范围分别为 `[-180,180]`、`[-90,90]`，高度必须是有限数，航向为 `[0,360)`，高度参考只能是 `agl` 或 `msl`。
- imagePosition 必填，x/y 为 `[0,100]` 的有限数。图片位置和地理坐标独立保存，没有图片边界配置和坐标换算。
- 同一机场的保存通过数据库行锁串行执行；完整校验后，在一个事务内按机场替换点位并保留已提交 ID。任何写入失败，删除和已经插入的点位一起回滚。并发保存以最后完成的整组配置为准。

## 图片

上传继续使用 `POST /scenario-service/scenario/uploadImage`，multipart 字段名为 `file`。机场图片统一存入现有 `scenario-image` MinIO 桶。

新建机场接受上传返回的 `scenario-image/...`、`/scenario-image/...` 或前端代理 `/minioFile/scenario-image/...`，数据库统一保存不含代理前缀的永久对象路径，查询返回 `/minioFile/scenario-image/...`，前端直接用于 img。兼容用户已保存的其他 MinIO 桶代理图片和永久 HTTP(S) 图片地址；拒绝保存带签名参数的临时 URL。

旧机场的两张图片已实际迁移到 MinIO，服务不再提供 classpath 图片接口，也不再打包运行时机场图片。当前干净底图只作为独立迁移工具输入保留在仓库 `scripts/uav-airport/images/`，不依赖前端源码。首次部署时，在原建表迁移之后运行该工具，详见仓库 `scripts/uav-airport/README.md`。没有修改已执行的历史建表 SQL。

## 数据库迁移

- 新表：`SXD_UAV_AIRPORT`、`SXD_UAV_AIRPORT_POINT`；点位具有机场外键、机场内序号唯一约束和坐标范围约束。
- DM 自动迁移：`src/main/resources/db/migration/dm/scenario/V26.11.16.001__uav_airport.sql`，沿用现有迁移器与 schema_history。
- MySQL 脚本：`src/main/resources/db/migration/mysql/scenario/V26.11.16.001__uav_airport.sql`，使用 InnoDB 和 utf8mb4。MySQL 环境由部署人员选定业务库执行该文件；现有自动迁移器包含 DM 专用逻辑，不能只改 sqlPath 就声称支持 MySQL 自动迁移。MySQL 8.0.16 之前不会强制执行 CHECK，应用层仍执行相同校验。
- 只导入珠海、达茂旗两个启用机场和四个点位。原来整段注释的另三个机场不导入。
- 种子完整资料保存在 `src/test/resources/uav-airport/seed.json`，保留原坐标、图片百分比、地面站、IATA 和地形目录。
- 表的创建和种子写入均可重复执行。内部 SEED_INITIALIZED 标记使首次导入完成后，不再覆盖机场与点位编辑，也不补回用户删掉的点位；新建机场默认已完成初始化。

本次已连接本机 DM 8.1.2.84 的 EWX_CLOUD_SCENARIO 库，实际执行迁移并写入成功历史，确认两个机场、四个点位。MySQL 脚本未在真实 MySQL 库执行验证。

## 验证与生效

现有 Spring Boot 2.3.9.RELEASE 负责接收 HTTP 请求，MyBatis-Plus 3.4.2 负责读写数据库；DM JDBC 8.1.1.193 负责连接达梦数据库。它们都是项目已有依赖，本次没有安装工具或新增依赖、修改依赖配置。针对性测试使用现有 JUnit 5.6.3 和 Mockito 3.3.3，不需要额外账号或联网。

`UavAirportServiceIntegrationTest` 使用真实数据库、MyBatis 和 Spring 事务代理，验证整组保存、ID 保留与序号交换、图片和经纬度独立、跨机场隔离、异常回滚、参数边界、HTTP 返回结构、永久图片地址入库和旧图片接口移除。测试只操作随机创建的机场，并按 ID 清理。设置 `UAV_AIRPORT_TEST_URL`、`UAV_AIRPORT_TEST_USER`、`UAV_AIRPORT_TEST_PASSWORD` 后显式运行该测试；未设置时跳过。

本次四项集成测试全部通过。另在隔离表验证迁移重复执行保留编辑与已删点位，并核对实际种子所有字段（浮点容差 1e-12）、两张图片的 SHA-256 与唯一成功迁移历史；测试机场、点位和隔离表均已清理。

没有执行整库编译、类型检查或前端检查。针对性验证仅准备本次新增 Java 文件和测试所需的类，使用 Java 8u281，与项目 Java 8 目标版本一致。

2026-11-17 已实际上传两张图片并通过 MinIO 下载、匿名 HTTP 及前端 30020 端口 /minioFile 代理校验，条件更新真实 DM 库中两条 IMAGE。迁移前后所有点位行和机场其他字段完全一致。完整快照和报告位于 E:/vire9yjava/migration-backups/uav-airport-images-20261117，未进入 Git。

当前运行的旧服务未停止或重启。它已支持 scenario-image 对象路径，其调用的实际 MinIO proxyUrl 接口返回正确代理地址，两张代理图片均匿名 HTTP 200 且 SHA-256 一致。直接请求旧服务机场列表/详情因未携带登录凭据返回 401，未冒充成功登录接口验证。本次统一入库存储及移除旧图片接口的代码需部署新包并重启 scenario-service 后生效，已迁移图片本身现在即可通过代理访问。
