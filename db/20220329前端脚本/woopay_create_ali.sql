--新用户消息通知
INSERT INTO `woopayx_message`.`message_event` (`event_id`, `event_name`, `event_description`, `encrypt_rule_id`, `sign_rule_id`, `retry_rule_id`, `data_rule_id`, `route_rule_id`, `template_id`, `meta_data`, `created_time`, `updated_time`, `email_template_id`) VALUES ('EventId_00014', '新用户通知', '新用户通知', 'EN_0001', 'sign_0001', '0002', 'dataRule0001', '0003', '0008', NULL, '2022-01-10 08:20:12', '2022-01-08 09:29:53', 'emailId_0000');
INSERT INTO `woopayx_message`.`sms_template` (`template_id`, `template_name`, `template_content`, `meta_data`) VALUES ('0008', '新用户通知', '欢迎使用Chydan拆蛋！您已支付完成并通过电子签名签署完成首个拆蛋订单！Chydan拆蛋可以将您的消费拆成4次付。每次支付间隔双周，周几买，尾款就周几付！', NULL);

--修改客户操作日志表默认值
update cr_customer_operate_log set resp_code='S' where resp_code is null;
alter table cr_customer_operate_log alter column resp_code set default 'S';

--个人电子签章信息表
DROP TABLE IF EXISTS `order_eseal_cust_info`;
CREATE TABLE `order_eseal_cust_info` (
                                         `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
                                         `customer_id` varchar(64) NOT NULL COMMENT '客户编号',
                                         `apply_id` varchar(64) NOT NULL COMMENT '注册申请证书账号',
                                         `cert_id` varchar(64) DEFAULT NULL COMMENT '证书编号',
                                         `subject_dn` varchar(256) DEFAULT NULL COMMENT '证书主题，即该证书代表的个人或企业的名称等信息',
                                         `issuer_dn` varchar(256) DEFAULT NULL COMMENT '颁发机构',
                                         `cert_start_time` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '有效期开始时间',
                                         `cert_stop_time` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '有效期截止时间',
                                         `cert_revoked_time` varchar(14) DEFAULT NULL COMMENT '吊销日期',
                                         `cert_revoked_reason` varchar(14) DEFAULT NULL COMMENT '吊销原因',
                                         `apply_status` varchar(2) DEFAULT NULL COMMENT '申请状态码',
                                         `eseal_file_id` varchar(64) DEFAULT NULL COMMENT '电子签章文件id',
                                         `download_status` varchar(2) DEFAULT NULL COMMENT '下载状态',
                                         `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                         `updated_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                         PRIMARY KEY (`id`),
                                         KEY `cus_eseal_query` (`customer_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=28 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='客户电子签章信息表';

SET FOREIGN_KEY_CHECKS = 1;

--企业电子签章信息表
DROP TABLE IF EXISTS `acct_eseal_ent_info`;
CREATE TABLE `acct_eseal_ent_info` (
                                       `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
                                       `user_type` varchar(1) NOT NULL COMMENT '企业类型',
                                       `user_id` varchar(64) NOT NULL COMMENT '用户编号',
                                       `apply_id` varchar(64) NOT NULL COMMENT '注册申请证书账号',
                                       `cert_id` varchar(64) DEFAULT NULL COMMENT '证书编号',
                                       `subject_dn` varchar(256) DEFAULT NULL COMMENT '证书主题，即该证书代表的个人或企业的名称等信息',
                                       `issuer_dn` varchar(256) DEFAULT NULL COMMENT '颁发机构',
                                       `cert_start_time` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '有效期开始时间',
                                       `cert_stop_time` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '有效期截止时间',
                                       `cert_revoked_time` varchar(14) DEFAULT NULL COMMENT '吊销日期',
                                       `cert_revoked_reason` varchar(14) DEFAULT NULL COMMENT '吊销原因',
                                       `apply_status` varchar(2) DEFAULT NULL COMMENT '申请状态码',
                                       `eseal_file_id` varchar(64) DEFAULT NULL COMMENT '电子签章文件id',
                                       `download_status` varchar(2) DEFAULT NULL COMMENT '下载状态',
                                       `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                       `updated_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                       PRIMARY KEY (`id`),
                                       KEY `user_query` (`user_type`,`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='企业电子签章信息表';

SET FOREIGN_KEY_CHECKS = 1;

--去除企业社会信息代码中的空格
update  core_organ_expand_info  set PARAM_VALUE = REPLACE(PARAM_VALUE ,' ','') where PARAM_NAME='CorporationInfo'

