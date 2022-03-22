package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.request.DownloadBillRequest;
import com.sunyard.woopay.api.response.DownloadBillResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @author wd
 * @program: woopay
 * @description:
 * @date 2022-03-22 14:58:28
 * @Version 1.0
 */
@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class BillFileDownloadTest {

	@Autowired
	private WoopayClient woopayClient;

	@Test
	public void BillFileDownload() throws Exception {
		DownloadBillRequest downloadBillRequest = new DownloadBillRequest();
		downloadBillRequest.setOrganId("523578740114980864");
		downloadBillRequest.setFileType("01");
		downloadBillRequest.setBillDate("20220320");
		WoopayResponse response = woopayClient.execute(downloadBillRequest);
		System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
		DownloadBillResponse downloadBillResponse = (DownloadBillResponse) response.getData();
		log.info("响应结果:[{}]", JSONUtil.toJsonStr(downloadBillResponse));

	}
}
