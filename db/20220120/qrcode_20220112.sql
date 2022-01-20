
-- ----------------------------
-- 门店信息表
-- ----------------------------
CREATE TABLE `woopayx`.`core_store_info` (
  `ID` VARCHAR(32) NOT NULL,
  `ORGAN_ID` VARCHAR(32) NOT NULL COMMENT '机构编号',
  `DEPT_ID` VARCHAR(32) NOT NULL COMMENT '部门编号',
  `STORE_ID` VARCHAR(32) NOT NULL COMMENT '门店编号',
  `STORE_NAME` VARCHAR(128) NOT NULL COMMENT '门店名称',
  `STORE_ADDR` VARCHAR(255) NULL COMMENT '门店地址',
  `STORE_PHONE` VARCHAR(16) NULL COMMENT '门店电话',
  `CONTACT_PERSON` VARCHAR(32) NOT NULL COMMENT '门店联系人',
  `CONTACT_PERSON_PHONE` VARCHAR(11) NOT NULL COMMENT '门店联系人手机号',
  `STATUS` CHAR(2) NOT NULL COMMENT '状态：00-正常 01-关闭',
  `DELETED_FLAG` CHAR(1) NOT NULL COMMENT '删除标记：0-正常 1-删除',
  `CREATED_TIME` DATETIME NOT NULL COMMENT '创建时间',
  `UPDATED_TIME` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`ID`))
COMMENT = '门店信息表';


-- ----------------------------
-- 二维码信息表
-- ----------------------------
CREATE TABLE `woopayx`.`core_code_info` (
  `ID` VARCHAR(32) NOT NULL COMMENT '编号',
  `CODE_ID` VARCHAR(32) NOT NULL COMMENT '二维码编号',
  `CODE_IMG` VARCHAR(32) COMMENT '二维码图片',
  `CODE_LINK` VARCHAR(255) COMMENT '二维码链接',
  `STATUS` CHAR(2) NOT NULL COMMENT '状态：00-正常   01-关闭',
  `DELETED_FLAG` CHAR(1) NOT NULL COMMENT '删除标记：0-正常 1-删除',
  `CREATED_TIME` DATETIME NOT NULL COMMENT '创建时间',
  `UPDATED_TIME` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`ID`))
COMMENT = '静态二维码表';

-- ----------------------------
-- 门店二维码绑定关系表
-- ----------------------------
CREATE TABLE `woopayx`.`core_code_bind_info` (
  `STORE_ID` VARCHAR(32) NOT NULL COMMENT '门店编号（主键）',
  `CODE_ID` VARCHAR(32) NOT NULL COMMENT '二维码编号',
  `DELETED_FLAG` CHAR(1) NOT NULL COMMENT '删除标记：0-正常 1-删除',
  `CREATED_TIME` DATETIME NOT NULL COMMENT '创建时间',
  `UPDATED_TIME` DATETIME NULL COMMENT '更新时间')
COMMENT = '静态码绑定关系表';

-- ----------------------------
-- 业务文件表
-- ----------------------------
CREATE TABLE `woopayx`.`core_biz_file` (
  `ID` VARCHAR(32) NOT NULL COMMENT '编号',
  `ORGAN_ID` VARCHAR(32) NOT NULL COMMENT '机构编号',
  `BIZ_DATE` VARCHAR(8) NOT NULL COMMENT '业务日期',
  `BIZ_TYPE` CHAR(2) NOT NULL COMMENT '业务类型',
  `BUCKET_NAME` VARCHAR(32) NOT NULL COMMENT '桶名称',
  `BIZ_FILE` VARCHAR(32) NOT NULL COMMENT '业务文件',
  `RESULT_FILE` VARCHAR(32) NOT NULL COMMENT '结果文件',
  `TOTAL_CNT` VARCHAR(16) NOT NULL COMMENT '总笔数',
  `HANDLE_CNT` VARCHAR(16) NOT NULL COMMENT '处理笔数',
  `STATUS` CHAR(2) NOT NULL COMMENT '状态：00-正常   01-关闭',
  `DELETED_FLAG` CHAR(1) NOT NULL COMMENT '删除标记：0-正常 1-删除',
  `CREATED_TIME` DATETIME NOT NULL COMMENT '创建时间',
  `UPDATED_TIME` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`ID`))
COMMENT = '业务文件表';

-- ----------------------------
-- 部门表，增加部门类型字段
-- ----------------------------
ALTER TABLE `woopayx`.`sys_dept` 
ADD COLUMN `DEPT_TYPE` CHAR(2) NULL COMMENT '部门类型' AFTER `ORGAN_TYPE`;

-- ----------------------------
-- 角色表，增加机构编号、机构类型字段
-- ----------------------------
ALTER TABLE `woopayx`.`sys_role` 
ADD COLUMN `ORGAN_ID` VARCHAR(32) NULL COMMENT '机构编号' AFTER `TENANT_ID`,
ADD COLUMN `ORGAN_TYPE` CHAR(2) NULL COMMENT '机构类型' AFTER `ORGAN_ID`;

-- ----------------------------
-- 用户表，增加门店编号字段
-- ----------------------------
ALTER TABLE `woopayx`.`sys_user` 
ADD COLUMN `STORE_ID` VARCHAR(32) NULL COMMENT '门店编号' AFTER `ORGAN_TYPE`;

-- ----------------------------
-- 退款订单日志表，增加门店编号、门店名称字段
-- ----------------------------
ALTER TABLE `woopayx`.`order_log_refund`
ADD COLUMN `STORE_ID` VARCHAR(64) NULL COMMENT '门店编号' AFTER `NOTIFY_CREDIT_STATUS`;
ALTER TABLE `woopayx`.`order_log_refund`
ADD COLUMN `STORE_NAME` VARCHAR(64) NULL COMMENT '门店名称' AFTER `STORE_ID`;

-- ----------------------------
-- 数据字典表，增加部门类型字段，00-普通门店，01-线下门店
-- ----------------------------
INSERT INTO `woopayx`.`sys_dict_item` (`id`, `dict_id`, `value`, `label`, `type`, `description`, `sort`, `create_time`, `update_time`, `remarks`, `del_flag`, `tenant_id`) VALUES ('1397', '226', '00', '普通部门', 'dept_type', '普通部门', '0', '2022-01-15 14:58:28', '2022-01-15 14:58:28', '', '0', '1');
INSERT INTO `woopayx`.`sys_dict_item` (`id`, `dict_id`, `value`, `label`, `type`, `description`, `sort`, `create_time`, `update_time`, `remarks`, `del_flag`, `tenant_id`) VALUES ('1398', '226', '01', '线下门店部门', 'dept_type', '线下门店部门', '1', '2022-01-15 14:58:28', '2022-01-15 14:58:28', '', '0', '1');
INSERT INTO `woopayx`.`sys_dict` (`id`, `type`, `description`, `create_time`, `update_time`, `remarks`, `system`, `del_flag`, `tenant_id`) VALUES ('226', 'dept_type', '部门类型', '2022-01-15 14:58:28', '2022-01-15 14:58:28', '', '0', '0', '1');