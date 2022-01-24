
delete from data_rule;
INSERT INTO `woopayx_message`.`data_rule` VALUES ('dataRule0001','短信发送接口数据规则','0','1','code','200',NULL),('dataRule0002','微信小程序/公众号通知接口数据规则','0','1','errcode','0','{\"errmsg\": \"ok\", \"errcode\": 0}'),('dataRule0003','营销中心通知规则','0','1','code','200',NULL),('dataRule0004','商户支付/支付通知','0','1','code','10000',NULL);

delete from encrypt_rule;
INSERT INTO `woopayx_message`.`encrypt_rule` VALUES ('EN_0001','无加密规则',NULL,NULL,'0',NULL),('EN_0002','Base64加密','encryptKey','encryptKey','1',NULL),('EN_0003','AES加密','aesKey','aesKey','2',NULL),('EN_0004','RSA加密','rsaKey','rsaKey','3',NULL),('EN_0005','Base64加密','bizContent','bizContent','1',NULL);

delete from message_event;
INSERT INTO `woopayx_message`.`message_event` VALUES ('EventId_00001','退款通知(微信小程序)','当渠道退款成功后，向退款对象发送一条通知','EN_0001','sign_0001','0003','dataRule0002','0005','0001',NULL,'2022-01-08 01:28:40','2022-01-08 01:29:53'),('EventId_00003','支付/退款商户通知(HTTP)','将支付/退款通知通过http通讯发送给商户','EN_0005','sign_0006','0002','dataRule0004','0001','0001',NULL,'2022-01-10 00:23:23','2022-01-08 01:29:53'),('EventId_00005','优惠券归还(HTTP)','发送优惠券归还给营销中心','EN_0001','sign_0005','0002','dataRule0003','0001','0001',NULL,'2022-01-15 01:23:19','2022-01-08 01:29:53'),('EventId_00006','待付款提醒通知(短信)','具体描述自行填写','EN_0001','sign_0001','0002','dataRule0001','0003','0005',NULL,'2022-01-07 17:28:40','2022-01-07 17:29:53'),('EventId_00007','逾期预警通知(短信)','具体描述自行填写','EN_0001','sign_0001','0002','dataRule0001','0003','0006',NULL,'2022-01-07 17:28:40','2022-01-07 17:29:53'),('EventId_00008','逾期通知提醒(短信)','具体描述自行填写','EN_0001','sign_0001','0002','dataRule0001','0003','0007',NULL,'2022-01-07 17:28:40','2022-01-07 17:29:53'),('EventId_00009','支付结果通知_商户门店(短信)','支付成功后发短信通知商户门店','EN_0001','sign_0001','0002','dataRule0001','0003','0004',NULL,'2022-01-19 10:47:21','2022-01-19 10:47:22'),('EventId_00010','支付结果发送商户(HTTP)','支付结果http通知商户','EN_0001','sign_0001','0002','dataRule0001','0003','0001',NULL,'2022-01-19 12:33:49','2022-01-19 12:33:50');

delete from retry_rule;
INSERT INTO `woopayx_message`.`retry_rule` VALUES ('0001','不重试','N',NULL,NULL,NULL),('0002','固定间隔时间重试','A',10,'2',NULL),('0003','指定间隔时间重试','B',NULL,'1,2,6,12,30,90',NULL),('0004','根据公式获取间隔时间重试','C',NULL,'2^x*n',NULL);

delete from route_rule;
INSERT INTO `woopayx_message`.`route_rule` VALUES ('0001','http/https通讯方式','HTTP','D',NULL,NULL),('0002','邮件通知方式','EMAIL','D',NULL,NULL),('0003','短信通知方式','SMS','D',NULL,NULL),('0004','微信公众号通知方式','WPA','D',NULL,NULL),('0005','微信小程序通知方式','WMP','D',NULL,NULL);
delete from sign_rule;
INSERT INTO `sign_rule` VALUES ('sign_0001','无签名','0','0',NULL,NULL,NULL,NULL),('sign_0002','MD5无密钥','1','1','0','sign','',NULL),('sign_0003','MD5有密钥','2','1','0','sign','signKey',NULL),('sign_0004','RSA签名','3','1','0','sign','signKey',NULL),('sign_0005','MD5有密钥(dev)','2','2','1','sign','FF4F61C9F3AC6EFC59CBDFA73B739A0E',NULL),('sign_0006','MD5有密钥','2','1','0','sign','c60cf4c9668b21eadb5c5116e3fec549',NULL);

delete from sms_template;
INSERT INTO `woopayx_message`.`sms_template` VALUES ('0001','空白模板','空白模板',NULL),('0002','支付通知','你在$brandName$订单金额为$orderAmt$元的订单，拆成4次付成功！已完成第1次支付，下次支付时间为$nextDate$，查看详情：$homeAddr$',NULL),('0003','支付通知-分期','订单号为$orderId$,订单金额为$orderAmt$元的订单，交易时间为$txnDate$,拆成4次付成功！已完成第1次支付，下次支付时间为$nextDate$，查看详情：$homeAddr$',NULL),('0004','支付通知-商户门店','您已完成一笔商品订单金额为$orderAmt$元的首付款收款！订单编号：$orderId$',NULL),('0005','待付款提醒短信通知','温馨提醒，你在【$brandName$】订单的第【$payTimes$】次支付即将到期，点击支付：$homeAddr$',NULL),('0006','逾期预警短信通知','你在【$brandName$】的订单即将逾期！ 本次付款金额：【$payAmount$】元，立刻点击支付：$homeAddr$',NULL),('0007','逾期通知短信提醒','❗️❗️❗️逾期提醒：你在【$brandName$】的订单已逾期，逾期金额：【$payAmount$】，为避免影响信用，请尽快支付！点击付款：$homeAddr$',NULL);

