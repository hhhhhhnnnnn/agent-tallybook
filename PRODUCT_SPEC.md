# Agent Tallybook 第一版产品规格

## 项目定位

Agent Tallybook 是一个用于记录知识笔记、归档知识内容，并通过 AI 提问、反馈、追问和掌握度记录，帮助用户完成知识输入与输出闭环的网页应用。

核心价值不是只帮用户保存知识，而是帮助用户确认自己是否真正掌握了知识。

## 第一版产品闭环

```text
记录笔记
-> 标签归档
-> 选择笔记作为问题库
-> AI 生成问题
-> 用户回答
-> AI 评分反馈
-> 沉淀薄弱点
-> 更新掌握度
-> 继续追问或进入下一题
-> 形成练习历史
```

## 技术选型

### 前端

- Vue 3
- TypeScript
- Vite
- Pinia
- Vue Router
- Element Plus
- Axios
- Markdown 风格正文输入

### 后端

- Java 17
- Spring Boot 3
- MyBatis Plus
- MySQL 8
- Lombok
- Spring Validation
- REST API

### AI 接入

- OpenAI-compatible Chat Completions API
- 由后端统一封装调用
- 前端不直接请求大模型接口

支持配置：

- API Base URL
- API Key
- Model Name
- Temperature

## 项目结构

```text
agent-tallybook/
  backend/
    Spring Boot 后端项目
  frontend/
    Vue 3 前端项目
  PRODUCT_SPEC.md
  README.md
```

## 产品风格

整体风格为安静知识库风格加清晰训练节奏。

设计方向：

- 浅色背景
- 左侧导航
- 中间主内容区
- 列表清晰
- 编辑区干净
- 训练页突出问题、回答、反馈和状态
- 少量颜色表达掌握状态
- 不做花哨视觉

整体感觉接近 Notion / Obsidian 的安静知识管理感，加学习训练工具的明确任务节奏。

## 第一版核心功能

### 1. 笔记管理

用户可以管理自己的知识笔记。

功能包括：

- 新建笔记
- 编辑笔记
- 删除笔记
- 查看笔记详情
- 笔记搜索
- 按标签筛选
- Markdown 风格正文输入
- 显示笔记创建时间和更新时间
- 显示笔记掌握状态
- 显示笔记平均得分

笔记状态：

- 未练习
- 薄弱
- 部分掌握
- 已掌握

### 2. 标签归档

用户可以用标签组织笔记。

功能包括：

- 创建标签
- 删除标签
- 给笔记绑定多个标签
- 按标签查看笔记
- 显示标签下笔记数量
- 标签颜色

### 3. AI 训练

用户从笔记列表中选择一篇或多篇笔记，作为本次训练的问题库。

训练流程：

```text
选择笔记
点击开始练习
后端读取选中笔记内容
AI 根据笔记生成问题
用户输入回答
AI 根据原始笔记评价答案
系统展示评分、反馈、遗漏点和参考答案
系统更新笔记掌握度
系统保存练习记录
用户选择继续追问或下一题
```

第一版训练模式：

- 普通问答
- 轻量追问

### 4. 知识掌握度

每篇笔记维护一个掌握状态和平均得分。

掌握状态建议规则：

- 未练习：没有练习记录
- 薄弱：平均分 < 60
- 部分掌握：60 <= 平均分 < 85
- 已掌握：平均分 >= 85

笔记列表中显示：

- 标题
- 标签
- 更新时间
- 掌握状态
- 平均分
- 练习次数

### 5. 薄弱点沉淀

AI 评价用户答案时，会返回遗漏点。这些遗漏点会被保存下来，形成用户的薄弱知识列表。

薄弱点来源：

- 用户回答不完整
- 用户遗漏关键概念
- 用户表达不准确
- 用户理解存在偏差

薄弱点页面显示：

- 薄弱点内容
- 来源笔记
- 来源问题
- 最近出现时间
- 出现次数
- 关联练习记录
- 状态

薄弱点状态：

- 待巩固
- 已改善

### 6. 轻量追问

AI 反馈用户答案后，同时返回一个追问问题。

用户可以选择：

- 继续追问
- 下一题
- 结束练习

### 7. 练习历史

系统保存每一次训练过程。

历史记录包括：

- 练习会话
- 本次使用的笔记
- 问题
- 用户回答
- AI 反馈
- 评分
- 掌握状态
- 遗漏点
- 参考答案
- 追问问题
- 创建时间

历史页支持：

- 按时间查看
- 按笔记查看
- 按掌握状态筛选
- 查看低分记录
- 查看薄弱点记录

### 8. 模型配置

第一版支持用户配置大模型接口。

配置项：

- API Base URL
- API Key
- Model Name
- Temperature

功能包括：

- 保存配置
- 编辑配置
- 测试连接

安全策略：

- API Key 存在后端 MySQL
- 前端不直接调用 AI API
- 第一版先明文存储，后续可加密

## 页面规划

### 笔记页 `/notes`

主要用于知识输入和归档。

页面内容：

- 左侧：标签筛选
- 中间：笔记列表
- 右侧或主区域：笔记编辑/详情

功能：

- 搜索笔记
- 按标签筛选
- 新建笔记
- 编辑笔记
- 删除笔记
- 选择多篇笔记进入训练
- 查看掌握状态

### 训练页 `/practice`

主要用于知识输出。

页面内容：

- 顶部：当前训练来源笔记
- 中间：AI 问题
- 下方：用户回答输入框
- 右侧或下方：反馈区域

训练状态：

