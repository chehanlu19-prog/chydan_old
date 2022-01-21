package com.sunyard.woopay.credit;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.CreditBillStatusEnum;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sign.dto.SignKeys;
import com.sunyard.woopay.common.sign.service.SignService;
import com.sunyard.woopay.common.sign.service.impl.SignServiceMD5Impl;
import com.sunyard.woopay.common.sign.util.MD5Utils;
import com.sunyard.woopay.credit.entity.CrIouInfo;
import com.sunyard.woopay.credit.service.CrIouInfoService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@SpringBootTest
public class TestSign {

	@Autowired
	private CrIouInfoService crIouInfoService;

	@Test
	public void testSign() throws Exception {
		// 获取签名处理服务
		SignKeys signKeys = new SignKeys();
		signKeys.setKey("cdd96f8a413c1b95de56f81d4af351a5");
		SignService signService = new SignServiceMD5Impl();

		Map parmMap = new HashMap();


/*		// 加入机构md5密钥
		parameters.put("key", config.getMd5Key());
		// 获取加密字符串
		String signData = packSignData(parameters);*/
		// 生成签名
		String data = "bizContent=eyJvdXRPcmRlcklkIjoiMDAwMDAwMDAwMDAwIiwiYml6Q2hhbm5lbCI6IjAwIiwiYml6U2NlbmVzIjoiMDEiLCJkZXZjSW5mbyI6bnVsbCwicmV0dXJuVXJsIjoid3d3LmJhaWR1LmNvbSIsInF1aXRVcmwiOiJ3d3cuYmFpZHUuY29tIiwibm90aWZ5VXJsIjoid3d3LmJhaWR1LmNvbSIsIm92ZXJUaW1lIjoiMyIsImN1c3RvbWVySWQiOm51bGwsIm9yZGVySW5mbyI6eyJzdWJqZWN0IjoidGVzdCIsIm1lcmNoYW50SWQiOiIwMDAwMCIsImluQWNjdE5vIjpudWxsLCJzdW1BbXQiOiIxMDAuMDkiLCJkaXNhYmxlU3RnIjoiMCJ9LCJnb29kSW5mb0xpc3QiOlt7Im1yY2hudE5hbWUiOm51bGwsImdvb2ROYW1lIjoidGVzdCIsImdvb2RJbWFnZSI6bnVsbCwiZ29vZERlc2MiOm51bGwsIkdvb2RQcmljZSI6bnVsbH0seyJtcmNobnROYW1lIjpudWxsLCJnb29kTmFtZSI6InRlc3QxIiwiZ29vZEltYWdlIjpudWxsLCJnb29kRGVzYyI6bnVsbCwiR29vZFByaWNlIjpudWxsfSx7Im1yY2hudE5hbWUiOm51bGwsImdvb2ROYW1lIjoidGVzdDIiLCJnb29kSW1hZ2UiOm51bGwsImdvb2REZXNjIjpudWxsLCJHb29kUHJpY2UiOm51bGx9XSwiTWVyY2hhbnRSZW1hcmsiOnsiY3VzdEhzdENzcEluZm8iOm51bGwsImlzRXhpc3RIaXNUcmFucyI6IjAiLCJsYXN0Q3NwVGltZSI6bnVsbCwibGFzdENzcE1vZGUiOm51bGwsImFubkNzcENudCI6MH0sIlNjZW5lc0luZm8iOnsic3RvcmVJZCI6Ijk5OTkiLCJzdG9yZU5hbWUiOiLlsI/psbzlsI/psbwifX0=&key=cdd96f8a413c1b95de56f81d4af351a5&reqDate=20211215&reqTime=170739&signType=MD5&sourceId=9999&sourceType=M&transCode=2001&version=1.0";
		String sign =  MD5Utils.MD5(data);
		log.info("sign:{}",sign);

		String data1 = "bbc102ff7d179c0e4bf927dd51b20afe";
		String vsgin = MD5Utils.MD5(data);
		boolean flag = StringUtils.equals(sign, data1);
		log.info("vsgin:{}",vsgin);
		log.info("flag:{}",flag);

	}

	@Test
	public void test02(){
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("DATE_FORMAT(CREATED_TIME,'%Y%m%d')", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
		queryWrapper.eq("customer_id","0999a7f6dde94380837a628e1927e81d");
		queryWrapper.notIn("bill_status", CreditBillStatusEnum.REPAID.getCode(),CreditBillStatusEnum.REFUND_SUCCESS.getCode());
		List<CrIouInfo> iouList = crIouInfoService.list(queryWrapper);
		if(!iouList.isEmpty()) {
			for (CrIouInfo crIouInfo : iouList) {
				log.info("iouList={}", JSONUtil.toJsonStr(crIouInfo));
			}
		}
	}

}