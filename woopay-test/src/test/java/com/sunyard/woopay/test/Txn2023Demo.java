package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.request.QueryPayResultRequest;
import com.sunyard.woopay.api.response.QueryPayOrderResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class Txn2023Demo {

    @Autowired
    private WoopayClient woopayClient;

    /**
     * 根据订单号主动查询支付结果
     * @throws Exception
     */
    @Test
    public void queryPayOrderRequest() throws Exception {
		QueryPayResultRequest queryPayOrderRequest = new QueryPayResultRequest();
        //外部订单号
//        queryPayOrderRequest.setOutOrderId("84f031478c8142e096c6a1f7144d5618");
        //平台订单号
        queryPayOrderRequest.setOrderId("528574585453412352");
        WoopayResponse response = woopayClient.execute(queryPayOrderRequest);
		QueryPayOrderResponse queryPayOrderResponse = (QueryPayOrderResponse) response.getData();
		log.info("应答数据:[{}]", JSONUtil.toJsonStr(queryPayOrderResponse));
    }
}