package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.request.QueryRepayOrderRequest;
import com.sunyard.woopay.api.response.QueryRepayOrderResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class Txn2005Demo {

    @Autowired
    private WoopayClient woopayClient;


    /**
     * 还款通道下单
     *
     * @throws Exception
     */
    @Test
    public void test() throws Exception {
		QueryRepayOrderRequest queryOrderRequest = new QueryRepayOrderRequest();
        // 外部订单号
		queryOrderRequest.setOutOrderId("e5a132739b4a4174aa53c4e84e3419f4");

        // 商品列表字段
        WoopayResponse response = woopayClient.execute(queryOrderRequest);
        System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
		QueryRepayOrderResponse content = (QueryRepayOrderResponse) response.getData();
        log.info("还款订单信息:[{}]", content);
    }
}