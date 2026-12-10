# SW-Blog · 软件协会官方博客 / Official Software Association Blog

## 1. 说明 Description

这是一个面向大学软件协会的 Java Web 博客系统，基于开源博客项目改造而成。前台与后台统一采用 **Google Material Design 3** 设计语言，支持浅色 / 深色 / 跟随系统三种主题模式与 5 套动态配色，覆盖文章发布与审核、会员与评论互动、收藏点赞分享、后台内容管理等完整博客链路。

This is a Java web blog for a university software association, adapted from an open-source blog project. Both the front-end and back-end share a unified **Google Material Design 3** design system, with light / dark / system theme modes and five dynamic color palettes. It covers the full blog workflow: post publishing and review, member and comment interaction, favorites / likes / shares, and back-end content management.

**技术栈 / Tech Stack**

| 层次 | 技术 |
| --- | --- |
| 后端 | Java 17 · Spring Boot 2.7.18 · MyBatis 2.3.2 |
| 视图 | Thymeleaf 3.0（`layui.js` 仅保留 jQuery / ajax 能力，视觉层已全部替换为自建 M3 组件） |
| 数据库 | MySQL 8（utf8mb4） · HikariCP |
| 构建 | Maven 3.6+ · 可执行 jar |
| 前端 | 自建 Material Design 3 设计系统（CSS 变量 / tonal palette / state layer / motion） |

**运行环境 / Environment**：JDK 17、Maven 3.6+、MySQL 8.0+，现代 Chromium / Edge / Firefox 浏览器。

**仓库地址 / Repository**：<https://github.com/aeon20071/SW-Blog>

## 2. 功能特性 Features

### 2.1 前台门户 Front-end

- **文章列表**：默认 / 周榜 / 月榜三种排序视图，支持按最新 / 热议排序，并按协会分类（协会公告、技术分享、活动回顾、学习资源、问答讨论、项目展示、招新纳新、其它）筛选。
- **文章详情**：展示阅读量、作者、发布时间与正文；支持收藏、点赞（再次点击取消）、分享（复制文章链接并累计分享数），操作反馈由 M3 snackbar 给出。
- **评论体系**：评论支持点赞（可取消）与回复；回复对象以昵称 chip 单独展示，不污染评论正文；未登录时点赞 / 分享 / 评论会提示先登录。
- **站内通知**：文章审核通过、帖子被评论、评论被回复、被关注时通知对应会员；顶栏铃铛带未读红点，M3 下拉面板展示通知来源、摘要与所属文章，点击跳转对应帖子 / 评论锚点，支持单条已读与一键全部已读；通知分「收件箱 / 归档」两栏、分页「加载更多」、单条归档 / 取回 / 删除与清空归档（v3.4.0）。
- **社区关系与成长**：可关注其他会员并在个人主页查看关注数 / 粉丝数；社区积分按注册、每日登录、发帖、评论、被点赞、关注累计，自动换算 1–6 级社区等级（Lv.1 见习会员 → Lv.6 博客元老）；满足发帖 / 评论 / 积分 / 粉丝 / 注册时长条件自动授予 7 种勋章，主页以 M3 chip 展示（v3.4.0）。
- **邮件通知兜底**：个人设置「通知」页可开启邮件通知；站长在站点配置填入 SMTP 服务器 / 端口 / 账号 / 授权码并开启后，站内通知会同时发一封 HTML 邮件到登录邮箱，发送失败只记日志不影响站内主流程（v3.4.0）。
- **用户体系**：邮箱注册 / 登录、图形验证码、30 天「记住我」、个人主页、用户中心（我的帖子 / 我的收藏）、资料与头像修改、密码修改；密码用 PBKDF2 加盐存储，登录失败 5 次锁定 15 分钟（v3.1.0）。
- **内容安全**：富文本正文入库前按白名单清洗，剥离 `script`、`onerror`、`javascript:` 等危险内容，保留安全排版标签与站内图片（v3.1.0）。
- **内容工作流**：发帖可填写摘要、封面与标签，生成 SEO slug；支持存草稿（`post_status=3`）与定时发布（`post_status=4`，到点自动转公开）；编辑文章前自动存档旧版本，编辑及以上可查看历史正文（v3.2.0）。
- **标签归档**：标签云 `/tag` 与按标签筛选 `/tag/{tagName}`，标签使用数只统计已发布文章（v3.2.0）。
- **SEO 分发**：`/sitemap.xml`、`/robots.txt`、`/rss.xml`，详情页 canonical / Open Graph / JSON-LD 结构化数据（v3.2.0）。
- **可信统计**：同一访客当天对同一文章只记一次有效浏览（匿名 cookie 去重），浏览记录保留来源与登录用户（v3.2.0）。
- **评论治理**：敏感词替换、可配置先审后发、评论编辑留痕、楼中楼回复与举报入口（v3.2.0）。
- **站点数据分析**：后台「数据分析」页按浏览记录汇总今日 / 近 7 天 / 累计 PV 与 UV，展示近 7 天趋势、来源分布与热门文章 TOP 10；管理员及以上可见（v3.7.0）。
- **Markdown 写作**：发帖 / 编辑页可在富文本与 Markdown 间切换，Markdown 经轻量渲染器转换为 HTML 后再走白名单清洗；wangEditor 已本地化，离线可用。Markdown 原文单独保存，编辑时无损回填（v3.7.0）。
- **相关阅读**：文章正文末尾按共同标签推荐相关阅读，按标签命中数与阅读量排序（v3.7.0）。
- **评论增强**：评论支持 `@昵称` 提及并通知被提及者；可按「最新 / 最赞」排序；点赞数低于站长配置阈值的低赞评论默认折叠，点击展开；用户主页分「文章 / 评论 / 收藏」三栏（v3.7.0）。
- **邮件订阅**：`/subscribe` 页支持读者订阅，双重确认（邮件令牌）后生效，新文章发布时群发通知，每封邮件附带一键退订链接；默认关闭，需站长开启 `subscription_enabled` 并配置 SMTP（v3.7.0）。
- **侧边栏**：协会公告、本周热议、常用资源三类卡片，样式与间距统一。
- **错误页**：400 / 404 / 5xx 统一错误页，跟随站点主题。

### 2.2 后台管理 Back-end

- **站点概览**：注册会员、文章总数、评论总数、待审核文章四张统计卡片。
- **文章审核**：文章通过 / 驳回、一键通过全部待审文章。
- **公告管理**：首页公告的发布与删除。
- **会员管理**：会员搜索、禁言 / 解禁、封禁 / 解封、删除会员、分配角色；等级严格低于自己的账号才可操作，同级与更高等级受保护。删除改为软删除，账号不可登录但帖子、评论、收藏数据保留（v3.1.0）。
- **统一账号与五级权限**：前后台共用同一账号，`user_role` 0=会员、1=认证作者、2=编辑、3=管理员、4=站长，连同未登录游客构成六级访问层。编辑及以上可进后台，管理员及以上可管会员与查看审计，站长独有授予管理级角色的权限。
- **操作审计**：文章审核、公告增删、会员状态变更、角色分配与删除账号写入 `tb_sw_blog_audit_log`，后台「操作审计」页展示最近 100 条记录（管理员及以上）。
- **写操作防护**：后台审核 / 公告 / 会员 / 角色变更全部改为 POST，并校验会话 CSRF 令牌；会话与「记住我」cookie 均带 `SameSite=Lax`（v3.1.0）。
- **评论管理**：按状态筛选评论，对待审评论执行通过 / 标记垃圾；编辑及以上可访问（v3.2.0）。
- **举报管理**：查看评论举报，选择删除评论或忽略；重复举报由唯一键拦截（v3.2.0）。
- **站点配置**：站长可改站名 / 副标题 / SEO 描述与关键词 / 页脚 / 备案号 / 评论审核开关 / 敏感词，前台与 SEO 输出即时生效（v3.2.0）；v3.4.0 增加 SMTP 邮件参数与总开关。
- **数据备份与恢复**：站长专属「数据备份」页，一键导出全部业务表的建表语句与数据为 UTF-8 SQL 文件，或上传 ≤10MB 的 SQL 脚本恢复；危险语句（`DROP DATABASE` / `GRANT` / `INTO OUTFILE`）被拒绝，导出与恢复均写操作审计（v3.4.0）。
- **内容自动审核**：发文与评论按可解释的风险评分自动分流——硬拒绝词直接拒绝（可信角色也不豁免），普通敏感词 / 外链密度 / 联系方式 / 重复字符 / 内容过短 / 新账号 / 历史被拒等加权计分，高分拒绝、中分转人工、低分自动放行；草稿与定时发布不受影响，垃圾评论静默丢弃；站长后台可配置 13 项规则、查看今日审核统计与决策日志，并可按新规则批量重审待审内容（v3.5.0）。
- **上传安全加固**：仅允许 JPG / PNG / GIF / WEBP / BMP，同时校验扩展名、MIME 与文件头魔数，杜绝把脚本改成图片上传；单文件 ≤5MB，文件名改为时间戳 + UUID，批量上传部分失败会回滚已落盘文件；上传目录返回 `X-Content-Type-Options: nosniff` 与 `Content-Security-Policy: sandbox` 响应头（v3.6.0）。
- **独立搜索**：`/search` 页面支持空格分隔的多关键词 AND 检索、相关度 / 最新 / 热门排序、分类筛选与分页；命中词先 HTML 转义再用 `<mark>` 高亮，杜绝摘要 XSS；默认只搜标题 / 摘要 / 标签以避免大字段全表扫描，站长可在 `application.properties` 设置 `blog.search.include-content=true` 开启正文搜索（v3.6.0）。
- **媒体库**：编辑及以上可在后台「媒体库」查看所有上传文件，按网格展示缩略图、大小与上传者，支持复制图片地址与删除（同时删除磁盘文件）；展示文件总数与占用容量（v3.7.0）。
- **恢复快照与回滚**：每次 SQL 恢复前自动生成当前库快照（最多保留 5 份），核心表缺失或用户表为空即判定异常并自动回滚；黑名单扩展到删库 / 改权限 / TRUNCATE / ALTER TABLE / 无 `IF EXISTS` 的 DROP TABLE 等，SQL 按引号状态正确切分，避免正文分号截断语句；站长可在「数据备份」页手动创建快照、回滚或删除，全部写操作审计（v3.6.0）。

### 2.3 外观与主题 Appearance

- Material Design 3 自建设计系统：设计令牌、形状尺度、层级、state layer 与动效。
- 浅色 / 深色 / 跟随系统三态；5 套配色（经典紫、深海蓝、松石绿、玫瑰红、暖阳橙）按 M3 tonal palette 从种子色实时派生。
- 主题偏好保存在浏览器 `localStorage`，首屏同步执行避免闪烁；动效兼容 `prefers-reduced-motion`。
- **M3 弹窗与动效（v3.11.0）**：全站提示 / 确认 / 输入对话框由自建原生 `<dialog>` 组件提供（Snackbar、alert、confirm、prompt），替代 layui layer 与原生 `alert` / `confirm`；动效含列表交错入场、整页淡入、页面间容器变换、点赞 / 关注弹跳与数字跳动、tab 滑动指示条，时长与缓动全部取自 M3 motion token，`prefers-reduced-motion` 下复位。
- **多端响应式（v3.3.0）**：覆盖 280px 折叠屏外屏、手机、折叠屏展开态、平板竖 / 横屏与 PC；分类栏在平板恢复单排横向滚动，窄屏顶栏 / 表单 / Hero 自动压缩，后台表格在小屏自动转为带列名的卡片，无横向溢出。

