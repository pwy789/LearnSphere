/*
 Navicat Premium Dump SQL

 Source Server         : 虚拟机VM02MySQL
 Source Server Type    : MySQL
 Source Server Version : 80031 (8.0.31)
 Source Host           : 192.168.204.133:3306
 Source Schema         : ls_media

 Target Server Type    : MySQL
 Target Server Version : 80031 (8.0.31)
 File Encoding         : 65001

 Date: 16/05/2026 15:54:58
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for video
-- ----------------------------
DROP TABLE IF EXISTS `video`;
CREATE TABLE `video`  (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '视频文件的Md5值',
  `file_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '视频文件名称',
  `fileURL` varchar(123) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '视频URL',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '视频资源库' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of video
-- ----------------------------
INSERT INTO `video` VALUES ('0bdfbbaabda87e8ceb8a8505af7281e3', 'HelloWorld.mp4', 'http://192.168.204.133:9000/ls-video/0/b/0bdfbbaabda87e8ceb8a8505af7281e3/0bdfbbaabda87e8ceb8a8505af7281e3.mp4');
INSERT INTO `video` VALUES ('2514aef4a9798e5638e336c591142b96', '抖音202655-764614.mp4', 'http://192.168.204.133:9000/ls-video/2/5/2514aef4a9798e5638e336c591142b96/2514aef4a9798e5638e336c591142b96.mp4');
INSERT INTO `video` VALUES ('2ba7a5d0ea77f2ea8f9b02bda4fefed3', '黑死牟vs扉间.mp4', 'http://192.168.204.133:9000/ls-video/2/b/2ba7a5d0ea77f2ea8f9b02bda4fefed3/2ba7a5d0ea77f2ea8f9b02bda4fefed3.mp4');
INSERT INTO `video` VALUES ('76309c240324cdb513fcb360c87190bc', '你们干嘛呢.mp4', 'http://192.168.204.133:9000/ls-video/7/6/76309c240324cdb513fcb360c87190bc/76309c240324cdb513fcb360c87190bc.mp4');
INSERT INTO `video` VALUES ('7bb6e94145711d797d11fe70f20eff7f', '二一闪.mp4', 'http://192.168.204.133:9000/ls-video/7/b/7bb6e94145711d797d11fe70f20eff7f/7bb6e94145711d797d11fe70f20eff7f.mp4');
INSERT INTO `video` VALUES ('7ceb7f510e37bffe194003c88a8d86d6', 'donk.mp4', 'http://192.168.204.133:9000/ls-video/7/c/7ceb7f510e37bffe194003c88a8d86d6/7ceb7f510e37bffe194003c88a8d86d6.mp4');
INSERT INTO `video` VALUES ('8e079002c7b79ba9086dadbb53ead724', '如何快速打出沉默.mp4', 'http://192.168.204.133:9000/ls-video/8/e/8e079002c7b79ba9086dadbb53ead724/8e079002c7b79ba9086dadbb53ead724.mp4');
INSERT INTO `video` VALUES ('8f8980655d334fcea7f045c6372d7aa1', '你喝过百事可乐吗.mp4', 'http://192.168.204.133:9000/ls-video/8/f/8f8980655d334fcea7f045c6372d7aa1/8f8980655d334fcea7f045c6372d7aa1.mp4');
INSERT INTO `video` VALUES ('96bf32b660e406122a3fa8a7c18569fc', '广州队长.mp4', 'http://192.168.204.133:9000/ls-video/9/6/96bf32b660e406122a3fa8a7c18569fc/96bf32b660e406122a3fa8a7c18569fc.mp4');
INSERT INTO `video` VALUES ('c8e391bdb65f7ae0c2b4111d7bd1aaca', 'SpringBoot自动装配.mp4', 'http://192.168.204.133:9000/ls-video/c/8/c8e391bdb65f7ae0c2b4111d7bd1aaca/c8e391bdb65f7ae0c2b4111d7bd1aaca.mp4');
INSERT INTO `video` VALUES ('df932bef4c636203637e8fe4122b13dd', '安装JDK.mp4', 'http://192.168.204.133:9000/ls-video/d/f/df932bef4c636203637e8fe4122b13dd/df932bef4c636203637e8fe4122b13dd.mp4');

-- ----------------------------
-- Table structure for video_teacher
-- ----------------------------
DROP TABLE IF EXISTS `video_teacher`;
CREATE TABLE `video_teacher`  (
  `id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '主键id',
  `teacher_id` int NOT NULL COMMENT '教师id',
  `video_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '视频id',
  `file_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '视频的文件名',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '教师素材库' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of video_teacher
-- ----------------------------
INSERT INTO `video_teacher` VALUES ('2051596275547140098', 713052171, '76309c240324cdb513fcb360c87190bc', '你们干嘛呢.mp4');
INSERT INTO `video_teacher` VALUES ('2051596371756085250', 713052171, '7bb6e94145711d797d11fe70f20eff7f', '二一闪.mp4');
INSERT INTO `video_teacher` VALUES ('2051596395504234497', 713052171, '2ba7a5d0ea77f2ea8f9b02bda4fefed3', '黑死牟vs扉间.mp4');
INSERT INTO `video_teacher` VALUES ('2051596414307299330', 713052171, '8f8980655d334fcea7f045c6372d7aa1', '你喝过百事可乐吗.mp4');
INSERT INTO `video_teacher` VALUES ('2051596430463758338', 713052171, '8e079002c7b79ba9086dadbb53ead724', '如何快速打出沉默.mp4');
INSERT INTO `video_teacher` VALUES ('2051611578289209345', 1, '2514aef4a9798e5638e336c591142b96', '抖音202655-764614.mp4');
INSERT INTO `video_teacher` VALUES ('2051675872510984194', 1, 'df932bef4c636203637e8fe4122b13dd', '安装JDK.mp4');
INSERT INTO `video_teacher` VALUES ('2051675888524836866', 1, '0bdfbbaabda87e8ceb8a8505af7281e3', 'HelloWorld.mp4');
INSERT INTO `video_teacher` VALUES ('2054019663536394242', 1, '96bf32b660e406122a3fa8a7c18569fc', '广州队长.mp4');
INSERT INTO `video_teacher` VALUES ('2054105560558600194', 1, '7ceb7f510e37bffe194003c88a8d86d6', 'donk.mp4');
INSERT INTO `video_teacher` VALUES ('2054361739113308161', 1, 'c8e391bdb65f7ae0c2b4111d7bd1aaca', 'SpringBoot自动装配.mp4');

SET FOREIGN_KEY_CHECKS = 1;
