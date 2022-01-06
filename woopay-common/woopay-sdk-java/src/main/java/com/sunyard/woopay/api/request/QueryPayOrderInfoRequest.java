package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.QueryPayOrderInfoResponse;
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
public class QueryPayOrderInfoRequest implements WoopayRequestContent<QueryPayOrderInfoResponse> {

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
        return "2016";
    }

    @Override
    public String getUrl() {
        return "/exchange/order/pay/queryInfo";
    }

    @Override
    public Class<QueryPayOrderInfoResponse> getResponseClass() {
        return QueryPayOrderInfoResponse.class;
    }

    @Override
    public void validateParam() {
    }
}
