# 仿真推演Service接口服务

### 项目简介

用频仿真推演系统加载用频装备模型、电波传播模型、环境数据、用频想定等，开展数字仿真，分析武器装备间的电磁兼容情况、敌电子侦扰威胁等，支撑用频规则仿真、用频审查仿真分析、作战概念用频仿真等工作。系统由想定编辑、仿真运行、仿真运行监控、数据管理、效能评估和综合显示模块组成，其模块组成如下图所示

![img.png](docs/image/img.png)

项目相关文档请查看项目下的docs文件夹

### 代码仓库地址
git@192.168.0.8:javagroup/basics/basics_after_end.git
http://192.168.0.8:5000/javagroup/basics/basics_after_end.git

### API 接口文档访问地址

> - Knife4j UI : http://IP:18001/doc.html
> - Swagger : http://IP:18001/swagger-ui/

### 项目文件结构

```
basics_after_end 
   └─Vire-generate                              # 代码生成，根据数据库表结构生产项目Mapper，entity，service，controller等基本代码
   └─Vire-interface                             # 服务接口
       ├─Vire-analyze-interface                 # 静态链路计算服务接口
       ├─Vire-behaviour-interface               # 行为编辑服务接口
       ├─Vire-calculate-interface               # 静态计算服务接口
       ├─Vire-equipment-interface               # 模型设计服务接口
       ├─Vire-grpc-interface                    # grpc远程调用服务
       ├─Vire-minio-interface                   # 分布式文件服务接口
   └─Vire-work-service                          # 业务代码集合
       ├─Vire-gateway-service                   # SpringCloud 网关服务，统一管理服务API
       ├─Vire-equipment-service                 # 模型设计服务，实现原始模型管理，NED文件解析，实列化模型等提供装备与平台模型参数信息
       ├─Vire-behaviour-service                 # 行为编辑服务
       ├─Vire-scenario-service                  # 想定服务，提供想定编辑、想定管理、想定导出等功能
       ├─Vire-minio-service                     # 文件服务，为项目提供所有的文件管理功能
       ├─Vire-mesh-service                      # 网络配置服务
       ├─Vire-situation-service                 # 与引擎通信仿真及态势展示，采用最新命令方式
       ├─Vire-analyze-service                   # 静态链路计算服务边三轮
       ├─Vire-antenna-service                   # 天线服务
       ├─Vire-calculate-service                 # 静态计算服务、覆盖、链路、频谱等边三轮
       ├─Vire-coverage-service                  # 覆盖范围分析
       ├─Vire-linked-service                    # 链路分析服务
       ├─Vire-plan-service                      # 频谱规划服务
       ├─Vire-through-service                   # 通视分析服务
       ├─Vire-commandOld-service                # 仿真控制指令服务，旧版本
       ├─Vire-authentication-service            # 鉴权服务，实现权限认证及权限鉴定
       ├─Vire-propagate-service                 # 传播模型计算服务
       ├─Vire-log-service                       # 日志服务
       ├─Vire-kubernetes-service                # k8sAPI交互服务
       ├─Vire-communication-service             # 仿真模型Socket通信服务
```

### 项目所使用到的依赖   

| 名称          | 功能及说明                      | 版本            | 解决的问题                 |
|-------------|----------------------------|---------------|-----------------------|
| JDK         | 基础运行环境                     | 1.8           |                       |
| SpringBoot  | 快速启动项目开发，为开发提供便捷           | 2.3.9.RELEASE | 提高开发效率                |
| SpringCloud | 微服务全家桶                     | Hoxton.SR10   | 易于部署，扩展，兼容等特点         |
| OpenFeign   | 远程RPC调用框架                  | 2.2.7.RELEASE | RPC远程调用               |
| MybatisPlus | Mybatis插件，便于快速实现CRUD等功能    | 3.4.0         | 提高ORM开发效率             |
| Jetcache    | 提供本地缓存以及远程缓存结合Redis实现分布式缓存 | 2.5.14        | 解决并发访问时数据读取缓慢问题       |
| json        | 提供XML与JSON互转功能             | 20160212      | 解决NED中的XML数据与JSON转换问题 |
| Hutool      | 工具类                        | 5.5.9         | 提高开发效率                |
| Minio       | 文件服务器，提供HTTP形式访问文件         | 8.1.0         | 管理项目中的文件系统            |
| Grpc        | Grpc远程调用框架                 | 1.19.0        | 解决Java与C++远程通信问题      |
| Protobuf    | 序列号框架，高效处理序列化              | 3.11.0        | 解决网络传输问题              |
| RabbitMQ    | 消息队列                       | 3.8.12        | 解决跨项目通信问题             |
| Netty       | 基于Netty实现的websocket        | 4.1.67.Final  | 解决Websocket 推送慢问题     |
| MYSQL       | 数据库                        | 5.7.x         |                       |
| Swagger     | 项目API文档接口规范                | 3.0.0         | 解决API文档问题             |
| NACOS       | 注册中心                       | 2.2.0.1       | 解决euraka停更，配置统一更新问题   |


