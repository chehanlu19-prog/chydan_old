package com.sunyard.woopay.credit;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.DateUtils;
import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileInputStream;
import java.util.*;

public class IntoTest {
    //	同步用户信息
    @Test
    public void userInfoSyncList() {
        //参数
        Map<String, Object> bizContent = new HashMap<>();

        List userInfoList = new ArrayList();

        Map<String, Object> bizContent1 = new HashMap<>();
        bizContent1.put("bizUsrId", "999999");
        bizContent1.put("refUsrName", "zhangs");
        bizContent1.put("usrType", "P");
        bizContent1.put("metadata", "");
        userInfoList.add(bizContent1);
        Map<String, Object> bizContent2 = new HashMap<>();
        bizContent2.put("bizUsrId", "888322543099");
        bizContent2.put("refUsrName", "lis");
        bizContent2.put("usrType", "A");
        Map<String, Object> bizContent3 = new HashMap<>();
        bizContent3.put("bizUsrId", "88832223999999");
        bizContent3.put("refUsrName", "lis");
        bizContent3.put("usrType", "A");
        bizContent2.put("metadata", bizContent3);
        userInfoList.add(bizContent2);

        bizContent.put("userInfoList", userInfoList);
//		System.out.println(bizContent.toString());
        String respMsg = intoPost("userInfoSyncList", bizContent);
        System.out.println("返回消息:" + respMsg);
    }


    //	上传文件
    @Test
    public void uploadFiles() {
        //参数
        Map<String, Object> bizContent = new HashMap<>();
        bizContent.put("fileName", "8883228834004");
        bizContent.put("createdUserId", "0000099");
        File file = new File("D:\\data\\7.jpg");
        bizContent.put("file", file);

        String respMsg = intoPost("uploadFiles", bizContent);
        System.out.println("返回消息:" + respMsg);
    }

