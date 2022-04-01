--新用户消息通知
INSERT INTO `woopayx_message`.`sms_template` (`template_id`, `template_name`, `template_content`, `meta_data`) VALUES ('0008', '新用户通知','欢迎使用Chydan拆蛋！您已支付完成并通过电子签名签署完成首个拆蛋订单！Chydan拆蛋可以将您的消费拆成4次付。每次支付间隔双周，周几买，尾款就周几付！', NULL);
INSERT INTO `woopayx_message`.`message_event` (`event_id`, `event_name`, `event_description`, `encrypt_rule_id`, `sign_rule_id`, `retry_rule_id`, `data_rule_id`, `route_rule_id`, `template_id`, `meta_data`, `created_time`, `updated_time`, `email_template_id`) VALUES ('EventId_00014', '新用户通知', '新用户通知', 'EN_0001', 'sign_0001', '0001', 'dataRule0001', '0001', '0008', NULL, '2022-01-10 08:20:12', '2022-01-08 09:29:53', 'emailId_0000');






