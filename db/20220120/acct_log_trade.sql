-- 记账流水表，增加索引
ALTER TABLE `woopayx`.`acct_log_trade`
ADD INDEX `index2` (`BOOK_NO` ASC, `ORDER_ID` ASC, `TRX_SCENES` ASC) VISIBLE;
;

-- 开户申请流水表，增加索引
ALTER TABLE `woopayx`.`acct_log_apply`
ADD INDEX `index2` (`BLNG_SRC_ID` ASC, `BLNG_SRC_TP` ASC, `GALLERY_ID` ASC, `APPLY_TYPE` ASC, `DELETED_FLAG` ASC) VISIBLE;
;