    //	上传文件2
    @Test
    public void uploadFiles2() {

        try {
            //参数
            Map<String, Object> bizContent = new HashMap<>();
            bizContent.put("fileName", "555.jpg");
            bizContent.put("createdUserId", "00777799");

            File file = new File("D:\\data\\555.jpg");
            FileInputStream input = new FileInputStream(file);
            System.out.println(input.available());
            byte[] filebyte = IOUtils.toByteArray(input);
            String fileString = Base64.getEncoder().encodeToString(filebyte);
            bizContent.put("fileString", fileString);
            String respMsg = intoPost("uploadFiles", bizContent);
            System.out.println("返回消息:" + respMsg);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    //	个人进件
    @Test
    public void cusApplications() {
        //参数
        Map<String, Object> bizContent = new HashMap<>();
        bizContent.put("reqApplyId", "858764634");

        Map<String, Object> idCard = new HashMap<>();
        idCard.put("copy", "37236654041202698");
        idCard.put("national", "37236864171638984");
        idCard.put("name", "张三");
        idCard.put("number", "411323198908026321");
        idCard.put("validTime", "2013-12-11,2023-12-11");
        bizContent.put("idCard", idCard);

        bizContent.put("mobileNumber", "19905936101");

        Map<String, Object> settleAcct = new HashMap<>();
        settleAcct.put("bankCode", "105100000017");
        settleAcct.put("name", "张三");
//				settleAcct.put("bankAddressCode","张三");
        settleAcct.put("bankBranchCode", "105403000079");
        settleAcct.put("bankAcctNo", "6217001890003299390");

        bizContent.put("settleAcct", settleAcct);
        bizContent.put("smsCode", "999999");
        bizContent.put("password", "pa55w0rd");
        bizContent.put("bizSysId", "0001");
        bizContent.put("bizUserId", "0902");
        bizContent.put("defaultFlag", "1");
        bizContent.put("accountRouteId", "123");

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("bankCode", "105100000017");
        metadata.put("name", "张三");
        //				settleAcct.put("bankAddressCode","张三");
        metadata.put("bankBranchCode", "105403000079");
        metadata.put("bankAcctNo", "6217001890003299390");
//			bizContent.put("metadata", metadata);
        System.out.println(bizContent);
        String respMsg = intoPost("cusApplications", bizContent);
        System.out.println("返回消息:" + respMsg);
    }

    //	二级商户进件
    @Test
    public void mchApplications() {
        //参数
        Map<String, Object> bizContent = new HashMap<>();
//		平台订单号
        bizContent.put("reqApplyId", "2364565486");
//		主体类型
        bizContent.put("organizationType", "1");
//		商户简称
        bizContent.put("shortName", "信雅达科技有限公司");

        Map<String, Object> businessLicense = new HashMap<>();
//		营业执照扫描件
        businessLicense.put("copy", "37236654041202688");
//		营业执照注册号
        businessLicense.put("number", "123454321234543234");
//		营业执照公司名称
        businessLicense.put("companyName", "信雅达科技有限公司");
//		营业执照注册地址
        businessLicense.put("companyAddress", "杭州市滨江区江南大道3888号");
//		营业期限
        businessLicense.put("validTime", "长期");
//		营业执照信息
        bizContent.put("businessLicense", businessLicense);

        Map<String, Object> organizationCert = new HashMap<>();
//		组织机构代码证照片
        organizationCert.put("copy", "37236654041202688");
//		组织机构代码
        organizationCert.put("number", "65435765435");
//		组织机构代码有效期限
        organizationCert.put("validTime", "张三");
//		组织机构代码证 c
        bizContent.put("organizationCert", organizationCert);

        Map<String, Object> taxRegistrationCert = new HashMap<>();
//		税务登记证照片
        taxRegistrationCert.put("copy", "37236654041202688");
//		税务登记号
        taxRegistrationCert.put("number", "65435765435");
//		税务登记证
        bizContent.put("taxRegistrationCert", taxRegistrationCert);

        Map<String, Object> settleAcct = new HashMap<>();
        //		账户类型
        settleAcct.put("type", "2");
        //		开户银行编码
        settleAcct.put("bankCode", "222224456754");
        //		开户名称
        settleAcct.put("name", "65435765435");
        //		开户银行省市编码 N
//			settleAcct.put("bankAddressCode","张三");
        //		开户银行联行号
        settleAcct.put("bankBranchCode", "张三");
        //		银行帐号
        settleAcct.put("bankAcctNo", "张三");
//		绑定账户信息
        bizContent.put("settleAcct", settleAcct);

        Map<String, Object> legalPersonIdCard = new HashMap<>();
//		法人姓名
        legalPersonIdCard.put("name", "222224456754");
//		法人证件类型
        legalPersonIdCard.put("type", "1");
//		法人证件人像面照片 c
        legalPersonIdCard.put("copy", "37236654041202688");
//		法人证件国徽面照片 c
        legalPersonIdCard.put("national", "37236654041202688");
//		法人证件号码
        legalPersonIdCard.put("number", "444444444444");
//		法人证件有效期
        legalPersonIdCard.put("validTime", "2020-02-10,长期");
//		法人证件信息
        bizContent.put("legalPersonIdCard", legalPersonIdCard);

        Map<String, Object> contactIdCard = new HashMap<>();
//		联系人姓名
        contactIdCard.put("name", "张三");
//		联系人证件类型
        contactIdCard.put("type", "1");
//		联系人身份证人像面照片
        contactIdCard.put("copy", "37236654041202688");
//		联系人证件国徽面照片
        contactIdCard.put("national", "37236654041202688");
//		联系人身份证件号码
        contactIdCard.put("number", "111111111");
//		联系人证件有效期
        contactIdCard.put("validTime", "2020-02-10,2030-02-10");
//		联系人证件信息 N
        bizContent.put("contactIdCard", contactIdCard);


//		法人手机号
        bizContent.put("legalPersonMobileNumber", "13522221111");
//		短信验证码
        bizContent.put("smsCode", "222222");
//		联系人手机号
        bizContent.put("contactMobileNumber", "11111111");
//		联系人邮箱
        bizContent.put("contactEmail", "111@qq.com");

//		企业信息 N
        Map<String, Object> businessInfo = new HashMap<>();
        businessInfo.put("type", "222224456754");
        businessInfo.put("subType", "65435765435");
        businessInfo.put("economy", "张三");
        businessInfo.put("scale", "张三");
        bizContent.put("businessInfo", businessInfo);

//		实际控制企业信息
        Map<String, Object> holdingCompany = new HashMap<>();
        holdingCompany.put("type", "222224456754");
        holdingCompany.put("name", "65435765435");
        holdingCompany.put("licenseNumber", "张三");
        holdingCompany.put("licenseValiDtime", "333");
        bizContent.put("holdingCompany", holdingCompany);

//		补充说明图片
//		bizContent.put("additionImgs", "[1]");
//		补充说明文字
//		bizContent.put("additionDesc", "A");
//		交易授权码
//		bizContent.put("password", "A");
//		自定义参数
//		bizContent.put("metadata", "A");

//		系统Id
        bizContent.put("bizSysId", "0001");
//		用户Id
        bizContent.put("bizUserId", "03302");
//		是否设置为默认收款户
        bizContent.put("defaultFlag", "1");
//		进件外部系统
        bizContent.put("accountRouteId", "123");

        String respMsg = intoPost("mchApplications", bizContent);
        System.out.println("返回消息:" + respMsg);
    }

    //	进件结果查询
    @Test
    public void applicationsQuery() {
        //参数
        Map<String, Object> bizContent = new HashMap<>();
        bizContent.put("applyId", "38018108924887040");
//			bizContent.put("reqApplyId", "854868445564");
//			bizContent.put("outRequestNo", "A");

        String respMsg = intoPost("applicationsQuery", bizContent);
        System.out.println("返回消息:" + respMsg);
    }

    //	进件结果通知
    @Test
    public void applicationsInform() {
        //参数
        Map<String, Object> bizContent = new HashMap<>();
        bizContent.put("bizUsrId", "8883228834004");
        bizContent.put("refUsrName", "0000099");
        bizContent.put("usrType", "A");
        bizContent.put("metadata", "{" + "\"a\":\"c\"" + "}");

        String respMsg = intoPost("userInfoUpdate", bizContent);
        System.out.println("返回消息:" + respMsg);
    }

    //	获取验证码
    @Test
    public void getSmsCodes() {
        //参数
        Map<String, Object> bizContent = new HashMap<>();
        bizContent.put("mobileNumber", "17316904060");
        String respMsg = intoPost("getSmsCodes", bizContent);
        System.out.println("返回消息:" + respMsg);
    }

    private String intoPost(String url, Object params) {
        String apiUrl = "http://localhost:8000/into/" + url;
//		String apiUrl = "http://122.224.86.99:8781/into/"+url;

//		String apiUrl = "http://117.187.201.107:8781/into/"+url;
        Map<String, Object> request = new HashMap<>();
        //公共参数
        request.put("reqDate", "20210310");
        request.put("reqTime", "111158");
        request.put("signType", "RSA2");
        request.put("version", "1.0");
        request.put("bizSysId", "0001");
        request.put("transCode", "0001");
        request.put("bizContent", params);
        String respMsg = HttpTools.doPost(apiUrl, JSON.toJSONString(request));
        return respMsg;
    }



	//	用户授信信息查询
	@Test
	public void test1() {
		String apiUrl = "http://localhost:8000/cr/user/quota/query";
		Map < String, Object > request = new HashMap <>( );

		//请求报文头
		request.put( "version" , "1.0" );
		request.put( "signType" , "NA" );
		request.put( "sign" , "11111" );
		request.put( "reqDate" , DateUtils.getDate() );
		request.put( "reqTime" , DateUtils.getTime() );
		request.put( "sourceType" , "M" );
		request.put( "sourceId" , "shanghu_0001" );
		request.put( "transCode" , "2001" );

		//请求报文体
		Map < String, Object > bizContent = new HashMap <>( );
		bizContent.put("queryType" , "C");
		bizContent.put("userId" , "42fb3c8a1e084c329b1d2a981da8418d");
		bizContent.put( "orderId" , "527871787539628032");

		//组装后的报文
		request.put( "bizContent" , JSON.toJSONString(bizContent) );
		System.out.println( "请求信息:" + JSON.toJSONString( request ) );

		//发送
		String respMsg = HttpTools.doPost( apiUrl , JSON.toJSONString( request ) );
		System.out.println( "返回消息:" + respMsg );

	}

}
