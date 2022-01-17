
CREATE TABLE `woopayx`.`core_store_info` (
  `id` VARCHAR(32) NOT NULL,
  `organ_id` VARCHAR(32) NOT NULL COMMENT '机构编号',
  `dept_id` VARCHAR(32) NOT NULL COMMENT '部门编号',
  `store_id` VARCHAR(32) NOT NULL COMMENT '门店编号',
  `store_name` VARCHAR(128) NOT NULL COMMENT '门店名称',
  `store_addr` VARCHAR(255) NULL COMMENT '门店地址',
  `store_phone` VARCHAR(16) NULL COMMENT '门店电话',
  `contact_person` VARCHAR(32) NOT NULL COMMENT '门店联系人',
  `contact_person_phone` VARCHAR(11) NOT NULL COMMENT '门店联系人手机号',
  `status` CHAR(2) NOT NULL COMMENT '状态：00-正常 01-关闭',
  `deleted_flag` CHAR(1) NOT NULL COMMENT '删除标记：0-正常 1-删除',
  `created_time` DATETIME NOT NULL COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL COMMENT '更新时间',
  `static_code_flag` CHAR(1) NOT NULL COMMENT '静态二维码生成标记 0-未生成 1-已生成' DEFAULT '0',
  PRIMARY KEY (`id`))
COMMENT = '门店信息表';



CREATE TABLE `woopayx`.`core_code_info` (
  `id` VARCHAR(32) NOT NULL COMMENT '编号',
  `code_id` VARCHAR(32) NOT NULL COMMENT '二维码编号',
  `code_img` VARCHAR(32) NOT NULL COMMENT '二维码图片',
  `code_link` VARCHAR(255) NOT NULL COMMENT '二维码链接',
  `status` CHAR(2) NOT NULL COMMENT '状态：00-正常   01-关闭',
  `deleted_flag` CHAR(1) NOT NULL COMMENT '删除标记：0-正常 1-删除',
  `created_time` DATETIME NOT NULL COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`))
COMMENT = '静态二维码表';


CREATE TABLE `woopayx`.`core_code_bind_info` (
  `store_id` VARCHAR(32) NOT NULL COMMENT '门店编号（主键）',
  `code_id` VARCHAR(32) NOT NULL COMMENT '二维码编号',
  `deleted_flag` CHAR(1) NOT NULL COMMENT '删除标记：0-正常 1-删除',
  `created_time` DATETIME NOT NULL COMMENT '创建时间',
  `updated_time` DATETIME NULL COMMENT '更新时间')
COMMENT = '静态码绑定关系表';


CREATE TABLE `woopayx`.`core_biz_file` (
  `id` VARCHAR(32) NOT NULL COMMENT '编号',
  `organ_id` VARCHAR(32) NOT NULL COMMENT '机构编号',
  `biz_date` VARCHAR(8) NOT NULL COMMENT '业务日期',
  `biz_type` CHAR(2) NOT NULL COMMENT '业务类型',
  `bucket_name` VARCHAR(32) NOT NULL COMMENT '桶名称',
  `biz_file` VARCHAR(32) NOT NULL COMMENT '业务文件',
  `result_file` VARCHAR(32) NOT NULL COMMENT '结果文件',
  `total_cnt` VARCHAR(16) NOT NULL COMMENT '总笔数',
  `handle_cnt` VARCHAR(16) NOT NULL COMMENT '处理笔数',
  `status` CHAR(2) NOT NULL COMMENT '状态：00-正常   01-关闭',
  `deleted_flag` CHAR(1) NOT NULL COMMENT '删除标记：0-正常 1-删除',
  `created_time` DATETIME NOT NULL COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`))
COMMENT = '业务文件表';

ALTER TABLE `woopayx`.`sys_dept` 
ADD COLUMN `dept_type` CHAR(2) NULL COMMENT '部门类型' AFTER `organ_type`;

ALTER TABLE `woopayx`.`sys_role` 
ADD COLUMN `organ_id` VARCHAR(32) NULL COMMENT '机构编号' AFTER `tenant_id`,
ADD COLUMN `organ_type` CHAR(2) NULL COMMENT '机构类型' AFTER `organ_id`;


ALTER TABLE `woopayx`.`sys_user` 
ADD COLUMN `store_id` VARCHAR(32) NULL COMMENT '门店编号' AFTER `organ_type`;

/*退款表，增加门店编号、门店名称*/
ALTER TABLE `woopayx`.`order_log_refund`
ADD COLUMN `store_id` VARCHAR(64) NULL COMMENT '门店编号' AFTER `notify_credit_status`;

ALTER TABLE `woopayx`.`order_log_refund`
ADD COLUMN `store_name` VARCHAR(64) NULL COMMENT '门店名称' AFTER `store_id`;