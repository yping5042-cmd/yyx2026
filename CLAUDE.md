# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

@C:\Users\杨翊轩\CLAUDE.md

---

# 项目概览

在线商城毕设项目，SpringBoot 3.4.4 后端 + Vue3 前端，MySQL 数据库。

## 项目路径
```
D:/毕业设计/代码/code2026/
├── SpringBoot/         # 后端（Java 21, SpringBoot 3.4.4, MyBatis 3.0.4）
├── vue/                # 前端（Vue 3.x beta, Vite 7.3.1, Element Plus 2.13.6）
├── 学习笔记.md          # 学习笔记（Markdown）
├── 学习笔记.html        # 学习笔记（HTML 网页版，Tailwind + 深色模式）
└── .idea/              # IDEA 配置
```

---

# 构建与运行

## 后端

```bash
# 开发运行（需要本地 Maven + Java 21）
cd "D:/毕业设计/代码/code2026/SpringBoot"
mvn spring-boot:run

# 构建打包
mvn clean package

# 运行 jar
java -jar target/SpringBoot-0.0.1-SNAPSHOT.jar
```

- **端口：9999**（配置在 `application.yml` 的 `server.port`）
- **数据库：MySQL `localhost:3306/code2026`**，用户名 `root`，密码 `123456`
- 没有 Maven Wrapper（`mvnw`），直接用系统安装的 `mvn`
- 表结构：`admin` 表和 `user` 表需要事先建好，应用不会自动建表（无 Flyway/Liquibase）

## 前端

```bash
cd "D:/毕业设计/代码/code2026/vue"
npm run dev       # 启动开发服务器，默认 http://localhost:5173
npm run build     # 生产构建
npm run preview   # 预览生产构建
```

- 需要 Node `^20.19.0` 或 `>=22.12.0`
- API 基础 URL **硬编码**在 `src/utils/request.js` 中为 `http://localhost:9999`
- 无 `.env` 文件，所有配置直接在源码中
- Sass 预处理 + Element Plus 按需自动导入（`unplugin-vue-components`）

---

# 后端架构

## 分层结构
```
controller/          # REST 接口层，只做参数校验和结果返回，不写业务逻辑
service/             # 业务逻辑层（当前没有 impl/ 分离，直接写实现）
mapper/              # MyBatis 数据访问层（接口 + resources/mapper/*.XML 混合）
entity/              # 实体类（当前直接用于 Controller，没有 DTO 层）
common/              # 通用类（CorsConfig, Result 包装类）
exception/           # 自定义异常 + 全局异常处理
config/              # 配置类
```

## 关键事实
- **没有 DTO 层**：Entity（Admin、User）直接用于接收请求和返回响应
- **没有 Spring Security / JWT**：认证完全基于 `localStorage` 中是否有用户对象
- **密码明文存储**：没有任何哈希/加密处理，对比时直接用字符串相等
- **没有参数校验**：Controller 方法不使用 `@Valid` / `@NotBlank` 等注解
- **CORS 全开**：`CorsConfig` 允许所有来源、所有头、所有方法
- **MyBatis 配置**：XML mapper 在 `resources/mapper/*.xml`，驼峰自动映射已开启，SQL 日志输出到 stdout（`StdOutImpl`）
- **主类**：`com.example.Application`，含 `@MapperScan("com.example.mapper")`
- **分页**：使用 PageHelper（`PageHelper.startPage()` → `mapper.selectAll()` → `PageInfo.of(list)`）

## Result 统一返回格式
```json
{
  "code": "200",        // 成功 "200"，错误 "500" 或自定义
  "msg": "请求成功",     // 中文提示信息
  "data": { ... }       // 负载数据，可以是对象、列表、PageInfo 或 null
}
```
静态方法：`Result.success()`, `Result.success(data)`, `Result.error(msg)`, `Result.error(code, msg)`

