# SW-Blog · 软件协会官方博客

基于开源博客项目改造的大学软件协会官方博客，用作毕业设计项目。前台与后台统一为 **Google Material Design 3** 设计语言，支持浅色 / 深色 / 跟随系统三态与 5 套动态配色。

- 项目路径：`X:\Coder\Java\SoftwareAssociation_Blog`（Java 项目统一存放位置，已导入 IntelliJ IDEA）
- GitHub 仓库：<https://github.com/aeon20071/SW-Blog>（原 `aeon20071/SoftwareAssociation_Blog`，旧地址自动重定向）
- 访问地址：<http://localhost:8080/>
- 技术栈：Java 17 + Spring Boot 2.7.18 + MyBatis + Thymeleaf + Layui + MySQL 8.0.28
- 前端：Material Design 3 自建设计系统（CSS 变量 / tonal palette / state layer / motion），无外部运行时依赖

---

## 快速开始

1. 双击项目根目录的 `start-app.bat`：脚本会检查 8080，若数据库未启动会自动拉起 MySQL 并校验 3306 连通，然后启动应用。**MySQL 默认不随开机启动**（v2.3.0 起停用自启，避免登录时 WSH 报错弹窗），由本脚本按需拉起；单独打开 Navicat 前若 3306 未监听，先运行一次本脚本即可。
2. 浏览器打开 <http://localhost:8080/>。
3. 便携环境在 `X:\ENV`：`JDK17\jdk-17.0.21.1+2`、`MySQL80\mysql-8.0.28-winx64`；数据库脚本为 `SW-SQL.sql`。MySQL 日志：`X:\ENV\MySQL80\mysql-error.log`。
4. 数据库脚本：全新初始化执行项目根 `SW-SQL.sql`（直接建 `sw_blog_db` 库与 8 张新表）；从 v2.4.0 及更早版本的旧库升级时执行 `SW-SQL-upgrade-v3.sql`，它会把旧库完整复制到新库并按新表名重建，**旧库原样保留**，可重复执行。**升级后请把 Navicat 连接切换到 `sw_blog_db`。**

手动构建：

```bash
mvn clean package -DskipTests
java -jar target/SW-Blog-0.0.1-SNAPSHOT.jar
```

构建产物：`target/SW-Blog-0.0.1-SNAPSHOT.jar`（端口 8080，数据库 `sw_blog_db`，账号 `root / 123456`）。

## 账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 后台管理 | `admin` | `admin` |
| 前台会员（8 个） | `swa@swa.edu.cn`、`teacher@swa.edu.cn`、`president@swa.edu.cn`、`zhou@swa.edu.cn`、`ning@swa.edu.cn`、`chen@swa.edu.cn`、`man@swa.edu.cn`、`lu@swa.edu.cn` | `123456` |

## 登录记忆与后台入口

- 登录页勾选「记住我」（默认勾选）后，30 天内关闭浏览器再访问会自动登录；取消勾选、退出登录或修改密码都会立即清除该凭据，改密还会让此前签发的全部自动登录令牌失效。
- 点击右上角头像 →「后台管理」进入后台登录页（`admin / admin`）；已登录后台时菜单显示「进入控制台」。后台会话受独立拦截器保护，未登录直接访问 `/admin/**` 会跳转登录页。

## 帖子与评论互动

- 文章详情页底部互动条：收藏、点赞（可再次点击取消）、分享（复制文章链接并累计分享数），右下角 M3 snackbar 给出操作反馈。
- 每条评论支持点赞（可取消）与回复；回复对象以昵称 chip 单独展示，不污染评论正文。未登录时点赞 / 分享会提示先登录。
- 互动数据统一存 `tb_sw_blog_reaction`，唯一键 `(target_type, target_id, user_id)`，同一用户对同一目标重复点赞 / 分享不会重复计数。

## 主题与外观

