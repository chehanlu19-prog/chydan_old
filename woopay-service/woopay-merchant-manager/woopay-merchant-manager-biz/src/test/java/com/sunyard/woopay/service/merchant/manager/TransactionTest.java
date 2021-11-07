package com.sunyard.woopay.service.merchant.manager;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.detail.info.ProductInfo;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedDepositsConfirmProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedGuaranteeQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.RefundProvideReqDto;
import com.sunyard.woopay.service.merchant.manager.service.GuaranteeConfirmService;
import com.sunyard.woopay.service.merchant.manager.service.GuaranteeService;
import com.sunyard.woopay.service.merchant.manager.service.RefundAccountService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayMerchantApplication.class)
public class TransactionTest {

	@Autowired
	private GuaranteeService guaranteeService;

	@Test
	public void queryGuarantee(){
		CombinedGuaranteeQueryProvideReqDto reqDto = new CombinedGuaranteeQueryProvideReqDto();
		reqDto.setReqOrderId("73912724584660992");
		ResponseDto responseDto = guaranteeService.combinedQuery(reqDto);
		System.out.println(JSONObject.toJSON(responseDto));
	}

	@Autowired
	private GuaranteeConfirmService guaranteeConfirmService;

	@Test
	public void confirmGuarantee(){
		CombinedDepositsConfirmProvideReqDto reqDto = new CombinedDepositsConfirmProvideReqDto();
		reqDto.setConfirmId("2021081200005");
		reqDto.setGuaranteeDepositId("4704278621629978660");
		reqDto.setAmount(new BigDecimal("1"));
		reqDto.setPassword("3333");
		Extra extra = new Extra();
		List<ProductInfo> productInfos = new ArrayList<>();
		ProductInfo productInfo = new ProductInfo();
		productInfo.setOrderAmount(new BigDecimal("1"));
		productInfo.setOrderNo("888888888888");
		productInfo.setProductCount("1");
		productInfo.setProductName("数据测试");
		productInfos.add(productInfo);
		extra.setProductInfos(productInfos);
		reqDto.setExtra(extra);
		ResponseDto responseDto = guaranteeConfirmService.combinedGuaranteeConfirm(reqDto);
		System.out.println(JSONObject.toJSON(responseDto));
	}

	@Autowired
	private RefundAccountService refundAccountService;

	@Test
	public void refund(){
		RefundProvideReqDto reqDto = new RefundProvideReqDto();
		reqDto.setRefundId("2021081200000112");
		reqDto.setRefBackId("4704381118387916848");

		reqDto.setAmount(new BigDecimal("220"));

		ResponseDto responseDto = refundAccountService.create(reqDto);
		System.out.println(JSONObject.toJSON(responseDto));
	}
}
