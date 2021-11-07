package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import lombok.Getter;
import lombok.Setter;

/**
 * 合并支付充值查询请求
 * Created by Administrator on 2021/3/29 0029.
 */
@Getter
@Setter
public class CombinedDepositsQueryProvideReqDto extends BaseReqDto {

    /**
     * 合并支付平台 订单号
     */
    private String combinedReqOrderId;

    /**
     * 合并支付账户渠道系统订单号
     */
    private String combinedDepositId;

}
