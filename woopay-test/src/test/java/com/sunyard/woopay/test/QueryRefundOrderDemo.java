package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.request.QueryRefundOrderRequest;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class QueryRefundOrderDemo {

    @Autowired
    private WoopayClient woopayClient;

    /**
     * 订单退款查询
     * @throws Exception
     */
    @Test
    public void queryRefundOrderRequest() throws Exception {
        QueryRefundOrderRequest queryRefundOrderRequest = new QueryRefundOrderRequest();
		//平台退款订单号
        queryRefundOrderRequest.setRfndOrdId("519283276116918272");
        //外部退款订单号
        queryRefundOrderRequest.setOutRfndOrdId("20211204000001");
        WoopayResponse response = woopayClient.execute(queryRefundOrderRequest);
        System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
    }
}