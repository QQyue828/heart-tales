# 心灵物语 · AI 情绪陪伴后端

基于 **RuoYi 3.9.2** 二次开发的心理陪伴平台后端，在其权限体系之上新增独立业务模块 `hearttales`：多会话 AI 对话、流式回复（SSE）、人设模板管理与用量统计。

## 技术栈

- Java 17 + Spring Boot 3.5.11（RuoYi 3.9.2 脚手架）
- MyBatis（XML Mapper）+ MySQL 8 / Druid 连接池
- Spring Security + JWT（RuoYi 原生登录与权限注解 `@ss.hasPermi`）
- 火山方舟（Ark）大模型 HTTP 接口，支持 SSE 流式输出与停止生成
- Redis 缓存会话与令牌

## 业务模块（`hearttales/`）

| 控制器 | 接口前缀 | 说明 |
| --- | --- | --- |
| `chatController` | `/hearttales/chat` | `/send` 发起对话（流式返回）、`/stop` 中断当前生成 |
| `conversationController` | `/hearttales/conversation` | 会话列表、新建会话 |
| `messageController` | `/hearttales/message` | 按会话拉取历史消息 |
| `personaTemplateController` | `/hearttales/persona` | 人设模板增删改查 |
| `adminController` | `/hearttales/admin` | 每日使用时长、活跃用户 Top10 等运营统计 |

实体：`HtConversation`、`HtMessage`、`HtPersonaTemplate`；配置入口 `ArkServiceConfig` 与 `HearttablesAIProperties`。

## 目录结构

```
hearttales/          # 自建业务模块（controller / service / mapper / domain）
ruoyi-admin/         # 启动模块与配置文件（application*.yml）
ruoyi-common/ ruoyi-framework/ ruoyi-system/ ruoyi-quartz/ ruoyi-generator/
sql/                 # ry_*.sql（RuoYi 基础表）、quartz.sql
```

## 本地运行

1. 建库并导入 `sql/` 下的脚本（RuoYi 基础表；`hearttales` 业务表需按实体自行建表）。
2. 配置环境变量（**不要**把真实值写回配置文件）：

```bash
export DB_PASSWORD=your-db-password
export TOKEN_SECRET=your-long-random-secret
export ARK_API_KEY=your-ark-api-key
export ARK_ENDPOINT_ID=your-endpoint-id
export ARK_MODEL=your-endpoint-id
export DRUID_PASSWORD=your-druid-console-password
```

3. 启动：

```bash
mvn clean package -DskipTests
java -jar ruoyi-admin/target/ruoyi-admin.jar
```

默认端口 8080，Druid 监控台 `/druid`。

## 配置说明

仓库中的敏感项已全部改为 `${ENV:默认值}` 占位：

| 配置项 | 位置 | 环境变量 |
| --- | --- | --- |
| 数据库密码 | `application-druid.yml` | `DB_PASSWORD` |
| JWT 令牌密钥 | `application.yml` `token.secret` | `TOKEN_SECRET` |
| 方舟 api-key | `application.yml` `hearttables.api-key` | `ARK_API_KEY` |
| 方舟 endpoint-id | `application.yml` `hearttables.endpoint-id` | `ARK_ENDPOINT_ID` |
| Druid 控制台密码 | `application-druid.yml` | `DRUID_PASSWORD` |

## 说明

- 本项目为软著 / 课程实践作品，权限点沿用 RuoYi 的 `hearttales:*:*` 自定义权限串。
- 开发文档目录（RuoYi 原始手册）未纳入仓库。
