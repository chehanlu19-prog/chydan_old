package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.QueryPayOrderResponse;
import lombok.Data;

/**
 * @ClassName: OrderAdjustRequest
 * @PackageName: com.sunyard.woopay.api.request
 * @Deescription: 支付订单查询
 * @Author: zhix.huang
 * @Date: 2021/12/1 19:59
 * @Version: V1.0
 **/
@Data
public class QueryPayOrderRequest implements WoopayRequestContent<QueryPayOrderResponse> {

    /**
     * 外部订单号
     */
    private String outOrderId;

    /**
     * 平台订单号
     */
    private String orderId;

    @Override
    public String getTxnCode() {
        return "2022";
    }

    @Override
    public String getUrl() {
        return "/exchange/order/pay/queryInfo";
    }

    @Override
    public Class<QueryPayOrderResponse> getResponseClass() {
        return QueryPayOrderResponse.class;
    }

    @Override
    public void validateParam() {
    }
}
