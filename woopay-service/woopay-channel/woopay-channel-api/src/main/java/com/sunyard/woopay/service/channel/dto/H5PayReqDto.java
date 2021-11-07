package com.sunyard.woopay.service.channel.dto;

import com.sunyard.woopay.service.channel.dto.common.CommonReqDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Description H5/手机网站支付请求DTO
 * @Author daoq.c
 * @Date 2018/6/25 17:25
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class H5PayReqDto extends CommonReqDto{

    private String orgId; //商户编号
    private String subject; //订单标题
    private String body; // 商品描述
    private String payOrdId; //支付订单号
    public BigDecimal ordAmt; // 订单金额
    private String quitUrl; //用户付款中途退出返回商户网站的地址
    private String returnUrl; //用户完成支付，返回商户网站的地址

    private String tmIp; // 终端IP
    private String type; // 场景类型
    private String wapUrl; // WAP网站URL地址
    private String wapName; // WAP 网站名

    /**
     * 支付者编号
     */
    private String payerID;

    /**
     * 支付者名称
     */
    private String payerName;

    /**
     * 用户自定义信息(中金)
     */
    private String note;

    private String appID;

    private String openID;



}