### Vire-work-service 下的业务服务说明
| 序号  | 服务名                         | 端口          |   类型  | 描述             | 文档                                                                |
|-----|-----------------------------|-------------|------------|----------------|-------------------------------------------------------------------|
| 1   | Vire-gateway-service        | 18001       | http  | 网关服务           | [详细文档](./Vire-work-service/Vire-gateway-service/README.md)        |
| 2   | Vire-equipment-service      | 18002       | http  | 装备服务           | [详细文档](./Vire-work-service/Vire-equipment-service/README.md)      |
| 3   | Vire-behaviour-service      | 18003       | http  | 行为服务           | [详细文档](./Vire-work-service/Vire-behaviour-service/README.md)      |
| 4   | Vire-scenario-service       | 18004       | http  | 想定服务           | [详细文档](./Vire-work-service/Vire-scenario-service/README.md)       |
| 5   | Vire-minio-service          | 18005       | http  | 文件服务           | [详细文档](./Vire-work-service/Vire-minio-service/README.md)          |
| 6   | Vire-mesh-service           | 18006       | http  | 网络配置           | [详细文档](./Vire-work-service/Vire-mesh-service/README.md)           |
| 7   | Vire-authentication-service | 18007       | http  | 鉴权服务           | [详细文档](./Vire-work-service/Vire-authentication-service/README.md) |
| 8   | Vire-situation-service      | 18008,18009 | http  | 与引擎通信仿真及态势展示   | [详细文档](./Vire-work-service/Vire-situation-service/README.md)      |
| 9   | Vire-analyze-service        | 18010       | http  | 静态链路计算服务边三轮    | [详细文档](./Vire-work-service/Vire-analyze-service/README.md)        |
| 10  | Vire-antenna-service        | 18011       | http  | 天线服务           | [详细文档](./Vire-work-service/Vire-antenna-service/README.md)        |
| 11  | Vire-calculate-service      | 18012       | http  | 覆盖、链路、频谱等边三轮   | [详细文档](./Vire-work-service/Vire-calculate-service/README.md)      |
| 12  | Vire-coverage-service       | 18013       | http  | 覆盖范围分析         | [详细文档](./Vire-work-service/Vire-coverage-service/README.md)       |
| 13  | Vire-linked-service         | 18014       | http  | 链路分析服务         | [详细文档](./Vire-work-service/Vire-linked-service/README.md)         |
| 14  | Vire-plan-service           | 18015       | http  | 频谱规划服务         | [详细文档](./Vire-work-service/Vire-plan-service/README.md)           |
| 15  | Vire-through-service        | 18016       | http  | 通视分析服务         | [详细文档](./Vire-work-service/Vire-through-service/README.md)        |
| 16  | Vire-commandOld-service     | 18017       | http  | 仿真控制指令服务       | [详细文档](./Vire-work-service/Vire-command-old-service/README.md)    |
| 17  | Vire-kubernetes-service     | 18018       | http  | k8sAPI交互服务     | [详细文档](./Vire-work-service/Vire-k8s-service/README.md)            |
| 18  | Vire-communication-service  | 18019,18020 | http  | 仿真模型Socket通信服务 | [详细文档](./Vire-work-service/Vire-communication-service/README.md)  |
| 19  | Vire-propagate-service      | 18033       | http  | 传播计算服务         | [详细文档](./Vire-work-service/Vire-propagate-service/README.md)      |


### 项目脚本
Jenkinsfile：Jenkins Pipeline 流水线脚本，其中定义了四个步骤
 - git-clone 拉取代码
 - maven-build Maven 编译脚本
 - docker-build Docker 镜像编译脚本
 - deploy-K8S k8s 自动部署脚本

deploy.yml K8S 部署脚本，定义云平台部署资源，如工作负载，网络服务等脚本

kubectl K8S 部署命令工具 

### 项目打包

```
mvn package -P dev
```

### 项目数据库迁移

[金仓数据库迁移数据说明](docs/pro_doc/KB数据库迁移说明.md)