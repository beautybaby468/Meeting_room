# 基于 Spring Boot 的会议室预定系统

一个面向校园/企业场景的会议室预定管理系统。普通用户可浏览会议室、提交预定、查看 schedule、管理个人预定；管理员负责会议室维护、预定审核、公告管理与操作日志查看。系统对"同一会议室同一时段重复预定"做了严格的冲突校验。

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 后端框架 | Spring Boot 3.2.5 |
| 开发语言 | Java 21 |
| 持久层 | MyBatis-Plus + MyBatis-Spring 3.0.3 |
| 数据库 | MySQL 8.0 |
| 连接池 | Druid（druid-spring-boot-3-starter） |
| 模板引擎 | Thymeleaf 3.1.2.RELEASE |
| 安全 | spring-security-crypto（BCrypt 密码加密） |
| 参数校验 | spring-boot-starter-validation |
| 构建工具 | Maven |
| 前端 | HTML / Bootstrap / JavaScript（Thymeleaf 服务端渲染） |

## 功能模块

**普通用户**

- 注册登录、密码找回（密保问题）、个人资料与头像维护
- 会议室列表浏览、条件查询、详情查看，查看会议室日程安排（schedule）
- 提交预定申请，查看自己的预定记录，取消预定（每周取消次数受限）
- 站内通知查看、附件下载、预定到期自动完成

**管理员**

- 会议室增删改查、启用/停用切换
- 预定审核（通过 / 驳回）
- 公告发布与管理
- 操作日志查询、数据统计（按会议室聚合）

## 数据库设计

数据库名：`meeting_room`，初始化脚本见 `sql/init.sql`，升级脚本见 `sql/upgrade.sql`。

| 数据表 | 说明 |
| --- | --- |
| `user` | 用户信息，含角色（普通用户 / 管理员）、密保、头像等 |
| `meeting_room` | 会议室信息，含容量、启用状态等 |
| `meeting_book` | 预定记录，含起止时间、审核状态、占用状态等 |
| `notice` | 站内公告 |
| `operation_log` | 操作日志 |

## 环境要求

- JDK 21
- MySQL 8.0
- Maven 3.x

## 本地运行

1. **初始化数据库**：在 MySQL 中创建 `meeting_room` 数据库，按顺序执行 `sql/init.sql` 和 `sql/upgrade.sql`。

2. **修改配置**：编辑 `src/src/main/resources/application.yml`，按本地环境调整数据源连接信息：

   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/meeting_room?...
       username: root
       password: 输入自己的数据库密码
   ```

3. **启动应用**（在 `src/` 目录下执行）：

   ```bash
   mvn spring-boot:run
   ```

   或打包后运行：

   ```bash
   mvn clean package
   java -jar target/meeting-room-1.0.0.jar
   ```

4. **访问系统**：将文件下载到本地后，浏览器打开 <http://localhost:8080>。

   - Druid 监控页：<http://localhost:8080/druid/index.html>（默认账号 `admin` / `admin`）
   - 应用登录账号由 `DataInitializer` 启动时自动初始化，初始账号与密码见该类源码。

## 业务参数配置

`application.yml` 中的 `business` 节点集中管理业务参数，避免硬编码：

```yaml
business:
  max-capacity: 500          # 会议室容量上限
  time-range:
    start: "08:00"           # 每天最早可选时间
    end: "20:00"             # 每天最晚可选时间
  time-step: 30              # 预定时长步长（分钟）
  max-cancels-per-week: 3    # 每周最多取消预定次数
```

前端预定页面按上述 `time-range` 与 `time-step` 限制时间选择范围，仅允许选择 08:00–20:00 且按步长对齐的时间。

## 核心设计说明

- **冲突校验**：采用半开区间重叠判断公式 `start < 新end && end > 新start`，在"提交预定"与"管理员审核"两个环节分别校验，并将校验与写操作纳入同一事务保证原子性；`meeting_book` 表建立 `(room_id, start_time)` 联合索引优化查询，杜绝同一会议室同一时段的重复预定。
- **权限控制**：基于 Session 的登录拦截器（`/admin/**` 需管理员权限），区分普通用户与管理员两类角色。
- **统一响应与异常处理**：`Result` 统一返回体 + `@ControllerAdvice` 全局异常处理，区分 Ajax 请求与页面请求。
- **安全**：BCrypt 加密存储密码；业务参数外置；文件上传与附件下载做越权校验。
- **定时任务**：自动将已结束的预定更新为完成状态。

## 项目结构

```
Meeting_room/
├── sql/                        # 数据库初始化与升级脚本
│   ├── init.sql
│   └── upgrade.sql
├── src/                        # Maven 工程根目录
│   └── src/main/
│       ├── java/com/example/meetingroom/
│       │   ├── common/         # 统一返回体、异常、状态码
│       │   ├── config/         # 配置类（拦截器、数据初始化、定时任务等）
│       │   ├── controller/     # 控制层（含 admin 子包）
│       │   ├── dto/            # 数据传输对象
│       │   ├── entity/         # 实体类
│       │   ├── interceptor/    # 登录拦截器
│       │   ├── mapper/         # MyBatis-Plus Mapper
│       │   ├── service/        # 服务层（含 impl）
│       │   └── util/           # 工具类
│       └── resources/
│           ├── templates/      # Thymeleaf 页面
│           └── application.yml
└── README.md
```
