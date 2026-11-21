# rough-little-project
An unpolished small demo project


前端是 Vue 3 + Vite + Element Plus 技术栈，具体如下（以 package.json 和 vite.config.js 为准）：
核心框架
Vue 3	^3.5.42	前端框架（Composition API，createApp）
Vite	^8.2.2	构建工具 / 开发服务器（dev、build、preview）
vue-router	^5.5.1	路由管理，使用 Hash 模式（createWebHashHistory）+ 全局前置守卫做登录/权限拦截
Element Plus	^2.14.8	UI 组件库（ElMessage 等）
@element-plus/icons-vue	^2.3.2	Element Plus 图标
axios	^1.21.1	HTTP 请求（封装了请求/响应拦截器，见 request.js）
Sass / SCSS	^1.108.2	样式预处理（sass-embedded，在 vite.config.js 里全局注入 @/assets/css/index.scss）
构建插件 / 工具链
@vitejs/plugin-vue — 处理 .vue 单文件组件
unplugin-auto-import + unplugin-vue-components — 组件/API 按需自动导入（配合 ElementPlusResolver，样式按 Sass 引入）
vite-plugin-vue-devtools — Vue DevTools 集成
其他说明
运行环境：Node ^22.18.0 || >=24.12.0
路径别名：@ → /src（vite.config.js:26-30）
后端对接：axios 的 baseURL 指向 http://localhost:8080，携带 token 请求头，登录态存 localStorage 的 code_user
页面结构：登录/注册 + 主页（首页、相册、相册详情、回收站、攻略论坛、公告管理、管理员页、个人信息、修改密码）共 12 个视图组件，见 src/views/

后端技术栈如下：
核心技术栈
语言	Java	21	pom.xml:30
框架	Spring Boot	3.5.14	pom.xml:8
Web 层	spring-boot-starter-web	—	RESTful API / MVC
REST 层	spring-boot-starter-data-rest	—	自动暴露 REST 端点
ORM	MyBatis	3.0.5	半自动 SQL 映射
ORM 增强	MyBatis-Plus	3.5.7	通用 CRUD、条件构造器
分页	PageHelper	2.1.0	物理分页插件
数据库与数据
MySQL — mysql-connector-j 驱动，连接信息在 application.yaml:9-13（库名 photo_system，账号 root）
HikariCP 连接池（Spring Boot 默认）
工具与扩展库
Lombok — 减少样板代码（getter/setter 等）
Hutool 5.8.25 — Java 工具类库
Apache POI 5.2.3 — Office 文件（Excel/Word）处理
java-jwt (auth0) 4.3.0 — 用于生成/校验 JWT Token
Jackson — JSON 序列化，已开启大小写不敏感属性绑定（application.yaml:18-21）
开发辅助
spring-boot-devtools — 热部署
spring-boot-starter-test — 单元测试
其他配置
文件上传限制 100MB（application.yaml:15-17）
本地文件存储根目录：${user.dir}/src/main/file/（application.yaml:37-38）


