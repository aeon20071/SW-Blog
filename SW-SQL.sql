/*
 SW-Blog 初始化脚本 · 信息学院软件协会官方博客
 数据按「大学软件协会」定位重制：协会公告 / 技术分享 / 活动回顾 / 学习资源 / 问答讨论 / 项目展示 / 招新纳新
 时间统一用 DATE_SUB(NOW(), INTERVAL n HOUR) 生成，保证任意时间导入后「本周热议」「周榜」都有内容。
 账号密码：后台 admin/admin；前台账号见 tb_sw_blog_user，密码统一 123456（MD5）。
*/
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;
CREATE DATABASE IF NOT EXISTS `sw_blog_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `sw_blog_db`;

DROP TABLE IF EXISTS `tb_sw_blog_admin`;
CREATE TABLE `tb_sw_blog_admin` (
  `aname` varchar(255) NOT NULL,
  `apwd` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`aname`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

DROP TABLE IF EXISTS `tb_sw_blog_post`;
CREATE TABLE `tb_sw_blog_post` (
  `post_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '帖子主键id',
  `publish_user_id` bigint(20) NOT NULL COMMENT '发布者id',
  `post_title` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '帖子标题',
  `post_content` mediumtext COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '帖子内容',
  `post_category_id` int(11) NOT NULL COMMENT '帖子分类id',
  `post_category_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '帖子分类(冗余字段)',
  `post_status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '0-未审核 1-审核通过 2-审核失败 (默认审核通过)',
  `post_views` bigint(20) NOT NULL DEFAULT '0' COMMENT '阅读量',
  `post_comments` bigint(20) NOT NULL DEFAULT '0' COMMENT '评论量',
  `post_collects` bigint(20) NOT NULL DEFAULT '0' COMMENT '收藏量',
  `last_update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最新修改时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
  PRIMARY KEY (`post_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;

DROP TABLE IF EXISTS `tb_sw_blog_title`;
CREATE TABLE `tb_sw_blog_title` (
  `tid` int(11) NOT NULL AUTO_INCREMENT,
  `title` varchar(50) DEFAULT NULL,
  `turl` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`tid`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8;

DROP TABLE IF EXISTS `tb_sw_blog_user`;
CREATE TABLE `tb_sw_blog_user` (
  `user_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户主键id',
  `login_name` varchar(32) CHARACTER SET utf8 NOT NULL DEFAULT '' COMMENT '登陆名称(默认为邮箱号码)',
  `password_md5` varchar(32) CHARACTER SET utf8 NOT NULL DEFAULT '' COMMENT 'MD5加密后的密码',
  `nick_name` varchar(8) CHARACTER SET utf8 NOT NULL DEFAULT '' COMMENT '昵称',
  `head_img_url` varchar(128) CHARACTER SET utf8 NOT NULL DEFAULT '' COMMENT '头像',
  `gender` varchar(4) CHARACTER SET utf8 NOT NULL DEFAULT '' COMMENT '性别',
  `location` varchar(4) CHARACTER SET utf8 NOT NULL DEFAULT '' COMMENT '居住地',
  `introduce` varchar(32) CHARACTER SET utf8 NOT NULL DEFAULT '' COMMENT '个人简介',
  `user_status` tinyint(1) NOT NULL DEFAULT '0' COMMENT '用户状态 0=正常 1=禁言',
  `last_login_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最新登录时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;

DROP TABLE IF EXISTS `tb_post_category`;
CREATE TABLE `tb_post_category` (
  `category_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '分类表主键',
  `category_name` varchar(16) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类的名称',
  `category_rank` int(11) NOT NULL DEFAULT '1' COMMENT '分类的排序值 被使用的越多数值越大',
  `is_deleted` tinyint(4) NOT NULL DEFAULT '0' COMMENT '是否删除 0=否 1=是',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`category_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;

DROP TABLE IF EXISTS `tb_post_collect_record`;
CREATE TABLE `tb_post_collect_record` (
  `record_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `post_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '收藏帖子主键',
  `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '收藏者id',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  PRIMARY KEY (`record_id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;

DROP TABLE IF EXISTS `tb_post_comment`;
CREATE TABLE `tb_post_comment` (
  `comment_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `post_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '关联的帖子主键',
  `comment_user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '评论者id',
  `comment_body` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '评论内容',
  `parent_comment_user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '所回复的上一级评论的userId',
  `comment_create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  `is_deleted` tinyint(4) DEFAULT '0' COMMENT '是否删除 0-未删除 1-已删除',
  PRIMARY KEY (`comment_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;

/* ---------- v2.0.0 互动记录：帖子点赞 / 分享、评论点赞共用一张表 ---------- */
DROP TABLE IF EXISTS `tb_sw_blog_reaction`;
CREATE TABLE `tb_sw_blog_reaction` (
  `record_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `target_type` varchar(24) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'post_like / post_share / comment_like',
  `target_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '帖子或评论id',
  `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '操作用户id',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`record_id`),
  UNIQUE KEY `uk_reaction` (`target_type`,`target_id`,`user_id`),
  KEY `idx_reaction_target` (`target_type`,`target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;

SET FOREIGN_KEY_CHECKS = 1;

/* ---------- 管理员 ---------- */
INSERT INTO `tb_sw_blog_admin` (`aname`,`apwd`) VALUES ('admin','admin');

/* ---------- 分类 ---------- */
INSERT INTO `tb_post_category` (`category_id`,`category_name`,`category_rank`,`is_deleted`,`create_time`) VALUES
(1,'协会公告',12,0,DATE_SUB(NOW(), INTERVAL 1440 HOUR)),
(2,'技术分享',11,0,DATE_SUB(NOW(), INTERVAL 1440 HOUR)),
(3,'活动回顾',10,0,DATE_SUB(NOW(), INTERVAL 1440 HOUR)),
(4,'学习资源',9,0,DATE_SUB(NOW(), INTERVAL 1440 HOUR)),
(5,'问答讨论',8,0,DATE_SUB(NOW(), INTERVAL 1440 HOUR)),
(6,'项目展示',7,0,DATE_SUB(NOW(), INTERVAL 1440 HOUR)),
(7,'招新纳新',6,0,DATE_SUB(NOW(), INTERVAL 1440 HOUR)),
(8,'其它',1,0,DATE_SUB(NOW(), INTERVAL 1440 HOUR));

/* ---------- 会员 ---------- */
INSERT INTO `tb_sw_blog_user` (`user_id`,`login_name`,`password_md5`,`nick_name`,`head_img_url`,`gender`,`location`,`introduce`,`user_status`,`last_login_time`,`create_time`) VALUES
(1,'swa@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','软件协会','/images/avatar/default.png','未知','信院','信息学院软件协会官方账号',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),DATE_SUB(NOW(), INTERVAL 2160 HOUR)),
(2,'teacher@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','李老师','/images/avatar/1.jpg','未知','信院','协会指导老师·软件工程',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),DATE_SUB(NOW(), INTERVAL 2160 HOUR)),
(3,'president@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','会长阿泽','/images/avatar/2.jpg','男','信院','软件协会会长·后端方向',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),DATE_SUB(NOW(), INTERVAL 2160 HOUR)),
(4,'zhou@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','技术部小舟','/images/avatar/3.jpeg','男','信院','技术部负责人·Java/Spring',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),DATE_SUB(NOW(), INTERVAL 2160 HOUR)),
(5,'ning@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','前端阿柠','/images/avatar/4.png','女','信院','前端与设计·Vue 爱好者',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),DATE_SUB(NOW(), INTERVAL 2160 HOUR)),
(6,'chen@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','算法阿宸','/images/avatar/5.jpg','男','信院','算法组·ACM 集训队',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),DATE_SUB(NOW(), INTERVAL 2160 HOUR)),
(7,'man@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','计科小满','/images/avatar/6.png','女','信院','2025级计科·正在学 Java',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),DATE_SUB(NOW(), INTERVAL 2160 HOUR)),
(8,'lu@swa.edu.cn','e10adc3949ba59abbe56e057f20f883e','新生小鹿','/images/avatar/00.jpg','未知','信院','2026级新生·请多指教',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),DATE_SUB(NOW(), INTERVAL 2160 HOUR));

