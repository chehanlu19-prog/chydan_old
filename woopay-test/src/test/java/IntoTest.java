
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.request.WithdrawalRequest;
import com.sunyard.woopay.api.request.into.*;
import com.sunyard.woopay.api.request.into.CusApplicationsRequest.IdCard;
import com.sunyard.woopay.api.request.into.MchApplicationsRequest.BusinessLicense;
import com.sunyard.woopay.api.request.into.MchApplicationsRequest.LegalPersonIdCard;
import com.sunyard.woopay.api.request.into.MchApplicationsRequest.OrganizationCert;
import com.sunyard.woopay.api.request.into.MchApplicationsRequest.TaxRegistrationCert;
import com.sunyard.woopay.api.request.into.UserInfoSyncRequest.UserInfo;
import com.sunyard.woopay.test.WoopayPayTestApplication;
import org.apache.commons.io.IOUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.io.File;
import java.io.FileInputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * @Description 单元测试
 * @Author : zhangxin
 * @Date : 2021/1/29 16:44
 * @Version : 1.0
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class IntoTest {


	@Autowired
	private WoopayClient woopayClient;

	@Test
	public void tx(){
		WithdrawalRequest request = new WithdrawalRequest();
		request.setAmount(BigDecimal.ONE);
		request.setBalanceId("65641027687415808");
		request.setUseDafultBank("0");
		request.setBizUsrId("2021002");
		request.setReqWithdrawalsId("100000025");
		request.setFeeAmount(BigDecimal.ZERO);
		request.setMobileNumber("13877778888");
		request.setBusinessType("0");
		WoopayResponse response = woopayClient.execute(request);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
	}

	/**
	 * 同步用户信息
	 */
	@Test
	public void userInfoSyncList() {
		UserInfoSyncRequest content = new UserInfoSyncRequest();
		List userInfoList = new ArrayList<UserInfo>();
		UserInfo UserInfo1 = new UserInfo();
		UserInfo1.setBizUsrId("2021003");
		UserInfo1.setRefUsrName("哈哈哈");
		UserInfo1.setUsrType("A");
		UserInfo1.setMetadata("99999999");
				/*UserInfo UserInfo2 = new UserInfo();
					UserInfo2.setBizUsrId("2021002");
					UserInfo2.setRefUsrName("来来来");
					UserInfo2.setUsrType("P");
					UserInfo2.setMetadata("");*/
		userInfoList.add(UserInfo1);
//			userInfoList.add(UserInfo2);
		content.setUserInfoList(userInfoList);

		WoopayResponse response = woopayClient.execute(content);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
	}



	/**
	 * 个人进件
	 */
	@Test
	public void cusApplications() {
		CusApplicationsRequest cusApplicationsRequest = new CusApplicationsRequest();
		cusApplicationsRequest.setReqApplyId("202106170000000112");
		cusApplicationsRequest.setIdCard(new IdCard("65636575148507136","65636982822273024","操道强","52020319970318281X","2015-01-16,2025-01-16"));
		cusApplicationsRequest.setMobileNumber("15555648552");
		cusApplicationsRequest.setSettleAcct(new SettleAcct("","102100099996","操道强","330108","102100099996","6212261202029091890"));
		cusApplicationsRequest.setSmsCode("542025");
		cusApplicationsRequest.setPassword("pa55w0rd");
		cusApplicationsRequest.setBizSysId("0001");
		cusApplicationsRequest.setBizUserId("2021002");
		cusApplicationsRequest.setDefaultFlag("1");
		cusApplicationsRequest.setAccountRouteId("123");
		cusApplicationsRequest.setMetadata("");

		WoopayResponse response = woopayClient.execute(cusApplicationsRequest);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
	}

	/**
	 * 二级商户进件
	 */
	@Test
	public void mchApplications() {
		MchApplicationsRequest mchApplicationsRequest = new MchApplicationsRequest();
		mchApplicationsRequest.setReqApplyId("202107020001");
		mchApplicationsRequest.setOrganizationType("1");
		mchApplicationsRequest.setShortName("中灵广惠");
		mchApplicationsRequest.setBusinessLicense(new BusinessLicense("70673344353009664","91520102MA6J400T4C",
				"贵州中灵广惠医药健康产业发展有限公司",
				"贵州省贵阳市南明区水口寺中天世纪新城三组团E2栋1单元5层1、2、3、4、5、6、7、8、9号[水口寺办事处]","2019-11-11,长期"));
		mchApplicationsRequest.setOrganizationCert(new OrganizationCert());
		mchApplicationsRequest.setTaxRegistrationCert(new TaxRegistrationCert());
		mchApplicationsRequest.setSettleAcct(new SettleAcct("2","313701099012","贵州中灵广惠医药健康产业发展有限公司",
				"520100","313701099012","0109001100001673"));
		mchApplicationsRequest.setLegalPersonIdCard(
				new LegalPersonIdCard("党黎明","1","70673062617415680","70672566527721472","520103198205182016","2015-11-17,2035-11-17"));
		mchApplicationsRequest.setContactIdCard(
				new MchApplicationsRequest.ContactIdCard("穆前明","1","70673810935775232","70674036073431040","522724198810060232","2018-04-23,2038-04-23"));
		mchApplicationsRequest.setLegalPersonMobileNumber("19984413275");
		mchApplicationsRequest.setSmsCode("");
		mchApplicationsRequest.setContactMobileNumber("17316904060");
		mchApplicationsRequest.setContactEmail("daoq.c@sunyard.com");
//		mchApplicationsRequest.setBusinessInfo(new BusinessInfo());
//		mchApplicationsRequest.setHoldingCompany(new HoldingCompany());
//		mchApplicationsRequest.setAdditionImgs(new Arrays());
//		mchApplicationsRequest.setAdditionDesc("");
		mchApplicationsRequest.setPassword("3333");
		mchApplicationsRequest.setBizSysId("0001");
		mchApplicationsRequest.setBizUserId("2021003");
		mchApplicationsRequest.setDefaultFlag("1");
		mchApplicationsRequest.setAccountRouteId("123");
//		mchApplicationsRequest.setMetadata(new Object());

		WoopayResponse response = woopayClient.execute(mchApplicationsRequest);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
	}

	/**
	 * 上传文件
	 */
	@Test
	public void uploadFiles() {

		try {
			UploadFilesRequest uploadFilesRequest = new UploadFilesRequest();
			uploadFilesRequest.setFileName("联系人国徽面.jpg");
			uploadFilesRequest.setCreatedUserId("2021003");
			File file = new File("C:\\Users\\Administrator\\Desktop\\二级商户资料\\二级商户资料\\联系人国徽面.jpg");
			FileInputStream input = null;
			input = new FileInputStream(file);
			byte[] filebyte = IOUtils.toByteArray(input);
			String fileString = Base64.getEncoder().encodeToString(filebyte);
			uploadFilesRequest.setFileString(fileString);
			WoopayResponse response = woopayClient.execute(uploadFilesRequest);
			System.out.println("应答数据："+JSONUtil.toJsonStr(response));
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	/**
	 * 进件结果查询
	 */
	@Test
	public void applicationsQuery() {
		ApplicationsQueryRequest applicationsQueryRequest =  new ApplicationsQueryRequest();
		applicationsQueryRequest.setApplyId("47074871364026368");
		applicationsQueryRequest.setReqApplyId("723432");


		WoopayResponse response = woopayClient.execute(applicationsQueryRequest);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
	}
}
