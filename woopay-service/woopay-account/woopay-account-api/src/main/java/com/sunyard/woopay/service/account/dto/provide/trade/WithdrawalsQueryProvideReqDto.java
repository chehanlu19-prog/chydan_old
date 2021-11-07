package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import lombok.Getter;
import lombok.Setter;

/**
 * 提现查询请求
 * Created by Administrator on 2021/3/29 0029.
 */
@Getter
@Setter
public class WithdrawalsQueryProvideReqDto extends BaseReqDto {

    /**
     * 请求订单号
     */
    private String reqOrderId;

    /**
     * 账户渠道订单号
     */
    private String withdrawalId;

}
