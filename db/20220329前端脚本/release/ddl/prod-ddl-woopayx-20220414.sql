
-- 日志表
DROP TABLE IF EXISTS `contract_log_info`;
CREATE TABLE `contract_log_info` (
     `id` int NOT NULL AUTO_INCREMENT COMMENT 'id',
     `order_id` varchar(64) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '订单id',
     `req_url` varchar(64) COLLATE utf8mb4_general_ci NOT NULL COMMENT '请求url',
     `req_param` text COLLATE utf8mb4_general_ci COMMENT '请求参数',
     `rsp_info` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '响应结果',
     `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
     `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
     PRIMARY KEY (`id`),
     KEY `idx_1` (`req_url`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='请求日志表';


-- 模板表
DROP TABLE IF EXISTS `contract_templet_info`;
CREATE TABLE `contract_templet_info` (
     `id` int NOT NULL AUTO_INCREMENT COMMENT 'id',
     `funder_id` varchar(64) COLLATE utf8mb4_general_ci NOT NULL COMMENT '资方id',
     `funder_name` varchar(64) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '资方名称',
     `templet_id` varchar(64) COLLATE utf8mb4_general_ci NOT NULL COMMENT '模板id',
     `templet_name` varchar(64) COLLATE utf8mb4_general_ci NOT NULL COMMENT '模板名称',
     `templet_category` varchar(64) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '模板分类',
     `channel_type` varchar(2) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '渠道：00-线上，01-线下',
     `good_type` varchar(2) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '商品类型：00-实体，01-非实体',
     `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
     `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
     PRIMARY KEY (`id`),
     KEY `idx_1` (`funder_id`,`channel_type`,`good_type`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='资方模板表';

-- 合同异常表
DROP TABLE IF EXISTS `order_contract_expt`;
CREATE TABLE `order_contract_expt` (
   `id` int NOT NULL AUTO_INCREMENT COMMENT 'id',
   `expt_desc` varchar(64) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '异常描述',
   `expt_scences` varchar(4) COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点',
   `expt_status` varchar(64) COLLATE utf8mb4_general_ci NOT NULL COMMENT '状态：01异常中，02异常已处理，03-异常未解决',
   `retry_num` tinyint NOT NULL COMMENT '重试次数',
   `contract_id` varchar(64) COLLATE utf8mb4_general_ci NOT NULL COMMENT '合同id',
   `order_id` varchar(64) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '订单id',
   `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
   `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
   `node_msg` TEXT COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '用于存放节点需要的内容',
   PRIMARY KEY (`id`),
   KEY `idx_1` (`expt_status`,`retry_num`)
) ENGINE=InnoDB  DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='异常处理表';


-- 合同表
DROP TABLE IF EXISTS `order_contract_info`;
CREATE TABLE `order_contract_info` (
   `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
   `order_id` varchar(64) NOT NULL COMMENT '订单ID',
   `out_order_id` varchar(64) NOT NULL COMMENT '外部订单ID',
   `ts_contract_id` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci DEFAULT NULL COMMENT '分期合同ID',
   `ts_contract_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci DEFAULT NULL COMMENT '分期合同名称',
   `ts_contract_status` varchar(2) CHARACTER SET utf8 COLLATE utf8_general_ci DEFAULT NULL COMMENT '分期合同状态:01-签署中,02-已完成,03-签署失败',
   `ts_valid_date` datetime DEFAULT NULL COMMENT '分期合同生效日期',
   `ts_invalid_date` datetime DEFAULT NULL COMMENT '分期合同失效日期',
   `ts_contract_file_id` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci DEFAULT NULL COMMENT '分期合同文件编号',
   `ts_contract_file_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci DEFAULT NULL COMMENT '分期合同文件名称',
   `ts_bucket_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci DEFAULT NULL COMMENT '分期合同文件桶名',
   `ts_download_type` varchar(2) CHARACTER SET utf8 COLLATE utf8_general_ci DEFAULT NULL COMMENT '分期合同下载状态：01未下载,02已下载',
   `ts_download_err_desc` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci DEFAULT NULL COMMENT '分期合同下载错误描述',
   `ap_contract_id` varchar(64) DEFAULT NULL COMMENT '转让合同id',
   `ap_contract_name` varchar(64) DEFAULT NULL COMMENT '转让合同名称',
   `ap_contract_status` varchar(2) DEFAULT NULL COMMENT '转让合同状态:01-签署中,02-已完成,03-签署失败',
   `ap_valid_date` datetime DEFAULT NULL COMMENT '转让合同生效日期',
   `ap_invalid_date` datetime DEFAULT NULL COMMENT '转让合同失效日期',
   `ap_contract_file_id` varchar(64) DEFAULT NULL COMMENT '转让合同文件id',
   `ap_contract_file_name` varchar(64) DEFAULT NULL COMMENT '转让合同文件名称',
   `ap_bucket_name` varchar(64) DEFAULT NULL COMMENT '转让合同桶名',
   `ap_download_type` varchar(2) DEFAULT NULL COMMENT '转让合同下载状态：01未下载,02已下载',
   `ap_download_err_desc` varchar(255) DEFAULT NULL COMMENT '转让合同下载错误描述',
   `funder_id` varchar(64) NOT NULL COMMENT '资金方编号',
   `funder_name` varchar(64) DEFAULT NULL COMMENT '资金方',
   `customer_id` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '客户号',
   `customer_name` varchar(64) DEFAULT NULL COMMENT '客户名称',
   `merchant_id` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '商户号',
   `merchant_name` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci DEFAULT NULL COMMENT '商户名称',
   `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
   `updated_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
   `subject` varchar(260) DEFAULT NULL COMMENT '订单标题',
   PRIMARY KEY (`id`),
   KEY `idx_1` (`order_id`,`customer_id`) USING BTREE COMMENT '用户订单详情页查询',
   KEY `idx_2` (`customer_id`) USING BTREE COMMENT '用户四次付协议查询',
   KEY `idx_3` (`ts_contract_id`) USING BTREE COMMENT '分期合同id',
   KEY `idx_4` (`order_id`,`out_order_id`,`ts_valid_date`,`ap_valid_date`) USING BTREE COMMENT '资方',
   KEY `idx_5` (`out_order_id`,`ts_valid_date`,`ap_valid_date`) USING BTREE COMMENT '商家',
   KEY `idx_6` (`ap_contract_id`) USING BTREE COMMENT '转让合同id'
) ENGINE=InnoDB  DEFAULT CHARSET=utf8 COMMENT='合同订单表';

alter table cr_customer_operate_log alter column resp_code set default 'S';


-- 个人电子签章信息表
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

-- 企业电子签章信息表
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