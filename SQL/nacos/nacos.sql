/*
 Navicat Premium Dump SQL

 Source Server         : 虚拟机VM02MySQL
 Source Server Type    : MySQL
 Source Server Version : 80031 (8.0.31)
 Source Host           : 192.168.204.133:3306
 Source Schema         : nacos

 Target Server Type    : MySQL
 Target Server Version : 80031 (8.0.31)
 File Encoding         : 65001

 Date: 16/05/2026 15:57:49
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for config_info
-- ----------------------------
DROP TABLE IF EXISTS `config_info`;
CREATE TABLE `config_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `data_id` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT 'data_id',
  `group_id` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
  `content` longtext CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT 'content',
  `md5` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL COMMENT 'md5',
  `gmt_create` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `gmt_modified` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
  `src_user` text CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL COMMENT 'source user',
  `src_ip` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL COMMENT 'source ip',
  `app_name` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
  `tenant_id` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '' COMMENT '租户字段',
  `c_desc` varchar(256) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
  `c_use` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
  `effect` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
  `type` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
  `c_schema` text CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL,
  `encrypted_data_key` text CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL COMMENT '秘钥',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_configinfo_datagrouptenant`(`data_id` ASC, `group_id` ASC, `tenant_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 61 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin COMMENT = 'config_info' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of config_info
-- ----------------------------
INSERT INTO `config_info` VALUES (1, 'database-share.yaml', 'DEFAULT_GROUP', 'spring:\n datasource:\n    driver-class-name: com.mysql.cj.jdbc.Driver\n    url: jdbc:mysql://192.168.204.133:3306/${db.name}?useSSL=false&serverTimezone=Asia/Shanghai&useUnicode=true&characterEncoding=utf-8&allowMultiQueries=true\n    username: root\n    password: 1234\nmybatis-plus:\n  configuration:\n    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl\n  type-aliases-package: com.pwy.entity\n  mapper-locations: classpath:repository/*.xml\n\n', 'a0292de40f124e71f9724efe615e069b', '2025-06-12 16:38:06', '2025-09-27 18:18:32', 'nacos', '192.168.204.1', '', '', '共享数据库配置', '', '', 'yaml', '', '');
INSERT INTO `config_info` VALUES (4, 'rabbitmq-share.yaml', 'DEFAULT_GROUP', 'spring:\r\n  rabbitmq:\r\n    host: 192.168.204.133\r\n    port: 5672\r\n    virtual-host: /\r\n    username: pwy\r\n    password: 123321', 'fa58f7ea158c0f2d5c072738dd43af94', '2025-06-28 22:03:47', '2025-06-28 22:03:47', NULL, '192.168.204.1', '', '', NULL, NULL, NULL, 'yaml', NULL, '');
INSERT INTO `config_info` VALUES (5, 'redis-share.yaml', 'DEFAULT_GROUP', 'spring:\r\n  data:\r\n    redis:\r\n      host: 192.168.204.133\r\n      port: 6379\r\n      database: 1 ', 'bc3b58515ebb046bbbe0b1b3491acdda', '2025-06-28 22:22:16', '2025-06-28 22:22:16', NULL, '192.168.204.1', '', '', '共享redis配置', NULL, NULL, 'yaml', NULL, '');
INSERT INTO `config_info` VALUES (7, 'seata-share.yaml', 'DEFAULT_GROUP', 'seata:\n  registry: # TC服务注册中心的配置，微服务根据这些信息去注册中心获取tc服务地址\n    type: nacos # 注册中心类型 nacos\n    nacos:\n      server-addr: 192.168.204.133:8848 # nacos地址\n      namespace: \"\" # namespace，默认为空\n      group: DEFAULT_GROUP # 分组，默认是DEFAULT_GROUP\n      application: SeataService # seata服务名称\n      username: nacos\n      password: nacos\n  tx-service-group: learnSphere # 事务组名称\n  service:\n    vgroup-mapping: # 事务组与tc集群的映射关系\n      learnSphere: \"default\"\n  data-source-proxy-mode: XA  # 使用XA模式', '8116f3526d9b8dae6b909504be98b024', '2025-07-29 19:28:58', '2026-01-08 22:02:56', 'nacos', '192.168.204.1', '', '', '共享seata配置', '', '', 'yaml', '', '');
INSERT INTO `config_info` VALUES (10, 'natapp-share.yaml', 'DEFAULT_GROUP', 'natapp:\n  URL: http://p23ca6b2.natappfree.cc', '6581af465e881ccdff012c7cec4621ec', '2025-08-25 16:54:35', '2026-05-12 15:36:13', 'nacos', '192.168.204.1', '', '', '共享内网穿透URL地址', '', '', 'yaml', '', '');
INSERT INTO `config_info` VALUES (13, 'api-release-list.yaml', 'DEFAULT_GROUP', 'ls:\n auth:\n   excludePaths:\n     - /user/login\n     - /**/registry\n     - /user/auth/refresh/**\n     - /**/sendCaptcha\n     - /user/teacher/hot\n     - /user/wxLogin/**\n     - /course/category/main/enable\n     - /user/student/detail/**\n     - /user/teacher/detail/**\n     - /course/detail/**\n     - /course/remark/list\n     - /course/remark/star/**\n     - /course/fine\n     - /search/**\n     - /order/pay/**\n     - /order/payment/obtain\n     - /learn/myCourse/saveProgress\n     - /learn/myCourse/detailList\n     - /ai/chat/sse-connect/**\n     - /order/orderStatistics/sse-connect/**\n     - /**/static/**\n    \n\n', 'f54d215b17969d4f81573536f6a7011b', '2025-09-14 21:59:25', '2026-05-10 15:38:48', 'nacos', '192.168.204.1', '', '', '放行接口列表', '', '', 'yaml', '', '');
INSERT INTO `config_info` VALUES (28, 'xxl-job-share.yaml', 'DEFAULT_GROUP', 'xxl:\r\n  job:\r\n    admin:\r\n      addresses: http://192.168.204.133:9090/xxl-job-admin\r\n      accessToken: 123456\r\n      timeout: 3\r\n    executor:\r\n      appname: ${executor.appname}\r\n      address:\r\n      ip:\r\n      port: ${executor.port}\r\n      logpath: /data/applogs/xxl-job/jobhandler\r\n      logretentiondays: 30', '41199c820d181c0e583b7669732e9e4b', '2025-09-19 14:03:07', '2025-09-19 14:03:07', NULL, '192.168.204.1', '', '', '共享xxl-job配置', NULL, NULL, 'yaml', NULL, '');

-- ----------------------------
-- Table structure for config_info_aggr
-- ----------------------------
DROP TABLE IF EXISTS `config_info_aggr`;
CREATE TABLE `config_info_aggr`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `data_id` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT 'data_id',
  `group_id` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT 'group_id',
  `datum_id` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT 'datum_id',
  `content` longtext CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT '内容',
  `gmt_modified` datetime NULL DEFAULT NULL COMMENT '修改时间',
  `app_name` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
  `tenant_id` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '' COMMENT '租户字段',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_configinfoaggr_datagrouptenantdatum`(`data_id` ASC, `group_id` ASC, `tenant_id` ASC, `datum_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin COMMENT = '增加租户字段' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of config_info_aggr
-- ----------------------------

-- ----------------------------
-- Table structure for config_info_beta
-- ----------------------------
DROP TABLE IF EXISTS `config_info_beta`;
CREATE TABLE `config_info_beta`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `data_id` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT 'data_id',
  `group_id` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT 'group_id',
  `app_name` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL COMMENT 'app_name',
  `content` longtext CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT 'content',
  `beta_ips` varchar(1024) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL COMMENT 'betaIps',
  `md5` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL COMMENT 'md5',
  `gmt_create` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `gmt_modified` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
  `src_user` text CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL COMMENT 'source user',
  `src_ip` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL COMMENT 'source ip',
  `tenant_id` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '' COMMENT '租户字段',
  `encrypted_data_key` text CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL COMMENT '秘钥',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_configinfobeta_datagrouptenant`(`data_id` ASC, `group_id` ASC, `tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin COMMENT = 'config_info_beta' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of config_info_beta
-- ----------------------------

-- ----------------------------
-- Table structure for config_info_tag
-- ----------------------------
DROP TABLE IF EXISTS `config_info_tag`;
CREATE TABLE `config_info_tag`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `data_id` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT 'data_id',
  `group_id` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT 'group_id',
  `tenant_id` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '' COMMENT 'tenant_id',
  `tag_id` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT 'tag_id',
  `app_name` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL COMMENT 'app_name',
  `content` longtext CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT 'content',
  `md5` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL COMMENT 'md5',
  `gmt_create` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `gmt_modified` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
  `src_user` text CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL COMMENT 'source user',
  `src_ip` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL COMMENT 'source ip',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_configinfotag_datagrouptenanttag`(`data_id` ASC, `group_id` ASC, `tenant_id` ASC, `tag_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin COMMENT = 'config_info_tag' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of config_info_tag
-- ----------------------------

-- ----------------------------
-- Table structure for config_tags_relation
-- ----------------------------
DROP TABLE IF EXISTS `config_tags_relation`;
CREATE TABLE `config_tags_relation`  (
  `id` bigint NOT NULL COMMENT 'id',
  `tag_name` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT 'tag_name',
  `tag_type` varchar(64) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL COMMENT 'tag_type',
  `data_id` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT 'data_id',
  `group_id` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT 'group_id',
  `tenant_id` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '' COMMENT 'tenant_id',
  `nid` bigint NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`nid`) USING BTREE,
  UNIQUE INDEX `uk_configtagrelation_configidtag`(`id` ASC, `tag_name` ASC, `tag_type` ASC) USING BTREE,
  INDEX `idx_tenant_id`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin COMMENT = 'config_tag_relation' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of config_tags_relation
-- ----------------------------

-- ----------------------------
-- Table structure for group_capacity
-- ----------------------------
DROP TABLE IF EXISTS `group_capacity`;
CREATE TABLE `group_capacity`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `group_id` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL DEFAULT '' COMMENT 'Group ID，空字符表示整个集群',
  `quota` int UNSIGNED NOT NULL DEFAULT 0 COMMENT '配额，0表示使用默认值',
  `usage` int UNSIGNED NOT NULL DEFAULT 0 COMMENT '使用量',
  `max_size` int UNSIGNED NOT NULL DEFAULT 0 COMMENT '单个配置大小上限，单位为字节，0表示使用默认值',
  `max_aggr_count` int UNSIGNED NOT NULL DEFAULT 0 COMMENT '聚合子配置最大个数，，0表示使用默认值',
  `max_aggr_size` int UNSIGNED NOT NULL DEFAULT 0 COMMENT '单个聚合数据的子配置大小上限，单位为字节，0表示使用默认值',
  `max_history_count` int UNSIGNED NOT NULL DEFAULT 0 COMMENT '最大变更历史数量',
  `gmt_create` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `gmt_modified` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_group_id`(`group_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin COMMENT = '集群、各Group容量信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of group_capacity
-- ----------------------------

-- ----------------------------
-- Table structure for his_config_info
-- ----------------------------
DROP TABLE IF EXISTS `his_config_info`;
CREATE TABLE `his_config_info`  (
  `id` bigint UNSIGNED NOT NULL,
  `nid` bigint UNSIGNED NOT NULL AUTO_INCREMENT,
  `data_id` varchar(255) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
  `group_id` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
  `app_name` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL COMMENT 'app_name',
  `content` longtext CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL,
  `md5` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
  `gmt_create` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `gmt_modified` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `src_user` text CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL,
  `src_ip` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
  `op_type` char(10) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL,
  `tenant_id` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '' COMMENT '租户字段',
  `encrypted_data_key` text CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL COMMENT '秘钥',
  PRIMARY KEY (`nid`) USING BTREE,
  INDEX `idx_gmt_create`(`gmt_create` ASC) USING BTREE,
  INDEX `idx_gmt_modified`(`gmt_modified` ASC) USING BTREE,
  INDEX `idx_did`(`data_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 66 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin COMMENT = '多租户改造' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of his_config_info
-- ----------------------------
INSERT INTO `his_config_info` VALUES (10, 45, 'natapp-share.yaml', 'DEFAULT_GROUP', '', 'natapp:\n  URL: http://r6a629ba.natappfree.cc', '1e72d04833c8e4e7ce86b84c5a59b9a1', '2026-04-16 20:16:16', '2026-04-16 20:16:16', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (13, 46, 'api-release-list.yaml', 'DEFAULT_GROUP', '', 'ls:\n auth:\n   excludePaths:\n     - /*/login\n     - /*/registry\n     - /auth/refresh/**\n     - /*/sendCaptcha\n     - /teacher/hot\n     - /wxLogin/**\n     - /category/main/enable\n     - /detail/**\n     - /remark/list\n     - /remark/star/**\n     - /fine\n     - /search/**\n     - /order/pay/**\n     - /order/payment/obtain\n     - /myCourse/saveProgress\n     - /myCourse/detailList\n     - /ai/chat/sse-connect/**\n     - /feign/**\n\n', '99ddd276aa1bbee341f326d2dea21e04', '2026-04-16 22:50:36', '2026-04-16 22:50:37', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (13, 47, 'api-release-list.yaml', 'DEFAULT_GROUP', '', 'ls:\n auth:\n   excludePaths:\n     - /*/login\n     - /*/registry\n     - /auth/refresh/**\n     - /*/sendCaptcha\n     - /teacher/hot\n     - /wxLogin/**\n     - /category/main/enable\n     - /detail/**\n     - /remark/list\n     - /remark/star/**\n     - /fine\n     - /search/**\n     - /order/pay/**\n     - /order/payment/obtain\n     - /myCourse/saveProgress\n     - /myCourse/detailList\n     - /ai/chat/sse-connect/**\n     - /feign/**\n     - /media/js/**\n\n', '8858f1992f66fa5a8cbe4b575233c172', '2026-04-16 22:56:02', '2026-04-16 22:56:03', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (13, 48, 'api-release-list.yaml', 'DEFAULT_GROUP', '', 'ls:\n auth:\n   excludePaths:\n     - /*/login\n     - /*/registry\n     - /auth/refresh/**\n     - /*/sendCaptcha\n     - /teacher/hot\n     - /wxLogin/**\n     - /category/main/enable\n     - /detail/**\n     - /remark/list\n     - /remark/star/**\n     - /fine\n     - /search/**\n     - /order/pay/**\n     - /order/payment/obtain\n     - /myCourse/saveProgress\n     - /myCourse/detailList\n     - /ai/chat/sse-connect/**\n     - /feign/**\n     - /js/**\n\n', 'd456daf0fb8eede0e12ae5f9911c39c6', '2026-04-16 23:28:59', '2026-04-16 23:29:00', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (13, 49, 'api-release-list.yaml', 'DEFAULT_GROUP', '', 'ls:\n auth:\n   excludePaths:\n     - /*/login\n     - /*/registry\n     - /auth/refresh/**\n     - /*/sendCaptcha\n     - /teacher/hot\n     - /wxLogin/**\n     - /category/main/enable\n     - /detail/**\n     - /remark/list\n     - /remark/star/**\n     - /fine\n     - /search/**\n     - /order/pay/**\n     - /order/payment/obtain\n     - /myCourse/saveProgress\n     - /myCourse/detailList\n     - /ai/chat/sse-connect/**\n     - /feign/**\n    \n\n', '8d980ac2b7af63a3dc1df8e5ff8574f5', '2026-04-26 21:59:31', '2026-04-26 21:59:31', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (13, 50, 'api-release-list.yaml', 'DEFAULT_GROUP', '', 'ls:\n auth:\n   excludePaths:\n     - /**/login\n     - /**/registry\n     - /auth/refresh/**\n     - /**/sendCaptcha\n     - /teacher/hot\n     - /wxLogin/**\n     - /category/main/enable\n     - /detail/**\n     - /remark/list\n     - /remark/star/**\n     - /fine\n     - /search/**\n     - /order/pay/**\n     - /order/payment/obtain\n     - /myCourse/saveProgress\n     - /myCourse/detailList\n     - /ai/chat/sse-connect/**\n     - /feign/**\n    \n\n', '7cc9ff2106f95b67c2e4e828eb6cee77', '2026-04-26 23:28:28', '2026-04-26 23:28:29', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (13, 51, 'api-release-list.yaml', 'DEFAULT_GROUP', '', 'ls:\n auth:\n   excludePaths:\n     - /**/login\n     - /**/registry\n     - /user/auth/refresh/**\n     - /**/sendCaptcha\n     - /teacher/hot\n     - /wxLogin/**\n     - /category/main/enable\n     - /detail/**\n     - /remark/list\n     - /remark/star/**\n     - /fine\n     - /search/**\n     - /order/pay/**\n     - /order/payment/obtain\n     - /myCourse/saveProgress\n     - /myCourse/detailList\n     - /ai/chat/sse-connect/**\n     - /feign/**\n    \n\n', '3a219a3c19ecd054c1f18dcf507ff95d', '2026-04-28 22:45:11', '2026-04-28 22:45:11', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (10, 52, 'natapp-share.yaml', 'DEFAULT_GROUP', '', 'natapp:\n  URL: http://k5d8e936.natappfree.cc', 'b40b45dcb1c182af5308b4c99e324ca9', '2026-04-28 23:01:57', '2026-04-28 23:01:58', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (13, 53, 'api-release-list.yaml', 'DEFAULT_GROUP', '', 'ls:\n auth:\n   excludePaths:\n     - /**/login\n     - /**/registry\n     - /user/auth/refresh/**\n     - /**/sendCaptcha\n     - /user/teacher/hot\n     - /user/wxLogin/**\n     - /course/category/main/enable\n     - /course/detail/**\n     - /course/remark/list\n     - /course/remark/star/**\n     - /course/fine\n     - /search/**\n     - /order/pay/**\n     - /order/payment/obtain\n     - /learn/myCourse/saveProgress\n     - /learn/myCourse/detailList\n     - /ai/chat/sse-connect/**\n    \n\n', 'deac9a7c0ce81cc9ae4e618e52276f0b', '2026-04-28 23:06:47', '2026-04-28 23:06:48', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (13, 54, 'api-release-list.yaml', 'DEFAULT_GROUP', '', 'ls:\n auth:\n   excludePaths:\n     - /**/login\n     - /**/registry\n     - /user/auth/refresh/**\n     - /**/sendCaptcha\n     - /user/teacher/hot\n     - /user/wxLogin/**\n     - /course/category/main/enable\n     - /course/detail/**\n     - /course/remark/list\n     - /course/remark/star/**\n     - /course/fine\n     - /search/**\n     - /order/pay/**\n     - /order/payment/obtain\n     - /learn/myCourse/saveProgress\n     - /learn/myCourse/detailList\n     - /ai/chat/sse-connect/**\n     - /**/static/**\n    \n\n', '478775f2e2f95990d54a4861371e6645', '2026-04-28 23:36:29', '2026-04-28 23:36:30', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (10, 55, 'natapp-share.yaml', 'DEFAULT_GROUP', '', 'natapp:\n  URL: http://r639fbea.natappfree.cc', 'cd6cba8a1d2fd0fd1e334373e65bb3ac', '2026-05-03 22:58:15', '2026-05-03 22:58:15', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (13, 56, 'api-release-list.yaml', 'DEFAULT_GROUP', '', 'ls:\n auth:\n   excludePaths:\n     - /**/login\n     - /**/registry\n     - /user/auth/refresh/**\n     - /**/sendCaptcha\n     - /user/teacher/hot\n     - /user/wxLogin/**\n     - /course/category/main/enable\n     - /**/detail/**\n     - /course/remark/list\n     - /course/remark/star/**\n     - /course/fine\n     - /search/**\n     - /order/pay/**\n     - /order/payment/obtain\n     - /learn/myCourse/saveProgress\n     - /learn/myCourse/detailList\n     - /ai/chat/sse-connect/**\n     - /**/static/**\n    \n\n', 'ddae01ccf90c8f02286c4c6da355a5e8', '2026-05-04 02:16:56', '2026-05-04 02:16:56', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (13, 57, 'api-release-list.yaml', 'DEFAULT_GROUP', '', 'ls:\n auth:\n   excludePaths:\n     - /**/login\n     - /**/registry\n     - /user/auth/refresh/**\n     - /**/sendCaptcha\n     - /user/teacher/hot\n     - /user/wxLogin/**\n     - /course/category/main/enable\n     - /user/student/detail/**\n     - /user/teacher/detail/**\n     - /course/remark/list\n     - /course/remark/star/**\n     - /course/fine\n     - /search/**\n     - /order/pay/**\n     - /order/payment/obtain\n     - /learn/myCourse/saveProgress\n     - /learn/myCourse/detailList\n     - /ai/chat/sse-connect/**\n     - /**/static/**\n    \n\n', '439e2a96356dd784404aa14da788aae7', '2026-05-04 02:17:37', '2026-05-04 02:17:38', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (10, 58, 'natapp-share.yaml', 'DEFAULT_GROUP', '', 'natapp:\n  URL: http://ef59f9e4.natappfree.cc', '99a9d69ff6e0deb223be837cdd10f8fc', '2026-05-04 23:53:49', '2026-05-04 23:53:49', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (10, 59, 'natapp-share.yaml', 'DEFAULT_GROUP', '', 'natapp:\n  URL: http://n2b9a4a7.natappfree.cc', 'e9f2fc7a2ca3d2b5ff906274f159ff8d', '2026-05-04 23:56:16', '2026-05-04 23:56:16', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (10, 60, 'natapp-share.yaml', 'DEFAULT_GROUP', '', 'natapp:\n  URL: http://n2b9a4a7.natappfree.cc', 'e9f2fc7a2ca3d2b5ff906274f159ff8d', '2026-05-04 23:59:23', '2026-05-04 23:59:23', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (10, 61, 'natapp-share.yaml', 'DEFAULT_GROUP', '', 'natapp:\n  URL: http://n2b9a4a7.natappfree.cc', 'e9f2fc7a2ca3d2b5ff906274f159ff8d', '2026-05-05 21:11:35', '2026-05-05 21:11:35', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (13, 62, 'api-release-list.yaml', 'DEFAULT_GROUP', '', 'ls:\n auth:\n   excludePaths:\n     - /**/login\n     - /**/registry\n     - /user/auth/refresh/**\n     - /**/sendCaptcha\n     - /user/teacher/hot\n     - /user/wxLogin/**\n     - /course/category/main/enable\n     - /user/student/detail/**\n     - /user/teacher/detail/**\n     - /course/detail/**\n     - /course/remark/list\n     - /course/remark/star/**\n     - /course/fine\n     - /search/**\n     - /order/pay/**\n     - /order/payment/obtain\n     - /learn/myCourse/saveProgress\n     - /learn/myCourse/detailList\n     - /ai/chat/sse-connect/**\n     - /**/static/**\n    \n\n', '12ee9b05f52dab7c245b237eea68828b', '2026-05-09 22:39:15', '2026-05-09 22:39:15', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (10, 63, 'natapp-share.yaml', 'DEFAULT_GROUP', '', 'natapp:\n  URL: http://n2b9a4a7.natappfree.cc', 'e9f2fc7a2ca3d2b5ff906274f159ff8d', '2026-05-10 04:41:51', '2026-05-10 04:41:52', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (13, 64, 'api-release-list.yaml', 'DEFAULT_GROUP', '', 'ls:\n auth:\n   excludePaths:\n     - /user/login\n     - /**/registry\n     - /user/auth/refresh/**\n     - /**/sendCaptcha\n     - /user/teacher/hot\n     - /user/wxLogin/**\n     - /course/category/main/enable\n     - /user/student/detail/**\n     - /user/teacher/detail/**\n     - /course/detail/**\n     - /course/remark/list\n     - /course/remark/star/**\n     - /course/fine\n     - /search/**\n     - /order/pay/**\n     - /order/payment/obtain\n     - /learn/myCourse/saveProgress\n     - /learn/myCourse/detailList\n     - /ai/chat/sse-connect/**\n     - /**/static/**\n    \n\n', '74abd94f2d06534965dd3b4510571831', '2026-05-10 15:38:48', '2026-05-10 15:38:48', 'nacos', '192.168.204.1', 'U', '', '');
INSERT INTO `his_config_info` VALUES (10, 65, 'natapp-share.yaml', 'DEFAULT_GROUP', '', 'natapp:\n  URL: http://w539bf68.natappfree.cc', '3de0cadc36355e368b8cd9f70673202e', '2026-05-12 15:36:13', '2026-05-12 15:36:13', 'nacos', '192.168.204.1', 'U', '', '');

-- ----------------------------
-- Table structure for permissions
-- ----------------------------
DROP TABLE IF EXISTS `permissions`;
CREATE TABLE `permissions`  (
  `role` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `resource` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `action` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  UNIQUE INDEX `uk_role_permission`(`role` ASC, `resource` ASC, `action` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of permissions
-- ----------------------------

-- ----------------------------
-- Table structure for roles
-- ----------------------------
DROP TABLE IF EXISTS `roles`;
CREATE TABLE `roles`  (
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `role` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  UNIQUE INDEX `idx_user_role`(`username` ASC, `role` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of roles
-- ----------------------------
INSERT INTO `roles` VALUES ('nacos', 'ROLE_ADMIN');

-- ----------------------------
-- Table structure for tenant_capacity
-- ----------------------------
DROP TABLE IF EXISTS `tenant_capacity`;
CREATE TABLE `tenant_capacity`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `tenant_id` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL DEFAULT '' COMMENT 'Tenant ID',
  `quota` int UNSIGNED NOT NULL DEFAULT 0 COMMENT '配额，0表示使用默认值',
  `usage` int UNSIGNED NOT NULL DEFAULT 0 COMMENT '使用量',
  `max_size` int UNSIGNED NOT NULL DEFAULT 0 COMMENT '单个配置大小上限，单位为字节，0表示使用默认值',
  `max_aggr_count` int UNSIGNED NOT NULL DEFAULT 0 COMMENT '聚合子配置最大个数',
  `max_aggr_size` int UNSIGNED NOT NULL DEFAULT 0 COMMENT '单个聚合数据的子配置大小上限，单位为字节，0表示使用默认值',
  `max_history_count` int UNSIGNED NOT NULL DEFAULT 0 COMMENT '最大变更历史数量',
  `gmt_create` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `gmt_modified` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_tenant_id`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin COMMENT = '租户容量信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of tenant_capacity
-- ----------------------------

-- ----------------------------
-- Table structure for tenant_info
-- ----------------------------
DROP TABLE IF EXISTS `tenant_info`;
CREATE TABLE `tenant_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `kp` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NOT NULL COMMENT 'kp',
  `tenant_id` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '' COMMENT 'tenant_id',
  `tenant_name` varchar(128) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT '' COMMENT 'tenant_name',
  `tenant_desc` varchar(256) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL COMMENT 'tenant_desc',
  `create_source` varchar(32) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin NULL DEFAULT NULL COMMENT 'create_source',
  `gmt_create` bigint NULL DEFAULT NULL COMMENT '创建时间',
  `gmt_modified` bigint NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_tenant_info_kptenantid`(`kp` ASC, `tenant_id` ASC) USING BTREE,
  INDEX `idx_tenant_id`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_bin COMMENT = 'tenant_info' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of tenant_info
-- ----------------------------

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `password` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `enabled` tinyint(1) NOT NULL,
  PRIMARY KEY (`username`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES ('nacos', '$2a$10$EuWPZHzz32dJN7jexM34MOeYirDdFAZm2kuWj7VEOJhhZkDrxfvUu', 1);

SET FOREIGN_KEY_CHECKS = 1;
