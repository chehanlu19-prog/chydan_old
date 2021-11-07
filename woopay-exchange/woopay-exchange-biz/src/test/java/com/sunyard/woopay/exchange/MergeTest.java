package com.sunyard.woopay.exchange;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.DateUtils;

/**
 * @author wd
 * @program: woopay
 * @description:
 * @date 2021-04-21 09:13:48
 * @Version 1.0
 */
public class MergeTest {
	public static void main(String[] args) {
//		String apiUrl = "http://117.187.201.107:8781/trade/merge/firstCreate";//电商支付测试环境外网
//		String apiUrl = "http://122.224.86.99:8781/trade/merge/firstCreate";
        String apiUrl = "http://localhost:8083/trade/merge/firstCreate";

		JSONObject request = new JSONObject();

		//1.合单支付
		JSONObject orderInfo = new JSONObject();
		//最外层参数值
		JSONObject bizContent = new JSONObject();

		JSONArray subOrders = new JSONArray();
		JSONObject subOrder1 = new JSONObject();
		subOrder1.put("sellerId", "888880000005");
		subOrder1.put("mchOrdId", "999999999999990231");
		subOrder1.put("ordAmt", "1111111.11");
		subOrder1.put("description", "商品简单描述");
		subOrder1.put("remark", "备注数据");


		JSONObject subOrder2 = new JSONObject();
		subOrder2.put("sellerId", "888880000006");
		subOrder2.put("mchOrdId", "8888888888888880231");
		subOrder2.put("ordAmt", "2222222.22");
		subOrder2.put("description", "商品简单描述");
		subOrder2.put("remark", "备注数据");

		JSONObject subOrder3 = new JSONObject();
		subOrder3.put("sellerId", "888880000007");
		subOrder3.put("mchOrdId", "6666666666666660231");
		subOrder3.put("ordAmt", "2333333.33");
		subOrder3.put("description", "商品简单描述");
		subOrder3.put("remark", "备注数据");

		JSONObject subOrder4 = new JSONObject();
		subOrder4.put("sellerId", "888880000008");
		subOrder4.put("mchOrdId", "5555555555555550231");
		subOrder4.put("ordAmt", "4333333.33");
		subOrder4.put("description", "商品简单描述");
		subOrder4.put("remark", "备注数据");

		subOrders.add(subOrder1);
		subOrders.add(subOrder2);
		subOrders.add(subOrder3);
		subOrders.add(subOrder4);


		orderInfo.put("subject", "合单支付订单测试");
		orderInfo.put("totalAmt", "9999999.99");
		orderInfo.put("subOrders", subOrders);


		JSONObject payerInfoDto = new JSONObject();
		payerInfoDto.put("payerId", "799999199999");

		JSONObject sceneInfoDto = new JSONObject();
		sceneInfoDto.put("bizType", "A");


		sceneInfoDto.put("terminalType", "B");
		sceneInfoDto.put("appType", "01");
		sceneInfoDto.put("settleType", "D");
		sceneInfoDto.put("terninalIp", "172.16.16.101");

		bizContent.put("reqOrdId", "orderId_000000000000000000231");//请求订单号
		bizContent.put("sceneInfoDto", sceneInfoDto);
		bizContent.put("orderInfo", orderInfo);
		bizContent.put("returnUrl", "www.returnUrl.com");
		bizContent.put("quitUrl", "www.quitUrl.com");
		bizContent.put("notifyUrl", "www.notifyUrl.com");
		bizContent.put("payerInfoDto", payerInfoDto);
		bizContent.put("overTime", "180");

		request.put("reqDate", DateUtils.getDate());
		request.put("reqTime", DateUtils.getTime());
		request.put("signType", "RSA2");
		request.put("version", "1.0");
		request.put("bizSysId", "0001");
		request.put("transCode", "0001");
		request.put("bizContent", bizContent);

		request.put("sign", "sign");

		String respMsg = HttpTools.doPost(apiUrl, request.toString());
		System.out.println("响应结果:" + respMsg);
	}
}
