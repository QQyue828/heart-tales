# 心灵物语 Heart Tales · AI 情绪陪伴平台（后端）

![Java](https://img.shields.io/badge/Java-17-007396?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?logo=springboot&logoColor=white)
![RuoYi](https://img.shields.io/badge/RuoYi-3.9.2-blue)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![Volcengine Ark](https://img.shields.io/badge/LLM-火山方舟%20Ark-00A0E9)
![License](https://img.shields.io/badge/License-MIT-green)

> 基于开源脚手架 **RuoYi（若依）3.9.2** 二次开发的 AI 情绪陪伴后端服务：用户可以选择不同人格模板的 AI 陪伴角色进行多轮对话，系统会保存会话与消息，并提供人格模板管理、对话手动中止以及运营统计等能力。

---

## ✨ 功能特性

- **AI 情绪陪伴对话**：根据会话所绑定的人格模板拼装系统提示词，调用火山方舟（Volcengine Ark）大模型生成回复，并记录本次使用的提示词版本（`promptVersion`）。
- **会话与消息管理**：每个用户拥有多个会话（`ht_conversation`），每个会话包含多条用户 / AI 消息（`ht_message`），支持创建会话、查询会话列表与消息列表。
- **人格模板管理**：可配置多个 AI 角色的人格模板（模板名称、编码、系统提示词、提示词版本、启用状态），支持增删改查，便于运营人员调整 AI 的说话风格。
- **生成过程可中止**：AI 生成过程中用户可主动结束本次回复，服务端通过 `RunningChat` + `ConcurrentHashMap` 记录运行中的对话线程并中断，返回「已手动终止」。
- **运营统计**：按时间范围统计每日使用分钟数（`daily-minutes`）与使用时长 Top10 用户（`user-top10`）。
- **权限与安全**：沿用 RuoYi 的 Spring Security + JWT 认证体系，接口通过 `@PreAuthorize("@ss.hasPermi('hearttales:...')")` 进行细粒度权限控制。
- **扩展性预留**：消息表已预留 `voice_url`（语音消息）与 `risk_level`（风险分级）字段，为后续语音陪伴与心理危机识别留出空间。

## 🛠 技术栈

| 类别 | 技术 |
| --- | --- |
| 基础框架 | RuoYi 3.9.2 多模块架构、Java 17、Spring Boot 3.5.11 |
| 持久层 | MyBatis（XML Mapper）+ MyBatis-Plus 风格分页、MySQL 8、Druid 连接池 |
| 认证授权 | Spring Security、JWT（RuoYi TokenService） |
| 大模型 | 火山方舟 Ark SDK（`com.volcengine.ark.runtime`），OpenAI 兼容 Chat Completions |
| 工具 | Hutool、Fastjson2、Quartz（RuoYi 内置） |

## 📐 请求流程

```text
客户端（携带 Authorization: Bearer <token>）
   │  POST /hearttales/chat/send  { conversationId, content }
   ▼
RuoYi JWT 过滤器 → ChatController → HearttalesAiServiceImpl.chat()
   ├─ 校验会话归属、读取人格模板与提示词版本
   ├─ 保存用户消息到 ht_message
   ├─ 注册 RunningChat（记录当前线程，支持 /chat/stop 中断）
   ├─ 调用火山方舟 ArkService 同步生成回复（异常时返回兜底文案）
   └─ 保存 AI 消息到 ht_message，更新会话时间，返回 AjaxResult
   ▼
{ "conversationId": 1, "reply": "……", "stopped": false, "promptVersion": 1 }
```

> ⚠️ 当前回复为**同步返回**：服务端等待大模型生成完整回复后一次性返回，并非流式逐字输出；流式化为 Roadmap 中的待办事项。

## 📁 项目结构

```text
heart-tales/
├── pom.xml                       # 多模块父工程
├── sql/                          # RuoYi 系统表与 Quartz 表脚本
├── ruoyi-admin/                  # 启动模块（配置、Controller 入口）
├── ruoyi-common/ ruoyi-framework/ ruoyi-system/ ruoyi-generator/ ruoyi-quartz/
└── hearttales/                   # 业务模块：AI 情绪陪伴
    ├── src/main/java/com/ruoyi/hearttables/
    │   ├── config/               # ArkServiceConfig、HearttablesAIProperties（绑定 hearttales.ai.*）
    │   ├── controller/           # chatController、conversationController、messageController、
    │   │                         # personaTemplateController、adminController
    │   ├── domain/               # HtConversation、HtMessage、HtPersonaTemplate、RunningChat
    │   ├── mapper/               # 三个业务 Mapper 接口
    │   └── service/ + service/impl/   # 对话、会话、消息、人格模板与 AI 调用实现
    └── src/main/resources/mapper/     # 对应 MyBatis XML
```

## 🚀 快速开始

### 环境要求

- JDK 17、Maven 3.8+
- MySQL 8.x
- Redis 5+（RuoYi 的缓存与 Token 依赖 Redis）
- 火山方舟 API Key 及推理接入点（[火山方舟控制台](https://console.volcengine.com/ark)）

### 1. 初始化数据库

1. 新建数据库并执行 `sql/` 下的 RuoYi 基础脚本：`ry_20260417.sql`、`quartz.sql`。
2. 创建 `hearttales` 业务表（仓库暂未附带脚本，可参考下方参考 DDL）。

<details>
<summary>参考建表脚本（按 domain 实体整理，字段类型为常见取值，可按需调整）</summary>

```sql
CREATE TABLE `ht_persona_template` (
  `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `template_name`   VARCHAR(100) NOT NULL                COMMENT '模板名称',
  `template_code`   VARCHAR(64)  NOT NULL                COMMENT '模板编码',
  `system_prompt`   TEXT         NOT NULL                COMMENT '系统提示词',
  `prompt_version`  INT          DEFAULT 1               COMMENT '提示词版本',
  `status`          CHAR(1)      DEFAULT '0'             COMMENT '状态（0正常 1停用）',
  `remark`          VARCHAR(500)                         COMMENT '备注',
  `create_by`       VARCHAR(64)                          COMMENT '创建者',
  `create_time`     DATETIME                             COMMENT '创建时间',
  `update_by`       VARCHAR(64)                          COMMENT '更新者',
  `update_time`     DATETIME                             COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='人格模板表';

CREATE TABLE `ht_conversation` (
  `id`                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`             BIGINT       NOT NULL                COMMENT '用户ID',
  `title`               VARCHAR(200)                         COMMENT '会话标题',
  `persona_template_id` BIGINT                               COMMENT '人格模板ID',
  `status`              CHAR(1)      DEFAULT '0'             COMMENT '会话状态',
  `first_message_time`  DATETIME                             COMMENT '首条消息时间',
  `last_message_time`   DATETIME                             COMMENT '最后消息时间',
  `create_time`         DATETIME                             COMMENT '创建时间',
  `update_time`         DATETIME                             COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会话表';

CREATE TABLE `ht_message` (
  `id`              BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `conversation_id` BIGINT      NOT NULL                COMMENT '会话ID',
  `user_id`         BIGINT      NOT NULL                COMMENT '用户ID',
  `role`            VARCHAR(16) NOT NULL                COMMENT '角色：user / assistant',
  `content`         TEXT        NOT NULL                COMMENT '消息内容',
  `voice_url`       VARCHAR(500)                        COMMENT '语音地址（预留）',
  `prompt_version`  INT                                 COMMENT '生成时使用的提示词版本',
  `risk_level`      VARCHAR(16)                         COMMENT '风险等级（预留）',
  `create_time`     DATETIME                            COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_conversation` (`conversation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';
```

</details>

### 2. 修改配置

在 `ruoyi-admin/src/main/resources/` 的配置文件中设置：

- 数据库连接（Druid 数据源）
- Redis 地址
- 文件上传路径等 RuoYi 常规配置

AI 与 Token 相关配置均支持环境变量注入：

| 配置项 | 环境变量 | 默认值 / 说明 |
| --- | --- | --- |
| `hearttales.ai.base-url` | — | `https://ark.cn-beijing.volces.com/api/v3` |
| `hearttales.ai.api-key` | `ARK_API_KEY` | 火山方舟 API Key（必填） |
| `hearttales.ai.endpoint-id` | `ARK_ENDPOINT_ID` | 推理接入点 ID（在方舟控制台创建后获得） |
| `hearttales.ai.model` | `ARK_MODEL` | 模型名称（与接入点方式二选一，按实际控制台配置填写） |
| `hearttales.ai.temperature` | — | `0.7` |
| `hearttales.ai.max-tokens` | — | `1024` |
| `hearttales.ai.stream` | — | `false`（当前为同步返回） |
| `token.secret` | `TOKEN_SECRET` | JWT 签名密钥，生产环境务必替换 |

### 3. 打包与启动

```bash
mvn clean package -DskipTests
java -jar ruoyi-admin/target/ruoyi-admin.jar
```

- 服务默认端口：`8080`
- Druid 监控页：`http://localhost:8080/druid`

## 📡 接口一览

业务接口统一前缀 `/hearttales`，返回 RuoYi 标准的 `AjaxResult`（`code` / `msg` / `data`）。除登录等公开接口外，需在请求头携带 `Authorization: Bearer <token>`，并按权限标识校验。

### 对话

| 方法 | 路径 | 请求体 | 说明 |
| --- | --- | --- | --- |
| POST | `/hearttales/chat/send` | `{ "conversationId": 1, "content": "今天有点累" }` | 发送消息并同步获取 AI 回复，`data` 包含 `conversationId`、`reply`、`stopped`、`promptVersion` |
| POST | `/hearttales/chat/stop` | `{ "conversationId": 1 }` | 中断该会话正在生成的回复，被中断的请求返回「已手动终止」 |

### 会话与消息

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/hearttales/conversation/list` | 当前用户的会话列表 |
| POST | `/hearttales/conversation/create` | 创建新会话（可指定人格模板） |
| GET | `/hearttales/message/list` | 查询指定会话的消息列表 |

### 人格模板（管理）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/hearttales/persona/list` | 分页查询人格模板列表 |
| GET | `/hearttales/persona/{id}` | 查询模板详情 |
| POST | `/hearttales/persona` | 新增模板 |
| PUT | `/hearttales/persona` | 修改模板 |
| DELETE | `/hearttales/persona/{ids}` | 批量删除模板（多个 ID 用逗号分隔） |

### 运营统计（管理）

| 方法 | 路径 | 参数 | 说明 |
| --- | --- | --- | --- |
| GET | `/hearttales/admin/usage/daily-minutes` | `rangeType`（时间范围类型） | 每日使用分钟数 |
| GET | `/hearttales/admin/usage/user-top10` | `rangeType`（时间范围类型） | 用户使用时长 Top10 |

## 🗺 Roadmap

- [x] 人格模板管理、会话与消息持久化
- [x] 基于火山方舟的 AI 对话、手动中止、运营统计
- [ ] **流式输出**：将同步阻塞调用改为 SSE 流式逐字返回（`stream=true`）
- [ ] 将 `hearttales` 业务表 DDL 补充进 `sql/` 目录，做到一键初始化
- [ ] 落地语音消息（`voice_url`）与情绪风险分级（`risk_level`）
- [ ] 补充单元测试与 Swagger / Knife4j 接口文档
- [ ] 配套前端页面（对话界面、人格管理后台）

## 🤝 贡献与联系

欢迎 Issue 与 Pull Request。

- 作者：QQyue828
- 仓库：<https://github.com/QQyue828/heart-tales>

## 📄 开源协议

本项目基于 [MIT License](LICENSE) 开源，详见仓库根目录的 `LICENSE` 文件（继承自 RuoYi 脚手架）。

## 🙏 致谢

- [RuoYi（若依）](https://gitee.com/y_project/RuoYi-Vue) —— 优秀的开源后台管理脚手架
- [火山方舟 Volcengine Ark](https://www.volcengine.com/product/ark) —— 大模型推理服务

> 免责声明：AI 生成内容不构成专业的心理或医疗建议。如遇情绪困扰或心理危机，请及时寻求专业帮助。