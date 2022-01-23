package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.QueryPayOrderResponse;
import lombok.Data;

/**
 * @ClassName: QueryPayResultRequest
 * @PackageName: com.sunyard.woopay.api.request
 * @Deescription: 根据订单号主动查询该笔订单支付结果信息
 * @Author: ali.LV
 * @Date: 2022/01/22 19:59
 * @Version: V1.0
 **/
@Data
public class QueryPayResultRequest implements WoopayRequestContent<QueryPayOrderResponse> {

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
        return "2023";
    }

    @Override
    public String getUrl() {
        return "/exchange/order/pay/queryInfo/result";
    }

    @Override
    public Class<QueryPayOrderResponse> getResponseClass() {
        return QueryPayOrderResponse.class;
    }

    @Override
    public void validateParam() {
    }
}