### 2.4 工程化 Engineering（v3.8.0）

- **Flyway 版本化迁移**：`db/migration/V1__baseline.sql` 为全新库的完整 schema 与演示数据，`V11__engineering.sql` 登记工程化版本；已有库在版本 10 自动基线接管（不重放历史脚本），应用启动即执行校验，迁移历史落在 `flyway_schema_history`。根目录的 `sw-sql.sql` 供手工安装 / 排障使用；历史逐版本升级脚本已移除。
- **GitHub Actions CI**：`.github/workflows/ci.yml` 使用 JDK 17 + MySQL 8.0 服务，空库由 Flyway 自动建表，推送 / PR 到 `main` 时自动跑全量测试并打包上传 jar。
- **OpenAPI 3 与 Swagger UI**：`/v3/api-docs` 与 `/swagger-ui.html` 输出接口文档，标注会话 Cookie 与 CSRF 令牌要求。
- **健康检查与指标**：`/actuator/health`（含 liveness / readiness）、`/actuator/info`（应用版本、时区、数据库迁移版本）、`/actuator/metrics`，仅暴露必要的三类端点。
- **参数化测试**：权限矩阵覆盖 5 角色 × 14 权限点及非法角色回退；备份恢复覆盖 17 类危险语句、注释伪装、空白输入与 SQL 切分；危险脚本在快照之前拦截的用例也参数化。
- **缓存层**：Spring Cache + Caffeine（默认上限 500 条、5 分钟过期）用于标签与分类等稳定只读数据，写操作自动失效；站点配置保留既有内存缓存。
- **i18n 与时区**：`?lang=zh_CN` / `?lang=en_US` 切换界面语言并写入 Cookie（30 天）；`blog.timezone` 统一 JVM / Jackson / 模板时区，默认 `Asia/Shanghai`。

## 3. 系统设计 System Design

### 3.1 整体架构

项目采用经典的 Spring Boot 分层架构，Thymeleaf 服务端渲染，不分离前后端：

```
浏览器 Browser
   │  HTTP / 表单 / fetch
   ▼
拦截器链 Interceptor Chain
   ├─ SWBlogAutoLoginInterceptor    「记住我」cookie 恢复 session
   ├─ SWBlogCsrfInterceptor         后台 GET 签发令牌 / POST 校验令牌（v3.1.0）
   ├─ SWBlogAdminInterceptor        后台分级鉴权（/admin/**，按权限点校验）
   └─ SWBlogLoginInterceptor        前台登录态校验（含封禁 / 软删除即时失效）
   ▼
Controller  ── 页面路由 / REST 接口 / 统一 Result 返回
   ▼
Service / ServiceImpl  ── 业务编排、事务与空值处理
   ▼
DAO (Mapper)  ──  MyBatis Mapper XML
   ▼
MySQL 8  ──  sw_blog_db
```

- 页面请求由 Controller 返回 Thymeleaf 视图名；互动类操作（点赞、分享、收藏、评论）走 REST 接口，返回统一 `Result` JSON。
- 静态资源由 `static/` 目录提供，上传文件通过 `/upload/**` 资源映射访问。

### 3.2 包结构 Package Layout

| 包 / 目录 | 职责 |
| --- | --- |
| `com.sw.blog.config` | MVC 配置、拦截器注册、静态资源映射 |
| `com.sw.blog.interceptor` | 自动登录、CSRF、后台鉴权、前台登录四类拦截器 |
| `com.sw.blog.controller` | 页面控制器与 REST 控制器（`common` / `rest` 子包） |
| `com.sw.blog.service` · `service.impl` | 业务接口与实现 |
| `com.sw.blog.dao` | MyBatis Mapper 接口 |
| `com.sw.blog.entity` | 实体与列表视图对象 |
| `com.sw.blog.util` | 分页、记住我令牌、结果封装、正文白名单清洗、PBKDF2 密码摘要、登录限流等工具类 |
| `com.sw.blog.common` | 常量、返回枚举 |
| `com.sw.blog.advice` | 全局异常处理（405 等方法不支持直接返回正确状态码） |
| `resources/templates` | 前台、后台、错误页模板与公共片段 |
| `resources/static` | CSS / JS / 字体 / 图片；`layui.js` 仅保留 jQuery / ajax，不再引用 layui.css 视觉层 |
| `resources/mapper` | MyBatis Mapper XML |

### 3.3 数据库设计 Database Design

数据库 `sw_blog_db`，共 19 张业务表（升级脚本另建 1 张迁移标记表）：

| 表名 | 说明 | 关键字段 |
| --- | --- | --- |
| `tb_sw_blog_user` | 全站统一账号（前台会员 + 后台各级角色） | `user_id`、`login_name`、`password_md5`（varchar(128)：兼容旧 MD5，新账号为 PBKDF2 摘要）、`nick_name`、`head_img_url`、`gender`、`location`、`introduce`、`user_status`（0 正常 / 1 禁言 / 2 封禁）、`user_role`（0 会员 / 1 认证作者 / 2 编辑 / 3 管理员 / 4 站长）、`deleted`（0 正常 / 1 软删除）、`last_login_time` |
| `tb_sw_blog_post` | 帖子 | `post_id`、`publish_user_id`、`post_title`、`post_summary`、`post_cover`、`post_slug`、`post_content`、`post_category_id`、`post_category_name`（冗余）、`post_status`（0 待审 / 1 通过 / 2 驳回 / 3 草稿 / 4 定时）、`scheduled_time`、`post_views`、`post_comments`、`post_collects` |
| `tb_post_category` | 文章分类 | `category_id`、`category_name`、`category_rank`、`is_deleted` |
| `tb_post_comment` | 评论 / 回复 | `comment_id`、`post_id`、`comment_user_id`、`comment_body`、`parent_comment_user_id`（回复对象）、`parent_comment_id`（楼中楼）、`comment_status`（0 待审 / 1 通过 / 2 垃圾）、`edit_time`、`is_deleted` |
| `tb_post_collect_record` | 收藏记录 | `record_id`、`post_id`、`user_id` |
| `tb_sw_blog_reaction` | 点赞 / 分享 / 评论点赞统一记录表 | `record_id`、`target_type`（`post_like` / `post_share` / `comment_like`）、`target_id`、`user_id`；唯一键 `(target_type, target_id, user_id)` |
| `tb_sw_blog_notification` | 站内通知 | `notification_id`、`receiver_id`、`sender_id`（0 为系统）、`type`（`post_approved` / `post_reply` / `comment_reply`）、`post_id`、`comment_id`、`content`、`read_status` |
| `tb_sw_blog_title` | 首页协会公告 | `tid`、`title`、`turl` |
| `tb_sw_blog_audit_log` | 敏感操作审计（v3.0.0） | `log_id`、`operator_id`、`operator_name`、`action`、`target_type`、`target_id`、`detail`、`ip`、`create_time` |
| `tb_sw_blog_tag` / `tb_sw_blog_post_tag` | 标签与文章关联（v3.2.0） | `tag_id`、`tag_name`（唯一）、`tag_slug`；`post_id` + `tag_id` 唯一键 |
| `tb_sw_blog_post_revision` | 文章历史版本（v3.2.0） | `revision_id`、`post_id`、`version_no`、`post_title`、`post_content`、`post_summary`、`edited_by` |
| `tb_sw_blog_comment_report` | 评论举报（v3.2.0） | `report_id`、`comment_id`、`reporter_id`、`reason`、`status`；`(comment_id, reporter_id)` 唯一键 |
| `tb_sw_blog_site_config` | 站点配置（v3.2.0） | `config_key`、`config_value`、`config_desc`；站名 / 备案号 / 评论审核 / 敏感词等 |
| `tb_sw_blog_post_view` | 文章浏览记录（v3.2.0） | `view_id`、`post_id`、`visitor_key`、`user_id`、`referer`、`create_time` |
| `tb_sw_blog_follow` | 关注 / 粉丝（v3.4.0） | `follower_id`、`following_id` 唯一键，禁止自关注 |
| `tb_sw_blog_badge` / `tb_sw_blog_user_badge` | 勋章定义与授予（v3.4.0） | `badge_code` 唯一；用户勋章按条件幂等授予 |
| `tb_sw_blog_moderation_log` | 自动审核决策日志（v3.5.0） | `target_type`（`post` / `comment`）、`target_id`、`author_id`、`decision`（0 通过 / 1 待审 / 2 拒绝）、`score`、`reasons`、`sample`、`rule_version`、`cost_ms` |

设计要点：

- 互动数据统一收敛到 `tb_sw_blog_reaction`，用 `target_type + target_id` 区分帖子与评论，唯一键保证同一用户对同一目标重复操作不会重复计数。
- 帖子表冗余 `post_category_name`，列表展示无需联表分类；分类排序值 `category_rank` 控制展示顺序。
- 评论通过 `parent_comment_user_id` 记录回复对象，正文不拼接 `@昵称`，回复昵称由视图层单独渲染。

### 3.4 关键机制 Key Mechanisms

**登录与记住我**

- 登录成功后用户对象写入 `HttpSession`；勾选「记住我」时下发 `HttpOnly` cookie `swBlogRemember`，有效期 30 天。
- 令牌格式为 `userId:expiresAtMillis:HmacSHA256(payload)`，HMAC 密钥由服务端常量与用户密码摘要共同组成；修改密码后旧令牌立即失效。
- 密码摘要从 v3.1.0 起改为 `PBKDF2WithHmacSHA256` + 每账号 16 字节随机盐 + 12 万次迭代，旧 32 位 MD5 账号首次登录成功即透明升级，无需用户改密。
- `SWBlogAutoLoginInterceptor` 注册在前台登录校验之前：session 失效但 cookie 有效时，按 userId 查库、校验签名与有效期并恢复 session；令牌过期、伪造或账号封禁时清除 cookie。

**账号分级与权限点（v3.0.0）**

- 六级访问层：未登录游客 → 会员 0 → 认证作者 1 → 编辑 2 → 管理员 3 → 站长 4。角色只表达等级与「能管理谁」，具体能力由 `SWBlogPermission` 权限点 + `SWBlogRolePermissions` 映射表决定：
  - 编辑及以上：进入后台、审核文章、一键通过、公告 / 分类管理、编辑他人文章；
  - 管理员及以上：会员搜索、禁言 / 封禁 / 删除、分配低级角色、查看审计；
  - 站长独有：授予编辑 / 管理员等管理级角色、站点设置权限点（预留）。
- 作者及以上发帖免审直接发布（`post_status=1`），会员投稿仍为待审（`post_status=0`）；认证作者可编辑自己的文章，编辑可编辑任意文章。
- `SWBlogAdminInterceptor` 注册在自动登录之后、拦截 `/admin/**`：未登录跳统一登录页；每次按库中最新 `user_role` 与 `user_status` 校验，等级不足或已封禁返回 403。后台路由按前缀映射到权限点二次校验，不能靠隐藏菜单绕过。
- 三条硬规则：注册一律最低级会员；禁止管理等级大于或等于自己的账号（不允许操作自己）；角色变更写审计且立即生效（拦截器每次查库，旧会话角色不会越权）。
- `user_status` 拆为 0 正常 / 1 禁言 / 2 封禁：禁言只禁发帖评论等写入，封禁直接禁止登录且自动登录令牌失效。
- 后台入口 `/admin/toAdmin` 做同样分流；旧 `/admin/login` 地址重定向到入口。后台「退出」即全站退出（`/logout`，同时清除记住我 cookie）。

