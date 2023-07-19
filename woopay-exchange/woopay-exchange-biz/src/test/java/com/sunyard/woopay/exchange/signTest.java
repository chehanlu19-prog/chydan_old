package com.sunyard.woopay.exchange;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.sign.dto.SignKeys;
import com.sunyard.woopay.common.sign.service.SignService;
import com.sunyard.woopay.common.sign.service.impl.SignServiceMD5Impl;
import com.sunyard.woopay.common.sign.util.MD5Utils;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Description:
 * User: li.xiang
 * Date:2022/7/14 15:04
 */
@Slf4j
@Component
public class signTest {

	@Autowired
	SignService signService;
	@Test
	public void signTest(){
		Map<String, String> request = new HashMap<>();
		//最外层参数
		request.put("reqTime", "2023-06-27 09:26:42");
		request.put("signType", "MD5");
		request.put("version", "2.0");
		request.put("sourceType", "M");
		request.put("sourceId", "523578888888888888");
		//request.put("bizContent", "ewogICAgICAgICJvcmRlcklkIjoiNTE5MTk0MDgyMjk2MjAxMjE2IiwKICAgICAgICAgImFkanVzdExpc3QiOlt7ImFkanVzdFNvdXJjZSI6IjAwIiwiYWRqdXN0TWt0SWQiOiIxMDAzMjMyMzIzMzIwMSIsImFkanVzdE1rdEFtdCI6IjEwIiwiYWRqdXN0QW10IjoiMTAiLCJhZGp1c3REcmN0biI6IjAiLCJvdXRBY2N0Tm8iOiIxMDAzMjMyMzIzMzIwMSJ9CiAgICAseyJhZGp1c3RTb3VyY2UiOiIwMCIsImFkanVzdE1rdElkIjoiMTAwMzIzMjMyMzMyMDIiLCJhZGp1c3RNa3RBbXQiOiIyIiwiYWRqdXN0QW10IjoiMiIsImFkanVzdERyY3RuIjoiMCIsIm91dEFjY3RObyI6IjEwMDMyMzIzMjMzMjAyIn1dCiAgICB9");
		//JSONObject bizContent = new JSONObject();
		/*bizContent.set("customerId","c3258306c3f9464e92f9f9645f0f83cd");
		bizContent.set("merchantId","554011996849176576");
		bizContent.set("queryType","WAIT_REPAY");
		bizContent.set("pageNo",1);
		bizContent.set("pageSize",10);*/
		request.put("bizContent", "{\"orderSource\":\"ORDER_MER_SYSTEM\",\"productCode\":\"DYNAMIC_CODE\",\"goodsInfoList\":[{\"quantity\":\"1\",\"goodsId\":\"1234xxxx7889\",\"goodsPrice\":\"1.10\",\"goodsImage\":\"https://sns-img-hw.xhscdn.com/3a34dbd9-1917-3ad7-eb59-5927dc6578fd?imageView2/2/w/1920/format/webp|imageMogr2/strip\",\"goodsName\":\"商品1\"}],\"subject\":\"拆蛋支付\",\"outOrderId\":\"123456789111\",\"overTime\":\"5\",\"orderAmt\":\"1.00\",\"merchantInfo\":{\"merchantId\":\"523578888888888888\"},\"disableStg\":\"CAN_STAGE\"}");

		SignKeys signKeys = new SignKeys();
		signKeys.setKey("40e166b194f9e049249555b4d58dc6df");
		SignService signService = new SignServiceMD5Impl();
		// 生成签名
		String sign = signService.sign(request,signKeys);
		request.put("sign", sign);
		System.out.println("SIGN:"+sign);

		/*SignServiceMD5Impl md5 = new SignServiceMD5Impl();
		md5.sign();*/

		String data = MD5Utils.MD5("bizContent={\"customerId\":\"60d338e3a712480c8b33528647949bd7\",\"merchantId\":\"523578740114980864\",\"queryType\":\"WAIT_REPAY\",\"pageNo\":1,\"pageSize\":10}&key=1981c75c80b602f7916d3a32171ad60a&reqTime=2023-04-27 23:15:31&signType=MD5&sourceId=10000&sourceType=P&version=1.0");
		System.out.println("data:"+data);

	}

	@Test
	public void oldSignTest(){
		System.out.println("11");
		String apiUrl = "http://xgmdtest.everest-fortune.com:30076/xgmdapi/funder/customer/loan/notify";
		Map<String, String> request = new HashMap<>();
		//最外层参数
		request.put("reqDate", "20221221");
		request.put("reqTime", "153142");
		request.put("signType", "MD5");
		request.put("version", "0.1");
		request.put("transCode", "4006");
		request.put("sourceType", "F");
		request.put("sourceId", "523900339468894208");
		request.put("bizContent", "eyJnYWxsZXJ5T3JkZXJJZCI6IjY1OTgxMzM0Mzc5OTgwMzkwNCIsInRyYW5zVGltZSI6IjIwMjIxMjI2MTc0MjQ2Iiwib3JkZXJJZCI6IjY1OTgxMTM1MTgwNzM5Mzc5MiIsInJlZnVuZFRpbWUiOiIyMDIyMTIyNjE3NDI0NiIsImxvYW5BbXQiOiIwLjc1Iiwib3ZlcmR1ZUFtdCI6IjAuMDAiLCJtZXJjaGFudElkIjoiNTIzNTc4NzQwMTE0OTgwODY0IiwiY3VzdG9tZXJJZCI6IjBhZmQwMGNlYTFhNTQ4YzJhZGM4NmE2ZjFhZDZiMzA0IiwicmVwYXlOdW0iOiIwIiwiY3VycmVuY3kiOiJDTlkiLCJyZXBheUFtdCI6IjAuMjUiLCJyZWZ1bmRJZCI6IjY1OTgxMzM0MzI0NjE1NTc3NiIsInJlZnVuZEFtdCI6IjAuMSJ9");

		SignKeys signKeys = new SignKeys();
		signKeys.setKey("d008949d84e94e3828e6506163c29ddC");
		SignService signService = new SignServiceMD5Impl();

		//String plaintext = "{\"idType\":\"0\",\"applyQuota\":\"150.00\",\"idNo\":\"430722200107283040\",\"phoneNumber\":\"19946137357\",\"customerId\":\"53e8aaf818584628a9e6946452c1358a\",\"name\":\"褚阳宇\",\"currency\":\"CNY\"}";
		/*try {
			String str = Base64.getEncoder().encodeToString(plaintext.getBytes("UTF-8"));
			System.out.println("str:"+str);
		}catch (Exception e){
		}*/
		// 生成签名
		String sign = signService.sign(request,signKeys);
		request.put("sign", sign);
		System.out.println("SIGN:"+sign);
	}


