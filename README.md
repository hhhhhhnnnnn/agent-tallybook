# Agent Tallybook

Agent Tallybook 是一个 AI 知识训练账本。它用于记录知识笔记、标签归档，并基于用户选择的笔记生成 AI 提问、答案反馈、轻量追问、掌握度统计和薄弱点沉淀。

完整产品规格见 [PRODUCT_SPEC.md](./PRODUCT_SPEC.md)。

## 技术栈

后端：

- Java 17+
- Spring Boot 3
- MyBatis Plus
- MySQL 8
- OpenAI-compatible Chat Completions API

前端：

- Vue 3
- TypeScript
- Vite
- Pinia
- Vue Router
- Element Plus
- Axios

## 项目结构

```text
agent-tallybook/
  backend/       Spring Boot 后端
  frontend/      Vue 3 前端
  PRODUCT_SPEC.md
  README.md
```

## 本地准备

创建 MySQL 数据库：

```sql
CREATE DATABASE agent_tallybook CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

后端默认数据库配置在 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/agent_tallybook
    username: root
    password: root
```

首次启动后端时，`schema.sql` 会自动创建第一版所需的数据表。

## 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端默认运行在：

```text
http://localhost:8080
```

## 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端默认运行在：

```text
http://localhost:5173
```

Vite 已配置 `/api` 代理到 `http://localhost:8080`。

## 大模型配置

进入前端设置页，填写：

- API Base URL，例如 `https://api.openai.com/v1`
- API Key
- Model Name，例如 `gpt-4o-mini`
- Temperature

后端会统一调用：

```text
POST {API Base URL}/chat/completions
```

第一版 API Key 明文存储在 MySQL 的 `llm_config` 表中，后续可升级为加密存储。

## 第一版功能

- 笔记增删改查
- 标签归档
- 按关键词和标签筛选笔记
- 选择多篇笔记开始 AI 训练
- AI 基于笔记生成问题
- 用户提交回答后，AI 反馈评分、遗漏点、参考答案和追问
- 根据练习得分更新笔记掌握度
- 自动沉淀薄弱点
- 查看练习历史
- 配置 OpenAI-compatible 大模型接口

## 当前约定

- 第一版不做用户登录
- 第一版不做文件导入
- 第一版不接向量数据库
- `note_ids`、`expected_points`、`missing_points` 暂用 JSON 字符串存储
- 前端不直接保存或调用 API Key