**安全加固（v3.1.0）**

- **正文 XSS**：`HtmlSanitizer` 基于 Jsoup 白名单在发帖 / 编辑入库前清洗，并在详情页渲染前二次清洗；历史内容也按当前白名单过滤，`th:utext` 只输出安全 HTML。
- **CSRF 与写操作**：后台审核、一键通过、公告增删、会员状态 / 角色变更、删除会员全部改为 POST；`SWBlogCsrfInterceptor` 在 GET 页面签发会话令牌，写操作必须回传 `_csrf` 参数或 `X-CSRF-Token` 头；会话与「记住我」cookie 均加 `SameSite=Lax`，GET 写操作返回 405。
- **软删除**：会员删除改为 `deleted=1` 并置封禁状态，登录 / 自动登录 / 后台列表均排除已删账号，但其帖子、评论、收藏与通知保留，详情页仍可展示作者信息；重复删除与对已删账号改角色 / 状态均被拒绝。
- **密码与限流**：`PasswordUtil` 用 PBKDF2 加盐，兼容旧 MD5 登录并透明升级；`LoginAttemptGuard` 对同一账号 + IP 10 分钟内 5 次失败锁定 15 分钟，验证码无法靠刷新绕过限流。会话期间被封禁或软删除的账号立即失效。

**内容工作流与治理（v3.2.0）**

- 草稿（`post_status=3`）不出现在前台列表；定时帖（`post_status=4`）在首页 / 详情页请求时由 `publishScheduledPosts()` 扫描并转为已发布，到点自动公开。
- 编辑文章前把旧标题 / 正文 / 摘要写入 `tb_sw_blog_post_revision`，`/revision/{id}` 仅编辑及以上可看，正文按当前白名单转为纯文本。
- 标签写入先按名称查重再建关联，`syncPostTags()` 以逗号 / 中文逗号 / 顿号分隔；标签云计数只统计已发布文章，文章插入使用自增主键回填以建立关联。
- 评论敏感词来自站点配置并替换为 `*`；`comment_audit=1` 时新评论进入待审，前台只渲染 `comment_status=1`，审核通过后补发通知。
- 浏览防刷用匿名 `swBlogVisitor` cookie（一年有效）标识访客，`countVisitorToday()` 保证同一访客当天同一文章只增加一次阅读量。

**互动计数**

- 点赞为 toggle：已点赞则删除记录，返回 `{liked, count}`；分享使用 `ON DUPLICATE KEY UPDATE` 累计分享数，重复分享不重复计数。
- 详情页一次性批量查询评论点赞数与当前用户点赞集合，避免 N+1 查询。

**验证码**

- 自绘高清 PNG、4 位字符，剔除易混淆的 `0/O/1/I`；null 安全、大小写不敏感、成功后一次性失效；表单与模板统一 `maxlength=4`，点击图片刷新。

**异常处理**

- 全局异常处理器 + `ErrorPageController` 统一返回错误视图或 JSON，避免裸堆栈暴露。

## 4. 预览 Preview

以下为 SW-Blog 前台、会员中心与后台管理界面预览（截图暂未嵌入本文档，每处界面均标注了访问路径与截取位置，本地运行后可自行截取）：

The following previews cover the front-end, member center, and back-end console. Images are omitted for now; each entry lists the route and where to capture the corresponding screenshot locally.

### 4.1 前台门户 Front-end

#### 首页 · 浅色模式 Home · Light

首页由顶部导航、Hero 区、分类标签、文章流以及公告 / 热议侧栏组成。

The homepage consists of the top navigation, hero section, category tabs, post stream, and announcement / hot-topic sidebars.

> 截图位置：启动后访问首页 `/`（默认浅色模式）；画面包含顶部导航、Hero 区、分类标签、文章流与右侧公告 / 热议侧栏。

#### 首页 · 深色模式 Home · Dark

同一页面切换为深色主题，卡片与色彩按 M3 dark color roles 派生。

The same page in dark theme; cards and colors are derived from the M3 dark color roles.

> 截图位置：仍在首页 `/`，通过顶栏外观面板切换到深色模式后截取；卡片与色彩按 M3 dark color roles 派生。

#### 外观面板 Appearance Panel

外观面板提供浅色 / 深色 / 跟随系统三种主题模式与 5 套动态配色。

The appearance panel provides light / dark / system theme modes and five dynamic palettes.

> 截图位置：首页顶栏点击外观按钮，弹出底部外观面板；面板内为浅色 / 深色 / 跟随系统三种主题模式与 5 套动态配色。

#### 站内通知 Notifications

顶栏铃铛带未读红点，下拉面板按时间展示审核通过、帖子被评论、评论被回复三类通知，点击跳转到对应帖子 / 评论，并支持一键全部已读。

The bell in the top bar shows an unread dot; the dropdown lists approval, post-reply and comment-reply notifications, links to the related post / comment, and supports marking all as read.

> 截图位置：登录后点击顶栏铃铛，展开通知下拉面板；面板展示未读红点、通知来源、摘要与所属文章。

#### 文章详情 Article Detail

详情页展示正文、作者与发布信息，互动条包含收藏、点赞、分享；评论区支持点赞与楼中楼回复。

The detail page shows the post body, author and metadata, with a favorite / like / share action bar; comments support likes and threaded replies.

> 截图位置：打开任意已发布文章 `/detail/{postId}`；画面包含正文、作者行、收藏 / 点赞 / 分享互动条与楼中楼评论区。

#### 登录 Login

登录页包含邮箱、密码与图形验证码，可勾选 30 天记住我。

The login form includes email, password and a captcha, with an optional 30-day remember-me.

> 截图位置：访问 `/login`；表单包含邮箱、密码、图形验证码与 30 天记住我勾选框。

#### 注册 Register

注册页填写邮箱、昵称、密码、确认密码与验证码。

The registration form collects email, nickname, password, confirm password and captcha.

> 截图位置：访问 `/register`；表单包含邮箱、昵称、密码、确认密码与验证码。

### 4.2 会员中心 Member Center

#### 用户主页 User Profile

展示会员头像、资料标签、近期发帖与最近评论。

The profile page shows the avatar, profile chips, recent posts and latest comments.

> 截图位置：进入任意会员主页 `/userCenter/{userId}`；页面展示头像、资料标签、近期发帖与最近评论。

#### 用户中心 My Center

「我发的帖 / 我收藏的帖」分页管理，支持编辑与删除自己的帖子。

The member center lists the member's posts and favorites, with edit and delete actions on their own posts.

> 截图位置：登录后访问 `/myCenter`；「我发的帖 / 我收藏的帖」分页列表，可编辑与删除自己的帖子。

#### 基本设置 Profile Settings

修改昵称、性别、城市与个性签名，可切换头像与密码页签。

The settings page edits nickname, gender, city and bio, with tabs for avatar and password.

> 截图位置：访问 `/userSet`；资料、头像、密码三个页签，可修改昵称、性别、城市与个性签名。

### 4.3 后台管理 Back-end

#### 控制台 Admin Console

站点概览统计、常用功能入口、待审文章、快速公告与互动概览。

The console shows site statistics, quick actions, pending posts, a quick announcement box, and interaction overview.

> 截图位置：编辑及以上角色登录后进入 `/admin/toindex`；页面含统计卡片、常用功能入口、待审文章、快速公告与互动概览。

#### 文章审核 Post Review

全站文章列表，按分类 / 作者 / 数据 / 状态筛选，支持通过、驳回与一键通过待审。

The full post list supports filtering by category, author, metrics and status, with approve, reject and bulk-approve actions.

> 截图位置：进入 `/admin/toBlogs`；全站文章列表，可按分类 / 作者 / 数据 / 状态筛选，执行通过、驳回与一键通过待审。

#### 公告管理 Announcements

维护首页公告列表，并可发布新公告（站内帖子地址或外部链接）。

The announcement manager lists home-page notices and publishes new ones with an internal post link or external URL.

> 截图位置：进入 `/admin/toBlogsSet`；首页公告列表与新公告发布表单（站内帖子地址或外部链接）。

#### 会员管理 Members

搜索会员，查看会员资料卡，执行禁言 / 解禁、删除与主页跳转。

The member manager searches users, shows a profile card, and supports mute / unmute, delete and profile links.

> 截图位置：进入 `/admin/toUserAdmin`；会员搜索、资料卡，以及禁言 / 解禁、删除与主页跳转等操作。

## 5. 快速开始 Getting Started

1. 准备 JDK 17、Maven 3.6+ 与 MySQL 8.0+。
2. 新建数据库并执行根目录的 `sw-sql.sql`（全新初始化，自动建库 `sw_blog_db` 与 19 张业务表并写入演示数据）；在 `src/main/resources/application.properties` 中确认数据库连接（默认 `jdbc:mysql://localhost:3306/sw_blog_db`，账号 `root`，密码 `123456`）。应用启动时会由 Flyway 自动执行 `db/migration` 下的迁移脚本；从旧版本数据库迁移时请先备份并核对表结构，历史逐版本升级脚本已移除。
3. 构建并运行：

   ```bash
   mvn clean package -DskipTests
   java -jar target/SW-Blog-0.0.1-SNAPSHOT.jar
   ```

   也可以在 IntelliJ IDEA 中直接运行 `SWBlogApplication`。

4. 浏览器访问 <http://localhost:8080/>。

### 演示账号 Demo Accounts

| 角色 | 账号 | 密码 | 可做什么 |
| --- | --- | --- | --- |
| 站长（4） | `swa@swa.edu.cn` | `123456` | 全部权限，含授予管理级角色、审计 |
| 管理员（3） | `president@swa.edu.cn` | `123456` | 会员管理、分配会员/作者、审计 |
| 编辑（2） | `teacher@swa.edu.cn` | `123456` | 进后台、审文章、管公告、编辑任意文章 |
| 认证作者（1） | `zhou@swa.edu.cn` | `123456` | 免审发布、编辑自己的文章 |
| 会员（0） | 其余账号（如 `man@swa.edu.cn`） | `123456` | 投稿待审、评论、点赞、收藏 |

前后台统一从 `/login` 登录；编辑及以上登录后头像菜单出现「后台管理」入口。封禁账号无法登录，禁言账号仍可浏览但不能发帖评论。

### 常见问题 Notes

- 页面打不开且 8080 已在监听时，优先检查 MySQL 3306 是否就绪：数据库未启动会让请求挂起超时，而不是应用直接报错。
- 迁移前的旧库仅作备份保留，连接请指向新库 `sw_blog_db`，否则看到的是未更新的旧数据。
- 如需回退 M3 皮肤，移除各模板中的 `/css/material3.css` 引用即可，业务接口与数据库不受影响。

## 6. 目录结构 Project Structure

