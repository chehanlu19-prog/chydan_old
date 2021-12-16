package com.anjiplus.template.gaea.business.util;

import lombok.extern.slf4j.Slf4j;

import java.security.MessageDigest;

@Slf4j
public class MD5Util {

	/**
	 * 获取指定字符串的md5值
	 * @param dataStr 明文
	 * @return String
	 */
	public static String encrypt(String dataStr) {
		try {
			MessageDigest m = MessageDigest.getInstance("MD5");
			m.update(dataStr.getBytes("UTF8"));
			byte[] s = m.digest();
			StringBuilder result = new StringBuilder();
			for (int i = 0; i < s.length; i++) {
				result.append(Integer.toHexString((0x000000FF & s[i]) | 0xFFFFFF00).substring(6));
			}
			return result.toString();
		}
		catch (Exception e) {
			log.error("error", e);
		}
		return "";
	}

	public static void main(String[] args) {
		String msg = "bizContent={\"outOrderId\":\"000000000000\",\"bizChannel\":\"00\",\"bizScenes\":\"01\",\"devcInfo\":null,\"returnUrl\":\"www.baidu.com\",\"quitUrl\":\"www.baidu.com\",\"notifyUrl\":\"www.baidu.com\",\"overTime\":\"3\",\"customerId\":null,\"orderInfo\":{\"subject\":\"test\",\"merchantId\":\"00000\",\"inAcctNo\":null,\"sumAmt\":\"100.09\",\"disableStg\":\"0\"},\"goodInfoList\":[{\"mrchntName\":null,\"goodName\":\"test\",\"goodImage\":null,\"goodDesc\":null,\"GoodPrice\":null},{\"mrchntName\":null,\"goodName\":\"test1\",\"goodImage\":null,\"goodDesc\":null,\"GoodPrice\":null},{\"mrchntName\":null,\"goodName\":\"test2\",\"goodImage\":null,\"goodDesc\":null,\"GoodPrice\":null}],\"MerchantRemark\":{\"custHstCspInfo\":null,\"isExistHisTrans\":\"0\",\"lastCspTime\":null,\"lastCspMode\":null,\"annCspCnt\":0},\"ScenesInfo\":{\"storeId\":\"9999\",\"storeName\":\"小鱼小鱼\"}}&key=cdd96f8a413c1b95de56f81d4af351a5&reqDate=20211215&reqTime=200330&signType=MD5&sourceId=9999&sourceType=M&transCode=2001&version=1.0";
		System.out.println(encrypt(msg));
	}

}
