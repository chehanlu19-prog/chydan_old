package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import lombok.Getter;
import lombok.Setter;

/**
 * 合并支付担保确认结果查询
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class CombinedDepositsConfirmQueryProvideReqDto extends BaseReqDto {

    /**
     * 请求订单号（平台）
     */
    private String confirmId;

    /**
     * 确认单号（账户系统）
     */
    private String guaranteeDepositId;
}
