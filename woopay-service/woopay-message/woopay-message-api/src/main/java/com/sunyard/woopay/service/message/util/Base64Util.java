package com.sunyard.woopay.service.message.util;

import sun.misc.BASE64Decoder;

import java.io.UnsupportedEncodingException;

/**
 * @author wd
 * @program: woopay
 * @description: Base64加解密工具
 * @date 2022-01-18 09:23:57
 * @Version 1.0
 */
public class Base64Util {
	/**
	 * 将 s 进行 BASE64 编码
	 * @param s
	 * @return
	 */
	public static String encode(String s) {
		if (s == null)
			return null;
		String res = "";
		try {
			res = new sun.misc.BASE64Encoder().encode(s.getBytes("UTF-8"));
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		return res;
	}

	/**
	 * 将 BASE64 编码的字符串 s 进行解码
	 * @param s
	 * @return
	 */
	public static String decode(String s) {
		if (s == null)
			return null;
		BASE64Decoder decoder = new BASE64Decoder();
		try {
			byte[] b = decoder.decodeBuffer(s);
			return new String(b,"UTF-8");
		} catch (Exception e) {
			return null;
		}
	}
}
