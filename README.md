# Mblog - 个人全栈博客系统

基于 **Spring Boot 2.7 + Vue 3（管理后台）+ Vue 2（博客前台）+ MyBatis-Plus** 构建的前后端分离个人技术博客系统，支持 Markdown 文章管理、分类标签、数据仪表盘、若依风格 RBAC0 权限控制，以及独立保留的 MinIO 文件管理能力。

## ✨ 核心特性

- **博客前台（`src/view/Vue`）**
  - 现代极简编辑风首页，支持 **浅色 / 深色模式切换**（自动持久化至 `localStorage`）
  - 全部 / 热门 / 推荐筛选、真实分页、右侧粘性作者名片、TOP 5 推荐阅读榜与分类标签云
  - 矩形文章卡片（有封面时展示缩略图，无图自动隐藏占位框）
  - 沉浸式 Markdown 前端渲染阅读器（阅读进度条、粘性目录、深色代码块与一键复制）
- **管理后台（`src/view/admin`）**
  - 居中分栏式登录页（实时拉取文章数与分类数、支持记住登录状态）
  - 仪表盘统计（`/v1/dashboard/stats`）与文章、分类标签、用户、角色、菜单全套 CRUD
  - 文章编辑器优先读写 MySQL `article.content`，支持单篇上传与文件夹批量导入 `.md`
  - 基于 **RBAC0 五表模型** 的动态路由与按钮级权限控制
- **后端服务（`src/main`）**
  - **Markdown 正文统一存储于 MySQL `article.content`**，前端直接渲染
  - **MinIO 仅保留文件 CRUD 工具能力**（`MinioServiceClient`），文章增删改不再强制同步 MinIO
  - 前台只读 `GET` 接口白名单放行，其余写操作与后台接口均受 Sa-Token 登录与权限校验保护
  - 支持环境变量覆盖数据库、JWT 密钥与 MinIO 连接参数

## 🛠 技术栈

| 模块 | 技术 |
| :--- | :--- |
| **后端框架** | Spring Boot 2.7.6（JDK 1.8） |
| **ORM / 分页** | MyBatis-Plus 3.3.1 + PageHelper 1.2.13 |
| **数据库 / 缓存** | MySQL + Redis（Spring Cache） |
| **认证与权限** | Sa-Token 1.37.0（JWT 模式） |
| **对象存储** | MinIO Java SDK 7.1.4（仅保留文件 CRUD） |
| **管理后台前端** | Vue 3 + Vite 3 + Element Plus + Pinia + Toast UI Editor |
| **博客前台** | Vue 2 + Webpack 3 + Element UI |
| **接口文档** | Springfox Swagger 3.0.0 |
| **常用工具** | Hutool、FastJSON、Lombok、Log4j2 |

## 📁 项目结构

```text
Mblog/
├── src/main/java/com/jiang/blog/
│   ├── common/          # 统一响应（ApiRestResponse）、全局常量（Constant）
│   ├── config/          # WebMvc 鉴权拦截、Sa-Token、Redis、Jackson、Swagger
│   ├── controller/      # Article、Dashboard、User、Menu、Role、Tags、Picture
│   ├── exception/       # 全局异常处理与错误枚举
│   ├── filter/          # AOP 日志切面
│   ├── model/
│   │   ├── dao/         # MyBatis Mapper 接口
│   │   ├── pojo/        # 数据库实体类
│   │   └── VO/          # 视图对象与动态表头（*TableHeader）
│   ├── service/         # 服务接口与实现（impl/）
│   └── utils/           # AES 加密、Redis 缓存、MinIO 文件 CRUD 客户端
├── src/main/resources/
│   ├── application.yaml # 服务、数据源、Redis、JWT、MinIO 配置
│   ├── mappers/         # MyBatis XML 映射文件
│   └── static/admin_sql/# 初始化 SQL 脚本
├── src/view/admin/      # 管理后台前端（Vue 3 + Vite，默认端口 3000）
└── src/view/Vue/        # 博客前台（Vue 2 + Webpack，构建产物在 view/）
```

## 🚀 快速启动

### 1. 前置环境

- **JDK 8**（需配置 `JAVA_HOME`，本项目字节码目标版本为 1.8）
- **Node.js**（使用 Node 17+ 构建旧版 `src/view/Vue` 时需加 `--openssl-legacy-provider`）
- **MySQL**（导入 `src/main/resources/static/admin_sql/` 下的 SQL 初始化表与数据）
- **Redis**
- **MinIO**（可选，仅在使用文件 CRUD 功能时需要）

### 2. 配置环境变量（推荐）

`src/main/resources/application.yaml` 已支持以下环境变量覆盖默认值：