- 顶栏最右侧调色板图标（后台在右上角，错误页为右下角 FAB）打开外观面板：浅色 / 深色 / 跟随系统 + 5 套配色（经典紫、深海蓝、松石绿、玫瑰红、暖阳橙）。偏好保存在浏览器 `localStorage`，首屏同步应用避免闪烁。
- URL 快捷预览：`?md3=dark&palette=ocean`、`?md3ui=theme`（直接打开外观面板）。
- 设计系统文件：`static/css/material3.css`（令牌与组件）、`static/js/material3-theme.js`（配色派生）、`static/js/material3.js`（面板与动效）、`static/fonts/roboto-latin.woff2`（本地 Roboto）。

## 主要目录

| 路径 | 说明 |
| --- | --- |
| `src/main/java/com/sw/blog` | Controller / Service / DAO / entity / util / interceptor（v2.5.0 统一包名） |
| `src/main/java/com/sw/blog/util/RememberMeUtil.java` | 登录记忆令牌签发与校验（HMAC-SHA256） |
| `src/main/java/com/sw/blog/interceptor/SWBlogAutoLoginInterceptor.java` | 自动登录（排在前台登录校验之前） |
| `src/main/java/com/sw/blog/interceptor/SWBlogAdminInterceptor.java` | 后台 `/admin/**` 会话保护 |
| `src/main/java/com/sw/blog/controller/rest/SWBlogReactionController.java` | 点赞 toggle 与分享计数接口 |
| `src/main/resources/templates` | 前台、后台、错误页 Thymeleaf 模板与公共片段 |
| `src/main/resources/static` | CSS / JS / 图片 / Layui；`css/material3.css` 为前台设计系统，`css/admin-m3.css` 为后台 M3 样式 |
| `src/main/resources/mapper` | MyBatis XML（含 `SWBlogReactionMapper.xml`） |
| `SW-SQL.sql` | 全新安装：建 `sw_blog_db` 库、8 张 `tb_sw_blog_*` / `tb_post_*` 表与演示数据 |
| `SW-SQL-upgrade-v3.sql` | 旧库 → 新库表迁移脚本（完整复制数据、旧库保留、可重复执行） |
| `src/main/resources/static/images/sw-blog-logo-m3.svg` | 纯 SW-Blog 标识（含 `© 2026 aeon20071` 署名） |
| `start-app.bat` | 一键启动（含 MySQL 拉起与连通校验） |

---

## 版本历史（完善内容按版本记录）

> 说明：以下版本按实际完成顺序编号；v0.9.0–v2.3.0 已随 `26423e3` 推送到 GitHub，v2.4.0 及之后的改动另记。
> 历史条目中的旧品牌 / 旧内部标识在 v2.5.0 全面重命名后，已按新命名回填或改写为中性描述，避免文档与源码不一致。

### v0.9.0 · 项目导入基线（2026-12-02）

- 从 GitHub `aeon20071/SoftwareAssociation_Blog` 克隆到 `X:\Coder\Java\SoftwareAssociation_Blog`，导入 IntelliJ IDEA 并打开。
- 修复克隆失败：`gitlab.com` 被 DNS 解析到 `127.0.0.1`、仓库地址实际在 GitHub；配置本机代理 `http://127.0.0.1:10081` 后克隆成功。
- 原始状态：Java 8 / Spring Boot 2.x 早期版本，Layui 前台 + H+ Bootstrap 后台，MySQL 数据库待导入。

### v1.0.0 · 运行环境现代化（2026-12-02）

- 升级到 LTS 组合 **Java 17 + Spring Boot 2.7.18**，MyBatis starter 2.3.2、MySQL 驱动 8.0.33，移除 `mybatis-generator`；不做 jakarta 全量迁移、不改业务代码。
- 配置阿里云 Maven 镜像；适配 Boot 2.7：`ErrorPageController` 改用 `ErrorAttributeOptions`、Thymeleaf 后台视图名去掉前导斜杠。
- 安装便携环境 `X:\ENV`（JDK17 + MySQL 8.0.28 + `my.ini`），不写注册表、不装系统服务；上传目录 `D:\upload`。
- 编写 `X:\ENV\start-mysql.bat` 与项目根 `start-app.bat`，应用启动于 8080，日志 0 ERROR。

