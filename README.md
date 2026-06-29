# 🐾 黑马智能宠物生活馆

> 面向线下宠物生活馆的一体化运营管理系统 —— PC 商家后台 + 微信小程序用户端 + AI 智能养护助手

将「线下宠物生活馆的日常数字化管理」与「C 端用户的便捷服务体验」以及「基于 RAG 的 AI 智能养护问答」融合为一体。

---

## 📋 目录

- [项目简介](#项目简介)
- [核心特性](#核心特性)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [功能模块](#功能模块)
- [快速开始](#快速开始)
- [配置说明](#配置说明)
- [数据库设计](#数据库设计)
- [AI 智能助手](#ai-智能助手)
- [接口文档](#接口文档)
- [开发规范](#开发规范)
- [常见问题](#常见问题)

---

## 项目简介

黑马智能宠物生活馆是一套完整的宠物生活馆数字化解决方案，由三部分组成：

| 端 | 目录 | 技术栈 | 端口 | 说明 |
|----|------|--------|------|------|
| **后端服务** | `backend/` | Spring Boot 3.5 + Spring AI 1.1.2 + MyBatis-Plus 3.5.12 | 9090 | 统一 API 服务，集成 RAG 智能问答 |
| **PC 管理后台** | `admin-web/` | Vue 3.5 + Vite 8 + Element Plus 2.14 | 3000 | 商家运营管理后台 |
| **微信小程序** | `pet-miniapp/` | Taro 4.1.9 + React 18 + TypeScript 5.1 | - | 用户端小程序 |

### 业务模型

- **服务类目**：洗护（WASH）、美容（BEAUTY）、诊疗（MEDICAL）
- **寄养床位**：小型（SMALL）、中型（MEDIUM）、大型（LARGE）
- **会员等级**：普通（NORMAL）、银卡（SILVER）、金卡（GOLD）、钻石（DIAMOND）
- **宠物种类**：犬（DOG）、猫（CAT）
- **订单类型**：服务订单（SERVICE）、寄养订单（FOSTER）、商品订单（GOODS）

---

## 核心特性

### 🖥️ PC 商家运营后台
- **首页看板**：宠物/会员/床位/订单实时统计 + 今日订单概览
- **宠物档案**：完整的宠物 CRUD，按名称/品种/物种检索
- **会员管理**：会员等级体系，积分/余额管理
- **寄养床位**：卡片网格视图，状态色条标识（空闲/占用/维护）
- **服务项目**：洗护/美容/诊疗三类，上下架切换
- **商品商城**：商品 CRUD + 推荐开关 + 上下架
- **订单管理**：服务/寄养/商品三类订单，完整状态流转
- **健康报告**：体检/疫苗/养护/其他四类报告管理
- **知识库管理**：RAG 知识库全量/增量向量化，进度实时轮询
- **财务统计**：收入概览 + 月度趋势柱状图 + 收入构成饼图（ECharts）
- **AI 智能助手**：自然语言管理，CHART 数据可视化（表格/饼图/柱状图/统计卡）

### 📱 微信小程序用户端
- **首页**：Banner 轮播 + 热门服务 + 推荐商品 + 最新活动
- **服务预约**：分类筛选 + 服务详情 + 立即预约
- **商品商城**：商品浏览 + 搜索 + 详情 + 加购/购买
- **购物车**：本地存储，勾选/数量/结算
- **订单中心**：服务/商品订单查看与跟踪
- **宠物档案**：我的宠物列表 + 添加/编辑
- **健康中心**：健康报告查看（体检/疫苗/养护）
- **AI 智能助手**：流式对话 + 服务/商品推荐卡片
- **个人中心**：头像上传 + 个人信息编辑 + 积分/余额

### 🤖 AI 智能助手
- **RAG 检索增强**：基于宠物养护知识库的语义检索问答
- **Function Calling**：管理端 43 个工具、小程序端 3 个推荐工具
- **SSE 流式输出**：实时打字效果，120s/180s 超时控制
- **多轮对话**：MySQL 持久化对话记忆（管理端）/ Redis 会话历史（小程序端）
- **数据可视化**：AI 输出 CHART 块自动渲染为表格/饼图/柱状图/统计卡片
- **个性化养护方案**：基于宠物档案生成饮食/护理/健康/运动四维度方案
- **安全约束**：仅科普不诊断，禁止提供具体医疗诊断

---

## 技术栈

### 后端（backend）

| 类别 | 技术 | 版本 |
|------|------|------|
| 语言/JDK | Java | 17 |
| 核心框架 | Spring Boot | 3.5.0 |
| 安全框架 | Spring Security + JWT（jjwt） | 6 / 0.12.5 |
| ORM | MyBatis-Plus + jsqlparser | 3.5.12 |
| AI 大模型 | Spring AI + 阿里云百炼 DashScope | 1.1.2 / 1.1.2.3 |
| 对话记忆 | spring-ai-autoconfigure-model-chat-memory | 1.1.2 |
| 缓存 | Redis（Lettuce） | - |
| 消息队列 | RabbitMQ（预留） | - |
| API 文档 | SpringDoc OpenAPI（Swagger UI） | 2.3.0 |
| 数据库 | MySQL | 8.0 |
| 构建 | Maven | 3.6+ |

### PC 管理后台（admin-web）

| 类别 | 技术 | 版本 |
|------|------|------|
| 框架 | Vue 3（`<script setup>`） | 3.5.38 |
| 构建 | Vite | 8.1.0 |
| 语言 | TypeScript | 6.0.2 |
| UI 组件库 | Element Plus + Icons | 2.14.2 |
| 状态管理 | Pinia | 3.0.4 |
| 路由 | Vue Router（Hash 模式） | 4.6.4 |
| HTTP | Axios | 1.18.1 |
| 图表 | ECharts | 6.1.0 |
| Markdown | marked | 18.0.5 |
| 样式 | Sass | 1.101.0 |

### 微信小程序（pet-miniapp）

| 类别 | 技术 | 版本 |
|------|------|------|
| 跨端框架 | Taro | 4.1.9 |
| UI 框架 | React | 18 |
| 语言 | TypeScript | 5.1 |
| 构建 | Webpack 5 | 5.78.0 |
| 样式 | Sass + CSS Modules | - |
| 多端目标 | 微信/支付宝/字节/百度/H5 等 | 9 端 |

---

## 项目结构

```
smart-pet-living-hall/
├── admin-web/                          # PC 商家运营后台（Vue 3 + Vite）
│   ├── src/
│   │   ├── api/                        # Axios 实例 + 12 个 API 模块
│   │   ├── views/                      # 12 个业务页面
│   │   ├── layout/MainLayout.vue       # 后台主布局
│   │   ├── router/                     # 路由配置 + 守卫
│   │   ├── stores/                     # Pinia 状态管理
│   │   ├── components/common/          # 公共组件（CountUp）
│   │   └── assets/styles/              # 全局样式
│   ├── vite.config.ts                  # 端口 3000，代理 /api → 9090
│   └── package.json
│
├── backend/                            # 后端服务（Spring Boot 3.5）
│   ├── src/main/java/com/pet/lifespan/
│   │   ├── PetLifespanApplication.java  # 启动类
│   │   ├── controller/                 # 14 个管理端 + 7 个小程序端控制器
│   │   ├── service/impl/               # 11 个业务实现
│   │   ├── entity/                     # 12 个实体
│   │   ├── mapper/                     # 12 个 Mapper
│   │   ├── ai/                         # AI 模块（config/admin/wx/service）
│   │   ├── security/                   # Spring Security + JWT
│   │   ├── config/                     # 各类配置
│   │   └── common/                     # 统一响应/异常
│   ├── src/main/resources/
│   │   ├── application.yml.example     # ⚙️ 配置示例（复制为 application.yml）
│   │   ├── prompts/admin-assistant.st  # AI 系统提示词
│   │   └── db/                         # SQL 脚本（init/mock/migration）
│   └── pom.xml
│
├── pet-miniapp/                        # 微信小程序（Taro 4 + React 18）
│   ├── src/
│   │   ├── pages/                      # 15 个页面
│   │   ├── components/NavBar/          # 自定义导航栏组件
│   │   ├── services/api.ts             # API 封装 + SSE 流式
│   │   ├── utils/auth.ts               # 登录鉴权工具
│   │   ├── types/                      # TypeScript 类型定义
│   │   └── styles/                     # 主题/变量/兼容样式
│   ├── config/                         # Taro 构建配置
│   └── package.json
│
├── storage/                            # 本地存储（向量库 + 知识库）
│   ├── vector-store.json               # SimpleVectorStore 持久化（328KB）
│   ├── vector-store-tracking.json      # 向量化时间追踪
│   └── docs/knowledge/                 # RAG 知识库源文件（5 个）
│       ├── common_health.txt           # 宠物常见症状家庭护理
│       ├── daily_grooming.txt          # 洗护美容服务规范
│       ├── feeding_nutrition.txt       # 分年龄段喂养与饮食禁忌
│       ├── foster_guide.txt            # 寄养入住标准与应急处理
│       └── pet_breed_care.txt          # 主流猫狗品种养护要点
│
├── .gitignore
└── README.md
```

---

## 功能模块

### PC 管理后台（12 个页面）

| 模块 | 路由 | 功能 |
|------|------|------|
| 登录 | `/login` | 默认账号 `admin/123456` |
| 首页看板 | `/dashboard` | 4 统计卡 + 今日订单概览 + 快捷入口 |
| 宠物档案 | `/pets` | CRUD，按名称/品种/物种搜索 |
| 会员管理 | `/members` | CRUD，会员等级 Tag 配色 |
| 寄养床位 | `/foster-beds` | 卡片网格，状态色条标识 |
| 服务项目 | `/service-items` | CRUD + 上下架切换 |
| 宠物用品商城 | `/goods` | CRUD + 推荐开关 + 上下架 |
| 订单管理 | `/orders` | 三 Tab（服务/寄养/商品），状态流转 |
| 健康报告 | `/health-reports` | CRUD，四类报告 |
| 知识库管理 | `/knowledge` | 全量/增量向量化，进度轮询 |
| 财务统计 | `/finance` | 概览 + 月度趋势 + 收入构成（ECharts） |
| AI 智能助手 | `/ai-chat` | SSE 流式对话 + CHART 可视化 |

### 微信小程序（15 个页面）

| 页面 | 路由 | Tab | 功能 |
|------|------|:---:|------|
| 首页 | `pages/index` | ✅ | Banner + 热门服务 + 推荐商品 |
| 服务 | `pages/service` | ✅ | 分类 Tab + 服务列表 |
| 商城 | `pages/shop` | ✅ | 商品分类 + 网格 |
| 购物车 | `pages/cart` | ✅ | 本地存储购物车 |
| 我的 | `pages/mine` | ✅ | 个人中心 + 头像上传 |
| AI 助手 | `pages/ai-assistant` | - | SSE 流式对话 |
| 服务详情 | `pages/service-detail` | - | 详情 + 立即预约 |
| 商品详情 | `pages/product-detail` | - | 详情 + 加购/购买 |
| 订单中心 | `pages/orders` | - | 全部/服务/商品 Tab |
| 订单详情 | `pages/order-detail` | - | 状态/费用/操作 |
| 宠物档案 | `pages/pet-profile` | - | 列表 + 添加 |
| 健康中心 | `pages/health` | - | 健康报告列表 |
| 登录 | `pages/login` | - | 手机号 + 密码 |
| 搜索 | `pages/search` | - | 热门词 + 结果 |
| 全部服务 | `pages/hot-services` | - | 横向分类筛选 |

---

## 快速开始

### 环境要求

| 软件 | 版本 | 说明 |
|------|------|------|
| JDK | 17 | 后端运行 |
| Maven | 3.6+ | 后端构建 |
| MySQL | 8.0 | 数据库（库名 `pet_lifespan`，字符集 utf8mb4） |
| Redis | 任意稳定版 | 缓存与对话历史（默认 127.0.0.1:6379） |
| Node.js | 18+ | 前端构建 |
| 微信开发者工具 | 最新稳定版 | 小程序调试（库版本 3.16.2） |
| DashScope API Key | 阿里云百炼 | AI 能力，[申请地址](https://bailian.console.aliyun.com/) |

### 1️⃣ 数据库初始化

```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE pet_lifespan DEFAULT CHARACTER SET utf8mb4;"

# 执行初始化脚本
mysql -u root -p pet_lifespan < backend/src/main/resources/db/init.sql
mysql -u root -p pet_lifespan < backend/src/main/resources/db/mock_data.sql
```

> 初始管理员账号：`admin` / `123456`（BCrypt 加密存储）

### 2️⃣ 后端配置与启动

```bash
# 复制配置示例文件
cp backend/src/main/resources/application.yml.example backend/src/main/resources/application.yml

# 编辑 application.yml，填入你的真实配置：
#   - spring.ai.dashscope.api-key    （DashScope API Key）
#   - spring.datasource.password     （MySQL 密码）
#   - jwt.secret                     （JWT 签名密钥，建议 openssl rand -base64 48）
#   - app.storage.root-path          （本地存储绝对路径）
#   - rag.knowledge-path             （知识库源文件绝对路径）

# 启动 Redis
redis-server

# 编译启动后端
cd backend
mvn clean package -DskipTests
java -jar target/pet-lifespan-1.0.0-SNAPSHOT.jar
# 或开发模式：mvn spring-boot:run
```

启动成功后：
- 服务端口：`http://localhost:9090`
- Swagger UI：`http://localhost:9090/swagger-ui.html`

### 3️⃣ PC 管理后台启动

```bash
cd admin-web
npm install
npm run dev
# → http://localhost:3000
```

登录：`admin` / `123456`

### 4️⃣ 微信小程序启动

```bash
cd pet-miniapp
npm install
npm run dev:weapp    # 编译微信小程序，输出到 dist/
```

然后：
1. 打开「微信开发者工具」
2. 导入项目，选择 `pet-miniapp` 目录
3. 填入你的 AppID（或使用测试号）
4. `project.config.json` 中 `miniprogramRoot` 已指向 `dist/`

---

## 配置说明

> ⚠️ **重要**：`application.yml` 包含敏感信息（API Key、密钥、密码），已在 `.gitignore` 中忽略，**不会提交到 Git**。

### 配置流程

1. 复制示例文件：
   ```bash
   cp backend/src/main/resources/application.yml.example backend/src/main/resources/application.yml
   ```
2. 编辑 `application.yml`，替换所有 `TODO` 标记的占位符
3. 关键配置项：

| 配置项 | 说明 | 示例值 |
|--------|------|--------|
| `spring.ai.dashscope.api-key` | 阿里云百炼 DashScope API Key | `sk-xxxxxxxx` |
| `spring.datasource.password` | MySQL 密码 | `your-password` |
| `spring.data.redis.password` | Redis 密码（无则留空） | `` |
| `jwt.secret` | JWT 签名密钥（至少 32 位） | 随机字符串 |
| `app.storage.root-path` | 本地存储根路径 | `D:/jobs/smart-pet-living-hall/storage/` |
| `rag.knowledge-path` | 知识库源文件路径 | `D:/jobs/smart-pet-living-hall/storage/docs/knowledge/` |

### AI 模型配置

| 配置项 | 值 | 说明 |
|--------|-----|------|
| 对话模型 | `qwen3.7-plus` | temperature=0.7，超时 120s |
| 向量模型 | `text-embedding-v3` | 1024 维，超时 60s，批 10 |
| 分块大小 | 500 字符 | 重叠 100 |
| 检索 TopK | 5 | 相似度阈值 0.7 |

---

## 数据库设计

共 13 张表，字符集 utf8mb4，引擎 InnoDB：

| 表名 | 说明 |
|------|------|
| `admin` | 管理员（初始 admin/123456） |
| `member` | 会员（openid/phone/level/points/balance） |
| `pet_info` | 宠物档案（species/breed/gender/weight/status） |
| `foster_bed` | 寄养床位（bedNo/type/pricePerDay/status） |
| `service_item` | 服务项目（category: WASH/BEAUTY/MEDICAL） |
| `service_order` | 服务订单 |
| `foster_order` | 寄养订单 |
| `goods` | 商品（mainImage/stock/sales/isRecommend） |
| `goods_order` | 商品订单 |
| `goods_order_item` | 商品订单明细 |
| `health_report` | 健康报告（CHECKUP/VACCINE/CARE/OTHER） |
| `knowledge_doc` | 知识库文档（vectorStatus） |
| `chat_memory` | AI 对话记忆 |

所有业务表统一包含：`id`（自增）、`create_time`、`update_time`（自动填充）、`deleted`（逻辑删除）。

### 订单状态流转

```
服务订单：PENDING → PAID → CONFIRMED → IN_PROGRESS → COMPLETED
寄养订单：PENDING → PAID → CONFIRMED → CHECKED_IN → CHECKED_OUT
商品订单：PENDING → PAID → DELIVERED → RECEIVED → COMPLETED
任意状态 → CANCELLED
```

---

## AI 智能助手

### 架构

```
                ┌─────────────────────────────┐
                │        AiConfig              │
                │  VectorStore + ChatMemory    │
                │  + MessageChatMemoryAdvisor  │
                └──────────┬──────────────────┘
                           │
            ┌──────────────┼──────────────┐
            ▼              ▼              ▼
      ┌──────────┐  ┌──────────┐  ┌──────────┐
      │ 管理端   │  │ 小程序端 │  │ 用户端   │
      │AdminChat │  │  WxAi    │  │ AiChat   │
      └────┬─────┘  └────┬─────┘  └────┬─────┘
           │             │             │
           ▼             ▼             ▼
      ┌──────────┐  ┌──────────┐  ┌──────────┐
      │AdminTool │  │WxToolSvc │  │RagChatSvc│
      │ 43 工具  │  │  3 工具  │  │ RAG 检索 │
      └──────────┘  └──────────┘  └──────────┘
```

### AI 工具清单

**管理端（43 个 @Tool）**：覆盖宠物/会员/床位/服务/商品/订单/健康报告/知识库的完整 CRUD + 统计概览

**小程序端（3 个 @Tool）**：
- `recommendServices(category, limit)` — 推荐服务卡片
- `recommendGoods(keyword, categoryName, limit)` — 推荐商品卡片
- `queryKnowledge(keyword)` — 知识库查询

### CHART 数据格式

AI 工具返回数据统一格式：

```
<!--CHART type="table|pie|bar|stats|cards"-->JSON数据<!--/CHART-->
```

- `table`：表格
- `pie`：饼图
- `bar`：柱状图
- `stats`：统计卡片
- `cards`：推荐卡片（服务/商品）

### RAG 知识库

知识库源文件位于 `storage/docs/knowledge/`，共 5 个分类：

| 文件 | 主题 |
|------|------|
| `common_health.txt` | 宠物常见症状家庭护理 |
| `daily_grooming.txt` | 洗护美容服务规范 |
| `feeding_nutrition.txt` | 分年龄段喂养与饮食禁忌 |
| `foster_guide.txt` | 寄养入住标准与应急处理 |
| `pet_breed_care.txt` | 主流猫狗品种养护要点 |

启动时自动从 `vector-store.json` 恢复向量索引；可在管理后台「知识库管理」页面执行全量/增量向量化。

---

## 接口文档

### 接口分类

| 分类 | 前缀 | 鉴权 | 说明 |
|------|------|------|------|
| 管理端 | `/api/admin/**` | JWT + ADMIN 角色 | 商家管理接口 |
| 小程序端 | `/api/wx/**` | 公开 | 用户端接口 |
| 用户端 AI | `/api/ai/**` | 认证 | AI 对话接口 |
| 管理端 AI | `/api/admin/ai/**` | JWT + ADMIN 角色 | 管理 AI 接口 |
| 认证 | `/api/auth/**` | 公开 | 登录接口 |
| 静态资源 | `/storage/**` | 公开 | 文件访问 |
| API 文档 | `/swagger-ui.html` | 公开 | Swagger UI |

### 统一响应结构

```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

### SSE 流式接口

- Content-Type: `text/event-stream`
- 后端返回原始 `Flux<String>`，前端按行解析 `data:` 帧
- `[DONE]` 信号结束流
- 超时：管理端 180s，小程序端 120s

启动后端后访问 [Swagger UI](http://localhost:9090/swagger-ui.html) 查看完整 API 文档。

---

## 开发规范

### 命名规范

| 场景 | 规范 | 示例 |
|------|------|------|
| 数据库 | 下划线 | `pet_info`、`service_order` |
| Java 类 | 大驼峰 | `PetInfoService` |
| Java 方法/变量 | 小驼峰 | `queryPetList` |
| 接口路径 | 短横线 | `/api/admin/foster-beds` |
| TypeScript | 小驼峰/大驼峰 | `petList` / `PetInfo` |

### 业务约定

- 写操作使用 `@Transactional` 保证事务一致性
- 金额字段使用 `BigDecimal`，保留两位小数
- 时间字段 `LocalDateTime`，东八区（Asia/Shanghai）
- 逻辑删除字段 `deleted`（0=未删除，1=已删除）
- AI 仅科普不诊断，禁止提供具体医疗诊断建议
- AI 工具方法必须使用 `@Tool` + `@ToolParam` 注解
- AI 工具返回数据必须为 CHART 块格式

### 前端约定

- 微信小程序统一使用 `NavBar` 自定义导航栏组件（`navigationStyle: 'custom'`）
- 页面结构：`index.tsx` + `index.config.ts` + `index.module.scss`
- 数据修改操作前调用 `requireLogin()` 拦截
- 浏览场景（首页/商城/服务列表/详情页）允许未登录访问

---

## 常见问题

<details>
<summary><b>Q: 后端启动报数据库连接失败？</b></summary>

检查 `application.yml` 中 `spring.datasource` 配置：
1. MySQL 服务是否启动
2. `pet_lifespan` 数据库是否已创建并执行 `init.sql`
3. 用户名/密码是否正确
</details>

<details>
<summary><b>Q: AI 对话无响应或报错？</b></summary>

1. 确认 `spring.ai.dashscope.api-key` 已填入有效的 DashScope API Key
2. 在 [阿里云百炼控制台](https://bailian.console.aliyun.com/) 确认已开通 `qwen3.7-plus` 和 `text-embedding-v3` 模型
3. 检查网络是否能访问 DashScope API
</details>

<details>
<summary><b>Q: 管理后台登录提示 401？</b></summary>

1. 确认后端已启动（端口 9090）
2. 确认已执行 `init.sql`（含初始 admin 账号）
3. 默认账号：`admin` / `123456`
</details>

<details>
<summary><b>Q: 小程序无法请求后端接口？</b></summary>

1. 确认后端已启动
2. 微信开发者工具中关闭域名校验（`project.config.json` 已配置 `urlCheck: false`）
3. 检查 `pet-miniapp/src/services/api.ts` 中 `BASE_URL` 是否指向正确后端地址
</details>

<details>
<summary><b>Q: 向量库为空，AI 无法回答知识库问题？</b></summary>

1. 确认 `storage/vector-store.json` 存在（启动时自动加载）
2. 在管理后台「知识库管理」页面点击「全量向量化」
3. 等待向量化完成（进度条轮询）
</details>

<details>
<summary><b>Q: 如何修改小程序 AppID？</b></summary>

编辑 `pet-miniapp/project.config.json` 中的 `appid` 字段，填入你自己的微信小程序 AppID。
</details>

---

## 📄 License

本项目仅用于学习与交流用途。

---

<p align="center">Made with ❤️ for pet lovers</p>
