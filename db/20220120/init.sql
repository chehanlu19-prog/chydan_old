/* 机构密钥功能修复*/
UPDATE core_organ_key_conf c,(select conf_id from core_organ_key_conf where sys_key is not null) t SET c.ORGAN_KEY = c.sys_key, c.sys_key=null, c.ext_param=null WHERE c.conf_id = t.conf_id;

ALTER TABLE `woopayx`.`acct_log_apply` CHANGE COLUMN `APPLY_STATUS` `APPLY_STATUS` VARCHAR(2) CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_0900_ai_ci' NOT NULL COMMENT '申请状态:I-初始 S-成功 F-失败  P-处理中';

ALTER TABLE `woopayx`.`acct_log_apply` CHANGE COLUMN `ACCT_TYPE` `ACCT_TYPE` VARCHAR(2) CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_0900_ai_ci' NOT NULL COMMENT '账户类型（00-企业，01-个体, 02-个人）' ;

INSERT INTO `sys_menu` VALUES (10597,'资金操作记录',NULL,'/order/orderlogfund/merchant/index',10599,NULL,999,'0','0','2018-01-20 13:17:19','2018-07-29 13:38:19','0',1);
INSERT INTO `sys_menu` VALUES (10598,'资金操作记录查看','mchnt_data_orderlogfund_view',NULL,10597,NULL,999,'0','1','2018-01-20 13:17:19','2018-07-29 13:38:19','0',1);
INSERT INTO `sys_menu` VALUES (10599,'商户资金操作记录',NULL,'/order',-1,NULL,999,'0','0','2022-01-19 10:14:08',NULL,'0',1);