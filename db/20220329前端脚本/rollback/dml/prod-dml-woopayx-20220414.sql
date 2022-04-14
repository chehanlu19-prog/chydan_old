
DROP TABLE IF EXISTS `cr_customer_operate_log`;
ALTER TABLE cr_customer_operate_log_bak RENAME TO cr_customer_operate_log;

DROP TABLE IF EXISTS `sys_menu`;
ALTER TABLE sys_menu_bak RENAME TO sys_menu;
