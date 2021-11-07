package com.sunyard.woopay.api.request.route;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.route.AcctRouteQueryResponse;
import lombok.Data;

/**
 * @Description 账户路由查询
 * @Version : 1.0
 */
@Data
public class AcctRouteQueryRequest implements WoopayRequestContent<AcctRouteQueryResponse> {

    /**
     * 业务系统ID
     */
    private String bizSysId;

    @Override
    public String getTxnCode() {
        return "AI0009";
    }

    @Override
    public String getUrl() {
        return "/account/report/query";
    }

    @Override
    public Class<AcctRouteQueryResponse> getResponseClass() {
        return AcctRouteQueryResponse.class;
    }

    @Override
    public void validateParam() {

    }

}
