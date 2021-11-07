package com.sunyard.woopay.service.account;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.service.account.dto.VBalanceAcctInfoDto;
import com.sunyard.woopay.service.account.dto.detail.UserApplyDetailData;
import com.sunyard.woopay.service.account.dto.detail.info.BusinessLicenseInfo;
import com.sunyard.woopay.service.account.dto.detail.info.IdCardInfo;
import com.sunyard.woopay.service.account.dto.detail.info.LegalPersonIdCardInfo;
import com.sunyard.woopay.service.account.dto.detail.info.SettleAcctInfo;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplyIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplyQueryIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.open.UserApplySmsCodeIssueReqDto;
import org.junit.Test;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/9 0009 10:48
 * @Description: 用户进件
 */
public class UserApplyTest {


	@Test
	public void merchantApply() {

		//本地测试环境
		String apiUrl = "http://127.0.0.1:6067/account/apply/create";

		UserApplyIssueReqDto reqDto = new UserApplyIssueReqDto();
		reqDto.setBizSysId("0001");
		reqDto.setBizUsrId("2222888880000009");
		reqDto.setAccountRouteId("AT000001");
		reqDto.setReqApplyId("req20218800888888865");
		reqDto.setUserType("A");


		UserApplyDetailData applyDetailData = new UserApplyDetailData();
		applyDetailData.setOrganizationType("1");
		applyDetailData.setShortName("酷酷我");

		BusinessLicenseInfo businessLicenseInfo = new BusinessLicenseInfo();
		businessLicenseInfo.setCompanyAddress("贵州省贵阳市北大梦想城");
		businessLicenseInfo.setCompanyName("啊哈哈有限公司");
		businessLicenseInfo.setCopy("57239977628532736.png");
		businessLicenseInfo.setNumber("999999789022345699");
		businessLicenseInfo.setValidTime("2010-09-15,长期");
		applyDetailData.setBusinessLicenseInfo(businessLicenseInfo);



//		IdCardInfo idCardInfo = new IdCardInfo();
//		idCardInfo.setName("道强");
//		idCardInfo.setNumber("110110199409021145");
//		idCardInfo.setCopy("微信图片_20210325171939.png");
//		idCardInfo.setNational("微信图片_20210325171939.png");
//		idCardInfo.setValidTime("2010-09-15,长期");
//		applyDetailData.setIdCardInfo(idCardInfo);

		LegalPersonIdCardInfo legalPersonIdCardInfo = new LegalPersonIdCardInfo();
		legalPersonIdCardInfo.setType("1");
		legalPersonIdCardInfo.setName("道");
		legalPersonIdCardInfo.setNumber("110120199409021569");
		legalPersonIdCardInfo.setCopy("57239977628532736.png");
		legalPersonIdCardInfo.setNational("57239977628532736.png");
		legalPersonIdCardInfo.setValidTime("2010-09-15,长期");
		applyDetailData.setLegalPersonIdCardInfo(legalPersonIdCardInfo);



		applyDetailData.setContactMobileNumber("17316904060");
		applyDetailData.setContactEmail("daoq.c@hh.com");


		SettleAcctInfo settleAcctInfo = new SettleAcctInfo();
		settleAcctInfo.setBankCode("105100000017");
		settleAcctInfo.setName("啊哈哈有限公司");
		settleAcctInfo.setBankAcctNo("6217001890003299390");
		settleAcctInfo.setType("2");
		settleAcctInfo.setBankAddressCode("110105");
		settleAcctInfo.setBankBranchCode("105403000079");
		applyDetailData.setSettleAcctInfo(settleAcctInfo);


		applyDetailData.setSmsCode("534356");
		applyDetailData.setPassword("pa55w0rd");
		reqDto.setUserApplyDetailData(applyDetailData);

		String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( reqDto ) );
		System.out.println( "返回消息:" + respMsg );
		JSONObject respJson = JSON.parseObject( respMsg );
		// 判断返回码
		if ( !"10000".equals( respJson.get( "code" ) ) ) {
			// 查看错误原因
			return;
		}
	}


	@Test
	public void personApply() {

		//本地测试环境
		String apiUrl = "http://127.0.0.1:6067/account/apply/create";

		UserApplyIssueReqDto reqDto = new UserApplyIssueReqDto();
		reqDto.setBizSysId("0001");
		reqDto.setBizUsrId("20212021");
		reqDto.setAccountRouteId("AT000001");
		reqDto.setReqApplyId("REQ202106150000002");
		reqDto.setUserType("P");


		UserApplyDetailData applyDetailData = new UserApplyDetailData();
		applyDetailData.setSmsCode("534356");
		applyDetailData.setPassword("pa55w0rd");

		IdCardInfo idCardInfo = new IdCardInfo();
		idCardInfo.setName("帅帅");
		idCardInfo.setNumber("110110199409021175");
		idCardInfo.setCopy("57239977628532736.png");
		idCardInfo.setNational("57239977628532736.png");
		idCardInfo.setValidTime("2010-09-15,长期");
		applyDetailData.setIdCardInfo(idCardInfo);


		applyDetailData.setMobileNumber("17316904060");

		SettleAcctInfo settleAcctInfo = new SettleAcctInfo();
		settleAcctInfo.setBankCode("105100000017");
		settleAcctInfo.setName("帅帅");
		settleAcctInfo.setBankAcctNo("6217001890003299390");
		settleAcctInfo.setType("1");
		settleAcctInfo.setBankAddressCode("110105");
		settleAcctInfo.setBankBranchCode("105403000079");
		applyDetailData.setSettleAcctInfo(settleAcctInfo);


//        applyDetailData.setSmsCode("102311");
//        applyDetailData.setPassword("123456");

		reqDto.setUserApplyDetailData(applyDetailData);

		String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( reqDto ) );
		System.out.println( "返回消息:" + respMsg );
		JSONObject respJson = JSON.parseObject( respMsg );
		// 判断返回码
		if ( !"10000".equals( respJson.get( "code" ) ) ) {
			// 查看错误原因
			return;
		}
	}

	@Test
	public void smsCode() {

		//本地测试环境
		String apiUrl = "http://127.0.0.1:6067/account/apply/smscode";

		UserApplySmsCodeIssueReqDto reqDto = new UserApplySmsCodeIssueReqDto();
		reqDto.setMobileNumber("15555648552");

		String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( reqDto ) );
		System.out.println( "返回消息:" + respMsg );
		JSONObject respJson = JSON.parseObject( respMsg );
		// 判断返回码
		if ( !"10000".equals( respJson.get( "code" ) ) ) {
			// 查看错误原因
			return;
		}
	}

	@Test
	public void query() {

		//本地测试环境
		String apiUrl = "http://localhost:6067/account/apply/query";

		UserApplyQueryIssueReqDto reqDto = new UserApplyQueryIssueReqDto();

		reqDto.setReqApplyId("65861528963776512");
		reqDto.setApplyId("65861560500748288");

		String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( reqDto ) );
		System.out.println( "返回消息:" + respMsg );
		JSONObject respJson = JSON.parseObject( respMsg );
		// 判断返回码
		if ( !"10000".equals( respJson.get( "code" ) ) ) {
			// 查看错误原因
			return;
		}
	}

	@Test
	public void queryBalance() {

		//本地测试环境
		String apiUrl = "http://localhost:6067/vbalanceacctinfo/queryBalance";

		VBalanceAcctInfoDto vBalanceAcctInfoDto = new VBalanceAcctInfoDto();
		vBalanceAcctInfoDto.setBizUserId("2021001");

		String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( vBalanceAcctInfoDto ) );
		System.out.println( "返回消息:" + respMsg );
		JSONObject respJson = JSON.parseObject( respMsg );
		// 判断返回码
		if ( !"10000".equals( respJson.get( "code" ) ) ) {
			// 查看错误原因
			return;
		}
	}
}
