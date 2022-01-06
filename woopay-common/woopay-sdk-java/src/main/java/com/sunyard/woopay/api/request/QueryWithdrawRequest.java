package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.QueryWithdrawResponse;
import lombok.Data;

/**
 * @ClassName QueryWithdrawRequest
 * @PACKAGE_NAME: com.sunyard.woopay.api.request
 * @Description: 提现查询
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/2 20:09
 * @Version: V1.0
 */
@Data
public class QueryWithdrawRequest implements WoopayRequestContent<QueryWithdrawResponse> {

    /**
     * 外部提现订单号
     */
    private String outWithdrawId;

    /**
     * 提现订单号
     */
    private String withdrawId;

    @Override
    public void validateParam() {
        //必输性校验
    }

    @Override
    public String getTxnCode() {
        return "2013";
    }

    @Override
    public String getUrl() {
        return "/exchange/withdraw/query";
    }

    @Override
    public Class<QueryWithdrawResponse> getResponseClass() {
        return QueryWithdrawResponse.class;
    }
}
