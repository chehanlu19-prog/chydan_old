/* 机构密钥功能修复*/
UPDATE core_organ_key_conf c,(select conf_id from core_organ_key_conf where sys_key is not null) t SET c.ORGAN_KEY = c.sys_key, c.sys_key=null, c.ext_param=null WHERE c.conf_id = t.conf_id;

ALTER TABLE `woopayx`.`acct_log_apply` CHANGE COLUMN `APPLY_STATUS` `APPLY_STATUS` VARCHAR(2) CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_0900_ai_ci' NOT NULL COMMENT '申请状态:I-初始 S-成功 F-失败  P-处理中';