| 路径 | 说明 |
| --- | --- |
| `src/main/java/com/sw/blog` | Controller / Service / DAO / entity / util / interceptor / config / common |
| `src/main/resources/templates` | 前台、后台与错误页 Thymeleaf 模板及公共片段 |
| `src/main/resources/static` | CSS / JS / 字体 / 图片；`layui.js` 仅保留 jQuery / ajax |
| `src/main/resources/mapper` | MyBatis Mapper XML |
| `sw-sql.sql` | 全新安装：建库、建表与演示数据 |
| `db/migration/V1__baseline.sql` | Flyway 全新库基线：完整 schema 与演示数据（已有库由 baseline-version=10 跳过） |
| `db/migration/V11__engineering.sql` | Flyway 工程化版本标记，新旧库均执行 |
| `docs/screenshots` | 历史归档预览截图（README 暂不引用；各图对应的页面位置见第 4 节，可自行运行截取） |

## 7. 版本历史 Changelog

### v0.9.0 · 项目导入基线（2026-12-02）

- 从 GitHub 克隆仓库并导入 IntelliJ IDEA。
- 修复克隆失败：原 DNS 将 `gitlab.com` 解析到 `127.0.0.1`，仓库实际托管在 GitHub；配置本机代理后克隆成功。
- 原始状态：Java 8 / Spring Boot 2.x 早期版本，Layui 前台 + H+ Bootstrap 后台，MySQL 数据库待导入。

### v1.0.0 · 运行环境现代化（2026-12-02）

- 升级到 LTS 组合 **Java 17 + Spring Boot 2.7.18**，MyBatis starter 2.3.2、MySQL 驱动 8.0.33，移除 `mybatis-generator`；不做 jakarta 全量迁移、不改业务代码。
- 配置阿里云 Maven 镜像；适配 Boot 2.7：`ErrorPageController` 改用 `ErrorAttributeOptions`，Thymeleaf 后台视图名去掉前导斜杠。
- 准备便携 JDK17 + MySQL 8.0.28 运行环境；编写启动脚本，应用启动于 8080，日志 0 ERROR。

### v1.1.0 · 品牌统一 SW-Blog（2026-12-02）

- 旧品牌标识统一为 `SW-Blog` / `SWBlog` / `swBlog` / `sw-blog` 四种写法：35 个文件 / 82 处替换 / 9 个文件重命名。
- `pom.xml` artifactId 与产物改为 `SW-Blog-0.0.1-SNAPSHOT.jar`，主类改为 `SWBlogApplication`，页面文案、图片、脚本、SQL 注释同步。
- 当时保留原内部结构标识（包名 / 库名 / 表名 / 业务类名），仅统一可见品牌；这些标识在 **v2.5.0** 已全部改为 `com.sw.blog` / `sw_blog_db` / `tb_sw_blog_*` / `SWBlog*`。

### v1.2.0 · 内容重构为软件协会官方博客（2026-12-02）

- 清空旧演示数据，重写建库脚本 `sw-sql.sql`。
- 新数据：8 个用户、8 个分类、6 条协会公告、20 篇帖子、81 条评论、73 条收藏；时间用 `DATE_SUB(NOW(), INTERVAL n HOUR)` 保证「本周热议」有数据。
- 首页侧栏改为「协会常用资源」，各页页脚统一 2026 / 软件协会。

### v1.3.0 · 后台修复与验证码重做（2026-12-02）

- 修复 `/admin/toBlogsSet` 500：`blogset.html` 片段引用去掉前导斜杠，清理 H+ 模板中的假公司数据。
- 重做验证码：自绘高清 PNG、4 位字符、剔除易混淆的 `0/O/1/I`；修复大小写死结、长度反逻辑与 `verifyCode=null` 绕过；改为 null 安全、大小写不敏感、成功后一次性失效。
- 5 处控制器校验统一；5 个模板统一 `maxlength=4` 与点击刷新；输入框与图片同行等高，加入低对比纹理与轻微倾斜。

### v1.4.0 · Material Design 3 视觉统一（第一版，2026-12-02）

- 新增 `static/css/material3.css`：M3 baseline light 色板（primary `#6750A4`、container `#EADDFF`、error `#B3261E` 等）、形状 scale、elevation、state layer、排版比例。
- 本地化 Roboto 字体，不依赖外网；覆盖 Layui 前台、H+ 后台、4 个错误页。
- H+ 后台样式中的旧主色批量替换为 M3 取色；后台图表 JS、详情页内联色、验证码 PNG 绘制色同步。

### v1.5.0 · M3 设计系统重做（官网语言，2026-12-05）

- 对照 m3.material.io 重写设计令牌：完整 light/dark color roles、shape scale（4/8/12/16/28/32/full）、display→label 排版、tonal elevation、emphasized easing；统一 1200px 网格与 24px gutter，卡片去描边改用 surface 层级。
- 新增首页官网式 hero（大标题 + pill 主按钮 + 大圆角色块）；登录 / 注册改为 480px 居中卡片、标签在上的栅格。
- 新增 `material3-theme.js`：5 套配色按 M3 五组 tonal palette 从种子色实时派生；浅色 / 深色 / 跟随系统三态、OS 变化响应、localStorage 持久化、head 同步执行防闪烁、`theme-color` 与验证码色相同步。
- 新增 `material3.js`：bottom sheet 外观面板、ripple 水波、卡片错峰入场、滚动 app bar elevation、主题平滑过渡，兼容 `prefers-reduced-motion`。
- 后台图表颜色改为读取当前主题 token；10 处模板统一接入主题资源。

### v1.6.0 · 启动与运维稳定性（2026-12-05）

- 启动脚本改为一键流程：检测 8080 避免重复启动、检测 3306 自动拉起 MySQL、用 `mysql -e "select 1"` 校验连通后才启动应用。
- 新增 MySQL 错误日志；连接参数 `localhost:3306 / root`。
- 实测常驻成本：约 427 MB 内存、空闲 CPU 0%，据此采用数据库按需拉起的策略。

### v1.7.0 · 界面细节修订（按修改稿 8 项，2026-12-05）

1. **外观面板状态同步**：修复主题变更事件派发在 `window` 而监听在 `document` 导致按钮不刷新的问题；点击后立即同步选中态；分段按钮改为整块填充 `secondary-container`，选中样式铺满按钮。
2. **本周热议边距**：与协会公告统一为 `--md-gutter` 左右边距、12px 行距与 `outline-variant` 分隔线，消除拥挤。
3. **排序按钮对齐**：「按最新 / 按热议」从绝对定位改回 flex 流内 `margin-left:auto`，与「默认 / 周榜 / 月榜」上下对齐。
4. **发布 / 编辑文章表单**：去掉「标题」「所在专栏」「验证码」外显标签，提示改为输入框 / 下拉框内 placeholder；验证码行 flex 同行等高；编辑器工具栏与编辑区改为跟随明暗主题的 tonal 表面。
5. **头像下拉菜单**：重做为 M3 menu（20px 大圆角、`surface-container-high`、elev-3、48px 菜单项与 state layer），图标换成 Material 线性 SVG。
6. **帖子元素排列**：标题、编辑按钮、浏览量、作者行、时间改为 flex 栅格并统一间距；作者头像取消绝对定位，消除头像与时间的重叠。
7. **评论区主次**：评论区改用更低层级 surface 并去掉阴影，标题改为左对齐 section title + 评论数；评论项改为独立圆角卡片，头像 / 昵称 / 时间 / 正文 / 操作分层排列。
8. **回复区主次**：回复表单改为评论卡片内的独立 tonal 容器；去掉「验证码」外显标签与「点击换一张」文字，提示收进 placeholder，按钮行单独对齐。

### v1.8.0 · 登录记忆与后台会话保护（2026-12-05）

- 登录页新增「记住我 · 30 天内无需重复登录」M3 复选框（默认勾选）；勾选后下发 `HttpOnly` cookie `swBlogRemember`（30 天有效期）。
- 新增 `RememberMeUtil`：令牌格式 `userId:expiresAtMillis:HmacSHA256(payload)`，HMAC 密钥由服务端常量与用户 `passwordMd5` 组成，无法伪造且改密即失效。
- 新增 `SWBlogAutoLoginInterceptor`，注册在前台登录校验之前，对非静态请求恢复 `session`；校验签名、过期时间与账号状态，封禁账号或无效令牌一律清除 cookie 并要求重新登录。
- `SWBlogUserController`：`/login` 接收 `rememberMe`，登录成功写 cookie / 未勾选清 cookie；退出改为 `GET /logout` 并清 cookie；改密成功后同样清除，旧令牌因密码 MD5 变化而作废。
- 新增 `SWBlogAdminInterceptor` 保护 `/admin/**`（仅放行登录页、登录请求与后台静态资源）；后台登录成功写 `session.swBlogAdmin`，补充后台退出入口与已登录自动跳控制台。
- 头像下拉菜单新增「后台管理」/「进入控制台」入口，按后台会话状态切换。

### v1.9.0 · 侧栏统一、发帖页防重叠与个人页面 M3 翻新（2026-12-05）

- 首页与详情页右侧三块卡片（协会公告、本周热议、协会常用资源）统一为 `.md3-sidecard`：共用 `.md3-side-list` / `.md3-side-dot` / `.md3-side-link` / `.md3-side-meta`，宽度、标题高度、列表行高、分隔线与左右边距完全一致；每块加入 M3 线性 SVG 图标与条数 / 评论数 meta。
- 发表 / 编辑文章页：外层 `#wangEditor` 由写死 `height:260px` 改为 `height:auto`，编辑区 `.w-e-text-container` 固定 260px，避免「工具栏 + 编辑区」溢出压住验证码行；`.md3-editor-form` 统一表单栅格间距与提示文本。
- 我的主页、用户中心、基本设置重写为 `.md3-user-shell` + `.md3-user-grid` 栅格：主页用 `.md3-profile` hero 与状态 chips 取代旧的绝对定位 `.fly-home`；用户中心用原生 `.md3-user-tabs` 切换「我发的帖 / 我收藏的帖」；基本设置用 `.md3-field-grid` 排布资料、头像、密码三块。
- 基本设置修正旧 `if (newPassword != newPassword)` 恒假逻辑，改为与确认密码比较；改密成功后提示重新登录并说明「记住我」令牌会失效。

### v2.0.0 · 帖子收藏 / 点赞 / 分享与评论点赞 / 回复（2026-12-05）

- 新增互动表 `tb_sw_blog_reaction`：唯一键 `(target_type,target_id,user_id)`，统一存放 `post_like` / `post_share` / `comment_like`。
- 新增 `SWBlogReaction` 实体、`SWBlogReactionMapper` + XML、`SWBlogReactionService` / Impl、`SWBlogReactionController`：`POST /like/{targetType}/{targetId}` 为点赞 toggle（已点赞则删记录，返回 `{liked,count}`）；`POST /share/{postId}` 用 `ON DUPLICATE KEY UPDATE` 记录分享并累计数，同一用户重复分享不重复计数；未登录在控制器内返回「请先登录」。
- 帖子详情页整页重写：互动条含收藏（复用 `/addCollect`、`/delCollect`）、点赞、分享（`navigator.clipboard` + `execCommand` 回退复制链接后上报），并加入 M3 snackbar 轻提示；右侧栏同步替换为三块统一 `.md3-sidecard`。
- 评论新增点赞按钮与回复按钮：回复只设置 `parentCommentUserId` 并显示 `replyToNickName` chip，不再把 `@昵称：` 拼进 `commentBody`；评论列表实体增加 `likeCount / currentUserLiked / replyToNickName`。
- 帖子详情一次性批量查询评论点赞数与当前用户点赞集合，避免 N+1；注入 `currentUserLikeFlag / postLikeCount / postShareCount` 并做 null-safe 处理。
- `material3.css` 追加互动条、评论按钮、回复 chip、snackbar 等 M3 组件样式。

