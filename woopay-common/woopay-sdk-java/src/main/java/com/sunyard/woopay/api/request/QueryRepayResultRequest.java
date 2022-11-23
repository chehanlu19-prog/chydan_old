package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.QueryRepayResultResponse;
import lombok.Data;

/**
 * @author ：ali.lv
 * @date ：Created in 2022/8/30
 * @description：还款结果查询（支持合并还款）
 * @modified By：
 * @version: 1.0
 */
@Data
public class QueryRepayResultRequest implements WoopayRequestContent<QueryRepayResultResponse> {

    /**
     * 外部订单号
     */
    private String repayOrderId;

    @Override
    public void validateParam() {
    }

    @Override
    public String getTxnCode() {
        return "2006";
    }

    @Override
    public String getUrl() {
        return "/exchange/order/repayment/result/query";
    }

    @Override
    public Class<QueryRepayResultResponse> getResponseClass() {
        return QueryRepayResultResponse.class;
    }
}
