package com.sunyard.woopay.test;

import cn.hutool.core.lang.Assert;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.request.QueryMktAcctRequest;
import com.sunyard.woopay.api.response.QueryMktAcctResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class Txn2017Demo {

    @Autowired
    private WoopayClient woopayClient;

    /**
     * 营销账户信息查询
     * @throws Exception
     */
    @Test
    public void queryMktAcctRequest() throws Exception {
		QueryMktAcctRequest parameterRequest = new QueryMktAcctRequest();
		//用户ID
		parameterRequest.setOrganId("523578740114980864");
        WoopayResponse response = woopayClient.execute(parameterRequest);
		QueryMktAcctResponse queryMktAcctResponse = (QueryMktAcctResponse) response.getData();
		Assert.notNull(queryMktAcctResponse, "查询营销账户信息出现异常");
		Assert.notEmpty(queryMktAcctResponse.getAcctNo(), "未查询到数据");
		log.info("应答数据:[{}]", JSONUtil.toJsonStr(queryMktAcctResponse));
    }
}