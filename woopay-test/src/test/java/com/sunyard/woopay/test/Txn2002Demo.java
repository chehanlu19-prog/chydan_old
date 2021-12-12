package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.request.QueryPayOrderRequest;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class Txn2002Demo {

    @Autowired
    private WoopayClient woopayClient;

    /**
     * 订单查询
     * @throws Exception
     */
    @Test
    public void queryPayOrderRequest() throws Exception {
        QueryPayOrderRequest queryPayOrderRequest = new QueryPayOrderRequest();
        //外部订单号
        queryPayOrderRequest.setOutOrderId("4bd5521de67d417f97cf68bd8000bfce");
        //平台订单号
//        queryPayOrderRequest.setOrderId("519283276116918272");
        WoopayResponse response = woopayClient.execute(queryPayOrderRequest);
        System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
    }
}