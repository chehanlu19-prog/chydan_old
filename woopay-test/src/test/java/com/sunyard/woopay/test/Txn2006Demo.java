package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.request.QueryRepayOrderRequest;
import com.sunyard.woopay.api.request.QueryRepayResultRequest;
import com.sunyard.woopay.api.response.QueryRepayOrderResponse;
import com.sunyard.woopay.api.response.QueryRepayResultResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @author ：hwx
 * @date ：Created in 2022/2/23 14:21
 * @description：还款结果查询
 * @modified By：
 * @version: 1.0
 */
@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class Txn2006Demo {
    @Autowired
    private WoopayClient woopayClient;


    /**
     * 还款通道下单
     *
     * @throws Exception
     */
    @Test
    public void test() throws Exception {
        QueryRepayResultRequest queryOrderRequest = new QueryRepayResultRequest();
        // 外部订单号
        queryOrderRequest.setOrderId("548825420095553536");

        // 商品列表字段
        WoopayResponse response = woopayClient.execute(queryOrderRequest);
        System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
        QueryRepayResultResponse content = (QueryRepayResultResponse) response.getData();
        log.info("还款订单信息:[{}]", content);
    }
}
