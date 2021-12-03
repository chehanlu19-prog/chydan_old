package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.request.DemoRequest;
import com.sunyard.woopay.api.request.PrecreatePayOrderRequest;
import com.sunyard.woopay.common.core.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.math.BigDecimal;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest()
class WoopayPayTestApplicationTest {
    @BeforeEach
    void setUp() {
    }

    @AfterEach
    void tearDown() {
    }

    @Autowired
    private WoopayClient woopayClient;

	@Test
	public void PrecreatePayOrderTest() throws Exception {
		PrecreatePayOrderRequest payOrderRequest = new PrecreatePayOrderRequest();
		payOrderRequest.setOutOrderId("0001");
		payOrderRequest.setBizChannel("01");
		payOrderRequest.setBizScenes("00");
		PrecreatePayOrderRequest.PrecreatePayOrderReqOrderInfoDto orderInfoDto = new PrecreatePayOrderRequest.PrecreatePayOrderReqOrderInfoDto();
		orderInfoDto.setSubject("订单测试");
		orderInfoDto.setMerchantId("00001");
		orderInfoDto.setSumAmt(new BigDecimal(100));
		orderInfoDto.setDisableStg("测试商品");
		payOrderRequest.setOrderInfoDto(orderInfoDto);
		WoopayResponse response = woopayClient.execute(payOrderRequest);
		System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
	}



    @Test
    public void generalPay() throws Exception {
        DemoRequest content = new DemoRequest();
        String reqOrdId = DateUtils.getDateTime();
        content.setReqOrdId(reqOrdId);
//		content.setBizFeeType("01");//
        content.setPlatName("32");
        content.setNotifyUrl("http://10.204.63.156:6062/wechatTest/notify");
        content.setOverTime("1440");
        content.setQuitUrl("https://www.xiaomi.com");
        content.setReturnUrl("http://www.baidu.com");
        DemoRequest.SceneInfo sceneInfo = new DemoRequest.SceneInfo();
        sceneInfo.setAppType("03");//应用类型 01-app  02-公众号 03-小程序  04-生活号 05-电脑网站 06-手机网站
        sceneInfo.setBizType("A");//A-线上支付 （默认） B-线下支付
        sceneInfo.setSettleType("D");//D-担保交易(默认)  C-即时到账
        sceneInfo.setTerminalType("B");//终端类型 A-pc端 B-手机端 C-ipad端;
        sceneInfo.setTerninalIp("10.0.27.0");
        content.setSceneInfoDto(sceneInfo);
        DemoRequest.OrderInfo orderInfo = new DemoRequest.OrderInfo();
        String mchOrdId = "mch_" + reqOrdId;
        orderInfo.setMchOrdId(mchOrdId);
        orderInfo.setMchFeeType("01");
        orderInfo.setTotalAmt(new BigDecimal("1.00"));
        orderInfo.setSubject("10");
        orderInfo.setDescription("普通支付订单创建测试");
        orderInfo.setSellerId("2021001");
        orderInfo.setRemark("备注1");
        content.setGeneralOrderInfoDto(orderInfo);
        content.setPayerInfoDto(new DemoRequest.PayerInfoDto("2021002"));
        WoopayResponse response = woopayClient.execute(content);
        System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
    }
}