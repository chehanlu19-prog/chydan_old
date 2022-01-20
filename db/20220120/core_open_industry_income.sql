-- 删除商户进件行业类别（支付宝、银联），只保留微信
DELETE FROM `woopayx`.`core_open_industry_income` WHERE TYPE in ('02','03');