## 全局异常处理
- `GlobalExceptionHandler` 用 `@ControllerAdvice("com.example.controller")`
- `Exception.class` → `Result.error("系统异常")`
- `CustomerException.class` → `Result.error(e.getCode(), e.getMsg())`
- 自定义异常：`new CustomerException(code, msg)`，默认 code 为 "500"

## 全部 API 端点

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/hello` | 健康检查 |
| POST | `/login` | 登录（body: `{username, password}`），返回 admin 记录 |
| POST | `/admin/add` | 新增管理员（默认密码 `admin`，角色 `ADMIN`） |
| PUT | `/admin/update` | 更新管理员 |
| DELETE | `/admin/delete/{id}` | 删除管理员 |
| DELETE | `/admin/deleteBatch` | 批量删除（body: `List<Admin>`） |
| GET | `/admin/selectAll` | 条件查询（支持 username, name, ids 过滤） |
| GET | `/admin/selectPage` | 分页查询（params: pageNum, pageSize + 过滤条件） |
| GET | `/admin/export` | 导出 Excel（支持 ids 过滤） |
| POST | `/admin/import` | 从 Excel 导入（multipart file） |
| POST | `/user/add` | 新增用户（默认密码 `123`，角色 `USER`） |
| PUT | `/user/update` | 更新用户 |
| DELETE | `/user/delete/{id}` | 删除用户 |
| DELETE | `/user/deleteBatch` | 批量删除（body: `List<User>`） |
| GET | `/user/selectAll` | 条件查询 |
| GET | `/user/selectPage` | 分页查询 |
| GET | `/user/export` | 导出 Excel |
| POST | `/user/import` | 从 Excel 导入（multipart file） |

## 业务规则
- 新增管理员/用户时检查用户名重复，重复则抛 `CustomerException("账号重复")`
- Admin 新增时默认密码 `admin`，User 新增时默认密码 `123`
- 登录失败返回 `"账号不存在"` 或 `"账号或密码错误"`

---

# 前端架构

## 技术栈
- Vue 3.x (beta) + Composition API（`<script setup>`）
- Vue Router 5.0.3（`createWebHistory` 历史模式）
- Element Plus 2.13.6 + `@element-plus/icons-vue`
- Axios 1.15.0（封装在 `src/utils/request.js`）
- Vite 7.3.1 + Sass
- `unplugin-auto-import` + `unplugin-vue-components` 实现 Element Plus 按需导入
- **没有使用 Pinia 状态管理**（`src/stores/` 目录不存在）

## 目录结构
```
src/
├── App.vue              # 根组件，只渲染 <RouterView />
├── main.js              # 入口，注册 Element Plus 中文语言包
├── assets/css/          # 全局样式 + Element Plus 主题覆盖
├── router/index.js      # 全部路由定义
├── utils/request.js     # Axios 实例（baseURL: http://localhost:9999, 30s 超时）
├── views/               # 页面组件（全部业务逻辑写在这里）
│   ├── Login.vue        # 登录页
│   ├── Manager.vue      # 布局壳（侧边栏 + 顶栏 + <RouterView>），含认证守卫
│   ├── Home.vue         # 首页（占位）
│   ├── Admin.vue        # 管理员 CRUD 页面
│   ├── User.vue         # 用户 CRUD 页面
│   ├── About.vue        # 关于页面（占位）
│   └── 404.vue          # 404 页面
└── components/          # 空目录，无自定义组件
```

## 路由表
| 路径 | 组件 | 说明 |
|------|------|------|
| `/` | redirect → `/manager/home` | 根重定向 |
| `/manager` | `Manager.vue` | 布局壳，包含子路由 |
| `/manager/home` | `Home.vue` | 首页（需登录） |
| `/manager/admin` | `Admin.vue` | 管理员管理（需登录） |
| `/manager/user` | `User.vue` | 用户管理（需登录） |
| `/login` | `Login.vue` | 登录页 |
| `/notFound` | `404.vue` | 404 页面 |
| `/:pathMatch(.*)` | redirect → `/notFound` | 兜底 |

## 认证流程（非标准，无 JWT）
1. 用户在 `Login.vue` 提交 `{username, password, role}`
2. `POST http://localhost:9999/login` 发送请求
3. 成功后把 `res.data`（完整的 admin/user 对象）JSON 序列化存入 `localStorage`，键名 `"code_user"`
4. `Manager.vue` 在 `<script setup>` 顶层检查 `localStorage["code_user"]` 是否存在且有 `.id` 字段，不存在则 `location.href = '/login'` 全页跳转
5. 登出时清空 `localStorage["code_user"]`，同样 `location.href = '/login'`
6. **没有 JWT 令牌、没有 Authorization 请求头、没有 Bearer 令牌**
7. 请求拦截器只设置 `Content-Type`，不附加任何认证信息

