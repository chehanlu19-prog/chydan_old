package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

import java.util.List;

/**
 * @ClassName: QueryPayResultRequest
 * @PackageName: com.sunyard.woopay.api.request
 * @Deescription: 根据客户待还款订单查询商户信息
 * @Author: ali.lv
 * @Date: 2022/09/07 19:59
 * @Version: V1.0
 **/
@Data
public class QueryCustWaitRepayMchInfoResponse extends WoopayResponseContent {

    List<MerchantIdList> merchantInfos;

    @Data
    public static class MerchantIdList{

    	private String merchantId;

	}
}