/* ---------- 协会公告（首页右栏） ---------- */
INSERT INTO `tb_sw_blog_title` (`tid`,`title`,`turl`) VALUES
(1,'SW-Blog 官方博客上线公告','/detail/19'),
(2,'2026 秋季招新补录通知','/detail/1'),
(3,'第 12 届程序设计竞赛报名开启','/detail/2'),
(4,'技术沙龙：从 0 到 1 搭一个 Spring Boot 博客','/detail/3'),
(5,'协会实验室机房开放时间安排','/detail/4'),
(6,'关于组织参加 2027 年蓝桥杯的通知','/detail/5');

/* ---------- 帖子 ---------- */
INSERT INTO `tb_sw_blog_post` (`post_id`,`publish_user_id`,`post_title`,`post_content`,`post_category_id`,`post_category_name`,`post_status`,`post_views`,`post_comments`,`post_collects`,`last_update_time`,`create_time`) VALUES
(1,1,'2026 秋季软件协会招新补录通知','<p>各位同学：信息学院软件协会 2026 秋季招新补录正式启动，欢迎所有对软件开发感兴趣的同学加入。本次补录面向全校 2025、2026 级本科生，不限专业，零基础也可以报名。</p><h3>招新部门</h3><ul><li>技术部：Java / Web 前后端 / 移动开发</li><li>算法部：程序设计竞赛、刷题与集训</li><li>活动部：技术沙龙、讲座策划与宣传运营</li></ul><h3>报名方式与时间</h3><p>填写协会公众号报名表，并把一份简历或一段自我介绍发送至 <strong>swa@swa.edu.cn</strong>，邮件标题统一为「补录-姓名-学号」。报名截止 12 月 8 日 22:00，面试安排在 12 月中旬，具体场次将在协会公告栏同步发布。</p><blockquote>协会每周有固定技术沙龙与项目实践，新成员会配一名学长学姐带做第一个小项目，不用担心跟不上。</blockquote>',1,'协会公告',1,862,5,4,DATE_SUB(NOW(), INTERVAL 26 HOUR),DATE_SUB(NOW(), INTERVAL 26 HOUR)),
(2,1,'第 12 届「程序设计竞赛」报名开启','<p>由信息学院软件协会承办的第 12 届程序设计竞赛开始报名啦！本届延续个人赛形式，题目覆盖基础算法、数据结构、动态规划与简单图论，适合有一定 C/C++ 或 Java 基础的同学练手。</p><h3>赛程安排</h3><ul><li>报名：即日起至 12 月 12 日</li><li>热身赛：12 月 14 日 晚 19:00（线上）</li><li>正式赛：12 月 20 日 下午 14:00，信息学院实验室 302</li></ul><p>报名请在本站「问答讨论」区留言或联系算法组负责人。赛后我们会发布完整题解，并择优推荐进入校集训队。</p><blockquote>往届赛题与题解已整理在「学习资源」板块，建议先做一遍热身赛再决定组队。</blockquote>',1,'协会公告',1,734,4,4,DATE_SUB(NOW(), INTERVAL 48 HOUR),DATE_SUB(NOW(), INTERVAL 48 HOUR)),
(3,1,'技术沙龙预告：从 0 到 1 搭一个 Spring Boot 博客','<p>本周五晚的技术沙龙由技术部主讲，带大家用两个小时把一个博客系统从空目录跑到能发帖子。内容包括 Maven 依赖、Spring Boot 项目结构、Thymeleaf 模板渲染，以及 MySQL 建表与增删改查。</p><h3>活动信息</h3><ul><li>时间：周五 19:00 - 21:00</li><li>地点：信息学院楼 A305</li><li>自带笔记本，提前装好 JDK 17 与 IDEA</li></ul><p>现场会提供完整代码仓库与初始化 SQL，跟着敲就能跑通。没有 Java 基础的同学也欢迎旁听，我们会先花 20 分钟讲清 Web 请求是怎么走到数据库的。</p>',1,'协会公告',1,615,4,3,DATE_SUB(NOW(), INTERVAL 62 HOUR),DATE_SUB(NOW(), INTERVAL 62 HOUR)),
(4,1,'协会实验室机房开放时间与预约规则','<p>为方便大家做项目和备赛，协会实验室机房本学期继续面向会员开放。</p><h3>开放时间</h3><ul><li>周一至周五：18:00 - 22:00</li><li>周末：09:00 - 21:00</li><li>考试周前两周仅开放白天时段</li></ul><p>使用前请在协会群填写预约表，每次最多 4 人一组；离开时请关闭设备、带走个人物品。机房内禁止饮食，遇到问题可联系当天值班的技术部同学。</p>',1,'协会公告',1,428,2,3,DATE_SUB(NOW(), INTERVAL 78 HOUR),DATE_SUB(NOW(), INTERVAL 78 HOUR)),
(5,2,'关于组织参加 2027 年蓝桥杯的通知','<p>各位同学：2027 年蓝桥杯全国软件和信息技术专业人才大赛校内选拔工作由软件协会协助组织，现将有关事项通知如下。</p><h3>报名对象与组别</h3><ul><li>具有正式学籍的在校本科生</li><li>软件类：C/C++、Java、Python 程序设计组</li><li>电子类：单片机、嵌入式组别（另行通知）</li></ul><p>协会将安排 4 次集中培训，内容包括基础算法、真题演练与模拟赛，均由算法组学长带队。请有意参赛的同学在 12 月底前完成校内预报名，具体赛程以大赛官网为准。</p><blockquote>培训不收费，名额有限，优先保证能全程参加模拟赛的同学。</blockquote>',1,'协会公告',1,512,3,3,DATE_SUB(NOW(), INTERVAL 100 HOUR),DATE_SUB(NOW(), INTERVAL 100 HOUR)),
(6,4,'Java 17 + Spring Boot 2.7：协会博客技术栈升级手记','<p>协会博客 SW-Blog 原来跑在 Java 8 + Spring Boot 2.4 上，依赖偏老、本地也经常因为 JDK 版本不一致跑不起来。这学期我们做了一次克制的升级，把整个技术栈搬到 LTS 组合上，业务代码几乎没动。</p><h3>升级清单</h3><ul><li>JDK 8 → JDK 17（LTS）</li><li>Spring Boot 2.4.0 → 2.7.18（2.x 最终稳定版）</li><li>MyBatis starter 2.1.3 → 2.3.2，MySQL 驱动显式指定 8.0.33</li></ul><h3>踩过的三个坑</h3><p>其一，2.7 不再托管 mysql:mysql-connector-java 的版本，必须显式写版本；其二，ErrorController 的错误属性接口换成了 ErrorAttributeOptions；其三，Thymeleaf 对带前导斜杠的视图名解析变严格，控制器里 "/admin/login" 要改成 "admin/login"。</p><p>为什么不上 Spring Boot 3？因为那要把 javax.* 全量换成 jakarta.*，属于重构而不是升级。对教学项目来说，停在 2.7 是更合适的选择。</p>',2,'技术分享',1,980,6,5,DATE_SUB(NOW(), INTERVAL 5 HOUR),DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(7,3,'Git 协作入门：协会项目组最常用的 8 条命令','<p>每年新人进项目组，最先卡住的往往不是代码，而是 Git。这篇把协会协作流程里真正高频的命令整理成一张清单，照着做基本不会出事。</p><h3>日常八条</h3><ul><li>git clone：拉仓库（走校园网代理的同学记得配代理）</li><li>git checkout -b feature/xxx：永远新建分支再改</li><li>git status / git diff：提交前先看清楚改了什么</li><li>git add -p：按块暂存，别一把梭</li><li>git commit -m：写清楚「做了什么」而不是「update」</li><li>git pull --rebase：同步主干，减少无意义的 merge</li><li>git push：推自己的分支</li><li>发起 Pull Request：等一次 code review 再合并</li></ul><blockquote>最重要的一条规矩：不要直接往 main 上 push。踩过一次坑就记住了。</blockquote>',2,'技术分享',1,756,5,4,DATE_SUB(NOW(), INTERVAL 30 HOUR),DATE_SUB(NOW(), INTERVAL 30 HOUR)),
(8,4,'MySQL 索引踩坑记：一次慢查询的优化过程','<p>这周给博客首页的帖子列表做了一次优化：数据量只有几万行时页面就要 1 秒多，明显不对。记录一下排查过程。</p><h3>定位问题</h3><p>用 EXPLAIN 看列表查询，发现按分类筛选 + 按时间排序时走了全表扫描，type 是 ALL。原因是只给主键建了索引，where 条件里的 post_status、post_category_id 和排序字段 create_time 都没有可用索引。</p><h3>处理方式</h3><ul><li>建一个 (post_status, post_category_id, create_time) 的联合索引，兼顾筛选与排序</li><li>列表只查需要的列，正文 BLOB 留到详情页再读</li><li>分页改用游标思路，避免深翻页时 offset 越来越大</li></ul><p>改完同样的查询降到 20ms 以内。结论很朴素：先看执行计划，再谈加索引，别凭感觉。</p>',2,'技术分享',1,688,4,3,DATE_SUB(NOW(), INTERVAL 52 HOUR),DATE_SUB(NOW(), INTERVAL 52 HOUR)),
(9,5,'前端入门路线：从 HTML 到 Vue3 的四周计划','<p>经常有同学问「想做网页该从哪开始」。这是技术部给新人排的四周入门路线，目标不是背 API，而是能独立把协会活动页做出来。</p><h3>周计划</h3><ul><li>第 1 周：HTML 语义化 + CSS 盒模型与 Flex 布局，仿一个静态页面</li><li>第 2 周：JavaScript 基础、DOM 操作与事件，做一个待办清单</li><li>第 3 周：fetch 调接口、模块化，理解前后端怎么连起来</li><li>第 4 周：Vue3 组件与状态，接上协会博客的帖子列表接口</li></ul><p>配套资料放在「学习资源」板块。建议每周边学边写点东西，第四周直接给协会博客提一个小 PR，比刷十套教程有用。</p>',2,'技术分享',1,543,3,3,DATE_SUB(NOW(), INTERVAL 68 HOUR),DATE_SUB(NOW(), INTERVAL 68 HOUR)),
(10,3,'用 Docker 把协会项目一键跑起来','<p>每次沙龙最耗时的不是讲代码，而是帮大家配环境。这学期我们把协会的几个教学项目都做了容器化，本机只要装 Docker，一条命令就能起完整环境。</p><p>基本思路：应用镜像基于 JDK 17，数据库用官方 MySQL 8 镜像并挂载初始化 SQL，通过 docker compose 把端口、卷和网络一次编排好。新人不再需要手工建库、改配置。</p><blockquote>注意：容器里的数据卷要单独备份，别把数据库当一次性环境用。</blockquote>',2,'技术分享',1,402,2,2,DATE_SUB(NOW(), INTERVAL 88 HOUR),DATE_SUB(NOW(), INTERVAL 88 HOUR)),
(11,7,'大二该选前端还是后端？协会学长来聊聊','<p>大二上，课内只学了 C 和一点 Java Web，最近在纠结往前端还是后端走。两边都试过一点，前端做页面反馈快，后端写接口感觉更「硬核」，但都不算深入。想听听协会学长学姐当年是怎么选的。</p><p>补充一点背景：以后大概率想留在本地做开发，暂时没有读研打算，希望大三能找到一段靠谱的实习。</p>',5,'问答讨论',1,1120,8,6,DATE_SUB(NOW(), INTERVAL 3 HOUR),DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(12,2,'考研还是就业？软件工程学生的两条路','<p>最近被问得最多的问题。作为指导老师，我的建议是先想清楚「你想在三年里获得什么」，而不是跟风。</p><h3>可以从三个角度看</h3><ul><li>你更喜欢工程落地还是系统性的理论学习</li><li>目标岗位对学历是否有硬门槛</li><li>未来两三年你愿意投入的时间与试错成本</li></ul><p>两条路并不互斥：无论哪条，把一门语言、一个完整项目、数据结构与数据库基础打扎实，都不会白费。协会的项目组和竞赛队对两边同学都开放，先动手做一学期再决定也不迟。</p>',5,'问答讨论',1,856,5,5,DATE_SUB(NOW(), INTERVAL 32 HOUR),DATE_SUB(NOW(), INTERVAL 32 HOUR)),
(13,8,'第一次参加 Hackathon，需要提前准备什么','<p>报名了下个月的校园黑客松，队里四个人两个大一。除了会写点 Python 和一点前端，完全没经验，想问下需要提前准备什么？</p>',5,'问答讨论',1,466,3,2,DATE_SUB(NOW(), INTERVAL 55 HOUR),DATE_SUB(NOW(), INTERVAL 55 HOUR)),
(14,2,'第 11 届程序设计竞赛圆满落幕：获奖名单与赛题解析','<p>第 11 届程序设计竞赛于上周日在信息学院实验室顺利结束，共有 86 名同学参赛，覆盖大一到大四。感谢算法组与活动部同学的统筹和出题。</p><h3>赛况速览</h3><ul><li>一等奖 3 组，二等奖 6 组，三等奖 12 组</li><li>最高通过题数 5 题，全场共提交 412 次</li><li>最快通过：A 题，开赛后 6 分钟</li></ul><p>完整获奖名单已贴在学院公告栏，赛题解析与参考代码由算法组整理后发布在「学习资源」板块。没有发挥好的同学别灰心，热身赛和培训会持续开放。</p>',3,'活动回顾',1,921,5,4,DATE_SUB(NOW(), INTERVAL 74 HOUR),DATE_SUB(NOW(), INTERVAL 74 HOUR)),
(15,5,'技术沙龙回顾：一场关于 AI 辅助编程的圆桌','<p>上周沙龙我们把话题交给了在场同学：AI 编码助手到底该不该在学习阶段用？圆桌讨论了两小时，整理几个比较有共识的观点。</p><ul><li>可以用来解释陌生概念和生成样板代码，但不要直接复制不理解的实现</li><li>调试仍要自己走一遍：能讲清每一步为什么，才算真的会</li><li>作业与竞赛请遵守各自的规则，别把工具当成答案</li><li>更值得练的是「把需求拆清楚」的能力，这恰恰是 AI 替不了的</li></ul><p>现场还演示了用助手给一段遗留代码补注释、找边界条件的过程。下次沙龙会做一次「不用 AI」的代码复盘，欢迎继续来聊。</p>',3,'活动回顾',1,587,3,3,DATE_SUB(NOW(), INTERVAL 96 HOUR),DATE_SUB(NOW(), INTERVAL 96 HOUR)),
(16,8,'迎新破冰活动照片合集与感谢名单','<p>九月迎新破冰活动结束有一阵子了，照片终于整理完。破冰、分组小游戏、协会项目展示，还有最后的全场合影，都在协会云盘相册里。</p><p>特别感谢活动部的同学布置场地、技术部同学连夜把展示用的小项目跑起来，也谢谢每一位到场的新同学。协会后面还有技术沙龙、竞赛培训与项目实践，期待和大家一起把这一年过得有意思。</p>',3,'活动回顾',1,372,2,2,DATE_SUB(NOW(), INTERVAL 118 HOUR),DATE_SUB(NOW(), INTERVAL 118 HOUR)),
(17,2,'协会推荐：计算机专业必读的 12 本书与公开课','<p>整理了一份协会内部传了几届的书单，尽量只留真正适合本科阶段、且能读完的书。顺序按学习阶段排，不必一次买齐。</p><h3>基础阶段</h3><ul><li>《计算机科学概论》：先建立整体地图</li><li>《C 程序设计语言》：理解内存与过程式思维</li><li>《数据结构与算法分析》：配合刷题一起看</li></ul><h3>进阶阶段</h3><ul><li>《深入理解计算机系统》：把程序和系统连起来</li><li>《计算机网络：自顶向下方法》</li><li>《数据库系统概念》</li><li>《代码整洁之道》与《重构》：写得出之后，开始写得好</li></ul><h3>公开课</h3><p>中国大学 MOOC 上的数据结构、操作系统，以及 MIT 的 Missing Semester（Shell、Git、工具链）都很值得看。协会每学期会组织一次读书分享，欢迎带着问题来。</p>',4,'学习资源',1,1105,5,5,DATE_SUB(NOW(), INTERVAL 150 HOUR),DATE_SUB(NOW(), INTERVAL 150 HOUR)),
(18,4,'2026 秋学期学习路线图：从 C 语言到 Web 项目','<p>给这学期加入协会的新同学排的一条主线：从课内的 C 语言出发，用一个学期走到能独立写出一个可部署的 Web 小项目。</p><ul><li>第 1-4 周：C 语言基础 + 简单算法题，每周 5 题</li><li>第 5-8 周：Java 语法与面向对象，配一个控制台小工具</li><li>第 9-12 周：MySQL 与 SQL 练习，理解表设计</li><li>第 13-16 周：Spring Boot + Thymeleaf，把工具改造成 Web 应用</li><li>期末：部署上线，写一篇复盘发到本博客「项目展示」板块</li></ul><p>路线图只是参考，进度跟不上没关系，协会每周沙龙都可以答疑。关键是把每周写的代码真的提交到仓库里。</p>',4,'学习资源',1,803,2,3,DATE_SUB(NOW(), INTERVAL 220 HOUR),DATE_SUB(NOW(), INTERVAL 220 HOUR)),
(19,3,'SW-Blog 官方博客开源：架构与二次开发指南','<p>SW-Blog 是协会自己维护的官方博客系统，也是新成员练手的主要项目。代码已在 GitHub 开源，欢迎提 Issue 和 Pull Request。</p><h3>技术架构</h3><ul><li>后端：Java 17 + Spring Boot 2.7.18 + MyBatis</li><li>页面：Thymeleaf 模板 + layui</li><li>数据库：MySQL 8，初始化脚本见仓库 SW-SQL.sql</li><li>构建：Maven，一条 clean package 打成可执行 jar</li></ul><h3>本地跑起来</h3><p>装好 JDK 17 与 MySQL 8，导入 SW-SQL.sql，按 application.properties 配置数据库连接，然后启动主类 SWBlogApplication，浏览器访问 localhost:8080 即可。仓库 README 里有更完整的步骤与常见问题。</p><h3>适合练手的方向</h3><p>给帖子加标签、把头像上传到对象存储、给后台加数据看板、或者把首页改成前后端分离版本——都是大小合适的第一个 PR。</p><blockquote>提交前记得跑一遍构建，并说明改动目的。协会每周会集中 review 一次新人 PR。</blockquote>',6,'项目展示',1,1260,7,6,DATE_SUB(NOW(), INTERVAL 8 HOUR),DATE_SUB(NOW(), INTERVAL 8 HOUR)),
(20,1,'协会三大部门介绍与新人第一周任务清单','<p>欢迎新同学！这份清单帮你快速知道协会在做什么、以及加入后第一周该干些什么。</p><h3>三个部门</h3><ul><li>技术部：维护协会博客与教学项目，组织技术沙龙</li><li>算法部：竞赛训练、周赛题解与校队选拔</li><li>活动部：讲座、招新、宣传与内容运营</li></ul><h3>第一周任务</h3><ol><li>在本博客注册账号，发一篇自我介绍</li><li>加入协会群，认领一位带教学长学姐</li><li>把 SW-Blog 在本地跑起来（见「项目展示」板块）</li><li>选一个感兴趣的板块，读三篇历史文章</li></ol><p>不用急着证明什么，先把环境和人认熟。有任何问题都可以在「问答讨论」区发帖。</p>',7,'招新纳新',1,690,3,3,DATE_SUB(NOW(), INTERVAL 260 HOUR),DATE_SUB(NOW(), INTERVAL 260 HOUR));

/* ---------- 评论（post_comments 与实际条数一致） ---------- */
INSERT INTO `tb_post_comment` (`comment_id`,`post_id`,`comment_user_id`,`comment_body`,`parent_comment_user_id`,`comment_create_time`,`is_deleted`) VALUES
(1,1,8,'已经报名技术部啦，期待！',0,DATE_SUB(NOW(), INTERVAL 25 HOUR),0),
(2,1,7,'大一零基础可以报吗？',0,DATE_SUB(NOW(), INTERVAL 24 HOUR),0),
(3,1,1,'可以的，我们会安排新人培训计划～',7,DATE_SUB(NOW(), INTERVAL 23 HOUR),0),
(4,1,6,'请问面试会考算法吗？',0,DATE_SUB(NOW(), INTERVAL 22 HOUR),0),
(5,1,8,'帮室友问：非计算机专业能参加吗？',0,DATE_SUB(NOW(), INTERVAL 21 HOUR),0),
(6,2,6,'热身赛题目难度大概是什么量级？',0,DATE_SUB(NOW(), INTERVAL 47 HOUR),0),
(7,2,4,'算法组会开赛前辅导吗，想去蹭课',0,DATE_SUB(NOW(), INTERVAL 46 HOUR),0),
(8,2,6,'会的，周日晚机房见～',4,DATE_SUB(NOW(), INTERVAL 45 HOUR),0),
(9,2,8,'第一次参加，有点紧张哈哈',0,DATE_SUB(NOW(), INTERVAL 44 HOUR),0),
(10,3,7,'刚装好 JDK，蹲一个现场！',0,DATE_SUB(NOW(), INTERVAL 61 HOUR),0),
(11,3,5,'会讲前端模板吗？想顺便问下页面美化',0,DATE_SUB(NOW(), INTERVAL 60 HOUR),0),
(12,3,4,'会简单带一下 Thymeleaf 的写法',5,DATE_SUB(NOW(), INTERVAL 59 HOUR),0),
(13,3,8,'可以带同学一起去吗',0,DATE_SUB(NOW(), INTERVAL 58 HOUR),0),
(14,4,8,'周末也开放太好了，刷题有着落了',0,DATE_SUB(NOW(), INTERVAL 77 HOUR),0),
(15,4,3,'提醒下：离开记得关显示器电源～',0,DATE_SUB(NOW(), INTERVAL 76 HOUR),0),
(16,5,6,'Java 组备赛资料有推荐吗？',0,DATE_SUB(NOW(), INTERVAL 99 HOUR),0),
(17,5,2,'培训时会统一发历年真题与题单',6,DATE_SUB(NOW(), INTERVAL 98 HOUR),0),
(18,5,8,'大一下可以报名吗？',0,DATE_SUB(NOW(), INTERVAL 97 HOUR),0),
(19,6,3,'总结得很清楚，建议放进新人必读',0,DATE_SUB(NOW(), INTERVAL 4 HOUR),0),
(20,6,7,'所以本地要装 JDK 17 对吗？',0,DATE_SUB(NOW(), INTERVAL 3 HOUR),0),
(21,6,4,'对，别用 IDEA 自带的 Java 25',7,DATE_SUB(NOW(), INTERVAL 2 HOUR),0),
(22,6,8,'原来我报错是视图名带斜杠…感谢',0,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(23,6,5,'前端模板那边需要注意什么？',0,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(24,6,2,'这版改动控制得不错，保持可维护性',0,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(25,7,8,'终于有人讲 rebase 了，之前一直只会 merge',0,DATE_SUB(NOW(), INTERVAL 29 HOUR),0),
(26,7,7,'请问 commit message 有格式要求吗',0,DATE_SUB(NOW(), INTERVAL 28 HOUR),0),
(27,7,3,'协会统一用「模块: 简述」，够用就好',7,DATE_SUB(NOW(), INTERVAL 27 HOUR),0),
(28,7,5,'建议加一节如何回滚，太需要了',0,DATE_SUB(NOW(), INTERVAL 26 HOUR),0),
(29,7,6,'收藏了，下周带新人过一遍',0,DATE_SUB(NOW(), INTERVAL 25 HOUR),0),
(30,8,7,'联合索引的字段顺序是怎么定的？',0,DATE_SUB(NOW(), INTERVAL 51 HOUR),0),
(31,8,4,'等值条件在前、范围/排序字段在后',7,DATE_SUB(NOW(), INTERVAL 50 HOUR),0),
(32,8,3,'EXPLAIN 真的该早点学，血泪教训',0,DATE_SUB(NOW(), INTERVAL 49 HOUR),0),
(33,8,2,'可以补充下深分页的写法吗',0,DATE_SUB(NOW(), INTERVAL 48 HOUR),0),
(34,9,8,'刚好零基础，照着这个开始了',0,DATE_SUB(NOW(), INTERVAL 67 HOUR),0),
(35,9,7,'第二周的 DOM 部分有示例仓库吗',0,DATE_SUB(NOW(), INTERVAL 66 HOUR),0),
(36,9,5,'有，我整理好会发到资源板块',7,DATE_SUB(NOW(), INTERVAL 65 HOUR),0),
(37,10,4,'compose 文件在哪能看到？',0,DATE_SUB(NOW(), INTERVAL 87 HOUR),0),
(38,10,3,'在项目仓库的 deploy 目录，下周同步',4,DATE_SUB(NOW(), INTERVAL 86 HOUR),0),
(39,11,3,'先别急着分，两边都做一个完整项目再选，我当年就是这么过来的',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),0),
(40,11,7,'学长说的完整项目大概是什么规模？',3,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(41,11,3,'比如一个带登录、增删改查、部署上线的博客就够了',7,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(42,11,4,'建议先把一门语言学深，方向其实没那么早定型',0,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(43,11,5,'前端现在也要懂工程化和接口，不是只写页面了',0,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(44,11,2,'从就业角度看，基础（数据结构、网络、数据库）比方向选择重要得多',0,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(45,11,8,'同大二，蹲一个后续～',0,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(46,11,6,'可以先跟着算法组练练，顺带把代码能力练起来',0,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(47,12,7,'老师，实习和备考能同时准备吗？',0,DATE_SUB(NOW(), INTERVAL 31 HOUR),0),
(48,12,2,'可以，但要提前规划时间，别两头都只做一半',7,DATE_SUB(NOW(), INTERVAL 30 HOUR),0),
(49,12,8,'大一就开始想这个会不会太早',0,DATE_SUB(NOW(), INTERVAL 29 HOUR),0),
(50,12,3,'不早，先把基础课学好就是最稳的准备',8,DATE_SUB(NOW(), INTERVAL 28 HOUR),0),
(51,12,6,'竞赛经历对两条路都有帮助吗？',0,DATE_SUB(NOW(), INTERVAL 27 HOUR),0),
(52,13,3,'先定一个小到能做完的题目，别贪大；再提前把 Git、部署流程跑通',0,DATE_SUB(NOW(), INTERVAL 54 HOUR),0),
(53,13,8,'部署这块有推荐的最简方案吗？',3,DATE_SUB(NOW(), INTERVAL 53 HOUR),0),
(54,13,4,'一个静态站 + 一个简单接口就够，别一上来上微服务',8,DATE_SUB(NOW(), INTERVAL 52 HOUR),0),
(55,14,6,'D 题的题解什么时候出呀，卡了一整场',0,DATE_SUB(NOW(), INTERVAL 73 HOUR),0),
(56,14,2,'本周内算法组会逐题发布，先放思路版',6,DATE_SUB(NOW(), INTERVAL 72 HOUR),0),
(57,14,8,'第一次参赛，虽然没做出几题但很过瘾',0,DATE_SUB(NOW(), INTERVAL 71 HOUR),0),
(58,14,3,'志愿者同学的现场支持也很到位，点赞',0,DATE_SUB(NOW(), INTERVAL 70 HOUR),0),
(59,14,7,'明年一定再来',0,DATE_SUB(NOW(), INTERVAL 69 HOUR),0),
(60,15,7,'第 4 点太认同了，需求拆解才是难点',0,DATE_SUB(NOW(), INTERVAL 95 HOUR),0),
(61,15,4,'补注释那个演示挺实用，有录屏吗？',0,DATE_SUB(NOW(), INTERVAL 94 HOUR),0),
(62,15,5,'已上传到协会网盘，晚点发链接',4,DATE_SUB(NOW(), INTERVAL 93 HOUR),0),
(63,16,5,'照片拍得好好看！',0,DATE_SUB(NOW(), INTERVAL 117 HOUR),0),
(64,16,8,'已经在群里认领自己的合照了哈哈',0,DATE_SUB(NOW(), INTERVAL 116 HOUR),0),
(65,17,7,'Missing Semester 强烈推荐，工具链补得很及时',0,DATE_SUB(NOW(), INTERVAL 149 HOUR),0),
(66,17,8,'书单有电子版索引吗？',0,DATE_SUB(NOW(), INTERVAL 148 HOUR),0),
(67,17,2,'图书馆基本都能借到，协会也有一套流转的书',8,DATE_SUB(NOW(), INTERVAL 147 HOUR),0),
(68,17,6,'建议加一本算法竞赛入门，备赛用',0,DATE_SUB(NOW(), INTERVAL 146 HOUR),0),
(69,17,3,'已收藏，寒假计划有了',0,DATE_SUB(NOW(), INTERVAL 145 HOUR),0),
(70,18,8,'照着第 3 周了，节奏刚好',0,DATE_SUB(NOW(), INTERVAL 219 HOUR),0),
(71,18,7,'第 9 周的数据库部分有配套习题吗',0,DATE_SUB(NOW(), INTERVAL 218 HOUR),0),
(72,19,4,'架构图能不能补一张，新人看代码会更快',0,DATE_SUB(NOW(), INTERVAL 7 HOUR),0),
(73,19,3,'已记到 Issue，这周补上',4,DATE_SUB(NOW(), INTERVAL 6 HOUR),0),
(74,19,8,'照着 README 跑通了！第一次本地起 Spring Boot',0,DATE_SUB(NOW(), INTERVAL 5 HOUR),0),
(75,19,7,'我也想提 PR，从哪个模块开始比较合适？',0,DATE_SUB(NOW(), INTERVAL 4 HOUR),0),
(76,19,3,'建议先看帖子列表与详情页这两块，链路最短',7,DATE_SUB(NOW(), INTERVAL 3 HOUR),0),
(77,19,5,'前端模板那块我可以一起帮忙整理',0,DATE_SUB(NOW(), INTERVAL 2 HOUR),0),
(78,19,2,'开源维护是很好的工程训练，鼓励大家参与',0,DATE_SUB(NOW(), INTERVAL 1 HOUR),0),
(79,20,8,'第一周任务打卡完成 3/4，本地环境还差一点',0,DATE_SUB(NOW(), INTERVAL 259 HOUR),0),
(80,20,4,'环境卡住可以直接来机房，我们帮你看',8,DATE_SUB(NOW(), INTERVAL 258 HOUR),0),
(81,20,7,'自我介绍发好啦，请大家多指教',0,DATE_SUB(NOW(), INTERVAL 257 HOUR),0);

/* ---------- 收藏（post_collects 与实际条数一致） ---------- */
INSERT INTO `tb_post_collect_record` (`record_id`,`post_id`,`user_id`,`create_time`) VALUES
(1,1,8,DATE_SUB(NOW(), INTERVAL 26 HOUR)),
(2,1,7,DATE_SUB(NOW(), INTERVAL 25 HOUR)),
(3,1,6,DATE_SUB(NOW(), INTERVAL 24 HOUR)),
(4,1,3,DATE_SUB(NOW(), INTERVAL 23 HOUR)),
(5,2,6,DATE_SUB(NOW(), INTERVAL 48 HOUR)),
(6,2,4,DATE_SUB(NOW(), INTERVAL 47 HOUR)),
(7,2,8,DATE_SUB(NOW(), INTERVAL 46 HOUR)),
(8,2,7,DATE_SUB(NOW(), INTERVAL 45 HOUR)),
(9,3,7,DATE_SUB(NOW(), INTERVAL 62 HOUR)),
(10,3,5,DATE_SUB(NOW(), INTERVAL 61 HOUR)),
(11,3,8,DATE_SUB(NOW(), INTERVAL 60 HOUR)),
(12,4,8,DATE_SUB(NOW(), INTERVAL 78 HOUR)),
(13,4,3,DATE_SUB(NOW(), INTERVAL 77 HOUR)),
(14,4,7,DATE_SUB(NOW(), INTERVAL 76 HOUR)),
(15,5,6,DATE_SUB(NOW(), INTERVAL 100 HOUR)),
(16,5,8,DATE_SUB(NOW(), INTERVAL 99 HOUR)),
(17,5,7,DATE_SUB(NOW(), INTERVAL 98 HOUR)),
(18,6,3,DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(19,6,7,DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(20,6,4,DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(21,6,8,DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(22,6,5,DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(23,7,8,DATE_SUB(NOW(), INTERVAL 30 HOUR)),
(24,7,7,DATE_SUB(NOW(), INTERVAL 29 HOUR)),
(25,7,5,DATE_SUB(NOW(), INTERVAL 28 HOUR)),
(26,7,6,DATE_SUB(NOW(), INTERVAL 27 HOUR)),
(27,8,7,DATE_SUB(NOW(), INTERVAL 52 HOUR)),
(28,8,3,DATE_SUB(NOW(), INTERVAL 51 HOUR)),
(29,8,2,DATE_SUB(NOW(), INTERVAL 50 HOUR)),
(30,9,8,DATE_SUB(NOW(), INTERVAL 68 HOUR)),
(31,9,7,DATE_SUB(NOW(), INTERVAL 67 HOUR)),
(32,9,5,DATE_SUB(NOW(), INTERVAL 66 HOUR)),
(33,10,4,DATE_SUB(NOW(), INTERVAL 88 HOUR)),
(34,10,8,DATE_SUB(NOW(), INTERVAL 87 HOUR)),
(35,11,7,DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(36,11,3,DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(37,11,8,DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(38,11,6,DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(39,11,5,DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(40,11,4,DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(41,12,7,DATE_SUB(NOW(), INTERVAL 32 HOUR)),
(42,12,8,DATE_SUB(NOW(), INTERVAL 31 HOUR)),
(43,12,3,DATE_SUB(NOW(), INTERVAL 30 HOUR)),
(44,12,6,DATE_SUB(NOW(), INTERVAL 29 HOUR)),
(45,12,5,DATE_SUB(NOW(), INTERVAL 28 HOUR)),
(46,13,8,DATE_SUB(NOW(), INTERVAL 55 HOUR)),
(47,13,7,DATE_SUB(NOW(), INTERVAL 54 HOUR)),
(48,14,6,DATE_SUB(NOW(), INTERVAL 74 HOUR)),
(49,14,8,DATE_SUB(NOW(), INTERVAL 73 HOUR)),
(50,14,7,DATE_SUB(NOW(), INTERVAL 72 HOUR)),
(51,14,3,DATE_SUB(NOW(), INTERVAL 71 HOUR)),
(52,15,7,DATE_SUB(NOW(), INTERVAL 96 HOUR)),
(53,15,4,DATE_SUB(NOW(), INTERVAL 95 HOUR)),
(54,15,8,DATE_SUB(NOW(), INTERVAL 94 HOUR)),
(55,16,5,DATE_SUB(NOW(), INTERVAL 118 HOUR)),
(56,16,8,DATE_SUB(NOW(), INTERVAL 117 HOUR)),
(57,17,7,DATE_SUB(NOW(), INTERVAL 150 HOUR)),
(58,17,8,DATE_SUB(NOW(), INTERVAL 149 HOUR)),
(59,17,6,DATE_SUB(NOW(), INTERVAL 148 HOUR)),
(60,17,3,DATE_SUB(NOW(), INTERVAL 147 HOUR)),
(61,17,5,DATE_SUB(NOW(), INTERVAL 146 HOUR)),
(62,18,8,DATE_SUB(NOW(), INTERVAL 220 HOUR)),
(63,18,7,DATE_SUB(NOW(), INTERVAL 219 HOUR)),
(64,18,5,DATE_SUB(NOW(), INTERVAL 218 HOUR)),
(65,19,4,DATE_SUB(NOW(), INTERVAL 8 HOUR)),
(66,19,8,DATE_SUB(NOW(), INTERVAL 7 HOUR)),
(67,19,7,DATE_SUB(NOW(), INTERVAL 6 HOUR)),
(68,19,5,DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(69,19,3,DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(70,19,6,DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(71,20,8,DATE_SUB(NOW(), INTERVAL 260 HOUR)),
(72,20,7,DATE_SUB(NOW(), INTERVAL 259 HOUR)),
(73,20,5,DATE_SUB(NOW(), INTERVAL 258 HOUR));
