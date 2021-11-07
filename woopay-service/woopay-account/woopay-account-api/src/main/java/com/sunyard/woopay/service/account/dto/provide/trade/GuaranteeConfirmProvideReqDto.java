package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Created by Administrator on 2021/3/29 0029.
 */
@Getter
@Setter
public class GuaranteeConfirmProvideReqDto extends BaseReqDto {

    /**
     * 请求订单号（平台）
     */
    private String confirmId;

    /**
     * 确认单号（账户系统）
     */
    private String refConfirmOrderId;

    /**
     * 确认金额
     */
    private BigDecimal amount;

    /**
     * 交易授权码
     */
    private String paassword;

    /**
     * 扩展字段
     */
    private Extra extra;

    /**
     * 自定义参数
     */
    private String metadata;

    /**
     * 备注
     */
    private String remark;

}