## Axios 响应拦截器
- 自动展开 `response.data`
- 401/404 → `ElMessage.error("未找到请求接口")`
- 500 → `ElMessage.error("系统异常，请联系管理员")`
- 无响应/网络错误 → `ElMessage.error("无法连接到服务器，请检查网络或联系管理员")`

---

# 开发注意事项
1. 需求 → 接口设计 → 后端实现 → 前端联调
2. 先保证功能可用，再优化细节
3. 遇到报错先看日志，定位精确行号再改
4. 改代码优先用 Edit 工具，新增文件才用 Write
5. 注释用中文，代码语法（变量名、函数名、关键字）用英文

---

# 学习笔记双文件同步规则

## 触发条件
当用户指令中包含以下关键词时，自动执行增量同步：
- "补充学习笔记"、"更新学习笔记"、"添加笔记"、"记笔记"、"删除笔记"、"修改笔记"
- "学习笔记.md"、"学习笔记.html"
- 任何对 `学习笔记.md` 的增删改操作

## 新增章节
每次在 .md 中新增章节后，必须在 .html 的三个位置增量插入：
1. 桌面端侧边栏（`#desktopNav` 内最后一个 `</button>` 后新增 `<button>`）
2. 移动端标签栏（`.mobile-tabs` 内最后一个 `</button>` 后新增按钮）
3. 主内容区（`<!-- 底部留白 -->` 之前新增 `<div class="tab-panel">` 面板）

## 删除章节
每次在 .md 中删除某个章节后，必须在 .html 中同步删除：
1. 桌面端侧边栏中 `data-target="tab-N"` 对应的 `<button>` 整块
2. 移动端标签栏中 `data-target="tab-N"` 对应的 `<button>` 整块
3. 主内容区中 `id="tab-N"` 对应的 `<div class="tab-panel">` 整块
注意：删除后其他章节的编号保持不变（tab-1, tab-2, tab-3... 可以有间隔）

## 修改章节
每次在 .md 中修改章节标题或内容后，必须在 .html 中同步更新对应按钮文字和面板内容。

## 规则
- HTML 骨架已搭好（Tailwind + JS 交互 + 深色模式），只做增量编辑，绝不重新 Write 整个 HTML 文件
- 每次约 30-80 行编辑
- 操作前先对比 .md 和 .html 的章节差异，确定是新增、删除还是修改

## 内容风格要求（零基础友好）
1. **假设读者零基础**：每个术语第一次出现时都要解释
2. **从"为什么"开始**：先讲这个技术解决什么问题，再讲怎么用
3. **逐层递进**：先宏观概念，再具体实现，最后代码示例
4. **多用类比和图示**：生活化比喻 + 文本流程图
5. **代码逐行解释**：每段代码后面跟逐行注释
6. **给出记忆口诀**：每个知识点末尾一句话总结
7. **标注代码位置**：注明项目中的具体文件和行号
8. **篇幅不设上限**：讲清楚比讲得短更重要
