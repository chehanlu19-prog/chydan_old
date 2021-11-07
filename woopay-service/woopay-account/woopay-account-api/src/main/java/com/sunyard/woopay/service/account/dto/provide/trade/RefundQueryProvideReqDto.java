package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 退款查询请求
 * Created by Administrator on 2021/3/29 0029.
 */
@Getter
@Setter
public class RefundQueryProvideReqDto extends BaseReqDto {

    /**
     * 平台退款订单号
     */
    @ApiModelProperty(value = "平台退款订单号")
    private String refundId;

    /**
     * 账户渠道退款流水号
     */
    @ApiModelProperty(value = "账户渠道退款流水号")
    private String backRefundId;
}
