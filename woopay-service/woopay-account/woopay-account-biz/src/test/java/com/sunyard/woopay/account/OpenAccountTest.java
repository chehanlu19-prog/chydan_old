package com.sunyard.woopay.account;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.service.account.dto.data.BindBankCardInfo;
import com.sunyard.woopay.service.account.dto.data.BusinessInfo;
import com.sunyard.woopay.service.account.dto.data.ContactPersonInfo;
import com.sunyard.woopay.service.account.dto.data.LegalPersonInfo;
import com.sunyard.woopay.service.account.dto.req.BindBankCardReqDto;
import com.sunyard.woopay.service.account.dto.req.ImageFileCollectReqDto;
import org.junit.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class OpenAccountTest {

	@Test
	public void imageFileCollectTest() {
		String apiUrl = "http://127.0.0.1:9002/open/account/imageFile/upload";
		ImageFileCollectReqDto request = new ImageFileCollectReqDto();
		request.setBlngSrcId("521717730756263936");
		request.setBlngSrcTp("M");
		request.setGalleryId("517796156869181440");
		request.setAcctType("00");

		BusinessInfo businessInfo = new BusinessInfo();
		businessInfo.setCopy("e5c93569721b444280595bfdd825893e.jpeg");
		request.setBusinessInfo(businessInfo);

		ContactPersonInfo contactPersonInfo = new ContactPersonInfo();
		contactPersonInfo.setCopy("e5c93569721b444280595bfdd825893e.jpeg");
		contactPersonInfo.setNational("e5c93569721b444280595bfdd825893e.jpeg");
		request.setContactPersonInfo(contactPersonInfo);

		LegalPersonInfo legalPersonInfo = new LegalPersonInfo();
		legalPersonInfo.setCopy("e5c93569721b444280595bfdd825893e.jpeg");
		legalPersonInfo.setNational("e5c93569721b444280595bfdd825893e.jpeg");
		request.setLegalPersonInfo(legalPersonInfo);

		request.setOpenProveImageFileCopy("e5c93569721b444280595bfdd825893e.jpeg");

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
		String apiUrl = "http://127.0.0.1:9002/open/account/bindBankCard";
		BindBankCardReqDto request = new BindBankCardReqDto();
		request.setBlngSrcId("521717730756263936");
		request.setBlngSrcTp("M");
		request.setGalleryId("517796156869181440");
		request.setAcctType("00");

		BindBankCardInfo bindBankCardInfo = new BindBankCardInfo();
		bindBankCardInfo.setBankAcctNo("2222222");
		bindBankCardInfo.setBankBranchCode("222222");
		bindBankCardInfo.setBankBranchName("测试数据");
		bindBankCardInfo.setBankCode("110");
		bindBankCardInfo.setBankPhoneNumber("13988777788");
		bindBankCardInfo.setCity("22");
		bindBankCardInfo.setProvince("22");
		bindBankCardInfo.setName("2222222222222");
		request.setBindBankCardInfo(bindBankCardInfo);

		request.setCredentialType("0");
		request.setCredentialNumber("340822199409031119");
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
