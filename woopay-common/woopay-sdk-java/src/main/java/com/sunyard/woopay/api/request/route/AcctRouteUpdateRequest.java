package com.sunyard.woopay.api.request.route;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.route.AcctRouteUpdateResponse;
import lombok.Data;

/**
 * @Description 商户默认账户路由修改
 * @Version : 1.0
 */
@Data
public class AcctRouteUpdateRequest implements WoopayRequestContent<AcctRouteUpdateResponse> {

    /**
     * 用户ID
     */
    private String bizUserId;

    /**
     * 账户路由ID
     */
    private String acctRouteId;

    @Override
    public String getTxnCode() {
        return "AI0010";
    }

    @Override
    public String getUrl() {
        return "/account/report/update";
    }

    @Override
    public Class<AcctRouteUpdateResponse> getResponseClass() {
        return AcctRouteUpdateResponse.class;
    }

    @Override
    public void validateParam() {

    }

}
