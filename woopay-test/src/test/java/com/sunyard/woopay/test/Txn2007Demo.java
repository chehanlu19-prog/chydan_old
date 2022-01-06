package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.enums.SourceEnum;
import com.sunyard.woopay.api.request.RefundOrderRequest;
import com.sunyard.woopay.api.response.RefundOrderResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class Txn2007Demo {

    @Autowired
    private WoopayClient woopayClient;

    /**
     * 订单退款
     * @throws Exception
     */
    @Test
    public void refundOrderRequest() throws Exception {
        RefundOrderRequest refundOrderRequest = new RefundOrderRequest();
        //来源
        refundOrderRequest.setSource(SourceEnum.INTERFACE.getCode());
        //操作者编号
        refundOrderRequest.setOperatorId("1000001");
        //操作者名称
        refundOrderRequest.setOperatorName("xxxxxxxx");
        //原支付订单号
        refundOrderRequest.setOrderId("522407758453014528");
        //原外部支付订单号
//        refundOrderRequest.setOutOrderId("13482397402349208");
        //外部退款订单号
        refundOrderRequest.setOutRfndOrdId("20211204000001");
        //通知地址
        refundOrderRequest.setNotifyUrl("http://www.sunyard.com");
        //退款原因
        refundOrderRequest.setReason("因为想退款，所以就退款");
        WoopayResponse response = woopayClient.execute(refundOrderRequest);
		RefundOrderResponse refundOrderResponse = (RefundOrderResponse) response.getData();
		log.info("应答数据:[{}]", JSONUtil.toJsonStr(refundOrderResponse));
    }
}