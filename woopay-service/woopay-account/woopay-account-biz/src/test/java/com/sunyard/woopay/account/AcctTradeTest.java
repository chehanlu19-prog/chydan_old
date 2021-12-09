package com.sunyard.woopay.account;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.service.account.dto.data.BindBankCardInfo;
import com.sunyard.woopay.service.account.dto.data.BusinessInfo;
import com.sunyard.woopay.service.account.dto.data.ContactPersonInfo;
import com.sunyard.woopay.service.account.dto.data.LegalPersonInfo;
import com.sunyard.woopay.service.account.dto.req.AmtTradeAcctReqDto;
import com.sunyard.woopay.service.account.dto.req.BindBankCardReqDto;
import com.sunyard.woopay.service.account.dto.req.ImageFileCollectReqDto;
import org.junit.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class AcctTradeTest {

	@Test
	public void imageFileCollectTest() {
		String apiUrl = "http://127.0.0.1:9002/trade/acct/record";
		AmtTradeAcctReqDto request = new AmtTradeAcctReqDto();
		request.setAcctNo("20210002");
		request.setBookNo("100001");
		request.setAcctAmt("10");
		request.setAcctAmtType("01");
		request.setAcctType("01");
		request.setOrderId("xxxxxxxxxxxxxxxxxxxx");
		request.setTrxScenes("02");

		String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
		System.out.println( "返回消息:" + respMsg );
		JSONObject respJson = JSON.parseObject( respMsg );
		// 判断返回码
		if ( !"10000".equals( respJson.get( "code" ) ) ) {
			// 查看错误原因
			return;
		}
	}


	@Test
	public void bindBankCardTest() {
		String apiUrl = "http://127.0.0.1:9002/account/bindBankCard";
		BindBankCardReqDto request = new BindBankCardReqDto();
		request.setBlngSrcId("20001");
		request.setBlngSrcTp("M");
		request.setGalleryId("134234");
		request.setAcctType("01");

		BindBankCardInfo bindBankCardInfo = new BindBankCardInfo();
		bindBankCardInfo.setBankAcctNo("2222222");
		bindBankCardInfo.setBankBranchCode("222222");
		bindBankCardInfo.setBankBranchName("测试数据");
		bindBankCardInfo.setBankCode("11");
		bindBankCardInfo.setBankPhoneNumber("13988777788");
		bindBankCardInfo.setCity("22");
		bindBankCardInfo.setProvince("22");
		bindBankCardInfo.setName("2222222222222");
		request.setBindBankCardInfo(bindBankCardInfo);

		request.setCredentialType("0");
		request.setCredentialNumber("34099999999999999999999");
		request.setOperationFlag("10");

		String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
		System.out.println( "返回消息:" + respMsg );
		JSONObject respJson = JSON.parseObject( respMsg );
		// 判断返回码
		if ( !"10000".equals( respJson.get( "code" ) ) ) {
			// 查看错误原因
			return;
		}
	}

	@Test
	public void bindBankCard() {
		String apiUrl = "http://127.0.0.1:9002/open/account/bindBankCard";
		BindBankCardReqDto request = new BindBankCardReqDto();
		request.setBlngSrcId("20001");
		request.setBlngSrcTp("M");
		request.setGalleryId("134234");
		request.setAcctType("01");

		BindBankCardInfo bindBankCardInfo = new BindBankCardInfo();
		bindBankCardInfo.setBankAcctNo("2222222");
		bindBankCardInfo.setBankBranchCode("222222");
		bindBankCardInfo.setBankBranchName("测试数据");
		bindBankCardInfo.setBankCode("11");
		bindBankCardInfo.setBankPhoneNumber("13988777788");
		bindBankCardInfo.setCity("22");
		bindBankCardInfo.setProvince("22");
		bindBankCardInfo.setName("2222222222222");
		request.setBindBankCardInfo(bindBankCardInfo);

		request.setCredentialType("0");
		request.setCredentialNumber("34099999999999999999999");
		request.setOperationFlag("10");

		String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
		System.out.println( "返回消息:" + respMsg );
		JSONObject respJson = JSON.parseObject( respMsg );
		// 判断返回码
		if ( !"10000".equals( respJson.get( "code" ) ) ) {
			// 查看错误原因
			return;
		}
	}

}
