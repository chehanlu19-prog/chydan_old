package com.sunyard.woopay.service.channel.dto.common;/**
 * Created by L470 on 2019/8/26.
 */

import lombok.Data;

/**
 * @Description TODO
 * @Author daoq.c
 * @Date 2019/8/26 17:28
 * @Version 1.0
 */
@Data
public class CommonReqDto {

    private String orgId;
    private String gateChnId;
    private String gateBankId;
    /**
     * 终端IP
     */
    private String terminalIp;
    /**
     * 用户的外网ip（需要与访问银联支付页面的ip一致，银联会进行校验）
     */
    private String customerIp;
    private String bizSysId;
    private String appType;
    private String returnUrl;
    private String quitUrl;
    private String remark;
    //发卡行
    private String bankId;
    //支付方式限制
    private String limitPay;
    /**
     * 手续费收取模式：
     * 10=商户贴息
     * 20=持卡人付费
     * 分期控制标识 20 时必填，且必须传为商户贴息
     */
    private String FeeMode;

    /**
     * 银行卡号
     * 分期控制标识 20 且支付类别非支付宝时银行卡
     * 号必填
     */
    private String accountNumber;

    /**
     * 失效时间 单位：分钟  默认 10分钟  5-120分钟
     */
    private long expirePeriod;

    /**
     * 平台名称
     */
    private String platformName;
	/**
	 * 用户号
	 */
	private String userId;
}