- 待生成问题
- 回答中
- 已提交
- 显示反馈
- 追问中
- 已结束

按钮：

- 生成问题
- 提交回答
- 继续追问
- 下一题
- 结束练习

### 薄弱点页 `/weaknesses`

主要用于查看知识缺口。

页面内容：

- 薄弱点列表
- 来源笔记
- 出现次数
- 最近出现时间
- 状态

功能：

- 查看关联问题
- 跳转到来源笔记
- 标记为已改善
- 重新练习相关笔记

### 历史页 `/history`

主要用于复盘训练记录。

页面内容：

- 练习会话列表
- 问答记录详情
- 得分
- 掌握状态
- AI 反馈
- 遗漏点
- 参考答案

### 设置页 `/settings`

主要用于配置模型。

页面内容：

- API Base URL
- API Key
- Model Name
- Temperature
- 测试连接按钮
- 保存按钮

## 后端模块规划

- note：笔记增删改查、搜索、掌握度统计
- tag：标签管理、笔记标签关联
- practice：练习会话、生成问题、提交答案、历史记录
- weakness：薄弱点沉淀、查询、状态更新
- llm：模型配置、Prompt 构造、模型调用、JSON 解析
- settings：系统配置管理

## 数据库表设计

### note

- id
- title
- content
- summary
- mastery_status
- average_score
- practice_count
- created_at
- updated_at

### tag

- id
- name
- color
- created_at
- updated_at

### note_tag

- id
- note_id
- tag_id

### llm_config

- id
- api_base_url
- api_key
- model_name
- temperature
- created_at
- updated_at

### practice_session

- id
- title
- note_ids
- status
- started_at
- ended_at
- created_at
- updated_at

### practice_record

- id
- session_id
- question
- expected_points
- user_answer
- score
- mastery
- feedback
- missing_points
- reference_answer
- follow_up_question
- created_at
- updated_at

### weakness

- id
- note_id
- practice_record_id
- content
- status
- occurrence_count
- last_seen_at
- created_at
- updated_at

其中 `note_ids`、`expected_points`、`missing_points` 第一版可以用 `TEXT` 存 JSON 字符串。

## 后端接口草案

### 笔记

```text
GET    /api/notes
POST   /api/notes
GET    /api/notes/{id}
PUT    /api/notes/{id}
DELETE /api/notes/{id}
POST   /api/notes/{id}/tags
DELETE /api/notes/{id}/tags/{tagId}
```

### 标签

```text
GET    /api/tags
POST   /api/tags
PUT    /api/tags/{id}
DELETE /api/tags/{id}
```

### 训练

```text
POST   /api/practice/sessions
GET    /api/practice/sessions
GET    /api/practice/sessions/{id}
POST   /api/practice/questions
POST   /api/practice/answers
POST   /api/practice/follow-up
POST   /api/practice/sessions/{id}/finish
```

### 薄弱点

```text
GET    /api/weaknesses
GET    /api/weaknesses/{id}
PUT    /api/weaknesses/{id}/status
```

### 设置

```text
GET    /api/settings/llm
PUT    /api/settings/llm
POST   /api/settings/llm/test
```

## AI 返回结构

### 生成问题返回

```json
{
  "question": "什么是联合索引的最左前缀原则？",
  "expectedPoints": ["联合索引按字段顺序匹配", "跳过前置字段会影响索引使用", "需要结合具体查询条件判断"],
  "knowledgePoint": "MySQL 联合索引",
  "difficulty": "MEDIUM"
}
```

### 评价答案返回

```json
{
  "score": 78,
  "mastery": "PARTIAL",
  "feedback": "你的回答方向正确，说明了字段顺序的重要性，但缺少具体例子，也没有提到跳过前置字段的情况。",
  "missingPoints": ["跳过前置字段导致索引利用受限", "缺少联合索引示例"],
  "referenceAnswer": "联合索引会按照定义时的字段顺序进行匹配。例如索引为 (a, b, c)，查询条件从 a 开始连续匹配时更容易有效利用索引。如果只查询 b 或 c，通常不能充分利用该联合索引。",
  "followUpQuestion": "如果联合索引是 (a, b, c)，where a = 1 and c = 3 这种查询能如何使用索引？"
}
```

## Prompt 设计方向

### 生成问题 Prompt

```text
你是一个知识复习教练。
请只基于用户提供的笔记内容提出一个问题。
问题要测试用户是否真正理解关键概念，而不是只考察记忆原文。
不要询问笔记中没有的信息。
请返回严格 JSON，不要返回 Markdown。
```

### 评价答案 Prompt

```text
你是一个严格但友好的知识复习教练。
请基于原始笔记、问题和用户答案进行评价。
指出用户回答中正确的部分、遗漏的关键点和可改进表达。
请给出 0-100 分评分，并判断掌握状态。
请返回一个后续追问问题，用于进一步检查用户理解深度。
请返回严格 JSON，不要返回 Markdown。
```

## 第一版暂不实现

- 用户注册登录
- 多人协作
- 云端同步
- 文件夹层级
- 文件导入
- 知识图谱
- 复杂间隔重复算法
- 富文本编辑器
- 移动端 App
- RAG 向量数据库
- 复杂权限系统

## 第一版成功标准

- 用户可以完整记录和管理笔记
- 用户可以用标签整理笔记
- 用户可以选择笔记进行 AI 训练
- AI 能基于笔记提出问题
- 用户回答后能收到有效反馈
- 系统能记录分数和掌握状态
- 系统能沉淀薄弱点
- 用户可以查看历史练习
- 用户可以配置自己的大模型接口
