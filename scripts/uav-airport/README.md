# 旧机场图片迁移到 MinIO

新环境现在由 scenario-service JAR 在启动时自动初始化机场图片，无需携带或执行本目录。本目录保留为可选手工迁移、备份维护工具，可以归档；自动初始化完全不读取本目录。

本工具只迁移仍使用旧图片接口的机场 4、5。不会重建机场、不运行种子脚本、不写点位表，也不会覆盖用户自定义图片。

MinIO 可以理解为项目已有的文件仓库。图片文件放在 MinIO，数据库只保存永久对象路径，浏览器通过已有 `/minioFile/` 代理读取。本工具复用后端包里的 MinIO Java SDK 8.1.0、DM JDBC 8.1.1.193 等依赖；无需安装新依赖、注册账号或连接公网，需要能访问业务数据库和 MinIO。MinIO SDK 免费开源，服务器的账号与存储配置沿用项目现有环境。

## 输入与运行

- `images/airport-4.png`：已清除烘焙红点的珠海底图，SHA-256 为 `b06068f3ea4f19271b6da6ddad4ac529798f130bf61fd98b3bb026a814256dab`。
- `images/airport-5.png`：当前达茂旗底图，SHA-256 为 `4b6e8848a2c8ec05b28ad07c9fd54860ad2d6baeffbf794c0660907b30118ae8`。
- 本目录图片仅供这个可选手工工具使用，不被服务加载。新 JAR 自己携带 src/main/resources/init/uav-airport 中的初始化图片，不依赖这些脚本输入。页面图片仍来自 MinIO，没有恢复 classpath 图片接口。

Windows PowerShell 示例（在仓库根目录运行）：

```powershell
./scripts/uav-airport/Invoke-UavAirportImageMigration.ps1 `
  -ConfigPath ./Vire-work-service/Vire-scenario-service/src/main/resources/application.yml `
  -ServiceJar ./Vire-work-service/Vire-scenario-service/target/Vire-scenario-service-1.0-SNAPSHOT.jar `
  -JdkDirectory 'D:/vire/chanping/dependencies/soft-env/jdk' `
  -BackupDirectory 'E:/vire9yjava/migration-backups/uav-airport-images-20261117'
```

上述命令只保存完整迁移前快照。确认配置和输入后，追加 `-Apply` 才上传并修改数据库。本次工作已获得授权并实际完成迁移。

参数说明：`-ConfigPath` 指定当前环境配置；`-ServiceJar` 提供包含现有依赖的后端部署包；`-JdkDirectory` 指定包含 java、javac 的 JDK；`-BackupDirectory` 指定仓库外的持久快照目录；`-ImagesDirectory` 可选，默认使用本工具目录下 images；`-Apply` 执行上传和条件更新。不要把快照放入 Git。JDK 8 或更高版本可用，本次验证使用 Java 8u281。脚本只准备这个独立工具，不编译业务项目，不修改部署包或配置文件。

配置支持环境变量覆盖：`UAV_MIGRATION_JDBC_URL`、`UAV_MIGRATION_JDBC_USER`、`UAV_MIGRATION_JDBC_PASSWORD`、`UAV_MIGRATION_MINIO_ENDPOINT`、`UAV_MIGRATION_MINIO_ACCESS_KEY`、`UAV_MIGRATION_MINIO_SECRET_KEY`。不要把密钥写入命令参数或提交记录。Spring YAML 中如果使用环境占位符，应通过这些环境变量提供实际值。

脚本将既有依赖提取到系统临时目录，仅生成迁移工具所需 class，不会安装软件。末尾输出临时目录路径，可在迁移结束后自行清理；快照目录必须保留。

## 安全重跑与新环境

1. 查询机场表和点位表所有行、所有列，并保存 before.json；点位生成完整快照哈希。
2. 只匹配机场 4、5 且 IMAGE 精确等于各自旧 `/scenario-service/uav-airport/images/airport-N.png` 的记录。自定义图片、已迁移图片、被删除的机场均跳过。
3. 计算输入 SHA-256，上传到 `scenario-image/uav-airport/airport-N/<sha256>.png`。相同内容使用相同路径，已存在对象只验证，不覆盖。
4. 通过 MinIO 下载和匿名 HTTP 读取分别校验完整内容；两张图均成功后才进入数据库事务。不改变桶权限策略。
5. 锁定目标机场并再次比较全部快照，防止上传期间发生的编辑被覆盖。仅执行 `UPDATE ... SET IMAGE=? WHERE ID=? AND IMAGE=旧值`。
6. 提交前验证点位全表原样一致、机场只有授权 IMAGE 发生变化。失败则回滚。上传成功但数据库失败时，对象可留存供安全重试，原数据库保留。
7. 保存 after.json 和 report.json。再次执行时更新数为 0，不重置任何配置，也不会补回已删除点位。

正常部署新环境时，新的 scenario-service JAR 会先完成原建表迁移，再由 UavAirportImageInitializer 自动上传和条件更新图片，无需运行本工具。首次启动前应确保 MinIO 以及项目现有 scenario-image 公开读策略已就绪；上传或校验失败会停止本次启动，保留原图片字段，重启可安全重试。

如果维护旧版本或需要独立快照，再选择运行本工具。历史 SQL 不改写。工具使用标准 JDBC 查询和条件更新；本次已在实际 DM 验证，MySQL 环境应使用对应驱动、业务库并先做环境验证。

## 本次实际结果（2026-11-17）

实际 DM 库：EWX_CLOUD_SCENARIO，DM 8.1.2.84。已上传两个对象、条件更新两条 IMAGE。对象路径如下，查询统一返回 `/minioFile/` 加对应路径：

```text
scenario-image/uav-airport/airport-4/b06068f3ea4f19271b6da6ddad4ac529798f130bf61fd98b3bb026a814256dab.png
scenario-image/uav-airport/airport-5/4b6e8848a2c8ec05b28ad07c9fd54860ad2d6baeffbf794c0660907b30118ae8.png
```

快照目录：`E:/vire9yjava/migration-backups/uav-airport-images-20261117`。实际更新报告：`2026-11-17T03-20-06.984Z-3f0786fd-860e-4b88-b9ba-e4449f6e73cc-report.json`。

迁移前后四条点位的完整快照 SHA-256 均为 `86b28d27a3ee33bfc3351db33539871ef86443444fa54f0ef5c92d1116b90c15`，所有点位字段精确一致；机场 ID、名称、IATA、地形目录、初始化标记等所有非 IMAGE 字段完全一致。

四项针对性集成测试全部通过，包含三种上传路径统一入库、用户自定义代理地址兼容、临时签名URL拒绝、旧图片接口移除及原点位保存回滚。通过上面的 PowerShell 入口实际重跑迁移，待迁移图片与更新数均为 0，全部点位快照哈希仍一致。

实际 MinIO proxyUrl 接口已返回正确代理路径；前端 30020 端口的两张 `/minioFile/...` 图片匿名读取均 HTTP 200 且 SHA-256 一致。直接请求当前旧服务机场列表和详情因未带登录凭据返回 401，没有把它算成接口验证通过。旧服务已有的 scenario-image 路径转换可兼容这次数据库更新。

数据库和 MinIO 迁移已生效。当前服务未停止或重启；统一入库存储和移除 classpath 图片接口的代码需要部署本次新包并重启 scenario-service 后生效。业务接口字段保持不变。
