
package com.sunyard.woopay.exchange.util;

import org.apache.commons.codec.binary.Base64;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.Security;
import java.util.Objects;

public class SecretSample {

	private static final String CIPHER_MODE = "AES/CBC/PKCS7Padding";
	private static final String ENCRYPT_ALG = "AES";


	/**
	 * HmacSha256 请求验签 加密
	 *
	 * @param data 加密内容
	 * @param key  加密key
	 */
	public static String sha256HMAC(String data, String key) throws Exception {
		Mac hmacSHA256 = Mac.getInstance("HmacSHA256");
		SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
		hmacSHA256.init(secretKey);
		byte[] array = hmacSHA256.doFinal(data.getBytes(StandardCharsets.UTF_8));
		StringBuilder sb = new StringBuilder();
		for (byte item : array) {
			sb.append(Integer.toHexString((item & 0xFF) | 0x100).substring(1, 3));
		}
		return sb.toString();
	}


	/**
	 * 请求报文加密：有向量16位，结果转base64
	 *
	 * @param appSecret 加密密钥 128/192/256 bits
	 * @param aesIV     16位向量
	 * @param context   加密内容
	 */
	public static String encrypt(String appSecret, String aesIV, String context) throws Exception {
		//下面这行在进行PKCS7Padding加密时必须加上，否则报错
		Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
		byte[] content = context.getBytes(StandardCharsets.UTF_8);
		Cipher cipher = Cipher.getInstance(CIPHER_MODE);
		cipher.init(Cipher.ENCRYPT_MODE,
				new SecretKeySpec(appSecret.getBytes(StandardCharsets.UTF_8), ENCRYPT_ALG),
				new IvParameterSpec(aesIV.getBytes(StandardCharsets.UTF_8)));
		return Base64.encodeBase64String(cipher.doFinal(content));
	}

	/**
	 * 请求报文解密：有向量16位
	 *
	 * @param appSecret 解密密钥 128/192/256 bits
	 * @param aesIV     16位向量
	 * @param context   解密内容
	 */
	public static String decrypt(String appSecret, String aesIV, String context) throws Exception {
		Cipher cipher = Cipher.getInstance(CIPHER_MODE);
		cipher.init(Cipher.DECRYPT_MODE,
				new SecretKeySpec(appSecret.getBytes(StandardCharsets.UTF_8), ENCRYPT_ALG),
				new IvParameterSpec(aesIV.getBytes(StandardCharsets.UTF_8)));
		return new String(cipher.doFinal(Base64.decodeBase64(context)), StandardCharsets.UTF_8);
	}

	public static void main(String[] args) throws Exception {
		String appkey = "2c4b0141f04a4da486c7dec12e86b3a9";
		String appsecret = "a36f8e6dda364452a90bcd5d4bce466a";
		Long timestamp = System.currentTimeMillis() / 1000;
		String data = appkey + timestamp + appsecret;
		/// 请求验签
		String signature = sha256HMAC(data, appsecret);
		System.out.println("请求验签：" + signature);

		/// 请求报文加密解密
		//String context = "{test1:'test1',"test2":"e9c5ef77d9dd454ba72b4b6a2e5c6251","test3":"0f8905c8-510d-4b85-872a-fcebaa4160ca","test4":{"test4_a":"0f8905c8-510d-4b85-872a-fcebaa4160ca","test4_b":"32321312312"}}";
		String context ="";
		String aesIV = "aa465fdecc764111";
		String encrypt = encrypt(appsecret, aesIV, context);
		System.out.println("加密结果: " + encrypt);
		System.out.println("加密解密结果验证: " + Objects.equals(context, decrypt(appsecret, aesIV, encrypt)));
	}

}
        
        