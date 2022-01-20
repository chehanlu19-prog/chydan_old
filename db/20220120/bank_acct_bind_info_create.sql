CREATE TABLE IF NOT EXISTS `woopayx`.`bank_acct_bind_info` (
  `bind_log_id` VARCHAR(64) NOT NULL COMMENT '主键',
  `bind_type` CHAR(1) NOT NULL COMMENT '绑定类型：0-提现 1-快捷',
  `blng_src_tp` VARCHAR(2) NOT NULL COMMENT '所属源类型：M-商户 P-平台 F-资方 I-个人',
  `blng_src_id` VARCHAR(32) NOT NULL COMMENT '所属源编号：机构编号或客户编号',
  `blng_src_name` VARCHAR(128) NULL COMMENT '所属源名称：机构名称或客户名称',
  `gallery_id` VARCHAR(32) NOT NULL COMMENT '通道编号',
  `bank_id` VARCHAR(32) NOT NULL COMMENT '银行编码',
  `bank_name` VARCHAR(128) NOT NULL COMMENT '开户行名称',
  `bank_acct_no` VARCHAR(32) NOT NULL COMMENT '银行账户号',
  `bank_acct_name` VARCHAR(128) NULL,
  `bank_phone` VARCHAR(16) NULL COMMENT '银行预留手机号',
  `card_type` CHAR(2) NOT NULL COMMENT '卡类型：10-借记账户 20-贷记账户',
  `bind_status` CHAR(1) NOT NULL COMMENT '0-已绑定  1-已解绑',
  `created_time` DATETIME NOT NULL COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL COMMENT '最后更新时间',
  PRIMARY KEY (`bind_log_id`),
  INDEX `bank_acct_bind_info_idx_1` (`bind_type` ASC, `blng_src_tp` ASC, `blng_src_id` ASC, `card_type` ASC, `bind_status` ASC) INVISIBLE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COMMENT = '银行账户绑定信息表';


insert into bank_acct_bind_info (
`bind_log_id`,
`bind_type`,
`blng_src_tp`,
`blng_src_id`,
`blng_src_name`,
`gallery_id`,
`bank_id`,
`bank_name`,
`bank_acct_no`,
`bank_acct_name`,
`bank_phone`,
`card_type`,
`bind_status`,
`created_time`,
`updated_time`)
 SELECT a.GALLERY_REQ_ID, '0', a.blng_src_tp, a.blng_src_id, a.blng_src_name, a.gallery_id,  JSON_UNQUOTE(json_extract(c.param_value, '$.bankID')), cc.BANK_NAME ,JSON_UNQUOTE(json_extract(a.APPLY_DATA, '$.bindBankCardInfo.bankAcctNo')), JSON_UNQUOTE(json_extract(a.APPLY_DATA, '$.bindBankCardInfo.name')), JSON_UNQUOTE(json_extract(a.APPLY_DATA, '$.bindBankCardInfo.bankPhoneNumber')), '10', '0', now(), now() FROM woopayx.acct_log_apply a left join core_organ_expand_info c on a.blng_src_id = c.organ_id left join core_open_bank_code cc on cc.bank_id=JSON_UNQUOTE(json_extract(c.param_value, '$.bankID')) where a.APPLY_TYPE='02' and a.APPLY_STATUS='S' and c.param_name='BankAccount';