### v1.1.0 · 品牌统一 SW-Blog（2026-12-02）

- 旧品牌标识统一为 `SW-Blog` / `SWBlog` / `swBlog` / `sw-blog` 四种写法：35 个文件 / 82 处替换 / 9 个文件重命名。
- `pom.xml` artifactId 与产物改为 `SW-Blog-0.0.1-SNAPSHOT.jar`，主类改为 `SWBlogApplication`，页面文案、图片、脚本、SQL 注释同步。
- 当时保留原内部结构标识（包名 / 库名 / 表名 / 业务类名），仅统一可见品牌；这些标识在 **v2.5.0** 已全部改为 `com.sw.blog` / `sw_blog_db` / `tb_sw_blog_*` / `SWBlog*`。

### v1.2.0 · 内容重构为软件协会官方博客（2026-12-02）

- 清空旧演示数据，重写建库脚本 `SW-SQL.sql`；当时的旧库备份另存于 `X://ENV//MySQL80//`。
- 新数据：8 个用户、8 个分类、6 条协会公告、20 篇帖子、81 条评论、73 条收藏；时间用 `DATE_SUB(NOW(), INTERVAL n HOUR)` 保证「本周热议」有数据。
- 首页侧栏改为「协会常用资源」，各页页脚统一 2026 / 软件协会。

### v1.3.0 · 后台修复与验证码重做（2026-12-02）

- 修复 `/admin/toBlogsSet` 500：`blogset.html` 片段引用去掉前导斜杠，清理 H+ 模板中的假公司数据。
- 重做验证码：自绘高清 PNG、4 位字符、剔除易混淆的 `0/O/1/I`；修复大小写死结、长度反逻辑与 `verifyCode=null` 绕过；改为 null 安全、大小写不敏感、成功后一次性失效。
- 5 处控制器校验统一；5 个模板统一 `maxlength=4` 与点击刷新；输入框与图片同行等高，加入低对比波浪 / 圆点纹理与轻微倾斜。

### v1.4.0 · Material Design 3 视觉统一（第一版，2026-12-02）

- 新增 `static/css/material3.css`：M3 baseline light 色板（primary `#6750A4`、container `#EADDFF`、error `#B3261E` 等）、形状 scale、elevation、state layer、排版比例。
- 本地化 `static/fonts/roboto-latin.woff2`，不依赖外网；覆盖 Layui 前台、H+ 后台、4 个错误页。
- 当时 H+ 后台样式中的 85 处旧主色批量替换为 M3 取色；后台图表 JS、详情页内联色、验证码 PNG 绘制色同步；新增 `sw-blog-logo-m3.svg`（该 H+ 静态目录在 v2.1.0 后台 M3 化后已失去引用，v2.5.0 清理删除）。

### v1.5.0 · M3 设计系统重做（官网语言，2026-12-05）

- 对照 m3.material.io 重写设计令牌：完整 light/dark color roles、shape scale（4/8/12/16/28/32/full）、display→label 排版、tonal elevation、emphasized easing；统一 1200px 网格与 24px gutter，卡片去描边改用 surface 层级。
- 新增首页官网式 hero（大标题 + pill 主按钮 + 大圆角色块）；登录 / 注册改为 480px 居中卡片、标签在上的栅格。
- 新增 `material3-theme.js`：5 套配色按 M3 五组 tonal palette 从种子色实时派生；浅色 / 深色 / 跟随系统三态、OS 变化响应、localStorage 持久化、head 同步执行防闪烁、`theme-color` 与验证码色相同步。
- 新增 `material3.js`：bottom sheet 外观面板、ripple 水波、卡片错峰入场、滚动 app bar elevation、主题平滑过渡，兼容 `prefers-reduced-motion`。
- 后台图表颜色改为读取当前主题 token；10 处模板统一接入主题资源。

