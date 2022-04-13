
-- bak
DROP TABLE IF EXISTS `cr_customer_operate_log_bak`;
create table cr_customer_operate_log_bak like cr_customer_operate_log;
insert into cr_customer_operate_log_bak select * from cr_customer_operate_log;

DROP TABLE IF EXISTS `sys_menu_bak`;
create table sys_menu_bak like sys_menu;
insert into sys_menu_bak select * from sys_menu;




use woopayx;
--修改客户操作日志表默认值
update cr_customer_operate_log set resp_code='S' where resp_code is null;
alter table cr_customer_operate_log alter column resp_code set default 'S';

-------资方四次付协议管理
insert into `sys_menu` ( `parent_id`, `path`, `permission`, `type`, `icon`, `del_flag`, `create_time`, `sort`, `update_time`, `name`, `tenant_id`)
values ( '10474', '/eseal/ordercontractinfo/index', '', '0', 'icon-bangzhushouji', '0', '2018-01-20 13:17:19', '8', '2018-07-29 13:38:19', '四次付协议管理', 1);

set @parentId = @@identity;
insert into `sys_menu` ( `parent_id`, `permission`, `type`, `path`, `icon`, `del_flag`, `create_time`, `sort`, `update_time`, `name`, `tenant_id`)
SELECT @parentId, 'order_ordercontractinfo_view', '1', null, '1',  '0', '2018-05-15 21:35:18', '0', '2018-07-29 13:38:59', '查看', 1;
insert into `sys_menu` ( `parent_id`, `permission`, `type`, `path`, `icon`, `del_flag`, `create_time`, `sort`, `update_time`, `name`, `tenant_id`)
SELECT @parentId, 'order_ordercontractinfo_add', '1', null, '1',  '0', '2018-05-15 21:35:18', '1', '2018-07-29 13:38:59', '新增', 1;
insert into `sys_menu` ( `parent_id`, `permission`, `type`, `path`, `icon`,  `del_flag`, `create_time`, `sort`, `update_time`, `name`, `tenant_id`)
SELECT @parentId, 'order_ordercontractinfo_edit', '1', null, '1',  '0', '2018-05-15 21:35:18', '2', '2018-07-29 13:38:59', '修改', 1;
insert into `sys_menu` ( `parent_id`, `permission`, `type`, `path`, `icon`, `del_flag`, `create_time`, `sort`, `update_time`, `name`, `tenant_id`)
SELECT @parentId, 'order_ordercontractinfo_del', '1', null, '1',  '0', '2018-05-15 21:35:18', '3', '2018-07-29 13:38:59', '删除', 1;
insert into `sys_menu` ( `parent_id`, `permission`, `type`, `path`, `icon`, `del_flag`, `create_time`, `sort`, `update_time`, `name`, `tenant_id`)
SELECT @parentId, 'order_ordercontractinfo_export', '1', null, '1',  '0', '2018-05-15 21:35:18', '3', '2018-07-29 13:38:59', '导入导出', 1;

-------商户四次付协议管理
insert into `sys_menu` ( `parent_id`, `path`, `permission`, `type`, `icon`, `del_flag`, `create_time`, `sort`, `update_time`, `name`, `tenant_id`)
values ( '10475', '/eseal/ordercontractinfo_m/index', '', '0', 'icon-bangzhushouji', '0', '2018-01-20 13:17:19', '8', '2018-07-29 13:38:19', '四次付协议管理', 1);