	@Test
	public void oldRespSignTest(){
		System.out.println("11");
		String apiUrl = "http://xgmdtest.everest-fortune.com:30076/xgmdapi/funder/customer/loan/notify";
		Map<String, String> request = new HashMap<>();
		//最外层参数
		request.put("code", "20220906");
		request.put("msg", "101549");
		request.put("subCode", "MD5");
		request.put("sign", "0.1");
		request.put("data", "4004");
		request.put("bizContent", "F");
		request.put("success", "523900339468894208");
		request.put("bizContent", "eyJvcmRlcklkIjoiNjE1NTkzNTQ3MDU5NDI5Mzc2IiwibWVyY2hhbnRJZCI6IjUyMzU3ODc0MDEx\n" +
				"NDk4MDg2NCIsImN1c3RvbWVySWQiOiIxOTRlNmZiNzgwMWU0MDMxYmZiNmE5MWY2Mjg4ODUxOSIs\n" +
				"ImdhbGxlcnlPcmRlcklkIjoiMTAwMDEiLCJsb2FuQW10IjoiMy4wMCIsInRyYW5zVGltZSI6IjIw\n" +
				"MjIwOTA2MTAxNTQ5IiwicmVwYXlQbGFuTGlzdCI6W3sicmVwYXlQbGFuSWQiOiI2MTU1OTM1NDcw\n" +
				"NTk0MjkzNzYwMSIsImJvcnJvd0RhdGUiOiIyMDIyMDgxOCIsInBsYW5SZXBheURhdGUiOiIyMDIy\n" +
				"MDkxMyIsInBsYW5SZXBheUFtdCI6IjAuMjUiLCJjdXJyZW50RGF5IjoiMSIsIm92ZXJkdWVEYXki\n" +
				"OiJudWxsIiwib3ZlcmR1ZUFtdCI6Im51bGwiLCJyZXBheVN0YXR1cyI6IldBSVRfUkVQQVkifSx7\n" +
				"InJlcGF5UGxhbklkIjoiNjE1NTkzNTQ3MDU5NDI5Mzc2MDIiLCJib3Jyb3dEYXRlIjoiMjAyMjA4\n" +
				"MTgiLCJwbGFuUmVwYXlEYXRlIjoiMjAyMjA5MjciLCJwbGFuUmVwYXlBbXQiOiIwLjI1IiwiY3Vy\n" +
				"cmVudERheSI6IjIiLCJvdmVyZHVlRGF5IjoibnVsbCIsIm92ZXJkdWVBbXQiOiJudWxsIiwicmVw\n" +
				"YXlTdGF0dXMiOiJXQUlUX1JFUEFZIn0seyJyZXBheVBsYW5JZCI6IjYxNTU5MzU0NzA1OTQyOTM3\n" +
				"NjAzIiwiYm9ycm93RGF0ZSI6IjIwMjIwODE4IiwicGxhblJlcGF5RGF0ZSI6IjIwMjIxMDExIiwi\n" +
				"cGxhblJlcGF5QW10IjoiMC4yNSIsImN1cnJlbnREYXkiOiIzIiwib3ZlcmR1ZURheSI6Im51bGwi\n" +
				"LCJvdmVyZHVlQW10IjoibnVsbCIsInJlcGF5U3RhdHVzIjoiV0FJVF9SRVBBWSJ9XX0=");

		SignKeys signKeys = new SignKeys();
		signKeys.setKey("d008949d84e94e3828e6506163c29ddC");
		SignService signService = new SignServiceMD5Impl();
		// 生成签名
		String sign = signService.sign(request,signKeys);
		request.put("sign", sign);
		System.out.println("SIGN:"+sign);
	}

	@Test
	public void msgTest(){
		Map<String, String> request = new HashMap<>();
		//最外层参数
		request.put("reqTime", "2020-03-28 23:59:59");
		request.put("signType", "MD5");
		request.put("version", "1.0");
		request.put("sourceType", "O");
		request.put("sourceId", "597100217648545792");
		request.put("bizContent","{\"task_no\":\"bus22071817195542882752\",\"status_message\":\"DELIVED\",\"message_info\":\"发送成功\",\"mobile\":\"17354364149\",\"send_time\":\"2022-07-18 12:22:12\"}");

		SignKeys signKeys = new SignKeys();
		signKeys.setKey("d008949d84e94e3828e6506163c29ddC");
		SignService signService = new SignServiceMD5Impl();
		// 生成签名
		String sign = signService.sign(request,signKeys);
		request.put("sign", sign);
		System.out.println("SIGN:"+sign);
	}

}