### v1.6.0 · 启动与运维稳定性（2026-12-05）

- `start-app.bat` 改为一键脚本：检测 8080 避免重复启动、检测 3306 自动拉起 MySQL、用 `mysql -e "select 1"` 校验连通后才启动应用。
- MySQL 开机自启：新增 `X:\ENV\start-mysql-hidden.vbs`（无窗口启动 + 重复实例检测）与启动文件夹 `SW-Blog MySQL.vbs`；`start-mysql.bat` 采用「隐藏启动 → 检测 3306 → 失败回退独立进程」双保险，等待用 `ping` 避免隐藏控制台下 `timeout` 失效。
- 新增 MySQL 错误日志 `X:\ENV\MySQL80\mysql-error.log`；Navicat 连接勾选「自动连接」（`AutoConnect=1`），连接参数 `localhost:3306 / root`。
- 实测常驻成本：约 427 MB 内存（31.4 GB 的 1.33%）、空闲 CPU 0%；因此采用常驻而非「打开 Navicat 才启动」，避免网站与 Navicat 互相断库。

### v1.7.0 · 界面细节修订（按《修改.pdf》8 项，2026-12-05）

1. **外观面板状态同步**：修复主题变更事件派发在 `window` 而监听在 `document` 导致按钮不刷新的 bug；点击后立即同步选中态；分段按钮改为整块填充 `secondary-container`，选中样式铺满按钮。
2. **本周热议边距**：与协会公告统一为 `--md-gutter` 左右边距、12px 行距与 `outline-variant` 分隔线，消除拥挤。
3. **排序按钮对齐**：「按最新 / 按热议」从绝对定位改回 flex 流内 `margin-left:auto`，与「默认 / 周榜 / 月榜」上下对齐。
4. **发布 / 编辑文章表单**：去掉「标题」「所在专栏」「验证码」外显标签，提示改为输入框 / 下拉框内 placeholder；验证码行 flex 同行等高，隐藏「点击换一张」文字提示；wangEditor 工具栏与编辑区改为跟随明暗主题的 tonal 表面（深色模式不再白底）。
5. **头像下拉菜单**：重做为 M3 menu（20px 大圆角、`surface-container-high`、elev-3、48px 菜单项与 state layer），图标换成 Material 线性 SVG。
6. **帖子元素排列**：标题、编辑按钮、浏览量、作者行、时间改为 flex 栅格并统一间距；作者头像取消绝对定位，消除头像与时间的重叠。
7. **评论区主次**：评论区改用更低层级 surface 并去掉阴影，标题改为左对齐 section title + 评论数；评论项改为独立圆角卡片，头像 / 昵称 / 时间 / 正文 / 操作分层排列。
8. **回复区主次**：回复表单改为评论卡片内的独立 tonal 容器；去掉「验证码」外显标签与「点击换一张」文字，提示收进 placeholder，按钮行单独对齐。

### v1.8.0 · 登录记忆与后台会话保护（2026-12-05）

- 登录页新增「记住我 · 30 天内无需重复登录」M3 复选框（默认勾选）；勾选后下发 `HttpOnly` cookie `swBlogRemember`（`Constants.REMEMBER_ME_COOKIE`，30 天有效期）。
- 新增 `RememberMeUtil`：令牌格式 `userId:expiresAtMillis:HmacSHA256(payload)`，HMAC 密钥由服务端常量与用户 `passwordMd5` 组成，无法伪造且改密即失效。
- 新增 `SWBlogAutoLoginInterceptor`，注册在 `SWBlogWebMvcConfigurer` 中且**排在前台登录校验之前**，对非静态请求恢复 `session`；校验签名、过期时间与账号状态，封禁账号或无效令牌一律清除 cookie 并要求重新登录。
- `SWBlogUserController`：`/login` 接收 `rememberMe`，登录成功写 cookie / 未勾选清 cookie；退出改为 `GET /logout` 并清 cookie；改密成功后同样清除，且旧令牌因密码 MD5 变化而作废。
- 新增 `SWBlogAdminInterceptor` 保护 `/admin/**`（仅放行登录页、登录请求与后台静态资源）；`SWBlogAdminController` 登录成功写 `session.swBlogAdmin`（`Constants.ADMIN_SESSION_KEY`），并补充后台退出入口与已登录自动跳控制台。
- 头像下拉菜单新增「后台管理」/「进入控制台」入口，按后台会话状态切换，保留 M3 线性 SVG 图标与 48px 菜单项。

