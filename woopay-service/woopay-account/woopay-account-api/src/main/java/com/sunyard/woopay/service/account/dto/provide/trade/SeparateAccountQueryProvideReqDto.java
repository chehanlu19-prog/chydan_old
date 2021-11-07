package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import lombok.Getter;
import lombok.Setter;

/**
 * 资金分账结果查询请求
 * Created by Administrator on 2021/3/29 0029.
 */
@Getter
@Setter
public class SeparateAccountQueryProvideReqDto extends BaseReqDto {

    /**
     * 请求订单号
     */
    private String reqOrderId;

    /**
     * 系统单号（云直通）
     */
    private String allocationId;

}
