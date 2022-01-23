/* 机构密钥功能修复*/
UPDATE core_organ_key_conf c,(select conf_id from core_organ_key_conf where sys_key is not null) t SET c.ORGAN_KEY = c.sys_key, c.sys_key=null, c.ext_param=null WHERE c.conf_id = t.conf_id;

ALTER TABLE `woopayx`.`acct_log_apply` CHANGE COLUMN `APPLY_STATUS` `APPLY_STATUS` VARCHAR(2) CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_0900_ai_ci' NOT NULL COMMENT '申请状态:I-初始 S-成功 F-失败  P-处理中';

ALTER TABLE `woopayx`.`acct_log_apply` CHANGE COLUMN `ACCT_TYPE` `ACCT_TYPE` VARCHAR(2) CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_0900_ai_ci' NOT NULL COMMENT '账户类型（00-企业，01-个体, 02-个人）' ;

INSERT INTO `sys_menu` VALUES (10597,'资金操作记录',NULL,'/order/orderlogfund/merchant/index',10599,NULL,999,'0','0','2018-01-20 13:17:19','2018-07-29 13:38:19','0',1);
INSERT INTO `sys_menu` VALUES (10598,'资金操作记录查看','mchnt_data_orderlogfund_view',NULL,10597,NULL,999,'0','1','2018-01-20 13:17:19','2018-07-29 13:38:19','0',1);
INSERT INTO `sys_menu` VALUES (10599,'商户资金操作记录',NULL,'/order',-1,NULL,999,'0','0','2022-01-19 10:14:08',NULL,'0',1);

INSERT INTO `sys_menu` VALUES (10600,'订单调整记录表查看','order_orderlogadjust_view',NULL,10439,'1',999,'0','1','2018-05-15 21:35:18','2018-07-29 13:38:59','0',1);
INSERT INTO `sys_menu` VALUES (11601,'还款订单管理',NULL,'/order/orderlogrepay/index',10196,'icon-erji-tixiantongjiguanli',999,'0','0','2018-05-15 21:35:18','2018-07-29 13:38:59','0',1);
INSERT INTO `sys_menu` VALUES (11602,'还款订单查看','order_orderlogrepay_view',NULL,11601,NULL,999,'0','1','2018-05-15 21:35:18','2018-07-29 13:38:59','0',1);
INSERT INTO `sys_menu` VALUES (11603,'订单调整记录表查看','order_orderlogadjust_view',NULL,11061,'1',999,'0','1','2018-05-15 21:35:18','2018-07-29 13:38:59','0',1);

/*删除原营销订单管理*/
DELETE FROM sys_menu WHERE menu_id in (select menu_id from (SELECT menu_id FROM woopayx.sys_menu where menu_id=10450 or parent_id=10450) as temp);

ALTER TABLE `woopayx`.`order_log_fund`
CHANGE COLUMN `RESERVE1` `RESERVE1` VARCHAR(64) CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_0900_ai_ci' NULL DEFAULT NULL COMMENT '提现方式:0-快速到账 1-普通到账' ;

ALTER TABLE `woopayx`.`order_log_fund`
ADD UNIQUE INDEX `order_log_fund_idx_1` (`OUT_ORDER_ID` ASC, `action_type` ASC) VISIBLE;

ALTER TABLE `woopayx`.`order_log_fund`
ADD INDEX `order_log_fund_idx_2` (`action_type` ASC, `BLNG_SRC_ID` ASC) INVISIBLE;

Executing:
ALTER TABLE `woopayx`.`order_log_fund`
ADD INDEX `order_log_fund_idex_3` (`action_type` ASC, `ORDER_STATUS` ASC) VISIBLE;

/*设置更新信贷借据及还款计划结果标志*/
ALTER TABLE `woopayx`.`order_log_pay` ADD INDEX `order_log_pay_index_reserve1` (`RESERVE1` ASC) VISIBLE;
ALTER TABLE `woopayx`.`order_log_pay` CHANGE COLUMN `RESERVE1` `RESERVE1` CHAR(1) CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci' NULL DEFAULT 'I' COMMENT '调信贷中心更新借据及还款计划结果标志：I-初始状态 S-更新成功  F-更新失败' ;
ALTER TABLE `woopayx`.`order_log_pay` CHANGE COLUMN `RESERVE2` `RESERVE2` VARCHAR(64) CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci' NULL DEFAULT NULL COMMENT '通道支付流水号' ;
ALTER TABLE `woopayx`.`order_log_pay` CHANGE COLUMN `RESERVE3` `RESERVE3` VARCHAR(8) CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_general_ci' NULL DEFAULT NULL COMMENT '订单超时时间' ;