### v1.9.0 · 侧栏统一、发帖页防重叠与个人页面 M3 翻新（2026-12-05）

- 首页与详情页右侧三块卡片（协会公告、本周热议、协会常用资源）统一为 `.md3-sidecard`：共用 `.md3-side-list` / `.md3-side-dot` / `.md3-side-link` / `.md3-side-meta`，宽度、标题高度、列表行高、分隔线与左右边距完全一致；每块加入 M3 线性 SVG 图标与条数 / 评论数 meta，标题不再呆板。
- 发表 / 编辑文章页：外层 `#wangEditor` 由写死 `height:260px` 改为 `height:auto`，编辑区 `.w-e-text-container` 固定 260px，避免「工具栏 + 编辑区」溢出压住验证码行；`.md3-editor-form` 统一表单栅格间距与提示文本，解决截图中的元素重叠。
- 我的主页、用户中心、基本设置重写为 `.md3-user-shell` + `.md3-user-grid` 栅格：主页用 `.md3-profile` hero 与状态 chips 取代旧的绝对定位 `.fly-home`；用户中心用原生 `.md3-user-tabs` 切换「我发的帖 / 我收藏的帖」；基本设置用 `.md3-field-grid` 排布资料、头像、密码三块。
- 基本设置修正旧 `if (newPassword != newPassword)` 恒假逻辑，改为与确认密码比较；改密成功后提示重新登录并说明「记住我」令牌会失效。

### v2.0.0 · 帖子收藏 / 点赞 / 分享与评论点赞 / 回复（2026-12-05）

- 新增互动表（现名 `tb_sw_blog_reaction`）：唯一键 `(target_type,target_id,user_id)`，统一存放 `post_like` / `post_share` / `comment_like`；当时的增量脚本已由 v2.5.0 的 `SW-SQL-upgrade-v3.sql` 取代，全新安装直接由 `SW-SQL.sql` 建表。
- 新增 `SWBlogReaction` 实体、`SWBlogReactionMapper` + XML、`SWBlogReactionService` / Impl、`SWBlogReactionController`：`POST /like/{targetType}/{targetId}` 为点赞 toggle（已点赞则删记录，返回 `{liked,count}`）；`POST /share/{postId}` 用 `ON DUPLICATE KEY UPDATE` 记录分享并累计数，同一用户重复分享不重复计数；未登录在控制器内返回「请先登录后再…」。
- `jie/detail.html` 整页重写：帖子互动条含收藏（复用 `/addCollect`、`/delCollect`）、点赞、分享（`navigator.clipboard` + `execCommand` 回退复制链接后上报），并加入 M3 snackbar 轻提示；右侧栏同步替换为三块统一 `.md3-sidecard`。
- 评论新增点赞按钮与回复按钮：回复只设置 `parentCommentUserId` 并显示 `replyToNickName` chip，`SWBlogPostCommentServiceImpl` 不再把 `@昵称：` 拼进 `commentBody`；`SWBlogCommentListEntity` 增加 `likeCount / currentUserLiked / replyToNickName`。
- `SWBlogPostController#detail` 一次性批量查询评论点赞数与当前用户点赞集合，避免 N+1；同时注入 `currentUserLikeFlag / postLikeCount / postShareCount` 并做 null-safe 处理。
- `material3.css` 追加互动条、评论按钮、回复 chip、snackbar 等 M3 组件样式。

