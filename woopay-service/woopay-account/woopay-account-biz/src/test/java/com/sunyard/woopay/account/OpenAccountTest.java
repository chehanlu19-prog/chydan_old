package com.sunyard.woopay.account;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.service.account.dto.data.*;
import com.sunyard.woopay.service.account.dto.req.*;
import org.junit.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest
public class OpenAccountTest {


	@Test
	public void accountApply() {
		String apiUrl = "http://127.0.0.1:9002/open/account/apply";
		OpenAccountReqDto request = new OpenAccountReqDto();
		request.setBlngSrcId("619172773667405826");
		request.setBlngSrcTp("P");
		request.setGalleryId("517796156869181440");
		request.setAcctType("00");

		CorporationInfo corporationInfo = new CorporationInfo();
//		corporationInfo.setApprovalNo("2222222");
		/*corporationInfo.setBasicAcctNo("2111111111111");
		corporationInfo.setCategoryType("101");
		corporationInfo.setCity("330100");
		corporationInfo.setCorAddress("11111111");
		corporationInfo.setCorEmail("daoq.c@sunyard.com");
		corporationInfo.setCorporationName("sxxxxxxxxxxx");
		corporationInfo.setCorporationShort("vvvvvvvvvvvvvv");
		corporationInfo.setCorType("01");
		corporationInfo.setDistrict("330108");
		corporationInfo.setIndustry("173");
		corporationInfo.setIndustryBelongType("122");
		corporationInfo.setProvince("33");
		corporationInfo.setScale("02");*/
		corporationInfo.setBasicAcctNo("6216701202229071810");
		corporationInfo.setCategoryType("101");
		corporationInfo.setCity("330100");
		corporationInfo.setCorAddress("11111111");
		corporationInfo.setCorEmail("daoq.c@sunyard.com");
		corporationInfo.setCorporationName("中山东路一");
		corporationInfo.setCorporationShort("中山东路一");
//		corporationInfo.setCorType("01");
		corporationInfo.setDistrict("330108");
		corporationInfo.setIndustry("173");
		corporationInfo.setIndustryBelongType("122");
		corporationInfo.setProvince("33");
		corporationInfo.setScale("02");
		request.setCorporationInfo(corporationInfo);

		BusinessInfo businessInfo = new BusinessInfo();
		businessInfo.setCompanyAddress("ccccccccccccc");
		businessInfo.setCompanyName("中山东路一");
		businessInfo.setExpiryDate("20211211");
		businessInfo.setIssDate("20211211");
		businessInfo.setNumber("91340121MA2NR21E20");
		businessInfo.setShortCompanyName("中山东路一");
		request.setBusinessInfo(businessInfo);

		LegalPersonInfo legalPersonInfo = new LegalPersonInfo();
		legalPersonInfo.setContactNumber("15555648552");
		legalPersonInfo.setEmail("daoq.c@sunyard.com");
		legalPersonInfo.setIssDate("20150116");
		legalPersonInfo.setExpiryDate("20250116");
		legalPersonInfo.setName("中山东路一");
		legalPersonInfo.setType("0");
		legalPersonInfo.setNumber("110101199003075250");
		request.setLegalPersonInfo(legalPersonInfo);

		/*ConsigneePersonInfo consigneePersonInfo = new ConsigneePersonInfo();
		consigneePersonInfo.setContactNumber("15555648552");
		consigneePersonInfo.setEmail("daoq.c@sunyard.com");
		consigneePersonInfo.setName("董啊立");
		consigneePersonInfo.setType("0");
		consigneePersonInfo.setNumber("430502197811223892");
		consigneePersonInfo.setIssDate("20150116");
		consigneePersonInfo.setExpiryDate("20250116");
		request.setConsigneePersonInfo(consigneePersonInfo);*/

		System.out.println( "请求信息:" + JSON.toJSONString( request ) );
		String respMsg = com.sunyard.woopay.account.HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
		System.out.println( "返回消息:" + respMsg );

	}




