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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

//@ExtendWith(SpringExtension.class)
@SpringBootTest
public class OpenAccountTest {

	@Test
	public void imageFileCollectTest() {
		String apiUrl = "http://127.0.0.1:9002/open/account/imageFile/upload";
		ImageFileCollectReqDto request = new ImageFileCollectReqDto();
		request.setBlngSrcId("20001");
		request.setBlngSrcTp("M");
		request.setGalleryId("134234");
		request.setAcctType("01");

		BusinessInfo businessInfo = new BusinessInfo();
		businessInfo.setCopy("100861");
		request.setBusinessInfo(businessInfo);

		ContactPersonInfo contactPersonInfo = new ContactPersonInfo();
		contactPersonInfo.setCopy("100861");
		contactPersonInfo.setNational("100861");
		request.setContactPersonInfo(contactPersonInfo);

		LegalPersonInfo legalPersonInfo = new LegalPersonInfo();
		legalPersonInfo.setCopy("100861");
		legalPersonInfo.setNational("100861");
		request.setLegalPersonInfo(legalPersonInfo);

		request.setOpenProveImageFileCopy("100861");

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

	public static void main(String[] args) {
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