### v2.1.0 · 后台 M3 控制台与常用功能（2026-12-05）

- 新增 `static/css/admin-m3.css` 与 `templates/admin/common/head_Component.html`，后台与前台共用同一套 `--md-*` 令牌与主题脚本，深浅色 / 5 套配色切换保持一致；彻底移除 H+ 的 fixed-sidebar + iframe 结构，改为 `.admin-shell` CSS Grid（248px sticky 侧栏 + 内容区）+ `.admin-topbar` M3 top app bar。
- 控制台 `index_v1.html` 整页重写：4 张统计卡（注册会员 / 文章总数 / 评论总数 / 待审核）、6 个常用功能快捷入口、快速发布公告、互动概览（点赞 / 分享数）、待审核文章表与最近文章表。
- 新增 `/admin/approveAll` 一键通过待审文章；`toindex` 注入 `PendingNum / LikeNum / ShareNum / recentPosts / adminName`；移除 `toBlogs` 中的调试 `System.out.println`。
- 文章审核 `blog.html`、公告管理 `blogset.html`、会员管理 `clients.html`、后台登录 `login.html` 全部改为 M3 卡片 / 表格；侧栏 `nav_Component.html` 改为 `nav(active)` 片段、`top2_Component.html` 改为 `top(title, subtitle)` 片段。
- 会员搜索无结果时展示空态并抽取 `fillUserAdminModel(...)`，不再 `allUser.get(0)` 越界 500；删除 H+ 模板遗留的假公司数据。

### v2.2.0 · 端到端与布局验证（2026-12-05）

- `mvn clean package -DskipTests` BUILD SUCCESS；Maven 使用 IDEA 自带 `X:\Programs\JetBrains\IntelliJ IDEA 2025.2.1\plugins\maven-plugin\lib\maven3\bin\mvn.cmd`，`JAVA_HOME` 指向便携 JDK17。
- 端到端脚本 `v2_step2.py`：登录记忆（无 session 仅凭 cookie 访问 `/myCenter`）、退出清除 cookie、帖子 / 评论点赞 toggle、分享计数、后台登录保护、后台页面渲染 —— **23/23 通过**。
- CDP 几何验证 `v2_layout_check.py`：发帖页编辑器 / 验证码 / 按钮矩形互不重叠且间距合适、三块侧栏卡宽度 384px / 标题 93px / 行高 67px 完全一致且均带图标、后台 top app bar 与内容区不重叠、统计卡互不重叠、常用功能 6 个、无旧假数据 —— **15/15 通过**。

### v2.3.0 · 停用 MySQL 开机自启并修复 WSH 报错（2026-12-06）

