package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.dto.*;
import com.sunyard.woopay.api.response.PrecreateStaticPayOrderResponse;
import com.sunyard.woopay.api.response.QueryCodeStoreResponse;
import lombok.Data;

import java.util.List;

/**
 * @ClassName PrecreatePayOrderRequest
 * @PACKAGE_NAME: com.sunyard.woopay.api.request
 * @Description: 二维码查询
 * @Company: 杭州信雅达科技有限公司
 * @Author: hwx
 * @Date: 2022/01/10
 * @Version: V1.0
 */
@Data
public class QueryCodeStoreRequest implements WoopayRequestContent<QueryCodeStoreResponse> {

    /**
     * 二维码编号
     */
    private String codeId;


    @Override
    public String getTxnCode() {
        return "2104";
    }

    @Override
    public String getUrl() {
        return "/exchange/qr/query";
    }

    @Override
    public Class<QueryCodeStoreResponse> getResponseClass() {
        return QueryCodeStoreResponse.class;
    }

    @Override
    public void validateParam() {

    }
}
