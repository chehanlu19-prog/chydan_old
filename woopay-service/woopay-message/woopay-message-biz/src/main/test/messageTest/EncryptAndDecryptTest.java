package messageTest;

import com.sunyard.woopay.service.message.constant.enums.EncryptTypeEnum;
import com.sunyard.woopay.service.message.exception.MessageNotifyException;
import com.sunyard.woopay.service.message.util.AesUtil;
import com.sunyard.woopay.service.message.util.Base64Util;
import com.sunyard.woopay.service.message.util.RSAUtil;

/**
 * @author wd
 * @program: woopay
 * @description:
 * @date 2022-01-18 09:03:08
 * @Version 1.0
 */
public class EncryptAndDecryptTest {

	private static String publicKey = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCEcJlbo6Lzb/8WkFY41D2Je71e4QJ22e6BG+Vq9gpxNzA9OHxBaPRaFtd5qEm7wk2aRXcF32CywKP3f1zbVr5KBUaKS6l2kvyomkeC8+olMKC+VAhBrWAXXUnW0Hun51pORBVI/vkgQ/qPOY1ITef/v3HpBs2xegRFRzVf3c4FIQIDAQAB";
	private static String privateKey = "MIICdQIBADANBgkqhkiG9w0BAQEFAASCAl8wggJbAgEAAoGBAIRwmVujovNv/xaQVjjUPYl7vV7hAnbZ7oEb5Wr2CnE3MD04fEFo9FoW13moSbvCTZpFdwXfYLLAo/d/XNtWvkoFRopLqXaS/KiaR4Lz6iUwoL5UCEGtYBddSdbQe6fnWk5EFUj++SBD+o85jUhN5/+/cekGzbF6BEVHNV/dzgUhAgMBAAECgYA1OpwofKgtd0Hq66/7vzHMY/NEguLeqdB2C6Q1TRX9UtUMhftKvsgWvT91IfIgiINwEaM4tQLEVTCRdJr5fO+VbwXcJHmrHmPa71S9QpLWAVyFOqq1ySH+CES82Fh++kp1X07ApNAzHzvvqDhS3PyKlZtzZYdcJSASj4efhKt0wQJBAPEXW/ZcynsJ7HHOe8imUQbLrMtPihz8elDy5ceUi08VsOxSy7/ltL5rLNR6HZI+zY2RZzs5GhtDTpEtdQ/q9M0CQQCMoTaNYVu8XaG67DZpCdHeJ5Pa6BBb3pZM9sA8DQXJRuleGGf8PUpTsOgMv42VI+65Q1wJcdHV1F2ytIl0jzGlAkAzL3xsz8KFYNP8TZRmQzlMsg1blOWDxe7KJOe3+ceh4L8RTXrIoSJAk0yPR+XjWMYXWlmKb1MlmqKhm/8QhBe5AkBL+xpvXsfiyTAFv3RSYjTa88VGBBY6nNPWN4d7qomSy1ZxOXyNY0wSVcW6hZBooSZtQICstatq/be2Qyb1LBzlAkBOkwcg2CSozfUaH9z6alzxZB0wSV026LC5JXqUeSafSnyTr+pIXmS68AVWdA3arVVWhk3vaNDxm9Vi5xMrZa+l";


	public static void main(String[] args) {
		String a = "你好！";
		String base64 = EncryptAndDecryptTest.encryptParamByEncryptType(a,"1");
		String aes = EncryptAndDecryptTest.encryptParamByEncryptType(a,"2");
		String rsa = EncryptAndDecryptTest.encryptParamByEncryptType(a,"3");
		System.out.println("你好的base64加密密文为:"+base64);
		System.out.println("你好的aes加密密文为:"+aes);
		System.out.println("你好的rsa加密密文为:"+rsa);
		base64 = EncryptAndDecryptTest.decryptParamByEncryptType(base64,"1");
		aes = EncryptAndDecryptTest.decryptParamByEncryptType(aes,"2");
		rsa = EncryptAndDecryptTest.decryptParamByEncryptType(rsa,"3");
		System.out.println("base64解密原文为:"+base64);
		System.out.println("aes解密原文为:"+aes);
		System.out.println("rsa解密原文为:"+rsa);

	}

	/**
	 * 对字段值进行加密
	 * @param encryptData
	 * @param encryptType
	 */
	private static String encryptParamByEncryptType(String encryptData, String encryptType) {
		try {
			if (EncryptTypeEnum.BASE64.getCode().equals(encryptType)) {
				//（2）BASE64加密
				encryptData = Base64Util.encode(encryptData);
			} else if (EncryptTypeEnum.AES.getCode().equals(encryptType)) {
				//（1）AES加密
				encryptData = AesUtil.encrypt(encryptData);
			} else if (EncryptTypeEnum.RSA.getCode().equals(encryptType)) {
				//（1）RSA加密
				encryptData = RSAUtil.encrypt(encryptData,publicKey);
			}
		} catch (Exception e) {
			throw new MessageNotifyException("encrypt_error", "加密异常！");
		}
		return encryptData;

	}


	private static String decryptParamByEncryptType(String oriDecryptValue, String encryptType) {
		try {
			if (EncryptTypeEnum.BASE64.getCode().equals(encryptType)) {
				//（2）BASE64解密
				oriDecryptValue = Base64Util.decode(oriDecryptValue);
			} else if (EncryptTypeEnum.AES.getCode().equals(encryptType)) {
				//（1）AES解密
				oriDecryptValue = AesUtil.decrypt(oriDecryptValue);
			} else if (EncryptTypeEnum.RSA.getCode().equals(encryptType)) {
				//（1）RSA解密
				oriDecryptValue = RSAUtil.decrypt(oriDecryptValue,privateKey);
			}
		} catch (Exception e) {
			throw new MessageNotifyException("decrypt_error", "解密异常！");
		}
		return oriDecryptValue;
	}
}