### v2.1.0 · 后台 M3 控制台与常用功能（2026-12-05）

- 新增 `static/css/admin-m3.css` 与后台公共头部片段，后台与前台共用同一套 `--md-*` 令牌与主题脚本，深浅色 / 5 套配色切换保持一致；彻底移除 H+ 的 fixed-sidebar + iframe 结构，改为 `.admin-shell` CSS Grid（248px sticky 侧栏 + 内容区）+ `.admin-topbar` M3 top app bar。
- 控制台整页重写：4 张统计卡（注册会员 / 文章总数 / 评论总数 / 待审核）、6 个常用功能快捷入口、快速发布公告、互动概览（点赞 / 分享数）、待审核文章表与最近文章表。
- 新增 `/admin/approveAll` 一键通过待审文章；`toindex` 注入统计与最近文章数据；移除调试 `System.out.println`。
- 文章审核、公告管理、会员管理、后台登录页全部改为 M3 卡片 / 表格；侧栏与顶部改为可传参的公共片段。
- 会员搜索无结果时展示空态并抽取用户模型，不再 `allUser.get(0)` 越界 500；删除 H+ 模板遗留的假公司数据。

### v2.2.0 · 端到端与布局验证（2026-12-05）

- `mvn clean package -DskipTests` BUILD SUCCESS。
- 端到端脚本覆盖：登录记忆（无 session 仅凭 cookie 访问个人中心）、退出清除 cookie、帖子 / 评论点赞 toggle、分享计数、后台登录保护、后台页面渲染 —— **23/23 通过**。
- CDP 几何验证：发帖页编辑器 / 验证码 / 按钮矩形互不重叠且间距合适、三块侧栏卡宽度与标题 / 行高一致且均带图标、后台 top app bar 与内容区不重叠、统计卡互不重叠、常用功能 6 个、无旧假数据 —— **15/15 通过**。

### v2.3.0 · 停用 MySQL 开机自启并修复 WSH 报错（2026-12-06）

- 问题：开机自启链路（启动项 → 启动脚本 → 隐藏 VBS → 隐藏启动 mysqld）中，隐藏脚本用 WMI 做进程检测且无错误处理，登录早期 WMI 服务未就绪时抛出未捕获的 VBScript 运行时错误，弹出 Windows Script Host 错误框并卡住隐藏窗口。
- 撤销开机自启：启动文件夹的自启脚本改为纯注释的空操作（保留文件、随时可恢复），开机不再启动 MySQL、不再弹错；原件与隐藏脚本原件均备份并逐字节校验。
- 根治手动启动时的同类报错：隐藏脚本去掉 WMI 进程检测（调用方已用 3306 监听做判断，不会重复启动），改为 `On Error Resume Next` + `WScript.Quit 0` 静默执行；即使脚本宿主或路径异常也不会再弹阻断式错误框，脚本后续的 3306 检测与回退分支仍可兜底。
- 替代方案：MySQL 不再开机常驻，需要数据库时由启动脚本检测 3306 并拉起；注册表 `Run` 项与计划任务中均无相关自启条目。

### v2.4.0 · 推送 GitHub 与仓库基本信息同步（2026-12-06）

- v0.9.0–v2.3.0 的全部改动一次性提交并推送到 `main`；`app.log` 加入 `.gitignore`，不进入仓库。
- GitHub 仓库由 `aeon20071/SoftwareAssociation_Blog` 重命名为 **`aeon20071/SW-Blog`**，本地 `origin` 同步更新，旧地址由 GitHub 自动重定向；本地目录名保持不变，避免影响启动脚本与 IDEA 项目路径。
- 更新仓库 About：SW-Blog / M3 / Java 17 + Spring Boot 2.7.18 的中英双语简介与 topics；项目内旧仓库链接（页脚、详情页资源卡、issue 链接、Java `@link` 注释）统一替换为新地址。

### v2.5.0 · 项目清理、统一 SW-Blog 命名与个人信息水印（2026-12-06）

**1. 清理无用与过时文件**

- 删除 `static/admin/` 下 222 个 H+ / Bootstrap 旧后台静态资源：后台已改为 M3 Grid，模板中零引用，属于纯遗留。
- 删除旧版截图与旧品牌 logo（含旧品牌字样与原作者推广水印，README 从未引用）。
- 删除运行日志、`target/` 构建产物、与 `sw-sql.sql` 逐字节相同的 schema 副本，以及 2 张未被引用的原作者推广图。
- 删除语义失效的 v2 增量升级脚本，由 `sw-sql-upgrade-v3.sql` 取代。
- 保留 `LICENSE`（GPL v3）与第三方 JS / CSS 库的原版权头——它们属于上游作者与 FSF，按协议不得修改。

**2. 全面统一命名（源码 / 配置 / 文件名 / 数据库）**

- Java 包名由旧三段式改为 **`com.sw.blog`**，同步迁移 `src/main/java` 与 `src/test/java` 下两处旧包目录；`@MapperScan`、MyBatis XML 的 `namespace` / `parameterType` / `resultType`、日志级别配置、`pom.xml` 的 `groupId` 全部同步。
- 40 个文件名去掉旧前缀改为 `SWBlog*`（Controller / Service / DAO / entity / 6 个 Mapper XML），类名、接口名、方法名、变量名与 Thymeleaf model key 一次性有序替换，Java 与模板严格对应。
- 数据库标识：旧库名改为 **`sw_blog_db`**；5 张带旧标识的表统一为 **`tb_sw_blog_*`**；原本不含旧标识的 `tb_post_category` / `tb_post_collect_record` / `tb_post_comment` 名称不变。
- 新增 `sw-sql-upgrade-v3.sql`：`CREATE TABLE ... LIKE` + `INSERT ... SELECT` 把旧库 8 张表完整复制到新库并按新表名重建，旧库原样保留作回滚备份，脚本可重复执行。
- 全项目文本文件、文件名与 jar 内 class 名均已无任何旧品牌标识残留。

**3. 个人信息水印**

- 13 个 Java 文件头的原作者版权声明与「严肃声明」注释统一替换为 `Copyright (c) 2026 aeon20071` + 作者 / 仓库链接；异常页 `author` 变量同步改为 `aeon20071`。
- 9 个前台页脚、后台侧栏 / 登录页、4 个错误页统一显示 `© 2026 aeon20071`；新增错误页页脚样式保证水印不与其他元素重叠。
- 重做 `sw-blog-logo-m3.svg` 为纯 SW-Blog 标识并加入 `© 2026 aeon20071` 署名；删除带旧品牌字样的旧 logo。

**4. 验证**

- 数据库迁移：新库 8 张表、225 行数据逐表与旧库一致（20 帖 / 8 用户 / 81 评论 / 73 收藏 / 28 互动 / 6 公告 / 8 分类 / 1 管理员），旧库 8 张表保留。
- `mvn clean package -DskipTests` BUILD SUCCESS；`Started SWBlogApplication`，日志 0 ERROR。
- 端到端 **23/23 通过**（登录记忆、自动登录、退出清 cookie、帖子 / 评论点赞 toggle、分享计数、8 个前台页面、后台登录保护与 4 个后台页面）。
- 专项校验：页面无旧品牌字样且带个人信息水印；删除旧资源后所有引用到的 CSS / JS / 图片仍 200；jar 内无旧前缀 class 名；`application.properties` 指向 `sw_blog_db`。

### v2.6.0 · SW 字母组合标识矢量化与主题适配（2026-12-07）

- 以官方 SW 字母组合标志为准，将前台页头、后台侧栏标识位替换为同一套矢量轮廓（SVG `<path>`），不再使用上一版三节点网络图形。
- 标识分两套用色：页面内（页头 / 后台侧栏）使用 `currentColor`，继承 M3 主题主色 `--md-primary` / `--md-on-primary`，随浅色 / 深色与各调色板自动切换；独立锁定图 `sw-blog-logo-m3.svg` 与 favicon `sw-blog-icon.png` 保留标志原始固定配色（紫 `#6038A1`、蓝 `#2F7FD1`），不随主题变化。
- favicon 由原始高清标志按紫 / 蓝分组重绘为 256×256 透明底 PNG；独立锁定图改为「SW 图形 + SW-Blog / 软件协会官方博客」横版排版，保留 `© 2026 aeon20071` 署名。
- 仅取左侧 SW 图形，不复制附件中附带的 `ASSOCIATION` 英文字标，页面字标仍由现有 `SW-Blog` 文字承担。
- 首页 Hero 区右侧为一枚连贯完整的 SW 矢量标识：S 取主题主色 `--md-primary`、W 取第三色 `--md-tertiary`，整体保留 `-7°` 倾斜并做上下浮动动画（`prefers-reduced-motion` 下自动关闭），随浅色 / 深色主题自动换色。
- 详情页评论卡片与回复表单宽度对齐正文卡片；首页文章列表每页由 10 条调整为 12 条；搜索入口改为 MD3 轮廓图标，搜索弹窗遮罩采用半透明 scrim + 高斯模糊。

### v2.7.0 · 搜索图标主题跟随与扩充演示社区数据（2026-12-07）

- 搜索入口放大镜 SVG 改为 `fill: currentColor`，继承分类栏文字颜色（悬停切为主色），浅色 / 深色模式自动适配，不再固定为黑色。
- 扩充演示社区数据：新增 12 名不同身份会员、25 篇覆盖技术分享、问答讨论、学习资源、项目展示、活动回顾、协会公告等分类的帖子，配套 84 条楼层评论与盖楼回复、58 条收藏、75 条点赞；发帖人与回复口吻按学生、学长学姐、指导老师、协会负责人等不同角色拟写，帖子上的评论 / 收藏计数与表内实际行数一致。
- 新增会员、帖子、评论、收藏与点赞记录已并入 `sw-sql.sql`，全新部署可直接复现；同步刷新首页浅色 / 深色与详情页预览截图。

### v2.8.0 · 站内通知（审核通过 / 帖子被评论 / 评论被回复）（2026-12-07）

- 新增 `tb_sw_blog_notification` 通知表与对应实体、Mapper、Service、REST 接口：未读数、通知列表、单条已读、一键全部已读；接口纳入会员登录拦截。
- 触发链路：后台审核通过（待审 → 通过）给作者发系统通知；一级评论通知帖主；楼中楼回复通知被回复者；自己操作不通知自己，接收人缺失时忽略。
- 顶栏在头像与外观按钮之间新增铃铛图标，有未读时显示红点；弹出面板沿用外观 M3 sheet 风格，展示发送人头像 / 昵称、通知摘要、所属文章与时间，未读条目带底色与圆点；点击条目跳转对应帖子或评论锚点并标记已读，支持一键全部已读。
- 通知类型 `post_approved` / `post_reply` / `comment_reply`；评论插入回填自增评论 id，通知关联评论锚点；演示通知数据并入 `sw-sql.sql`。

### v2.9.0 · 统一账号体系与角色权限（2026-12-07）

