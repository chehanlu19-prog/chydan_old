package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.QueryMktAcctResponse;
import lombok.Data;

/**
 * @ClassName QueryMktAcctRequest
 * @PACKAGE_NAME: com.sunyard.woopay.api.request
 * @Description: 营销账户信息查询请求业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: zyf
 * @Date: 2022/01/13
 * @Version: V1.0
 */
@Data
public class QueryMktAcctRequest implements WoopayRequestContent<QueryMktAcctResponse> {

	//机构编号
	private String organId;


    @Override
    public void validateParam() {

    }

    @Override
    public String getTxnCode() {
        return "2017";
    }

    @Override
    public String getUrl() {
        return "/exchange/mkt/acct/query";
    }

    @Override
    public Class<QueryMktAcctResponse> getResponseClass() {
        return QueryMktAcctResponse.class;
    }
}
