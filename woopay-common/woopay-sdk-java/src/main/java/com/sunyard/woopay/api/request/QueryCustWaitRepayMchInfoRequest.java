package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.QueryCustWaitRepayMchInfoResponse;
import lombok.Data;

/**
 * @ClassName: QueryPayResultRequest
 * @PackageName: com.sunyard.woopay.api.request
 * @Deescription: 根据客户待还款订单查询商户信息
 * @Author: ali.lv
 * @Date: 2022/09/07 19:59
 * @Version: V1.0
 **/
@Data
public class QueryCustWaitRepayMchInfoRequest implements WoopayRequestContent<QueryCustWaitRepayMchInfoResponse> {

    /**
     * 用户编号
     */
    private String userId;

    @Override
    public void validateParam() {

    }

    @Override
    public String getTxnCode() {
        return null;
    }

    @Override
    public String getUrl() {
        return "/exchange/cust/waitrepay/mch/query";
    }

    @Override
    public Class<QueryCustWaitRepayMchInfoResponse> getResponseClass() {
        return QueryCustWaitRepayMchInfoResponse.class;
    }
}
