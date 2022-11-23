package com.sunyard.woopay.service.message.util;

import com.sunyard.woopay.common.core.util.StringUtils;
import lombok.SneakyThrows;
import org.springframework.util.Base64Utils;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import java.security.Key;
import java.security.SecureRandom;

/**
 * @author wd
 * @program: woopay
 * @description: AES加解密工具类
 * @date 2022-01-18 09:17:15
 * @Version 1.0
 */
public class AesUtil {

	/**
	 * 加密算法名称
	 */
	private static final String CIPHER_ALGORITHM = "AES";

	/**
	 * 密钥
	 */
	private static final String KEY = "123456";


	/**
	 *获取密钥Key
	 */
	public static Key getKey(String strKey) {
		try {
			if (strKey == null) {
				strKey = "";
			}
			KeyGenerator generator = KeyGenerator.getInstance(CIPHER_ALGORITHM);
			SecureRandom secureRandom = SecureRandom.getInstance("SHA1PRNG");
			secureRandom.setSeed(strKey.getBytes());
			generator.init(128, secureRandom);
			return generator.generateKey();
		} catch (Exception e) {
			throw new RuntimeException(" 密钥出现异常 ");
		}
	}


	/**
	 * AES加密
	 * @param data 原文
	 * @return 密文
	 */
	@SneakyThrows
	public static String encrypt(String data){
		if(StringUtils.isEmpty(data)){
			return data;
		}
		SecureRandom secureRandom = new SecureRandom();
		Key secureKey = getKey(KEY);
		Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
		cipher.init(Cipher.ENCRYPT_MODE, secureKey, secureRandom);

		//这里需要指定编码，否则可能因环境问题出现解密乱码
		byte[] bytes = data.getBytes("utf-8");
		byte[] bt = cipher.doFinal(bytes);

		//加密后以base64编码后存储，这里使用的是Spring的Base64Utils
		String string = Base64Utils.encodeToString(bt);
		return string;
	}


	/**
	 * AES解密
	 * @param message 密文
	 * @return 原文
	 */
	@SneakyThrows
	public static String decrypt(String message){
		if(StringUtils.isEmpty(message)){
			return message;
		}
		SecureRandom secureRandom = new SecureRandom();
		Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
		Key secureKey = getKey(KEY);
		cipher.init(Cipher.DECRYPT_MODE, secureKey, secureRandom);

		//先base64解码，这里使用的是Spring的Base64Utils
		byte[] bytes = Base64Utils.decodeFromString(message);
		byte[] res = cipher.doFinal(bytes);

		//这里需要指定编码，否则可能因环境问题出现解密乱码
		String data = new String(res,"utf-8");
		return data;
	}
}
