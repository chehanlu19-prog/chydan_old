package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.request.GalleryRepayOrderRequest;
import com.sunyard.woopay.api.response.GalleryOrderRepayResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class Txn2101Demo {

    @Autowired
    private WoopayClient woopayClient;


    /**
     * 还款通道下单
     *
     * @throws Exception
     */
    @Test
    public void test() throws Exception {
		GalleryRepayOrderRequest payOrderRequest = new GalleryRepayOrderRequest();
        // 外部订单号
        payOrderRequest.setOutOrderId("8d3ed0830dcb4753949587206741c143");
        payOrderRequest.setOrderId("536118870218375168");
		payOrderRequest.setCustomerId("3b5b884183cd4a059f06854923def918");
		payOrderRequest.setPayAmt("0.25");
		payOrderRequest.setPayMethId("00");
		payOrderRequest.setOpenId("o1clR5Nrb95C1D-NXr55kSaxz268");

        // 商品列表字段
        WoopayResponse response = woopayClient.execute(payOrderRequest);
        System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
		GalleryOrderRepayResponse content = (GalleryOrderRepayResponse) response.getData();
        log.info("支付指令穿:[{}]", content.getPrepayId());
    }
}