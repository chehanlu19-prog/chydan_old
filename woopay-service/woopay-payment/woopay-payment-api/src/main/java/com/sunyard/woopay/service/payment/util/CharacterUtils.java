package com.sunyard.woopay.service.payment.util;

import java.util.Random;
public class CharacterUtils {
	public static String getRandomString(int length){
		//定义一个字符串（A-Z，a-z，0-9）即62位；
		String str="QWERTYUIOPASDFGHJKLZXCVBNMqwertyuiopasdfghjklzxcvbnm0123456789";
		int strLen = str.length();
		//由Random生成随机数
		Random random = new Random();
		StringBuffer sb = new StringBuffer();
		for(int i = 0; i < length; i++){
			//产生0-61的数字
			int number = random.nextInt(strLen);
			//将产生的数字通过length次承载到sb中
			sb.append(str.charAt(number));
		}
		//将承载的字符转换成字符串
		return sb.toString();
	}
	//默认生成8位随机码
	public static String getRandomString(){
		//定义一个字符串（A-Z，a-z，0-9）即62位；
		String str = "QWERTYUIOPASDFGHJKLZXCVBNMqwertyuiopasdfghjklzxcvbnm0123456789";
		int strLen = str.length();
		//由Random生成随机数
		Random random = new Random();
		StringBuffer sb = new StringBuffer();
		for(int i = 0; i < 12; i++){
			//产生0-61的数字
			int number = random.nextInt(strLen);
			//将产生的数字通过length次承载到sb中
			sb.append(str.charAt(number));
		}
		//将承载的字符转换成字符串
		return sb.toString();
	}

	public static void main(String[] args) {
		System.out.println(CharacterUtils.getRandomString());

	}

}