	@Test
	public void bindBankCardTest() {
		String apiUrl = "http://127.0.0.1:9002/open/account/bindBankCard";
		BindBankCardReqDto request = new BindBankCardReqDto();
		request.setBlngSrcId("619172773667405826");
		request.setBlngSrcTp("P");
		request.setGalleryId("517796156869181440");
		request.setAcctType("00");

		BindBankCardInfo bindBankCardInfo = new BindBankCardInfo();
//		bindBankCardInfo.setBankAcctNo("6255861839201749130");
//		bindBankCardInfo.setBankBranchCode("100");
//		bindBankCardInfo.setBankBranchName("邮政银行");
//		bindBankCardInfo.setBankCode("102");
//		bindBankCardInfo.setBankPhoneNumber("18362918308");
//		bindBankCardInfo.setProvince("33");
//		bindBankCardInfo.setCity("330100");
//		bindBankCardInfo.setName("道强");
		bindBankCardInfo.setBankAcctNo("6216701202229071810");
		bindBankCardInfo.setBankBranchCode("102331005448");
		bindBankCardInfo.setBankBranchName("中国工商银行股份有限公司杭州彩虹城支行");
		bindBankCardInfo.setBankCode("102");
		bindBankCardInfo.setBankPhoneNumber("15555648352");
		bindBankCardInfo.setProvince("33");
		bindBankCardInfo.setCity("330100");
		bindBankCardInfo.setName("中山东路一");
		request.setBindBankCardInfo(bindBankCardInfo);

		request.setCredentialType("0");
		request.setCredentialNumber("412824199867065532");
//		request.setOperationFlag("10");

		/*request.setCredentialType("0");
		request.setCredentialNumber("620444199709071914");
		request.setOperationFlag("10");*/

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
	public void bindBankConfirm() {
		String apiUrl = "http://127.0.0.1:9002/open/account/bindBankCard/confirm";
		BindBankCardConfirmReqDto request = new BindBankCardConfirmReqDto();
		request.setBlngSrcId("619172773667405826");
		request.setBlngSrcTp("P");
		request.setGalleryId("517796156869181440");
		request.setAcctType("00");
		request.setVerifyAmount("18");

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
	public void imageFileCollectTest() {
		String apiUrl = "http://127.0.0.1:9002/open/account/imageFile/upload";
		ImageFileCollectReqDto request = new ImageFileCollectReqDto();
		request.setBlngSrcId("619172773667405826");
		request.setBlngSrcTp("P");
		request.setGalleryId("517796156869181440");
		request.setAcctType("00");

		BusinessInfo businessInfo = new BusinessInfo();
		businessInfo.setCopy("e5c93569721b444280595bfdd825893e.jpeg");
		request.setBusinessInfo(businessInfo);

		ContactPersonInfo contactPersonInfo = new ContactPersonInfo();
		contactPersonInfo.setCopy("e5c93569721b444280595bfdd825893e.jpeg");
		contactPersonInfo.setNational("e5c93569721b444280595bfdd825893e.jpeg");
//		request.setContactPersonInfo(contactPersonInfo);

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
	public void signApply() {
		String apiUrl = "http://127.0.0.1:9002/open/sign/apply";
		UserSignApplyReqDto request = new UserSignApplyReqDto();
		request.setBlngSrcId("619172773667405825");
		request.setBlngSrcTp("M");
		request.setGalleryId("517796156869181440");
		request.setAcctType("00");
		request.setProtocolNumber("000110");
		request.setProtocolSignerType("20");
		ConsigneePersonInfo consigneePersonInfo = new ConsigneePersonInfo();
		consigneePersonInfo.setName("牛啊");
		consigneePersonInfo.setNumber("340822199409021116");
		consigneePersonInfo.setContactNumber("17316904060");
		request.setConsigneePersonInfo(consigneePersonInfo);
		request.setProtocolSignPhoneNumber("17316904060");
//		request.setImmediatelySign("10");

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
	public void incomeApply() {
		String apiUrl = "http://127.0.0.1:9002/open/income/apply";
		UserIncomeApplyReqDto request = new UserIncomeApplyReqDto();

		request.setBlngSrcId("188489999");
		request.setBlngSrcTp("M");
		request.setGalleryId("517796156869181440");
		request.setAcctType("00");
		request.setPayWay("10");
		request.setServicePhone("17316904060");

		List<UserIncomeApplyReqDto.AttachPayInfo> attachPayInfoList = new ArrayList<>();
		UserIncomeApplyReqDto.AttachPayInfo attachPayInfo = new UserIncomeApplyReqDto.AttachPayInfo();
		attachPayInfo.setAppID("5555555555");
		attachPayInfo.setPayType("01");
		attachPayInfo.setAuthPath("http://www.baidu.com");
		attachPayInfoList.add(attachPayInfo);

		UserIncomeApplyReqDto.AttachPayInfo attachPayInfo1 = new UserIncomeApplyReqDto.AttachPayInfo();
		attachPayInfo1.setAppID("5555555555");
		attachPayInfo1.setPayType("00");
		attachPayInfo1.setAuthPath("http://www.baidu.com");
		attachPayInfoList.add(attachPayInfo1);
		request.setAttachPayInfoList(attachPayInfoList);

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
