/*
 Navicat Premium Dump SQL

 Source Server         : 虚拟机VM02MySQL
 Source Server Type    : MySQL
 Source Server Version : 80031 (8.0.31)
 Source Host           : 192.168.204.133:3306
 Source Schema         : ls_user

 Target Server Type    : MySQL
 Target Server Version : 80031 (8.0.31)
 File Encoding         : 65001

 Date: 16/05/2026 15:55:12
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for admin
-- ----------------------------
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '管理员名字',
  `account` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '账号',
  `password` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码',
  `qq_email` varchar(23) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'QQ邮箱',
  `phone` char(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '电话',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '管理员表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of admin
-- ----------------------------
INSERT INTO `admin` VALUES (1, '彭文宇', 'adminpwy123456', '$2a$10$SrrOzLh4SVJUjE.MUlbS4OVe8TB0uswB1RHwONA0zr1jto6Mea2JC', '1716536037@qq.com', '18508459785');

-- ----------------------------
-- Table structure for student
-- ----------------------------
DROP TABLE IF EXISTS `student`;
CREATE TABLE `student`  (
  `id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '主键id',
  `nickname` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '昵称',
  `phone` char(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '手机号,也是登录账号',
  `password` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码',
  `qq_email` varchar(21) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'qq邮箱',
  `openid` char(28) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '绑定的微信唯一标识',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '头像url',
  `gender` tinyint UNSIGNED NOT NULL COMMENT '性别 0 男 1 女',
  `introduction` varchar(80) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '个人简介',
  `register_time` timestamp NOT NULL COMMENT '注册时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `phone`(`phone` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '学生表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of student
-- ----------------------------
INSERT INTO `student` VALUES ('1941856562821734401', 'PWY', '18508459785', '$2a$10$fgxNnuj3T7IYHtNz.Om3Z.L8IAYcdbeJG6vazXjgFvRA/UXV1h8HK', '1716536037@qq.com', 'o-Hg7vmnihVe9xI8o8dzfxkHZcVc', 'https://thirdwx.qlogo.cn/mmopen/vi_32/icPibHd26exFw7ticX0y9PWTLnbPKstQN8TAIGicnDstaxAQDV0l7FzWk0wBPev7UibdPAIfWTatdcHaCcaNEM324NQ/132', 0, 'java也是瓦学弟。', '2025-11-08 00:40:31');
INSERT INTO `student` VALUES ('1964698593604427777', '云牧群青', '18974713772', '$2a$10$I/I9MgDGgJ/r9.GkU438Ce/iJocO5Tux8nX0KH4lq/dXSvT.PHdQa', 'zw3025027301@qq.com', 'o-Hg7viOjyjNIUKy1oUwoYhw6rvY', 'https://thirdwx.qlogo.cn/mmopen/vi_32/PiajxSqBRaEKpQEJeXoQ0nicYYMyAicR4bGniaLxuqtL6AactiaxZNHltiaHcKkziauJ9TgLPicckdXY6tKElwIK81HlSJ2Tqo7wAzSDhL9v1t9ATibtS1I6ibuGVx9w/132', 0, NULL, '2025-11-08 00:40:34');
INSERT INTO `student` VALUES ('1964710015008890881', '学成寰宇用户82c29n', '13787005359', '$2a$10$Pria/EHKW/KL.WEjgUk8J.0E5c00bK86oZvdZ/a4/yIfE8Pd/UTsu', '2633271688@qq.com', NULL, 'http://192.168.204.133:9000/ls-image/student-avatar/8/5/8500e58c2c040cd36a858c052a257bb4.jpg', 0, '我是一只鱼。', '2025-11-08 00:40:36');
INSERT INTO `student` VALUES ('1964721273892364289', '狗鹏', '18574655168', '$2a$10$J0yvGlSCOMw9Sc3LdQuS8uMwXSZAj5lHVAIQJ.9N3v0Ik13thWVh6', '3092846915@qq.com', NULL, 'http://192.168.204.133:9000/ls-image/student-avatar/d/7/d7b50d2a13be98780fcf64e28edf2823.jpg', 0, '啊撒大声地山沟沟刷到过是地方的的6r8sdfd是阿荣旗额啊', '2025-11-08 00:40:38');
INSERT INTO `student` VALUES ('2049511723165024258', '柳叶刀', '13755088660', '$2a$10$f1ZPjVw/tIIADAqWcI9Qn.eIfm91cOW2OyEWRDGpK9NZXwS2aBFUe', '23147369@qq.com', NULL, 'http://192.168.204.133:9000/ls-image/teacher-avatar/5/b/5b1cd3e0734a72b5d33c67516e3f85fa.png', 0, '你好，我是柳叶刀 。', '2026-04-29 23:30:48');
INSERT INTO `student` VALUES ('2049512222786322434', '高启强', '13564606379', '$2a$10$LEcHYVWDOoe/Pa1uYhyoDeT3pCydhH3Kcgm7PdWfCGycQNOejISwu', '3332525002@qq.com', NULL, 'http://192.168.204.133:9000/ls-image/teacher-avatar/d/6/d62d79efdac40b4117e1ecb972de90ee.png', 0, '老莫，我想吃鱼了。', '2026-04-29 23:32:47');

-- ----------------------------
-- Table structure for sys_permission
-- ----------------------------
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '权限id',
  `name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '权限名称',
  `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '权限code',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 41 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统权限表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_permission
-- ----------------------------
INSERT INTO `sys_permission` VALUES (1, '根据名字搜索教师', 'teacher:searchByName');
INSERT INTO `sys_permission` VALUES (2, '分页查询教师', 'teacher:list');
INSERT INTO `sys_permission` VALUES (3, '修改教师信息', 'teacher:info:update');
INSERT INTO `sys_permission` VALUES (4, '添加教师', 'teacher:add');
INSERT INTO `sys_permission` VALUES (5, '修改学生信息', 'student:info:update');
INSERT INTO `sys_permission` VALUES (6, '修改学生头像', 'student:avatar:update');
INSERT INTO `sys_permission` VALUES (7, '修改学生密码', 'student:password:update');
INSERT INTO `sys_permission` VALUES (8, '获取学生信息', 'student:info');
INSERT INTO `sys_permission` VALUES (9, '将课程信息保存至草稿', 'course:saveToDraft');
INSERT INTO `sys_permission` VALUES (10, '分页获取草稿数据', 'course:draft:list');
INSERT INTO `sys_permission` VALUES (11, '修改课程草稿', 'course:draft:update');
INSERT INTO `sys_permission` VALUES (12, '删除草稿', 'course:draft:del');
INSERT INTO `sys_permission` VALUES (13, '将课程转为草稿', 'course:toDraft');
INSERT INTO `sys_permission` VALUES (14, '将课程提交审核', 'course:submitReview');
INSERT INTO `sys_permission` VALUES (15, '课程审核不通过', 'course:review:unpass');
INSERT INTO `sys_permission` VALUES (16, '课程审核通过', 'course:review:pass');
INSERT INTO `sys_permission` VALUES (17, '发布课程', 'course:publish');
INSERT INTO `sys_permission` VALUES (18, '下架课程', 'course:stopSale');
INSERT INTO `sys_permission` VALUES (19, '获取主分类', 'category:list');
INSERT INTO `sys_permission` VALUES (20, '添加主分类', 'category:add');
INSERT INTO `sys_permission` VALUES (21, '删除主分类', 'category:del');
INSERT INTO `sys_permission` VALUES (22, '修改主分类', 'category:update');
INSERT INTO `sys_permission` VALUES (23, '添加次分类', 'subcategory:add');
INSERT INTO `sys_permission` VALUES (24, '删除次分类', 'subcategory:del');
INSERT INTO `sys_permission` VALUES (25, '修改次分类', 'subcategory:update');
INSERT INTO `sys_permission` VALUES (26, '上传媒体资源分块', 'media:chunk:upload');
INSERT INTO `sys_permission` VALUES (27, '合并媒体资源', 'media:merge');
INSERT INTO `sys_permission` VALUES (28, '获取媒体集合', 'media:list');
INSERT INTO `sys_permission` VALUES (29, '创建订单', 'order:create');
INSERT INTO `sys_permission` VALUES (30, '逻辑删除订单', 'order:del');
INSERT INTO `sys_permission` VALUES (31, '取消订单', 'order:cancel');
INSERT INTO `sys_permission` VALUES (32, '申请订单退款', 'order:refund');
INSERT INTO `sys_permission` VALUES (33, '免费课程入库', 'course:toWarehouse');
INSERT INTO `sys_permission` VALUES (34, '获取我的课程', 'myCourse:list');
INSERT INTO `sys_permission` VALUES (35, '上传文件至向量数据库', 'vectorStore:file:add');
INSERT INTO `sys_permission` VALUES (36, '查询已上传的向量文件', 'vectorStore:file:list');
INSERT INTO `sys_permission` VALUES (37, '批量删除向量文件', 'vectorStore:file:del');
INSERT INTO `sys_permission` VALUES (38, '添加考试题目', 'exam:question:add');
INSERT INTO `sys_permission` VALUES (39, '分页查询题库', 'exam:question:query');
INSERT INTO `sys_permission` VALUES (40, '批量删除题目', 'exam:question:batdel');

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '角色id',
  `role` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色code',
  `role_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色名称',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统角色表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, 'admin', '管理员');
INSERT INTO `sys_role` VALUES (2, 'teacher', '教师');
INSERT INTO `sys_role` VALUES (3, 'student', '学生');

-- ----------------------------
-- Table structure for sys_role_permission
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `role_id` int NOT NULL COMMENT '角色id',
  `permission_id` int NOT NULL COMMENT '权限id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 44 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统角色-权限表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role_permission
-- ----------------------------
INSERT INTO `sys_role_permission` VALUES (1, 1, 1);
INSERT INTO `sys_role_permission` VALUES (2, 1, 2);
INSERT INTO `sys_role_permission` VALUES (3, 1, 3);
INSERT INTO `sys_role_permission` VALUES (4, 1, 4);
INSERT INTO `sys_role_permission` VALUES (5, 3, 5);
INSERT INTO `sys_role_permission` VALUES (6, 3, 6);
INSERT INTO `sys_role_permission` VALUES (7, 3, 7);
INSERT INTO `sys_role_permission` VALUES (8, 3, 8);
INSERT INTO `sys_role_permission` VALUES (9, 2, 9);
INSERT INTO `sys_role_permission` VALUES (10, 2, 10);
INSERT INTO `sys_role_permission` VALUES (11, 2, 11);
INSERT INTO `sys_role_permission` VALUES (12, 2, 12);
INSERT INTO `sys_role_permission` VALUES (13, 2, 13);
INSERT INTO `sys_role_permission` VALUES (14, 2, 14);
INSERT INTO `sys_role_permission` VALUES (15, 1, 15);
INSERT INTO `sys_role_permission` VALUES (16, 1, 16);
INSERT INTO `sys_role_permission` VALUES (17, 2, 17);
INSERT INTO `sys_role_permission` VALUES (18, 2, 18);
INSERT INTO `sys_role_permission` VALUES (19, 1, 18);
INSERT INTO `sys_role_permission` VALUES (20, 1, 19);
INSERT INTO `sys_role_permission` VALUES (21, 1, 20);
INSERT INTO `sys_role_permission` VALUES (22, 1, 21);
INSERT INTO `sys_role_permission` VALUES (23, 1, 22);
INSERT INTO `sys_role_permission` VALUES (24, 1, 23);
INSERT INTO `sys_role_permission` VALUES (25, 1, 24);
INSERT INTO `sys_role_permission` VALUES (26, 1, 25);
INSERT INTO `sys_role_permission` VALUES (27, 2, 26);
INSERT INTO `sys_role_permission` VALUES (28, 2, 27);
INSERT INTO `sys_role_permission` VALUES (29, 2, 28);
INSERT INTO `sys_role_permission` VALUES (30, 3, 29);
INSERT INTO `sys_role_permission` VALUES (31, 3, 30);
INSERT INTO `sys_role_permission` VALUES (32, 3, 31);
INSERT INTO `sys_role_permission` VALUES (33, 3, 32);
INSERT INTO `sys_role_permission` VALUES (34, 3, 33);
INSERT INTO `sys_role_permission` VALUES (35, 3, 34);
INSERT INTO `sys_role_permission` VALUES (36, 1, 35);
INSERT INTO `sys_role_permission` VALUES (37, 1, 36);
INSERT INTO `sys_role_permission` VALUES (38, 1, 37);
INSERT INTO `sys_role_permission` VALUES (39, 2, 38);
INSERT INTO `sys_role_permission` VALUES (40, 2, 39);
INSERT INTO `sys_role_permission` VALUES (41, 2, 40);
INSERT INTO `sys_role_permission` VALUES (42, 1, 31);
INSERT INTO `sys_role_permission` VALUES (43, 1, 32);

-- ----------------------------
-- Table structure for sys_user_permission_atl
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_permission_atl`;
CREATE TABLE `sys_user_permission_atl`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `user_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户id',
  `permission_id` int NOT NULL COMMENT '权限id',
  `role_id` int NOT NULL COMMENT '角色id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统用户额外权限表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_permission_atl
-- ----------------------------

-- ----------------------------
-- Table structure for teacher
-- ----------------------------
DROP TABLE IF EXISTS `teacher`;
CREATE TABLE `teacher`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `name` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '教师姓名',
  `phone` char(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '电话,同时也是账号',
  `password` char(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '头像url',
  `school` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '毕业院校',
  `introduction` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '简介',
  `entry_time` date NOT NULL COMMENT '入职时间',
  `gender` tinyint UNSIGNED NOT NULL COMMENT '性别 0 男 1 女',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 713052174 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '教师表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of teacher
-- ----------------------------
INSERT INTO `teacher` VALUES (1, '吴申睿', '15616598218', '$2a$10$z8VuR0Ff96dqxGkt.F0sIO2N4ZVZT0fNqiE1yd/li67h8R/ZrUVbe', 'http://192.168.204.133:9000/ls-image/teacher-avatar/2025/06/27/afb30579d5be567785905dfdb8e16119.jpg', '湖南科技学院', '张悦老师是我校高中数学学科的核心教师，拥有 15 年高中数学教学经验，毕业于华东师范大学数学与应用数学专业，获理学学士学位，后通过在职研修取得教育硕士学位，在校期间曾多次获得校级奖学金与 “优秀学生干部” 称号，扎实的专业知识与系统的教育理论学习，为她的教学工作打下了坚实基础。自 2009 年入职以来，张老师连续 12 年担任高中毕业班数学教学工作，累计带教学生超 1000 人，所带班级数学平均分连续 9 年位居年级首位，50 余名学生在 “全国高中数学联赛”“省级数学建模竞赛” 中获得一、二等奖，其中 12 名学生凭借优异的数学成绩考入清华、北大等顶尖高校。在教学中，张老师擅长根据学生的学情差异制定个性化教学策略，针对基础薄弱的学生，她会设计 “基础知识点拆解微课”，帮助学生逐步夯实基础；对于学有余力的学生，她则开设 “数学思维拓展小组”，引导学生探索数学难题背后的逻辑规律，培养学生的解题思路与创新思维。她的课堂注重 “生活化数学” 教学，常常将抽象的数学公式与生活中的实际案例结合，比如用购物折扣计算讲解百分数应用，用建筑结构分析几何图形性质，让枯燥的数学知识变得生动易懂，同时她还善于运用多媒体教学工具，通过动画演示、互动答题软件等方式，调动学生的课堂参与度，让原本沉闷的数学课堂充满活力。从教多年来，张老师收获了诸多荣誉，2016 年荣获市级 “骨干教师” 称号，2019 年主持的 “高中数学分层教学实践研究” 课题获省级教学成果二等奖，2021 年获评市级 “优秀班主任”，2023 年在省级高中数学优质课比赛中斩获一等奖，还多次被学生评为 “最受欢迎的学科教师”。张老师始终秉持 “以生为本，因材施教” 的教育理念，她认为 “数学不是冰冷的公式与定理，而是探索世界的逻辑工具，教师的职责是帮助学生发现数学的实用价值与思维魅力，让每个学生都能在数学学习中找到成就感与自信心”。在日常教学中，她不仅关注学生的成绩提升，更注重培养学生的逻辑思维、理性分析能力与严谨的学习态度，课后常常利用休息时间为学生答疑解惑，耐心陪伴学生攻克学习难关，用专业与爱心成为学生数学学习路上的 “引路人”。', '2025-06-26', 0);
INSERT INTO `teacher` VALUES (713052167, '黄亚杰', '18569072806', '$2a$10$8FAyC3U.6WnDvkEPHFmuJOjg6b5oY7fVeCtqWyT8YvK.ALZX.WuLC', 'http://192.168.204.133:9000/ls-image/teacher-avatar/2025/06/27/357641d253a4f6dfb5aa63f27f716e1d.jpg', '湖南信息学院', '我是介锅你记住。', '2025-06-27', 0);
INSERT INTO `teacher` VALUES (713052171, '雷凯安', '18711171835', '$2a$10$mKswLF24ZXRb5P25DlRM5edQrOr9X.Di8bTRc.FjF7YyGPep5DQtK', 'http://192.168.204.133:9000/ls-image/teacher-avatar/3/c/3cdaf837bbeb177ad4cf6e2ff687cee3.jpg', '高新区第一幼儿园', '没手机玩，就大时莫看电视。', '2025-09-16', 0);
INSERT INTO `teacher` VALUES (713052172, '彭文宇', '18508459785', '$2a$10$gxjKweVW6HUmGRi/.xzksepwr39.o8CIC5mu7bjn1tM.psYmbx9H2', 'http://192.168.204.133:9000/ls-image/teacher-avatar/4/f/4f5b1c63f1066b22b6e47b648e04a1bb.jpg', '湖南信息学院', '阔绰且帅气', '2025-09-16', 0);
INSERT INTO `teacher` VALUES (713052173, '狗鹏', '18574655168', '$2a$10$nSyBNDYu0Ew.kFRp4tSjeuDuHCo7Gi09XN5gEKM2zYx6rMxBrLMxS', 'http://192.168.204.133:9000/ls-image/teacher-avatar/d/7/d7b50d2a13be98780fcf64e28edf2823.jpg', '湖南信息学院', '九流辈尔何足论，三角洲我最在行', '2025-09-16', 1);

-- ----------------------------
-- Table structure for wx_student_bindInfo
-- ----------------------------
DROP TABLE IF EXISTS `wx_student_bindInfo`;
CREATE TABLE `wx_student_bindInfo`  (
  `id` char(28) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户微信的openid',
  `nickname` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '微信昵称',
  `gender` tinyint UNSIGNED NOT NULL COMMENT '性别 0 男 1 女',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '微信头像url',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '学生-微信用户基本信息绑定表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wx_student_bindInfo
-- ----------------------------
INSERT INTO `wx_student_bindInfo` VALUES ('o-Hg7viOjyjNIUKy1oUwoYhw6rvY', '云牧群青', 0, 'https://thirdwx.qlogo.cn/mmopen/vi_32/PiajxSqBRaEKpQEJeXoQ0nicYYMyAicR4bGniaLxuqtL6AactiaxZNHltiaHcKkziauJ9TgLPicckdXY6tKElwIK81HlSJ2Tqo7wAzSDhL9v1t9ATibtS1I6ibuGVx9w/132');
INSERT INTO `wx_student_bindInfo` VALUES ('o-Hg7vmnihVe9xI8o8dzfxkHZcVc', 'PWY', 0, 'https://thirdwx.qlogo.cn/mmopen/vi_32/icPibHd26exFw7ticX0y9PWTLnbPKstQN8TAIGicnDstaxAQDV0l7FzWk0wBPev7UibdPAIfWTatdcHaCcaNEM324NQ/132');

SET FOREIGN_KEY_CHECKS = 1;