| 环境变量 | 说明 |
| :--- | :--- |
| `DB_URL` | MySQL JDBC 连接地址 |
| `DB_USERNAME` / `DB_PASSWORD` | 数据库账号与密码 |
| `JWT_SECRET` | JWT 与密码 AES 加解密密钥 |
| `MINIO_ENDPOINT` | MinIO 服务地址 |
| `MINIO_ACCESS_KEY` / `MINIO_SECRET_KEY` | MinIO 密钥 |
| `MINIO_BUCKET` | MinIO 默认存储桶（默认 `blog`） |

### 3. 启动后端（端口 `8888`）

```bash
# Windows PowerShell
$env:JAVA_HOME = "你的 JDK 8 路径"
.\mvnw.cmd -o -DskipTests spring-boot:run

# macOS / Linux
./mvnw -DskipTests spring-boot:run
```

- 后端地址：`http://localhost:8888`（纯 REST API 服务，访问 `/` 返回 404 属正常现象）
- Swagger 文档：`http://localhost:8888/swagger-ui/`

### 4. 启动管理后台（端口 `3000`）

```bash
cd src/view/admin
npm install
npm run dev
```

访问：`http://localhost:3000/#/login`

### 5. 构建博客前台（产物输出至 `src/view/Vue/view/`）

```bash
cd src/view/Vue
# Node 17+ 需开启 legacy OpenSSL provider
NODE_OPTIONS=--openssl-legacy-provider npm run build
```

部署时将 `src/view/Vue/view/` 交由 Nginx 托管，并将 `/v1/` 反向代理至后端 `http://localhost:8888` 即可。

## 🔌 API 接口概览

所有接口统一前缀 `/v1`。

### 公开只读接口（免登录）

| 模块 | 方法 | 路径 | 说明 |
| :--- | :--- | :--- | :--- |
| 文章 | GET | `/v1/queryManyArticle` | 分页查询文章列表 |
| 文章 | GET | `/v1/queryOneArticle` | 查询单篇文章详情（含 `content`） |
| 文章 | GET | `/v1/watchnumber` | 文章浏览量 +1（更新 `watch_number`） |
| 文章 | GET | `/v1/favor` | 文章点赞数 +1（更新 `like_count`） |
| 标签 | GET | `/v1/tags` | 查询所有分类标签 |
| 搜索 | GET | `/v1/query` | 文章检索 |
| 图片 | GET | `/v1/wallhaven` | 查询壁纸图片 |

### 管理端接口（需登录与对应按钮权限）

| 模块 | 方法 | 路径 | 说明 |
| :--- | :--- | :--- | :--- |
| 认证 | POST | `/v1/login` | 登录获取 Token、角色与权限列表 |
| 认证 | POST | `/v1/logout` | 退出登录 |
| 仪表盘 | GET | `/v1/dashboard/stats` | 获取后台统计概览 |
| 文章 | POST | `/v1/addOneArticle` | 新增文章（正文直存 MySQL） |
| 文章 | POST | `/v1/updateOneArticle` | 修改文章 |
| 文章 | POST | `/v1/batchAddArticles` | 批量导入 `.md` 文章 |
| 文章 | DELETE | `/v1/deleteArticle` | 删除单篇文章 |
| 文章 | POST | `/v1/deleteManyArticle` | 批量删除文章 |
| 标签 | POST | `/v1/tags` / `/v1/updateTags` / `/v1/deleteTags` | 新增 / 修改 / 删除标签 |
| 用户 | GET / POST | `/v1/queryManyUser` / `/v1/register` / `/v1/userUpdate` | 用户查询、注册与编辑 |
| 角色 | GET / POST | `/v1/queryManyRole` / `/v1/createRole` / `/v1/changeRole` | 角色管理与权限绑定 |
| 菜单 | GET / POST | `/v1/getRouter` / `/v1/menus` / `/v1/createMenu` / `/v1/updateMenu` | 菜单树与动态路由管理 |

## 🔐 权限与数据约定

- **RBAC0 五表模型**：`sys_user`、`sys_role`、`sys_menu`、`sys_user_role`、`sys_role_menu`
- **超级管理员**：用户 ID `1` 默认拥有 `admin` 角色与全部权限（`*`）
- **状态字段统一约定**：`status = '1'` 表示**正常 / 启用**，`status = '0'` 表示**停用 / 禁用**
- **逻辑删除兼容**：`del_flag` 为 `'0'` 或 `NULL` 均视为未删除
- **核心字段命名**：已规范化避免 SQL 保留字与拼写错误（`article.watch_number`、`article.like_count`、`comment.reply_to`）

## 📄 License

MIT
