package com.sunyard.woopay.api;

import com.sunyard.woopay.api.enums.PaymentError;
import com.sunyard.woopay.api.exception.ApiException;
import com.sunyard.woopay.api.util.StringUtil;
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
public class WoopayRequest<T extends WoopayRequestContent> implements Validate, Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 版本号
     */
    private String version;

    /**
     * 签名方式
     */
    private String signType;

    /**
     * 签名串
     */
    private String sign;

    /**
     * 请求日期
     */
    private String reqDate;

    /**
     * 请求时间
     */
    private String reqTime;

    /**
     * 业务系统
     */
    private String bizSysId;

    /**
     * 交易码
     */
    private String transCode;

    /**
     * 报文体
     */
    private T bizContent;

    @Override
    public void validateParam() {
        if (StringUtil.isEmpty(this.transCode)) {
            throw new ApiException(PaymentError.LACK_SIGN_TRANS_CODE);
        }
        if (StringUtil.isEmpty(this.signType)) {
            throw new ApiException(PaymentError.LACK_SIGN_TYPE);
        }
        if (StringUtil.isEmpty(this.version)) {
            throw new ApiException(PaymentError.LACK_VERSION);
        }
        if (StringUtil.isEmpty(this.sign)) {
            throw new ApiException(PaymentError.LACK_SIGN);
        }
        if (this.bizContent == null) {
            throw new ApiException(PaymentError.LACK_BIZ_CONTENT);
        }
        if (StringUtil.getByteLength(this.signType) > 16) {
            throw new ApiException(PaymentError.ILLEGAL_SIGN_TYPE);
        }
        if (StringUtil.getByteLength(this.version) > 32) {
            throw new ApiException(PaymentError.ILLEGAL_VERSION);
        }
    }


}
