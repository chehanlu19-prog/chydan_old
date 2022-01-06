package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.request.QueryWithdrawRequest;
import com.sunyard.woopay.api.response.QueryWithdrawResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class Txn2013Demo {

    @Autowired
    private WoopayClient woopayClient;

    /**
     * 提现查询
     * @throws Exception
     */
    @Test
    public void queryWithdrawRequest() throws Exception {
        QueryWithdrawRequest queryWithdrawRequest = new QueryWithdrawRequest();
        //提现订单号
        queryWithdrawRequest.setWithdrawId("000001");
        //外部提现订单号
        queryWithdrawRequest.setOutWithdrawId("000001");
        WoopayResponse response = woopayClient.execute(queryWithdrawRequest);
		QueryWithdrawResponse queryWithdrawResponse = (QueryWithdrawResponse) response.getData();
		log.info("应答数据:[{}]", JSONUtil.toJsonStr(queryWithdrawResponse));
    }
}