package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import lombok.Getter;
import lombok.Setter;

/**
 * 合并支付担保下单请求
 * Created by Administrator on 2021/3/29 0029.
 */
@Getter
@Setter
public class CombinedGuaranteeQueryProvideReqDto extends BaseReqDto {

    /**
     * 请求订单号（平台）
     */
    private String reqOrderId;

    /**
     * 账户系统返回单号
     */
    private String refBackOrderId;
}