- 前后台账号合并：删除独立管理员表 `tb_sw_blog_admin` 与后台登录页，`tb_sw_blog_user` 新增 `user_role`（0=普通会员 1=管理员），全站只用前台 `/login`（邮箱 + 验证码 + 记住我）一个登录入口。
- 权限分配：管理员（演示账号 `swa@swa.edu.cn` / `123456`）登录后头像菜单出现「后台管理」直达控制台；普通会员不显示入口，访问 `/admin/**` 返回新增的 403 错误页；未登录跳统一登录页并在登录成功后回跳后台（仅允许 `/admin` 站内路径，防开放重定向）。
- `SWBlogAdminInterceptor` 调整为注册在自动登录之后，按库中最新角色与状态校验（防会话旧角色越权、禁言即时生效），并回写最新用户资料；「记住我」的管理员重开浏览器可直达后台。
- 管理员账号保护：注册一律普通会员，角色仅能由数据库授予；禁言 / 删除接口对管理员直接拒绝，会员管理页对管理员隐藏相应按钮并新增「角色」列与角色徽章。
- 后台「退出」即全站退出（清 session 与记住我 cookie）；旧 `/admin/login` 地址保留重定向兼容。
- 新增 `sw-sql-upgrade-v4.sql` 幂等升级脚本（加列、授权、迁移旧管理员邮箱账号、删表）；`sw-sql.sql` 同步更新为 8 张表。

### v3.0.0 · 账号权限分级与操作审计（2026-12-08）

- 角色模型由「会员 / 管理员」两级扩为五级账号 `user_role` 0=会员、1=认证作者、2=编辑、3=管理员、4=站长，加未登录游客共六级访问层；新增 `SWBlogRole`、`SWBlogPermission`、`SWBlogRolePermissions`，把能力从角色数字中拆出，业务统一按权限点判断。
- 后台准入放宽到编辑及以上，并按路由二次校验权限点：内容审核 / 公告给编辑，会员管理与审计给管理员；作者免审发布、编辑可编辑任意文章，会员投稿仍需审核。
- 会员管理页新增角色分配下拉、封禁 / 解封、`canManage()` 等级保护；角色只能分配给自己等级以下的账号，编辑 / 管理员等管理级角色仅站长可授予，任何角色变更都写审计。
- `user_status` 拆为 0 正常 / 1 禁言 / 2 封禁：禁言只阻止写入，封禁禁止登录并使自动登录令牌失效；帖子、评论、收藏的写入校验同步覆盖封禁状态。
- 新增 `tb_sw_blog_audit_log` 与后台「操作审计」页，记录审核、公告增删、状态变更、角色分配与删除会员（最近 100 条，管理员及以上可见）。
- 新增 `sw-sql-upgrade-v5.sql`（幂等迁移旧管理员与演示角色），`sw-sql.sql` 同步为 9 张业务表；README 功能、架构、数据库与演示账号说明同步更新。
- 验证：`mvn clean package -DskipTests` BUILD SUCCESS；应用启动日志 0 ERROR；五级账号后台路由 **25/25** 通过，分级业务（越权拦截、角色分配、禁言 / 封禁、审计）**12/12** 通过；作者发帖 `post_status=1`、会员发帖 `post_status=0` 实测正确，测试数据已清理。

### v3.1.0 · P0 安全与数据正确性修复（2026-12-08）

- **存储型 XSS**：新增 `HtmlSanitizer`（Jsoup 白名单），发帖 / 编辑入库前清洗、详情页渲染前二次清洗；实测 `<script>`、`onerror`、`javascript:` 全部剥离，`<strong>` 与 `/upload/**` 站内图片正常保留。
- **CSRF 与 GET 写操作**：后台审核 / 一键通过 / 公告增删 / 会员状态与角色变更 / 删除会员统一改 POST；新增 `SWBlogCsrfInterceptor` 会话令牌校验、表单隐藏域、`SameSite=Lax`；GET 写操作返回 405（新增全局异常处理）。
- **软删除**：`tb_sw_blog_user` 新增 `deleted` 标记，`deluser` 不再物理删除；登录 / 自动登录 / 后台列表排除已删账号，其帖子、评论、收藏数据保留；会话期间被封禁或软删除立即失效。
- **密码与限流**：新增 `PasswordUtil`（PBKDF2WithHmacSHA256 + 16 字节随机盐 + 12 万次迭代），旧 MD5 登录成功透明升级；新增 `LoginAttemptGuard`，同一账号 + IP 10 分钟内失败 5 次锁定 15 分钟。
- 新增幂等 `sw-sql-upgrade-v6.sql`，`sw-sql.sql` 同步扩列与软删除字段；README 功能、架构、数据库、关键机制与快速开始说明同步更新。
- 验证：`mvn clean package -DskipTests` BUILD SUCCESS；应用启动日志 0 ERROR；XSS 清洗、CSRF / 405、软删除、密码升级与失败限流全部实测通过（一条测试断言误把 PBKDF2 摘要长度写成 >80，实际 80 字符，已用 JDK 单独复核摘要格式与正确 / 错误密码校验均符合预期）；v3.0 权限路由回归 25/25、会话内 CSRF 复测 3/3，关键页面全部 200；测试数据已清理。

### v3.2.0 · P1 现代博客的标配能力（2026-12-08）

- **内容工作流**：`tb_sw_blog_post` 新增 `post_summary` / `post_cover` / `post_slug` / `scheduled_time`，状态扩展 3=草稿、4=定时发布；发帖页与编辑页支持摘要 / 封面 / 标签，发帖页支持存草稿与定时，到点由 `publishScheduledPosts()` 自动公开。
- **标签体系**：新增 `tb_sw_blog_tag` / `tb_sw_blog_post_tag`，标签云 `/tag` 与 `/tag/{tagName}` 归档页，文章编辑自动重建关联；修复 `insertSelective` 未回填自增主键导致标签无法关联的问题。
- **版本历史**：新增 `tb_sw_blog_post_revision`，编辑前自动存档旧版本，详情页向编辑及以上展示版本列表，可只读查看历史正文。
- **评论治理**：评论新增 `comment_status`（0 待审 / 1 通过 / 2 垃圾）、`parent_comment_id`（楼中楼）与 `edit_time`；站点配置可开启敏感词替换与先审后发，待审评论仅后台可见，审核通过后才发通知；作者可编辑自己的评论。
- **举报管理**：新增 `tb_sw_blog_comment_report` 与后台举报页，支持删除评论 / 忽略处理，`(comment_id, reporter_id)` 唯一键防重复举报。
- **站点配置**：新增 `tb_sw_blog_site_config` 与站长专属配置页，站名 / 页脚 / 备案号 / SEO 描述与关键词全站注入视图，评论审核与敏感词即时生效。
- **SEO 分发**：新增 `sitemap.xml`、`robots.txt`、`rss.xml`，详情页输出 canonical、Open Graph 与 JSON-LD；全文搜索从标题扩展到标题 + 摘要 + 正文。
- **可信统计**：新增 `tb_sw_blog_post_view`，匿名访客 cookie 按天去重，重复刷新不虚增阅读量；保留来源与登录用户。
- 新增幂等 `sw-sql-upgrade-v7.sql`，`sw-sql.sql` 同步为 15 张业务表；后台侧栏新增评论管理、举报管理、站点配置入口，对应权限点接入拦截器。
- 验证：`mvn clean package -DskipTests` BUILD SUCCESS；应用启动日志 0 ERROR；端到端覆盖草稿 / 定时发布 / 标签同步 / 版本回溯 / 敏感词与先审后发 / 评论编辑与举报处理 / 站点配置生效 / SEO 输出 / 浏览去重 / 角色权限（编辑访问站点配置 403），全部通过；测试数据已清理并还原配置。

### v3.3.0 · 手机 / 折叠屏 / 平板 / PC 多端适配（2026-12-08）

- 建立五档视口策略：**≤380px**（折叠屏外屏 / 小屏手机）、**381–600px**（手机）、**601–899px**（折叠屏展开态 / 平板竖屏）、**900–1199px**（平板横屏 / 小笔记本）、**≥1200px**（PC 保持原 1200px 栅格）。
- 前台：窄屏顶栏缩小 logo 与按钮间距，保证「登入 / 注册 / 主题」不被裁切；Hero 标题 / 副文案 / 按钮随屏宽缩放并在极窄屏堆叠；分类栏在 601–899px 恢复单排可横向滚动，不再被旧的 33% 等宽规则撑成多层空卡片；筛选标签禁止折字。
- 登录 / 注册：极窄屏下标签页等分、表单改单列，修正 Layui 的 `float` 与 `margin-left` 造成的验证码框溢出。
- 后台：`body.admin-body` 小屏不再整页横向滚动；表格在 ≤900px 自动变成卡片流，`admin.js` 从 `thead` 读取列名写入每个单元格的 `data-label`，覆盖文章、会员、评论、举报、站点配置、审计等全部后台表格。
- 横屏矮视口（≤600px 高）减少 Hero 纵向留白；中等屏用 `clamp(16px, 3vw, 24px)` 流式页边距。
- 验证：通过浏览器调试协议在 **280 / 320 / 390 / 600 / 672 / 768 / 820 / 900 / 1024 / 1280 / 1440px** 共 11 档视口逐一测量 `scrollWidth` 与越界元素，首页、登录、注册、详情、用户中心、发帖页及 5 个后台页面全部 **0 横向溢出 / 0 越界**；`mvn test` 退出码 0，启动日志 0 ERROR，主题面板、导航与关键页面功能正常。

### v3.4.0 · P2 社区与运维（2026-12-08）

- **关注 / 粉丝**：新增 `tb_sw_blog_follow`（唯一键防重复、禁止自关注），用户主页展示关注 / 粉丝数并提供关注切换按钮；关注他人给关注者 +1 积分、给被关注者发站内通知，粉丝数达 10 自动授予「人气伙伴」勋章。
- **积分与等级**：用户表新增 `user_points`；注册 +10、每日首次登录 +1、通过审核的文章 +20、通过的评论 +5、文章被点赞 +2（取消点赞不扣）、关注他人 +1；积分换算 1–6 级社区等级（Lv.1 见习会员 0 分起，Lv.6 博客元老 1500 分起），与权限角色相互独立。
- **勋章体系**：新增 `tb_sw_blog_badge` / `tb_sw_blog_user_badge` 与 7 枚勋章（初试锋芒、笔耕不辍、热心互动、冉冉新星、社区中坚、人气伙伴、元老成员）；在发帖 / 评论 / 积分 / 关注 / 访问主页时按统计自动补齐，幂等不重复授予，主页以 M3 chip 展示。
- **通知治理**：通知表新增 `archived` / `email_sent` 字段与索引；通知面板改为收件箱 / 归档两栏，支持分页加载、单条归档 / 取回 / 删除、清空归档，未读数排除归档条目；新增 `follow` 通知类型并正确跳转被关注者主页。
- **数据备份与恢复**：新增站长专属权限点 `data.backup` 与后台「数据备份」页；基于 JDBC 导出全部业务表的建表语句与数据为 UTF-8 SQL 文件，上传 ≤10MB 脚本逐条恢复，危险语句黑名单拦截，导出 / 恢复 / 失败均写操作审计。
- **邮件通知兜底**：新增 `spring-boot-starter-mail`；站点配置增加 SMTP 总开关与服务器 / 端口 / 账号 / 授权码 / 发件人 / SSL 参数（默认关闭），个人设置新增「通知」页签可自主开启邮件通知；站内通知写入成功后按配置发送 HTML 邮件并打 `email_sent` 标记，发信失败静默降级不影响站内链路。
- **署名清理**：`util/` 8 个类与 `SWBlogLoginInterceptor` 的 Javadoc 原作者署名统一替换为 `@author aeon20071`，移除原作者 QQ 群与邮箱；LICENSE 与第三方库版权头按协议保留原样。
- 新增幂等 `sw-sql-upgrade-v8.sql`，`sw-sql.sql` 同步为 18 张业务表；README 功能、架构、数据库与快速开始说明同步更新。