- 问题：开机自启链路 `启动文件夹 SW-Blog MySQL.vbs` → `X:\ENV\start-mysql.bat` → `wscript.exe X:\ENV\start-mysql-hidden.vbs` → 隐藏启动 mysqld。其中 `start-mysql-hidden.vbs` 用 `GetObject("winmgmts:\\.\root\cimv32")` 做进程检测且无错误处理，登录早期 WMI 服务未就绪时抛出未捕获的 VBScript 运行时错误，弹出 Windows Script Host 错误框并卡住隐藏的 bat 窗口。
- 撤销 v1.6.0 的开机自启：启动文件夹的 `SW-Blog MySQL.vbs` 改为纯注释的空操作（保留文件、随时可恢复），开机不再启动 MySQL、不再弹错；原件与隐藏脚本原件均备份在 `X:\ENV\backup-startup-20261206\` 并逐字节校验。
- 根治手动启动时的同类报错：`start-mysql-hidden.vbs` 去掉 WMI 进程检测（调用方 `start-mysql.bat` 已用 3306 监听做判断，不会重复启动），改为 `On Error Resume Next` + `WScript.Quit 0` 静默执行，`sh.Run` 的命令行参数保持原样；即使脚本宿主或路径异常也不会再弹阻断式错误框，bat 后续的 3306 检测与 `start /min` 回退分支仍可兜底。
- 影响与替代方案：MySQL 不再开机常驻，网站与 Navicat 需要数据库时双击 `start-app.bat` 即可（脚本自动检测 3306 并拉起）。注册表 `Run` 项与计划任务中均无相关自启条目，无需额外清理。
- 验证：静态检查确认启动项已无任何启动调用、隐藏脚本已无 `winmgmts` / `ExecQuery` 代码；文件保持 LF + 纯 ASCII 无 BOM（与原文件一致）；当前 3306 / 8080 均未监听，未启动任何服务。实际执行脚本的运行时验证被本机安全策略拦截（禁止调用脚本宿主执行任意代码），故未实跑，需下次开机 / 双击 `start-app.bat` 时确认。

### v2.4.0 · 推送 GitHub 与仓库基本信息同步（2026-12-06）

- 将 v0.9.0–v2.3.0 的全部改动一次性提交为 `26423e3`（79 个文件、+6323 / −3483）并推送到 `main`；`app.log` 加入 `.gitignore`，不进入仓库。
- GitHub 仓库由 `aeon20071/SoftwareAssociation_Blog` 重命名为 **`aeon20071/SW-Blog`**，本地 `origin` 同步更新，旧地址由 GitHub 自动重定向；本地目录 `X:\Coder\Java\SoftwareAssociation_Blog` 保持不变，避免影响 `start-app.bat` 与 IDEA 项目路径。
- 更新仓库 About：描述改为 SW-Blog / M3 / Java 17 + Spring Boot 2.7.18 的中英双语简介；新增 8 个 topics（`java`、`spring-boot`、`material-design-3`、`thymeleaf`、`mybatis`、`mysql`、`blog`、`graduation-project`）；网站留空。
- 同步替换项目内 **19 个文件 / 21 处**旧仓库链接（页脚、详情页资源卡、issue 链接、Java `@link` 注释），统一指向 `https://github.com/aeon20071/SW-Blog`；README 的 v0.9.0 历史记录保留当时的旧仓库名以保持史实。

---

### v2.5.0 · 项目清理、统一 SW-Blog 命名与个人信息水印（2026-12-06）

**1. 清理无用与过时文件（约 58 MB）**

- 删除 `src/main/resources/static/admin/` 下 **222 个** H+ / Bootstrap 旧后台静态资源：v2.1.0 后台已改为 M3 Grid，模板中零引用，属于纯遗留。
- 删除 `static-files/` 下 7 个旧版截图与旧品牌 logo（含旧品牌字样与原作者推广水印，README 从未引用）。
- 删除 `app.log`（93 KB 运行日志）、`target/` 构建产物（49 MB）、与 `SW-SQL.sql` 逐字节相同的 `src/main/resources/sw-blog-schema.sql` 副本、以及 2 张未被引用的原作者推广图（`my-book01.png`、`my-gzh-qrcode.jpg`）。
- 删除语义失效的 `SW-SQL-upgrade-v2.sql`（改名后指向新库却只做增量补表），由 `SW-SQL-upgrade-v3.sql` 取代。
- 保留 `LICENSE`（GPL v3）与第三方 JS / CSS 库的原版权头——它们属于上游作者与 FSF，不是本项目水印，按协议不得修改。

**2. 全面统一命名（源码 / 配置 / 文件名 / 数据库）**

