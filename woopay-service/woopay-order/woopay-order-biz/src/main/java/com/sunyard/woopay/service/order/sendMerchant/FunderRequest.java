package com.sunyard.woopay.service.order.sendMerchant;

import com.sunyard.woopay.common.core.annotation.SignField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Description Api 统一请求基类
 * @Author : diao.w
 * @Date : 2021/1/19 11:10
 * @Version : 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FunderRequest<T extends FunderRequestContent> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 版本号
     */
    @SignField
    private String version;

    /**
     * 签名方式
     */
	@SignField
    private String signType;

    /**
     * 签名串
     */
    private String sign;

    /**
     * 请求日期
     */
	@SignField
    private String reqDate;

    /**
     * 请求时间
     */
	@SignField
    private String reqTime;


    /**
     * 源类型
     */
	@SignField
    private String sourceType;

    /**
     *
     */
	@SignField
    private String sourceId;

    /**
     * 交易码
     */
	@SignField
    private String transCode;

    /**
     * 报文体密文
     */
	@SignField
    private String bizContent;
}