### v3.5.0 · 内容自动审核（2026-12-08）

- **审核决策**：新增 `SWBlogModerationService` 与纯函数规则引擎 `ContentRiskAnalyzer`，输出「自动通过 / 转人工 / 自动拒绝」三态结论、0–100 风险分、命中原因与匹配词；硬拒绝词命中直接拒绝且可信角色不豁免，可信角色可抵扣 20 分并直通低风险内容。
- **内容分流**：普通敏感词（每个 +12，最多 +36）、外链超量（每多一条 +10，最多 +30）、手机号 / 社群引导（+18）、长串重复字符（+15）、连续感叹号（+8）、正文过短（文章 +25 / 评论 +10）、纯数字（+10）；作者维度叠加历史被拒次数（+25）、新账号（+8）、低积分（+6）。阈值与全部规则均可在后台调整。
- **落地方式**：文章在角色判定前调用审核，草稿与定时发布跳过；硬拒绝直接返回原因且不入库，中风险进入待审队列，低风险按原积分 / 通知流程发布。评论先按原文审核再打码存储，垃圾评论静默丢弃，原「先审后发」开关可叠加。
- **审计与运维**：新增 `tb_sw_blog_moderation_log` 记录每次决策的类型 / 对象 / 分数 / 原因 / 摘要 / 耗时；站长专属权限点 `moderation.manage` 与后台「自动审核」页提供 6 项统计、13 项规则表单、待审队列与「按当前规则重审 50 条」，配置与重审均写操作审计；审核日志写入失败不影响内容发布主流程。
- 新增幂等 `sw-sql-upgrade-v9.sql`（含 `SET NAMES utf8mb4`），`sw-sql.sql` 同步为 19 张业务表；README 功能、数据库与快速开始说明同步更新。
- 验证：新增 `ContentRiskAnalyzerTest`（5 个规则单元测试）与 `SWBlogModerationIntegrationTest`（5 个端到端用例：违禁词文章拒绝并留痕、正常文章自动通过、垃圾评论丢弃、审核台权限、开关关闭回退）；`mvn test` 全量通过，测试数据自清理。

### v3.6.0 · P0 安全与体验补齐（2026-12-08）

- **文件上传**：`UploadGuard` 统一做扩展名白名单、MIME 校验、文件头魔数校验、5MB 上限与文件名净化；移除原生的 `substring(lastIndexOf("."))`，无扩展名不再抛异常；批量上传失败回滚已写文件，上传目录增加 nosniff / CSP sandbox / X-Frame-Options 响应头。
- **搜索**：新增 `SWBlogSearchService`、独立 `/search` 页与 `SearchHighlighter`；多关键词 AND 匹配标题 / 摘要 / 标签，按标题与摘要命中加权排序，先转义再高亮；结果带作者头像昵称、分类筛选、三种排序与分页；深分页限制 20 页，正文搜索默认关闭、可通过 `blog.search.include-content=true` 打开。
- **备份回滚**：`SWBlogBackupSqlGuard` 提供纯静态危险语句检测与引号感知的 SQL 切分；恢复前自动写快照文件至 `backups/`（保留最近 5 份），恢复后校验核心表与用户表，异常自动回滚；新增站长快照管理接口与后台页面，权限走 `data.backup`，CSRF 与审计齐全。
- **验证**：新增 `UploadGuardTest`（6 例）、`SearchHighlighterTest`（4 例）、`SWBlogSearchIntegrationTest`（4 例）、`BackupSafetyTest`（5 例）与 `SWBlogSnapshotIntegrationTest`（4 例）；全量 `mvn test` 通过，测试自清理不污染演示数据。

### v3.7.0 · P1 现代能力补齐（2026-12-08）

- **数据分析**：新增 `SWBlogAnalyticsService` 与 `tb_sw_blog_post_view` 聚合查询，后台「数据分析」页展示 PV/UV 核心指标、近 7 天趋势、来源分布与热门文章；权限点 `analytics.view`（管理员及以上）。
- **媒体库**：新增 `tb_sw_blog_media` 表，上传成功即登记文件名 / 原文件名 / URL / MIME / 大小 / 上传者；后台网格展示、复制地址、删除（同步删磁盘文件）与容量统计；权限点 `media.manage`（编辑及以上）。
- **Markdown 写作**：新增纯 Java `MarkdownRenderer`（标题 / 粗体 / 斜体 / 代码 / 引用 / 列表 / 链接 / 图片 / 分割线），输出再经 `HtmlSanitizer` 白名单清洗；文章表新增 `post_format` 与 `post_source`，编辑时回填 Markdown 原文；wangEditor 从 unpkg CDN 改成本地 `static/js/vendor/wangEditor.min.js`，离线可用。
- **邮件订阅**：新增 `tb_sw_blog_subscriber` 表与 `/subscribe` 页，令牌确认 + 一键退订；新文章发布（含后台审核通过）时向已确认订阅者群发 HTML 邮件；`subscription_enabled` 默认关闭且依赖 SMTP 配置。
- **评论与主页**：评论表新增 `mention_user_ids` / `folded`，`MentionUtil` 解析 `@昵称` 并通知；`findCommentList` 支持按点赞数排序；`comment_fold_threshold` 控制低赞折叠；用户主页改为文章 / 评论 / 收藏三分栏。
- **相关阅读**：`findRelatedByTags` 按共同标签推荐正文末尾相关阅读，规避 `ONLY_FULL_GROUP_BY` 限制。
- **验证**：新增 `MarkdownRendererTest`（4 例）、`MentionUtilTest`（3 例）、`SWBlogP1IntegrationTest`（7 例）；全量 `mvn test` **56/56 通过**，`mvn clean package` 成功，应用日志 0 ERROR，首页 / 订阅页 200，未登录访问详情与后台正确 302。数据库升级前已备份至 `backups/`。

### v3.7.1 · 审核台待审评论查询修复（2026-12-08）

- 修复 `SWBlogModerationLogMapper.findPending` 误用 `c.create_time`：评论表的时间列实际为 `comment_create_time`，导致站长进入 `/admin/toModeration` 时 500。
- 新增回归测试 `moderationConsoleRendersPendingComment`，插入待审评论后直接断言审核台渲染出该评论，避免「状态码 200 但页面是错误页」的漏检。
- 全量 `mvn test` **57/57 通过**；已用站长账号实测 `/admin/toModeration` 返回 200 且正常渲染。

### v3.8.0 · P2 工程化补齐（2026-12-08）

- **数据库迁移**：引入 Flyway 8.5（`flyway-core` + `flyway-mysql`），配置 `baseline-on-migrate=true`、`baseline-version=10`、`placeholder-replacement=false`（演示正文含 MyBatis `${}` 文本）。已在现有库与空库两条路径实测：现有库 baseline@10 后仅执行 V11；空库执行 V1 + V11，共 23 张表。
- **CI / 文档 / 可观测**：新增 GitHub Actions CI（JDK 17 + MySQL 8.0 + `mvn test` + 打包上传）；接入 springdoc-openapi-ui 1.6.15 提供 OpenAPI 3 与 Swagger UI；启用 Actuator 的 health / info / metrics，并新增 `SWBlogBuildInfoContributor` 输出迁移版本。运维与文档端点已从自动登录拦截器中排除。
- **测试**：新增 `SWBlogPermissionMatrixTest`（81 例）、`SWBlogBackupRestoreParameterizedTest`（35 例）、`SWBlogEngineeringIntegrationTest`（4 例），并给快照测试补 4 条参数化危险语句用例。全量 `mvn test` **182/182 通过**。
- **缓存与国际化**：`@EnableCaching` + Caffeine，标签 / 分类只读查询走缓存且写操作失效；`MessageSource` + `CookieLocaleResolver` + `LocaleChangeInterceptor` 支持语言切换，`blog.timezone` 统一时区；模板页头加入语言切换入口。
- **踩坑**：Boot 2.7 托管的 Flyway 8.5 不含 MySQL 支持，必须加 `flyway-mysql`；Flyway 默认占位符替换会把正文里的 `${}` 当成变量，必须关闭；迁移脚本内不要写 `USE` / `CREATE DATABASE`，否则换库时会写到错误的库。

### v3.8.1 · 发帖编辑框与订阅页 UI 修复（2026-12-08）

- **发帖页富文本编辑框缺失**：`<div id="wangEditor">` 的 DOM id 与库导出的全局变量 `window.wangEditor` 同名，浏览器把元素暴露为该全局变量，导致 `new E(...)` 拿到 HTMLDivElement 而非构造器（`E is not a constructor`），工具栏与正文区始终不渲染。将容器 id 改为 `postEditor`，同步更新 `jie/add.html`、`jie/edit.html` 与 `material3.css` 选择器。
- **编辑器 API 版本差异**：本地库在 `create()` 之前只有 `customConfig`，`config` / `txt` 由 `_initConfig()` 在 `create()` 时合并生成。原模板在 `create()` 前直接写 `editorD.config.height`，抛出 `Cannot set properties of undefined (setting 'height')`。配置改为写入 `customConfig` 后再 `create()`。
- **订阅页提示挤压**：控制器无条件写入 `confirmed=false` / `unsubscribed=false`，导致普通访问时「确认链接无效」「退订链接无效」「订阅未开启」三条错误提示同时显示；且 `md3-auth-card` 内边距为 0 却没有 `.layui-tab-content` 包裹，文字贴住卡片边缘。改为仅在参数出现时写入状态，内容包进 `.md3-subscribe-content` 并提供响应式内边距与通知样式。
- **验证**：全量 `mvn test` **182/182 通过**；Chrome 无头浏览器注入登录态实测 `/addPostPage` 编辑器工具栏与正文区均生成、0 JS 错误，`/subscribe` 只显示一条提示且文字有正常内边距。

### v3.9.0 · 文章页编辑式排版重构（2026-12-09）

- 参考 Material Design 3 官方博客《The new Google Fonts: find what you're looking for》的编辑式设计语言，重构 `jie/detail.html` 文章详情页：
  - **沉浸式 Hero**：更深的 tonal 表面作背景，eyebrow 元信息（分类 chip + 日期）、display 级大标题（57px / 1.12 行高 / 紧凑字距）、导语（postSummary）、标签 chip、可选封面图（圆角 + 阴影）。
  - **作者行**：`Posted by` 小标签 + 圆形头像 + 作者名，右侧为修改时间/编辑/评论/阅读，下方 1px 分隔线。
  - **窄栏正文**：760px 居中、行距 1.9、章节标题 display 层次、图片/引用块圆角化，保留全部富文本内容。
  - **页内目录**：右栏首卡 `On this page`，从正文 `h2`/`h3` 自动生成锚点并滚动高亮（无章节时自动隐藏）。
- `material3.css` 新增第 18 节（v3.9.0）样式，全部使用 M3 主题 token，明暗主题兼容，含 ≤900px / ≤600px 响应式收敛。
- **踩坑**：把外层 `<div class="fly-panel detail-box">` 换成 `<article>` 时，结尾 `</div>` 未同步修改，导致评论区被挤到右侧栏；已修正为 `</article>` 并新增回归测试 `detailPageRendersM3BlogHero` 断言 Hero 结构、article 闭合与评论区存在。
- 验证：全量 `mvn test` **183/183 通过**；Chrome 实测 1440px 视口下标题 57px、Hero 背景与内边距生效、布局无错位；应用 0 ERROR。

