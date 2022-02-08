package com.sunyard.woopay.test;

import cn.hutool.core.lang.Assert;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.dto.OrderAdjustDto;
import com.sunyard.woopay.api.request.OrderAdjustRepayRequest;
import com.sunyard.woopay.api.response.OrderAdjustResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class Txn2103Demo {

    @Autowired
    private WoopayClient woopayClient;

    /**
     * 还款订单调整
     * @throws Exception
     */
    @Test
    public void orderAdjustRequest() throws Exception {
		OrderAdjustRepayRequest parameterRequest = new OrderAdjustRepayRequest();
		//支付订单号
		parameterRequest.setOrderId("535153499961294848");
		//调整信息
		List<OrderAdjustDto> list = new ArrayList<>();
		OrderAdjustDto orderAdjustDto1 = new OrderAdjustDto();
		orderAdjustDto1.setAdjustMktId(getRandomNickname(8));
		orderAdjustDto1.setAdjustAmt("6.00");
		orderAdjustDto1.setOutAcctNo("523587051950440448");
		list.add(orderAdjustDto1);
		OrderAdjustDto orderAdjustDto2 = new OrderAdjustDto();
		orderAdjustDto2.setAdjustMktId(getRandomNickname(8));
		orderAdjustDto2.setAdjustAmt("4.00");
		orderAdjustDto2.setOutAcctNo("523587051950440448");
		list.add(orderAdjustDto2);
		parameterRequest.setAdjustList(list);
        WoopayResponse response = woopayClient.execute(parameterRequest);
		OrderAdjustResponse orderAdjustResponse = (OrderAdjustResponse) response.getData();
		Assert.notNull(orderAdjustResponse, "还款订单调整出现异常");
		log.info("应答数据:[{}]", JSONUtil.toJsonStr(orderAdjustResponse));
    }


	public static String getRandomNickname(int length) {
		String val = "";
		Random random = new Random();
		for (int i = 0; i < length; i++) {
			val += String.valueOf(random.nextInt(10));
		}
		return val;
	}
}