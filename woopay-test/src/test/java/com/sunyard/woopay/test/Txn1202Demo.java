package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.request.QuerySubscribeRequest;
import com.sunyard.woopay.api.request.SubscribeRequest;
import com.sunyard.woopay.api.response.QuerySubscribeResponse;
import com.sunyard.woopay.api.response.SubscribeResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;


@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class Txn1202Demo {

	@Autowired
	private WoopayClient woopayClient;

	/**
	 * 订阅通知查询
	 * @throws Exception
	 */
	@Test
	public void querySubscribe() throws Exception {
		QuerySubscribeRequest subscribeRequest = new QuerySubscribeRequest();
		subscribeRequest.setCustomerId("0052882520dc4240b1c4d9ef7ce846fc");
		subscribeRequest.setAppId("wx40bfc69c8f07ea78");

		WoopayResponse response = woopayClient.execute(subscribeRequest);
		QuerySubscribeResponse querySubscribeResponse = (QuerySubscribeResponse) response.getData();
		log.info("应答数据:[{}]", JSONUtil.toJsonStr(querySubscribeResponse));
	}
}