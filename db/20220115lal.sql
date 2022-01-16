CREATE TABLE `cr_subscribe_reg_info` (
                                         `ID` varchar(64) NOT NULL,
                                         `SUBSCRIBE_TYPE` varchar(1) DEFAULT NULL COMMENT '订阅类型',
                                         `CUSTOMER_ID` varchar(64) DEFAULT NULL COMMENT '用户编号',
                                         `APPID` varchar(64) DEFAULT NULL,
                                         `OPENID` varchar(64) DEFAULT NULL,
                                         `SECRET` varchar(512) DEFAULT NULL COMMENT '凭证密钥',
                                         `TEMPLATE_ID` varchar(64) DEFAULT NULL COMMENT '模版ID',
                                         `OPERATION_TYPE` char(1) DEFAULT NULL COMMENT '订阅状态',
                                         `CREATED_TIME` datetime DEFAULT NULL COMMENT '创建时间',
                                         `UPDATED_TIME` datetime DEFAULT NULL COMMENT '更新时间',
                                         PRIMARY KEY (`ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci

alter table cr_repayment_plan add TEMPLATE_TYPE char(2)

CREATE TABLE `CR_REISSUE_INFO` (
                                   `REISSUE_ID` varchar(64) NOT NULL,
                                   `ORGN_REISSUE_NO` varchar(64) DEFAULT NULL COMMENT '源待补发主键',
                                   `REISSUE_MODE` char(2) DEFAULT NULL COMMENT '补发类型',
                                   `REISSUE_TIMES` int DEFAULT NULL COMMENT '补发次数',
                                   `REISSUE_TYPE` char(1) DEFAULT NULL COMMENT '补发状态',
                                   `CREATED_TIME` datetime DEFAULT NULL COMMENT '创建时间',
                                   `UPDATED_TIME` datetime DEFAULT NULL COMMENT '更新时间',
                                   PRIMARY KEY (`REISSUE_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci

ALTER table cr_repayment_plan modify  REPAY_REMING_START_TIME datetime