### v3.10.0 · 文章页严格对齐 M3 styles 规范（2026-12-09）

- 对照 `m3.material.io/styles` 官方文档复核 v3.9.0 文章页，修正此前"形似而神不至"的自写样式，所有排版/色彩/形状属性一律来自 M3 token，零手写魔法数字：
  - **Typography**：按官方 2026 type scale 校正全局 token — 新增 display-xl/hero、display-m/s、headline-m/s、title-s、body-s，修正 `title-l=22/30`、`label-s=11/16`，display/headline 用 **475 字重**（variable font optical size）；新增 **emphasized** 变体（700 字重）与每档 **tracking** token。Hero 标题改用 `--md-type-emph-display` + 官方 `-0.25px` 字距，正文用 body-large + `0.5px` 字距，行高全部由 token 决定（移除此前手写的 `1.12`/`1.9`/`-.02em`）。
  - **Color roles**：Hero 用 `surface-container`、卡片用 `surface-container-low` 形成 tonal 层级；chip 用 `primary-container`、当前目录项用 `secondary-container`、正文用 `on-surface`/`on-surface-variant`。
  - **Elevation**：遵循官方"Elevation has no shadow by default" — 移除封面图、正文图片、卡片的 `box-shadow`，层级改由 tonal surface 表达（reduced-motion 友好）。
  - **Shape**：统一 shape scale — 卡片 `xl(28px)`、媒体 `lg(16px)`、chip `full`。
  - **State / Motion**：目录 hover/focus 用 `state-hover`/`state-focus` token，过渡用 `emphasized easing + short duration`。
- **验证**：全量 `mvn test` **183/183 通过**；CDP 实测计算样式 — 标题 `57px/700/64px/-0.25px`、正文 `16px/24px/0.5px`、卡片 `28px` 圆角且 `box-shadow:none`、Hero 与卡片 tonal 底色分离、0 JS 错误。

### v3.11.0 · 前端 M3 全面重写：弹窗组件 / 样式分层 / 动效 / 启动脚本（2026-12-09）

- **M3 弹窗组件**：新增 `static/js/material3-dialog.js`，`window.MD3` 基于原生 `<dialog>` 实现 Snackbar（toast）、alert、confirm、prompt 与自定义 dialog，Promise 返回；支持 `data-md3-confirm` 声明式确认；遵循 28px 圆角、`surface-container-high` 底色、32% scrim、焦点锁定、ESC 取消与 text button 按钮。关注反馈、通知清空归档等原 `window.alert` / `window.confirm` 与 layui layer 调用全部接入；组件缺失时回退原生对话框。
- **全站搜索对话框**：新增 `static/js/material3-search.js`，绑定顶栏搜索按钮，弹出 M3 搜索框，确认后跳转 `/search?keyword=`。
- **样式分层重构**：新增 `static/css/material3-front.css` 前台页面组合（appbar / hero / 分类条 / 文章列表 / 侧栏卡片 / 详情 / 评论 / 登录注册 / 用户空间 / 编辑器 / 错误页）；`material3.css` 收敛为核心 token 与通用组件层，`admin-m3.css` 只负责后台骨架与后台专属组合；删除旧 `global.css`、`full.css`（layui / fly 视觉层），模板中不再引用 `layui.css`，`layui.js` 仅保留 jQuery / ajax 能力。
- **形状 / 间距 / 对齐统一**：新增形状语义别名与间距 token（卡片 12px、弹窗 28px、chip 8px、列表行直角 full-bleed；内边距 24 / 紧凑 16、卡片间距 24、列表行最小高 56）；列表项、菜单项、目录项等改为直角 full-bleed，卡片 `overflow:hidden` 裁剪悬停态；侧栏卡片与列表文字基线对齐。
- **全面去线 + 全套 M3 motion**：分隔线与描边改为 surface-container tonal 色阶差，仅保留文本框 outline、表格行分隔、outlined 按钮等规范要求项；`material3.js` 新增 tab 滑动指示条、列表交错入场、整页淡入、容器变换、数字跳动 / 按钮弹跳五个动效模块，时长 / 缓动取自 motion token，`prefers-reduced-motion` 下复位。
- **模板改写与缺陷修复**：32 个前台 / 后台 / 错误页模板去掉 layui / fly 旧类名，接入 M3 结构；修复首页误用 `SWBlogPostListEntity.postSummary`（实体无该字段）导致的模板解析异常；修复详情页侧栏「本页目录」隐藏卡通过相邻兄弟选择器把公告卡挤下 24px 的错位——侧栏包裹 `.md3-side` flex 布局，隐藏卡改用 `hidden` 属性（`display:none` 元素不参与 flex gap）。
- **启动脚本重写**：`start-app.bat` 改为 `%~dp0` 相对定位；java 探测顺序 JAVA_HOME → 固定 JDK17 → PATH；自动取 `target/` 下最新 jar（排除 `.original`）；8080 已监听则直接开浏览器；3306 未监听调用 `start-mysql.bat` 轮询 40s，MySQL 客户端连通性校验降级为 WARN 不再阻断；应用在独立窗口启动，轮询 `/login`（最长 90s）成功后打开首页；等待用 `ping` 而非 `timeout`，避免 Git Bash 下 coreutils 版 `timeout` 失效。
- 本轮为纯前端与启动脚本改动：后端接口、数据库表结构与测试未变更。

### v3.11.1 · 首页排序修正、顶栏面板锚定按钮下方、验证码对齐（2026-12-09）

- **首页排序修正**：周榜 / 月榜原先只限定时间窗口、仍按最近更新排序，未形成热度排行；现近 7 天 / 30 天按浏览量降序、评论数次之、`post_id` 兜底。按最新改为 `create_time desc, post_id desc`（原 `post_id desc` 在插入顺序与发布时间不一致时排序错乱）；按热议补浏览量与 `post_id` 兜底，消除同评论数下的无序结果。筛选链接解耦：「默认」清除周期与排序方式，周榜 / 月榜清除排序方式，按最新 / 按热议保留当前周期。
- **顶栏下拉锚定**：外观面板、通知面板由 `body` 级固定定位（右上角固定悬浮）改为挂载到对应按钮的 `.md3-menu-anchor` 容器，绝对定位在按钮正下方、右缘对齐；语言菜单本就锚定按钮，三者行为一致。窄屏仍走底部弹层；后台外观按钮未包锚点容器，沿用原固定面板。
- **验证码对齐**：登录 / 注册 / 发文 / 编辑 / 评论五处验证码改为「标签独占一行，输入框与验证码图片同行居中」结构，图片固定 132×48、与输入框顶边对齐；修正原先图片相对整个字段（含上方标签）垂直居中导致的错位。

### v3.12.0 · 前台中英文国际化：消息键全量接入并补全英文（2026-12-09）

- **消息体系落地**：复用既有 `MessageSource`（`spring.messages.basename=i18n/messages`）与 `LocaleChangeInterceptor`，将前台模板原先硬编码的可见文案全部抽为分段消息键（`nav / site / footer / side / hero / filter / list / pager / login / reg / user / home / set / search / tag / subscribe / detail / editor / error / msg` 等），`messages_zh_CN.properties`、`messages_en_US.properties` 与回退件 `messages.properties` 各 313 键，键集完全一致；模板引用键经比对无缺失。
- **覆盖前台页面**：顶栏 / 首页、登录、注册、用户主页、个人中心、设置、搜索、标签、订阅、文章详情、发文 / 编辑页及自定义错误页（400 / 403 / 404 / 5xx）均接入消息解析；带参数文案用 `{0}` / `{1}` 占位（评论数、关注 / 粉丝数、文章数、版本数等）。
- **脚本文案同步**：内联 `<script>` 中的弹窗 / Toast / 确认 / 举报 / 评论编辑等中文提示改为 Thymeleaf JS 内联（`th:inline="javascript"` + `[[#{key}]]`）；需拼接昵称的回复前缀先渲染为常量再与昵称拼接。
- **范围边界**：本轮只动前台模板与消息属性文件，不改动数据库与既有表结构；数据库存储的动态内容（昵称、标题、分类名、城市、签名、等级标签等）仍按原文展示。后台管理页面、服务端枚举标签与接口返回提示暂保留中文，留待后续版本接入。

### v3.13.0 · SQL 脚本精简（2026-12-10）

- 删除根目录 `sw-sql-upgrade-v3.sql` 至 `sw-sql-upgrade-v10.sql` 共 8 个历史升级脚本；全新安装继续使用 `sw-sql.sql`，Flyway 迁移仍保留在 `src/main/resources/db/migration`。
- 同步更新 README 快速开始、工程化说明与目录结构，并清理审计日志相关的旧提示文案，避免指向已删除脚本。

### v3.13.1 · 顶栏弹窗统一 MD3 sheet（2026-12-10）

- 语言、外观、通知三个顶栏弹窗统一为 28px 圆角的 MD3 sheet：一致的标题栏、关闭按钮、tonal 表面与 elevation，并改为互斥开合。
- 语言选项改为 MD3 translate 图标 + 文字，并标记当前语言；配色圆点与主题模式分段按钮左右对齐，外观底部说明卡在任何视口下完整显示。
- 同步补齐中英文消息键，刷新浅色首页预览截图。

### v3.13.2 · 模板文件命名规范化与搜索测试同步（2026-12-10）

- 后台公共片段与页面模板统一为 kebab-case：`head_Component.html`→`head-component.html`、`nav_Component.html`→`nav-component.html`、`top2_Component.html`→`top-component.html`、`index_v1.html`→`index-v1.html`、`siteSettings.html`→`site-settings.html`，并同步控制器中的视图名（`toIndex` / `toSiteSettings`）。
- 全站文案与注释中残留的 SQL 脚本旧文件名统一为小写 `sw-sql.sql`，CI 注释同步。
- 搜索结果数因 v3.12.0 国际化改造渲染为消息文本（不再是 `<strong>` 标签），同步修正 `SWBlogSearchIntegrationTest` 的两处断言，全量测试恢复 183/183 通过。

### v3.14.1 · 列表行高与详情页侧栏整理（2026-12-10）

- **首页列表行高**：移除把文章行拉伸平分容器高度（`flex: 1 1 0`）的布局规则，每行保持自然高度；末页篇数较少时不再出现异常拉高。两栏底边对齐改由侧栏最后一张卡片吸收剩余高度实现。
- **相关文章去重**：详情页正文末尾的「相关阅读」与侧栏「相关文章」曾并存且判断依据不同。现取消正文末尾区块，侧栏统一采用「共同标签」相关性逻辑（比原「同分类」更贴合主题），只保留一处相关推荐。
- **详情页侧栏顺序**：调整为本页目录 → 相关文章 → 协会公告（最新 3 条）→ 本周热议，移除「协会常用资源」卡片；仅作用于文章详情页，首页侧栏保持不变。

## 8. 许可证 License

本项目遵循 **GPL-3.0** 开源协议，详见 [LICENSE](LICENSE)。项目中引用的第三方 JS / CSS 库保留其各自原始版权声明。

This project is licensed under **GPL-3.0**. Third-party JS / CSS libraries retain their original copyright headers.
