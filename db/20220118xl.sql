update cr_user_credit_info set CREDIT_STATUS='05' WHERE CREDIT_STATUS='03';

DELETE FROM message_event WHERE event_id='EventId_00003';
DELETE FROM message_event WHERE event_id='EventId_00006';
INSERT INTO `message_event` (`event_id`, `event_name`, `event_description`, `encrypt_rule_id`, `sign_rule_id`, `retry_rule_id`, `data_rule_id`, `route_rule_id`, `template_id`, `meta_data`, `created_time`, `updated_time`)
VALUES ('EventId_00003', '支付/退款商户通知', '将支付/退款通知通过http通讯发送给商户', 'EN_0005', 'sign_0006', '0002', 'dataRule0004', '0001', '0001', NULL, '2022-01-10 08:23:23', '2022-01-08 09:29:53');

INSERT INTO `encrypt_rule` (`encrypt_rule_id`, `encrypt_rule_name`, `encrypt_column`, `decrypt_column`, `encrypt_type`, `meta_data`)
VALUES ('EN_0005', 'Base64加密', 'bizContent', 'bizContent', '1', NULL);

INSERT INTO `data_rule` (`data_rule_id`, `data_rule_name`, `data_type`, `judge_type`, `resp_data_key`, `resp_data_value`, `meta_data`)
VALUES ('dataRule0004', '商户支付/支付通知', '0', '1', 'code', '10000', NULL);

INSERT INTO `sign_rule` (`sign_rule_id`, `sign_rule_name`, `sign_type`, `sign_rule`, `order_rule`, `sign_column`, `sign_key`, `meta_data`)
VALUES ('sign_0006', 'MD5有密钥', '2', '1', '0', 'sign', 'c60cf4c9668b21eadb5c5116e3fec549', NULL);
