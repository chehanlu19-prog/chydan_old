
DROP TABLE IF EXISTS `message_event_bak`;
create table message_event_bak like message_event;
insert into message_event_bak select * from message_event;

DROP TABLE IF EXISTS `sms_template_bak`;
create table sms_template_bak like sms_template;
insert into sms_template_bak select * from sms_template;

DROP TABLE IF EXISTS `email_template_bak`;
create table email_template_bak like email_template;
insert into email_template_bak select * from email_template;

DROP TABLE IF EXISTS `user_email_template_conf_bak`;
create table user_email_template_conf_bak like user_email_template_conf;
insert into user_email_template_conf_bak select * from user_email_template_conf;


-- 新用户消息通知
INSERT INTO `woopayx_message`.`message_event` (`event_id`, `event_name`, `event_description`, `encrypt_rule_id`, `sign_rule_id`, `retry_rule_id`, `data_rule_id`, `route_rule_id`, `template_id`, `meta_data`, `created_time`, `updated_time`, `email_template_id`) VALUES ('EventId_00014', '新用户通知', '新用户通知', 'EN_0001', 'sign_0001', '0002', 'dataRule0001', '0003', '0008', NULL, '2022-01-10 08:20:12', '2022-01-08 09:29:53', 'emailId_0000');
INSERT INTO `woopayx_message`.`sms_template` (`template_id`, `template_name`, `template_content`, `meta_data`) VALUES ('0008', '新用户通知', '欢迎使用Chydan拆蛋！您已支付完成并通过电子签名签署完成首个拆蛋订单！Chydan拆蛋可以将您的消费拆成4次付。每次支付间隔双周，周几买，尾款就周几付！', NULL);

INSERT INTO `message_event` (`event_id`, `event_name`, `event_description`, `encrypt_rule_id`, `sign_rule_id`, `retry_rule_id`, `data_rule_id`, `route_rule_id`, `template_id`, `email_template_id`) VALUES ('EventId_00015', '合同异常通知', '合同异常通知', 'EN_0001', 'sign_0001', '0002', 'dataRule0001', '0002', '0001', 'emailId_0004');
INSERT INTO `email_template` (`email_template_id`, `email_template_name`, `subject`, `function_type`, `function_descript`, `email_template_content`) VALUES ('emailId_0004', '合同异常邮件', '【合同异常】订单号$orderId的$contractType合同异常', '2', '适用场景：合同签署异常', 'hanlu.che、li.xiang、zhen.lv ： \n 订单号$orderId的$contractType合同的$node节点异常，请及时处理。\n                                              Chydan平台 \n                                         $year$年$month$月$day$');
INSERT INTO `user_email_template_conf` (`email_template_id`, `user_id`, `user_type`) VALUES ('emailId_0004', 'user_0002', '1');


