use woopayx;
alter table order_log_adjust add repay_ori_order_id varchar(64);

DROP TABLE IF EXISTS `cr_user_quota_log`;
CREATE TABLE `cr_user_quota_log` (
`id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
`user_type` char(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户类型',
`user_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户号',
`user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '用户名称',
`pay_scenes` char(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '支付场景',
`order_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '订单编号',
`change_drctn` char(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '变更方向',
`change_amt` decimal(14,2) NOT NULL COMMENT '变更金额',
`change_date` date DEFAULT NULL COMMENT '变更日期',
`currency` char(4) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '币种',
`created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
`updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
`remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
PRIMARY KEY (`id`) USING BTREE,
INDEX `cr_user_quota_log_user_id` (`user_id`) USING BTREE,
INDEX `cr_user_quota_log_change_drctn` (`user_id`,`change_drctn`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC;

SET FOREIGN_KEY_CHECKS = 1;

update order_log_pay set SPLIT_STATUS = '1' where BIZ_TYPE='02' and SPLIT_STATUS is null;

use woopayx_message;
update message_event set event_name='订单支付成功/订单退款-营销通知(HTTP)' , event_description='发送营销通知给营销中心' where event_id='EventId_00005';

update order_log_pay set SPLIT_STATUS = '5' where BIZ_TYPE='02' and SPLIT_STATUS = '1' and `ORDER_STATUS` ='3';
