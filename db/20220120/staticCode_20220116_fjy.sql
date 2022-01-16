// 门店表新增二维码字段
ALTER TABLE `woopayx`.`core_store_info`
    ADD COLUMN `static_code_flag` char(1) NULL COMMENT '静态二维码生成标记 0-未生成 1-已生成' AFTER `updated_time`;

// 菜单权限相关
INSERT INTO `woopayx`.`sys_menu` (`menu_id`, `name`, `permission`, `path`, `parent_id`, `icon`, `sort`, `keep_alive`, `type`, `create_time`, `update_time`, `del_flag`, `tenant_id`) VALUES (10585, '静态二维码生成', 'core_staticcode_gene', NULL, 10573, '1', 3, '0', '1', '2022-01-16 10:29:49', '2022-01-16 10:30:45', '0', 1);
INSERT INTO `woopayx`.`sys_menu` (`menu_id`, `name`, `permission`, `path`, `parent_id`, `icon`, `sort`, `keep_alive`, `type`, `create_time`, `update_time`, `del_flag`, `tenant_id`) VALUES (10586, '静态二维码批量生成', 'core_staticcode_gene', NULL, 10573, '1', 3, '0', '1', '2022-01-16 10:33:01', '2022-01-16 10:34:29', '0', 1);
INSERT INTO `woopayx`.`sys_menu` (`menu_id`, `name`, `permission`, `path`, `parent_id`, `icon`, `sort`, `keep_alive`, `type`, `create_time`, `update_time`, `del_flag`, `tenant_id`) VALUES (10587, '静态二维码下载', 'core_staticcode_download', NULL, 10573, '1', 3, '0', '1', '2022-01-16 10:38:06', '2022-01-16 10:38:08', '0', 1);
INSERT INTO `woopayx`.`sys_menu` (`menu_id`, `name`, `permission`, `path`, `parent_id`, `icon`, `sort`, `keep_alive`, `type`, `create_time`, `update_time`, `del_flag`, `tenant_id`) VALUES (10588, '静态二维码批量下载', 'core_staticcode_download', NULL, 10573, '1', 3, '0', '1', '2022-01-16 10:38:23', '2022-01-16 10:50:14', '0', 1);
INSERT INTO `woopayx`.`sys_menu` (`menu_id`, `name`, `permission`, `path`, `parent_id`, `icon`, `sort`, `keep_alive`, `type`, `create_time`, `update_time`, `del_flag`, `tenant_id`) VALUES (10589, '静态二维码重新生成', 'core_staticcode_regenerate', NULL, 10573, '1', 3, '0', '1', '2022-01-16 10:49:52', '2022-01-16 10:50:18', '0', 1);

INSERT INTO `woopayx`.`sys_role_menu` (`role_id`, `menu_id`) VALUES (8, 10585);
INSERT INTO `woopayx`.`sys_role_menu` (`role_id`, `menu_id`) VALUES (8, 10586);
INSERT INTO `woopayx`.`sys_role_menu` (`role_id`, `menu_id`) VALUES (8, 10587);
INSERT INTO `woopayx`.`sys_role_menu` (`role_id`, `menu_id`) VALUES (8, 10588);
INSERT INTO `woopayx`.`sys_role_menu` (`role_id`, `menu_id`) VALUES (8, 10589);