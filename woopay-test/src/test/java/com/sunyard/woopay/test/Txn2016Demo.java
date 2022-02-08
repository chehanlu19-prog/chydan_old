package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.request.SubscribeRequest;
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
public class Txn2016Demo {

	@Autowired
	private WoopayClient woopayClient;

	/**
	 * 订阅通知
	 * @throws Exception
	 */
	@Test
	public void subscribe() throws Exception {
		SubscribeRequest subscribeRequest = new SubscribeRequest();
		List<SubscribeRequest.SubscribeList> list = new ArrayList<>();
		SubscribeRequest.SubscribeList subscribeList = new SubscribeRequest.SubscribeList();
		subscribeList.setCustomerId("541756e8ec3e45b9be9d2a39fb11f5bd");
		subscribeList.setSubscribeType("1");
		subscribeList.setAppId("1111111");
		subscribeList.setOpenId("1111");
		subscribeList.setSecret("000000");
		subscribeList.setTemplateId("1111");
		subscribeList.setOperationType("1");
		list.add(subscribeList);
		subscribeRequest.setSubscribeList(list);

		WoopayResponse response = woopayClient.execute(subscribeRequest);
		SubscribeResponse subscribeResponse = (SubscribeResponse) response.getData();
		log.info("应答数据:[{}]", JSONUtil.toJsonStr(subscribeResponse));
	}
}