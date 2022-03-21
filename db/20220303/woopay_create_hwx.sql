use woopayx;
ALTER TABLE core_customer_inf add credit_status char(2)  CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci'  DEFAULT '00' COMMENT '授信状态' ;
ALTER TABLE core_customer_inf add err_auth_num char(2)  CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci'  DEFAULT '0' COMMENT '实名失败次数' ;
ALTER TABLE core_customer_inf add err_face_num char(2)  CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci'  DEFAULT '0' COMMENT '人脸失败次数' ;
ALTER TABLE core_customer_inf add id_name varchar(32)  CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci'  DEFAULT '0' COMMENT '姓名' ;
ALTER TABLE core_customer_inf add id_no varchar(64)  CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci'  DEFAULT NULL COMMENT '身份证号' ;
ALTER TABLE core_customer_inf add err_code varchar(64)  CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci'  DEFAULT NULL COMMENT '失败原因' ;
ALTER TABLE core_customer_inf add face_img varchar(128)  CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci'  DEFAULT NULL COMMENT '人脸图片(oss地址)' ;

--将客户信息表 id_card_info 拆分成id_name id_no phone_number
UPDATE core_customer_inf SET id_no=REPLACE(json_extract(ID_CARD_INFO,'$.idNo'),'"',''), id_name=REPLACE(json_extract(ID_CARD_INFO,'$.name'),'"','')

DROP TABLE IF EXISTS `cr_customer_operate_log`;
CREATE TABLE `cr_customer_operate_log` (
   `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
   `operate_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '操作流水编号',
   `customer_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '客户号',
   `order_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '订单编号',
   `invoke_drctn` char(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '调用方向 00小程序调支付 01支付调风控',
   `invoke_type` char(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调用类型 00实名认证 01人脸识别 02全额付 03四次付主动 04四次付被动',
   `head_info` json DEFAULT NULL COMMENT '请求头信息',
   `req_info` json DEFAULT NULL COMMENT '请求信息',
   `resp_info` json DEFAULT NULL COMMENT '响应信息',
   `invoke_status` char(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '调用状态 01成功 00失败',
   `resp_code` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '返回码',
   `resp_msg` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '返回描述',
   `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
   `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
   PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='客户操作流水表';

--订单流水表新增支用状态
--alter table order_log_pay add risk_spend_status varchar(2)
--alter table order_log_gallery add TRX_PAY_TIME varchar(17) COMMENT '交易完成时间';
--alter table order_log_split add TRX_PAY_TIME varchar(17) COMMENT '交易完成时间';

ALTER TABLE order_log_pay add risk_spend_status varchar(2)  CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci'  DEFAULT '00' COMMENT '支用状态' ;
ALTER TABLE order_log_gallery add TRX_PAY_TIME varchar(17)  CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci'   COMMENT '交易完成时间' ;
ALTER TABLE order_log_split add TRX_PAY_TIME varchar(17)  CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci'   COMMENT '交易完成时间' ;
