/*
 Navicat Premium Dump SQL

 Source Server         : 虚拟机VM02MySQL
 Source Server Type    : MySQL
 Source Server Version : 80031 (8.0.31)
 Source Host           : 192.168.204.133:3306
 Source Schema         : ls_learn

 Target Server Type    : MySQL
 Target Server Version : 80031 (8.0.31)
 File Encoding         : 65001

 Date: 16/05/2026 15:54:50
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for exam
-- ----------------------------
DROP TABLE IF EXISTS `exam`;
CREATE TABLE `exam`  (
  `id` char(19) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '主键id',
  `teacher_id` int NOT NULL COMMENT '发布考试人id',
  `course_id` char(19) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '考试课程id',
  `topic` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '考试主题',
  `total` decimal(4, 1) NOT NULL COMMENT '总分',
  `passing_score` decimal(4, 1) NOT NULL COMMENT '及格线',
  `status` tinyint UNSIGNED NULL DEFAULT 0 COMMENT '考试状态  审核中0 审核未通过1 待发布:2(审核已通过) 未开始:3 进行中:4 已结束:5',
  `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '审核未通过原因',
  `duration` int NOT NULL COMMENT '考试时长',
  `is_order` tinyint UNSIGNED NOT NULL DEFAULT 1 COMMENT '题目是否有序：0 无序 1 有序',
  `attempt_limit` tinyint UNSIGNED NULL DEFAULT NULL COMMENT '最大重考次数',
  `start_time` timestamp NOT NULL COMMENT '考试开始时间',
  `end_time` timestamp NOT NULL COMMENT '考试结束时间',
  `create_time` timestamp NOT NULL COMMENT '考试创建时间',
  `update_time` timestamp NOT NULL COMMENT '考试更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '考试基本信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of exam
-- ----------------------------
INSERT INTO `exam` VALUES ('2051685742790438913', 1, '2051612156222255105', '第一次阶段性测试', 7.0, 4.0, 5, NULL, 90, 1, 2, '2026-05-05 23:33:09', '2026-05-07 00:00:00', '2026-05-05 23:29:34', '2026-05-10 01:25:00');
INSERT INTO `exam` VALUES ('2053218250023546881', 1, '2051675761173196801', '第一次阶段性测试', 1.0, 1.0, 5, NULL, 20, 1, 1, '2026-05-10 05:00:40', '2026-05-11 05:59:42', '2026-05-10 04:59:12', '2026-05-12 10:32:03');
INSERT INTO `exam` VALUES ('2054027218039967745', 1, '2051612156222255105', '第二次阶段性测试', 4.0, 3.0, 5, NULL, 60, 1, 1, '2026-05-12 10:33:26', '2026-05-12 10:35:00', '2026-05-12 10:33:45', '2026-05-12 10:36:16');
INSERT INTO `exam` VALUES ('2054108293785255938', 1, '2054105809918414850', '第一次阶段性测试', 1.0, 1.0, 5, NULL, 60, 1, 1, '2026-05-12 15:57:42', '2026-05-12 00:00:00', '2026-05-12 15:55:55', '2026-05-12 16:00:28');

-- ----------------------------
-- Table structure for exam_answers
-- ----------------------------
DROP TABLE IF EXISTS `exam_answers`;
CREATE TABLE `exam_answers`  (
  `id` char(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '主键id',
  `exam_id` char(19) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '考试id',
  `record_id` char(19) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '考试记录id',
  `que_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '题目id',
  `answer` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '回答',
  `score` decimal(4, 1) NULL DEFAULT NULL COMMENT '得分',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `record_que_unidex`(`record_id` ASC, `que_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '考试作答表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of exam_answers
-- ----------------------------
INSERT INTO `exam_answers` VALUES ('03bf272b-4898-11f1-8571-0242ac110002', '2051685742790438913', '2051686891698384897', '422a44b5e90a4149ac62a8a64a80e17f', '0', 1.0);
INSERT INTO `exam_answers` VALUES ('03bf2ba5-4898-11f1-8571-0242ac110002', '2051685742790438913', '2051686891698384897', 'e41db8a217714815a5733a491591c7e7', '2', NULL);
INSERT INTO `exam_answers` VALUES ('03bf2cfd-4898-11f1-8571-0242ac110002', '2051685742790438913', '2051686891698384897', '6c7e96a0e4cb4732b63e859619c1bbfa', '0,2,3', 1.0);
INSERT INTO `exam_answers` VALUES ('03bf2d5d-4898-11f1-8571-0242ac110002', '2051685742790438913', '2051686891698384897', '2bc1058a40f84cceb3c31b1207294582', '1', 1.0);
INSERT INTO `exam_answers` VALUES ('03bf2d9d-4898-11f1-8571-0242ac110002', '2051685742790438913', '2051686891698384897', '0e70697100044783b2911f75116c0012', 'int,short,byte,long,float,double,char,boolean', 1.0);
INSERT INTO `exam_answers` VALUES ('03bf2de4-4898-11f1-8571-0242ac110002', '2051685742790438913', '2051686891698384897', 'fb9941da62ff40acb5abbad1a0b5f1d9', '略', 1.0);
INSERT INTO `exam_answers` VALUES ('03bf2e28-4898-11f1-8571-0242ac110002', '2051685742790438913', '2051686891698384897', '8befc08714a943abb80147eb1fecc327', '<p>略<img src=\"http://192.168.204.133:9000/ls-image/exam-file/5/6/561ae819fd295764e280604d93d5e72b.png\" alt=\"\" data-href=\"\" style=\"\"/></p>', 1.0);
INSERT INTO `exam_answers` VALUES ('2ed3e54c-4dab-11f1-bbe3-0242ac110002', '2054027218039967745', '2054027526635884545', '422a44b5e90a4149ac62a8a64a80e17f', '1', NULL);
INSERT INTO `exam_answers` VALUES ('2ed3f345-4dab-11f1-bbe3-0242ac110002', '2054027218039967745', '2054027526635884545', 'e41db8a217714815a5733a491591c7e7', '1', 1.0);
INSERT INTO `exam_answers` VALUES ('2ed3f4ba-4dab-11f1-bbe3-0242ac110002', '2054027218039967745', '2054027526635884545', '2bc1058a40f84cceb3c31b1207294582', '0', NULL);
INSERT INTO `exam_answers` VALUES ('3ea41cd4-4dab-11f1-bbe3-0242ac110002', '2054027218039967745', '2054027645502459905', '422a44b5e90a4149ac62a8a64a80e17f', '2', NULL);
INSERT INTO `exam_answers` VALUES ('3ea421f9-4dab-11f1-bbe3-0242ac110002', '2054027218039967745', '2054027645502459905', 'e41db8a217714815a5733a491591c7e7', '1', 1.0);
INSERT INTO `exam_answers` VALUES ('3ea424d5-4dab-11f1-bbe3-0242ac110002', '2054027218039967745', '2054027645502459905', '2bc1058a40f84cceb3c31b1207294582', '1', 1.0);
INSERT INTO `exam_answers` VALUES ('53c84286-4898-11f1-8571-0242ac110002', '2051685742790438913', '2051687632370528257', '422a44b5e90a4149ac62a8a64a80e17f', '1', NULL);
INSERT INTO `exam_answers` VALUES ('53c84a98-4898-11f1-8571-0242ac110002', '2051685742790438913', '2051687632370528257', 'e41db8a217714815a5733a491591c7e7', '1', 1.0);
INSERT INTO `exam_answers` VALUES ('53c84f02-4898-11f1-8571-0242ac110002', '2051685742790438913', '2051687632370528257', '6c7e96a0e4cb4732b63e859619c1bbfa', '1,2', NULL);
INSERT INTO `exam_answers` VALUES ('53c850aa-4898-11f1-8571-0242ac110002', '2051685742790438913', '2051687632370528257', '2bc1058a40f84cceb3c31b1207294582', '1', 1.0);
INSERT INTO `exam_answers` VALUES ('53c851e7-4898-11f1-8571-0242ac110002', '2051685742790438913', '2051687632370528257', '0e70697100044783b2911f75116c0012', '啊啊洒出', 0.0);
INSERT INTO `exam_answers` VALUES ('53c8531a-4898-11f1-8571-0242ac110002', '2051685742790438913', '2051687632370528257', 'fb9941da62ff40acb5abbad1a0b5f1d9', '啊实打实', 0.0);
INSERT INTO `exam_answers` VALUES ('53c854cf-4898-11f1-8571-0242ac110002', '2051685742790438913', '2051687632370528257', '8befc08714a943abb80147eb1fecc327', '<p>水果蛋糕</p>', 1.0);
INSERT INTO `exam_answers` VALUES ('603b6ebf-4dd8-11f1-9ff4-0242ac110002', '2054108293785255938', '2054108905285419010', '73672732bfeb45c49dd9bcf321a0f601', '1', NULL);
INSERT INTO `exam_answers` VALUES ('7b5dbd43-4dd8-11f1-9ff4-0242ac110002', '2054108293785255938', '2054109086659706881', '73672732bfeb45c49dd9bcf321a0f601', '3', NULL);
INSERT INTO `exam_answers` VALUES ('b20139ff-4beb-11f1-9b90-0242ac110002', '2053218250023546881', '2053221375048531970', 'e417c5de3ad345819fb7070134463b1a', '202201150125', NULL);

-- ----------------------------
-- Table structure for exam_que
-- ----------------------------
DROP TABLE IF EXISTS `exam_que`;
CREATE TABLE `exam_que`  (
  `id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '主键id',
  `exam_id` char(19) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '考试id',
  `que_id` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '题目id',
  `sort_order` int UNSIGNED NOT NULL COMMENT '题目排序',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '考试-题目对应表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of exam_que
-- ----------------------------
INSERT INTO `exam_que` VALUES ('0007c911f8fb473fa70bd1838d1414a1', '2051685742790438913', '2bc1058a40f84cceb3c31b1207294582', 4);
INSERT INTO `exam_que` VALUES ('1835a193d0d44fc184779e25e6462024', '2053218250023546881', 'e417c5de3ad345819fb7070134463b1a', 1);
INSERT INTO `exam_que` VALUES ('29b6d9c29d0442558175eee19eded606', '2051685742790438913', 'e41db8a217714815a5733a491591c7e7', 2);
INSERT INTO `exam_que` VALUES ('50818898f0284133b1d2323eae117d8b', '2051685742790438913', '0e70697100044783b2911f75116c0012', 5);
INSERT INTO `exam_que` VALUES ('53df39204b2b467886d8c72201485c57', '2051685742790438913', '6c7e96a0e4cb4732b63e859619c1bbfa', 3);
INSERT INTO `exam_que` VALUES ('5d8a540d95e641daafd0769c3eb15458', '2054027218039967745', 'e41db8a217714815a5733a491591c7e7', 2);
INSERT INTO `exam_que` VALUES ('698da1ce7cbc473796d5ba207db3b922', '2051685742790438913', '422a44b5e90a4149ac62a8a64a80e17f', 1);
INSERT INTO `exam_que` VALUES ('8c0d6c1a88db490c8707dc6eedb20410', '2054027218039967745', '422a44b5e90a4149ac62a8a64a80e17f', 1);
INSERT INTO `exam_que` VALUES ('910507b753314f91a582e43b0f21dbb4', '2054027218039967745', '2bc1058a40f84cceb3c31b1207294582', 3);
INSERT INTO `exam_que` VALUES ('afeb9faf3e4e4d2fb0d3c6b15d9fca01', '2051685742790438913', 'fb9941da62ff40acb5abbad1a0b5f1d9', 6);
INSERT INTO `exam_que` VALUES ('c0e1b066a85143e0956c8811ca947261', '2054027218039967745', '0e70697100044783b2911f75116c0012', 4);
INSERT INTO `exam_que` VALUES ('ca3bcdc14dd1421683acef6ba4368906', '2051685742790438913', '8befc08714a943abb80147eb1fecc327', 7);
INSERT INTO `exam_que` VALUES ('f4d0ed0be0fb490f9a677d03f4002067', '2054108293785255938', '73672732bfeb45c49dd9bcf321a0f601', 1);

-- ----------------------------
-- Table structure for exam_records
-- ----------------------------
DROP TABLE IF EXISTS `exam_records`;
CREATE TABLE `exam_records`  (
  `id` char(19) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '主键id',
  `exam_id` char(19) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '考试id',
  `user_id` char(19) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '考试人id',
  `status` tinyint UNSIGNED NULL DEFAULT NULL COMMENT '作答状态 0 进行中 1 批阅中 2 已完成',
  `score` decimal(4, 1) NULL DEFAULT NULL COMMENT '得分',
  `start_time` timestamp NOT NULL COMMENT '开始时间',
  `submit_time` timestamp NULL DEFAULT NULL COMMENT '提交时间',
  `read_over_time` timestamp NULL DEFAULT NULL COMMENT '批阅时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '考试记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of exam_records
-- ----------------------------
INSERT INTO `exam_records` VALUES ('2051686891698384897', '2051685742790438913', '1941856562821734401', 2, 6.0, '2026-05-05 23:34:08', '2026-05-10 01:25:00', '2026-05-10 04:53:11');
INSERT INTO `exam_records` VALUES ('2051687632370528257', '2051685742790438913', '1941856562821734401', 2, 3.0, '2026-05-05 23:37:05', '2026-05-10 01:25:00', '2026-05-10 04:53:25');
INSERT INTO `exam_records` VALUES ('2053221375048531970', '2053218250023546881', '1941856562821734401', 1, NULL, '2026-05-10 05:11:37', '2026-05-11 02:00:16', NULL);
INSERT INTO `exam_records` VALUES ('2054027526635884545', '2054027218039967745', '1941856562821734401', 2, 1.0, '2026-05-12 10:34:59', '2026-05-12 10:35:06', '2026-05-12 10:35:17');
INSERT INTO `exam_records` VALUES ('2054027645502459905', '2054027218039967745', '1941856562821734401', 2, 2.0, '2026-05-12 10:35:27', '2026-05-12 10:36:16', '2026-05-12 10:36:55');
INSERT INTO `exam_records` VALUES ('2054108905285419010', '2054108293785255938', '1941856562821734401', 2, 0.0, '2026-05-12 15:58:21', '2026-05-12 15:58:39', '2026-05-12 15:58:56');
INSERT INTO `exam_records` VALUES ('2054109086659706881', '2054108293785255938', '1941856562821734401', 2, 0.0, '2026-05-12 15:59:04', '2026-05-12 15:59:23', '2026-05-12 15:59:30');

-- ----------------------------
-- Table structure for my_course
-- ----------------------------
DROP TABLE IF EXISTS `my_course`;
CREATE TABLE `my_course`  (
  `id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '主键id',
  `student_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '学生id',
  `course_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '课程id',
  `cur_chapter_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '当前学习到的章id',
  `cur_section_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '当前学习到的节id',
  `progress` tinyint UNSIGNED NULL DEFAULT NULL COMMENT '当前节视频的观看进度',
  `storage_time` datetime NOT NULL COMMENT '课程入库时间',
  `last_learn_time` datetime NULL DEFAULT NULL COMMENT '最后学习时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '学生课程表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of my_course
-- ----------------------------
INSERT INTO `my_course` VALUES ('2051684240067784706', '1941856562821734401', '2051675761173196801', '2051675761236111361', '2051675761236111362', 32, '2026-05-05 23:23:36', '2026-05-11 02:00:10');
INSERT INTO `my_course` VALUES ('2053214388885757953', '1941856562821734401', '2051601062401421314', NULL, NULL, NULL, '2026-05-10 04:43:52', NULL);
INSERT INTO `my_course` VALUES ('2053537054767230978', '1941856562821734401', '2051612156222255105', NULL, NULL, NULL, '2026-05-11 02:06:01', NULL);
INSERT INTO `my_course` VALUES ('2054106493350903810', '1941856562821734401', '2054105809918414850', '2054105809947774977', '2054105810010689538', 0, '2026-05-12 15:48:46', '2026-05-12 15:54:29');
INSERT INTO `my_course` VALUES ('2054162926448697345', '1964698593604427777', '2054020967172202498', NULL, NULL, NULL, '2026-05-12 19:33:01', NULL);
INSERT INTO `my_course` VALUES ('2054165298285666305', '1964721273892364289', '2053222110125477889', NULL, NULL, NULL, '2026-05-12 19:42:26', NULL);
INSERT INTO `my_course` VALUES ('2054235026635100161', '1964721273892364289', '2054020967172202498', '2054020967214145537', '2054020967230922753', 1, '2026-05-13 00:19:31', '2026-05-13 00:19:56');

-- ----------------------------
-- Table structure for note
-- ----------------------------
DROP TABLE IF EXISTS `note`;
CREATE TABLE `note`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '笔记标题',
  `format` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '笔记格式',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '笔记内容',
  `student_id` char(19) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '创建人id',
  `folder_id` bigint NOT NULL DEFAULT 0 COMMENT '所属文件夹id',
  `create_time` timestamp NOT NULL COMMENT '笔记创建时间',
  `update_time` timestamp NOT NULL COMMENT '笔记更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '笔记表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of note
-- ----------------------------
INSERT INTO `note` VALUES (9, '饼图', 'markdown', '\n```mermaid\npie\n  \"Dogs\" : 386\n  \"Cats\" : 85\n  \"Rats\" : 15\n```\n', '1941856562821734401', 0, '2025-11-05 11:06:19', '2025-11-05 11:06:19');

-- ----------------------------
-- Table structure for note_folders
-- ----------------------------
DROP TABLE IF EXISTS `note_folders`;
CREATE TABLE `note_folders`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `name` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文件夹名称',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父文件夹id',
  `user_id` char(19) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '创建人id',
  `create_time` timestamp NOT NULL COMMENT '创建时间',
  `update_time` timestamp NOT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '笔记文件夹表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of note_folders
-- ----------------------------
INSERT INTO `note_folders` VALUES (12, '根文件夹01', 0, '1941856562821734401', '2025-11-05 10:33:50', '2025-11-05 10:33:50');
INSERT INTO `note_folders` VALUES (13, '根文件夹02', 0, '1941856562821734401', '2025-11-05 10:34:00', '2025-11-05 10:34:00');
INSERT INTO `note_folders` VALUES (14, '内层文件夹01', 12, '1941856562821734401', '2025-11-05 10:34:22', '2025-11-05 10:34:22');
INSERT INTO `note_folders` VALUES (15, '内层文件夹001', 14, '1941856562821734401', '2025-11-05 10:34:35', '2025-11-05 10:34:35');
INSERT INTO `note_folders` VALUES (16, '文件夹1', 0, '1964721273892364289', '2026-05-13 01:13:23', '2026-05-13 01:13:23');
INSERT INTO `note_folders` VALUES (17, '文件夹2', 0, '1964721273892364289', '2026-05-13 01:13:47', '2026-05-13 01:13:47');
INSERT INTO `note_folders` VALUES (18, '文件夹21', 16, '1964721273892364289', '2026-05-13 01:14:43', '2026-05-13 01:14:43');

-- ----------------------------
-- Table structure for que_base
-- ----------------------------
DROP TABLE IF EXISTS `que_base`;
CREATE TABLE `que_base`  (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '主键id',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '题目内容',
  `question_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '题目类型',
  `course_id` char(19) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '所属的课程id',
  `teacher_id` int NOT NULL COMMENT '教师id',
  `question_url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '题目附图',
  `score` tinyint UNSIGNED NULL DEFAULT 1 COMMENT '题目分值',
  `answer` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标准答案',
  `answer_url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '答案附图',
  `analysis` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '题目解析',
  `create_time` timestamp NOT NULL COMMENT '题目创建时间',
  `update_time` timestamp NOT NULL COMMENT '题目更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '题目基础信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of que_base
-- ----------------------------
INSERT INTO `que_base` VALUES ('0e70697100044783b2911f75116c0012', '请你写出Java的8大基本数据类型。', 'fill', '2051612156222255105', 1, '', 1, 'int,short,double,float,char,boolean,long,byte', 'http://192.168.204.133:9000/ls-image/exam-file/e/5/e5e4dd5e74f75c203bb91eb937c4a08d.png', '', '2026-05-05 23:03:39', '2026-05-05 23:07:55');
INSERT INTO `que_base` VALUES ('2bc1058a40f84cceb3c31b1207294582', '湖南信息学院是最好的民办院校吗？', 'judge', '2051612156222255105', 1, 'http://192.168.204.133:9000/ls-image/exam-file/b/2/b285f475e41f86cbdb5efda1cc0fabd9.png', 1, '1', '', '', '2026-05-05 22:56:35', '2026-05-05 23:07:06');
INSERT INTO `que_base` VALUES ('422a44b5e90a4149ac62a8a64a80e17f', '1+1等于几？', 'singleChoice', '2051612156222255105', 1, '', 1, '0', '', '', '2026-05-05 21:22:47', '2026-05-05 21:22:47');
INSERT INTO `que_base` VALUES ('6c7e96a0e4cb4732b63e859619c1bbfa', '以下说法正确的是：', 'multipleChoice', '2051612156222255105', 1, '', 1, '0,2,3', '', '', '2026-05-05 23:01:18', '2026-05-05 23:01:18');
INSERT INTO `que_base` VALUES ('73672732bfeb45c49dd9bcf321a0f601', '题目1', 'singleChoice', '2054105809918414850', 1, '', 1, '0', '', '', '2026-05-12 15:55:19', '2026-05-12 15:55:19');
INSERT INTO `que_base` VALUES ('8befc08714a943abb80147eb1fecc327', '如何使用JDBC操作数据库，请你给出重点代码。', 'wordProblem', '2051612156222255105', 1, '', 1, '略。', '', '', '2026-05-05 23:06:07', '2026-05-05 23:06:07');
INSERT INTO `que_base` VALUES ('e417c5de3ad345819fb7070134463b1a', '你的学号是？', 'fill', '2051675761173196801', 1, '', 1, '略', '', '略', '2026-05-10 04:58:14', '2026-05-10 04:58:14');
INSERT INTO `que_base` VALUES ('e41db8a217714815a5733a491591c7e7', '2*3等于几？', 'singleChoice', '2051612156222255105', 1, '', 1, '1', '', '小学乘法运算。', '2026-05-05 23:02:09', '2026-05-05 23:02:09');
INSERT INTO `que_base` VALUES ('fb9941da62ff40acb5abbad1a0b5f1d9', '请你写出Java版的Hello World。', 'shortAnswer', '2051612156222255105', 1, '', 1, 'public static void main(String[] args){\n   System.Out.Println(\"Hello World!\");\n}', '', '', '2026-05-05 23:04:53', '2026-05-05 23:04:53');

-- ----------------------------
-- Table structure for que_options
-- ----------------------------
DROP TABLE IF EXISTS `que_options`;
CREATE TABLE `que_options`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '主键id',
  `que_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '所属题目id',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '选项内容',
  `is_correct` tinyint(1) NOT NULL COMMENT '是否是正确答案 0 否 1是',
  `sort_order` tinyint UNSIGNED NULL DEFAULT NULL COMMENT '选项排序',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '单/多选题选项表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of que_options
-- ----------------------------
INSERT INTO `que_options` VALUES ('19d2a288-5932-423c-a852-cbbeb565be37', 'e41db8a217714815a5733a491591c7e7', '0', 0, 1);
INSERT INTO `que_options` VALUES ('1e668dfa-886c-42ec-ba1f-16d412c18952', 'e41db8a217714815a5733a491591c7e7', '3', 0, 4);
INSERT INTO `que_options` VALUES ('265f0a92-2aee-4cb8-9807-0dded6df348d', '73672732bfeb45c49dd9bcf321a0f601', 'a', 1, 1);
INSERT INTO `que_options` VALUES ('278beca4-c4fe-4cab-bfa8-3ffe64891b9f', '73672732bfeb45c49dd9bcf321a0f601', 'b', 0, 2);
INSERT INTO `que_options` VALUES ('3490b348-bd6f-49ce-890f-f380a3f9c0d0', '422a44b5e90a4149ac62a8a64a80e17f', '0', 0, 3);
INSERT INTO `que_options` VALUES ('47592bc8-07cf-4bb0-a2c4-49d946304d9c', '6c7e96a0e4cb4732b63e859619c1bbfa', 'int a=1; System.Out.println(++a)的结果为2。', 1, 4);
INSERT INTO `que_options` VALUES ('580c63c8-15d7-4261-bfc0-b05e84d70368', '6c7e96a0e4cb4732b63e859619c1bbfa', '抽象类可以有构造函数。', 1, 3);
INSERT INTO `que_options` VALUES ('79827f42-e997-4429-961f-a3f129a43061', '73672732bfeb45c49dd9bcf321a0f601', 'c', 0, 3);
INSERT INTO `que_options` VALUES ('87546661-7aba-40b7-adc2-915ce0f78846', '6c7e96a0e4cb4732b63e859619c1bbfa', 'String不属于基本数据类型。', 1, 1);
INSERT INTO `que_options` VALUES ('9383a139-793e-4cbb-91e3-f6c0260f2817', '422a44b5e90a4149ac62a8a64a80e17f', '8', 0, 4);
INSERT INTO `que_options` VALUES ('a7be1737-20cb-4ee0-a798-29d1d169acd3', '6c7e96a0e4cb4732b63e859619c1bbfa', 'Integer A=1,Integer B=1,A==B的执行结果为false。', 0, 2);
INSERT INTO `que_options` VALUES ('b232e8e5-5e59-43d9-97e7-6608eb882114', '422a44b5e90a4149ac62a8a64a80e17f', '2', 1, 1);
INSERT INTO `que_options` VALUES ('c64f685a-3bb1-4d52-ba11-1936f34f7e8c', '422a44b5e90a4149ac62a8a64a80e17f', '1', 0, 2);
INSERT INTO `que_options` VALUES ('c8a82411-e0a9-4e5d-a44f-a2867c91d07b', '73672732bfeb45c49dd9bcf321a0f601', 'd', 0, 4);
INSERT INTO `que_options` VALUES ('dfb571c6-67ed-47cf-9f7e-dbb12b749e2f', 'e41db8a217714815a5733a491591c7e7', '6', 1, 2);
INSERT INTO `que_options` VALUES ('ff465bd3-4d42-4789-abbf-a7141100d1d1', 'e41db8a217714815a5733a491591c7e7', '2', 0, 3);

SET FOREIGN_KEY_CHECKS = 1;