set @parentId = @@identity;
insert into `sys_menu` ( `parent_id`, `permission`, `type`, `path`, `icon`, `del_flag`, `create_time`, `sort`, `update_time`, `name`, `tenant_id`)
SELECT @parentId, 'order_ordercontractinfo_view', '1', null, '1',  '0', '2018-05-15 21:35:18', '0', '2018-07-29 13:38:59', '查看', 1;
insert into `sys_menu` ( `parent_id`, `permission`, `type`, `path`, `icon`, `del_flag`, `create_time`, `sort`, `update_time`, `name`, `tenant_id`)
SELECT @parentId, 'order_ordercontractinfo_add', '1', null, '1',  '0', '2018-05-15 21:35:18', '1', '2018-07-29 13:38:59', '新增', 1;
insert into `sys_menu` ( `parent_id`, `permission`, `type`, `path`, `icon`,  `del_flag`, `create_time`, `sort`, `update_time`, `name`, `tenant_id`)
SELECT @parentId, 'order_ordercontractinfo_edit', '1', null, '1',  '0', '2018-05-15 21:35:18', '2', '2018-07-29 13:38:59', '修改', 1;
insert into `sys_menu` ( `parent_id`, `permission`, `type`, `path`, `icon`, `del_flag`, `create_time`, `sort`, `update_time`, `name`, `tenant_id`)
SELECT @parentId, 'order_ordercontractinfo_del', '1', null, '1',  '0', '2018-05-15 21:35:18', '3', '2018-07-29 13:38:59', '删除', 1;
insert into `sys_menu` ( `parent_id`, `permission`, `type`, `path`, `icon`, `del_flag`, `create_time`, `sort`, `update_time`, `name`, `tenant_id`)
SELECT @parentId, 'order_ordercontractinfo_export', '1', null, '1',  '0', '2018-05-15 21:35:18', '3', '2018-07-29 13:38:59', '导入导出', 1;


DROP TABLE IF EXISTS `order_temp`;
-- 创建临时表
create  table order_temp(
                            `id` bigint NOT NULL AUTO_INCREMENT,
                            `order_id` varchar(64),
                            `OUT_ORDER_ID` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
                            `CUSTOMER_ID` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
                            `FUNDER_ID` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
                            `FUNDER_NAME` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
                            `MERCHANT_ID` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
                            `MERCHANT_NAME` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
                            `subject` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
                            PRIMARY KEY (`id`)
)Engine=InnoDB default charset utf8;

-- 插入待处理的数据，查询条件：支付成功(3,6,7)并且biz-type是01，并且订单号不存在合同表中的数据
insert into order_temp (order_id,OUT_ORDER_ID,CUSTOMER_ID,FUNDER_ID,FUNDER_NAME,MERCHANT_ID,MERCHANT_NAME,subject)
select order_id,OUT_ORDER_ID,CUSTOMER_ID,FUNDER_ID,FUNDER_NAME,MERCHANT_ID,MERCHANT_NAME,subject from order_log_pay o
where o.order_status in('3','6','7') and o.biz_type = '01' and o.merchant_id ='538113045101019136'
  and  not exists(select order_id from order_contract_info  where o.order_id = order_id);

-- 插入合同表
insert into order_contract_info (order_id,out_order_id,customer_id,funder_id,FUNDER_NAME,merchant_id,MERCHANT_NAME,ts_contract_status,ap_contract_status,ts_download_type,ap_download_type,subject)
select order_id,OUT_ORDER_ID,CUSTOMER_ID,FUNDER_ID,FUNDER_NAME,MERCHANT_ID,MERCHANT_NAME,'01','01','01','01',CONCAT(subject,'的协议')from order_temp;
-- 插入异常表
insert into order_contract_expt (expt_scences,retry_num,contract_id,order_id,expt_status)
select '101',5,id,order_id,'01' from order_contract_info  where order_id in (select order_id from order_temp);

insert into order_contract_expt (expt_scences,retry_num,contract_id,order_id,expt_status)
select '201',5,id,order_id,'01' from order_contract_info  where order_id in (select order_id from order_temp );

-- 删除临时表
DROP TABLE IF EXISTS `order_temp`;

-- 模板
INSERT INTO `contract_templet_info` VALUES (1,'523900339468894208',NULL,'164938872701000001','分期合同组-线上','ts','00','00',now(),now()),
                                           (2,'523900339468894208',NULL,'164939594201000001','商务合同组','ap','00','00',now(),now()),
                                           (3,'523900339468894208',NULL,'164939672501000001','分期合同组-线下','ts','01','00',now(),now()),
                                           (4,'523900339468894208',NULL,'164939594201000001','商务合同组','ap','01','00',now(),now());
