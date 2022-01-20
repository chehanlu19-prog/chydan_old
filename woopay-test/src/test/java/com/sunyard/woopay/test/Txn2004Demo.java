package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.dto.DevcInfo;
import com.sunyard.woopay.api.enums.BizChannelEnum;
import com.sunyard.woopay.api.request.PrecreateRepayOrderRequest;
import com.sunyard.woopay.api.response.PrecreateRepayOrderResponse;
import com.sunyard.woopay.api.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class Txn2004Demo {

    @Autowired
    private WoopayClient woopayClient;


    /**
     * 还款订单预创建
     *
     * @throws Exception
     */
    @Test
    public void test() throws Exception {
        PrecreateRepayOrderRequest payOrderRequest = new PrecreateRepayOrderRequest();
        // 外部订单号
        String orderId = StringUtil.createId();
        log.info("订单号:{}", orderId);
        payOrderRequest.setOutOrderId(orderId);
        payOrderRequest.setBizChannel(BizChannelEnum.WOOPAY_MINI_APPS.getCode());
        payOrderRequest.setOverTime("60");
		payOrderRequest.setSumAmt(new BigDecimal("0.25"));
		payOrderRequest.setCustomerId("3b5b884183cd4a059f06854923def918");
		payOrderRequest.setSubOrderSize(1);
		DevcInfo devcInfo = new DevcInfo();
		devcInfo.setDeviceName("iphone 11");
		devcInfo.setIp("127.0.0.1");

		devcInfo.setLoginTime("2022-01-18 09:12:10");
		payOrderRequest.setDevcInfo(devcInfo);
		List<PrecreateRepayOrderRequest.SubRrecreateRepayOrderInfoDto> subOrderList = new ArrayList<>();
		PrecreateRepayOrderRequest.SubRrecreateRepayOrderInfoDto subDto = new PrecreateRepayOrderRequest.SubRrecreateRepayOrderInfoDto();
		subDto.setRepayPlanId("528657962693033985");
		subDto.setRepayPlanId("528657962734977024");
		subOrderList.add(subDto);
		payOrderRequest.setSubOrderList(subOrderList);


        // 商品列表字段
        WoopayResponse response = woopayClient.execute(payOrderRequest);
        System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
        PrecreateRepayOrderResponse content = (PrecreateRepayOrderResponse) response.getData();
        log.info("平台订单号:[{}]", content.getOrderId());
        log.info("支付方式:[{}]", content.getPayMethList());
    }
}