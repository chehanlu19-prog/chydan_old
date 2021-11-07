package com.sunyard.woopay.service.merchant.manager;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.merchant.manager.dto.transaction.StatementDownloadReqDto;
import com.sunyard.woopay.service.merchant.manager.service.StatementDownloadService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @author wd
 * @program: woopay
 * @description: 对账单下载测试
 * @date 2021-05-17 10:50:16
 * @Version 1.0
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayMerchantApplication.class)
public class StatementDownloadTest {

	@Autowired
	private StatementDownloadService statementDownloadService;

	@Test
	public void downloadBills() {
		StatementDownloadReqDto req = new StatementDownloadReqDto();
		req.setBillDate("20210506");
		ResponseDto responseDto = statementDownloadService.download(req);
		System.out.println(JSONObject.toJSON(responseDto));
	}
}
