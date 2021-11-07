package com.sunyard.woopay.service.channel.dto;/**
 * Created by L470 on 2018/7/9.
 */

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Description 支付订单DTO
 * @Author daoq.c
 * @Date 2018/7/9 11:03
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrdLogDto extends PageReqDto {

    /**
     * ORD_LOG
     */
    private String txnDate;
    private String payOrdId;
    private String orgId;
    private String reqOrdId;
    private String bizType;
    private BigDecimal ordAmt;
    private BigDecimal feeAmt;
    private String txnTime;
    private String pageRetUrl;
    private String bgRetUrl;
    private String payEndTime;
    private String txnStatus;
    private String chkStatus;
    private String acctStatus;
    private String acctDate;
    private String acctSeqId;
    private String transName;
    private String transObj;
    private String gateBankId;
    private String gateChnId;
    private BigDecimal chnCost;
    private String remark;
    private String respCode;
    private String respMsg;
    private Integer refCnt;
    private BigDecimal refAmt;
    private String bankDate;
    private String bankSeqId;
    private String routeId;
    private String groupId;
    private String deptId;
    private String salesId;
    private String chkDate;
    private String subject;

    /**
     * ORD_LOG_ADD
     */
    private String body;
    private String appId;
    private String mchId;
    private String token;
    private String usrId;
    private String tmIp;
    private String operId;
    private String storeId;
    private String attach;
    private String ordType;
    private String ordSource;
    private String registrationDept;
    private String patientName;
    private String idCard;
    private String phoneNo;
    private BigDecimal discountAmt;
    private BigDecimal undiscountAmt;
    private String goodsTag;
    private String tradeDetail;
    private String notify;
    private String appCode;
    private String hospitalCode;

    private String dataSource;

}
