INSERT INTO woopayx_message.data_rule
(`data_rule_id`, `data_rule_name`, `data_type`, `judge_type`, `resp_data_key`, `resp_data_value`, `meta_data`)
VALUES('dataRule0003', '营销中心通知规则', '0', '1', 'code', '200', NULL);

INSERT INTO woopayx_message.message_event
(`event_id`, `event_name`, `event_description`, `encrypt_rule_id`, `sign_rule_id`, `retry_rule_id`, `data_rule_id`, `route_rule_id`, `template_id`, `meta_data`, `created_time`, `updated_time`)
VALUES('EventId_00005', '优惠券归还', '发送优惠券归还给营销中心', 'EN_0001', 'sign_0005', '0002', 'dataRule0003', '0001', '0001', NULL, '2022-01-15 17:23:19', NULL);

INSERT INTO woopayx_message.sign_rule
(`sign_rule_id`, `sign_rule_name`, `sign_type`, `sign_rule`, `order_rule`, `sign_column`, `sign_key`, `meta_data`)
VALUES('sign_0005', 'MD5有密钥', '2', '2', '1', 'sign', 'FF4F61C9F3AC6EFC59CBDFA73B739A0E', NULL);


