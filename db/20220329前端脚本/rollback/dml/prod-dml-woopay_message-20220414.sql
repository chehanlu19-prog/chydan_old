
DROP TABLE IF EXISTS `message_event`;
ALTER TABLE message_event_bak RENAME TO message_event;

DROP TABLE IF EXISTS `sms_template`;
ALTER TABLE sms_template_bak RENAME TO sms_template;

DROP TABLE IF EXISTS `email_template`;
ALTER TABLE email_template_bak RENAME TO email_template;

DROP TABLE IF EXISTS `user_email_template_conf`;
ALTER TABLE user_email_template_conf_bak RENAME TO user_email_template_conf;

