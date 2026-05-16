/*
 Navicat Premium Dump SQL

 Source Server         : 虚拟机VM02MySQL
 Source Server Type    : MySQL
 Source Server Version : 80031 (8.0.31)
 Source Host           : 192.168.204.133:3306
 Source Schema         : ls_course

 Target Server Type    : MySQL
 Target Server Version : 80031 (8.0.31)
 File Encoding         : 65001

 Date: 16/05/2026 15:54:44
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for category
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `name` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '主类名称',
  `status` tinyint UNSIGNED NOT NULL DEFAULT 1 COMMENT '是否禁用 0 禁用 1启用',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1514246162 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '课程主分类' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of category
-- ----------------------------
INSERT INTO `category` VALUES (1514246149, '计算机', 1);
INSERT INTO `category` VALUES (1514246151, '英语四六级', 1);
INSERT INTO `category` VALUES (1514246153, '考研', 1);
INSERT INTO `category` VALUES (1514246156, '大学生竞赛', 1);
INSERT INTO `category` VALUES (1514246157, '期末冲刺', 1);
INSERT INTO `category` VALUES (1514246161, '游戏', 1);

-- ----------------------------
-- Table structure for course
-- ----------------------------
DROP TABLE IF EXISTS `course`;
CREATE TABLE `course`  (
  `id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '主键id',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '课程名称',
  `sub_category_id` int NOT NULL COMMENT '子分类id',
  `overview` varchar(2500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '课程概述',
  `pre_knowledge` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '前置知识',
  `cover_url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '课程封面url',
  `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '审核不通过原因',
  `price` decimal(6, 2) NULL DEFAULT NULL COMMENT '课程价格',
  `start_time` datetime NOT NULL COMMENT '开课时间',
  `create_time` datetime NOT NULL COMMENT '课程创建时间',
  `update_time` datetime NOT NULL COMMENT '课程更新时间',
  `teacher_id` int NOT NULL COMMENT '发布人id',
  `status` tinyint UNSIGNED NOT NULL COMMENT '课程状态 0 草稿 1 审核中 2 审核未通过 3 待发布 4 已发布',
  `join_number` int UNSIGNED NULL DEFAULT 0 COMMENT '课程参与人数',
  `remark_count` int UNSIGNED NULL DEFAULT 0 COMMENT '评论数量',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '课程表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of course
-- ----------------------------
INSERT INTO `course` VALUES ('2051599541429350402', '火影vs鬼灭之刃', 1, '千手扉间和黑死牟谁更胜一筹？', '1.看完火影忍者疾风传。\n2.火影忍者博人传至少看到佐助被戳瞎轮回眼。\n3.鬼灭之刃看到柱训练篇。', 'http://192.168.204.133:9000/ls-image/course-cover/0/8/08be33189955f769c082d1dc7bcc0675.png', NULL, NULL, '2026-05-05 17:42:31', '2026-05-05 17:47:02', '2026-05-05 17:47:02', 713052171, 0, 0, 0);
INSERT INTO `course` VALUES ('2051601062401421314', '雷霆“嘎子”', 4, '谢孟伟，1989 年 3 月 4 日生于河北保定雄县，中国内地男演员、导演，因 2003 年电视剧《小兵张嘎》中饰演 “张嘎”（嘎子）家喻户晓，被称为 “嘎子哥”。\n一、早年经历与成名\n5 岁习武，10 岁考入中国戏曲学院附中，主攻武生，基本功扎实。\n2003 年，14 岁的谢孟伟被导演徐耿选中，主演《小兵张嘎》。该剧成为央视年度收视冠军，“嘎子” 形象深入人心，成为几代人的童年记忆。\n2006 年，以全国戏曲专业第一名的成绩考入中国戏曲学院，专注学业，暂时淡出荧幕。\n二、演艺事业发展\n毕业后，谢孟伟多以硬汉形象活跃于影视圈：\n2009 年：在经典剧《我的团长我的团》中饰演 “豆饼”。\n2012 年：主演抗战剧《向着炮火前进》。\n2017 年：自导自演动作电影《无主之城》。\n其他代表作：《背着奶奶进城》《“大” 人物》《光荣与梦想》《1921》等。\n三、转向直播带货与争议\n2020 年后，谢孟伟全面转向直播带货，由此引发巨大争议：\n假酒事件：直播间低价售卖高价名牌酒，被曝光为贴牌假酒，遭官方通报。\n潘嘎之交：与演员潘长江的互动成为网络名梗，潘长江劝其 “别卖假货”，后潘长江自己也陷入带货争议。\n警服直播风波（2025 年 9 月）：拍戏期间身着仿制警服直播，被依法行政拘留 7 日，账号被永久封禁，事业遭受重创。\n债务危机：2025 年底，被曝与妻子债务总额超 2200 万元，成为失信被执行人。\n四、现状\n截至 2026 年 5 月，谢孟伟在账号封禁、影视资源锐减、债务缠身的多重压力下，已基本淡出主流公众视野，偶尔通过个人社交账号低调更新动态。', '需要看过小兵张嘎（硬性要求）。', 'http://192.168.204.133:9000/ls-image/course-cover/f/f/ffb503a8afa2d5a9967b0fd841f08a52.png', NULL, 288.00, '2026-05-05 17:52:22', '2026-05-05 17:53:05', '2026-05-05 17:53:05', 713052171, 4, 1, 1);
INSERT INTO `course` VALUES ('2051608515511857154', '10天成为国服木兰', 20, '课程定位\n《10 天成为国服木兰》是一套高强度、重细节、重实战的花木兰专项训练营，面向想把木兰从 “会玩” 提升到国服级对线、团战、意识、细节的玩家。不废话、不水课，10 天从 0 系统构建国服木兰思维与肌肉记忆，直接对标巅峰赛 2100+、国标木兰水平。\n课程核心目标\n机制吃透：彻底掌握轻剑 / 重剑双形态逻辑、被动印记、沉默、霸体免伤、蓄力击飞等底层机制。\n连招自动化：10 天形成光速沉默、一闪切 C、重剑蓄力反打、无后摇连段的肌肉记忆。\n对线碾压能力：学会抢 2、卡线、控被动、换血、单杀节奏，对线期直接拉开经济差。\n团战国服级决策：掌握绕后、侧面切入、重剑霸体吃关键控、轻剑拉扯二次进场的完整思路王者荣耀。\n意识与大局观：支援时机、转线、带线、控龙、防蹲、逆风运营，和国服木兰完全对齐。\n课程特色\n全是干货：不讲废话，只讲国服玩家每天在用的细节。\n重训练、重反馈：每天有固定训练任务 + 作业点评。\n最新版本适配：同步当前版本出装、铭文、强势对线打法。\n从操作到意识：不仅教 “怎么按”，更教 “为什么这么按”。', '1.基础认知（必须具备）\n了解王者荣耀基本规则：兵线、野区、龙、防御塔、经济经验机制。\n会玩对抗路：知道抢线、控线、支援、防 gank 的基本概念。\n熟悉花木兰双形态定位：\n轻剑：灵活、拉扯、叠印记、沉默、机动性强\n重剑：霸体、免伤、爆发、反打、吃关键控制\n2. 英雄机制预习（上课前先看懂）\n被动【长城巡守】：轻剑叠 5 层印记触发沉默 + 减速 + 额外伤害；重剑霸体 + 约 40%-50% 免伤。\n轻剑 1 技能：两段位移，命中可刷新，用于突进、拉扯、叠印记。\n轻剑 2 技能：扔短剑，可捡回减 CD，用于消耗、叠印记、封走位。\n重剑 1 技能：蓄力，伤害随蓄力提升，满蓄力击飞。\n重剑 2 技能：向前横扫，高额伤害 + 减速，团战核心输出。\n大招：切换形态，6 秒 CD，切换瞬间有伤害。\n3. 操作基础（建议提前练）\n熟练轮盘施法、头像锁定、补刀推塔键。\n能流畅完成：走 A、拉视野、取消技能后摇（基础）。\n有一定手速与反应：木兰属于高操作英雄，手速太慢会跟不上连招节奏。\n4. 心态与预期（很重要）\n木兰是上限极高、下限极低的英雄：短期靠细节，长期靠意识 + 肌肉记忆。', 'http://192.168.204.133:9000/ls-image/course-cover/2/1/21e17978f75ad12754ce012db5c94ccf.png', NULL, 1688.00, '2026-05-05 18:21:47', '2026-05-05 18:22:42', '2026-05-05 18:22:42', 713052171, 4, 1, 0);
INSERT INTO `course` VALUES ('2051612156222255105', '课程1', 1, 'Java', 'Java', 'http://192.168.204.133:9000/ls-image/course-cover/8/5/8500e58c2c040cd36a858c052a257bb4.jpg', NULL, 288.80, '2026-05-05 18:36:09', '2026-05-05 18:37:10', '2026-05-05 18:37:10', 1, 4, 2, 2);
INSERT INTO `course` VALUES ('2051675761173196801', 'Java从入门到起飞', 2, '《Java从入门到起飞》是一门专为编程零基础学习者打造的实战型Java入门课程，摒弃晦涩难懂的理论堆砌，以“夯实基础、聚焦实操、衔接实战”为核心，带领学员从Java基础语法逐步过渡到实战应用，实现从“编程小白”到“能独立开发简单项目”的跨越式提升，为后续进阶学习（如Java EE、Spring框架、大数据开发等）筑牢根基。\nJava作为近几十年来最流行的程序设计语言，凭借面向对象、跨平台、可移植、性能优异、用途广泛等特点，成为IT就业市场最急需的技术之一，其应用覆盖企业级系统、手机APP、桌面软件、大数据分析等多个领域，是程序设计必学的语言之一。本课程精准把握零基础学员的学习痛点，打破“理论与实操脱节”的传统教学模式，采用“知识点讲解+案例演示+即时练习+小项目落地”的教学节奏，让学员每学一个知识点，都能通过实操巩固掌握，逐步建立编程思维，提升动手能力。\n课程整体分为四大模块，循序渐进、层层递进，兼顾知识的系统性与实用性。第一模块为Java基础入门，带领学员认识Java语言的核心特性、发展历程及应用场景，掌握Java开发环境（JDK、JRE、JVM）的搭建与配置，理解“一次编译，到处运行”的跨平台原理，熟练运用Java基本语法（标识符、关键字、数据类型、运算符、流程控制语句等），完成简单的代码编写与运行，夯实编程基础。\n第二模块为面向对象核心，这是Java编程的核心思想，也是课程的重点内容。学员将深入学习面向对象的三大特性——封装、继承、多态，理解类与对象的概念及关系，掌握访问修饰符、方法重载与重写、构造方法等核心知识点，学会使用面向对象思想拆解问题、编写代码，培养模块化编程思维，为后续复杂项目开发奠定思想基础。\n第三模块为Java常用工具与核心技术，聚焦实际开发中高频使用的知识点，包括数组、字符串（String、StringBuilder、StringBuffer）、集合框架（List、Set、Map）、异常处理、输入输出流（I/O）等内容。通过案例讲解各类工具的使用场景与技巧，比如利用集合框架实现数据的存储与操作，利用异常处理机制规避程序错误，利用I/O流实现文件的读取与写入，让学员掌握实际开发中必备的核心技能，提升代码的健壮性与可维护性。\n第四模块为实战落地与能力提升，结合前面所学知识点，打造2-3个小型实战项目（如简易计算器、学生信息管理系统、图书管理系统），带领学员从需求分析、代码编写、调试优化到最终运行，完整经历项目开发的全流程。同时，讲解编程规范、代码调试技巧与问题排查方法，帮助学员养成良好的编程习惯，提升问题解决能力，真正实现“学完能用”，为后续就业或进阶学习做好准备。\n本课程适用于编程零基础、想从事Java开发相关工作的学员，也适用于需要补充Java基础的IT从业人员。课程内容通俗易懂，讲解细致，每节课配套课后练习与案例源码，学员可随时回顾复习、动手实操；同时，注重培养学员的编程思维与自主学习能力，不仅教会学员Java知识，更教会学员如何高效学习编程，助力学员快速入门、稳步提升，真正实现“从入门到起飞”的学习目标。', '本课程专为零基础学员设计，无需具备编程经验，仅需掌握以下基础能力，即可轻松入门：\n1.  计算机基础操作：能熟练使用Windows、Linux或Mac OS系统，掌握软件安装、文件夹管理、浏览器使用等基础操作，无需具备专业的计算机硬件或系统知识，日常能正常使用电脑即可。\n2.  基础逻辑思维：具备简单的逻辑分析与问题拆解能力，能理解“一步一步解决问题”的思路，类似解谜、做简单数学题的思维即可，无需具备专业的算法思维，后续课程会逐步培养编程逻辑。\n3.  基础英语认知：能识别简单的英文单词（如if、else、class等），无需精通英语，遇到不熟悉的单词可借助翻译工具，不影响课程学习，后续会逐步熟悉Java相关英文术语。\n4.  学习态度：具备耐心与毅力，愿意动手实操，编程学习需要反复练习、不断调试，敢于尝试、不怕犯错，主动完成课后练习与实战项目，才能快速掌握Java技能。\n补充说明：课程会详细讲解Java开发环境的搭建，无需提前安装相关软件；数学基础无需过高，掌握基本的加减乘除、简单代数概念即可，不影响基础阶段学习。', 'http://192.168.204.133:9000/ls-image/course-cover/0/f/0ff9a1194d0878be37fe22fe6c4d25ce.png', NULL, NULL, '2026-05-05 22:44:12', '2026-05-05 22:49:54', '2026-05-05 22:49:54', 1, 4, 1, 0);
INSERT INTO `course` VALUES ('2053222110125477889', '30天600+过英语四级', 13, '本课程面向全国高校大学生，以大学英语四、六级考试核心考点为导向，紧扣最新考试大纲，围绕听力、阅读、写作、翻译四大题型系统教学，兼顾应试技巧夯实与英语综合能力提升，助力学员高效备考、顺利通关，同时为后续考研英语、职场英语应用打下扎实基础。课程摒弃盲目刷题模式，采用 “考点精讲 + 方法拆解 + 真题实战 + 错题复盘” 的系统化教学模式，适配基础薄弱、备考时间紧张、想要冲刺高分等不同学习需求的学员。\n课程内容分层设计，贴合四六级考试命题规律。听力部分重点讲解短对话、长对话、短文理解、新闻听力及讲座讲话的解题逻辑，梳理高频场景词汇、语音语调、同义替换、关键词定位等核心技巧，解决听不清、抓不住重点、反应慢等常见问题，通过精听、泛听结合训练，提升听力敏感度与答题速度。阅读模块涵盖词汇理解、长篇阅读、仔细阅读三大题型，精讲四六级高频词汇、核心语法、长难句拆解方法，传授快速定位、排除干扰项、逻辑推理、同义匹配等应试技巧，针对性攻克生词多、阅读慢、正确率低的难点，兼顾做题效率与准确率。\n写作部分围绕议论文、应用文、图表作文等常考题型，梳理万能框架、高级句型、逻辑连接词与话题素材，从审题立意、结构搭建、句式优化、语法纠错、卷面规范全流程指导，规避中式英语、语法错误、逻辑混乱等问题，实现从基础句式到高分表达的进阶。翻译聚焦中国文化、历史传统、社会发展、经济民生等高频主题，积累固定词汇、专有名词、句式表达，讲解汉译英语序调整、时态语态、被动句式、无主句翻译技巧，训练语句通顺度与词汇丰富度，减少直译生硬、语法失误等失分点。\n课程配套历年真题精讲、专项刷题训练、模考测评、错题解析，老师逐题拆解命题思路，总结高频考点与易错陷阱，同时梳理考试时间分配、答题顺序、蒙题技巧等实战策略，帮助学员熟悉考试节奏，合理分配做题时间。教学上兼顾基础巩固与拔高提分，零基础学员可稳步补短板，有基础学员可强化薄弱题型、冲刺高分。课程全程注重实用性，不仅服务四六级考试，更侧重培养英语听说读写综合能力，助力学员提升大学英语水平，适配毕业、保研、求职、留学等未来发展需求，以科学备考方式，实现高效提分、轻松过级。', '学习本四六级课程，需具备基础英语学习储备，熟练掌握高中阶段核心词汇与基础语法。词汇方面，需认识 2000–2500 个常用基础词汇，掌握日常高频单词的词性、词义与简单搭配，能够读懂简单英文短句，具备基础词汇积累，便于快速衔接四六级高频词学习。语法层面，需熟练掌握时态、主谓一致、从句、非谓语动词、被动语态、简单倒装等基础语法知识，能分析简单句子结构，读懂基础长句，为长难句拆解、翻译写作打下语法根基。\n同时需具备基础的英语阅读与听力能力，可听懂慢速简单日常英语对话，读懂简易英文短文，适应课程听力训练节奏；具备基本英文书写能力，可写出语法正确的简单句子。此外，需具备自主学习意识，能够按时完成词汇背诵、刷题练习、复盘总结，拥有一定备考耐心，愿意坚持积累单词、复盘错题。无需掌握高阶英语知识，只要夯实高中英语基础，保持稳定学习习惯，即可跟上课程节奏，稳步提升应试能力。', 'http://192.168.204.133:9000/ls-image/course-cover/5/b/5b0e7cbe7a287e72493caf534a29f167.png', NULL, 155.00, '2026-05-10 05:13:03', '2026-05-10 05:14:33', '2026-05-10 05:14:33', 1, 4, 1, 1);
INSERT INTO `course` VALUES ('2053531267319758849', '从小白到大神成为消息队列高手', 7, '本课程聚焦主流消息中间件 RabbitMQ，从基础理论到企业级实战落地，兼顾原理理解、代码实操与生产环境调优，帮助学习者快速掌握 RabbitMQ 核心能力，能够独立完成消息队列架构设计、功能开发、问题排查，适配微服务、分布式系统、异步解耦、削峰填谷等主流业务场景，适合后端开发、架构学习、求职进阶的技术人群。\n课程开篇先讲解消息队列的核心价值，对比 RabbitMQ、RocketMQ、Kafka 的适用场景，明确 RabbitMQ 在可靠性、灵活性、易用性上的优势，尤其适合电商订单、短信通知、日志异步处理、分布式事务、延时任务等业务。接着深入 RabbitMQ 底层架构，讲解 Broker、虚拟主机、交换机、队列、绑定、生产者、消费者等核心组件，剖析 AMQP 协议核心规范，让学习者理解消息从发送、路由、存储到消费的完整流程，搞懂交换机 4 种核心类型：直连交换机、扇形交换机、主题交换机、头部交换机的路由规则，掌握不同场景下的交换机选型。\n实操环节覆盖 RabbitMQ 环境搭建，包含 Windows、Linux 单机部署、Docker 快速部署、集群高可用搭建，解决生产环境部署难题。课程重点讲解基础消息模式，简单队列、工作队列、发布订阅、路由模式、主题模式的代码实现，使用 Java SpringBoot 整合 RabbitMQ，掌握生产者发送消息、消费者监听消费、消息持久化、ACK 确认机制、手动签收、自动签收，解决消息丢失、重复消费、消息积压三大核心痛点。同时讲解死信队列、延时队列、优先级队列、惰性队列等高级特性，实现消息重试、失败消息归档、定时任务、消息过期处理等企业级功能。\n进阶部分围绕分布式场景展开，讲解消息可靠性保障方案：生产者确认机制、交换机持久化、队列持久化、消息持久化、消费者手动 ACK；解决重复消费问题，基于幂等性设计、唯一消息 ID 实现；应对消息积压，优化消费者数量、批量消费、惰性队列、清理无效消息；同时讲解 RabbitMQ 集群模式，普通集群、镜像集群、仲裁队列，保证高可用与数据安全。最后结合真实项目案例，模拟电商订单异步通知、秒杀系统削峰、分布式事务最终一致性、日志异步处理等场景，完整实现业务开发、异常测试、性能调优，将理论落地到实际项目中。\n课程全程理论结合实操，代码规范严谨，配套实战案例与常见问题排查手册，避开开发中常见的坑，帮助学习者从入门到精通，不仅会用 RabbitMQ，更懂原理、会架构、能排错，具备企业级消息中间件的开发与运维能力，助力提升分布式系统开发能力，适配后端开发岗位核心技术需求。', '学习本课程前，需具备基础计算机网络知识，理解 TCP/IP 协议、Socket 通信、端口、IP 地址等概念，了解网络通信基本原理，能够理解 RabbitMQ 基于 AMQP 协议的通信逻辑。熟练掌握 Java 基础语法，熟悉 Spring、SpringBoot 框架开发，能够编写接口、配置依赖、实现简单业务逻辑，本课程以 SpringBoot 整合 RabbitMQ 为主，需掌握依赖注入、配置文件、注解开发等基础操作。\n了解数据库基础，熟悉 MySQL 基本使用，理解事务、幂等性等概念，便于掌握消息队列与数据库结合的分布式事务场景。具备 Linux 基础操作能力，会使用常用命令，能够部署服务、配置环境变量、查看日志，便于搭建 RabbitMQ 服务器与集群。\n同时需理解分布式系统基本概念，知晓异步通信、解耦、削峰、最终一致性等思想，了解微服务架构基础，明白消息队列在分布式项目中的定位。无需深厚架构功底，但需具备基础编程思维，能够调试代码、排查简单报错，具备独立实操能力，即可快速跟上课程节奏，高效掌握 RabbitMQ 实战技能。', 'http://192.168.204.133:9000/ls-image/course-cover/0/6/06ae4c9b2e92fe89640fbb231258a517.png', NULL, 123.00, '2026-05-11 01:39:49', '2026-05-11 01:43:02', '2026-05-11 01:43:02', 1, 1, 0, 0);
INSERT INTO `course` VALUES ('2054020967172202498', '下一站，珠江新城', 7, '广州（广东省省会）\n简称穗，别称羊城、花城，是国家中心城市、超大城市、粤港澳大湾区核心引擎，GaWC 评级为世界一线城市（Alpha 级）。\n一、地理与气候\n位置：广东省中南部、珠江三角洲北缘，濒临南海，毗邻港澳，是中国 “南大门”广州市人民政府。\n面积：约7434.4 平方公里；常住人口约1897.8 万（2024 年末）。\n气候：亚热带季风气候，夏长冬短、温暖湿润、四季常青广州市人民政府。\n二、历史与文化\n建城：公元前 214 年（秦）设南海郡，史称 “任嚣城”，2200 余年建城史。\n地位：海上丝绸之路发祥地、岭南文化中心、近现代革命策源地、改革开放前沿广州市人民政府。\n名片：广交会（中国第一展）、粤菜、早茶、骑楼、广绣、粤剧。\n三、经济与交通\n经济：2024 年 GDP 约3.1 万亿元（全国第四），人均 GDP 约 16.3 万元；汽车制造、超高清显示、生物医药、商贸会展为支柱产业。\n交通：\n航空：白云机场旅客吞吐量连续四年全国第一。\n铁路：广州南站客流量全国第一。\n港口：广州港全球第五，通达 400 + 港口。\n四、城市地标与名片\n现代：广州塔（小蛮腰）、珠江新城 CBD、广州大剧院、长隆旅游度假区。\n古韵：北京路、上下九、沙面岛、恩宁路骑楼、陈家祠。\n荣誉：千年商都、美食之都、花城、国际综合交通枢纽。', '无需任何预备知识', 'http://192.168.204.133:9000/ls-image/course-cover/5/4/540cec0fc10a9c885ebb6c2e06720d64.jpg', NULL, 12.80, '2026-05-12 10:08:10', '2026-05-12 10:08:55', '2026-05-12 10:08:55', 1, 4, 2, 0);
INSERT INTO `course` VALUES ('2054105809918414850', '课程2', 13, '课程概述', '预备知识', 'http://192.168.204.133:9000/ls-image/course-cover/e/5/e5e4dd5e74f75c203bb91eb937c4a08d.png', NULL, NULL, '2026-05-12 15:45:44', '2026-05-12 15:46:03', '2026-05-12 15:46:03', 1, 4, 1, 0);
INSERT INTO `course` VALUES ('2054362543941496833', 'SpringbOOT', 6, '本课程聚焦SpringBoot核心技术与实战应用，以“约定优于配置”的设计理念为核心，兼顾基础入门与实战落地，帮助学员快速掌握SpringBoot的开发技巧、核心原理及企业级应用部署方法，摆脱传统Spring框架繁琐的配置困扰，提升Java后端开发效率，适配当下企业对SpringBoot技术人才的核心需求。课程总时长贴合高效学习节奏，内容精炼不冗余，全程以“理论+案例+实操”结合的方式，让学员从零基础入门，逐步具备独立开发SpringBoot应用及整合主流技术栈的能力，适配新手入门、进阶提升等不同学习需求。\n课程开篇从SpringBoot的核心定位入手，讲解其起源、设计理念及与传统Spring框架的区别，让学员理解SpringBoot“开箱即用、简化配置”的核心优势，明确其在Java后端开发、微服务架构中的核心作用——作为Spring Cloud微服务架构的基础，SpringBoot已成为当前Java后端开发中最主流的技术栈之一，广泛应用于企业级Web应用、微服务集群等场景。随后搭建基础开发环境，详解JDK、IDEA、Maven的配置方法，带领学员完成第一个SpringBoot项目（HelloWorld），快速上手项目创建、启动及访问流程，建立学习信心。\n核心技术模块围绕SpringBoot核心特性展开，逐一拆解自动配置、Starter依赖体系、嵌入式服务器、统一配置管理四大核心功能。自动配置模块详解@SpringBootApplication注解的底层原理，包括@Configuration、@EnableAutoConfiguration、@ComponentScan的协同作用，以及自动配置的触发机制与自定义配置方法，帮助学员理解“按需配置”的实现逻辑；Starter依赖体系模块讲解其本质的依赖集合特性，通过spring-boot-starter-web、spring-boot-starter-data-jpa等常用示例，让学员掌握一键集成各类技术的方法，避免依赖版本冲突；嵌入式服务器模块介绍Tomcat、Jetty、Undertow三种内置服务器的使用与切换，详解JAR包打包与运行方法；统一配置管理模块覆盖application.properties/yml两种配置文件的使用，以及多环境配置、配置注入、外部配置读取等实用技巧，适配企业开发中的多环境部署需求。\n实战应用模块是课程重点，结合企业真实开发场景，讲解SpringBoot与主流技术的整合实战。重点覆盖SpringBoot与MyBatis/MyBatis-Plus的整合，实现数据库CRUD操作、分页、动态SQL等核心功能；与Spring MVC整合，开发RESTful接口，处理请求参数、响应数据，实现前后端数据交互；与Redis整合，实现缓存功能，优化系统性能；集成Actuator监控组件，讲解健康检查、性能指标监控等运维常用功能，助力学员掌握企业级应用的监控与排查技巧。同时融入异常处理、拦截器、全局配置等实用技巧，完善项目开发能力，让学员能够独立开发一个完整的SpringBootWeb应用。\n课程最后讲解SpringBoot项目的部署与运维，包括Linux系统部署、容器化部署的基础方法，以及项目上线后的常见问题排查技巧，衔接企业实际运维场景。同时补充SpringBoot进阶知识，如自定义自动配置、与Spring Cloud组件的基础衔接，为学员后续学习微服务、分布式开发奠定基础。\n本课程适配Java基础扎实、希望快速掌握SpringBoot技术的学员，无论是零基础入门的新手，还是有Spring基础、希望提升开发效率的开发者，都能通过课程实现能力提升。课程结束后，学员可独立完成SpringBoot项目的搭建、开发、配置与部署，具备企业级SpringBoot应用开发的核心能力，轻松应对企业面试与日常开发需求。\n\n', '学习本SpringBoot课程，需具备以下基础预备知识，确保高效理解课程内容，顺利完成实操练习：\n1.  Java基础：熟练掌握Java 8及以上版本的核心语法，包括类、对象、继承、多态、接口等面向对象特性，了解Lambda表达式、注解、反射等常用特性，这是SpringBoot注解驱动开发的基础；\n2.  Maven基础：掌握Maven的基本使用，包括依赖配置、仓库设置、打包命令等，能够通过pom.xml文件管理项目依赖，理解依赖传递、依赖排除等核心概念；\n3.  Spring核心基础：了解Spring框架的核心思想，掌握IOC（控制反转）、DI（依赖注入）的基本概念，熟悉@Autowired等常用注解的使用，理解Spring容器管理Bean的基本逻辑；\n4.  数据库基础：掌握MySQL等关系型数据库的基本操作，能够编写简单的CRUD SQL语句，理解数据库连接的基本原理；\n5.  Web基础：了解HTTP协议的基本概念，熟悉GET、POST等请求方式，了解Servlet、Spring MVC的基础流程，有助于理解SpringBoot Web开发的底层逻辑。\n具备以上基础，可快速跟上', 'http://192.168.204.133:9000/ls-image/course-cover/f/3/f3700da3d77d11ccf1c0df3ddbedd6a3.png', NULL, 18.80, '2026-05-13 08:45:50', '2026-05-13 08:46:13', '2026-05-13 08:46:13', 1, 4, 0, 0);

-- ----------------------------
-- Table structure for course_chapter
-- ----------------------------
DROP TABLE IF EXISTS `course_chapter`;
CREATE TABLE `course_chapter`  (
  `id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '主键id',
  `title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '章名称',
  `course_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '所属课程id',
  `sort` smallint UNSIGNED NOT NULL COMMENT '排序号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '课程章表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of course_chapter
-- ----------------------------
INSERT INTO `course_chapter` VALUES ('2051599541500653569', '木叶村', '2051599541429350402', 1);
INSERT INTO `course_chapter` VALUES ('2051601062401421315', '魔童降世', '2051601062401421314', 1);
INSERT INTO `course_chapter` VALUES ('2051608515578966018', '入门', '2051608515511857154', 1);
INSERT INTO `course_chapter` VALUES ('2051612156226449409', '第一章', '2051612156222255105', 1);
INSERT INTO `course_chapter` VALUES ('2051612156226449411', '第二章', '2051612156222255105', 2);
INSERT INTO `course_chapter` VALUES ('2051675761236111361', '开发环境', '2051675761173196801', 1);
INSERT INTO `course_chapter` VALUES ('2051675761236111363', '第一段程序', '2051675761173196801', 2);
INSERT INTO `course_chapter` VALUES ('2053222110180003842', 'Hello', '2053222110125477889', 1);
INSERT INTO `course_chapter` VALUES ('2053531267399450626', '什么是消息队列', '2053531267319758849', 1);
INSERT INTO `course_chapter` VALUES ('2054020967214145537', '靓仔', '2054020967172202498', 1);
INSERT INTO `course_chapter` VALUES ('2054105809947774977', '第1章', '2054105809918414850', 1);
INSERT INTO `course_chapter` VALUES ('2054362543970856962', '第1章', '2054362543941496833', 1);

-- ----------------------------
-- Table structure for course_remark
-- ----------------------------
DROP TABLE IF EXISTS `course_remark`;
CREATE TABLE `course_remark`  (
  `id` char(19) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '评论id',
  `course_id` char(19) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '评论的课程id',
  `user_id` varchar(19) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '评论者id',
  `root_comment_id` char(19) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '根评论id，如果是一级评论，则为0，如果是二级及以后评论，则为一级评论的id',
  `reply_to_comment_id` char(19) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '0' COMMENT '被回复的评论id,如果是一级评论，则为0',
  `reply_to_user_id` char(19) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '被回复的用户id,如果是一级评论，则为null',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '回复的内容',
  `files` json NULL COMMENT '回复时上传的文件，如图片等',
  `comment_time` timestamp NOT NULL COMMENT '评论时间',
  `count` int UNSIGNED NULL DEFAULT 0 COMMENT '一级评论下二级评论的数量，当前评论是二级及以后评论时，此值为0',
  `star` decimal(2, 1) NOT NULL COMMENT '星级',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `courseId_commentId_commentTime_ids`(`course_id` ASC, `id` ASC, `comment_time` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '课程评论表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of course_remark
-- ----------------------------
INSERT INTO `course_remark` VALUES ('2051684543013974017', '2051612156222255105', '1941856562821734401', '0', '0', NULL, '课程真的很棒！😀', '[{\"url\": \"http://192.168.204.133:9000/ls-image/course-remark/3/c/3cdaf837bbeb177ad4cf6e2ff687cee3.jpg\"}]', '2026-05-05 23:24:48', 1, 4.5);
INSERT INTO `course_remark` VALUES ('2051684629949313026', '2051612156222255105', '1964698593604427777', '2051684543013974017', '2051684543013974017', '1941856562821734401', '你说的对！', NULL, '2026-05-05 23:25:09', 0, 3.5);
INSERT INTO `course_remark` VALUES ('2053214593748160513', '2051601062401421314', '1941856562821734401', '0', '0', NULL, '学习给我学好了呀！', NULL, '2026-05-10 04:44:41', 0, 5.0);
INSERT INTO `course_remark` VALUES ('2054106576528134146', '2053222110125477889', '1941856562821734401', '0', '0', NULL, 'nih', '[{\"url\": \"http://192.168.204.133:9000/ls-image/course-remark/0/1/01bd21699b03e8cc242e24463ea613bf.png\"}]', '2026-05-12 15:49:06', 0, 4.0);

-- ----------------------------
-- Table structure for course_section
-- ----------------------------
DROP TABLE IF EXISTS `course_section`;
CREATE TABLE `course_section`  (
  `id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '主键id',
  `title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '节名称',
  `chapter_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '关联章id',
  `sort` smallint UNSIGNED NOT NULL COMMENT '排序号',
  `video_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '视频资源id',
  `video_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '视频文件名称',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '课程节表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of course_section
-- ----------------------------
INSERT INTO `course_section` VALUES ('2051599541504847874', '千手一族', '2051599541500653569', 1, '2ba7a5d0ea77f2ea8f9b02bda4fefed3', '黑死牟vs扉间.mp4');
INSERT INTO `course_section` VALUES ('2051601062468530178', '你们干嘛呢', '2051601062401421315', 2, '76309c240324cdb513fcb360c87190bc', '你们干嘛呢.mp4');
INSERT INTO `course_section` VALUES ('2051601062468530179', '百事可乐', '2051601062401421315', 1, '8f8980655d334fcea7f045c6372d7aa1', '你喝过百事可乐吗.mp4');
INSERT INTO `course_section` VALUES ('2051608515578966019', '二一闪', '2051608515578966018', 1, '7bb6e94145711d797d11fe70f20eff7f', '二一闪.mp4');
INSERT INTO `course_section` VALUES ('2051608515578966020', '如何打出光速沉默', '2051608515578966018', 2, '8e079002c7b79ba9086dadbb53ead724', '如何快速打出沉默.mp4');
INSERT INTO `course_section` VALUES ('2051612156226449410', '第一章第一节', '2051612156226449409', 1, '2514aef4a9798e5638e336c591142b96', '抖音202655-764614.mp4');
INSERT INTO `course_section` VALUES ('2051612156226449412', '第二章第一节', '2051612156226449411', 1, '2514aef4a9798e5638e336c591142b96', '抖音202655-764614.mp4');
INSERT INTO `course_section` VALUES ('2051675761236111362', '安装JDK', '2051675761236111361', 1, 'df932bef4c636203637e8fe4122b13dd', '安装JDK.mp4');
INSERT INTO `course_section` VALUES ('2051675761303220226', 'Hello World', '2051675761236111363', 1, '0bdfbbaabda87e8ceb8a8505af7281e3', 'HelloWorld.mp4');
INSERT INTO `course_section` VALUES ('2053222110205169665', 'World', '2053222110180003842', 1, '2514aef4a9798e5638e336c591142b96', '抖音202655-764614.mp4');
INSERT INTO `course_section` VALUES ('2053531267399450627', 'RabbitMQ、RocketMQ、Kafka', '2053531267399450626', 1, '2514aef4a9798e5638e336c591142b96', '抖音202655-764614.mp4');
INSERT INTO `course_section` VALUES ('2054020967230922753', '我是广州队长', '2054020967214145537', 1, '96bf32b660e406122a3fa8a7c18569fc', '广州队长.mp4');
INSERT INTO `course_section` VALUES ('2054105810010689538', '第1节', '2054105809947774977', 1, '7ceb7f510e37bffe194003c88a8d86d6', 'donk.mp4');
INSERT INTO `course_section` VALUES ('2054362544021188610', '第1节', '2054362543970856962', 1, 'c8e391bdb65f7ae0c2b4111d7bd1aaca', 'SpringBoot自动装配.mp4');

-- ----------------------------
-- Table structure for local_message
-- ----------------------------
DROP TABLE IF EXISTS `local_message`;
CREATE TABLE `local_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `message_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '全局唯一消息ID',
  `business_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '业务唯一标识',
  `business_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '业务类型',
  `message_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '消息内容（JSON格式）',
  `message_status` tinyint NOT NULL DEFAULT 0 COMMENT '消息状态：0-待消费，1-已消费，2-执行失败',
  `retry_count` int NULL DEFAULT 0 COMMENT '重试次数',
  `next_retry_time` datetime NULL DEFAULT NULL COMMENT '下次重试时间',
  `exchange` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '目标交换机',
  `message_key` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '消息路由键',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `last_send_time` datetime NULL DEFAULT NULL COMMENT '最后发送时间',
  `error_message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '错误信息',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `message_id`(`message_id` ASC) USING BTREE,
  INDEX `idx_status_retry`(`message_status` ASC, `next_retry_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2054362849815310338 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '本地消息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of local_message
-- ----------------------------
INSERT INTO `local_message` VALUES (2054022641739685889, '671bbbe1291d4333bc4ee746b42792b5', '2054020967172202498', 'course.publish', '2054020967172202498', 1, 0, NULL, 'publish.fanout', NULL, '2026-05-12 10:15:34', '2026-05-12 10:15:34', '2026-05-12 10:15:34', NULL);
INSERT INTO `local_message` VALUES (2054106163334664193, '536330e1a66946de9269f108eed12979', '2054105809918414850', 'course.publish', '2054105809918414850', 1, 0, NULL, 'publish.fanout', NULL, '2026-05-12 15:47:27', '2026-05-12 15:47:27', '2026-05-12 15:47:27', NULL);
INSERT INTO `local_message` VALUES (2054362849815310337, 'd6c9ee4847ed4570aaaeea13aa9532fb', '2054362543941496833', 'course.publish', '2054362543941496833', 1, 0, NULL, 'publish.fanout', NULL, '2026-05-13 08:47:26', '2026-05-13 08:47:26', '2026-05-13 08:47:26', NULL);

-- ----------------------------
-- Table structure for sub_category
-- ----------------------------
DROP TABLE IF EXISTS `sub_category`;
CREATE TABLE `sub_category`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `name` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '子分类名称',
  `category_id` int NOT NULL COMMENT '主分类id',
  `status` tinyint UNSIGNED NOT NULL DEFAULT 1 COMMENT '是否禁用 0 禁用 1 启用',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 21 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '课程子分类' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sub_category
-- ----------------------------
INSERT INTO `sub_category` VALUES (1, '网络安全与技术', 1514246149, 1);
INSERT INTO `sub_category` VALUES (2, 'Python', 1514246149, 1);
INSERT INTO `sub_category` VALUES (4, 'C++', 1514246149, 1);
INSERT INTO `sub_category` VALUES (5, 'go', 1514246149, 1);
INSERT INTO `sub_category` VALUES (6, '数据库', 1514246149, 1);
INSERT INTO `sub_category` VALUES (7, '软件工程', 1514246149, 1);
INSERT INTO `sub_category` VALUES (8, '大数据与人工智能', 1514246149, 1);
INSERT INTO `sub_category` VALUES (9, '程序设计与开发', 1514246149, 1);
INSERT INTO `sub_category` VALUES (10, '计算机基础与应用', 1514246149, 1);
INSERT INTO `sub_category` VALUES (13, '英语四级', 1514246151, 1);
INSERT INTO `sub_category` VALUES (14, '英语六级', 1514246151, 1);
INSERT INTO `sub_category` VALUES (15, '蓝桥杯', 1514246156, 1);
INSERT INTO `sub_category` VALUES (16, 'ACM', 1514246156, 1);
INSERT INTO `sub_category` VALUES (17, '挑战者杯', 1514246156, 1);
INSERT INTO `sub_category` VALUES (18, '程序设计大赛', 1514246156, 1);
INSERT INTO `sub_category` VALUES (19, '猴博士高数', 1514246157, 1);
INSERT INTO `sub_category` VALUES (20, '王者荣耀', 1514246161, 1);

SET FOREIGN_KEY_CHECKS = 1;