- Java 包名由旧三段式 → **`com.sw.blog`**，同步迁移 `src/main/java` 与 `src/test/java` 下两处旧包目录；`@MapperScan`、MyBatis XML 的 `namespace` / `parameterType` / `resultType`、`logging.level.*`、`pom.xml` 的 `groupId` 全部同步。
- **40 个文件名**去掉旧前缀改为 `SWBlog*`（Controller / Service / DAO / entity / 6 个 Mapper XML），类名、接口名、方法名（`getSWBlogPostById` 等）、变量名与 Thymeleaf model key 一次性有序替换，Java 与模板严格对应。
- 数据库标识：旧库名 → **`sw_blog_db`**；5 张带旧标识的表（admin / post / reaction / title / user）统一为 **`tb_sw_blog_*`**；原本不含旧标识的 `tb_post_category` / `tb_post_collect_record` / `tb_post_comment` 名称不变。
- 新增 `SW-SQL-upgrade-v3.sql`：`CREATE TABLE ... LIKE` + `INSERT ... SELECT` 把旧库 8 张表完整复制到新库并按新表名重建，**旧库原样保留作回滚备份**，脚本可重复执行；Navicat 需改连 `sw_blog_db`。
- 全项目文本文件、文件名与 jar 内 class 名均已无任何旧品牌标识残留。

**3. 个人信息水印**

- 13 个 Java 文件头的原作者版权声明与「严肃声明」注释统一替换为 `Copyright (c) 2026 aeon20071` + 作者 / 仓库链接；异常页 `author` 变量同步改为 `aeon20071`。
- 9 个前台页脚、后台侧栏 / 登录页、4 个错误页统一显示 `© 2026 aeon20071`；新增 `.md-error-foot` 样式保证水印不与其他元素重叠。
- 重做 `static/images/sw-blog-logo-m3.svg` 为纯 SW-Blog 标识并加入 `© 2026 aeon20071` 署名；删除带旧品牌字样的 `sw-blog-logo.png`。

**4. 验证**

- 数据库迁移：新库 8 张表、225 行数据逐表与旧库一致（20 帖 / 8 用户 / 81 评论 / 73 收藏 / 28 互动 / 6 公告 / 8 分类 / 1 管理员），旧库 8 张表保留；备份在 `X://ENV//backup-db-swblog-20261206//`。
- `mvn clean package -DskipTests` BUILD SUCCESS；`Started SWBlogApplication in 3.023 seconds`，日志 0 ERROR。
- 端到端 `v2_step2.py`：**23/23 通过**（登录记忆、自动登录、退出清 cookie、帖子 / 评论点赞 toggle、分享计数、8 个前台页面、后台登录保护与 4 个后台页面）。
- 专项校验：页面无旧品牌字样且带个人信息水印；删除 222 个旧资源后所有引用到的 CSS / JS / 图片仍 200；jar 内无旧前缀 class 名；`application.properties` 指向 `sw_blog_db`。

---
## 备注

- 页面打不开且 8080 在监听时，优先检查 3306 / mysqld：数据库没起会让请求挂住超时，而非应用报错。
- MySQL 开机自启已于 v2.3.0 停用：启动文件夹的 `SW-Blog MySQL.vbs` 保留但改为空操作，原件备份在 `X:\ENV\backup-startup-20261206\`。需要恢复自启时，把 `SW-Blog MySQL.vbs.bak` 复制回启动文件夹覆盖即可。
- 回退 M3 皮肤：移除各模板中的 `/css/material3.css` 引用即可，业务接口与数据库不受影响。
- 数据库名与表名自 v2.5.0 起为 `sw_blog_db` / `tb_sw_blog_*`；迁移前的旧库仅作备份保留，Navicat 连接请指向新库，否则看到的是未更新的旧数据。
- 个人信息水印统一为 `aeon20071`（`© 2026`）：位于 Java 文件头、各页页脚、错误页、后台侧栏与 SVG logo。`LICENSE` 与第三方库版权头按协议保留原样。
- 从 v2.4.0 及更早版本升级时执行 `SW-SQL-upgrade-v3.sql`：把旧库完整复制到 `sw_blog_db` 并按新表名重建，旧库保留作备份；执行后 Navicat 需改连新库。全新初始化直接用 `SW-SQL.sql`。
- 验收脚本 `v2_step2.py`（端到端）与 `v2_layout_check.py`（CDP 几何）在 `X:\ENV\pdf-modify-work\`，属于本地验收工具，不在项目源码内。
